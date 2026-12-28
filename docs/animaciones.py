"""Arma los GIF de las pantallas para niños con los cuadros de test/grafico/Previa.java. Uso: animaciones.py carpeta_cuadros"""
import pathlib, subprocess, sys, tempfile
import xml.etree.ElementTree as ET
from PIL import Image, ImageDraw, ImageFont
RAIZ = pathlib.Path(__file__).parents[1]
let = lambda n: ImageFont.truetype(str(RAIZ / "assets/nunito.ttf"), n)
LUZ, TIN = "#FFC857", "#0F2230"
CLARO = pathlib.Path(sys.argv[2]) if len(sys.argv) > 2 else None  # cuadros con el tema claro


def tema(claro):
    """Mismos colores que Ui.tema."""
    global HORA, FON, TXT, SUA, ACE, BOT, BOT2, CAS, CAS2, C
    HORA = "10:29" if claro else "18:29"
    FON, TXT, SUA, ACE, BOT, BOT2, CAS, CAS2 = ("#EEF5FB", "#14222C", "#465B69", "#1F5FA8", "#FFFFFF", "#B7CADA", "#FFFFFF", "#9DB4C6") if claro else ("#14222C", "#F2F6F7", "#B9CCD8", LUZ, "#22394A", "#0D171E", "#1B3242", "#3A5568")
    C = CLARO if claro else pathlib.Path(sys.argv[1])


tema(False)
FECHA = {"es": "Domingo 27 de diciembre de 2026", "en": "Sunday, December 27, 2026", "pt-BR": "Domingo, 27 de dezembro de 2026"}
ima = lambda n: Image.open(C / n).convert("RGBA")


def lienzo(fondo=None):
    im = Image.new("RGBA", (960, 540), fondo or FON); return im, ImageDraw.Draw(im)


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


def bloqueo(i, esc, globo, men, tiempo="", barra=False, abajo="boton"):
    """Mismas medidas que Control.mostrarCapa, en una pantalla de 960 x 540 dp."""
    im, d = lienzo()
    hg = 147 if tiempo else 109
    lado = hg + 53 + (22 if barra else 0) + 47
    alto = max(253, lado)
    y = (540 - 60 - alto - 18 - {"boton": 51, "pin": 119, "op": 165, "extra": 103}[abajo]) // 2
    ah, af = let(44).getlength(HORA) + 16, let(21).getlength(S["_fecha"]) + 16
    x = 480 - (ah + af) / 2
    d.text((x + 8, y + 30), HORA, font=let(44), fill=TXT, anchor="lm"); d.text((x + ah + 8, y + 33), S["_fecha"], font=let(21), fill=SUA, anchor="lm")
    y += 60
    im.alpha_composite(ima(f"{esc}_{i:03}.png").resize((440, 253), Image.LANCZOS), (54, y + (alto - 253) // 2))
    c = y + (alto - lado) // 2
    im.alpha_composite(ima(f"globo{hg}.png"), (506, c))
    lin = [l for q in globo.split("\n") for l in partir(q, 28, 342)]
    assert len(lin) <= (3 if tiempo else 2), lin
    for n, l in enumerate(lin): d.text((542, c + hg / 2 + (n - (len(lin) - 1) / 2) * 38), l, font=let(28), fill=TXT, anchor="lm")
    d.text((520, c + hg + 27), men, font=let(24 if let(24).getlength(men) < 390 else 21), fill=ACE, anchor="lm")
    if barra: im.alpha_composite(ima(f"b_{i:03}.png"), (520, c + hg + 53))
    d.text((520, c + hg + (98 if barra else 76)), tiempo, font=let(20), fill=SUA, anchor="lm")
    y += alto + 18
    if abajo == "boton": w = let(17).getlength(S["k_padres"]) + 48; boton(d, 480 - w / 2, y, w, 51, S["k_padres"], 17)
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
        S["_fecha"] = FECHA[idioma]
        SAL = RAIZ / f"docs/img/{idioma}"; SAL.mkdir(parents=True, exist_ok=True)
        V = tex("vuelve_en", tex("dur_y", P["horas"][0].replace("%d", "1"), P["minutos"][1].replace("%d", "24")))
        pausa = lambda k: S["k_pausa"] + "\n" + A[k]
        E = {"n-pelota": lambda i: bloqueo(i, "pelota", pausa(0), V, "1:23:52", True), "n-libro": lambda i: bloqueo(i, "libro", pausa(4), V, "1:23:33", True),
             "n-baile": lambda i: bloqueo(i, "baile", pausa(5), V, "1:23:14", True), "n-dormir": lambda i: bloqueo(i, "dormir", S["k_dormir"], tex("abre_manana", "07:00")),
             "n-pintar": lambda i: bloqueo(i, "pintar", A[1], S["pide_adulto"]), "n-bicicleta": lambda i: bloqueo(i, "bicicleta", A[8], S["pide_adulto"]), "n-patines": lambda i: bloqueo(i, "patines", A[3], S["pide_adulto"]),
             "n-adulto": lambda i: bloqueo(i, "candado", S["k_adulto"], S["pide_adulto"]), "n-intro": None, "n-operacion": lambda i: bloqueo(i, "candado", S["k_hola"], S["k_encender_op"], "", False, "op"), "n-falta": lambda i: aviso(i, False), "n-final": lambda i: aviso(i, True),
             "n-extra": lambda i: bloqueo(i, "pelota", pausa(0), V, "1:23:42", True, "extra")}
        for q in A: bloqueo(0, "pelota", S["k_pausa"] + "\n" + q, V, "1", True); bloqueo(0, "pelota", q, V)  # comprueba que toda frase quepa
        for nombre, s, f, parte in (("n-cronometro", "24:35", ((20, 34, 44, 179), "#F2F6F7"), .82), ("n-cronometro-5", "4:12", ((255, 200, 87, 230), "#0F2230"), .14), ("n-cronometro-1", "0:48", ((216, 35, 47, 240), "#FFFFFF"), .03)):
            im, pill = cronometro(); pill(24, s, f, parte); im.convert("RGB").save(SAL / f"{nombre}.png")
        if CLARO:
            tema(True)
            bloqueo(15, "pelota", pausa(0), V, "1:23:52", True).convert("RGB").save(SAL / "n-claro.png")
            bloqueo(20, "patines", A[3], S["k_encender"], "", False, "pin").convert("RGB").save(SAL / "n-claro-pin.png")
            tema(False)
            bloqueo(15, "pelota", pausa(0), V, "1:23:52", True).convert("RGB").save(SAL / "n-oscuro.png")
        for n, f in E.items():
            if n == "n-intro":
                pin = bloqueo(9, "candado", S["k_hola"], S["k_encender"], "", False, "pin")
                def cuadro(i):
                    b = Image.new("RGBA", (960, 540), "#14222C"); b.alpha_composite(ima(f"intro_{min(i, 143):03}.png").resize((960, 540), Image.LANCZOS))
                    return b if i < 95 else Image.blend(b, pin, min(1, (i - 95) / 10))
                with tempfile.TemporaryDirectory() as t:
                    for k, i in enumerate(range(0, 144, 2)): cuadro(i).convert("RGB").save(f"{t}/{k:03}.png")
                    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-framerate", "15", "-i", f"{t}/%03d.png", "-vf", "scale=640:-1:flags=lanczos,split[a][b];[a]palettegen=max_colors=128[p];[b][p]paletteuse=dither=none", str(SAL / "n-intro.gif")], check=True)
                continue
            if n in ("n-adulto", "n-falta", "n-extra", "n-operacion"): f(9).convert("RGB").save(SAL / f"{n}.png"); continue
            with tempfile.TemporaryDirectory() as t:
                for k, i in enumerate(range(0, 144, 2)): f(i).convert("RGB").save(f"{t}/{k:03}.png")
                subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-framerate", "15", "-i", f"{t}/%03d.png", "-vf", "scale=640:-1:flags=lanczos,split[a][b];[a]palettegen=max_colors=96[p];[b][p]paletteuse=dither=none", str(SAL / f"{n}.gif")], check=True)
