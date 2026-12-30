#!/usr/bin/env python3
"""Cuánto gasta la app: memoria, procesador, red y espacio. Uso: consumo.py APK (ver prueba.py)."""
import re, sys, time
sys.argv, apk = [sys.argv[0]], sys.argv[1]
import prueba as p

P = p.P
UID = None


def pid(): return p.sh(f"pidof {P}").strip()
def ticks(): x = p.sh(f"cat /proc/{pid()}/stat").rsplit(")", 1)[1].split(); return int(x[11]) + int(x[12])


def memoria():
    m = p.sh(f"dumpsys meminfo {P}")
    v = lambda k: (re.search(k + r":?\s+(\d+)", m) or [0, "0"])[1]
    return f"PSS {int(v('TOTAL PSS') if v('TOTAL PSS') != '0' else v('TOTAL')) / 1024:.0f} MB, Java {int(v('Java Heap')) / 1024:.0f}, nativa {int(v('Native Heap')) / 1024:.0f}, código {int(v('Code')) / 1024:.0f}, gráficos {int(v('Graphics')) / 1024:.0f}"


def medir(caso, s=120):
    time.sleep(15)
    a, t = ticks(), time.time(); time.sleep(s); b, d = ticks(), time.time() - t
    print(f"ok    {caso}: procesador {(b - a) / 100 / d * 100:.2f} % de un núcleo; {memoria()}", flush=True)


p.preparar(apk, True)
p.sh(f"pm grant {P} android.permission.POST_NOTIFICATIONS")
p.abrir(); p.teclas("HOME"); time.sleep(20)
medir("1-libre, en segundo plano")
p.abrir(); medir("2-círculos en pantalla")
p.teclas(p.DER, p.DER, p.DER, p.DER, p.OK); time.sleep(3); medir("3-pantalla del PIN", 60)
print("núcleos:", p.sh("nproc").strip(), "| memoria del equipo:", p.sh("grep MemTotal /proc/meminfo").strip())
print("ok    espacio:", p.sh(f"du -sk /data/data/{P}; du -sk $(dirname $(pm path {P} | cut -d: -f2))").replace("\n", " | "))
print("hilos:", p.sh(f"ls /proc/{pid()}/task | wc -l").strip())
