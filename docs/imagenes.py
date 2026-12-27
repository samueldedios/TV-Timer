"""Genera los banners y las recreaciones de pantalla del README (pip install playwright).

Las pantallas copian textos, tamaños y colores de Control.java y MainActivity.java.
No son capturas de un TV: para tomarlas, usa docs/capturas.sh.
"""
import pathlib
from playwright.sync_api import sync_playwright

SALIDA = pathlib.Path(__file__).parent / "img"
BASE = """<style>*{box-sizing:border-box;margin:0}body{width:%dpx;height:%dpx;background:#0F2230;color:#fff;font-family:Roboto,sans-serif;overflow:hidden}
.v{height:100%%;display:flex;flex-direction:column;align-items:center;justify-content:center}.m{justify-content:flex-start;padding:28px 48px}
.t{padding:6px 8px;text-align:center}.c{padding:10px 14px;text-align:center}.f{display:flex;align-items:center}
.b{width:520px;height:40px;margin:4px;background:#5A595B;border-radius:2px;font-size:18px;font-weight:500;display:flex;align-items:center;justify-content:center;flex:none;box-shadow:0 2px 3px #0006}
.b.s{width:56px}.foco{background:#8b8a8d}.g{color:#B9CCD8}.a{color:#FFC857}
.d{width:60px;height:72px;margin:0 6px;border-radius:10px;border:2px solid #3A5568;background:#1B3242;font-size:34px;display:flex;align-items:center;justify-content:center}
.d.x{border-color:#FFC857;background:#2B5C7A}</style>"""


def t(s, sp, c="", k="t"): return f'<div class="{k} {c}" style="font-size:{sp}px">{s}</div>'
def b(s, foco=False): return f'<div class="b{" foco" if foco else ""}">{s}</div>'
def fila(s): return f'<div class="f"><div class="b s">−</div><div class="t" style="width:440px;font-size:20px">{s}</div><div class="b s">+</div></div>'


def bloqueo(titulo, mensaje, cuenta, medio, ayuda):
    return '<div class="v">' + t(titulo, 24, "a", "c") + t(mensaje, 44, "", "c") + t(cuenta, 30, "g", "c") + medio + t(ayuda, 16, "g", "c") + "</div>"


CICLO = ("Se terminó el tiempo de YouTube", "Vuelve en 2 horas")
PIN = '<div class="f">' + "".join(f'<div class="d{" x" if i == 2 else ""}">{x}</div>' for i, x in enumerate(["•", "•", "4", ""])) + "</div>"
EXTRA = '<div class="f">' + "".join(
    f'<div class="c" style="font-size:22px;background:{"#FFC857;color:#0F2230" if i == 1 else "#1B3242"}">{x}</div>'
    for i, x in enumerate(["+15 min", "+30 min", "+60 min", "Quitar bloqueo"])) + "</div>"
PANTALLAS = {
    "bloqueo": bloqueo(*CICLO, "2:00:00", "", "Padres: OK para ingresar el PIN"),
    "pin": bloqueo(*CICLO, "1:59:41", PIN, "Arriba y abajo cambian el número. OK avanza."),
    "tiempo-extra": bloqueo(*CICLO, "1:59:33", EXTRA, "Elige con izquierda y derecha. OK confirma."),
    "menu": '<div class="v m">' + t("Pausa TV", 28, "a") + '<div class="t" style="font-size:18px;color:#9BE3B0">Protección activa</div>'
            + "".join(b(x, i == 0) for i, x in enumerate(["Hoy de un vistazo", "Límites por app", "Tiempo total de TV", "YouTube: sesión y descanso", "Hora de dormir",
                      "Un programa más y se bloquea", "Bloquear el TV ahora", "Shorts y canales de YouTube", "Medición en mi servidor", "Permisos y PIN"])) + "</div>",
    "limites": '<div class="v">' + t("YouTube", 28, "a") + b("Horario: semana y fin de semana", True) + fila("Lunes a viernes: 1 hora") + fila("Sábado y domingo: 1 hora y 30 minutos")
               + t("De 15 en 15 minutos. En cero queda bloqueada.", 16, "g") + "</div>",
    "hoy": '<div class="v">' + t("Hoy de un vistazo", 28, "a") + t("TV: 1 hora y 5 minutos usados, quedan 55 minutos", 22) + t("YouTube: 10 minutos antes del descanso", 20)
           + t("YouTube: 20 minutos usados, quedan 40 minutos, 2 pausas", 18, "g") + t("Películas: 45 minutos usados, quedan 15 minutos, 1 pausa", 18, "g")
           + t("Se reinicia a las 04:00", 16, "g") + b("Volver", True) + "</div>",
}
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
    for nombre, html, w, h, e in [(k, v, 960, 540, 1.5) for k, v in PANTALLAS.items()] + [(f"banner-{k}", banner(*v), 1280, 420, 1.5) for k, v in LEMAS.items()]:
        g = n.new_page(viewport={"width": w, "height": h}, device_scale_factor=e)
        g.set_content('<meta charset="utf-8">' + BASE % (w, h) + html)
        g.evaluate("document.fonts.ready")
        g.screenshot(path=str(SALIDA / f"{nombre}.png"))
        g.close()
    n.close()
