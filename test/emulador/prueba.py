#!/usr/bin/env python3
"""Instala la app en un emulador, pulsa los botones y mira qué pantalla queda.
Uso, tras ./compilar.sh: prueba.py TV-Timer-directa.apk TV-Timer.apk.   Necesita un emulador con "adb root" (las de Android TV no lo permiten).
Guarda capturas y registros en salida/."""
import base64, hashlib, pathlib, re, subprocess, sys, time

P = "io.github.samueldedios.tvtimer"
SALIDA = pathlib.Path("salida"); SALIDA.mkdir(exist_ok=True)
PIN = "1234"
DER, IZQ, ARR, ABA, OK, ATRAS = "DPAD_RIGHT", "DPAD_LEFT", "DPAD_UP", "DPAD_DOWN", "DPAD_CENTER", "BACK"
fallas = []


def adb(*a, texto=True):
    r = subprocess.run(["adb", *a], capture_output=True, timeout=120)
    return (r.stdout + r.stderr).decode("utf-8", "replace") if texto else r.stdout


def sh(s): return adb("shell", s)
def teclas(*k):
    for x in k: sh(f"input keyevent KEYCODE_{x}"); time.sleep(.7)


def pantalla():
    """La Activity de arriba y las ventanas propias que la cubren."""
    a = re.findall(r"(?:topResumedActivity|mResumedActivity|ResumedActivity)[=:].*?(\S+/\S+)", sh("dumpsys activity activities"))
    f = re.search(r"mCurrentFocus=(.*)", sh("dumpsys window"))
    return (a[0] if a else "?"), (f.group(1).strip() if f else "?")


def registro(): return sh(f"cat /data/data/{P}/files/registro.txt.1 /data/data/{P}/files/registro.txt 2>/dev/null")


def anota(caso, texto, *k):
    """Pulsa las teclas y espera esa nota en el registro de la app."""
    antes = registro().count(texto); teclas(*k); time.sleep(3); foto(caso)
    bien = registro().count(texto) > antes
    print(("ok    " if bien else "FALLA ") + f"{caso}: «{texto}». Foco {pantalla()[1]}", flush=True)
    if not bien: fallas.append(caso)


def foto(n):
    (SALIDA / f"{n}.png").write_bytes(adb("exec-out", "screencap", "-p", texto=False))


def comprobar(caso, si, esperado):
    a, f = pantalla(); foto(caso)
    bien = si(a, f)
    print(("ok    " if bien else "FALLA ") + f"{caso}: {esperado}. Arriba {a}; foco {f}", flush=True)
    if not bien: fallas.append(caso)


AJUSTES = lambda a, f: "MainActivity" in a and "MainActivity" in f
BLOQUEO = lambda a, f: "MainActivity" not in f and (P in f or "TV Timer" in f)


def preparar(apk, hijos):
    adb("uninstall", P)
    print(adb("install", "-g", apk).strip().splitlines()[-1])
    completa = P + "/.BloqueoService" in sh(f"dumpsys package {P}") or "BIND_ACCESSIBILITY" in sh(f"dumpsys package {P}")
    sh(f"appops set {P} SYSTEM_ALERT_WINDOW allow; appops set {P} GET_USAGE_STATS allow; appops set {P} ACCESS_RESTRICTED_SETTINGS allow")
    if completa:
        sh(f"settings put secure enabled_accessibility_services {P}/{P}.BloqueoService; settings put secure accessibility_enabled 1")
    sh(f"am start -n {P}/.MainActivity"); time.sleep(12)
    sh(f"am force-stop {P}"); time.sleep(1)
    d = f"/data/data/{P}/shared_prefs"
    x = sh(f"cat {d}/tvtimer.xml")
    if "<map" not in x: x = "<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n<map>\n</map>\n"
    x = x.replace("<map />", "<map>\n</map>")
    for k in ("tuvoDirecta", "tuvoAcceso", "intro", "manual", "encendido"): x = re.sub(rf'\s*<boolean name="{k}"[^>]*/>', "", x)
    sal = "sal-de-prueba"
    n = f'<string name="sal">{sal}</string><string name="pin">{RESUMEN(sal)}</string><boolean name="tuvoDirecta" value="true" /><boolean name="tuvoAcceso" value="true" /><boolean name="intro" value="false" />'
    if hijos: n += '<string name="hijosLista">0&#9;0&#9;Mateo&#10;1&#9;1&#9;Lucía&#10;</string>'
    x = x.replace("</map>", n + "\n</map>")
    (SALIDA / "p.xml").write_text(x)
    adb("push", str(SALIDA / "p.xml"), "/data/local/tmp/p.xml")
    sh(f"mkdir -p {d}; cp /data/local/tmp/p.xml {d}/tvtimer.xml; chown $(stat -c %u:%g /data/data/{P}) {d} {d}/tvtimer.xml; chmod 660 {d}/tvtimer.xml; restorecon -R /data/data/{P}")
    if completa:
        # Tras un cierre forzado, Android 11 no vuelve a conectar el servicio si no ve el cambio.
        sh("settings put secure accessibility_enabled 0; settings delete secure enabled_accessibility_services"); time.sleep(5)
        sh(f"settings put secure enabled_accessibility_services {P}/{P}.BloqueoService; settings put secure accessibility_enabled 1"); time.sleep(5)
        print("accesibilidad:", sh("settings get secure enabled_accessibility_services").strip())
    adb("logcat", "-c")


def RESUMEN(sal): return base64.b64encode(hashlib.sha256((sal + PIN).encode()).digest()).decode()


def abrir():
    sh(f"am start -a android.intent.action.MAIN -c android.intent.category.LEANBACK_LAUNCHER -n {P}/.MainActivity"); time.sleep(9)


def correr(apk, hijos):
    c = pathlib.Path(apk).stem.replace("TV-Timer-", "") + ("-hijos" if hijos else "")
    print(f"\n== {c}", flush=True)
    preparar(apk, hijos)
    abrir()
    teclas("HOME"); time.sleep(3); abrir()  # la primera vez arranca el servicio
    comprobar(c + "-1-circulos", BLOQUEO, "salen los círculos")
    teclas(DER, DER, DER, DER, OK); time.sleep(4)
    comprobar(c + "-2-engranaje", AJUSTES, "el engranaje de los círculos pide el PIN")
    time.sleep(6); comprobar(c + "-3-sigue", AJUSTES, "y sigue ahí diez segundos después")
    teclas(*PIN); time.sleep(3); comprobar(c + "-4-menu", AJUSTES, "con el PIN se ven los ajustes")
    teclas(ATRAS); time.sleep(4); comprobar(c + "-5-vuelve", BLOQUEO, "al salir vuelve el bloqueo")
    teclas(DER, DER, DER, DER, OK); time.sleep(4); comprobar(c + "-6-otra-vez", AJUSTES, "el engranaje sirve otra vez")
    teclas(ATRAS); time.sleep(4)
    # Los ajustes quedan abiertos debajo, se apaga el TV y otro lo enciende.
    sh(f"am start -n {P}/.MainActivity --ez pin true"); time.sleep(3)
    teclas("HOME", "SLEEP"); time.sleep(4); teclas("WAKEUP"); time.sleep(12)
    comprobar(c + "-6b-encendido", BLOQUEO, "al encender salen los círculos")
    teclas(DER, DER, DER, DER, OK); time.sleep(4)
    comprobar(c + "-6c-un-toque", AJUSTES, "el engranaje abre al primer toque con los ajustes detenidos debajo")
    teclas(ATRAS); time.sleep(4)
    teclas(IZQ, IZQ, IZQ, IZQ, IZQ, OK); time.sleep(5); comprobar(c + "-7-bienvenida", BLOQUEO, "la bienvenida del niño")
    teclas(ABA, DER, OK); time.sleep(4); comprobar(c + "-8-engranaje", AJUSTES, "el engranaje de la bienvenida")
    # Un padre entra, y vuelve a los círculos con la protección desactivada.
    teclas(ATRAS); time.sleep(4); sh("input keyevent KEYCODE_BACK"); time.sleep(2)
    padre = (DER, DER, DER, DER, ARR, OK)
    anota(c + "-9-padre", "protección suspendida", *padre, *PIN)
    comprobar(c + "-9b-libre", lambda a, f: "TV Timer" not in f, "el padre usa el TV")
    abrir(); anota(c + "-10-seguir", "vuelven al TV sin elegir", *padre, OK)
    comprobar(c + "-10b-libre", lambda a, f: "TV Timer" not in f, "sigue usando el TV")
    abrir(); anota(c + "-11-renovar", "protección suspendida", *padre, DER, DER, OK, *PIN)
    abrir(); anota(c + "-12-activar", "un adulto activa la protección", *padre, DER, OK)
    comprobar(c + "-12b-circulos", BLOQUEO, "quedan los círculos")
    anota(c + "-13-codigo", "protección suspendida", *padre, *PIN)
    r = registro()
    (SALIDA / f"{c}.txt").write_text(r)
    l = adb("logcat", "-d", "-s", "AndroidRuntime:E", "TVTimer:*", "ActivityTaskManager:*")
    (SALIDA / f"{c}.log").write_text(l)
    print("\n".join(r.splitlines()[-45:]))
    if "FATAL" in l:
        fallas.append(c + "-caida"); print(l[l.index("FATAL") - 80:][:3500])


print(adb("root")); time.sleep(5); adb("wait-for-device"); print(sh("id"))
sh("settings put system accelerometer_rotation 0; settings put system user_rotation 0; locksettings set-disabled true; settings put global window_animation_scale 1; settings put secure show_ime_with_hard_keyboard 0")
for apk in sys.argv[1:]:
    for hijos in (False, True): correr(apk, hijos)
print("\nFallas:", ", ".join(fallas) if fallas else "ninguna")
sys.exit(bool(fallas))
