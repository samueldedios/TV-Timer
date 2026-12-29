#!/usr/bin/env python3
"""Escribe apk/actualizacion.json, el anuncio que lee la app para saber si hay una versión nueva.

Uso, después de poner en apk/ los APK de la versión y sus .sha256:
    python3 herramientas/anunciar.py              lo escribe
    python3 herramientas/anunciar.py --revisar    comprueba que coincida con los APK de apk/

El anuncio y los APK van en el mismo commit: la app baja los dos de la rama main.
"""
import hashlib, json, pathlib, re, subprocess, sys
import xml.etree.ElementTree as ET

R = pathlib.Path(__file__).resolve().parents[1]
APK, ANUNCIO = R / "apk", R / "apk/actualizacion.json"
IDIOMAS = {"es": "values-es", "en": "values", "pt": "values-pt"}


def datos(f):
    b = f.read_bytes()
    return {"archivo": f.name, "sha256": hashlib.sha256(b).hexdigest(), "bytes": len(b)}


def numero(f):
    m = re.search(r"versionCode='(\d+)' versionName='([^']+)'", subprocess.run(["aapt", "dump", "badging", f], capture_output=True, text=True).stdout)
    return int(m[1]), m[2]


def crear():
    completas = [f for f in APK.glob("TV-Timer-*.apk") if not f.stem.endswith(("-directa", "-regreso"))]
    if len(completas) != 1: sys.exit(f"apk/ debe tener una sola versión: {[f.name for f in completas]}")
    completa = completas[0]
    codigo, version = numero(completa)
    notas = {}
    for k, d in IDIOMAS.items():
        cambios = {x.text.split("|")[0]: x.text.split("|", 1)[1] for x in ET.parse(R / f"res/{d}/strings.xml").getroot().find("string-array[@name='ac_cambios']")}
        notas[k] = cambios.get(version, "").replace("\\'", "'").replace('\\"', '"')
    minimo = int(re.search(r'minSdkVersion="(\d+)"', (R / "AndroidManifest.xml").read_text())[1])
    r = {"formato": "tvtimer-version", "codigo": codigo, "version": version, "minimo": minimo, "notas": notas,
         "completa": datos(completa), "directa": datos(completa.with_name(completa.stem + "-directa.apk"))}
    # La oficial, para volver desde desarrollo: la arma herramientas/regreso.py
    for d in APK.glob("TV-Timer-*-directa-regreso.apk"):
        c = d.with_name(d.name.replace("-directa", ""))
        n, v = numero(d)
        if (n, v) != numero(c) or n <= codigo: sys.exit(f"{d.name}: el número interno debe ser mayor que {codigo} e igual en las dos ediciones")
        r["regreso"] = {"codigo": n, "version": v, "completa": datos(c), "directa": datos(d)}
    return r


if "--revisar" in sys.argv:
    # Las notas no se comparan: mientras se prepara otra versión, las del código ya son las suyas.
    igual = lambda o: {k: v for k, v in o.items() if k != "notas"}
    if not ANUNCIO.exists() or igual(json.loads(ANUNCIO.read_text())) != igual(crear()): sys.exit("apk/actualizacion.json no coincide con los APK. Ejecuta python3 herramientas/anunciar.py")
    print("anuncio de la versión", crear()["version"])
else:
    ANUNCIO.write_text(json.dumps(crear(), ensure_ascii=False, indent=2) + "\n")
    print("escrito", ANUNCIO.relative_to(R))
