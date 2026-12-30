"""El servidor del control web de verdad, con un TV simulado: entrada, sesiones y peticiones hostiles."""
import re, hashlib, hmac, json, os, pathlib, shutil, socket, subprocess, sys, tempfile, time

CP, RAIZ = sys.argv[1], pathlib.Path(__file__).resolve().parents[2]
dir_ = tempfile.mkdtemp()
D = subprocess.Popen(["java", "-Djava.awt.headless=true", "-cp", CP, "io.github.samueldedios.tvtimer.Demo", dir_, "0", "lleno", "fijo"],
                     stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.DEVNULL, text=True, cwd=RAIZ)
puerto, codigo = D.stdout.readline().split()
puerto, n = int(puerto), 0


def manda(x):
    D.stdin.write(x + "\n"); D.stdin.flush()
    return D.stdout.readline().strip()


def crudo(b, espera=12):
    s = socket.create_connection(("127.0.0.1", puerto), espera)
    s.sendall(b)
    r = b""
    try:
        while x := s.recv(65536): r += x
    except OSError: pass
    s.close()
    return r


def pide(ruta, cuerpo=None, galleta=None, host=None, origen=None, marca=True, metodo=None):
    c = f"{metodo or ('GET' if cuerpo is None else 'POST')} {ruta} HTTP/1.1\r\nHost: {host or f'127.0.0.1:{puerto}'}\r\n"
    if galleta: c += f"Cookie: otra=1; tvtimer={galleta}\r\n"
    if origen: c += f"Origin: {origen}\r\n"
    d = b"" if cuerpo is None else (cuerpo if isinstance(cuerpo, str) else json.dumps(cuerpo)).encode()
    if cuerpo is not None: c += f"Content-Length: {len(d)}\r\n" + ("X-TVTimer: 1\r\n" if marca else "")
    r = crudo(c.encode() + b"\r\n" + d)
    cab, _, resto = r.partition(b"\r\n\r\n")
    return int(cab.split()[1]) if cab else 0, cab.decode("latin1"), resto


def ok(x, s):
    global n
    if not x:
        print("FALLA", s); D.kill(); sys.exit(1)
    n += 1; print("OK ", s)


H = lambda k, m: hmac.new(k, m.encode(), hashlib.sha256).digest()
xor = lambda a, b: bytes(x ^ y for x, y in zip(a, b))
galleta = lambda cab: cab.split("tvtimer=")[1].split(";")[0]


def reto(): return json.loads(pide("/api/reto", {})[2])


def crear(clave, cod):
    r, sal = reto(), os.urandom(16).hex()
    h = hashlib.sha256(hashlib.pbkdf2_hmac("sha256", clave.encode(), sal.encode(), r["vueltas"])).digest()
    k = hashlib.pbkdf2_hmac("sha256", cod.encode(), b"codigo", r["vueltas"])
    tapada = xor(h, H(k, "tapar" + r["reto"])).hex()
    return pide("/api/crear", {"reto": r["reto"], "sal": sal, "tapada": tapada, "prueba": H(k, "crear" + r["reto"] + sal + tapada).hex()})


def prueba(clave):
    r = reto()
    k = hashlib.pbkdf2_hmac("sha256", clave.encode(), r["sal"].encode(), r["vueltas"])
    return {"reto": r["reto"], "prueba": xor(k, H(hashlib.sha256(k).digest(), "entrar" + r["reto"])).hex()}


# Sin sesión
privadas = ["estado", "ajustes", "calendario", "historial?dia=1", "estadisticas?dias=7", "captura?id=1", "icono?app=a", "vivo"]
ok(all(pide("/api/" + x)[0] == 401 for x in privadas), "sin sesion no se lee nada")
ok(pide("/api/orden", {"que": "bloquear"})[0] == 401, "sin sesion no se ordena nada")
c, cab, b = pide("/")
ok(b"manifest.webmanifest" in b and "manifest-src 'self'; worker-src 'self'" in str(cab), "instalar: la pagina lleva su manifiesto")
m_ = json.loads(pide("/manifest.webmanifest")[2])
ok(m_["display"] == "standalone" and {i["purpose"] for i in m_["icons"]} == {"any", "maskable"} and all(pide("/" + i["src"])[0] == 200 for i in m_["icons"]) and pide("/icono-180.png")[0] == 200, "instalar: los iconos existen")
sw_ = pide("/sw.js")[2].decode()
ok("'/api/'" in sw_ and all(pide(r)[0] == 200 for r in re.findall(r"'(/[a-z-]*(?:\.[a-z]+)?)'", sw_.split("];")[0])), "instalar: lo que se guarda sin conexion existe, y nunca lo de api")
ok(c == 200 and b"<div id=\"raiz\">" in b and "default-src 'none'" in cab and "no-store" in cab, "la pagina llega con sus protecciones")
ok(all(pide(x)[0] == 404 for x in ["/../AndroidManifest.xml", "/web/app.js", "/%2e%2e/x", "/registro.txt", "/app.js/", "//etc/passwd"]), "no se puede pedir otro archivo")
# Crear la contraseña
ok(json.loads(pide("/api/entrar", {"reto": "a", "prueba": "b"})[2])["error"] == "sin_clave", "aun no hay clave")
ok(crear("lima-2026-tele", "AAAAAAAA")[0] == 403, "codigo equivocado")
c, cab, _ = crear("lima-2026-tele", codigo)
s1 = galleta(cab)
ok(c == 200 and "HttpOnly" in cab and "SameSite=Strict" in cab and len(s1) == 64, "crear la clave abre sesion")
ok(crear("otra-clave-mas", codigo)[0] == 409, "el codigo sirve una sola vez")
ok(pide("/api/estado", galleta=s1)[0] == 200 and pide("/api/estado", galleta="0" * 64)[0] == 401, "la sesion vale y una inventada no")
# Entrar
p = prueba("lima-2026-tele")
c, cab, _ = pide("/api/entrar", p)
s2 = galleta(cab)
ok(c == 200 and s2 != s1, "entrar con la clave")
ok(pide("/api/entrar", p)[0] == 403, "repetir una respuesta copiada no sirve")
ok(pide("/api/entrar", prueba("lima-2026-tele"))[0] == 200, "acertar borra los errores")
ok([pide("/api/entrar", prueba("mala" + str(i)))[0] for i in range(3)] == [403, 403, 429], "tres errores")
ok(pide("/api/entrar", prueba("lima-2026-tele"))[0] == 429, "y ni la clave correcta entra durante la espera")
ok(pide("/api/estado", galleta=s1)[0] == 200, "las sesiones abiertas siguen")
# Peticiones desde otra página
o = {"que": "bloquear"}
ok(pide("/api/orden", o, s1, marca=False)[0] == 403, "sin la cabecera propia se rechaza")
ok(pide("/api/orden", o, s1, origen="http://malo.example")[0] == 403, "otro origen se rechaza")
ok(pide("/api/estado", galleta=s1, host="malo.example")[0] == 421, "un nombre ajeno apuntado al TV se rechaza")
ok(pide("/api/orden", galleta=s1)[0] == 404 and pide("/api/estado", galleta=s1, metodo="PUT")[0] == 405, "leer no ordena")
# Con sesión
ok(pide("/api/orden", o, s1, origen=f"http://127.0.0.1:{puerto}")[0] == 200, "bloquear")
e = json.loads(pide("/api/estado", galleta=s1)[2])
ok(e["bloqueo"] == "manual" and e["abre"] == -1, "el estado lo refleja")
ok(pide("/api/orden", {"que": "conceder", "min": -1}, s1)[0] == 200 and json.loads(pide("/api/estado", galleta=s1)[2])["bloqueo"] == "ninguno", "desbloquear")
st = json.loads(pide("/api/estadisticas?dias=31", galleta=s1)[2])
ok(len(st["dias"]) == 31 and sum(st["horas"]) == sum(sum(d["apps"].values()) for d in st["dias"]), "las horas suman lo mismo que los dias")
ok(json.loads(pide(f"/api/historial?dia={e['dia']}", galleta=s1)[2])["tramos"], "historial de hoy")
ok(pide(f"/api/captura?id={e['foto']}", galleta=s1)[2][:2] == b"\xff\xd8" and pide("/api/icono?app=demo.cuentos", galleta=s1)[2][:4] == b"\x89PNG", "imagenes")
ok(all(pide("/api/" + x, galleta=s1)[0] in (400, 404) for x in ["captura?id=../../x", "captura?id=", "icono?app=../x", "historial?dia=x", "historial", "estadisticas?dias=1000", "estadisticas?dias=-1", "nada"]), "parametros raros")
ok(all(pide("/api/orden", x, s1)[0] == 400 for x in ["{" * 5000, "[" * 9000, "{", "nada"]), "JSON roto o muy anidado")
# Contador del día en cero, sin perder estadísticas
a, sa = json.loads(pide("/api/estado", galleta=s1)[2]), pide("/api/estadisticas?dias=31", galleta=s1)[2]
c = pide("/api/orden", {"que": "ponerEnCero"}, s1)[0]
b = json.loads(pide("/api/estado", galleta=s1)[2])
ok(c == 200 and a["usadoTv"] > 0 and b["usadoTv"] == 0 and b["apps"] == [] and b["vistoTv"] == a["usadoTv"], "contador del dia en cero")
ok(pide("/api/estadisticas?dias=31", galleta=s1)[2] == sa, "las estadisticas no cambian al ponerlo en cero")
# Suspender la protección
est = lambda g=None: json.loads(pide("/api/estado", galleta=g or s1)[2])
def orden_(m): return pide("/api/orden", {"que": "candado", "min": m}, s1)[0]
def est(): return json.loads(pide("/api/estado", galleta=s1)[2])
ok(orden_(15) == 200 and est()["candado"] and est()["bloqueo"] == "manual" and 14 * 60000 < est()["abre"] - est()["ahora"] <= 15 * 60000, "candado: por un tiempo")
ok(orden_(0) == 200 and est()["candado"] and est()["abre"] == -1 and orden_(-1) == 400 and orden_(721) == 400, "candado: hasta que se quite, y solo tiempos validos")
ok(pide("/api/orden", {"que": "conceder", "min": -1}, s1)[0] == 200 and not est()["candado"] and est()["bloqueo"] == "ninguno", "candado: se quita desde la web")
def hora_(**x): return pide("/api/orden", {"que": "hora", **x}, s1)[0]
def ho(): return json.loads(pide("/api/ajustes", galleta=s1)[2])["hora"]
ok(hora_(servidor="192.168.88.1") == 200 and ho()["servidor"] == "192.168.88.1" and hora_(servidor="a b") == 400 and hora_(servidor="") == 200, "hora: servidor propio, y vacio los publicos")
ok(hora_(zona="Europe/Madrid") == 200 and ho()["nombreZona"].startswith("Madrid (GMT+") and hora_(zona="Luna/Mar") == 400 and hora_(zona="") == 200, "hora: zona")
ok(hora_(manual="2027-01-05T08:30") == 200 and [hora_(manual=x) for x in ("1999-01-01T00:00", "ayer", "2027-13-40T00:00")] == [400] * 3 and hora_() == 400, "hora: puesta a mano")
ok(pide("/api/orden", {"que": "abrirTvTimer"}, s1)[0] == 200, "control remoto: abrir TV Timer")
pide("/api/orden", {"que": "bloquear"}, s1)
c = pide("/api/orden", {"que": "suspender", "activo": True}, s1)[0]
b = est()
ok(c == 200 and b["bloqueo"] == "ninguno" and b["suspendida"] - b["ahora"] == 180 * 60000, "suspender quita el bloqueo por 3 horas")
pide("/api/orden", {"que": "suspender", "activo": False}, s1)
ok(est()["suspendida"] == 0 and pide("/api/orden", {"que": "suspender", "activo": 1}, s1)[0] == 400, "reanudar, y valor raro")
ok([pide("/api/orden", {"que": "ajustes", "suspension": x}, s1)[0] for x in (45, 0, 721, "60")] == [200, 400, 400, 400] and est()["suspension"] == 45, "suspender: el tiempo se configura")
# Configuración completa desde la web (3.39)
orden = lambda g=s1, **x: pide("/api/orden", x, g)[0]
aju = lambda: json.loads(pide("/api/ajustes", galleta=s1)[2])
a = aju()
ok(set(a["opciones"]) == {"cronometro", "alEncender", "acceso", "nivelReto", "intro", "tema", "colorTv", "claroDesde", "oscuroDesde", "reposo", "modoCanales", "ingreso", "modoHijos", "ninoSolo", "padreCada", "datosTv", "colegio", "unidad", "horaDe", "formatoHora", "enEspera"} and len(a["perfiles"]) == 3, "ajustes: estan todos los de la app")
topes = {"cronometro": 2, "alEncender": 2, "acceso": 2, "nivelReto": 1, "intro": 1, "tema": 2, "colorTv": 3, "claroDesde": 1439, "oscuroDesde": 1439, "reposo": 10, "modoCanales": 2, "ingreso": 1, "modoHijos": 1, "ninoSolo": 1, "padreCada": 120, "datosTv": 1, "colegio": 1, "unidad": 1, "horaDe": 2, "formatoHora": 1}
ok(all(orden(que="opcion", cual=k, valor=v) == 200 and aju()["opciones"][k] == v for k, t in topes.items() for v in (t, 0)), "opcion: cada una se guarda")
ok(all(orden(que="opcion", cual=k, valor=v) == 400 for k, t in topes.items() for v in (t + 1, -1, "x", None)) and orden(que="opcion", cual="reposo", valor=3) == 400 and orden(que="opcion", cual="pin", valor=1) == 400, "opcion: fuera de rango o desconocida se rechaza")
for i in range(3): orden(que="perfil", cual=i); ok(aju()["perfil"] == i and aju()["sesion"] == a["perfiles"][i][0], f"configuracion rapida {i + 1}")
ok(orden(que="perfil", cual=3) == 400 and orden(que="ajustes", sesion=25) == 200 and aju()["perfil"] == -1, "configuracion rapida: cambiar un valor la deja a mano")
ok(orden(que="ajustes", juntas=not a["juntas"], idioma="pt") == 200 and (aju()["juntas"], aju()["idioma"]) == (not a["juntas"], "pt"), "cuentas juntas e idioma")
ok([orden(que="ajustes", **x) for x in ({"idioma": "../x"}, {"juntas": 1})] == [400] * 2 and aju()["idioma"] == "pt", "y sus valores raros")
D7, C7 = [420] * 7, [1230] * 7
ok(orden(que="ajustes", desde=D7, cierra=C7) == 200 and (aju()["desde"], aju()["cierra"]) == (D7, C7) and est()["conHorario"], "horario permitido de cada dia")
ok([orden(que="ajustes", **x) for x in ({"desde": [420] * 6}, {"cierra": [1441] * 7}, {"desde": [-1] * 7}, {"desde": [1230] * 7}, {"cierra": [420] * 7}, {"cierra": ["1230"] * 7})] == [400] * 6 and (aju()["desde"], aju()["cierra"]) == (D7, C7), "horario: no acepta uno que cierre antes de abrir ni valores raros")
ok(orden(que="ajustes", desde=[0] * 7, cierra=[1440] * 7) == 200 and not est()["conHorario"], "horario: se puede quitar, y la pagina lo sabe")
orden(que="ajustes", desde=a["desde"], cierra=a["cierra"])
orden(que="ajustes", juntas=a["juntas"], idioma=a["idioma"])
hijo = lambda cual, nombre, quien=0, color=0: orden(que="hijo", cual=cual, nombre=nombre, quien=quien, color=color)
ok(hijo(0, " Ana <b> ", 1, 7) == 200 and aju()["hijos"][0] == {"nombre": "Ana b", "quien": 1, "color": 7}, "hijos: nombre limpio, personaje y color guardados")
ok([hijo(4, "Z"), hijo(3, "Z"), hijo(-1, "Z"), hijo("0", "Z"), hijo(0, "Z", 2), hijo(0, "Z", 0, 8), hijo(0, "Z", 0, None)] == [400] * 7 and aju()["hijos"][0]["nombre"] == "Ana b", "hijos: sin huecos ni valores raros")
ok([hijo(2, "Leo", 0, 2), hijo(3, "Eva", 1, 3), hijo(4, "Uno mas")] == [200, 200, 400] and len(aju()["hijos"]) == 4, "hijos: se agregan hasta cuatro")
ok([orden(que="quitarHijo", cual=x) for x in (4, -1, 3, 2, 2)] == [400, 400, 200, 200, 400] and len(aju()["hijos"]) == 2 and est()["despierto"] > 0, "hijos: se quitan")
ok(orden(que="opcion", cual="padreCada", valor=45) == 400, "padre: cada cuanto se pregunta, solo de la lista")
hijo(0, "Mateo")
# Configuración en un archivo (3.41)
c, cab, b = pide("/api/exportar-configuracion", galleta=s1); cfg = json.loads(b)
ok(c == 200 and 'filename="configuracion-' in cab and cfg["hijos"][1] == {"nombre": "Lucía", "personaje": "osita", "color": "rosado"} and cfg["tiempo_de_tv"]["sabado"] == 180, "configuracion: se exporta con nombres claros")
ok(list(cfg)[:6] == ["formato", "version", "app", "tv", "ayuda", "hijos"] and list(cfg["tiempo_de_tv"])[0] == "lunes" and b'\n    {"nombre": "Mateo", "personaje": "gato", "color": "azul"},\n' in (b if isinstance(b, bytes) else b.encode()), "configuracion: en orden y un hijo por linea")
ok(pide("/api/exportar-configuracion")[0] == 401 and pide("/api/importar-configuracion", cfg)[0] in (0, 400, 401), "configuracion: exige sesion")
sube = lambda x: (lambda r: (r[0], json.loads(r[2])))(pide("/api/importar-configuracion", x, s1))
antes = aju(); ok(sube(cfg)[0] == 200 and aju() == antes, "configuracion: importar lo mismo no cambia nada")
F = {"formato": "tvtimer-configuracion"}
ok(sube({**F, "hijos": [{"nombre": "Ana"}, {"nombre": "Leo", "personaje": "Gato", "color": "Rojo"}]})[0] == 200 and aju()["hijos"] == [{"nombre": "Ana", "quien": 0, "color": 0}, {"nombre": "Leo", "quien": 0, "color": 5}] and aju()["tv"] == antes["tv"], "configuracion: un archivo con solo una parte")
ok(sube({**F, "tiempo_de_tv": "Sin límite", "hora_de_dormir": {"viernes": {"duerme": "21:30", "despierta": "8:00"}, "domingo": "no"}, "el_dia_se_reinicia": "05:00", "pantalla": {"tema": "Oscuro", "claro_desde": "06:30"}, "apps": [{"nombre": "Youtube", "permitida": False, "tiempo": 45}, {"nombre": "No existe", "tiempo": 10}], "solo_apps_permitidas": True})[1]["faltan"] == ["No existe"], "configuracion: apps por su nombre, y avisa las que faltan")
x = aju(); y = next(a_ for a_ in x["apps"] if a_["nombre"] == "YouTube")
ok(x["tv"] == [-1] * 7 and x["cierra"][4] == 1290 and x["desde"][5] == 480 and x["cierra"][6] == 1440 and x["opciones"]["tema"] == 2 and x["opciones"]["claroDesde"] == 390 and y["limite"] == [45] * 7 and not y["permitida"] and x["soloPermitidas"], "configuracion: horas, dias y palabras con tilde o mayuscula")
ok(sube({**F, "horario_permitido": {"lunes": {"desde": "07:15", "hasta": "24:00"}, "martes": "Todo el día"}})[0] == 200 and aju()["desde"][:2] == [435, 0] and aju()["cierra"][:2] == [1440, 1440] and aju()["cierra"][4] == 1290, "configuracion: horario por dia; lo que falta no cambia")
x = aju(); y = next(a_ for a_ in x["apps"] if a_["nombre"] == "YouTube")
malos = [({"hijos": [{"nombre": "A", "color": "fucsia"}]}, "hijos 1, color"), ({"hijos": [{"nombre": ""}] * 5}, "hijos"), ({"hijos": [{"nmbre": "A"}]}, "hijos 1, nmbre"), ({"tiempo_de_tv": {"lunes": 60}}, "tiempo_de_tv"), ({"tiempo_de_tv": -5}, "tiempo_de_tv"), ({"hora_de_dormir": {"viernes": {"duerme": "25:00", "despierta": "07:00"}}}, "hora_de_dormir, viernes, duerme"), ({"horario_permitido": {"lunes": {"desde": "20:00", "hasta": "07:00"}}}, "horario_permitido, lunes"), ({"horario_permitido": {"lunes": "nunca"}}, "horario_permitido, lunes"), ({"pantalla": {"atenuar_en_minutos": 3}}, "pantalla, atenuar_en_minutos"), ({"otra": 1}, "otra"), ({"apps": [{"paquete": "../x"}]}, "apps 1, paquete"), ({"youtube": {"sesion_minutos": 0}}, "youtube, sesion_minutos")]
for m, d in malos:
    r = sube({**F, "proteccion": {"acceso_de_adultos": "operacion"}, "tiempo_de_tv": 30, **m}); ok(r[0] == 400 and r[1]["donde"] == d and aju() == x, f"configuracion mala, no cambia nada: {d}")
ok([sube(m)[1]["error"] for m in ({}, {"formato": "tvtimer-historial"}, {**F, "version": 3}, {**F, "hijos": [[[[[[[[1]]]]]]]]})] == ["archivo_config", "archivo_config", "archivo_nuevo", "archivo_config"], "configuracion: otro archivo, uno mas nuevo o uno raro")
ok(sube(cfg)[0] == 200 and aju() == antes, "configuracion: volver a la copia deja todo igual")
ok(orden(que="permitir", app="demo.juegos", si=False) == 200 and [a_["app"] for a_ in aju()["apps"] if not a_["permitida"]] == ["demo.juegos"] and orden(que="permitir", app="no.esta", si=True) == 400 and orden(que="permitirTodas", si=False) == 200 and aju()["soloPermitidas"] and not any(a_["permitida"] for a_ in aju()["apps"]) and orden(que="permitirTodas") == 200 and not aju()["soloPermitidas"], "apps permitidas: marcar una, ninguna y todas")
ok(orden(que="ciudad", nombre="Cusco") == 200 and aju()["ciudad"] == "Cusco" and orden(que="ciudad", nombre="x" * 61) == 400 and orden(que="ciudad", nombre="") == 200 and aju()["clima"] == "", "temperatura: poner y quitar la ciudad")
canal = a["canales"][0]
ok(orden(que="canal", canal=canal["canal"], marcado=not canal["marcado"]) == 200 and aju()["canales"][0]["marcado"] != canal["marcado"] and orden(que="canal", canal="Uno que no se vio", marcado=True) == 400, "canales: se marcan solo los vistos en el TV")
ay = {i: json.loads(pide("/api/ayuda?idioma=" + i, galleta=s1)[2]) for i in ("es", "en", "pt")}
ok(all(x["version"] and x["permisos"] and x["novedades"] for x in ay.values()) and pide("/api/ayuda?idioma=xx", galleta=s1)[0] == 400, "ayuda en los tres idiomas")
ok(all([d[0] for d in x["dispositivo"]][:2] == ["modelo", "android"] and all(len(d) == 3 and all(d) for d in x["dispositivo"]) for x in ay.values()), "ayuda: datos del dispositivo")
ok(not any(k in json.dumps([ay, aju()]).lower() for k in ('"pin"', '"clave"', '"token"', '"secreto"')), "ni el PIN ni las claves salen por la web")
ok(json.loads(pide("/api/registro", galleta=s1)[2])["lineas"] and orden(que="borrarRegistro") == 200 and len(json.loads(pide("/api/registro", galleta=s1)[2])["lineas"]) <= 1, "registro: se lee y se borra")
ok(orden(que="probar") == 200 and orden(que="sesionCero") == 200 and orden(que="ajustes", ciclo=False) == 200 and orden(que="probar") == 400 and orden(que="ajustes", ciclo=True) == 200, "probar el bloqueo y sesion en cero")
ok(all(pide("/api/" + x)[0] == 401 for x in ("registro", "ayuda?idioma=es", "ajustes")) and orden(g=None, que="perfil", cual=0) == 401, "y todo exige sesion")
ok(all(pide("/" + x)[0] == 200 for x in ("configuracion.js", "ayuda.js", "app.js", "remoto.js")), "la pagina llega completa")
# Nombre del TV
ses = json.loads(pide("/api/sesion")[2])
ok(ses["nombre"] == "TV Sala" and ses["red"] == "tv-sala.local", "nombre: se ve al entrar")
ok(all(pide("/api/estado", galleta=s1, host=x)[0] == 200 for x in ["tv-sala.local", "TV-Sala.local:9994", "tv-sala.lan"]), "nombre: abre por la direccion fija")
ok(all(pide("/api/estado", galleta=s1, host=x)[0] == 421 for x in ["tv-sala.com", "tv-sala.local.malo.example", "otra.local", "xtv-sala.local"]), "nombre: otro nombre se rechaza")
ok(pide("/api/orden", {"que": "ajustes", "nombre": 'TV "Niños" <b>\\'}, s1)[0] == 200 and json.loads(pide("/api/sesion")[2])["red"] == "tv-ninos-b.local", "nombre: se limpia lo que no es letra ni numero")
usu = lambda x: (pide("/api/orden", {"que": "ajustes", "usuario": x}, s1)[0], json.loads(pide("/api/sesion")[2])["usuario"])
ok(ses["usuario"] == "admin" and usu("Samuel") == (200, "Samuel") and usu('a@b.pe"<') == (200, "a@b.pe") and usu(" ") == (200, "admin") and usu(5)[0] in (200, 400), "usuario: se cambia, se limpia y queda guardado")
ok(pide("/api/orden", {"que": "ajustes", "usuario": "x"})[0] == 401, "usuario: cambiarlo exige sesion")
ok(pide("/api/pase", {})[0] == 401, "pase: exige sesion")
z = json.loads(pide("/api/pase", {}, s1)[2])
c, cab, _ = pide("/api/usar-pase", z)
ok(c == 200 and pide("/api/estado", galleta=galleta(cab))[0] == 200 and pide("/api/usar-pase", z)[0] == 403, "pase: abre sesion una sola vez")
ok(pide("/api/usar-pase", {"pase": "0" * 64})[0] == 403, "pase: uno inventado no sirve")
# Copia del historial
c, cab, b = pide("/api/exportar", galleta=s1)
copia = json.loads(b)
ok(c == 200 and 'filename="historial-' in cab and copia["formato"] == "tvtimer-historial" and len(copia["dias"]) == 28, "exportar: todos los dias con uso, como descarga")
ok(pide("/api/exportar")[0] == 401 and pide("/api/importar", copia)[0] in (0, 400, 401), "copia: exige sesion")
imp = lambda x: (lambda r: (r[0], json.loads(r[2])))(pide("/api/importar", x, s1))
antes = pide("/api/estadisticas?dias=31", galleta=s1)[2]
ok(imp(copia) == (200, {"nuevos": 0, "completados": 0, "iguales": 28}) and pide("/api/estadisticas?dias=31", galleta=s1)[2] == antes, "importar lo mismo no cambia nada")
pide("/api/orden", {"que": "borrarHistorial"}, s1)
ok(not json.loads(pide("/api/exportar", galleta=s1)[2])["dias"], "borrar deja la copia vacia")
ok({x[6] for d in copia["dias"] for x in d.get("tramos", []) if x[2] == "u"} == {"Mateo", "Lucía", ""}, "exportar: lleva quien inicio")
r = imp(copia)
igual = lambda a, b: all(json.loads(a)[k] == json.loads(b)[k] for k in ("dias", "horas", "nombres", "canales"))
ok(r[1]["nuevos"] == 28 and igual(pide("/api/estadisticas?dias=31", galleta=s1)[2], antes), "importar en un TV vacio lo recupera entero")
vie = json.loads(json.dumps(copia)); [x.pop() for d in vie["dias"] for x in d.get("tramos", [])]
pide("/api/orden", {"que": "borrarHistorial"}, s1); ok(imp(vie)[1]["nuevos"] == 28, "importar un archivo de antes de la 3.40, sin nombres")
pide("/api/orden", {"que": "borrarHistorial"}, s1); imp(copia)
hoy = copia["dias"][-1]["dia"]
viejo = {**copia, "nombres": {"app.vieja": 'Mi "app" <b>'}, "dias": [{"dia": hoy - k, "apps": {"app.vieja": 3600000}, "horas": [0] * 20 + [3600000] + [0] * 3, "bloqueos": 1} for k in range(40, 400)]}
r, st = imp(viejo), json.loads(pide("/api/estadisticas?dias=365", galleta=s1)[2])
ok(r[1]["nuevos"] == 360 and st["nombres"]["app.vieja"] == "Mi app b" and sum("app.vieja" in d["apps"] for d in st["dias"]) == 325, "importar dias de hace un anio, con el nombre de una app que ya no esta")
cal = json.loads(pide("/api/calendario", galleta=s1)[2])["dias"]
ok(len(cal) == 388 and cal[str(hoy - 40)] == 3600000 and {str(d["dia"]) for d in copia["dias"]} <= set(cal) and str(hoy - 35) not in cal, "calendario: todos los dias con informacion y ninguno mas")
x = json.loads(pide(f"/api/historial?dia={hoy - 40}", galleta=s1)[2]); ok(not x["tramos"] and x["resumen"]["apps"] == {"app.vieja": 3600000} and x["resumen"]["bloqueos"] == 1 and x["nombres"]["app.vieja"] == "Mi app b", "historial: de un dia viejo queda el resumen")
ok("resumen" not in json.loads(pide(f"/api/historial?dia={hoy}", galleta=s1)[2]) and "resumen" not in json.loads(pide(f"/api/historial?dia={hoy - 35}", galleta=s1)[2]), "historial: sin resumen si hay detalle o no hay nada")
menos = {**viejo, "dias": [{**viejo["dias"][0], "apps": {"app.vieja": 60000}}, {**viejo["dias"][1], "apps": {"app.vieja": 7200000}}]}
ok(imp(menos)[1] == {"nuevos": 0, "completados": 1, "iguales": 1}, "importar: de un dia repetido queda el que tiene mas tiempo")
foto_ = pide("/api/exportar", galleta=s1)[2]
def mal(f):
    x = json.loads(json.dumps(copia)); f(x); return imp(x)[0]
malos = [lambda x: x.update(formato="otro"), lambda x: x.update(version=9), lambda x: x["dias"][0].update(dia="1"), lambda x: x["dias"][0].update(horas=[1]), lambda x: x["dias"][3]["apps"].update({"../x": 1}),
         lambda x: x["dias"][3]["apps"].update({"a": -5}), lambda x: x["dias"][3]["apps"].update({"a": 9e9}), lambda x: x["dias"][27]["tramos"][0].__setitem__(0, 5), lambda x: x["dias"][27]["tramos"][0].__setitem__(2, "z"), lambda x: x.pop("nombres")]
ok(all(mal(f) == 400 for f in malos) and all(imp(x)[0] == 400 for x in ["{", "[]", "[" * 90000, '{"formato":' * 9000]) and pide("/api/exportar", galleta=s1)[2] == foto_, "importar un archivo malo no cambia nada")
ok(pide("/api/estadisticas?dias=31&antes=31", galleta=s1)[0] == 200 and pide("/api/estadisticas?dias=31&antes=-1", galleta=s1)[0] == 400, "estadisticas del periodo anterior")
# Apagar
ok(pide("/api/apagar", {})[0] == 401 and pide("/api/apagar", {}, s1)[0] == 200 and est()["enUso"] is False, "apagar: deja el TV en espera")
def tecla(x, **k): return pide("/api/tecla", {"tecla": x}, **({"galleta": s1} | k))
ok(json.loads(tecla("ok")[2])["error"] == "tv_apagado", "control remoto: con el TV apagado no manda nada")
ok(pide("/api/encender", {})[0] == 401 and pide("/api/encender", {}, s1, marca=False)[0] == 403 and pide("/api/encender", {}, s1)[0] == 200 and est()["enUso"] is True, "encender: exige sesion y cabecera")
ok(tecla("ok", galleta=None)[0] == 401 and tecla("ok", marca=False)[0] == 403 and pide("/api/tecla", galleta=s1)[0] == 404, "control remoto: exige sesion, cabecera y POST")
ok(all(tecla(x)[0] == 200 for x in "arriba abajo izquierda derecha ok atras inicio menu subir bajar silencio reproducir".split()), "control remoto: todos los botones")
ok(all(tecla(x)[0] == 400 for x in ("7", "", "26", "OK", 19, None, ["ok"], "ok; reboot")) and pide("/api/tecla", "{", s1)[0] == 400, "control remoto: ni numeros, ni codigos, ni ordenes")
# Reinicio
ok(pide("/api/reiniciar", {})[0] == 401 and pide("/api/reiniciar", {}, s1, marca=False)[0] == 403 and pide("/api/reiniciar", galleta=s1)[0] == 404, "reiniciar: exige sesion, cabecera y POST")
ok(json.loads(pide("/api/reiniciar", {}, s1)[2])["error"] == "sin_adb", "reiniciar: avisa si la depuracion esta apagada")
manda("adb")
ok(pide("/api/reiniciar", {}, s1)[0] == 200, "reiniciar")
# Vista en vivo
ok(json.loads(pide("/api/vivo", galleta=s1)[2])["error"] == "vivo_no", "en vivo: apagada al inicio")
c = pide("/api/orden", {"que": "vivo", "activo": True}, s1)[0]
r = pide("/api/vivo", galleta=s1)
ok(c == 200 and r[2][:2] == b"\xff\xd8" and "no-store" in r[1], "en vivo: entrega la pantalla y no se guarda en el navegador")
ok(pide("/api/orden", {"que": "vivo", "activo": "si"}, s1)[0] == 400, "en vivo: valor raro")
manda("directa"); pide("/api/orden", {"que": "vivo", "activo": True}, s1)
ok(json.loads(pide("/api/vivo", galleta=s1)[2])["error"] == "vivo_permiso", "en vivo: la directa espera el permiso del TV")
# Peticiones hostiles
ok(b" 400 " in crudo(b"GET / HTTP/1.1\r\nX: " + b"a" * 9000 + b"\r\n\r\n")[:20], "cabeceras enormes")
ok(b" 400 " in crudo(f"POST /api/reto HTTP/1.1\r\nHost: 127.0.0.1\r\nContent-Length: 99999999\r\n\r\n".encode())[:20], "cuerpo enorme")
ok(all(b" 400 " in crudo(x)[:20] for x in [b"\r\n\r\n", b"GET\r\n\r\n", b"GET x HTTP/1.1\r\n\r\n"]), "peticiones mal hechas")
lentas = [socket.create_connection(("127.0.0.1", puerto)) for _ in range(4)]
t = time.time()
ok(pide("/api/sesion")[0] == 200 and time.time() - t < 6, "cuatro visitas mudas no dejan fuera a las demas")
for x in lentas: x.close()
# Salir
ok(pide("/api/salir", {}, s2)[0] == 200 and pide("/api/estado", galleta=s2)[0] == 401 and pide("/api/estado", galleta=s1)[0] == 200, "cerrar una sesion")
ok(pide("/api/salir-todas", {}, s1)[0] == 200 and pide("/api/estado", galleta=s1)[0] == 401, "cerrar todas")
# Contraseña olvidada: se reinicia desde el TV
ok(crear("clave-nueva-1", manda("codigo"))[0] == 429, "olvido: tras tres errores hay que esperar")
cod = manda("olvido"); ses = json.loads(pide("/api/sesion")[2])
ok(not ses["creada"] and ses["usuario"] == "admin", "olvido: se borran usuario y clave")
c, cab, _ = crear("clave-que-olvido", cod); s1 = galleta(cab)
ok(c == 200 and usu("Samuel")[1] == "Samuel", "olvido: con el codigo se crea otra, sin espera")
cod = manda("olvido")
ok(pide("/api/estado", galleta=s1)[0] == 401 and json.loads(pide("/api/sesion")[2])["usuario"] == "admin", "olvido: cierra las sesiones")
ok(pide("/api/entrar", prueba("clave-que-olvido"))[0] == 409 and crear("clave-nueva-1", "AAAAAAAA")[0] == 403, "olvido: la clave vieja no entra y sin el codigo no se crea otra")
ok(crear("clave-nueva-1", cod)[0] == 200 and pide("/api/entrar", prueba("clave-nueva-1"))[0] == 200, "olvido: la clave nueva entra")
# El PIN del TV: solo con sesión, con la contraseña otra vez y sin que se lea en el camino
def pin_(clave, nuevo, otro=None):
    r = json.loads(pide("/api/reto", {})[2]); k = hashlib.pbkdf2_hmac("sha256", clave.encode(), r["sal"].encode(), r["vueltas"]); h = hashlib.sha256(k).digest()
    tapado = xor(nuevo.encode(), H(h, "tapar-pin" + r["reto"])).hex()
    return {"reto": r["reto"], "tapado": otro or tapado, "prueba": xor(k, H(h, "pin" + r["reto"] + tapado)).hex()}
s1 = galleta(pide("/api/entrar", prueba("clave-nueva-1"))[1])
p = pin_("clave-nueva-1", "4821")
ok(pide("/api/cambiar-pin", p)[0] == 401 and manda("pin") == "pin", "pin: sin sesion no se cambia")
ok("4821" not in json.dumps(p) and pide("/api/cambiar-pin", p, s1)[0] == 200 and manda("pin") == "pin4821", "pin: se cambia, y no viaja a la vista")
ok(pide("/api/cambiar-pin", p, s1)[0] == 403 and pide("/api/cambiar-pin", pin_("clave-nueva-1", "1111", "00000000"), s1)[0] == 403 and manda("pin") == "pin4821", "pin: ni repetido ni cambiado en el camino")
pide("/api/entrar", prueba("clave-nueva-1"))
ok(pide("/api/cambiar-pin", pin_("clave-nueva-1", "12a4"), s1)[0] == 403 and [pide("/api/cambiar-pin", pin_("mala", "1111"), s1)[0] for _ in range(3)][-1] == 429 and manda("pin") == "pin4821", "pin: con otra clave no, y tras tres errores hay que esperar")
for _ in range(130): reto()
ok(pide("/api/sesion")[0] == 200, "pedir muchos retos no lo llena")
# El cifrado de la página da lo mismo que el de aquí
if shutil.which("node"):
    js = "const C=require('./assets/web/cifrado.js');console.log(C.hex(C.derivar(C.texto('niño 2026'),C.texto('ab12'),500)))"
    r = subprocess.run(["node", "-e", js], cwd=RAIZ, capture_output=True, text=True).stdout.strip()
    ok(r == hashlib.pbkdf2_hmac("sha256", "niño 2026".encode(), b"ab12", 500).hex(), "el cifrado de la pagina es el estandar")
    r = {"reto": "ab" * 16, "sal": "cd" * 16, "vueltas": 500}
    js = "const C=require('./assets/web/cifrado.js');console.log(JSON.stringify(C.pin('niño 2026','4821'," + json.dumps(r) + ")))"
    x = json.loads(subprocess.run(["node", "-e", js], cwd=RAIZ, capture_output=True, text=True).stdout)
    k = hashlib.pbkdf2_hmac("sha256", "niño 2026".encode(), r["sal"].encode(), 500); h = hashlib.sha256(k).digest()
    ok(xor(bytes.fromhex(x["tapado"]), H(h, "tapar-pin" + r["reto"])) == b"4821" and x["prueba"] == xor(k, H(h, "pin" + r["reto"] + x["tapado"])).hex(), "pin: la pagina lo tapa igual")
D.kill()
shutil.rmtree(dir_)
print(n, "pruebas del servidor web correctas")
