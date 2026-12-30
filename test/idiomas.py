"""Comprueba que los tres idiomas tengan los mismos textos y parámetros, y que no queden textos fijos en el código."""
import pathlib, re, sys
import xml.etree.ElementTree as ET
R = pathlib.Path(__file__).resolve().parents[1]

# Nombres propios y claves internas
PROPIOS = {"hora", "https", "zonas", "ingreso", "permitidas", "clima", "hijo", "dispositivo", "panel", "nombre", "usuario", "YouTube: ", "guia", "YouTube ", "registro", "compartir", "acerca", "desarrollador", "tecnologias", "licencia", "novedades", "GPL-3.0", "TV Timer ", "asistente", "tema", "temas", "claroDesde", "oscuroDesde", "cronometro", "nivelReto", "acceso", "mano", "inicio", "rapida", "Shorts", "\\u2039  TV Timer", "menu", "idiomas", "apps", "semana", "ciclo", "dormir", "unaMas", "contenido", "permisos", "consentir", "aceptarUso", "servidor", "sans-serif-medium", "OVERLAY_PERMISSION", "package:", "TV Timer", "limite", "YouTube"}


def leer(d):
    o = {}
    for e in ET.parse(R / f"res/{d}/strings.xml").getroot():
        for i, x in enumerate([e] if e.tag == "string" else e):
            o[f"{e.get('name')}:{x.get('quantity', i)}"] = x.text or ""
    return o


base, errores = leer("values"), []
for d in ("values-es", "values-pt"):
    otro = leer(d)
    errores += [f"{d}: {k}" for k in base.keys() ^ otro.keys()]
    for k in base.keys() & otro.keys():
        if sorted(re.findall(r"%(?:\d\$)?[ds]", base[k])) != sorted(re.findall(r"%(?:\d\$)?[ds]", otro[k])):
            errores.append(f"{d}: parámetros distintos en {k}")
codigo = {f: f.read_text() for f in (R / "src").rglob("*.java")}
usados = set(re.findall(r"R\.(?:string|plurals|array)\.(\w+)", " ".join(codigo.values()))) | {"app", "descripcion"}
errores += [f"sin usar: {k}" for k in {k.split(":")[0] for k in base} - usados]

def argumentos(s, i):
    """Lo que va entre paréntesis, aunque ocupe varias líneas. i apunta justo después del que abre."""
    n, ini, comillas = 1, i, False
    while n:
        c = s[i]
        if comillas and c == "\\": i += 1
        elif c == '"': comillas = not comillas
        elif not comillas: n += (c == "(") - (c == ")")
        i += 1
    return s[ini:i - 1]


LLAMADA = re.compile(r"(?<!new )(?<!Registro\.)\b(?:texto|ficha|nota|seccion|fila|ajuste|base|medidor|avisar|setText|campo|setContentDescription)\(")
for f, s in codigo.items():
    if not re.match(r"(MainActivity|Control|Pantalla\w*|AvisosEnPantalla|Guia)\.java", f.name): continue
    for c in LLAMADA.finditer(s):
        # El cuerpo de un botón no es texto de esta llamada
        a = re.sub(r"new (?:Pantalla\.)?(?:AlPulsar|Runnable|Ui\.Ajuste|View\.OnClickListener)\(\).*", "", argumentos(s, c.end()), flags=re.S)
        for m in re.findall(r'"((?:\\.|[^"\\])*)"', a):
            if re.search(r"[A-Za-zÁ-ú]{4,}", re.sub(r"\\u[0-9a-f]{4}", "", m)) and m not in PROPIOS:
                errores.append(f"texto fijo en {f.name}:{s.count(chr(10), 0, c.start()) + 1}: {m}")
# Textos del control web: las mismas claves y los mismos huecos en los tres idiomas
web, web_js = {}, (R / "assets/web/textos.js").read_text()
for d, cuerpo in re.findall(r"^(es|en|pt): \{\n(.*?)^\},", web_js, re.S | re.M):
    web[d] = {k: v for k, v in re.findall(r"(\w+): ('(?:[^'\\]|\\.)*'|\"[^\"]*\")", cuerpo)}
app_js = "".join((R / "assets/web" / f).read_text() for f in ("app.js", "remoto.js", "informe.js", "configuracion.js", "personajes.js", "ayuda.js", "instalar.js", "seguro.js"))
for d in ("en", "pt"):
    errores += [f"web {d}: {k}" for k in web["es"].keys() ^ web[d].keys()]
    errores += [f"web {d}: huecos distintos en {k}" for k in web["es"].keys() & web[d].keys() if sorted(re.findall(r"\{\d\}", web["es"][k])) != sorted(re.findall(r"\{\d\}", web[d][k]))]
errores += [f"web sin usar: {k}" for k in web["es"] if not re.match(r"[eb]_|up_[fc]_|\w+_(tienda|no)$|color_|c[tn]_|q[cb]?_|(canales|perfil|inf_l|f)_?\d|acc_\w+_d|pm_", k) and f"'{k}'" not in app_js]
errores += [f"web sin texto: {k}" for k in re.findall(r"\bt\('(\w+)'", app_js) if k not in web["es"] and not k.endswith("_") and k not in ("f", "inf_l")]
errores += [f"notas sin escribir en {f}" for f in ("CHANGELOG.md", "res/values/strings.xml", "res/values-es/strings.xml", "res/values-pt/strings.xml") if "PENDIENTE" in (R / f).read_text()]
ver = re.search(r'versionName="([^"]+)"', (R / "AndroidManifest.xml").read_text())[1]
errores += [f"{d}: las novedades no empiezan por {ver}" for d in ("values", "values-es", "values-pt") if not leer(d)["ac_cambios:0"].startswith(ver + "|")]
for f in ("README.md", "README.en.md", "README.pt-BR.md"):
    t_ = (R / f).read_text()
    if not all(x in t_ for x in (f"-{ver}-2C6CB5", f"/TV-Timer-{ver}-directa.apk")):
        errores.append(f"{f}: la etiqueta o los botones no son de la {ver}")
vig = (R / "src/io/github/samueldedios/tvtimer/Vigia.java").read_text()
if "alFrente()" not in vig[vig.index("int onStartCommand"):][:200]: errores.append("Vigia.onStartCommand debe llamar a startForeground: sin eso Android cierra la app a los 30 s")
print("\n".join(errores) or f"idiomas: {len(base)} textos en es, en y pt")
sys.exit(bool(errores))
