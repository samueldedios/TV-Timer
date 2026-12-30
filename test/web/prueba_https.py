"""El control web por https: el certificado, lo que queda abierto sin cifrar y las sesiones."""
import hashlib, http.client, json, os, pathlib, shutil, ssl, subprocess, sys, tempfile

CP, RAIZ = sys.argv[1], pathlib.Path(__file__).resolve().parents[2]
dir_ = pathlib.Path(tempfile.mkdtemp())
D = subprocess.Popen(["java", "-Djava.awt.headless=true", "-cp", CP, "io.github.samueldedios.tvtimer.Demo", str(dir_ / "h"), "0", "lleno", "fijo"],
                     stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.DEVNULL, text=True, cwd=RAIZ)
puerto, codigo = D.stdout.readline().split()
puerto, n, NOMBRE = int(puerto), 0, "tv-sala.local"


def manda(x):
    D.stdin.write(x + "\n"); D.stdin.flush()
    return D.stdout.readline().strip()


def ok(x, s):
    global n
    if not x: print("FALLA", s); D.kill(); sys.exit(1)
    n += 1; print("OK ", s)


def pide(ruta, ctx=None, metodo="GET", cuerpo=None, **cab):
    c = http.client.HTTPSConnection("127.0.0.1", 9995, context=ctx, timeout=10) if ctx else http.client.HTTPConnection("127.0.0.1", puerto, timeout=10)
    c.request(metodo, ruta, json.dumps(cuerpo) if cuerpo is not None else None, {"X-TVTimer": "1", **cab} if metodo == "POST" else cab)
    r = c.getresponse(); d = r.read(); c.close()
    return r.status, dict(r.getheaders()), d


def openssl(*a): return subprocess.run(["openssl", *a], capture_output=True, text=True)


def entra(clave, ctx, crear=None):
    """Crea la contraseña con el código, o entra con ella. Devuelve la galleta."""
    H = lambda k, m: __import__("hmac").new(k, m.encode(), hashlib.sha256).digest()
    xor = lambda a, b: bytes(x ^ y for x, y in zip(a, b)).hex()
    r = json.loads(pide("/api/reto", ctx, "POST", {})[2]); f = lambda c, s: hashlib.pbkdf2_hmac("sha256", c.encode(), s.encode(), r["vueltas"])
    if crear:
        sal = os.urandom(16).hex(); h, k = hashlib.sha256(f(clave, sal)).digest(), f(crear, "codigo"); t = xor(h, H(k, "tapar" + r["reto"]))
        x = pide("/api/crear", ctx, "POST", {"reto": r["reto"], "sal": sal, "tapada": t, "prueba": H(k, "crear" + r["reto"] + sal + t).hex()})
    else:
        k = f(clave, r["sal"]); x = pide("/api/entrar", ctx, "POST", {"reto": r["reto"], "prueba": xor(k, H(hashlib.sha256(k).digest(), "entrar" + r["reto"]))})
    return x[0], x[1].get("Set-Cookie", "")


e, g = entra("clave-de-prueba", None, codigo)
ok(e == 200 and "Secure" not in g and pide("/api/estado", Cookie=g.split(";")[0])[0] == 200, "sin https, todo como siempre")
huella = manda("https")
e, c, crt = pide("/tv-timer.crt")
ok(e == 200 and c["Content-Type"] == "application/x-x509-ca-cert" and hashlib.sha256(crt).hexdigest().upper() == huella, "la raiz se baja y su huella es la del TV")
raiz, hoja = dir_ / "raiz.pem", dir_ / "hoja.pem"
raiz.write_text(ssl.DER_cert_to_PEM_cert(crt)); hoja.write_text(ssl.get_server_certificate(("127.0.0.1", 9995)))
ctx = ssl.create_default_context(cafile=str(raiz))
ok(pide("/api/sesion", ctx)[0] == 200, "https con la direccion, verificando el certificado")
for x in (["-verify_hostname", NOMBRE], ["-verify_ip", "127.0.0.1"]):
    r = openssl("verify", "-x509_strict", "-purpose", "sslserver", "-CAfile", str(raiz), *x, str(hoja)); ok(r.returncode == 0, "openssl estricto: " + x[1] + r.stderr[:300])
r = openssl("x509", "-in", str(raiz), "-noout", "-text").stdout
ok("Name Constraints: critical" in r and "DNS:local" in r and "IP:192.168.0.0/255.255.0.0" in r and "pathlen:0" in r, "la raiz solo vale en casa")
# Con la clave de la raíz robada, un certificado para otra página no vale
(dir_ / "k.der").write_bytes(bytes.fromhex(manda("robada")))
openssl("pkey", "-inform", "DER", "-in", str(dir_ / "k.der"), "-out", str(dir_ / "k.pem"))
for quien, vale in (("DNS:www.google.com", False), ("IP:8.8.8.8", False), ("DNS:otro.local", True)):
    openssl("req", "-new", "-newkey", "ec", "-pkeyopt", "ec_paramgen_curve:P-256", "-nodes", "-keyout", str(dir_ / "x.key"), "-subj", "/CN=x", "-out", str(dir_ / "x.csr"))
    (dir_ / "x.ext").write_text("subjectAltName=" + quien)
    openssl("x509", "-req", "-in", str(dir_ / "x.csr"), "-CA", str(raiz), "-CAkey", str(dir_ / "k.pem"), "-CAcreateserial", "-days", "30", "-extfile", str(dir_ / "x.ext"), "-out", str(dir_ / "x.pem"))
    r = openssl("verify", "-CAfile", str(raiz), str(dir_ / "x.pem")); ok((r.returncode == 0) == vale and (vale or "permitted subtree violation" in r.stderr + r.stdout), "raiz robada, " + quien + ": " + ("vale" if vale else "no vale"))
viejo = ssl.create_default_context(cafile=str(raiz)); viejo.minimum_version = ssl.TLSVersion.TLSv1; viejo.maximum_version = ssl.TLSVersion.TLSv1_1; viejo.set_ciphers("ALL:@SECLEVEL=0")
try: pide("/api/sesion", viejo); mal = True
except (ssl.SSLError, OSError): mal = False
ok(not mal, "TLS 1.0 y 1.1 no")
# Sin cifrar queda solo la página que instala
ok([pide(x)[0] for x in ("/api/estado", "/api/ajustes", "/api/icono?app=x", "/api/hola")] == [403] * 4 and [pide("/api/" + x, None, "POST", {})[0] for x in ("reto", "entrar", "crear", "orden", "usar-pase")] == [403] * 5, "por http, ni entrar ni leer")
ok(b"seguro.js" in pide("/")[2] and b"seguro.js" in pide("/app.js")[2] and pide("/seguro.js")[0] == 200 and " https:;" in pide("/")[1]["Content-Security-Policy"], "por http, la pagina del certificado")
ok(b"app.js" in pide("/", ctx)[2] and " https:" not in pide("/", ctx)[1]["Content-Security-Policy"], "por https, la de siempre")
ok(pide("/api/hola", ctx)[1]["Cross-Origin-Resource-Policy"] == "cross-origin" and pide("/api/sesion", ctx)[1]["Cross-Origin-Resource-Policy"] == "same-origin", "solo el saludo se puede pedir desde fuera")
ok(pide("/api/sesion", ctx, Host="malo.com:9995")[0] == 421, "https con otro nombre no")
e, s = entra("clave-de-prueba", ctx); k = s.split(";")[0]
ok(e == 200 and s.startswith("__Host-tvtimer=") and "; Secure" in s and "HttpOnly" in s and "SameSite=Strict" in s, "la sesion no puede salir sin cifrar")
ok(pide("/api/estado", ctx, Cookie=k)[0] == 200 and pide("/api/estado", ctx, Cookie=k.replace("__Host-", ""))[0] == 401 and pide("/api/estado", Cookie=k)[0] == 403, "y solo vale por https")
# El router cambia la dirección: otra hoja con la misma raíz
ok(manda("https 192.168.1.77,10.0.0.8") == huella, "al cambiar la direccion, la raiz es la misma")
hoja.write_text(ssl.get_server_certificate(("127.0.0.1", 9995)))
ok(openssl("verify", "-CAfile", str(raiz), "-verify_ip", "192.168.1.77", str(hoja)).returncode == 0 and openssl("verify", "-CAfile", str(raiz), "-verify_ip", "10.0.0.8", str(hoja)).returncode == 0 and openssl("verify", "-CAfile", str(raiz), "-verify_ip", "127.0.0.1", str(hoja)).returncode != 0, "la hoja nueva es para las direcciones nuevas, por cable y wifi")
D.kill(); shutil.rmtree(dir_)
print(n, "pruebas de https correctas")
