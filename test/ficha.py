"""Comprueba la ficha de F-Droid (fastlane): los textos caben y la versión actual tiene su nota en cada idioma."""
import pathlib, re, sys
R = pathlib.Path(__file__).resolve().parents[1]
CODIGO = re.search(r'versionCode="(\d+)"', (R / "AndroidManifest.xml").read_text())[1]
TOPES = {"title": 50, "short_description": 80, "full_description": 4000, f"changelogs/{CODIGO}": 500}
errores = []
for idioma in ("en-US", "es-ES", "pt-BR"):
    d = R / "fastlane/metadata/android" / idioma
    for n, tope in TOPES.items():
        f = d / f"{n}.txt"
        largo = len(f.read_text(encoding="utf-8").strip()) if f.exists() else 0
        if not 0 < largo <= tope: errores.append(f"{idioma}/{n}.txt: {largo} letras; van de 1 a {tope}")
    errores += [f"falta {idioma}/images/{n}" for n in ("icon.png", "featureGraphic.png", "tvScreenshots/1.png") if not (d / "images" / n).exists()]
print("\n".join(errores) or f"ficha de F-Droid: 3 idiomas, versión {CODIGO}")
sys.exit(bool(errores))
