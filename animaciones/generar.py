"""Crea las animaciones de TV Timer en Lottie JSON y dotLottie. Personajes y escenas originales.

Cada animación dura 144 cuadros a 30 por segundo y termina igual que empieza.
Subconjunto usado: capas de forma, grupos, rectángulo, elipse, trazado, relleno, trazo y fotogramas clave.
"""
import json, math, pathlib, zipfile
AQUI = pathlib.Path(__file__).parent
RAW = AQUI.parent / "res/raw"
T = 144
AMAR, AMAR2, CORAL, CORAL2 = "#FFC857", "#E8A93A", "#FF8A73", "#E56B55"
TINTA, BLANCO, ROSA = "#17303F", "#FFFFFF", "#FF9FA0"


def rgb(h): return [round(int(h[i:i + 2], 16) / 255, 4) for i in (1, 3, 5)] + [1]
def fijo(v): return {"a": 0, "k": v}


def anim(*k, ease=.42):
    """anim((cuadro, valor), ...). ease=0 es lineal."""
    o, i = {"x": [ease], "y": [0 if ease else 0]}, {"x": [1 - ease], "y": [1]}
    if not ease: o, i = {"x": [.333], "y": [.333]}, {"x": [.667], "y": [.667]}
    k = [(t, v if isinstance(v, (list, tuple)) else [v]) for t, v in k]
    return {"a": 1, "k": [{"t": t, "s": list(v), "o": o, "i": i} if n < len(k) - 1 else {"t": t, "s": list(v)} for n, (t, v) in enumerate(k)]}


def rep(periodo, *k, desde=0, ease=.42):
    """Repite k (0 a 1 del período) hasta cubrir la animación."""
    r = []
    for n in range(T // periodo): r += [(n * periodo + round(f * periodo), v) for f, v in k if not (n and f == 0)]
    return anim(*r, ease=ease)


def v(x): return x if isinstance(x, dict) else fijo(x)
def tr(p=(0, 0), a=(0, 0), s=(100, 100), r=0, o=100): return {"ty": "tr", "p": v(p if isinstance(p, dict) else list(p)), "a": v(list(a)), "s": v(s if isinstance(s, dict) else list(s)), "r": v(r), "o": v(o)}
def g(*it, n="g", **t): return {"ty": "gr", "nm": n, "it": list(it) + [tr(**t)]}
def fl(c, o=100): return {"ty": "fl", "c": fijo(rgb(c)), "o": v(o), "r": 1}
def st(c, w): return {"ty": "st", "c": fijo(rgb(c)), "o": fijo(100), "w": fijo(w), "lc": 2, "lj": 2}
def el(x, y, w, h): return {"ty": "el", "d": 1, "p": fijo([x, y]), "s": fijo([w, h])}
def rc(x, y, w, h, r): return {"ty": "rc", "d": 1, "p": fijo([x, y]), "s": fijo([w, h]), "r": fijo(r)}


def sh(*pts, cerrado=False):
    """Cada punto: (x, y) o (x, y, entrada_x, entrada_y, salida_x, salida_y) con tangentes relativas."""
    p = [tuple(q) + (0,) * (6 - len(q)) for q in pts]
    return {"ty": "sh", "ks": fijo({"i": [[q[2], q[3]] for q in p], "o": [[q[4], q[5]] for q in p], "v": [[q[0], q[1]] for q in p], "c": cerrado})}


def capa(n, ind, *it, **t):
    k = tr(**t); k.pop("ty")
    for c in ("p", "a", "s"):
        if not k[c]["a"]: k[c] = fijo(k[c]["k"] + [100 if c == "s" else 0])
        else:
            for q in k[c]["k"]: q["s"] = q["s"] + [100 if c == "s" else 0]
    return {"ddd": 0, "ind": ind, "ty": 4, "nm": n, "sr": 1, "ks": k, "ao": 0, "shapes": list(it), "ip": 0, "op": T, "st": 0, "bm": 0}


# ---------- Personaje. El origen está entre los pies ----------

GATO = dict(c="#FFB04D", c2="#E88C2E", claro="#FFF3DF", interior="#FFB9B0")
OSA = dict(c="#BE8760", c2="#99653F", claro="#F5DFC5", interior="#F2B8A6")


def rasgos(quien, q, boca):
    """Orejas, hocico y adornos. Devuelve lo que va delante de los ojos, en la frente y detrás de la cabeza."""
    c, c2, claro, inte = q["c"], q["c2"], q["claro"], q["interior"]
    if boca == "feliz": bo = g(g(el(0, -61.5, 7, 4), fl(ROSA)), g(sh((-7, -70, 0, 0, 4.5, 1.5), (7, -70, -4.5, 1.5, 0, 9), (-7, -70, 0, 9, 0, 0), cerrado=True), fl(TINTA)), n="boca")
    elif boca == "risa": bo = g(g(el(0, -60, 9, 5), fl(ROSA)), g(sh((-10, -71, 0, 0, 6, 1.5), (10, -71, -6, 1.5, 0, 13), (-10, -71, 0, 13, 0, 0), cerrado=True), fl(TINTA)), n="boca")
    elif boca == "o": bo = g(el(0, -67, 7, 8), fl(TINTA), n="boca", s=rep(72, (0, [100, 100]), (.5, [80, 60]), (1, [100, 100])), p=(0, -67), a=(0, -67))
    else: bo = g(sh((-8, -71, 0, 0, 1, 5), (0, -71, -1, 5, 1, 5), (8, -71, -1, 5, 0, 0)), st(TINTA, 2.6), n="boca")
    if quien == "gato":
        nariz = g(sh((-4.5, -79), (4.5, -79), (0, -74.5), cerrado=True), fl("#F0787A"), st("#F0787A", 2), n="nariz")
        big = g(*[sh((s * 19, -75 + 4 * i), (s * 39, -78 + 8 * i)) for s in (-1, 1) for i in (0, 1)], st(claro, 2), n="bigotes")
        hoc = g(el(-7, -73, 18, 14), el(7, -73, 18, 14), fl(claro), n="hocico")
        rayas = g(sh((0, -114), (0, -104)), sh((-9, -112), (-7, -104)), sh((9, -112), (7, -104)), sh((-32, -84), (-25, -83)), sh((32, -84), (25, -83)), st(c2, 4), n="rayas")
        ore = [g(g(sh((s * 24, -106), (s * 24, -118), (s * 14, -110), cerrado=True), fl(inte), st(inte, 3)), g(sh((s * 29, -98), (s * 26, -125), (s * 8, -110), cerrado=True), fl(c), st(c, 7)), n="oreja") for s in (-1, 1)]
        return [bo, nariz, big, hoc], [rayas], ore
    nariz = g(g(el(-2, -81.5, 3.5, 2.5), fl(BLANCO, 80)), g(el(0, -80, 11, 8), fl(TINTA)), n="nariz")
    hoc = g(el(0, -73, 31, 24), fl(claro), n="hocico")
    lazo = g(g(el(0, 0, 8, 8), fl("#E8487E")), g(sh((0, 0), (-13, -8, 0, 0, -3, 5), (-13, 8, -3, -5, 0, 0), cerrado=True), sh((0, 0), (13, -8, 0, 0, 3, 5), (13, 8, 3, -5, 0, 0), cerrado=True), fl("#FF6F9F"), st("#FF6F9F", 3)), p=(20, -112), r=22, n="lazo")
    ore = [g(g(el(s * 25, -107, 12, 12), fl(inte)), g(el(s * 25, -108, 24, 24), fl(c)), n="oreja") for s in (-1, 1)]
    return [bo, nariz, hoc], [lazo], ore


def nino(x, y, quien, brazo_i=0, brazo_d=0, salto=0, giro=0, aplasta=(100, 100), pierna_i=0, pierna_d=0, mira=(0, 0), ojos="abiertos", boca="feliz", gorro=False, desfase=0, casco=None, patin=None, mano_i=(), mano_d=(), brazos=None, piernas=None):
    q = GATO if quien == "gato" else OSA
    c, c2, claro = q["c"], q["c2"], q["claro"]
    parp = [(0, [100, 100]), (40 + desfase, [100, 100]), (43 + desfase, [100, 8]), (46 + desfase, [100, 100]), (100 + desfase, [100, 100]), (103 + desfase, [100, 8]), (106 + desfase, [100, 100]), (T, [100, 100])]
    if ojos == "abiertos":
        pup = lambda: g(g(el(-2, -3, 3.4, 3.4), fl(BLANCO)), g(el(0, 0, 9, 11), fl(TINTA)), p=mira)
        ojo = [g(*[g(pup(), p=(s * 13, -91)) for s in (-1, 1)], *[g(el(s * 13, -91, 17, 19), fl(BLANCO)) for s in (-1, 1)], p=(0, -91), a=(0, -91), s=anim(*parp), n="ojos")]
    elif ojos == "risa": ojo = [g(sh((s * 13 - 7, -88, 0, 0, 2, -8), (s * 13 + 7, -88, -2, -8, 0, 0)), st(TINTA, 3.4), n="ojo") for s in (-1, 1)]
    else: ojo = [g(sh((s * 14 - 6, -90, 0, 0, 2, 5), (s * 14 + 6, -90, -2, 5, 0, 0)), st(TINTA, 3), n="ojo") for s in (-1, 1)]
    delante, frente, orejas = rasgos(quien, q, boca)
    if gorro: frente = [g(g(el(33, -121, 11, 11), fl(BLANCO)), g(rc(0, -109, 46, 9, 4.5), fl(BLANCO)), g(sh((-21, -110, 0, 0, 2, -20), (4, -134, -14, -2, 16, 2), (32, -121, -4, -10, 0, 0), (21, -110, 0, 0, 0, 0), cerrado=True), fl("#6E8FE8")), n="gorro")]
    if casco: frente = (frente if quien == "osa" else []) + [g(g(sh((-14, -124, 0, 0, -2, 8), (-15, -107)), sh((1, -127, 0, 0, 0, 8), (1, -107)), sh((16, -124, 0, 0, 2, 8), (17, -107)), st(casco[1], 4)), g(rc(0, -105, 72, 8, 4), fl(casco[1])), g(sh((-34, -104, 0, 0, 0, -20), (0, -133, -22, 0, 22, 0), (34, -104, 0, -20, 0, 0), cerrado=True), fl(casco[0])), n="casco")]
    mej = [g(el(-26, -76, 10, 7), el(26, -76, 10, 7), fl(ROSA, 80), n="mejillas")]
    cab = g(*delante, *mej, *ojo, *frente, g(rc(0, -87, 68, 56, 27), fl(c)), g(rc(2, -85, 68, 56, 27), fl(c2)), *orejas, n="cabeza")
    panuelo = [g(g(sh((-15, -56), (15, -56), (3, -44), cerrado=True), fl("#3E8EDB"), st("#3E8EDB", 5)), n="panuelo")] if quien == "gato" else []
    cuerpo = g(g(el(0, -34, 28, 34), fl(claro)), g(rc(0, -38, 46, 54, 21), fl(c)), g(rc(2, -37, 46, 54, 21), fl(c2)), n="cuerpo")
    cola = g(sh((0, 0, 0, 0, 16, 2), (22, -22, 2, 12, -2, -10), (30, -40, -8, 4, 0, 0)), st(c2, 8), p=(17, -20), r=anim((0, -8), (36, 10), (72, -8), (108, 10), (T, -8)), n="cola") if quien == "gato" else g(el(23, -22, 15, 15), fl(c2), n="cola")
    def brazo(s, r): return g(*(mano_i if s < 0 else mano_d), g(el(s * 19, 16, 13, 13), fl(c)), g(sh((0, 0, 0, 0, s * 8, 6), (s * 18, 14, -s * 4, -2, 0, 0)), st(c2, 9)), p=(s * 20, -52), r=r, n="brazo")
    def bota(s): return [g(el(s * 3 - 7, 31, 8, 8), el(s * 3 + 7, 31, 8, 8), fl("#FFE7A3")), g(rc(s * 3, 25.5, 26, 5, 2.5), fl(BLANCO)), g(sh((s * 3 - 10, 9), (s * 3 + 4, 9), (s * 3 + 11, 19), (s * 3 + 11, 23), (s * 3 - 10, 23), cerrado=True), fl(patin), st(patin, 3))] if patin else []
    def pierna(s, r): return g(*bota(s), g(rc(s * 3, 16, 20, 11, 5.5), fl(c)), g(sh((0, 0), (0, 12)), st(c2, 11)), p=(s * 12, -20), r=r, n="pierna")
    arriba = g(cab, *panuelo, *(brazos or (brazo(-1, brazo_i), brazo(1, brazo_d))), cuerpo, *(piernas or (pierna(-1, pierna_i), pierna(1, pierna_d))) if piernas != [] else (), cola, s=aplasta, r=giro, n="pose")
    return g(g(arriba, p=salto) if isinstance(salto, dict) else arriba, p=(x, y), n=quien)


# ---------- Fondos sobrios de 400 x 230, transparentes: solo el piso y unos detalles ----------

PISO, DETALLE = "#22394A", "#2C4A5E"


def dia():
    mota = lambda x, y, r, d: g(el(0, 0, r, r), fl(DETALLE), p=anim((0, [x, y]), (72, [x, y - d]), (T, [x, y])), n="detalle")
    mas = lambda x, y, d: g(sh((-6, 0), (6, 0)), sh((0, -6), (0, 6)), st(DETALLE, 4), p=(x, y), r=anim((0, 0), (72, d), (T, 0)), n="detalle")
    return [mota(36, 96, 14, 8), mota(366, 120, 10, 7), mota(196, 26, 9, -6), mas(62, 40, 45), mas(346, 52, -45), g(el(200, 208, 372, 30), fl(PISO), n="piso")]


def noche():
    est = [g(sh((0, -5, 0, 0, 1, 4), (5, 0, -4, -1, -4, 1), (0, 5, 1, -4, -1, -4), (-5, 0, 4, 1, 4, -1), cerrado=True), fl("#FFE7A3"), p=(x, y), s=anim((0, [e, e]), (36 + 12 * (i % 4), [e * .4, e * .4]), (T, [e, e])), n="estrella") for i, (x, y, e) in enumerate(((40, 64, 120), (104, 30, 90), (262, 40, 100), (382, 112, 90)))]
    luna = g(sh((8, -24, 0, 0, -10, 8), (24, 10, -16, 4, -6, 11), (-2, 25, 11, 0, -14, 0), (-27, 0, 0, 14, 0, -15), (8, -24, -15, -4, 0, 0), cerrado=True), fl("#FFE7A3"), p=anim((0, [338, 52]), (72, [338, 57]), (T, [338, 52])), n="luna")
    return est + [luna, g(el(200, 214, 372, 28), fl(PISO), n="piso")]


def notas(c, x, y, t0, dx):
    """Nota musical que sube y se desvanece; en el corte es invisible."""
    f = [(0, 0), (t0, 0), (t0 + 12, 100), (t0 + 40, 100), (t0 + 56, 0), (T, 0)]
    return g(g(el(0, 0, 11, 8), fl(c)), g(sh((4.5, -1), (4.5, -20), (13, -16)), st(c, 3)), p=anim((0, [x, y]), (t0, [x, y]), (t0 + 56, [x + dx, y - 62]), (T, [x + dx, y - 62])), o=anim(*f), n="nota")


# ---------- Escenas ----------

def pelota():
    # La pelota va y vuelve cada 48 cuadros; 24 por tramo.
    X = rep(48, (0, [148, 0]), (.5, [252, 0]), (1, [148, 0]), ease=0)
    y = []
    for n in range(7):
        y.append((n * 24, [0, 118]))
        if n < 6: y.append((n * 24 + 12, [0, 52]))
    ky = anim(*y)["k"]
    for n, q in enumerate(ky[:-1]):
        q["o"], q["i"] = ({"x": [.33], "y": [.6]}, {"x": [.67], "y": [1]}) if n % 2 == 0 else ({"x": [.33], "y": [0]}, {"x": [.67], "y": [.4]})
    bola = g(g(g(g(el(-4, -5, 6, 6), fl(BLANCO, 80)), g(sh((-12, -5, 0, 0, 8, 5), (12, -5, -8, 5, 0, 0)), sh((-12, 6, 0, 0, 8, -5), (12, 6, -8, -5, 0, 0)), st(BLANCO, 3)), g(el(0, 0, 28, 28), fl("#4D8DF0")), r=rep(48, (0, 0), (.5, 180), (1, 0), ease=0)), p={"a": 1, "k": ky}), p=X, n="pelota")
    ini = (0, [108, 90]), (.17, [100, 100]), (.83, [98, 103]), (1, [108, 90])
    med = (0, [100, 100]), (.33, [98, 103]), (.5, [108, 90]), (.67, [100, 100]), (1, [100, 100])
    m = rep(48, (0, [-3, 1]), (.25, [0, -3]), (.5, [3, 1]), (.75, [0, -3]), (1, [-3, 1]))
    a = nino(106, 206, "gato", brazo_i=rep(48, (0, 10), (.5, 50), (1, 10)), brazo_d=rep(48, (0, -75), (.25, -20), (.75, -30), (1, -75)), aplasta=rep(48, *ini), giro=rep(48, (0, 5), (.3, 0), (.7, -3), (1, 5)), mira=m)
    b = nino(294, 206, "osa", brazo_d=rep(48, (0, -50), (.5, -10), (1, -50)), brazo_i=rep(48, (0, 30), (.25, 30), (.5, 75), (.75, 20), (1, 30)), aplasta=rep(48, *med), giro=rep(48, (0, 3), (.3, 3), (.5, -5), (.8, 0), (1, 3)), mira=m, desfase=18)
    return [capa("pelota", 1, bola), capa("personajes", 2, a, b), capa("fondo", 3, *dia())]


def libro():
    lee = rep(72, (0, [-3, 3]), (.45, [3, 3]), (.55, [-3, 4]), (1, [-3, 3]))
    a = nino(152, 208, "gato", brazo_d=-8, brazo_i=30, mira=lee, giro=anim((0, 3), (72, 1), (T, 3)), boca="feliz")
    b = nino(248, 208, "osa", brazo_i=8, brazo_d=-30, mira=lee, giro=anim((0, -3), (72, -1), (T, -3)), desfase=24)
    hoja = lambda s, c: sh((0, 0, 0, 0, s * 14, -9), (s * 44, -5, -s * 12, -5, 0, 0), (s * 44, 34, 0, 0, -s * 12, -5), (0, 40, s * 14, -9, 0, 0), cerrado=True)
    lin = lambda s: g(*[sh((s * 10, 8 + i * 8, 0, 0, s * 8, -4), (s * 36, 5 + i * 8, -s * 8, -3, 0, 0)) for i in range(3)], st("#C9D6DC", 2.5))
    pasa = g(g(hoja(1, 0), fl("#F4F0E2")), p=(200, 162), s=anim((0, [100, 100]), (50, [100, 100]), (66, [0, 104]), (82, [-100, 100]), (T - 1, [-100, 100]), (T, [100, 100])), o=anim((0, 100), (82, 100), (88, 0), (T - 4, 0), (T, 100)), n="hoja")
    lib = [pasa, g(lin(-1), lin(1), p=(200, 162)), g(hoja(-1, 0), hoja(1, 0), fl(BLANCO), p=(200, 162)), g(rc(200, 182, 98, 46, 7), fl("#7A5CE0"), n="tapa")]
    ideas = []
    for n, (x, c, t0) in enumerate(((176, AMAR, 6), (204, "#FF7FA8", 42), (226, "#A48BFF", 78))):
        ideas.append(g(sh((0, -9), (2.6, -2.8), (9, -2.6), (4, 1.6), (5.6, 8), (0, 4.4), (-5.6, 8), (-4, 1.6), (-9, -2.6), (-2.6, -2.8), cerrado=True), fl(c), st(c, 3), p=anim((0, [x, 140]), (t0, [x, 140]), (t0 + 58, [x + (n - 1) * 26, 44]), (T, [x + (n - 1) * 26, 44])),
                       o=anim((0, 0), (t0, 0), (t0 + 12, 100), (t0 + 42, 100), (t0 + 58, 0), (T, 0)), r=anim((0, 0), (T, 90)), n="estrella"))
    return [capa("libro", 1, *lib), capa("personajes", 2, a, b), capa("ideas", 3, *ideas), capa("fondo", 4, *dia())]


def baile():
    def d(x, quien, s, des):
        sal = (0, [0, 0]), (.25, [0, -16]), (.5, [0, 0]), (.75, [0, -16]), (1, [0, 0])
        return nino(x, 206, quien, salto=rep(48, *sal), giro=rep(48, (0, 0), (.25, 7 * s), (.5, 0), (.75, -7 * s), (1, 0)), aplasta=rep(48, (0, [107, 91]), (.25, [96, 105]), (.5, [107, 91]), (.75, [96, 105]), (1, [107, 91])),
                    brazo_i=rep(48, (0, 40), (.25, 115), (.5, 40), (.75, 80), (1, 40)), brazo_d=rep(48, (0, -40), (.25, -80), (.5, -40), (.75, -115), (1, -40)),
                    pierna_i=rep(48, (0, 0), (.25, 24 * s), (.5, 0), (.75, 4), (1, 0)), pierna_d=rep(48, (0, 0), (.25, -4), (.5, 0), (.75, -24 * s), (1, 0)), desfase=des)
    n = [notas("#A48BFF", 40, 128, 4, -14), notas(CORAL2, 200, 104, 40, 10), notas("#6FC3FF", 356, 130, 76, 12), notas("#A48BFF", 196, 110, 84, -14)]
    return [capa("notas", 1, *n), capa("personajes", 2, d(130, "gato", 1, 0), d(270, "osa", -1, 20)), capa("fondo", 3, *dia())]


def pintar():
    """El cuadro se llena paso a paso y se borra antes de repetir."""
    pinta = lambda: rep(24, (0, -58), (.5, -36), (1, -58))
    pincel = lambda s, c: (g(g(sh((s * 19, 16), (s * 34, 25)), st("#C98B4E", 4)), g(sh((s * 36, 26), (s * 41, 29)), st(c, 7)), n="pincel"),)
    paleta = (g(g(el(-31, 15, 6, 6), fl("#FF7FA8")), g(el(-23, 11, 6, 6), fl(AMAR)), g(el(-20, 19, 6, 6), fl("#4D8DF0")), g(el(-25, 16, 30, 22), fl("#E9C79A")), n="paleta"),)
    a = nino(88, 206, "gato", brazo_d=pinta(), brazo_i=rep(72, (0, 8), (.5, 16), (1, 8)), mano_d=pincel(1, CORAL), mano_i=paleta, mira=rep(48, (0, [3, -1]), (.5, [3, 2]), (1, [3, -1])), giro=rep(48, (0, 2), (.5, 5), (1, 2)))
    b = nino(312, 206, "osa", brazo_i=rep(36, (0, 34), (.5, 60), (1, 34)), brazo_d=-12, mano_i=pincel(-1, "#A48BFF"), mira=rep(48, (0, [-3, 2]), (.5, [-3, -1]), (1, [-3, 2])), giro=rep(48, (0, -5), (.5, -2), (1, -5)), desfase=22)
    def ap(t, x, y, *f): return g(*f, p=(x, y), s=anim((0, [0, 0]), (t, [0, 0]), (t + 9, [118, 118]), (t + 14, [100, 100]), (T, [100, 100])), o=anim((0, 0), (t, 0), (t + 3, 100), (128, 100), (138, 0), (T, 0)), n="trazo")
    arco = lambda d, c: g(sh((-d, 0, 0, 0, 0, -d * .56 * 2 / 1.12), (0, -d, -d * .56, 0, d * .56, 0), (d, 0, 0, -d * 1, 0, 0)), st(c, 6))
    petalos = g(*[el(6 * math.cos(q * 1.2566), 6 * math.sin(q * 1.2566), 8, 8) for q in range(5)], fl("#FF7FA8"))
    dib = [ap(100, 171, 141, g(el(0, 0, 6, 6), fl(AMAR)), petalos, g(sh((0, 6), (0, 20)), st("#3FA66B", 3))),
           ap(82, 226, 146, g(rc(0, 7, 8, 12, 2), fl("#7A5CE0")), g(rc(0, 3, 26, 20, 2), fl(AMAR)), g(sh((-17, -7), (0, -21), (17, -7), cerrado=True), fl(CORAL2), st(CORAL2, 3))),
           ap(58, 200, 158, g(rc(0, 0, 100, 16, 5), fl("#6CCB8F"))),
           ap(34, 194, 146, arco(36, "#FF7A6B"), arco(30, AMAR), arco(24, "#5DB2FF")),
           ap(10, 234, 90, g(el(0, 0, 20, 20), fl("#FFB52E")))]
    cab = [*dib, g(rc(200, 121, 108, 92, 4), fl("#FFFDF6")), g(rc(200, 121, 120, 104, 7), fl("#C98B4E")), g(rc(200, 177, 132, 9, 4), fl("#A86F38")), g(sh((176, 180), (164, 208)), sh((224, 180), (236, 208)), sh((200, 70), (200, 60)), st("#A86F38", 8))]
    return [capa("personajes", 1, a, b), capa("caballete", 2, *cab), capa("fondo", 3, *dia())]


def paseo(detras):
    """Fondo que avanza hacia la izquierda: nubes y rayas del camino, invisibles al reiniciar."""
    r = []
    for n in range(6):
        t0 = n * 24
        x = lambda t: 356 - (t - t0) % T * 312 / T
        k, o = ([(0, [x(0), 210]), (T, [x(0) - 312, 210])], [(0, 0), (12, 100), (T - 12, 100), (T, 0)]) if not t0 else ([(0, [x(0), 210]), (t0, [44, 210]), (t0 + 1, [356, 210]), (T, [x(0), 210])], [(0, 100), (t0 - 12, 100), (t0, 0), (t0 + 1, 0), (t0 + 13, 100), (T, 100)])
        if t0 and t0 + 13 >= T: o = o[:-2] + [(T, 100)]
        if t0 and t0 - 12 <= 0: o = [(0, 100)] + o[2:]
        r.append(g(g(sh((-9, 0), (9, 0)), st("#4A6B80", 4)), p=anim(*k, ease=0), o=anim(*o, ease=0), n="raya"))
    nube = lambda x, y, d: g(g(el(-12, 2, 22, 16), el(2, -4, 28, 24), el(16, 3, 20, 14), fl(DETALLE)), p=anim((0, [x + d, y]), (T, [x - d, y]), ease=0), o=anim((0, 0), (24, 100), (T - 24, 100), (T, 0)), n="nube")
    return r + [nube(200, 34, 50), nube(70, 52, 34), nube(350, 62, 34), g(el(200, 208, 372, 30), fl(PISO), n="piso")]


def bicicleta():
    def bici(x, quien, color, oscuro, cas, fase, des):
        H, K, R, A, B = (-12, -61), (-1, -25), 8.5, 24.5, 24   # cadera, eje, biela, muslo y pantorrilla
        tr_ = GATO if quien == "gato" else OSA
        def pierna(m, lejos):
            mu, pa = [], []
            for f in range(0, T + 1, 4):
                q = 2 * math.pi * (f / 48) + m
                px, py = K[0] + R * math.cos(q) - H[0], K[1] - 6 + R * math.sin(q) - H[1]
                d = min(math.hypot(px, py), A + B - .1)
                base, al = math.atan2(py, px), math.acos((A * A + d * d - B * B) / (2 * A * d))
                u = base - al; kx, ky = A * math.cos(u), A * math.sin(u); w = math.atan2(py - ky, px - kx)
                mu.append((f, math.degrees(u))); pa.append((f, math.degrees(w - u)))
            c = tr_["c2"] if lejos else tr_["c"]
            return g(g(g(rc(B + 2, -4, 9, 18, 4.5), fl(oscuro if lejos else color)), g(sh((0, 0), (B - 2, 0)), st(c, 9)), p=(A, 0), r=anim(*pa, ease=0)), g(sh((0, 0), (A, 0)), st(c, 10)), p=H, r=anim(*mu, ease=0), n="pierna")
        def rueda(rx):
            return g(g(g(el(0, 0, 7, 7), fl("#DCE6EC")), g(*[sh((19 * math.cos(q), 19 * math.sin(q)), (-19 * math.cos(q), -19 * math.sin(q))) for q in (0, math.pi / 3, 2 * math.pi / 3)], st("#8FA9B8", 2)), g(el(0, 0, 40, 40), st("#DCE6EC", 3)), g(el(0, 0, 46, 46), st("#0C161D", 5)), r=anim((0, 0), (T, 1080), ease=0)), p=(rx, -25), n="rueda")
        biela = g(g(sh((-R, 0), (R, 0)), st("#DCE6EC", 4)), g(el(0, 0, 13, 13), fl(oscuro)), p=K, r=anim((0, math.degrees(fase)), (T, math.degrees(fase) + 1080), ease=0), n="biela")
        manillar = g(g(sh((21, -76), (30, -77)), st("#0C161D", 6)), g(sh((38, -25), (28, -66), (30, -77)), st(oscuro, 5)), n="manillar")
        cuadro = g(g(sh((-20, -58), (-4, -58)), st("#0C161D", 8)), g(sh((-38, -25), K, (30, -56), (-9, -50), (-38, -25)), sh((-12, -57), K), st(color, 6)), n="cuadro")
        q = tr_["c2"]
        mano = lambda: g(el(40, -36, 12, 12), fl(tr_["c"]))
        br = (g(mano(), g(sh((-17, -51, 0, 0, 4, 20), (38, -36, -24, 10, 0, 0)), st(q, 9)), n="brazo"), g(sh((20, -52, 0, 0, 6, 4), (38, -36, -6, -4, 0, 0)), st(q, 9), n="brazo"))
        n = g(nino(-12, -47, quien, brazos=br, piernas=[], casco=cas, mira=(2.5, 0), giro=rep(48, (0, -1.5), (.5, 1.5), (1, -1.5)), desfase=des), s=(84, 84), a=(-12, -47), p=(-12, -47))
        return g(pierna(fase, False), n, biela, manillar, cuadro, pierna(fase + math.pi, True), rueda(-38), rueda(38), p=rep(24, (0, [x, 209]), (.5, [x, 207]), (1, [x, 209])), s=(108, 108), n="bicicleta")
    return [capa("bicicletas", 1, bici(304, "gato", "#FF7A6B", "#C95446", ("#4D8DF0", "#2F69C4"), 0, 0), bici(110, "osa", "#5DC98A", "#3A9A65", ("#FF7FA8", "#D9527F"), 2, 20)), capa("fondo", 2, *paseo(0))]


def patines():
    def p(x, quien, s, cas, bota, des):
        m = lambda a, b: rep(72, (0, a), (.5, b), (1, a))
        n = nino(0, 0, quien, casco=cas, patin=bota, giro=m(-7 * s, 7 * s), brazo_i=m(62, 18), brazo_d=m(-18, -62), pierna_i=rep(72, (0, 2), (.25, 26), (.5, 4), (1, 2)), pierna_d=rep(72, (0, -4), (.5, -2), (.75, -26), (1, -4)), mira=m([-2 * s, 0], [2 * s, 0]), desfase=des)
        return g(n, p=rep(72, (0, [x - 24 * s, 191]), (.25, [x, 188]), (.5, [x + 24 * s, 191]), (.75, [x, 188]), (1, [x - 24 * s, 191])), n="patinador")
    raya = lambda x, y, t0, d: g(sh((-9, 0), (9, 0)), st("#4A6B80", 4), p=anim((0, [x, y]), (t0, [x, y]), (t0 + 30, [x + d, y]), (T, [x + d, y])), o=anim((0, 0), (t0, 0), (t0 + 8, 100), (t0 + 30, 0), (T, 0)), n="raya")
    ray = [raya(48, 206, 6, -22), raya(200, 212, 40, 22), raya(352, 206, 78, 22), raya(200, 212, 108, -22)]
    return [capa("personajes", 1, p(118, "gato", 1, ("#5DC98A", "#3A9A65"), "#4D8DF0", 0), p(282, "osa", -1, ("#FFC857", "#E0A02E"), "#FF6F9F", 20)), capa("rayas", 2, *ray), capa("fondo", 3, *dia())]


def dormir():
    res = lambda f: anim((0, [100, 100]), (72, [100 + f, 100 + f]), (T, [100, 100]))
    a = nino(140, 214, "gato", ojos="cerrados", boca="o", gorro=True, giro=5, aplasta=res(3))
    b = nino(262, 214, "osa", ojos="cerrados", boca="calma", giro=-6, aplasta=res(-2))
    manta = [g(*[g(el(x, y, 9, 9), fl("#9FB8FF")) for x, y in ((92, 196), (150, 206), (206, 194), (262, 207), (312, 196))], n="lunares"), g(rc(201, 174, 290, 13, 6.5), fl("#DCE6FF")), g(sh((56, 176, 0, 0, 70, -8), (346, 176, -70, 8, 0, 0), (346, 212, 0, 0, 0, 7), (334, 222, 7, 0, 0, 0), (68, 222, 0, 0, -7, 0), (56, 212, 0, 7, 0, 0), cerrado=True), fl("#6E8FE8"))]
    z = []
    for n, t0 in enumerate((2, 44, 84)):
        z.append(g(sh((-5, -6), (5, -6), (-5, 6), (5, 6)), st(BLANCO, 3.4), p=anim((0, [184, 84]), (t0, [184, 84]), (t0 + 58, [212 + 6 * n, 26]), (T, [212 + 6 * n, 26])), s=anim((0, [60, 60]), (t0, [60, 60]), (t0 + 58, [130, 130]), (T, [130, 130])),
                   o=anim((0, 0), (t0, 0), (t0 + 14, 100), (t0 + 40, 100), (t0 + 58, 0), (T, 0)), n="z"))
    return [capa("z", 1, *z), capa("manta", 2, g(*manta, p=(201, 222), a=(201, 222), s=anim((0, [100, 100]), (72, [100, 104]), (T, [100, 100])))), capa("personajes", 3, a, b), capa("fondo", 4, *noche())]


# ---------- La mañana, antes de que se pueda usar el TV ----------

def levantar():
    """Asoman de la manta, se estiran y miran salir el sol."""
    def uno(x, quien, d, des):
        q = GATO if quien == "gato" else OSA
        k = lambda a, b: anim((0, a), (8 + d, a), (30 + d, b), (104 + d, b), (132, a), (T, a))
        # Brazos más largos que los de siempre: al estirarse, las manos quedan a los lados de la cabeza.
        def brazo(s): return g(g(el(s * 29, 14, 15, 15), fl(q["c"])), g(sh((0, 0, 0, 0, s * 9, 7), (s * 27, 12, -s * 5, 0, 0, 0)), st(q["c2"], 9)), p=(s * 19, -50), r=anim((0, 0), (24 + d, 0), (44 + d, -s * 82), (58 + d, -s * 66), (74 + d, -s * 82), (100 + d, 0), (T, 0)), n="brazo")
        return nino(x, 206, quien, salto=k([0, 34], [0, -10]), brazos=(brazo(-1), brazo(1)), piernas=[], giro=anim((0, 0), (44 + d, -4), (74 + d, 4), (102 + d, 0), (T, 0)), desfase=des)
    manta = [g(*[g(el(x, y, 9, 9), fl("#FFE7A3")) for x, y in ((92, 200), (150, 211), (206, 198), (262, 212), (312, 200))], n="lunares"), g(rc(201, 179, 290, 13, 6.5), fl("#FFF3DF")), g(sh((56, 181, 0, 0, 70, -8), (346, 181, -70, 8, 0, 0), (346, 219, 0, 0, 0, 7), (334, 229, 7, 0, 0, 0), (68, 229, 0, 0, -7, 0), (56, 219, 0, 7, 0, 0), cerrado=True), fl("#6CCB8F"))]
    rayo = lambda q: sh((25 * math.cos(q), 25 * math.sin(q)), (33 * math.cos(q), 33 * math.sin(q)))
    sol = g(g(el(0, 0, 38, 38), fl(AMAR)), g(*[rayo(q * math.pi / 4) for q in range(8)], st(AMAR, 4), r=anim((0, 0), (T, 90), ease=0)), p=anim((0, [201, 62]), (60, [201, 40]), (110, [201, 40]), (T, [201, 62])), n="sol")
    return [capa("manta", 1, *manta), capa("personajes", 2, uno(126, "gato", 0, 0), uno(276, "osa", 12, 20)), capa("sol", 3, sol), capa("fondo", 4, *dia())]


def desayuno():
    """Con la cuchara, del plato a la boca."""
    def uno(x, quien, s, des):
        q = GATO if quien == "gato" else OSA
        # La mano pasa delante de la cara: va aparte, encima del personaje.
        cuchara = g(g(el(-s * 17, -8, 11, 7), fl("#EAF1F6")), g(sh((-s * 12, -6), (0, 0)), st("#C9D6DC", 3)), g(el(0, 0, 14, 14), fl(q["c"])), p=rep(72, (0, [x + s * 32, 164]), (.32, [x + s * 21, 146]), (.55, [x + s * 21, 146]), (.85, [x + s * 32, 164]), (1, [x + s * 32, 164])), r=rep(72, (0, s * -28), (.32, 0), (.55, 0), (.85, s * -28), (1, s * -28)), n="cuchara")
        vapor = [g(sh((0, 0, 0, 0, 5, -5), (0, -12, -5, 5, 5, -5), (0, -24, -5, 5, 0, 0)), st("#B9CCD8", 2.6), p=anim((0, [x + d, 172]), (t, [x + d, 172]), (t + 54, [x + d, 152]), (T, [x + d, 152])), o=anim((0, 0), (t, 0), (t + 16, 80), (t + 54, 0), (T, 0)), n="vapor") for d, t in ((-s * 36, 6), (-s * 28, 58))]
        plato = g(g(el(0, -9, 44, 9), fl("#FFE7A3")), g(sh((-25, -9), (25, -9), (14, 9, 6, -4, 0, 0), (-14, 9, 0, 0, -6, -4), cerrado=True), fl(CORAL if s > 0 else "#4D8DF0")), p=(x, 180), n="plato")
        return [plato, cuchara, *vapor], nino(x, 214, quien, brazo_i=16, brazo_d=-16, brazos=None, mira=rep(72, (0, [0, 3]), (.32, [0, 1]), (.55, [0, 1]), (.85, [0, 3]), (1, [0, 3])), aplasta=rep(72, (0, [100, 100]), (.4, [102, 98]), (1, [100, 100])), desfase=des)
    a, na = uno(118, "gato", 1, 0); b, nb = uno(282, "osa", -1, 22)
    vaso = g(g(rc(0, 3, 15, 17, 3), fl("#FFFDF6")), g(rc(0, 0, 18, 26, 4), fl("#9FC8E8")), p=(182, 174), n="leche")
    pan = g(g(sh((-8, -3), (-4, 3)), sh((1, -5), (4, 3)), st("#C98B4E", 2.4)), g(rc(0, 0, 32, 15, 7.5), fl("#E9B872")), p=(222, 180), n="pan")
    mesa = [g(rc(200, 192, 330, 11, 5.5), fl("#E9C79A")), g(rc(200, 206, 306, 26, 6), fl("#C98B4E"))]
    return [capa("mesa", 1, *a, *b, vaso, pan, *mesa), capa("personajes", 2, na, nb), capa("fondo", 3, *dia())]


def dientes():
    """El cepillo va y viene; suben burbujas."""
    def uno(x, quien, s, c, des):
        q = GATO if quien == "gato" else OSA
        va = rep(24, (0, [x + s * 1, 0]), (.5, [x + s * 9, 0]), (1, [x + s * 1, 0]))
        cepillo = g(g(el(s * 30, 143, 14, 14), fl(q["c"])), g(rc(s * 6, 139, 13, 7, 2), fl(BLANCO)), g(sh((s * 0, 144), (s * 34, 143)), st(c, 5)), g(sh((s * 24, 160, 0, 0, s * 14, 2), (s * 31, 144, s * 6, 6, 0, 0)), st(q["c2"], 9)), p=va, n="cepillo")
        espuma = g(g(el(-7, 0, 9, 9), el(1, 3, 11, 10), el(9, 0, 8, 8), fl(BLANCO)), p=(x - s * 4, 142), s=rep(24, (0, [92, 92]), (.5, [112, 112]), (1, [92, 92])), n="espuma")
        # El brazo del cepillo se dibuja con él; el otro queda en la cintura.
        otro = g(g(el(-s * 19, 16, 13, 13), fl(q["c"])), g(sh((0, 0, 0, 0, -s * 8, 6), (-s * 18, 14, s * 4, -2, 0, 0)), st(q["c2"], 9)), p=(-s * 20, -52), n="brazo")
        return [cepillo, espuma], nino(x, 208, quien, brazos=(otro,), giro=rep(48, (0, -2), (.5, 2), (1, -2)), desfase=des)
    a, na = uno(112, "gato", 1, "#4D8DF0", 0); b, nb = uno(288, "osa", -1, "#FF6F9F", 20)
    bur = [g(g(el(-2, -2, 3, 3), fl(BLANCO)), g(el(0, 0, r, r), fl("#9FD8F5", 70)), p=anim((0, [x, 150]), (t, [x, 150]), (t + 66, [x + d, 40]), (T, [x + d, 40])), o=anim((0, 0), (t, 0), (t + 10, 100), (t + 50, 100), (t + 66, 0), (T, 0)), n="burbuja") for x, d, r, t in ((186, -16, 13, 4), (206, 14, 17, 34), (194, 6, 11, 72))]
    lava = g(g(sh((0, -30), (0, -44, 0, 0, 0, -9), (13, -44, 0, -9, 0, 0), (13, -39)), st("#C9D6DC", 6)), g(rc(0, -24, 78, 11, 5.5), fl("#F4F8FA")), g(sh((-33, -20), (33, -20), (20, 0, 8, -5, 0, 0), (-20, 0, 0, 0, -8, -5), cerrado=True), fl("#DCE6EC")), g(rc(0, 17, 20, 38, 4), fl("#C9D6DC")), p=(200, 176), n="lavabo")
    return [capa("cepillos", 1, *a, *b), capa("burbujas", 2, *bur), capa("personajes", 3, na, nb), capa("lavabo", 4, lava), capa("fondo", 5, *dia())]


def colegio():
    """Con la mochila puesta, caminando."""
    def uno(x, quien, c, c2, f, des):
        m = lambda a, b: rep(48, (0, a if f else b), (.5, b if f else a), (1, a if f else b))
        tira = g(*[sh((s * 13, -57, 0, 0, s * 4, 8), (s * 15, -34, s * 3, -8, 0, 0)) for s in (-1, 1)], st(c, 5), n="tiras")
        moch = g(g(rc(-24, -30, 13, 17, 4), fl(c2)), g(rc(-20, -40, 34, 44, 11), fl(c)), g(sh((-26, -61, 0, 0, 0, -8), (-14, -61, 0, -8, 0, 0)), st(c2, 4)), n="mochila")
        # Las tiras van sobre el cuerpo y bajo la cabeza: el personaje se arma en dos partes.
        n = nino(0, 0, quien, brazo_i=m(34, -22), brazo_d=m(22, -34), pierna_i=m(-24, 22), pierna_d=m(22, -24), mira=(3, 0), giro=m(-2, 3), desfase=des)
        pose = n["it"][0]["it"]; k = next(i for i, z in enumerate(pose) if z.get("nm") == "cabeza"); pose.insert(k + 1, tira); pose.insert(len(pose) - 1, moch)
        return g(n, p=rep(24, (0, [x, 208]), (.5, [x, 203]), (1, [x, 208])), n="caminante")
    return [capa("personajes", 1, uno(262, "gato", CORAL, "#C95446", True, 0), uno(128, "osa", "#A48BFF", "#7A5CE0", False, 20)), capa("fondo", 2, *paseo(0))]


def candado():
    sal = lambda f: anim((0, -f), (36, f), (72, -f), (108, f), (T, -f))
    a = nino(92, 206, "gato", brazo_i=sal(18), brazo_d=-15, mira=(2.5, 0)); b = nino(308, 206, "osa", brazo_d=sal(18), brazo_i=15, mira=(-2.5, 0), desfase=20)
    cara = [g(g(el(s * 13 - 1.5, 7, 3.4, 3.4), fl(BLANCO)), g(el(s * 13, 10, 9, 11), fl(TINTA)), p=(s * 13, 10), a=(s * 13, 10), s=anim((0, [100, 100]), (60, [100, 100]), (63, [100, 8]), (66, [100, 100]), (T, [100, 100]))) for s in (-1, 1)]
    cara += [g(el(-23, 21, 9, 6), el(23, 21, 9, 6), fl(ROSA, 85)), g(sh((-6, 22, 0, 0, 3, 5), (6, 22, -3, 5, 0, 0)), st(TINTA, 3))]
    can = g(*cara, g(rc(0, 16, 78, 62, 18), fl("#6FA8FF")), g(rc(3, 18, 78, 62, 18), fl("#4A83DE")), g(sh((-20, -12), (-20, -26, 0, 0, 0, -28), (20, -26, 0, -28, 0, 0), (20, -12)), st("#EAF1F6", 11)), p=anim((0, [200, 150]), (36, [200, 142]), (72, [200, 150]), (108, [200, 142]), (T, [200, 150])), r=anim((0, -3), (36, 0), (72, 3), (108, 0), (T, -3)), n="candado")
    return [capa("candado", 1, can), capa("personajes", 2, a, b), capa("fondo", 3, *dia())]


def saluda(quien, al_lado=False):
    """De medio cuerpo, en 200 x 200 y sin fondo: agita la mano y descansa. La app lo recorta en un círculo y lo hace asomar."""
    q = GATO if quien == "gato" else OSA
    # El brazo que saluda es más largo que el de siempre, para que la mano se vea al lado de la cabeza.
    mano = anim((0, 20), (8, 20), (18, -62), (26, -30), (34, -66), (42, -30), (50, -66), (58, -30), (66, -62), (80, 20), (T, 20))
    brazo = g(g(el(27, 14, 17, 17), fl(q["c"])), g(sh((0, 0, 0, 0, 9, 7), (25, 12, -5, 0, 0, 0)), st(q["c2"], 10)), p=(19, -50), r=mano, n="brazo")
    otro = g(g(el(-19, 16, 13, 13), fl(q["c"])), g(sh((0, 0, 0, 0, -8, 6), (-18, 14, 4, -2, 0, 0)), st(q["c2"], 9)), p=(-20, -52), r=anim((0, -8), (72, 2), (T, -8)), n="brazo")
    n = nino(0, 0, quien, brazos=(brazo, otro), giro=anim((0, 0), (8, 0), (20, -5), (66, -5), (82, 0), (T, 0)),
             aplasta=anim((0, [100, 100]), (6, [103, 97]), (18, [99, 102]), (72, [100, 100]), (108, [101.5, 98.5]), (T, [100, 100])), mira=(3, 0) if al_lado else anim((0, [0, 0]), (18, [1.5, -.5]), (66, [1.5, -.5]), (82, [0, 0]), (T, [0, 0])))
    return [capa("saludo", 1, g(n, p=(94, 218), s=(158, 158), n="personaje"))]


def feliz(quien):
    """Lo eligieron: da un saltito con los ojos risueños y levanta el pulgar. La app usa el primer segundo y medio."""
    q = GATO if quien == "gato" else OSA
    crece = lambda *k: anim(*[(t, [z, z]) for t, z in k], (T, [100, 100]))
    pulgar = g(g(rc(-1.5, -10.5, 7.5, 17, 3.7), fl(q["c"])), g(sh((1, -2), (7, -2)), sh((1, 3), (7, 3)), st(q["c2"], 1.6)), g(rc(1, 1, 18, 15, 6), fl(q["c"])), p=(17, -13), s=crece((0, 0), (6, 0), (14, 125), (20, 100)), n="pulgar")
    pulgar["it"].insert(0, pulgar["it"].pop(1))
    brazo = g(pulgar, g(sh((0, 0, 0, 0, 12, 8), (17, -8, 3, 8, 0, 0)), st(q["c2"], 10)), p=(19, -50), r=anim((0, 30), (12, -6), (18, 0), (T, 0)), n="brazo")
    return [capa("feliz", 1, g(nino(0, 0, quien, brazos=(brazo,), ojos="risa", boca="risa", salto=anim((0, [0, 0]), (8, [0, -7]), (15, [0, 0]), (22, [0, -4]), (29, [0, 0]), (T, [0, 0])),
            giro=anim((0, 0), (12, 5), (30, 3), (T, 0)), aplasta=anim((0, [100, 100]), (4, [105, 95]), (9, [97, 104]), (16, [103, 97]), (22, [100, 100]), (T, [100, 100]))), p=(94, 218), s=(158, 158), n="personaje"))]


def reloj():
    """Despertador de 200 x 200 con fondo transparente. La app escribe el número en el centro."""
    c = 100
    camp = lambda s: g(sh((-17, 6, 0, 0, 0, -22), (17, 6, 0, -22, 0, 0), cerrado=True), fl(CORAL), p=(c + s * 44, 40), r=s * 38)
    pie = lambda s: sh((c + s * 42, 160), (c + s * 56, 182))
    ojos = [g(g(el(s * 15 - 2, -4, 4, 4), fl(BLANCO)), g(el(s * 15, 0, 11, 14), fl(TINTA)), p=(c + s * 15, 78), a=(s * 15, 0), s=anim((0, [100, 100]), (54, [100, 100]), (57, [100, 8]), (60, [100, 100]), (T, [100, 100]))) for s in (-1, 1)]
    cu = g(*ojos, g(el(c - 30, 92, 11, 7), el(c + 30, 92, 11, 7), fl(ROSA)), g(el(c, 108, 122, 122), fl(BLANCO)), g(el(c, 108, 146, 146), fl(AMAR)), g(pie(-1), pie(1), st(AMAR2, 12)), camp(-1), camp(1),
           p=(c, 180), a=(c, 180), r=rep(24, (0, -4), (.5, 4), (1, -4)), s=rep(24, (0, [100, 100]), (.5, [103, 97]), (1, [100, 100])), n="reloj")
    return [capa("reloj", 1, cu)]


def piezas(nombre):
    """Un SVG de marca/ en piezas sueltas: [(color, formas, caja)], con sus huecos, y el viewBox."""
    import re
    from fontTools.svgLib.path import parse_path
    from fontTools.pens.recordingPen import DecomposingRecordingPen
    t, r = (AQUI.parent / f"marca/actual/tv-timer-{nombre}.svg").read_text(), []
    for color, d in re.findall(r'<path fill="(#\w+)" d="([^"]+)"', t):
        p, sub, pts = DecomposingRecordingPen({}), [], []
        parse_path(d, p)
        for op, ar in p.value:
            if op == "moveTo": pts = [[*ar[0], 0, 0, 0, 0]]
            elif op == "lineTo": pts.append([*ar[0], 0, 0, 0, 0])
            elif op in ("curveTo", "qCurveTo"):
                a, fin = pts[-1][:2], ar[-1]
                if op == "curveTo": b, c = ar[0], ar[1]
                else: b, c = [tuple(o[n] + (ar[0][n] - o[n]) * 2 / 3 for n in (0, 1)) for o in (a, fin)]
                pts[-1][4:6] = [b[0] - a[0], b[1] - a[1]]; pts.append([*fin, c[0] - fin[0], c[1] - fin[1], 0, 0])
            else:
                # Si termina donde empezó, el último punto sobra: solo aporta su tangente.
                if len(pts) > 2 and max(abs(pts[0][n] - pts[-1][n]) for n in (0, 1)) < .01: pts[0][2:4] = pts.pop()[2:4]
                x, y = [q[0] for q in pts], [q[1] for q in pts]
                sub.append(((min(x), min(y), max(x), max(y)), sh(*[tuple(round(z, 2) for z in q) for q in pts], cerrado=True)))
        # Un trazado dentro de otro es un hueco: van juntos.
        sub.sort(key=lambda q: (q[0][0] - q[0][2]) * (q[0][3] - q[0][1])); grupos = []
        for c, f in sub:
            for g_ in grupos:
                q = g_[2]
                if q[0] <= c[0] and q[1] <= c[1] and q[2] >= c[2] and q[3] >= c[3]: g_[1].append(f); break
            else: grupos.append((color, [f], c))
        r += sorted(grupos, key=lambda q: q[2][0])
    return r, [float(x) for x in re.search(r'viewBox="([^"]+)"', t)[1].split()]


def intro():
    """Entrada al encender, de 480 x 270, con el logo de marca/. Todo ocurre en 96 cuadros (3,2 s); después queda quieta."""
    def hasta(*k, **e): return anim(*k, (T, k[-1][1]), **e)
    # Los colores de la marca, el piso y las chispas blancas son los de MARCA en Lottie.java, que los cambia con el tema y el color del TV.
    fondo = [g(el(0, 0, 100, 100), fl("#14222C"), p=(240, 135), s=hasta((0, [0, 0]), (6, [0, 0]), (20, [580, 580])), n="fondo"),
             g(el(0, 0, 100, 100), fl("#2C6CB5"), p=(240, 135), s=hasta((0, [0, 0]), (14, [580, 580])), n="aro")]
    LADO = 178  # deja libre, a cada lado, la mitad del alto del logo
    piso = [g(el(240 + s * LADO, 234, 84, 11), fl("#1A3141"), o=hasta((0, 0), (12, 0), (20, 100)), n="piso") for s in (-1, 1)]
    def entra(quien, s, cas, bota, des):
        # Llega patinando, frena, mira caer el televisor, salta cuando se enciende y saluda.
        x0, x1 = 240 + s * 330, 240 + s * LADO
        n = nino(0, 0, quien, casco=cas, patin=bota, desfase=des, giro=hasta((0, -s * 13), (24, -s * 13), (31, s * 9), (38, 0), (90, 0)),
                 aplasta=hasta((0, [100, 100]), (26, [100, 100]), (31, [106, 93]), (37, [100, 100]), (47, [100, 100]), (51, [109, 89]), (57, [95, 107]), (64, [107, 91]), (70, [100, 100])),
                 salto=hasta((0, [0, 0]), (50, [0, 0]), (57, [0, -26]), (64, [0, 0])),
                 pierna_i=hasta((0, 24), (8, -14), (16, 24), (24, -6), (32, 0)), pierna_d=hasta((0, -20), (8, 16), (16, -20), (24, 6), (32, 0)),
                 mira=hasta((0, [-s * 2.5, 0]), (28, [-s * 2.5, -3]), (48, [-s * 2.5, -2]), (60, [0, 0])),
                 **{"brazo_i" if s > 0 else "brazo_d": hasta((0, s * 40), (28, s * 20), (36, s * 60), (48, s * 10), (57, s * 88), (66, s * 25)),
                    "brazo_d" if s > 0 else "brazo_i": hasta((0, -s * 60), (28, -s * 20), (40, -s * 70), (50, -s * 10), (57, -s * 88), (66, -s * 55), (73, -s * 92), (80, -s * 55), (87, -s * 92), (94, -s * 75))})
        return g(n, p=hasta((0, [x0, 230]), (30, [x1 - s * 6, 230]), (37, [x1, 230])), s=(80, 80), n="entra")
    # El logo vertical, en sus medidas: marco, lo encendido (15 min y el primer cuarto), nombre y tapa de la i.
    p, (vx, vy, vw, vh) = piezas("logo-vertical-fondo-oscuro")
    ALTO = 118; e = ALTO / vh; X, Y = 240 - (vx + vw / 2) * e, 62 - vy * e
    corte = max(q[2][3] for q in p[:1])  # hasta aquí llega el televisor
    marco, luces, letras = p[0], [q for q in p[1:] if q[2][3] <= corte], [q for q in p[1:] if q[2][3] > corte]
    # La tapa sale con su i.
    tapas = [q for q in p[1:] if q[0] != p[0][0] and q[2][1] > corte]; letras = sorted([q for q in letras if q not in tapas], key=lambda q: q[2][0]); luces = [q for q in luces if q not in tapas]
    def aparece(q, t0, de=(0, 0)):
        c = ((q[2][0] + q[2][2]) / 2, (q[2][1] + q[2][3]) / 2)
        return g(*q[1], fl(q[0]), a=c, p=hasta((0, [c[0] + de[0], c[1] + de[1]]), (t0, [c[0] + de[0], c[1] + de[1]]), (t0 + 7, [c[0], c[1] - de[1] * .12]), (t0 + 12, list(c))), s=hasta((0, [0, 0]), (t0, [0, 0]), (t0 + 7, [113, 113]), (t0 + 12, [100, 100])), n="pieza")
    cuarto = max(luces, key=lambda q: q[2][1]); digitos = [q for q in luces if q is not cuarto]
    bx, by = (marco[2][0] + marco[2][2]) / 2, marco[2][3]
    tele = g(aparece(cuarto, 56), *[aparece(q, 44 + 2 * n) for n, q in enumerate(digitos)], g(*marco[1], fl(marco[0]), n="marco"),
             a=(bx, by), p=hasta((0, [bx, by - 230 / e]), (24, [bx, by - 230 / e]), (34, [bx, by + 9 / e]), (40, [bx, by - 5 / e]), (46, [bx, by])),
             s=hasta((0, [96, 105]), (32, [94, 107]), (36, [108, 92]), (42, [97, 103]), (48, [100, 100])), r=hasta((0, -7), (30, -7), (37, 3), (43, -1), (48, 0)), n="televisor")
    nombre = []
    for n, q in enumerate(letras):
        nombre.append(aparece(q, 58 + 3 * n, (0, 26 / e)))
        for z in tapas:
            if q[2][0] <= (z[2][0] + z[2][2]) / 2 <= q[2][2]: nombre.append(aparece(z, 58 + 3 * n + 4, (0, -20 / e)))
    logo = g(g(*nombre, n="nombre"), tele, p=(X, Y), s=(e * 100, e * 100), n="logo")
    cy, chispas = Y + (marco[2][1] + by) / 2 * e, []
    for i in range(10):
        q = math.radians(i * 36 + 18); c = ("#FFC857", "#FF7FA8", "#9BE3B0", "#FEFEFE")[i % 4]
        chispas.append(g(g(sh((0, -6), (1.8, -1.8), (6, 0), (1.8, 1.8), (0, 6), (-1.8, 1.8), (-6, 0), (-1.8, -1.8), cerrado=True), fl(c), st(c, 2)), p=hasta((0, [240 + 54 * math.cos(q), cy + 48 * math.sin(q)]), (50, [240 + 54 * math.cos(q), cy + 48 * math.sin(q)]), (68, [240 + 118 * math.cos(q), cy + 70 * math.sin(q)])),
                         s=hasta((0, [40, 40]), (50, [40, 40]), (60, [130, 130]), (72, [40, 40])), o=hasta((0, 0), (50, 0), (52, 100), (62, 100), (72, 0)), n="chispa"))
    return [capa("logo", 1, logo), capa("chispas", 2, *chispas), capa("personajes", 3, entra("gato", -1, ("#5DC98A", "#3A9A65"), "#4D8DF0", 0), entra("osa", 1, ("#FFC24D", "#E0A02E"), "#FF6F9F", 20)), capa("piso", 4, *piso), capa("fondo", 5, *fondo)]


def saluda_gato(): return saluda("gato")
def saluda_osita(): return saluda("osa")
def mira_gato(): return saluda("gato", True)
def mira_osita(): return saluda("osa", True)
def feliz_gato(): return feliz("gato")
def feliz_osita(): return feliz("osa")



# ---------- Los mismos personajes para la página web ----------

def quieto(x, t):
    """Valor de una propiedad en un cuadro, sin la curva: aquí solo se usan cuadros de reposo."""
    if not x["a"]: return x["k"] if isinstance(x["k"], list) else [x["k"]]
    k = x["k"]
    for a, b in zip(k, k[1:]):
        if a["t"] <= t <= b["t"]:
            f = (t - a["t"]) / max(1, b["t"] - a["t"]); return [p + (q - p) * f for p, q in zip(a["s"], b["s"])]
    return k[-1]["s"]


def por(m, n): return (m[0] * n[0] + m[2] * n[1], m[1] * n[0] + m[3] * n[1], m[0] * n[2] + m[2] * n[3], m[1] * n[2] + m[3] * n[3], m[0] * n[4] + m[2] * n[5] + m[4], m[1] * n[4] + m[3] * n[5] + m[5])


def camino(f):
    """Una forma como trazado de puntos absolutos: [M, C, C...], y si se cierra."""
    if f["ty"] == "sh":
        k = f["ks"]["k"]; v_, i, o, n = k["v"], k["i"], k["o"], len(k["v"]); r = [tuple(v_[0])]
        for a in range(n if k["c"] else n - 1):
            b = (a + 1) % n; r += [(v_[a][0] + o[a][0], v_[a][1] + o[a][1]), (v_[b][0] + i[b][0], v_[b][1] + i[b][1]), tuple(v_[b])]
        return r, k["c"]
    (x, y), (w, h) = f["p"]["k"], f["s"]["k"]; w, h = w / 2, h / 2; q = min(f["r"]["k"], w, h) if f["ty"] == "rc" else None
    a, b = (w, h) if q is None else (q, q); c = .5523
    r = [(x + w - a, y - h)]
    for sx, sy, giro in ((1, -1, 0), (1, 1, 1), (-1, 1, 0), (-1, -1, 1)):
        cx, cy = x + sx * (w - a), y + sy * (h - b); p0, p1 = (cx, cy + sy * b), (cx + sx * a, cy)
        if giro: p0, p1 = p1, p0
        r += [r[-1], p0, p0]
        c0, c1 = ((p0[0] + sx * a * c, p0[1]), (p1[0], p1[1] + sy * b * c)) if not giro else ((p0[0], p0[1] + sy * b * c), (p1[0] + sx * a * c, p1[1]))
        r += [c0, c1, p1]
    return r, True


def trazos(quien, t=110):
    """[camino, relleno, trazo, grosor, opacidad, brazo que saluda] en orden de dibujo. A y B son el color del adorno y su sombra."""
    r, hombro = [], []
    tono_ = lambda c: {"#3E8EDB": "A", "#FF6F9F": "A", "#E8487E": "B"}.get(c, c)
    def baja(it, m, brazo):
        q = it[-1]; k = {c: quieto(q[c], t) for c in "pasro"}; g_ = math.radians(k["r"][0])
        if brazo is None and len(k["p"]) > 1 and [round(z) for z in k["p"][:2]] == [19, -50]:
            m2 = por(m, (1, 0, 0, 1, *k["p"][:2])); hombro.extend(m2[4:6]); brazo, g_ = 1, 0
        for n in ((1, 0, 0, 1, *k["p"][:2]), (math.cos(g_), math.sin(g_), -math.sin(g_), math.cos(g_), 0, 0), (k["s"][0] / 100, 0, 0, k["s"][1] / 100, 0, 0), (1, 0, 0, 1, -k["a"][0], -k["a"][1])): m = por(m, n)
        formas, partes = [], []
        for x in it[:-1]:
            if x["ty"] == "gr": partes.insert(0, lambda x=x: baja(x["it"], m, brazo))
            elif x["ty"] in ("fl", "st"):
                d = ""
                for f in formas:
                    p, c = camino(f); p = [(m[0] * a + m[2] * b + m[4], m[1] * a + m[3] * b + m[5]) for a, b in p]
                    n = lambda z: f"{z[0]:.1f} {z[1]:.1f}"
                    d += "M" + n(p[0]) + "".join("C" + " ".join(map(n, p[j:j + 3])) for j in range(1, len(p), 3)) + ("Z" if c else "")
                col = tono_("#" + "".join(f"{round(z * 255):02X}" for z in x["c"]["k"][:3])); esc = math.sqrt(abs(m[0] * m[3] - m[1] * m[2]))
                op = quieto(x["o"], t)[0]
                partes.insert(0, lambda d=d, x=x, col=col, esc=esc, op=op: r.append([d, col if x["ty"] == "fl" else "", col if x["ty"] == "st" else "", round(x["w"]["k"] * esc, 1) if x["ty"] == "st" else 0, op / 100, 1 if brazo else 0]))
            else: formas.append(x)
        for f in partes: f()
    for c in saluda(quien, True): baja(c["shapes"][0]["it"], (1, 0, 0, 1, 0, 0), None)
    return {"hombro": [round(z, 1) for z in hombro], "partes": r}


if __name__ == "__main__":
    datos = json.dumps({"gato": trazos("gato"), "osita": trazos("osa")}, separators=(",", ":"))
    (AQUI.parent / "assets/web/caras.js").write_text("// SPDX-License-Identifier: GPL-3.0-or-later\n// Copyright (C) 2026 Samuel Dedios\n//\n// El gato y la osita como trazados. Lo crea animaciones/generar.py: no se edita a mano.\n'use strict';\n\nconst CARAS = " + datos + ";\n")
    RAW.mkdir(exist_ok=True)
    for f, w, h in ((pelota, 400, 230), (libro, 400, 230), (baile, 400, 230), (pintar, 400, 230), (bicicleta, 400, 230), (patines, 400, 230), (dormir, 400, 230), (levantar, 400, 230), (desayuno, 400, 230), (dientes, 400, 230), (colegio, 400, 230), (candado, 400, 230), (reloj, 200, 200), (saluda_gato, 200, 200), (saluda_osita, 200, 200), (mira_gato, 200, 200), (mira_osita, 200, 200), (feliz_gato, 200, 200), (feliz_osita, 200, 200), (intro, 480, 270)):
        n = f.__name__
        d = json.dumps({"v": "5.7.4", "fr": 30, "ip": 0, "op": T, "w": w, "h": h, "nm": n, "ddd": 0, "assets": [], "layers": f(), "markers": [], "meta": {"g": "TV Timer", "a": "Samuel Dedios"}}, separators=(",", ":"))
        (AQUI / f"{n}.json").write_text(d)
        with zipfile.ZipFile(RAW / f"{n}.lottie", "w", zipfile.ZIP_DEFLATED) as z:
            for ruta, t in (("manifest.json", json.dumps({"version": "1.0", "generator": "TV Timer", "author": "Samuel Dedios", "animations": [{"id": n, "loop": True, "autoplay": True, "speed": 1}]})), (f"animations/{n}.json", d)):
                i = zipfile.ZipInfo(ruta, (2026, 1, 1, 0, 0, 0)); i.compress_type = zipfile.ZIP_DEFLATED; z.writestr(i, t)
