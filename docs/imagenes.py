"""Genera los banners y las recreaciones de pantalla del README (pip install playwright).

Los textos salen de res/values*/strings.xml; tamaños y colores, de Control.java y MainActivity.java.
No son capturas de un TV: para tomarlas, usa docs/capturas.sh.
"""
import pathlib
import xml.etree.ElementTree as ET
from playwright.sync_api import sync_playwright

SALIDA = pathlib.Path(__file__).parent / "img"
BASE = """<style>*{box-sizing:border-box;margin:0}body{width:%dpx;height:%dpx;background:#0F2230;color:#fff;font-family:Roboto,sans-serif;overflow:hidden}
.v{height:100%%;display:flex;flex-direction:column;align-items:center;justify-content:center}.m{justify-content:flex-start;padding:28px 48px}
.t{padding:6px 8px;text-align:center}.c{padding:10px 14px;text-align:center}.f{display:flex;align-items:center}
.b{width:520px;height:40px;margin:4px;background:#5A595B;border-radius:2px;font-size:18px;font-weight:500;white-space:nowrap;display:flex;align-items:center;justify-content:center;flex:none;box-shadow:0 2px 3px #0006}
.b.s{width:56px}.foco{background:#8b8a8d}.g{color:#B9CCD8}.a{color:#FFC857}
.d{width:60px;height:72px;margin:0 6px;border-radius:10px;border:2px solid #3A5568;background:#1B3242;font-size:34px;display:flex;align-items:center;justify-content:center}
.d.x{border-color:#FFC857;background:#2B5C7A}</style>"""


def t(s, sp, c="", k="t"): return f'<div class="{k} {c}" style="font-size:{sp}px">{s}</div>'
def b(s, foco=False): return f'<div class="b{" foco" if foco else ""}">{s}</div>'
def fila(s): return f'<div class="f"><div class="b s">−</div><div class="t" style="width:440px;font-size:20px">{s}</div><div class="b s">+</div></div>'


def bloqueo(titulo, mensaje, cuenta, medio, ayuda):
    return '<div class="v">' + t(titulo, 24, "a", "c") + t(mensaje, 44, "", "c") + t(cuenta, 30, "g", "c") + medio + t(ayuda, 16, "g", "c") + "</div>"


def pantallas(carpeta):
    raiz = ET.parse(SALIDA.parents[1] / f"res/{carpeta}/strings.xml").getroot()
    S = {e.get("name"): (e.text or "").replace("\\'", "'") for e in raiz if e.tag == "string"}
    P = {e.get("name"): [x.text for x in e] for e in raiz if e.tag == "plurals"}

    def x(k, *v):
        r = S[k]
        for i, y in enumerate(v, 1):
            r = r.replace(f"%{i}$s", y)
        return r

    def pl(k, n): return P[k][n != 1].replace("%d", str(n))
    def dur(m): return pl("minutos", m) if m < 60 else pl("horas", m // 60) if m % 60 == 0 else x("dur_y", pl("horas", m // 60), pl("minutos", m % 60))
    def uso(n, u, q, p=None): return f"{x('r_usado', n, dur(u))}, {x('r_quedan', dur(q))}" + (f", {pl('pausas', p)}" if p else "")
    ciclo = (S["fin_youtube"], x("vuelve_en", dur(120)))
    pin = '<div class="f">' + "".join(f'<div class="d{" x" if i == 2 else ""}">{y}</div>' for i, y in enumerate(["•", "•", "4", ""])) + "</div>"
    extra = '<div class="f">' + "".join(
        f'<div class="c" style="font-size:22px;background:{"#FFC857;color:#0F2230" if i == 1 else "#1B3242"}">{y}</div>'
        for i, y in enumerate(["+15 min", "+30 min", "+60 min", S["quitar_bloqueo"]])) + "</div>"
    menu = ["hoy", "limites_app", "total_tv", "yt_sesion", "hora_dormir", "una_mas", "bloquear_ya", "shorts_canales", "servidor"]
    return {
        "bloqueo": bloqueo(*ciclo, "2:00:00", "", S["padres"]),
        "pin": bloqueo(*ciclo, "1:59:41", pin, S["ayuda_pin"]),
        "tiempo-extra": bloqueo(*ciclo, "1:59:33", extra, S["elige"]),
        "menu": '<div class="v m">' + t("Pausa TV", 28, "a") + f'<div class="t" style="font-size:18px;color:#9BE3B0">{S["activa"]}</div>'
                + "".join(b(S[k], k == "hoy") for k in menu) + "</div>",
        "limites": '<div class="v">' + t("YouTube", 28, "a") + b(S["horario_2"], True) + fila(x("fila", S["lun_vie"], dur(60)))
                   + fila(x("fila", S["sab_dom"], dur(90))) + t(S["nota_app"], 16, "g") + "</div>",
        "hoy": '<div class="v">' + t(S["hoy"], 28, "a") + t(uso("TV", 65, 55), 22) + t(x("antes_descanso", dur(10)), 20)
               + t(uso("YouTube", 20, 40, 2), 18, "g") + t(uso("Netflix", 45, 15, 1), 18, "g")
               + t(x("reinicia", "04:00"), 16, "g") + b(S["volver"], True) + "</div>"}


LEMAS = {"es": ("Tiempo de TV con reglas claras", "Control de apps del TV box, para madres y padres"),
         "en": ("TV time with clear rules", "App control for your TV box, made for parents"),
         "pt-BR": ("Tempo de TV com regras claras", "Controle de apps da TV box, para mães e pais")}


def banner(lema, sub):
    return f"""<div style="height:100%;display:flex;align-items:center;padding:0 72px;font-family:Rubik,Roboto,sans-serif">
<div style="flex:1"><div style="font-size:104px;font-weight:700;line-height:1.05">Pausa TV</div>
<div class="a" style="font-size:40px;font-weight:600;margin-top:18px">{lema}</div>
<div class="g" style="font-size:27px;margin-top:10px">{sub}</div>
<div style="font-size:21px;margin-top:26px">Android TV&nbsp;&nbsp;|&nbsp;&nbsp;Google TV</div></div>
<div style="width:86px;height:290px;background:#FFC857;border-radius:14px;margin-right:46px"></div><div style="width:86px;height:290px;background:#FFC857;border-radius:14px"></div></div>"""


with sync_playwright() as p:
    n = p.chromium.launch()
    for nombre, html, w, h, e in [(f"{i}/{k}", v, 960, 540, 1.5) for i, c in (("es", "values-es"), ("en", "values"), ("pt-BR", "values-pt")) for k, v in pantallas(c).items()] + [(f"banner-{k}", banner(*v), 1280, 420, 1.5) for k, v in LEMAS.items()]:
        g = n.new_page(viewport={"width": w, "height": h}, device_scale_factor=e)
        g.set_content('<meta charset="utf-8">' + BASE % (w, h) + html)
        g.evaluate("document.fonts.ready")
        (SALIDA / nombre).parent.mkdir(exist_ok=True)
        g.screenshot(path=str(SALIDA / f"{nombre}.png"))
        g.close()
    n.close()
