#!/usr/bin/env python3
"""Cuánto gasta la app: memoria, procesador, red y espacio. Uso: consumo.py APK (ver prueba.py)."""
import re, sys, time
sys.argv, apk = [sys.argv[0]], sys.argv[1]
import prueba as p

P = p.P
UID = None


def pid(): return p.sh(f"pidof {P}").strip()
def ticks(): x = p.sh(f"cat /proc/{pid()}/stat").rsplit(")", 1)[1].split(); return int(x[11]) + int(x[12])


def por_hilo():
    """Los que más gastaron: main arma el dibujo y RenderThread lo pinta."""
    r = {}
    for l in p.sh(f"cat /proc/{pid()}/task/*/stat 2>/dev/null").splitlines():
        if ")" in l: n, x = l[l.index("(") + 1:l.rindex(")")], l.rsplit(")", 1)[1].split(); r[n] = r.get(n, 0) + int(x[11]) + int(x[12])
    return r


def memoria():
    m = p.sh(f"dumpsys meminfo {P}")
    v = lambda k: (re.search(k + r":?\s+(\d+)", m) or [0, "0"])[1]
    return f"PSS {int(v('TOTAL PSS') if v('TOTAL PSS') != '0' else v('TOTAL')) / 1024:.0f} MB, Java {int(v('Java Heap')) / 1024:.0f}, nativa {int(v('Native Heap')) / 1024:.0f}, código {int(v('Code')) / 1024:.0f}, gráficos {int(v('Graphics')) / 1024:.0f}"


def medir(caso, s=120):
    a, h, t = ticks(), por_hilo(), time.time(); time.sleep(s); b, g, d = ticks(), por_hilo(), time.time() - t
    x = sorted(((g[k] - h.get(k, 0), k) for k in g), reverse=True)[:3]
    print(f"ok    {caso}: procesador {(b - a) / d:.2f} % de un núcleo ({', '.join(f'{k} {v / d:.1f}' for v, k in x)}); {memoria()}", flush=True)


p.preparar(apk, True)
p.sh(f"pm grant {P} android.permission.POST_NOTIFICATIONS")
p.abrir(); p.teclas("HOME"); time.sleep(20)
medir("1-libre, en segundo plano")
p.abrir(); medir("2-círculos, primer minuto", 50); medir("2-círculos, después", 100)
p.teclas(p.DER, p.DER, p.DER, p.DER, p.OK); time.sleep(3); medir("3-pantalla del PIN", 60)
print("núcleos:", p.sh("nproc").strip(), "| memoria del equipo:", p.sh("grep MemTotal /proc/meminfo").strip())
print("ok    espacio:", p.sh(f"du -sk /data/data/{P}; du -sk $(dirname $(pm path {P} | cut -d: -f2))").replace("\n", " | "))
print("hilos:", p.sh(f"ls /proc/{pid()}/task | wc -l").strip())

# https de verdad en este Android: el certificado que crea, su puerto y lo que queda en http
import hashlib, http.client, ssl
p.preparar(apk, False, '<boolean name="web" value="true" /><boolean name="https" value="true" />')
p.abrir(); time.sleep(5)
for x in (9994, 9995): p.adb("forward", f"tcp:{x}", f"tcp:{x}")
c = http.client.HTTPConnection("127.0.0.1", 9994, timeout=15); c.request("GET", "/tv-timer.crt"); raiz = c.getresponse().read()
c = http.client.HTTPConnection("127.0.0.1", 9994, timeout=15); c.request("GET", "/api/estado"); cerrado = c.getresponse().status
ip = re.search(r"src (\d+\.\d+\.\d+\.\d+)", p.sh("ip route get 8.8.8.8"))[1]
ctx = ssl.create_default_context(cadata=ssl.DER_cert_to_PEM_cert(raiz))
import socket
t = time.time()
for i in range(10):
    s = ctx.wrap_socket(socket.create_connection(("127.0.0.1", 9995), 15), server_hostname=ip)
    s.sendall(b"GET /api/sesion HTTP/1.1\r\nHost: 127.0.0.1:9995\r\n\r\n"); r = b""
    while x := s.recv(9999): r += x
    v = s.version(), s.cipher()[0]; s.close()
bien = cerrado == 403 and b'"dentro":false' in r
print(("ok    " if bien else "FALLA ") + f"https en Android {p.sh('getprop ro.build.version.release').strip()}: {v}, verificado para {ip}; {(time.time() - t) * 100:.0f} ms por visita; http da {cerrado}")
if not bien: print("Fallas: https"); sys.exit(1)
