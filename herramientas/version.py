#!/usr/bin/env python3
"""Cambia el número de versión en todos los archivos que lo llevan y suma dos al versionCode.

Uso: python3 herramientas/version.py 3.43.1

El número intermedio es para el APK de regreso a la oficial: herramientas/regreso.py.

Mientras una versión se prueba en develop, cada APK nuevo sube el último número y conserva sus
notas. Si la anterior ya es oficial, abre notas nuevas, marcadas PENDIENTE: test/idiomas.py no deja
publicar hasta que se escriban.
"""
import pathlib, re, subprocess, sys

R = pathlib.Path(__file__).resolve().parents[1]
MANIFIESTO = R / "AndroidManifest.xml"
PASO = 2
IDIOMAS = ("es-ES", "en-US", "pt-BR")

if len(sys.argv) != 2 or not re.fullmatch(r"\d{1,3}(\.\d{1,3}){1,2}", sys.argv[1]): sys.exit(__doc__)
nueva, m = sys.argv[1], MANIFIESTO.read_text()
vieja, codigo = re.search(r'versionName="([^"]+)"', m)[1], int(re.search(r'versionCode="(\d+)"', m)[1])
partes = lambda v: [int(x) for x in v.split(".")]
if partes(nueva) <= partes(vieja): sys.exit(f"{nueva} no es mayor que {vieja}")
oficial = f'versionName="{vieja}"' in subprocess.run(["git", "show", "origin/main:AndroidManifest.xml"], cwd=R, capture_output=True, text=True).stdout
suelta = re.compile(rf"(?<![\d.]){re.escape(vieja)}(?!\.?\d)")


def cambiar(f, hacer):
    p = R / f; s = p.read_text(); n = hacer(s)
    if n == s: sys.exit(f"{f}: no aparece la {vieja}")
    p.write_text(n)


MANIFIESTO.write_text(m.replace(f'versionCode="{codigo}"', f'versionCode="{codigo + PASO}"').replace(f'versionName="{vieja}"', f'versionName="{nueva}"'))
for f in ("README.md", "README.en.md", "README.pt-BR.md", "configurar-tv.bat", "configurar-tv.sh", "docs/imagenes.py", "docs/animaciones.py",
          "docs/ejemplos/configuracion.json", "test/web/Demo.java", "test/panel/android/content/Context.java"):
    cambiar(f, lambda s: suelta.sub(nueva, s))
apk = lambda v, d="": f"APK: [completa](apk/{d}TV-Timer-{v}.apk), [directa](apk/{d}TV-Timer-{v}-directa.apk)"
if oficial:
    cambiar("CHANGELOG.md", lambda s: s.replace(apk(vieja), apk(vieja, "anteriores/")).replace(f"## {vieja}\n", f"## {nueva}\n\n- PENDIENTE\n\n{apk(nueva)}\n\n## {vieja}\n", 1))
else:
    cambiar("CHANGELOG.md", lambda s: s.replace(apk(vieja), apk(nueva)).replace(f"## {vieja}\n", f"## {nueva}\n", 1))
for d in ("values", "values-es", "values-pt"):
    cambiar(f"res/{d}/strings.xml", lambda s: s.replace(f"<item>{vieja}|", f"<item>{nueva}|PENDIENTE</item>\n        <item>{vieja}|" if oficial else f"<item>{nueva}|", 1))
for i in IDIOMAS:
    a = R / f"fastlane/metadata/android/{i}/changelogs"
    if oficial: (a / f"{codigo + PASO}.txt").write_text("PENDIENTE\n")
    else: (a / f"{codigo}.txt").rename(a / f"{codigo + PASO}.txt")
print(f"{vieja} ({codigo}) -> {nueva} ({codigo + PASO})" + (". Escribe las notas donde dice PENDIENTE" if oficial else ""))
