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


def crear():
    completas = [f for f in APK.glob("TV-Timer-*.apk") if not f.stem.endswith("-directa")]
    if len(completas) != 1: sys.exit(f"apk/ debe tener una sola versión: {[f.name for f in completas]}")
    completa = completas[0]
    m = re.search(r"versionCode='(\d+)' versionName='([^']+)'", subprocess.run(["aapt", "dump", "badging", completa], capture_output=True, text=True).stdout)
    codigo, version = int(m[1]), m[2]
    notas = {}
    for k, d in IDIOMAS.items():
        cambios = {x.text.split("|")[0]: x.text.split("|", 1)[1] for x in ET.parse(R / f"res/{d}/strings.xml").getroot().find("string-array[@name='ac_cambios']")}
        notas[k] = cambios[version].replace("\\'", "'").replace('\\"', '"')
    minimo = int(re.search(r'minSdkVersion="(\d+)"', (R / "AndroidManifest.xml").read_text())[1])
    return {"formato": "tvtimer-version", "codigo": codigo, "version": version, "minimo": minimo, "notas": notas,
            "completa": datos(completa), "directa": datos(completa.with_name(completa.stem + "-directa.apk"))}


nuevo = json.dumps(crear(), ensure_ascii=False, indent=2) + "\n"
if "--revisar" in sys.argv:
    if not ANUNCIO.exists() or ANUNCIO.read_text() != nuevo: sys.exit("apk/actualizacion.json no coincide con los APK. Ejecuta python3 herramientas/anunciar.py")
    print("anuncio de la versión", json.loads(nuevo)["version"])
else:
    ANUNCIO.write_text(nuevo)
    print("escrito", ANUNCIO.relative_to(R))
