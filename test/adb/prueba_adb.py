"""Comprueba Adb.java contra un TV simulado que verifica la firma y la clave como lo hace Android."""
import base64, os, pathlib, socket, struct, subprocess, sys, tempfile, threading
from cryptography.exceptions import InvalidSignature
from cryptography.hazmat.primitives import hashes
from cryptography.hazmat.primitives.asymmetric import padding, rsa, utils
R = pathlib.Path(__file__).resolve().parents[2]
N = lambda s: struct.unpack("<I", s)[0]


class TV(threading.Thread):
    def __init__(self, acepta=True, tls=False):
        super().__init__(daemon=True); self.acepta, self.tls, self.claves, self.pedidos, self.s = acepta, tls, [], 0, socket.create_server(("127.0.0.1", 0)); self.puerto = self.s.getsockname()[1]; self.start()
    def run(self):
        while True:
            c, _ = self.s.accept()
            try: self.atiende(c)
            except (ConnectionError, struct.error): pass
            finally: c.close()
    def lee(self, c):
        def ex(n):
            b = b""
            while len(b) < n:
                q = c.recv(n - len(b))
                if not q: raise ConnectionError
                b += q
            return b
        k, a, b, l, s, m = struct.unpack("<4s5I", ex(24)); d = ex(l)
        assert m == N(k) ^ 0xffffffff and s == sum(d)
        return k, a, b, d
    def manda(self, c, k, a, b, d=b""): c.sendall(struct.pack("<4s5I", k, a, b, len(d), sum(d), N(k) ^ 0xffffffff) + d)
    def atiende(self, c):
        k, v, _, d = self.lee(c); assert k == b"CNXN" and d.startswith(b"host::")
        if self.tls: self.manda(c, b"STLS", 0x01000000, 0); return
        while True:
            reto = os.urandom(20); self.manda(c, b"AUTH", 1, 0, reto)
            k, t, _, d = self.lee(c); assert k == b"AUTH"
            if t == 2:
                ok = False
                for p in self.claves:
                    try: p.verify(d, reto, padding.PKCS1v15(), utils.Prehashed(hashes.SHA1())); ok = True
                    except InvalidSignature: pass
                if ok: break
            else:
                self.pedidos += 1
                b = base64.b64decode(d.split(b" ")[0]); w, inv = struct.unpack("<2I", b[:8]); n = int.from_bytes(b[8:264], "little"); rr = int.from_bytes(b[264:520], "little"); e = N(b[520:524])
                assert (len(b), w, e) == (524, 64, 65537) and d.endswith(b"\0") and (inv * n + 1) % 2**32 == 0 and rr == pow(2, 4096, n)
                if not self.acepta:
                    import time; time.sleep(7); return
                self.claves.append(rsa.RSAPublicNumbers(e, n).public_key()); break
        self.manda(c, b"CNXN", 0x01000000, 4096, b"device::")
        while True:
            k, a, b, d = self.lee(c)
            if k != b"OPEN": continue
            self.manda(c, b"OKAY", 9, a)
            for t in ([b"AUTO_START: ", b"allow\n"] if b"appops" in d else [b"i" * 262144] * 32 if d.startswith(b"exec:screencap") else [b"x" * 4000] * 5):
                self.manda(c, b"WRTE", 9, a, t); r = self.lee(c); assert r[0] == b"OKAY"
            self.manda(c, b"CLSE", 9, a)


def corre(puerto, clave, *mas): return subprocess.run(["java", "-cp", R / "build/adb", "io.github.samueldedios.tvtimer.PruebaAdb", str(puerto), clave, *mas], capture_output=True, text=True).stdout.split("\n")[:-1]


with tempfile.TemporaryDirectory() as t:
    k = t + "/clave"; tv = TV()
    for _ in range(2):
        r = corre(tv.puerto, k)
        assert r == ["AUTO_START: allow", "20000"], r
    assert tv.pedidos == 1, "la segunda vez no debe volver a preguntar"
    assert corre(tv.puerto, k, "ver") == [f"imagen {262144 * 32}"] and tv.pedidos == 1, "la pantalla llega entera"
    otro = TV()
    assert corre(otro.puerto, k, "ver") == ["SinPermiso"] and otro.pedidos == 0, "sin permiso previo no debe mostrar el aviso"
    assert corre(TV(acepta=False).puerto, k)[0].startswith("SinPermiso")
    assert corre(TV(tls=True).puerto, k)[0].startswith("SinConexion")
    assert corre(1, k)[0].startswith("SinConexion")


class Terminal(TV):
    """Ejecuta de verdad lo que manda la app, con un pm, un settings y demás de mentira."""
    def __init__(self, resultado, acc="null", corta=False):
        self.d = pathlib.Path(tempfile.mkdtemp()); self.corta, self.trozo = corta, 0; b = self.d / "bin"; b.mkdir(); reg = self.d / "ordenes"; (self.d / "acc").write_text(acc)
        guiones = {"pm": f'sha256sum < "$3" | cut -c1-64 > {self.d}/recibido; sleep 1; echo "{resultado}"; echo "pm $1 $2" >> {reg}',
                   "settings": f'if [ $1 = get ]; then cat {self.d}/acc; else echo "settings $*" >> {reg}; fi'}
        for n in ("pm", "settings", "appops", "cmd", "am"):
            (b / n).write_text("#!/bin/sh\n" + guiones.get(n, f'echo "{n} $*" >> {reg}') + "\n"); (b / n).chmod(0o755)
        super().__init__()
    def atiende(self, c):
        self.lee(c); reto = os.urandom(20); self.manda(c, b"AUTH", 1, 0, reto); self.lee(c); self.manda(c, b"CNXN", 0x01000000, 4096, b"device::")
        while True:
            k, a, b, d = self.lee(c)
            if k != b"OPEN": continue
            tipo, o = d.rstrip(b"\0").decode().split(":", 1); o = o.replace("/data/local/tmp", str(self.d)); self.manda(c, b"OKAY", 9, a)
            amb = dict(os.environ, PATH=f"{self.d}/bin:" + os.environ["PATH"])
            if tipo == "exec":
                p = subprocess.Popen(["sh", "-c", o], stdin=subprocess.PIPE, env=amb)
                while True:
                    k, _, _, d = self.lee(c)
                    if k == b"CLSE": break
                    self.trozo = max(self.trozo, len(d)); p.stdin.write(d); self.manda(c, b"OKAY", 9, a)
                p.stdin.close(); p.wait(); self.manda(c, b"CLSE", 9, a); continue
            # En su propio grupo: al cerrarse la conexión, Android manda HUP a lo que quede.
            p = subprocess.Popen(["sh", "-c", o], stdout=subprocess.PIPE, env=amb, start_new_session=True); r = p.communicate(timeout=20)[0]
            if self.corta and "pm install" in o:
                import signal, time
                time.sleep(.3); os.killpg(p.pid, signal.SIGHUP); return
            if r: self.manda(c, b"WRTE", 9, a, r); self.lee(c)
            self.manda(c, b"CLSE", 9, a)
    def ordenes(self):
        import time; time.sleep(2); return (self.d / "ordenes").read_text().split("\n")[:-1]


import shutil
with tempfile.TemporaryDirectory() as t:
    k = t + "/clave"; mio = "a.b/a.b.BloqueoService"
    def activa(acc): return ["pm install -r", "appops set a.b ACCESS_RESTRICTED_SETTINGS allow", "settings put secure enabled_accessibility_services " + acc, "settings put secure accessibility_enabled 1", "cmd notification allow_listener a.b/a.b.Avisos", "am start -n a.b/.MainActivity"]
    for acc, queda, corta in (("null", mio, False), ("", mio, True), ("otra/otra.Lector", "otra/otra.Lector:" + mio, True), (mio + ":otra/x", mio + ":otra/x", False)):
        tv = Terminal("Success", acc, corta); r = corre(tv.puerto, k, "instalar", "1000003")
        assert r == (["se cortó"] if corta else ["[]"]), (acc, r)
        assert tv.ordenes() == activa(queda), (acc, (tv.d / "ordenes").read_text())
        assert tv.trozo == 4096 and not (tv.d / "tvtimer.apk").exists(), "respeta el tope del TV y no deja copias"
        assert (tv.d / "recibido").read_text().strip() == corre(1, k, "huella", "1000003")[0], "el APK llega igual"; shutil.rmtree(tv.d)
    tv = Terminal("Failure [INSTALL_FAILED_X]"); r = corre(tv.puerto, k, "instalar", "5000")
    assert r == ["[Failure [INSTALL_FAILED_X]]"] and tv.ordenes() == ["pm install -r"], "si no se instala, no toca los permisos"
    shutil.rmtree(tv.d)
print("todas las funciones: copia, instala, sobrevive al cierre de la app y respeta otros servicios de accesibilidad")
print("depuración local: conecta, firma, pide permiso una sola vez y lee respuestas")
