"""Arma los GIF de las pantallas para niños con los cuadros de test/grafico/Previa.java. Uso: animaciones.py carpeta_cuadros"""
import pathlib, subprocess, sys, tempfile, textwrap
import xml.etree.ElementTree as ET
from PIL import Image, ImageDraw, ImageFont
C, RAIZ = pathlib.Path(sys.argv[1]), pathlib.Path(__file__).parents[1]
let = lambda n: ImageFont.truetype(str(RAIZ / "assets/nunito.ttf"), n)
LUZ, TXT, SUA, TIN = "#FFC857", "#F2F6F7", "#B9CCD8", "#0F2230"
ima = lambda n: Image.open(C / n).convert("RGBA")


def lienzo(fondo="#14222C"):
    im = Image.new("RGBA", (960, 540), fondo); return im, ImageDraw.Draw(im)


def boton(d, x, y, w, h, s, n, c="#22394A", b="#0D171E", t=TXT):
    d.rounded_rectangle([x, y, x + w, y + h], 16, fill=b); d.rounded_rectangle([x, y, x + w, y + h - 4], 16, fill=c); d.text((x + w / 2, y + h / 2 - 2), s, font=let(n), fill=t, anchor="mm")


def bloqueo(i, esc, globo, men, tiempo="", barra=False, abajo="boton"):
    im, d = lienzo()
    y = {"boton": 109, "pin": 82, "extra": 82}[abajo]
    im.alpha_composite(ima(f"{esc}_{i:03}.png").resize((440, 253), Image.LANCZOS), (54, y))
    alto = 109 + 55 + (22 if barra else 0) + 47; c = y + (253 - alto) // 2
    im.alpha_composite(ima("globo.png"), (506, c))
    globo = "\n".join(l for q in globo.split("\n") for l in textwrap.wrap(q, 24))
    d.multiline_text((542, c + 54), globo, font=let(28), fill=TXT, anchor="lm", spacing=6)
    d.text((520, c + 136), men, font=let(24 if let(24).getlength(men) < 390 else 21), fill=LUZ, anchor="lm")
    if barra: im.alpha_composite(ima(f"b_{i:03}.png"), (520, c + 164))
    d.text((520, c + (209 if barra else 187)), tiempo, font=let(20), fill=SUA, anchor="lm")
    y += 271
    if abajo == "boton": boton(d, 340, y, 280, 51, S["k_padres"], 17)
    elif abajo == "pin":
        for n, s in enumerate(("•", "•", "4", "")):
            x = 336 + n * 72; d.rounded_rectangle([x, y, x + 60, y + 72], 10, fill="#2B5C7A" if n == 2 else "#1B3242", outline=LUZ if n == 2 else "#3A5568", width=2); d.text((x + 30, y + 35), s, font=let(34), fill=TXT, anchor="mm")
        d.text((480, y + 94), S["ayuda_pin"], font=let(17), fill=TXT, anchor="mm")
    else:
        x = 222
        for n, (s, w) in enumerate((("+15 min", 116), ("+30 min", 116), ("+60 min", 116), (S["quitar_bloqueo"], 190))):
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


def tex(k, *v):
    r = S[k]
    for i, y in enumerate(v, 1): r = r.replace(f"%{i}$s", y)
    return r


if __name__ == "__main__":
    for idioma, carpeta in (("es", "values-es"), ("en", "values"), ("pt-BR", "values-pt")):
        r = ET.parse(RAIZ / f"res/{carpeta}/strings.xml").getroot()
        S = {e.get("name"): (e.text or "").replace("\\'", "'") for e in r if e.tag == "string"}
        P = {e.get("name"): [q.text for q in e] for e in r if e.tag == "plurals"}
        SAL = RAIZ / f"docs/img/{idioma}"; SAL.mkdir(parents=True, exist_ok=True)
        V = tex("vuelve_en", tex("dur_y", P["horas"][0].replace("%d", "1"), P["minutos"][1].replace("%d", "24")))
        pausa = lambda k: S["k_pausa"] + "\n" + S[k]
        E = {"n-pelota": lambda i: bloqueo(i, "pelota", pausa("k_pelota"), V, "1:23:52", True), "n-libro": lambda i: bloqueo(i, "libro", pausa("k_libro"), V, "1:23:33", True),
             "n-baile": lambda i: bloqueo(i, "baile", pausa("k_baile"), V, "1:23:14", True), "n-dormir": lambda i: bloqueo(i, "dormir", S["k_dormir"], tex("abre_manana", "07:00")),
             "n-adulto": lambda i: bloqueo(i, "candado", S["k_adulto"], S["pide_adulto"]), "n-falta": lambda i: aviso(i, False), "n-final": lambda i: aviso(i, True),
             "n-extra": lambda i: bloqueo(i, "pelota", pausa("k_pelota"), V, "1:23:42", True, "extra")}
        for n, f in E.items():
            if n in ("n-adulto", "n-falta", "n-extra"): f(9).convert("RGB").save(SAL / f"{n}.png"); continue
            with tempfile.TemporaryDirectory() as t:
                for k, i in enumerate(range(0, 144, 2)): f(i).convert("RGB").save(f"{t}/{k:03}.png")
                subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-framerate", "15", "-i", f"{t}/%03d.png", "-vf", "scale=640:-1:flags=lanczos,split[a][b];[a]palettegen=max_colors=96[p];[b][p]paletteuse=dither=none", str(SAL / f"{n}.gif")], check=True)
