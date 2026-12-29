"""Los enlaces a archivos del proyecto existen, en todos los .md. Los APK de la versión en prueba aún no están publicados."""
import pathlib, re, subprocess, sys
RAIZ = pathlib.Path(__file__).resolve().parents[1]
version = re.search(r'versionName="([^"]+)"', (RAIZ / "AndroidManifest.xml").read_text())[1]
rotos, total, faltan = [], 0, 0
for f in subprocess.check_output(["git", "ls-files", "*.md"], text=True, cwd=RAIZ).split("\n"):
    if not f: continue
    p = RAIZ / f
    for a, b in re.findall(r'\]\(([^)#\s]+)|(?:src|href|srcset)="([^"#]+)"', p.read_text()):
        u = a or b
        if re.match(r"https?:|mailto:|data:|tvtimer:", u): continue
        total += 1
        if (p.parent / u).exists(): continue
        # Al publicar se copian los APK nuevos y los anteriores pasan a su carpeta.
        if ".apk" in u and not (RAIZ / f"apk/TV-Timer-{version}.apk").exists(): faltan += 1
        else: rotos.append(f"{f}: {u}")
print("\n".join(rotos) or f"{total} enlaces correctos" + (f", {faltan} esperan los APK de la {version}" if faltan else ""))
sys.exit(bool(rotos))
