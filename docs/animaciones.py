"""Arma los GIF de las pantallas para niños con los cuadros de test/grafico/Previa.java. Uso: animaciones.py carpeta_cuadros"""
import io, pathlib, re, subprocess, sys, tempfile
import xml.etree.ElementTree as ET
from PIL import Image, ImageDraw, ImageFont
RAIZ = pathlib.Path(__file__).parents[1]
let = lambda n: ImageFont.truetype(str(RAIZ / "assets/nunito.ttf"), n)
LUZ, TIN, AZUL = "#FFC857", "#14222C", "#2C6CB5"
CLARO = pathlib.Path(sys.argv[2]) if len(sys.argv) > 2 else None  # cuadros con el tema claro


def tema(claro):
    """Mismos colores que Ui.tema."""
    global CAR, TAR, HORA, FON, TXT, SUA, ACE, BOT, BOT2, CAS, CAS2, C
    CAR = "#C9D8E4" if claro else "#2C4A5D"
    TAR = "#FFFFFF" if claro else "#1A3141"
    HORA = "10:29" if claro else "18:29"
    FON, TXT, SUA, ACE, BOT, BOT2, CAS, CAS2 = ("#F2F6F7", "#14222C", "#465B69", "#2C6CB5", "#FFFFFF", "#B7CADA", "#FFFFFF", "#9DB4C6") if claro else ("#14222C", "#F2F6F7", "#B9CCD8", LUZ, "#22394A", "#0D171E", "#1B3242", "#3A5568")
    C = CLARO if claro else pathlib.Path(sys.argv[1])


tema(False)
DIAS = {"es": ("Lun", "Jue", "Vie", "Sáb", "Dom"), "en": ("Mon", "Thu", "Fri", "Sat", "Sun"), "pt": ("Seg", "Qui", "Sex", "Sáb", "Dom")}
FECHA = {"es": "Dom, 27 dic 2026", "en": "Sun, Dec 27, 2026", "pt-BR": "Dom, 27 dez 2026"}
ima = lambda n: Image.open(C / n).convert("RGBA")


def lienzo(fondo=None):
    im = Image.new("RGBA", (960, 540), fondo or FON); d = ImageDraw.Draw(im)
    if not fondo: d.rectangle([0, 0, 959, 7], fill=AZUL)  # la franja con el color del TV
    return im, d


def boton(d, x, y, w, h, s, n, c=None, b=None, t=None):
    c, b, t = c or BOT, b or BOT2, t or TXT
    d.rounded_rectangle([x, y, x + w, y + h], 16, fill=b); d.rounded_rectangle([x, y, x + w, y + h - 4], 16, fill=c); d.text((x + w / 2, y + h / 2 - 2), s, font=let(n), fill=t, anchor="mm")


def partir(s, n, ancho):
    """Corta por palabras según el ancho real de la letra, como hace el TV."""
    r = [""]
    for w in s.split(" "):
        q = (r[-1] + " " + w).strip()
        if let(n).getlength(q) <= ancho: r[-1] = q
        else: r.append(w)
    return r


def semana(uso=False):
    """Las tarjetas de Control.ponerHorario, con un horario de ejemplo o sin ninguno."""
    if uso: return [(S["usado_hoy"], "1 h 5 min", 0), ("YouTube", "40 min", 0), (S["h_titulo"], S["h_todo"], 0)]
    m = (lambda x: x) if S["k_codigo"] == "en" else str.lower
    D = DIAS[S["k_codigo"]]
    return [(tex("h_de", D[0], m(D[1])) + "  ·  2 h", tex("h_de", "07:00", "20:30"), 0), (D[2] + "  ·  2 h", tex("h_de", "07:00", "22:00"), 0), (D[3] + "  ·  3 h", tex("h_de", "08:00", "22:00"), 0), (D[4] + "  ·  3 h", tex("h_de", "08:00", "20:30"), 1)]


def encabezado(im, d, y):
    """Mismas medidas que PantallaBloqueo.ponerEncabezado: 852 x 66 dp."""
    svg = RAIZ / f"marca/actual/tv-timer-logo-fondo-{'oscuro' if TXT == '#F2F6F7' else 'claro'}.svg"
    im.alpha_composite(Image.open(io.BytesIO(subprocess.run(["rsvg-convert", "-h", "36", svg], check=True, capture_output=True).stdout)).convert("RGBA"), (54, y + 15))
    sg = let(18).getlength(":45"); fe = S["_fecha"]
    d.text((906, y + 25), ":45", font=let(18), fill=TXT, anchor="rs"); d.text((906 - sg, y + 25), HORA, font=let(32), fill=TXT, anchor="rs"); d.text((906, y + 37), fe, font=let(14), fill=SUA, anchor="rm")
    d.text((906, y + 55), "19 °C", font=let(13), fill=TXT, anchor="rm"); termometro(im, 906 - int(let(13).getlength("19 °C")) - 19, y + 47)


def termometro(im, x, y):
    """res/drawable/i_grados.xml, en 16 x 16."""
    g = Image.new("L", (240, 240)); q = ImageDraw.Draw(g)
    q.ellipse([65, 130, 165, 230], fill=255); q.rounded_rectangle([80, 15, 150, 190], 35, fill=255)
    q.ellipse([85, 150, 145, 210], fill=0); q.rounded_rectangle([100, 35, 130, 180], 15, fill=0)
    q.line([115, 90, 115, 170], fill=255, width=20)
    for b in (50, 90): q.rounded_rectangle([170, b - 10, 210, b + 10], 10, fill=255)
    g = g.resize((16, 16), Image.LANCZOS); im.paste(Image.new("RGB", (16, 16), LUZ), (x, y), g)


mezcla = lambda a, b, f: tuple(round(int(a[k:k + 2], 16) * (1 - f) + int(b[k:k + 2], 16) * f) for k in (1, 3, 5))


def personaje(t, quien, color, izquierda, elegido, feliz):
    """Mismo dibujo que Ui.Personaje.cuadro, al doble de tamaño. t en ms desde su saludo; feliz, desde que lo eligieron, o None."""
    L = 336; W = L * 5 // 4; r = L / 2; x, y = W / 2, W - r - 4; fondo = mezcla(color, "#10212E", .48)
    if feliz is not None: fuera, cu, n = min(1, feliz / 250), min(feliz, 1700), f"feliz_{quien}"
    else:
        a = max(0, min(1, (t - 200) / 450, (2900 - t) / 450)); fuera, n = a * a * (3 - 2 * a), f"mira_{quien}"
        u = (t - 4800) % 3734; cu = t if t < 4800 else 4800 - min(u, 3734 - u)
    im = Image.new("RGBA", (W, W)); d = ImageDraw.Draw(im); caja = [x - r, y - r, x + r, y + r]; aro = dict(outline=LUZ if elegido else tuple(round(c + (255 - c) * .22) for c in fondo), width=11 if elegido else 6)
    d.ellipse(caja, fill=fondo, **aro)
    e = round(L * 1.2); q = ima(f"{n}_{min(143, int(cu * 30 / 1000)):03}.png").resize((e, e), Image.LANCZOS)
    if izquierda: q = q.transpose(Image.FLIP_LEFT_RIGHT)
    capa = Image.new("RGBA", (W, W)); capa.paste(q, (int(x - e / 2), int(y + r + L * (.5 - .42 * fuera) - 218 / 200 * e)))
    m = Image.new("L", (W, W)); ImageDraw.Draw(m).ellipse(caja, fill=255); ImageDraw.Draw(m).rectangle([0, 0, W, y], fill=255)
    im.alpha_composite(Image.composite(capa, Image.new("RGBA", (W, W)), m))
    ImageDraw.Draw(im).arc(caja, 0, 180, fill=aro["outline"], width=aro["width"])
    return im


def ingreso(t):
    """¿Quién va a ver?, con dos hijos: entra, se saludan y eligen a la niña. Mismos tiempos que Quienes.java."""
    im, d = lienzo(); y = 62; encabezado(im, d, y); fin = 9600
    llega = lambda espera: 1 - (1 - max(0, min(1, (t - espera) / 600))) ** 4
    def poner(c, x, yy, a, baja):
        c.putalpha(c.getchannel("A").point(lambda v: int(v * a))); im.alpha_composite(c, (int(x), int(yy + baja * (1 - a))))
    def letrero(s, n, col, yy, a, baja=0, x=480):
        c = Image.new("RGBA", (960, 60)); ImageDraw.Draw(c).text((x, 30), s, font=let(n), fill=col, anchor="mm"); poner(c, 0, yy - 30, a, baja)
    letrero(S["in_quien"], 34, LUZ, y + 97, llega(0), -18)
    NOM = {"es": ("Mateo", "Lucía"), "en": ("Leo", "Emma"), "pt": ("Davi", "Lara")}[S["k_codigo"]]
    for n, (cx, s) in enumerate(((254, NOM[0]), (480, NOM[1]), (706, S["in_padre"]))):
        es = n == (0 if t < 8600 else 1); a = llega(140 * (n + 1)); z = round(210 * (1.08 if es else 1))
        if n < 2: c = personaje(t if n == 0 else (t + 6134) % 12268, ("gato", "osita")[n], ("#3E8EDB", "#FF6F9F")[n], n == 1, es, t - fin if n == 1 and t >= fin else None)
        else:
            c = Image.new("RGBA", (420, 420)); q = ImageDraw.Draw(c); q.ellipse([42, 80, 378, 416], fill="#9BB6C6")
            q.ellipse([162, 178, 222, 238], outline=TIN, width=13); q.arc([132, 262, 252, 382], 180, 360, fill=TIN, width=13); q.arc([204, 178, 264, 238], -70, 70, fill=TIN, width=13); q.arc([180, 262, 296, 382], 295, 360, fill=TIN, width=13)
        poner(c.resize((z, z), Image.LANCZOS), cx - z / 2, y + 330 - z + (z - 210) / 2, a, 46)
        letrero(s, 26 if es else 24, LUZ if es else TXT, y + 355 + (6 if es else 0), a, 46, cx)
    letrero(S["in_ayuda"], 17, SUA, y + 388, llega(700))
    l = [("hoy", tex("in_hoy_de", "45 min", "2 h")), ("dormir", tex("in_duerme", "20:30"))]; an = [int(let(15).getlength(s)) + 50 for _, s in l]; x = 480 - (sum(an) + 8) / 2
    for (i, s), w in zip(l, an):
        d.rounded_rectangle([x, 479, x + w, 507], 14, fill=TAR); trazo(im, i, x + 12, 484.5, 17); d.text((x + 36, 493), s, font=let(15), fill=TXT, anchor="lm"); x += w + 8
    l = ("TV Sala", "192.168.1.40", tex("in_activo", "3 h 12 min"), "TV Timer 3.47.10"); an = [let(13).getlength(s) for s in l]; x = 480 - (sum(an) + 73) / 2
    for n, (s, w) in enumerate(zip(l, an)):
        if n: d.line([x - 11, 516, x - 11, 526], fill=CAR)
        if not n: d.rounded_rectangle([x - 10, 512, x + w + 10, 531], 9, fill=AZUL, outline=CAR); d.text((x, 521), s, font=let(13), fill="#F2F6F7", anchor="lm"); x += w + 31; continue
        d.text((x, 521), s, font=let(13), fill=SUA, anchor="lm"); x += w + 21
    boton(d, 860, 478, 52, 50, "", 17); rueda(im, 871, 486)
    w = let(15).getlength(S["activa"]) + 28; d.rounded_rectangle([54, 488, 54 + w, 520], 14, fill="#9BE3B0"); d.text((54 + w / 2, 503), S["activa"], font=let(15), fill=TIN, anchor="mm")
    return im


def trazo(im, cual, x, y, lado):
    """Los iconos del pie, de res/drawable: tres barras o una luna."""
    g = Image.new("L", (240, 240)); q = ImageDraw.Draw(g)
    if cual == "hoy":
        for a, b in ((4, 11), (12, 4), (20, 14)): q.rounded_rectangle([a * 10 - 10, b * 10 - 10, a * 10 + 10, 210], 10, fill=255)
    else:
        q.ellipse([25, 30, 215, 220], fill=255); q.ellipse([95, 15, 245, 165], fill=0)
        q.ellipse([47, 52, 193, 198], fill=0); q.arc([85, 5, 235, 155], 75, 195, fill=255, width=20)
    g = g.resize((lado, lado), Image.LANCZOS); im.paste(Image.new("RGB", (lado, lado), LUZ), (int(x), int(y)), g)


def rueda(im, x, y):
    """El engranaje de res/drawable/i_ajustes.xml, en 30 x 30."""
    g = Image.new("L", (240, 240)); q = ImageDraw.Draw(g); z = lambda a, b: (a * 10, b * 10)
    ruta = ET.parse(RAIZ / "res/drawable/i_ajustes.xml").getroot().find("path").get("{http://schemas.android.com/apk/res/android}pathData")
    p = [z(float(a), float(b)) for a, b in re.findall(r"([\d.]+),([\d.]+)", ruta.split("z")[0])]
    q.line(p + p[:2], fill=255, width=20, joint="curve"); q.ellipse([88, 88, 152, 152], outline=255, width=20)
    g = g.resize((30, 30), Image.LANCZOS); im.paste(Image.new("RGB", (30, 30), TXT), (x, y), g)


def bloqueo(i, esc, globo, falta, men, tiempo="", barra=False, abajo="boton", titulo=None, cartas=None):
    """Mismas medidas que Control.mostrarCapa, en una pantalla de 960 x 540 dp."""
    im, d = lienzo()
    cartas = semana() if cartas is None else cartas
    titulo = S["h_titulo"] + "  ·  " + tex("h_visto", "1 h 5 min") if titulo is None else titulo
    if abajo in ("pin", "extra"): titulo, cartas = tex("h_hoy", cartas[-1][1] + "  ·  3 h") if cartas and len(cartas) == 4 else "", []
    if abajo == "op": titulo, cartas = "", []
    hg = 147 if falta else 109
    lado = hg + (45 if falta else 0) + (22 if barra else 0) + (37 if falta else 43) + (33 if tiempo else 0)
    alto = max(253, lado)
    y = (540 - 66 - alto - 10 - (27 if titulo else 0) - (72 if cartas else 0) - {"boton": 51, "pin": 119, "op": 165, "extra": 103}[abajo]) // 2
    assert y >= 14, y
    encabezado(im, d, y); y += 66
    im.alpha_composite(ima(f"{esc}_{i:03}.png").resize((440, 253), Image.LANCZOS), (54, y + (alto - 253) // 2))
    c = y + (alto - lado) // 2
    im.alpha_composite(ima(f"globo{hg}.png"), (506, c))
    lin = [l for q in globo.split("\n") for l in partir(q, 28, 342)]
    assert len(lin) <= (3 if hg == 147 else 2), lin
    for n, l in enumerate(lin): d.text((542, c + hg / 2 + (n - (len(lin) - 1) / 2) * 38), l, font=let(28), fill=TXT, anchor="lm")
    c += hg
    if falta: s = tex("abre_en", falta); assert let(26).getlength(s) < 390, s; d.text((520, c + 23), s, font=let(26), fill=ACE, anchor="lm"); c += 45
    if barra: im.alpha_composite(ima(f"b_{i:03}.png"), (520, c)); c += 22
    if falta: d.text((520, c + 18), men, font=let(20), fill=TXT, anchor="lm"); c += 37
    else: d.text((520, c + 22), men, font=let(24 if let(24).getlength(men) < 390 else 21), fill=ACE, anchor="lm"); c += 43
    d.text((520, c + 16), tiempo, font=let(17), fill=SUA, anchor="lm")
    y += alto + 10
    if titulo: d.text((480, y + 11), titulo, font=let(16), fill=SUA, anchor="mm"); y += 27
    if cartas:
        W = [max(196, int(max(let(15).getlength(a), let(18).getlength(b))) + 16) for a, b, _ in cartas]; x = 480 - (sum(W) + 8 * len(W) - 8) / 2
        for w, (a, b, h) in zip(W, cartas):
            d.rounded_rectangle([x, y, x + w, y + 60], 14, fill=TAR, outline=ACE if h else None, width=2)
            d.text((x + w / 2, y + 17), a, font=let(15), fill=ACE if h else SUA, anchor="mm"); d.text((x + w / 2, y + 41), b, font=let(18), fill=TXT, anchor="mm"); x += w + 8
        y += 72
    if abajo == "boton":
        su = tex("su_boton", "3 h"); ws = let(17).getlength(su) + 44; w = let(17).getlength(S["k_padres"]) + 48; x = 480 - (w + ws + 76) / 2; boton(d, x, y, w, 51, S["k_padres"], 17, "#C62F33", "#8A1C20", "#FFFFFF"); boton(d, x + w + 10, y, ws, 51, su, 17); w += ws + 10; boton(d, x + w + 10, y, 56, 51, "", 17)
        rueda(im, int(x + w + 23), int(y + 8))
    elif abajo == "op":
        d.text((480, y + 18), "7x − 12 = 4x + 72", font=let(32), fill=ACE, anchor="mm"); y += 46
        for n, s in enumerate(("2", "8")):
            x = 408 + n * 72; d.rounded_rectangle([x, y, x + 60, y + 72], 10, fill=LUZ if n == 1 else CAS, outline=("#FFFFFF" if FON == "#14222C" else "#D99A2B") if n == 1 else CAS2, width=2); d.text((x + 30, y + 35), s, font=let(34), fill=TIN if n == 1 else TXT, anchor="mm")
        d.text((480, y + 94), S["ayuda_op"], font=let(17), fill=TXT, anchor="mm")
    elif abajo == "pin":
        for n, s in enumerate(("•", "•", "4", "")):
            x = 336 + n * 72; d.rounded_rectangle([x, y, x + 60, y + 72], 10, fill=LUZ if n == 2 else CAS, outline=("#FFFFFF" if FON == "#14222C" else "#D99A2B") if n == 2 else CAS2, width=2); d.text((x + 30, y + 35), s, font=let(34), fill=TIN if n == 2 else TXT, anchor="mm")
        d.text((480, y + 94), S["ayuda_pin"], font=let(17), fill=TXT, anchor="mm")
    else:
        bs = [(s, let(20).getlength(s) + 40) for s in ("+15 min", "+30 min", "+60 min", S["quitar_bloqueo"], tex("su_boton", "3 h"))]
        x = 480 - (sum(w for _, w in bs) + 48) / 2
        for n, (s, w) in enumerate(bs):
            boton(d, x, y, w, 56, s, 20, *((LUZ, "#D99A2B", TIN) if n == 1 else ())); x += w + 12
        d.text((480, y + 78), S["elige"], font=let(17), fill=TXT, anchor="mm")
    return im


def aviso(i, final):
    im, d = lienzo("#2B343A")
    d.rounded_rectangle([60, 215, 900, 335], 10, fill="#363F45")
    for x in range(4): d.rounded_rectangle([60 + x * 215, 360, 255 + x * 215, 480], 10, fill="#3C464C")
    if final:
        r = ima(f"reloj_{i:03}.png"); r.alpha_composite(ima(f"s_{i:03}.png")); im.alpha_composite(r.resize((160, 160), Image.LANCZOS), (400, 32))
    else:
        s = tex("k_falta", P["minutos"][0].replace("%d", "1")); w = int(let(24).getlength(s)) + 98; x = 480 - w // 2
        d.rounded_rectangle([x, 32, x + w, 100], 16, fill="#D99A2B"); d.rounded_rectangle([x, 32, x + w, 96], 16, fill=LUZ)
        im.alpha_composite(ima(f"c_{i:03}.png"), (x + 18, 45)); d.text((x + 68, 62), s, font=let(24), fill=TIN, anchor="lm")
    return im


def cronometro():
    """Tres momentos del cronómetro sobre un video inventado."""
    im = Image.new("RGBA", (960, 540)); d = ImageDraw.Draw(im)
    for y in range(540): d.line([(0, y), (960, y)], fill=(70 + y // 6, 150 + y // 12, 205 - y // 10))
    d.ellipse([-120, 330, 520, 900], fill="#5FAF6B"); d.ellipse([360, 370, 1100, 900], fill="#4C9A5B"); d.ellipse([640, 70, 740, 170], fill="#FFE08A")
    for x, y in ((150, 110), (430, 70)): [d.ellipse([x + a, y + b, x + a + 90, y + b + 46], fill="#F2F8FB") for a, b in ((0, 12), (40, -8), (78, 12))]
    e = ima("patines_020.png").resize((560, 322), Image.LANCZOS).crop((60, 30, 500, 306)); im.alpha_composite(e, (260, 232))
    def pill(y, s, f, parte):
        fondo, color = f; w = int(let(21).getlength("00:00")) + 57; x = 924 - w
        c = Image.new("RGBA", im.size); q = ImageDraw.Draw(c); q.rounded_rectangle([x, y, 924, y + 41], 20, fill=fondo); im.alpha_composite(c)
        a = Image.new("RGBA", im.size); ImageDraw.Draw(a).arc([x + 11, y + 10, x + 32, y + 31], 0, 360, fill=tuple(int(color[i:i + 2], 16) for i in (1, 3, 5)) + (64,), width=4); im.alpha_composite(a); q = ImageDraw.Draw(im); q.arc([x + 11, y + 10, x + 32, y + 31], -90, -90 + 360 * parte, fill=color, width=4)
        q.text((x + 41 + int(let(21).getlength("00:00")) / 2, y + 20), s, font=let(21), fill=color, anchor="mm")
    return im, pill


def tex(k, *v):
    r = S[k]
    for i, y in enumerate(v, 1): r = r.replace(f"%{i}$s", y)
    return r


if __name__ == "__main__":
    for idioma, carpeta in (("es", "values-es"), ("en", "values"), ("pt-BR", "values-pt")):
        r = ET.parse(RAIZ / f"res/{carpeta}/strings.xml").getroot()
        S = {e.get("name"): (e.text or "").replace("\\'", "'") for e in r if e.tag == "string"}
        P = {e.get("name"): [q.text for q in e] for e in r if e.tag == "plurals"}
        A = [q.text.replace("\\'", "'") for q in r.find("string-array[@name='k_frases']")]
        S["_fecha"] = FECHA[idioma]; NOMBRE = {"es": "Mateo", "en": "Leo", "pt": "Davi"}[S["k_codigo"]]
        SAL = RAIZ / f"docs/img/{idioma}"; SAL.mkdir(parents=True, exist_ok=True)
        V, VC = tex("vuelve_hoy", "19:53"), tex("vuelve_hoy", "11:53")
        pausa = lambda k: S["k_pausa"] + "\n" + A[k]
        R = S["h_titulo"] + "  ·  " + tex("h_ciclo", "30 min", "2 h")
        yt = lambda i, e, k, c, *z: bloqueo(i, e, pausa(k), c, V, "", True, *(z or ("boton",)), titulo=R)
        AD = tex("h_desde_las", "18:10")
        E = {"n-pelota": lambda i: yt(i, "pelota", 0, "1:23:52"), "n-libro": lambda i: yt(i, "libro", 4, "1:23:33"),
             "n-baile": lambda i: yt(i, "baile", 5, "1:23:14"), "n-dormir": lambda i: bloqueo(i, "dormir", tex("k_dormir_n", NOMBRE), "10:15:00", tex("abre_manana", "07:00"), titulo="", cartas=[]),
             "n-pintar": lambda i: bloqueo(i, "pintar", A[1], "", S["pide_adulto"], AD), "n-bicicleta": lambda i: bloqueo(i, "bicicleta", A[8], "", S["pide_adulto"], AD), "n-patines": lambda i: bloqueo(i, "patines", A[3], "", S["pide_adulto"], AD),
             "n-adulto": lambda i: bloqueo(i, "candado", S["k_adulto"], "", S["pide_adulto"], AD, titulo="", cartas=semana(True)), "n-intro": None, "n-operacion": lambda i: bloqueo(i, "candado", S["k_hola"], "", S["k_encender_op"], S["h_encendido"], False, "op"), "n-falta": lambda i: aviso(i, False), "n-final": lambda i: aviso(i, True),
             "n-limite": lambda i: bloqueo(i, "bicicleta", S["k_hoy"] + "\n" + A[2], "12:31:00", tex("vuelve_manana", "07:00"), S["fin_tv"], titulo=S["h_titulo"] + "  ·  " + tex("h_visto", "3 h")),
             "n-extra": lambda i: yt(i, "pelota", 0, "1:23:42", "extra")}
        for q in A: bloqueo(0, "pelota", S["k_pausa"] + "\n" + q, "1:00:00", V, "", True); bloqueo(0, "pelota", q, "", V)  # comprueba que toda frase quepa
        for nombre, s, f, parte in (("n-cronometro", "24:35", ((20, 34, 44, 179), "#F2F6F7"), .82), ("n-cronometro-5", "4:12", ((255, 200, 87, 230), "#0F2230"), .14), ("n-cronometro-1", "0:48", ((216, 35, 47, 240), "#FFFFFF"), .03)):
            im, pill = cronometro(); pill(24, s, f, parte); im.convert("RGB").save(SAL / f"{nombre}.png")
        if CLARO:
            tema(True)
            antes = HORA, S["_fecha"]; HORA = "06:20"; S["_fecha"] = {"es": "Lun, 28 dic 2026", "en": "Mon, Dec 28, 2026", "pt": "Seg, 28 dez 2026"}[S["k_codigo"]]
            M = [q.text.replace("\\n", "\n").replace("%1$s", NOMBRE) for q in r.find("string-array[@name='k_manana_n']")]
            with tempfile.TemporaryDirectory() as t:
                k = 0
                for esc, g_ in zip(("levantar", "desayuno", "dientes", "colegio"), M):
                    for i in range(0, 144, 2): bloqueo(i, esc, g_, "0:39:%02d" % (59 - k // 15), tex("abre_hoy", "07:00"), titulo="", cartas=[]).convert("RGB").save(f"{t}/{k:03}.png"); k += 1
                subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-framerate", "15", "-i", f"{t}/%03d.png", "-vf", "scale=640:-1:flags=lanczos,split[a][b];[a]palettegen=max_colors=96[p];[b][p]paletteuse=dither=none", str(SAL / "n-manana.gif")], check=True)
            HORA, S["_fecha"] = antes
            bloqueo(15, "pelota", pausa(0), "1:23:52", VC, "", True, titulo=R).convert("RGB").save(SAL / "n-claro.png")
            bloqueo(20, "patines", A[3], "", S["k_encender"], S["h_encendido"], False, "pin").convert("RGB").save(SAL / "n-claro-pin.png")
            tema(False)
            yt(15, "pelota", 0, "1:23:52").convert("RGB").save(SAL / "n-oscuro.png")
        with tempfile.TemporaryDirectory() as t:
            for k in range(170): ingreso(k * 1000 / 15).convert("RGB").save(f"{t}/{k:03}.png")
            subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-framerate", "15", "-i", f"{t}/%03d.png", "-vf", "scale=640:-1:flags=lanczos,split[a][b];[a]palettegen=max_colors=128[p];[b][p]paletteuse=dither=none", str(SAL / "n-ingreso.gif")], check=True)
        for n, f in E.items():
            if n == "n-intro":
                for claro, de_dia in ((False, ""), (True, "-claro"))[:2 if CLARO else 1]:
                    tema(claro)
                    pin = bloqueo(9, "candado", S["k_hola"], "", S["k_encender"], S["h_encendido"], False, "pin")
                    def cuadro(i):
                        b = Image.new("RGBA", (960, 540), FON); b.alpha_composite(ima(f"intro_{min(i, 143):03}.png").resize((960, 540), Image.LANCZOS))
                        return b if i < 95 else Image.blend(b, pin, min(1, (i - 95) / 10))
                    with tempfile.TemporaryDirectory() as t:
                        for k, i in enumerate(range(0, 144, 2)): cuadro(i).convert("RGB").save(f"{t}/{k:03}.png")
                        subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-framerate", "15", "-i", f"{t}/%03d.png", "-vf", "scale=640:-1:flags=lanczos,split[a][b];[a]palettegen=max_colors=128[p];[b][p]paletteuse=dither=none", str(SAL / f"n-intro{de_dia}.gif")], check=True)
                tema(False)
                continue
            if n in ("n-adulto", "n-falta", "n-extra", "n-operacion", "n-limite"): f(9).convert("RGB").save(SAL / f"{n}.png"); continue
            with tempfile.TemporaryDirectory() as t:
                HORA = "20:45" if n == "n-dormir" else "18:29"
                for k, i in enumerate(range(0, 144, 2)): f(i).convert("RGB").save(f"{t}/{k:03}.png")
                subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-framerate", "15", "-i", f"{t}/%03d.png", "-vf", "scale=640:-1:flags=lanczos,split[a][b];[a]palettegen=max_colors=96[p];[b][p]paletteuse=dither=none", str(SAL / f"{n}.gif")], check=True)
