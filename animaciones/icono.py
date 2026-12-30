"""Saca de marca/ el ícono, el banner del TV y el logo de la app, y dibuja a los personajes de la portada. Necesita rsvg-convert.

Ícono adaptable: lienzo de 108 dp, máscara de 72 dp y zona segura de 66 dp de diámetro.
Banner de Android TV: 160 x 90 dp (320 x 180 px en xhdpi), con el nombre incluido.
"""
import re, subprocess
from generar import GATO, OSA, AQUI, fl, g, nino, rc, tr
RES, MARCA = AQUI.parent / "res", AQUI.parent / "marca"
AZUL = "#2C6CB5"
ROJO, ROJO2 = "#D8232F", "#9E1420"  # con borde blanco, para separarlo del naranja y el marrón


def val(p): return p["k"] if not p["a"] else p["k"][0]["s"]
def uno(p): k = val(p); return k[0] if isinstance(k, list) else k


def trazo(f):
    if f["ty"] == "el":
        (x, y), (w, h) = val(f["p"])[:2], val(f["s"])[:2]
        return f"M{x-w/2},{y}a{w/2},{h/2} 0 1 0 {w},0a{w/2},{h/2} 0 1 0 {-w},0z"
    if f["ty"] == "rc":
        (x, y), (w, h) = val(f["p"])[:2], val(f["s"])[:2]; r = min(uno(f["r"]), w / 2, h / 2)
        return f"M{x-w/2+r},{y-h/2}h{w-2*r}a{r},{r} 0 0 1 {r},{r}v{h-2*r}a{r},{r} 0 0 1 {-r},{r}h{2*r-w}a{r},{r} 0 0 1 {-r},{-r}v{2*r-h}a{r},{r} 0 0 1 {r},{-r}z"
    k = f["ks"]["k"]; v, i, o = k["v"], k["i"], k["o"]; n = len(v); s = f"M{v[0][0]},{v[0][1]}"
    for a in range(n if k["c"] else n - 1):
        b = (a + 1) % n; s += f"C{v[a][0]+o[a][0]},{v[a][1]+o[a][1]} {v[b][0]+i[b][0]},{v[b][1]+i[b][1]} {v[b][0]},{v[b][1]}"
    return s + ("z" if k["c"] else "")


def svg(e, color=None):
    """Un grupo de Lottie quieto, en su primer cuadro, como SVG."""
    fo, r, t = [], [], tr()
    for x in e["it"]:
        if x["ty"] == "tr": t = x
        elif x["ty"] == "gr": r.insert(0, svg(x, color))
        elif x["ty"] in ("fl", "st"):
            c = color or "#%02x%02x%02x" % tuple(round(q * 255) for q in val(x["c"])[:3]); d = "".join(map(trazo, fo)); o = uno(x["o"]) / 100
            r.insert(0, f'<path d="{d}" fill="{c}" opacity="{o}"/>' if x["ty"] == "fl" else f'<path d="{d}" fill="none" stroke="{c}" stroke-width="{uno(x["w"])}" stroke-linecap="round" stroke-linejoin="round" opacity="{o}"/>')
        else: fo.append(x)
    p, a, s = val(t["p"]), val(t["a"]), val(t["s"])
    return f'<g transform="translate({p[0]},{p[1]}) rotate({uno(t["r"])}) scale({s[0]/100},{s[1]/100}) translate({-a[0]},{-a[1]})" opacity="{uno(t["o"])/100}">{"".join(r)}</g>'


def busto(quien, giro=0):
    """Cabeza y hombros; el cuerpo sigue hasta fuera del recorte."""
    q = GATO if quien == "gato" else OSA
    n = nino(0, 0, quien, piernas=[], brazos=[g(fl(q["c"]))])
    n["it"] = [x for x in n["it"]]
    largo = g(g(rc(0, 10, 32, 110, 16), fl(q["claro"])), g(rc(0, 12, 54, 150, 24), fl(q["c"])))
    pose = n["it"][0]; pose["it"] = [x for x in pose["it"] if x.get("nm") not in ("cuerpo", "cola")]
    pose["it"].insert(-1, largo)
    return f'<g transform="rotate({giro},0,-60)">{svg(n)}</g>'


def candado_reloj():
    """Candado cuya cara es un reloj, sostenido por una pata de cada uno. Centro en (0, 0), 72 de ancho."""
    pata = lambda x, q: f'<circle cx="{x}" cy="14" r="11" fill="{q["c2"]}"/><circle cx="{x}" cy="12.5" r="10.5" fill="{q["c"]}"/>'
    marcas = "".join(f'<path d="M0,-17.5v3.5" transform="translate(0,5) rotate({a})" stroke="#9DB4C2" stroke-width="3" stroke-linecap="round"/>' for a in (0, 90, 180, 270))
    return ('<path d="M-16,-22v-5a16,16 0 0 1 32,0v5" fill="none" stroke="#fff" stroke-width="18"/><rect x="-36" y="-26" width="72" height="66" rx="18" fill="#fff" stroke="#fff" stroke-width="8"/>'
            f'<path d="M-16,-22v-5a16,16 0 0 1 32,0v5" fill="none" stroke="{ROJO2}" stroke-width="10"/><rect x="-36" y="-22" width="72" height="62" rx="18" fill="{ROJO2}"/><rect x="-36" y="-26" width="72" height="62" rx="18" fill="{ROJO}"/>'
            f'<circle cy="5" r="22.5" fill="#fff"/>{marcas}<path d="M0,-7V5L9,11" fill="none" stroke="#17303F" stroke-width="5" stroke-linecap="round" stroke-linejoin="round"/>') + pata(-40, GATO) + pata(40, OSA)


CX, CY = 0, 70


def pareja(cx, cy, e):
    """La osita delante y el gato detrás, un poco más alto; en medio, el candado con reloj."""
    return f'<g transform="translate({cx},{cy}) scale({e})"><g transform="translate(-27,79)">{busto("gato", -5)}</g><g transform="translate(28,88)">{busto("osa", 5)}</g><g transform="translate({CX},{CY}) scale(.86)">{candado_reloj()}</g></g>'


def hoja(w, h, *c): return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w} {h}" width="{w}" height="{h}">{"".join(c)}</svg>'


def png(s, ruta, ancho):
    ruta.parent.mkdir(parents=True, exist_ok=True)
    subprocess.run(["rsvg-convert", "-w", str(ancho), "-o", str(ruta)], input=s.encode(), check=True)


def marca(nombre, estilo="actual"):
    """Los trazos de un SVG de marca/: [(color, trazo)], y su viewBox."""
    t = (MARCA / estilo / f"tv-timer-{nombre}.svg").read_text()
    return re.findall(r'<path fill="(#\w+)" d="([^"]+)"', t), [float(x) for x in re.search(r'viewBox="([^"]+)"', t)[1].split()]


def dibujo(nombre, x, y, ancho, color=None):
    """El SVG con ese nombre, puesto en (x, y) con ese ancho; color lo pinta de uno solo."""
    p, (vx, vy, w, _) = marca(nombre)
    return f'<g transform="translate({x},{y}) scale({ancho / w}) translate({-vx},{-vy})">' + "".join(f'<path fill="{color or c}" d="{d}"/>' for c, d in p) + "</g>"


def vector(ruta, nombre, ancho, alto, color=None, caja=None, estilo="actual", fondo=None):
    """Un SVG como VectorDrawable, para que Android lo dibuje nítido en cualquier tamaño."""
    p, (x, y, w, h) = marca(nombre, estilo)
    if fondo: p = [(fondo, f"M{w * .22},0H{w * .78}A{w * .22},{w * .22} 0 0 1 {w},{w * .22}V{h * .78}A{w * .22},{w * .22} 0 0 1 {w * .78},{h}H{w * .22}A{w * .22},{w * .22} 0 0 1 0,{h * .78}V{h * .22}A{w * .22},{w * .22} 0 0 1 {w * .22},0Z")] + p
    x, y, w, h = caja or (x, y, w, h)
    ruta.write_text('<?xml version="1.0" encoding="utf-8"?>\n<!-- Lo escribe animaciones/icono.py desde marca/ -->\n'
                    f'<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="{ancho}dp" android:height="{alto}dp"\n'
                    f'    android:viewportWidth="{w:g}" android:viewportHeight="{h:g}">\n    <group android:translateX="{-x:g}" android:translateY="{-y:g}">\n'
                    + "".join(f'        <path android:fillColor="{color or c}" android:pathData="{d}" />\n' for c, d in p) + "    </group>\n</vector>\n")


if __name__ == "__main__":
    vector(RES / "drawable/logo_oscuro.xml", "logo-fondo-oscuro", 178, 36)
    vector(RES / "drawable/logo_claro.xml", "logo-fondo-claro", 178, 36)
    vector(RES / "drawable/logo_coral_oscuro.xml", "logo-fondo-oscuro", 178, 36, estilo="coral")
    vector(RES / "drawable/logo_coral_claro.xml", "logo-fondo-claro", 178, 36, estilo="coral")
    # Los cuatro con que se distingue un TV: Colores.java
    for c, estilo in (("azul", "actual"), ("noche", "actual"), ("rojo", "coral"), ("marino", "coral")):
        fondo = re.search(r'<rect [^>]*fill="(#\w+)"', (MARCA / estilo / f"tv-timer-icono-{c}.svg").read_text())[1]
        vector(RES / f"drawable/icono_{c}.xml", f"icono-{c}", 112, 112, estilo=estilo, fondo=fondo)
        (AQUI.parent / f"assets/web/favicon-{c}.svg").write_text((MARCA / estilo / f"tv-timer-favicon-{c}.svg").read_text())
    # A 24 dp va el dibujo reducido, como pide el manual.
    vector(RES / "drawable/icono_aviso.xml", "isotipo-reducido-blanco", 24, 24, "#FFFFFFFF", (-110, -139, 220, 220))
    # En la pantalla atenuada, solo el contorno: gasta menos la pantalla.
    p, _ = marca("isotipo-reducido-blanco")
    png(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="-106 -128 212 198">' + "".join(f'<path d="{d}" fill="none" stroke="#fff" stroke-width="5" stroke-linejoin="round"/>' for _, d in p) + "</svg>", RES / "drawable-nodpi/icono_negativo.png", 360)
    # Ícono adaptable: el isotipo ocupa 48 de los 66 dp seguros.
    fondo, I = f'<rect width="108" height="108" fill="{AZUL}"/>', (30, 32.4, 48)
    frente = dibujo("isotipo-fondo-oscuro", *I)
    clasico = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="15 15 78 78" width="78" height="78"><clipPath id="r"><rect x="18" y="18" width="72" height="72" rx="16"/></clipPath><g clip-path="url(#r)">{fondo}{frente}</g></svg>'
    for d, k in (("mdpi", 1), ("hdpi", 1.5), ("xhdpi", 2), ("xxhdpi", 3), ("xxxhdpi", 4)):
        # Por debajo de 64 px, el dibujo reducido.
        chico = clasico.replace(frente, dibujo("isotipo-reducido-fondo-oscuro", *I)) if 48 * k < 64 else clasico
        png(chico, RES / f"mipmap-{d}/icono.png", round(48 * k))
        png(hoja(108, 108, frente), RES / f"mipmap-{d}/icono_frente.png", round(108 * k))
        png(hoja(108, 108, fondo), RES / f"mipmap-{d}/icono_fondo.png", round(108 * k))
        png(hoja(108, 108, dibujo("isotipo-blanco", *I, "#fff")), RES / f"mipmap-{d}/icono_mono.png", round(108 * k))
    png(clasico, AQUI.parent / "assets/web/icono.png", 192)
    cuadrado = (MARCA / "actual/tv-timer-icono-azul.svg").read_text()
    # La web instalada: el iPhone recorta él mismo las esquinas; Android, hasta un círculo.
    png(clasico, AQUI.parent / "assets/web/icono-512.png", 512)
    png(cuadrado, AQUI.parent / "assets/web/icono-180.png", 180)
    png(cuadrado.replace("><path", '><g transform="translate(256,256) scale(.88) translate(-256,-256)"><path', 1).replace("</svg>", "</g></svg>"), AQUI.parent / "assets/web/icono-lleno.png", 512)
    png(cuadrado, AQUI.parent / "docs/img/icono-512.png", 512)
    for i in ("es-ES", "en-US", "pt-BR"): png(cuadrado, AQUI.parent / f"fastlane/metadata/android/{i}/images/icon.png", 512)
    for d, k in (("xhdpi", 1), ("xxhdpi", 1.5), ("xxxhdpi", 2)): png((MARCA / "actual/tv-timer-banner-androidtv.svg").read_text(), RES / f"drawable-{d}/banner.png", round(320 * k))
    # Los personajes, para la portada
    png(hoja(300, 320, pareja(150, 142, 1.75)), AQUI.parent / "docs/img/pareja.png", 900)
