"""Dibuja el ícono y el banner del TV con los mismos personajes de generar.py. Necesita rsvg-convert.

Ícono adaptable: lienzo de 108 dp, máscara de 72 dp y zona segura de 66 dp de diámetro.
Banner de Android TV: 160 x 90 dp (320 x 180 px en xhdpi), con el nombre incluido.
"""
import base64, math, pathlib, subprocess, sys
from generar import GATO, OSA, AQUI, el, fl, g, nino, rasgos, rc, sh, st, tr
RES = AQUI.parent / "res"
AZUL, AZUL2 = "#2C6CB5", "#3A7EC9"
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


def silueta(quien):
    """Cabeza de un color con los rasgos calados."""
    _, _, orejas = rasgos(quien, GATO if quien == "gato" else OSA, "feliz")
    lleno = "".join(svg(o, "#fff") for o in orejas) + svg(g(rc(0, -87, 70, 58, 28), fl("#ffffff")), "#fff") + svg(g(rc(0, 12, 54, 150, 24), fl("#ffffff")), "#fff")
    boca = svg(g(g(sh((-8, -70, 0, 0, 3, 6), (8, -70, -3, 6, 0, 0)), st("#000000", 4)), g(el(0, -79, 12, 9), el(-14, -91, 11, 14), el(14, -91, 11, 14), fl("#000000"))), "#000")
    return lleno, boca


def candado_reloj(color=None):
    """Candado cuya cara es un reloj, sostenido por una pata de cada uno. Centro en (0, 0), 72 de ancho."""
    if color: return ('<path d="M-16,-22v-5a16,16 0 0 1 32,0v5" fill="none" stroke="#fff" stroke-width="11"/><rect x="-36" y="-26" width="72" height="62" rx="18" fill="#fff"/>'
                      '<circle cy="5" r="21" fill="#000"/><path d="M0,-7V5L9,11" fill="none" stroke="#fff" stroke-width="6" stroke-linecap="round" stroke-linejoin="round"/>')
    pata = lambda x, q: f'<circle cx="{x}" cy="14" r="11" fill="{q["c2"]}"/><circle cx="{x}" cy="12.5" r="10.5" fill="{q["c"]}"/>'
    marcas = "".join(f'<path d="M0,-17.5v3.5" transform="translate(0,5) rotate({a})" stroke="#9DB4C2" stroke-width="3" stroke-linecap="round"/>' for a in (0, 90, 180, 270))
    return ('<path d="M-16,-22v-5a16,16 0 0 1 32,0v5" fill="none" stroke="#fff" stroke-width="18"/><rect x="-36" y="-26" width="72" height="66" rx="18" fill="#fff" stroke="#fff" stroke-width="8"/>'
            f'<path d="M-16,-22v-5a16,16 0 0 1 32,0v5" fill="none" stroke="{ROJO2}" stroke-width="10"/><rect x="-36" y="-22" width="72" height="62" rx="18" fill="{ROJO2}"/><rect x="-36" y="-26" width="72" height="62" rx="18" fill="{ROJO}"/>'
            f'<circle cy="5" r="22.5" fill="#fff"/>{marcas}<path d="M0,-7V5L9,11" fill="none" stroke="#17303F" stroke-width="5" stroke-linecap="round" stroke-linejoin="round"/>') + pata(-40, GATO) + pata(40, OSA)


CX, CY = 0, 70


def pareja(cx, cy, e):
    """La osita delante y el gato detrás, un poco más alto; en medio, el candado con reloj."""
    return f'<g transform="translate({cx},{cy}) scale({e})"><g transform="translate(-27,79)">{busto("gato", -5)}</g><g transform="translate(28,88)">{busto("osa", 5)}</g><g transform="translate({CX},{CY}) scale(.86)">{candado_reloj()}</g></g>'


def mono():
    (a, b), (c, d) = silueta("gato"), silueta("osa")
    A, B = 'transform="translate(-27,79) rotate(-5,0,-60)"', 'transform="translate(28,88) rotate(5,0,-60)"'
    return f'<mask id="m" maskUnits="userSpaceOnUse" x="-200" y="-200" width="400" height="400"><g {A}>{a}{b}</g><g {B} stroke="#000" stroke-width="7">{c.replace("fill=", "stroke=\'#000\' stroke-width=\'7\' fill=")}</g><g {B}>{c}{d}</g><g transform="translate({CX},{CY}) scale(.86)"><rect x="-43" y="-33" width="86" height="90" rx="22" fill="#000"/><path d="M-16,-22v-5a16,16 0 0 1 32,0v5" fill="#000" stroke="#000" stroke-width="24"/>{candado_reloj("mono")}</g></mask><g transform="translate(54.3,49) scale(.39)"><rect x="-140" y="-140" width="280" height="280" fill="#fff" mask="url(#m)"/></g>'


def hoja(w, h, *c): return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w} {h}" width="{w}" height="{h}">{"".join(c)}</svg>'


def png(s, ruta, ancho):
    ruta.parent.mkdir(parents=True, exist_ok=True)
    subprocess.run(["rsvg-convert", "-w", str(ancho), "-o", str(ruta)], input=s.encode(), check=True)


def negativo(ruta, alto=360):
    """Icono en negativo para la pantalla atenuada: solo trazos y ojos encendidos sobre negro, para gastar menos la pantalla."""
    import io, numpy as np
    from PIL import Image
    from scipy import ndimage as nd
    b = subprocess.run(["rsvg-convert", "-w", "2160"], input=hoja(108, 108, mono()).encode(), check=True, capture_output=True).stdout
    m = np.array(Image.open(io.BytesIO(b)).convert("RGBA"))[..., 3] > 127
    m = np.pad(m[np.ix_(m.any(1), m.any(0))], ((60, 0), (60, 60)))
    lejos = lambda q, r: nd.distance_transform_edt(~q) > r
    sale = np.zeros_like(m)
    partes, n = nd.label(m); tam = nd.sum(m, partes, range(1, n + 1)); orden = [i + 1 for i in np.argsort(-tam) if tam[i] > 200]
    # Las piezas de delante tapan el trazo de las de atrás: candado, osita, gato.
    fijas = [partes == i for i in orden]
    grandes = sorted([q for q in fijas if q.sum() > 60000], key=lambda q: -np.argwhere(q)[:, 0].mean())
    # Ojos, narices y bocas: huecos pequeños que se encienden.
    hue, k = nd.label(~m)
    cara = np.zeros_like(m)
    for i in range(1, k + 1):
        if 200 < (hue == i).sum() < 8000: cara |= hue == i
    tapa = np.zeros_like(m)
    for n, q in enumerate(grandes):
        q = q | (cara & nd.binary_fill_holes(q))
        r = np.pad(q, ((0, 40), (0, 0)), mode="edge")
        borde = q & (nd.distance_transform_edt(r)[:-40] <= 16)
        sale |= borde & ((lejos(tapa, 62) & lejos(grandes[0], 125)) if n else True)
        tapa |= q
    for q in fijas:
        if q.sum() <= 60000: sale |= q
    sale |= cara
    # Se quitan los restos sueltos de trazo.
    e, k = nd.label(sale)
    for i in range(1, k + 1):
        if (e == i).sum() < 3500: sale &= e != i
    sale = sale[:np.argwhere(grandes[0])[:, 0].max() + 20]
    a = Image.fromarray((sale * 255).astype("uint8")).resize((round(alto * sale.shape[1] / sale.shape[0]), alto), Image.LANCZOS)
    im = Image.new("RGBA", a.size, "white"); im.putalpha(a); ruta.parent.mkdir(parents=True, exist_ok=True); im.save(ruta)


if __name__ == "__main__":
    negativo(RES / "drawable-nodpi/icono_negativo.png")
    E = .39
    fondo = f'<rect width="108" height="108" fill="{AZUL}"/><circle cx="54" cy="58" r="33" fill="{AZUL2}"/>'
    frente = pareja(54.3, 49, E)
    clip = lambda r: f'<clipPath id="r"><rect x="18" y="18" width="72" height="72" rx="{r}"/></clipPath><g clip-path="url(#r)">{fondo}{frente}</g>'
    clasico = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="15 15 78 78" width="78" height="78">{clip(16)}</svg>'
    tienda = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="18 18 72 72" width="72" height="72">{fondo}{frente}</svg>'
    for d, k in (("mdpi", 1), ("hdpi", 1.5), ("xhdpi", 2), ("xxhdpi", 3), ("xxxhdpi", 4)):
        png(clasico, RES / f"mipmap-{d}/icono.png", round(48 * k))
        png(hoja(108, 108, frente), RES / f"mipmap-{d}/icono_frente.png", round(108 * k))
        png(hoja(108, 108, fondo), RES / f"mipmap-{d}/icono_fondo.png", round(108 * k))
        png(hoja(108, 108, mono()), RES / f"mipmap-{d}/icono_mono.png", round(108 * k))
    png(tienda, AQUI.parent / "docs/img/icono-512.png", 512)
    png(hoja(300, 320, pareja(150, 142, 1.75)), AQUI.parent / "docs/img/pareja.png", 900)
    # Banner. Las letras se convierten en trazos con la fuente de la app.
    from fontTools.ttLib import TTFont; from fontTools.pens.svgPathPen import SVGPathPen
    f = TTFont(AQUI.parent / "assets/nunito.ttf"); gs, cm, u = f.getGlyphSet(), f.getBestCmap(), f["head"].unitsPerEm
    def letras(s, x, y, t, c):
        r = ""
        for q in s:
            p = SVGPathPen(gs); gs[cm[ord(q)]].draw(p); r += f'<path transform="translate({x},{y}) scale({t/u},{-t/u})" d="{p.getCommands()}" fill="{c}"/>'; x += gs[cm[ord(q)]].width * t / u
        return r
    ban = hoja(320, 180, f'<rect width="320" height="180" fill="{AZUL}"/><circle cx="92" cy="100" r="76" fill="{AZUL2}"/>', pareja(92, 80, .98), letras("TV", 184, 90, 40, "#FFFFFF"), letras("Timer", 184, 132, 40, "#FFC857"))
    for d, k in (("xhdpi", 1), ("xxhdpi", 1.5), ("xxxhdpi", 2)): png(ban, RES / f"drawable-{d}/banner.png", round(320 * k))
