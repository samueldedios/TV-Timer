"""Genera los banners y las recreaciones de pantalla del README (pip install playwright qrcode).

Los textos salen de res/values*/strings.xml; medidas y colores, de Ui.java, Control.java y MainActivity.java.
No son capturas de un TV: para tomarlas, usa docs/capturas.sh.
"""
from html import escape
import base64, json, sys
import pathlib
import xml.etree.ElementTree as ET
from playwright.sync_api import sync_playwright

SALIDA = pathlib.Path(__file__).parent / "img"
BASE = """<style>*{box-sizing:border-box;margin:0}body{width:%dpx;height:%dpx;background:#14222C;color:#F2F6F7;font-family:Roboto,sans-serif;overflow:hidden}
.p{display:flex;height:100%%}.l{width:330px;flex:none;background:#0F2230;padding:44px 28px 28px 40px;border-left:8px solid #2C6CB5}.etq{display:inline-block;background:#2C6CB5;color:#F2F6F7;box-shadow:inset 0 0 0 1px #2C4A5D;border-radius:9px;padding:2px 10px 3px;font-size:14px;font-weight:500}.r{flex:1;padding:28px 48px 28px 28px;display:flex;flex-direction:column;justify-content:center;min-width:0}
.h{font-size:30px;font-weight:500;color:#FFC857;margin:6px 0 10px;line-height:1.17}.d{font-size:16px;color:#B9CCD8;line-height:22px;white-space:pre-line}.g{color:#B9CCD8}.a{color:#FFC857}
.f{display:flex;align-items:center;min-height:52px;padding:8px 20px;background:#1A3141;border-radius:12px;margin-bottom:8px}.f>div:first-of-type{flex:1}.f b{font-size:18px;font-weight:500;display:block}
.f small{font-size:14px;color:#B9CCD8;display:block;white-space:pre-line;line-height:18px}.f span{font-size:17px;color:#FFC857;margin-left:16px}.f span.si,.f span.no{font-size:15px;padding:4px 14px;border-radius:14px;background:#FFC857;color:#0F2230}.f span.no{background:#2C4A5D;color:#F2F6F7}
.foco{background:#F2F6F7!important;color:#0F2230;transform:scale(1.025)}.foco small{color:#48606E!important}.foco span:not(.si){color:#0F2230!important}.foco span.no{background:#CBD8DE}
.c{display:grid;grid-template-columns:repeat(3,1fr);gap:8px;margin:0 4px}.c+.q{margin-top:12px}.q{font-size:14px;line-height:19px;font-weight:500;color:#FFC857;padding:0 6px 7px}.k{height:64px;background:#1A3141;border-radius:14px;padding:4px 8px 4px 12px;display:flex;align-items:center;gap:10px;min-width:0}.k div{min-width:0;flex:1}
.k svg{flex:none;width:26px;height:26px;stroke:#FFC857;fill:none;stroke-width:2;stroke-linecap:round;stroke-linejoin:round}.k b{display:block;font-size:15px;line-height:18px;font-weight:500}.k small{display:block;font-size:13px;line-height:16px;color:#B9CCD8;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}.k.foco{transform:scale(1.05)}.k.foco svg{stroke:#0F2230}
.b{height:8px;border-radius:4px;background:#2C4A5D;margin:8px 0 4px;overflow:hidden}.b i{display:block;height:8px;border-radius:4px;background:#FFC857}
.s{font-size:15px;font-weight:500;color:#FFC857;margin:12px 0 6px 4px}.m{font-size:14px;color:#B9CCD8;margin-top:18px}.n{font-size:20px;font-weight:500}.pill{display:inline-block;margin-top:16px;padding:5px 14px;border-radius:14px;background:#9BE3B0;color:#0F2230;font-size:15px;font-weight:500}
.v{height:100%%;display:flex;flex-direction:column;align-items:center;justify-content:center}.t{padding:10px 14px;text-align:center}
.x{width:60px;height:72px;margin:0 6px;border-radius:10px;border:2px solid #3A5568;background:#1B3242;font-size:34px;display:flex;align-items:center;justify-content:center}.x.o{border-color:#FFC857;background:#2B5C7A}
.e{font-size:20px;padding:14px 22px;margin:0 6px;border-radius:12px;background:#1A3141}.e.foco{transform:scale(1.05)}</style>"""
ANDROID = "{http://schemas.android.com/apk/res/android}"


def icono(n):
    p = ET.parse(SALIDA.parents[1] / f"res/drawable/i_{n}.xml").getroot().find("path").get(ANDROID + "pathData")
    return f'<svg viewBox="0 0 24 24"><path d="{p}"/></svg>'


def t(s, sp, c=""): return f'<div class="t {c}" style="font-size:{sp}px">{s}</div>'
PUNTO = "&nbsp;&nbsp; · &nbsp;&nbsp;"
VERSION = ET.parse(SALIDA.parents[1] / "AndroidManifest.xml").getroot().get(ANDROID + "versionName")
def ficha(i, s, v="", f=False): return f'<div class="k{" foco" if f else ""}">{icono(i)}<div><b>{s}</b>{f"<small>{v}</small>" if v else ""}</div></div>'
def barra(f): return f'<div class="b"><i style="width:{f * 100}%"></i></div>'


def fila(s, v="", sub="", f=False, ajuste=False, on=None, b=None):
    v = f"‹ &nbsp; {v} &nbsp; ›" if ajuste and f else v
    c = "" if on is None else f' class="{"si" if on else "no"}"'
    return f'<div class="f{" foco" if f else ""}"><div><b>{s}</b>{f"<small>{sub}</small>" if sub else ""}{barra(b) if b is not None else ""}</div>{f"<span{c}>{v}</span>" if v else ""}</div>'


COLORES = {"azul": "actual", "noche": "actual", "rojo": "coral", "marino": "coral"}  # cada uno con su estilo: Colores.java
ICONOS = {c: base64.b64encode((SALIDA.parents[1] / f"marca/{e}/tv-timer-icono-{c}.svg").read_bytes()).decode() for c, e in COLORES.items()}


def de_color(h, c):
    """La misma pantalla con el color de otro TV: ver Colores.java."""
    h = h.replace("#2C6CB5", {"azul": "#2C6CB5", "noche": "#14222C", "rojo": "#C9304A", "marino": "#1B2559"}[c])
    if COLORES[c] == "coral":
        for a, b in (("background:#14222C", "background:#1B2559"), ("#0F2230", "#151D49"), ("#1A3141", "#27336F"), ("#2C4A5D", "#3D4A87"), ("#F2F6F7", "#FFF5F1"), ("#B9CCD8", "#C9CCE2"), ("#FFC857", "#FF8A78"), ("#48606E", "#4D5582")): h = h.replace(a, b)
    return h


def paneles(titulo, desc, derecha, extra="", volver=True):
    return (f'<div class="p"><div class="l">{"<div class=g style=font-size:15px>‹ &nbsp;TV Timer</div>" if volver else "<div class=etq>TV Sala</div>"}<div class="h">{titulo}</div>'
            f'<div class="d">{desc}</div>{extra}</div><div class="r">{derecha}</div></div>')


NUNITO = base64.b64encode((SALIDA.parents[1] / "assets/nunito.ttf").read_bytes()).decode()
CARAS = json.loads((SALIDA.parents[1] / "assets/web/caras.js").read_text().split("CARAS = ")[1].rstrip().rstrip(";"))
CANDADO = base64.b64encode((SALIDA / "candado.png").read_bytes()).decode()  # un cuadro de candado.lottie

LOGO = base64.b64encode((SALIDA.parents[1] / "res/mipmap-xxxhdpi/icono.png").read_bytes()).decode()


def logo(alto, lema=""):
    """El logo con el nombre, para fondo oscuro; con el lema, en su idioma."""
    b = base64.b64encode((SALIDA.parents[1] / f"marca/actual/tv-timer-logo-{lema and f'lema-{lema}-'}fondo-oscuro.svg").read_bytes()).decode()
    return f'<img style="height:{alto}px" src="data:image/svg+xml;base64,{b}">'
REGISTRO = ("27/12 23:31:40 #46 +118s   aparece el bloqueo: manual, en Vigia, por encendido", "27/12 23:31:39 #46 +117s   servicio creado", "27/12 23:31:39 #46 +117s ! la app estuvo cerrada unos 58 s con el TV encendido", "27/12 23:31:39 #46 +117s ! cierre a las 27/12 23:30:41: faltó memoria (null, importancia 125)",
            "27/12 23:30:40 #46 +58s ! el bloqueo perdió la pantalla: foco=0 puesta=1 visible=1 en=Vigia app=com.ejemplo fase=0", "27/12 23:30:38 #46 +56s   se conecta una salida de audio: Bluetooth", "27/12 23:30:05 #46 +23s   aparece el bloqueo: manual, en Vigia, por encendido", "27/12 23:30:04 #46 +22s   arranque: aviso temprano")
def _qr(url="http://192.168.1.50:8090/4839", lado=185):
    import qrcode
    q = qrcode.QRCode(version=2 if len(url) < 27 else 3, error_correction=qrcode.constants.ERROR_CORRECT_M, border=4); q.add_data(url); q.make(fit=False)
    # Las mismas formas que Dibujo.qr
    m = [f[4:-4] for f in q.get_matrix()[4:-4]]; n = len(m)
    p = lambda x, y: x < n and y < n and m[y][x] and not (y < 7 and (x < 7 or x >= n - 7)) and not (x < 7 and y >= n - 7)
    r = lambda x, y, a, b, o, c: f'<rect x="{x + 3.5}" y="{y + 3.5}" width="{a}" height="{b}" rx="{o}" fill="{c}"/>'
    T, A = "#0F2230", "#1F5FA8"
    d = "".join(r(x, y, 1, 1, .5, T) + (r(x + .5, y, 1, 1, 0, T) if p(x + 1, y) else "") + (r(x, y + .5, 1, 1, 0, T) if p(x, y + 1) else "") for y in range(n) for x in range(n) if p(x, y))
    d += "".join(r(x, y, 7, 7, .4, T) + r(x + 1, y + 1, 5, 5, .4, "#fff") + r(x + 2, y + 2, 3, 3, .8, A) for x, y in ((0, 0), (n - 7, 0), (0, n - 7)))
    return f'<svg style="display:block;flex:none;width:{lado}px" viewBox="0 0 {n + 7} {n + 7}"><rect width="{n + 7}" height="{n + 7}" rx="3" fill="#fff"/>{d}</svg>'


QR = _qr()
QR_WEB = _qr("http://192.168.1.50:9994/#K7M2PXQ4", 170)
NEGATIVO = base64.b64encode((SALIDA.parents[1] / "res/drawable-nodpi/icono_negativo.png").read_bytes()).decode()


def pantallas(carpeta):
    raiz = ET.parse(SALIDA.parents[1] / f"res/{carpeta}/strings.xml").getroot()
    S = {e.get("name"): (e.text or "").replace("\\'", "'").replace("\\n", "\n") for e in raiz if e.tag == "string"}
    P = {e.get("name"): [x.text for x in e] for e in raiz if e.tag == "plurals"}

    def x(k, *v):
        r = S[k]
        for i, y in enumerate(v, 1):
            r = r.replace(f"%{i}$s", str(y)).replace(f"%{i}$d", str(y))
        return r

    def pl(k, n): return P[k][n != 1].replace("%d", str(n))
    def dur(m): return pl("minutos", m) if m < 60 else pl("horas", m // 60) if m % 60 == 0 else x("dur_y", pl("horas", m // 60), pl("minutos", m % 60))
    def uso(n, u, q, p=None, f=False): return fila(n, dur(u), x("r_quedan", dur(q)) + (f", {pl('pausas', p)}" if p else ""), f, b=u / (u + q))
    def perfil(n, a, b, c, d, f=False): return fila(S[f"perfil_{n}"], sub=x("perfil_d", dur(a), dur(b), c, d), f=f)
    lado = f'<div class="pill">{S["activa"]}</div><div class="m">{S["usado_hoy"]}</div><div class="n">{dur(65)}</div>{barra(.54)}<div class="m">{S["sesion_yt"]}</div><div class="n">{x("r_quedan", dur(10))}</div>{barra(.67)}'
    on, off = S["activado"], S["desactivado"]
    IDEA = {"values-es": "TV Sala", "values": "TV Bedroom", "values-pt": "TV Sala"}[carpeta]
    fija = IDEA.lower().replace(" ", "-") + ".local:9994"
    fecha = {"values-es": "Dom, 27 dic 2026", "values": "Sun, Dec 27, 2026", "values-pt": "Dom, 27 dez 2026"}[carpeta]
    lado = lado.replace(S["usado_hoy"], S["usado_hoy"] + " · " + x("r_quedan", dur(55)), 1) + f'<div class="m">{S["hora_dormir"]}</div><div class="n">20:30</div>'
    celda = lambda s, a=False: f'<div style="width:60px;height:72px;margin:0 6px;border-radius:10px;box-sizing:border-box;border:2px solid {"#fff" if a else "#3A5568"};background:{"#FFC857" if a else "#1B3242"};color:{"#0F2230" if a else "#fff"};font-size:34px;display:flex;align-items:center;justify-content:center">{s}</div>'
    app = lambda n, m: f'<div style="width:168px;box-sizing:border-box;margin:0 5px;padding:8px 14px;border-radius:12px;background:#1A3141"><div style="font-size:15px;font-weight:500">{n}</div><div class="a" style="font-size:14px">{dur(m)}</div></div>'
    ic = lambda n, z, c: f'<svg width="{z}" height="{z}" viewBox="0 0 24 24" style="flex:none"><path d="{ruta(n)}" fill="none" stroke="{c}" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>'
    def ruta(n): return ET.parse(SALIDA.parents[1] / f"res/drawable/i_{n}.xml").getroot().find("path").get(ANDROID + "pathData")
    dia = lambda i, a, b, c, f=None: f'<div style="flex:1;min-width:0;margin:0 4px;padding:10px 10px 10px 12px;border-radius:14px;background:#1A3141"><div class="g" style="font-size:13px;line-height:18px;display:flex;align-items:center;gap:6px">{ic(i, 16, "#FFC857")}{a}</div><div style="font-size:18px;line-height:24px;font-weight:500">{b}</div><div class="g" style="font-size:13px;line-height:18px">{c}</div>' + ("" if f is None else f'<div style="height:6px;margin-top:6px;border-radius:3px;background:#2C4A5D"><div style="width:{f * 100}%;height:6px;border-radius:3px;background:#FFC857"></div></div>') + "</div>"
    est = lambda i, c, a, b, d="": f'<div style="display:flex;align-items:center;margin-top:12px"><div style="width:36px;height:36px;box-sizing:border-box;padding:8px;border-radius:50%;background:{c};margin-right:12px;flex:none">{ic(i, 20, "#0F2230")}</div><div style="min-width:0"><div class="g" style="font-size:13px;line-height:17px">{a}</div><div style="font-size:16px;line-height:21px;font-weight:500">{b}</div>' + (f'<div class="g" style="font-size:13px;line-height:17px">{d}</div>' if d else "") + "</div></div>"
    vistazo = est("permisos", "#9BE3B0", S["pi_proteccion"], S["pi_activa"]) + est("web", "#9BE3B0", S["pi_servidor"], S["pi_envia"], x("est_ok", "18:47")) + est("unamas", "#9BE3B0", S["pi_version"], VERSION)
    entrada = ('<style>@font-face{font-family:N;src:url(data:font/ttf;base64,' + NUNITO + ')}</style><div style="display:flex;flex-direction:column;align-items:center">'
               f'<div style="font-family:N;display:flex;align-items:center"><span style="font-size:40px;padding:0 8px">18:48</span><span class="g" style="font-size:19px;padding:0 8px">{fecha}</span></div>'
               f'<img style="width:236px;height:136px" src="data:image/png;base64,{CANDADO}"><div style="display:flex;margin-top:12px">{celda("•")}{celda("•")}{celda("4", True)}{celda("")}</div>'
               f'<div class="g" style="font-size:16px;padding:6px 0 10px">{S["ayuda_pin"]}</div><div class="g" style="font-size:15px;padding:4px 0 6px">{x("pi_hoy_n", {"es": "Mateo", "en": "Leo", "pt": "Davi"}[S["k_codigo"]])}</div>'
               f'<div style="display:flex;align-self:stretch">{dia("hoy", S["pi_visto"], "1 h 5 min", x("r_quedan", "55 min"), .54)}{dia("youtube", S["pi_youtube"], "20 min", x("r_quedan", "10 min"), .67)}{dia("dormir", S["pi_dormir"], "20:30", S["pi_se_apaga"])}{dia("apps", S["pi_mas_usada"], "YouTube", "40 min")}</div></div>')
    # Los íconos son inventados: en el TV salen los de cada app instalada.
    ico = lambda l, c, n=46: f'<div style="width:{n}px;height:{n}px;border-radius:{n * .24}px;background:{c};color:#fff;font:700 {n * .5}px Rubik,Roboto;display:flex;align-items:center;justify-content:center;flex:none">{l}</div>'
    def tarj(l, c, n, s, b=None, foco=False, no=False):
        k = "#48606E" if foco else "#FF9B85" if no else "#FFC857" if b is not None else "#B9CCD8"
        return (f'<div class="{"foco" if foco else ""}" style="height:138px;border-radius:14px;background:#1A3141;padding:12px 10px 8px;display:flex;flex-direction:column;align-items:center;min-width:0">{ico(l, c)}'
                f'<div style="font-size:14px;font-weight:500;height:40px;display:flex;align-items:flex-start;text-align:center;line-height:17px;padding-top:2px">{n}</div><div style="font-size:13px;color:{k};white-space:nowrap">{s}</div>'
                + (f'<div class="b" style="height:6px;width:100%;margin:5px 0 0"><i style="width:{b * 100}%;height:6px{";background:#FF9B85" if no else ""}"></i></div>' if b is not None else "") + "</div>")
    rej = lambda *x: f'<div style="display:grid;grid-template-columns:repeat(4,1fr);gap:10px">{"".join(x)}</div>'
    tit = lambda s, m=12: f'<div class="s" style="margin-top:{m}px">{s}</div>'
    cuad = ('<div style="align-self:stretch;height:484px">' + tit(S["s_con"], 0) + rej(tarj("Y", "#E5484D", "YouTube", x("r_quedan", dur(20)), .67, True), tarj("P", "#3E63DD", "Películas", dur(90), 0), tarj("J", "#30A46C", "Juegos", S["bloqueada"], 1, no=True), tarj("A", "#8E8C99", "Ajustes", S["bloqueada"], 1, no=True))
            + tit(S["mas_usadas"]) + rej(tarj("D", "#6E56CF", "Dibujos", dur(18)), tarj("M", "#F76808", "Música", dur(7))) + tit(S["s_todas"]) + rej(tarj("N", "#0091FF", "Navegador", S["sin_limite"]), tarj("E", "#12A594", "Explorador", S["sin_limite"]), tarj("T", "#AB4ABA", "Tienda", S["sin_limite"]), tarj("G", "#978365", "Guía", S["sin_limite"])) + "</div>")
    med = lambda a, b: f'<div class="m">{a}</div><div class="n">{b}</div>'
    # Mismo tamaño y color que Control.descansar.
    tenue = ('<style>@font-face{font-family:N;src:url(data:font/ttf;base64,' + NUNITO + ')}</style><div style="height:100%;background:#000;position:relative">'
             f'<div style="position:absolute;left:430px;top:300px;display:flex;align-items:center;font:20px/1.36 N;color:#46525B"><img style="width:101px;height:110px;margin-right:18px;opacity:.32" src="data:image/png;base64,{NEGATIVO}"><div><span style="font-size:38px;line-height:1.3">18:48</span><br>{x("vuelve_hoy", "19:53")}<br>{x("h_hoy", x("h_de", "08:00", "20:30") + " &nbsp;·&nbsp; 3 h")}</div></div></div>')
    def marcas(e):
        r = ""
        for k, m in zip(("as_depura", "as_conecta", "as_sobre", "as_uso", "as_fondo", "p_inicio"), e):
            c = {"✓": "", "✗": "color:#FF9B85", "–": "color:#B9CCD8", "…": "color:#FFC857"}[m]
            r += f'<div style="font-size:16px;padding:5px 0;{c}">{m} &nbsp; {S[k]}</div>'
        return f'<div style="height:13px"></div>{r}'
    def ayud(e, men, foco=0, extra=True, conf=False):
        f = [("as_dar", "as_dar_sub"), ("as_comprobar", "as_comprobar_sub"), ("as_reiniciar", "as_confirma" if conf else "as_reiniciar_sub")] + ([("as_apagar", "as_apagar_sub")] if extra else [])
        q = [fila(S[a], "", S[b], i == foco) for i, (a, b) in enumerate(f)]
        q.insert(1, f'<div class="a" style="font-size:16px;line-height:22px;padding:6px 4px 10px;white-space:pre-line">{men}</div>' if men else "")
        return paneles(S["as_titulo"], S["as_d"], "".join(q) + fila(S["as_ayuda"]), marcas(e))
    # Primera configuración: mismas medidas que Guia.java y MainActivity.pasoGuia.
    def guia(n, img, tar, bots, col=""):
        dib = base64.b64encode((SALIDA / img).read_bytes()).decode()
        av = ""
        for i, z in enumerate(("perfil", "permisos", "unamas", "listo"), 1):
            c = "#9BE3B0" if i < n else "#FFC857" if i == n else "#2C4A5D"
            lin = f'<div style="position:absolute;left:86px;width:78px;top:17px;height:4px;background:{"#9BE3B0" if i < n else "#2C4A5D"}"></div>' if i < 4 else ""
            av += f'<div style="position:relative;width:125px;text-align:center">{lin}<div style="width:36px;height:36px;border-radius:50%;background:{c};margin:1px auto 0;display:flex;align-items:center;justify-content:center">{ic("listo" if i < n else z, 22, "#0F2230" if i <= n else "#B9CCD8")}</div><div style="font-size:14px;line-height:19px;color:{"#F2F6F7" if i == n else "#B9CCD8"}">{S[f"gu_r{i}"]}</div></div>'
        glo = '<svg style="position:absolute;inset:0" width="602" height="118"><path d="M34,1.5H580.5q20,0 20,20V96.5q0,20 -20,20H34q-20,0 -20,-20V70L1.5,59L14,48V21.5q0,-20 20,-20z" fill="#1D3140" stroke="#3A5568" stroke-width="3"/></svg>'
        return (f'<style>@font-face{{font-family:N;src:url(data:font/ttf;base64,{NUNITO})}}</style><div style="font-family:N;height:100%;padding:22px 48px;display:flex;flex-direction:column">'
                f'<div style="height:58px;display:flex;align-items:center">{logo(34)}<div style="flex:1"></div>{f'<div style="display:flex;width:500px;height:58px">{av}</div>' if n else ""}</div>'
                f'<div style="height:146px;display:flex;align-items:center"><img style="width:254px;height:146px" src="data:image/png;base64,{dib}"><div style="position:relative;margin-left:8px;width:602px;height:118px;display:flex;flex-direction:column;justify-content:center;padding:12px 24px 12px 38px">{glo}<div style="position:relative;font-size:30px;line-height:38px;color:#FFC857">{S[f"gu_t{n}"]}</div><div style="position:relative;font-size:19px;line-height:25px">{S[f"gu_d{n}"].replace("%1$d", "2")}</div></div></div>'
                f'<div style="flex:1;display:flex;align-items:center;justify-content:center;{col}">{tar}</div>'
                f'<div style="height:56px;display:flex;align-items:center"><span style="font-size:26px;color:#E5484D">♥</span><div style="flex:1;font-size:17px;line-height:22px;color:#FFC857;padding:0 16px 0 10px">{S[f"gu_f{n}"]}</div>{bots}</div></div>')
    def bot(s, tipo=""):
        c, d, e = {"": ("#22394A", "#0D171E", "#F2F6F7"), "p": ("#FFC857", "#D99A2B", "#0F2230"), "f": ("#F2F6F7", "#9DB4C6", "#0F2230")}[tipo]
        return f'<div style="margin-left:10px;padding:10px 26px 12px;font-size:19px;line-height:26px;white-space:nowrap;border-radius:16px;background:{c};color:{e};border-bottom:4px solid {d};{"transform:scale(1.05)" if tipo == "f" else ""}">{s}</div>'
    def carta(w, h, dentro, marca=-1, f=False, elegida=False, flechas=False):
        m = ["", ""][0] if marca < 0 else f'<div style="position:absolute;right:8px;top:8px;width:26px;height:26px;border-radius:50%;background:{("#FF9B85", "#9BE3B0", "#FFC857")[marca]};color:#0F2230;font-size:18px;line-height:26px;text-align:center;display:flex;align-items:center;justify-content:center">{ic("listo", 18, "#0F2230") if marca == 1 else "!" if marca == 0 else "?"}</div>'
        fl = "".join(f'<div style="position:absolute;left:50%;margin-left:-9px;{p}:6px;border:9px solid transparent;border-{q}-color:#0F2230;border-{p}:0"></div>' for p, q in (("top", "bottom"), ("bottom", "top"))) if flechas else ""
        return f'<div class="gt" style="position:relative;width:{w}px;height:{h}px;margin:0 5px;border-radius:18px;padding:14px 10px;display:flex;flex-direction:column;align-items:center;justify-content:center;text-align:center;background:{"#F2F6F7" if f else "#1A3141"};color:{"#0F2230" if f else "#F2F6F7"};{"transform:scale(1.05);--s:#48606E" if f else "--s:#B9CCD8"};{"box-shadow:inset 0 0 0 3px #FFC857" if elegida and not f else ""}">{m}{fl}{dentro}</div>'
    def aro(z, m, tope, f=False, i="unamas"):
        g = z * .11; r = (z - g) / 2; c = 6.2832 * r
        num, un = (str(m), "min") if m < 60 else (str(m // 60) if m % 60 == 0 else f"{m // 60}:{m % 60:02}", "h")
        t = f'<text x="{z/2}" y="{z*.57}" font-size="{z*(.24 if len(num) > 3 else .34)}" text-anchor="middle" fill="currentColor">{num}</text><text x="{z/2}" y="{z*.75}" font-size="{max(13, z*.14)}" text-anchor="middle" fill="currentColor">{un}</text>' if m > 0 else f'<svg x="{z*.29}" y="{z*.29}" width="{z*.42}" height="{z*.42}" viewBox="0 0 24 24"><path d="{ruta(i)}" fill="none" stroke="#B9CCD8" stroke-width="2" stroke-linecap="round"/></svg>'
        p = f'<circle cx="{z/2}" cy="{z/2}" r="{r}" fill="none" stroke="{"#E09B1A" if f else "#FFC857"}" stroke-width="{g}" stroke-linecap="round" stroke-dasharray="{c*min(1, m/tope)} {c}" transform="rotate(-90 {z/2} {z/2})"/>' if m > 0 else ""
        return f'<svg width="{z}" height="{z}" style="margin-bottom:8px;flex:none"><circle cx="{z/2}" cy="{z/2}" r="{r}" fill="none" stroke="{"#CBD8DE" if f else "#2C4A5D"}" stroke-width="{g}"/>{p}{t}</svg>'
    bola = lambda i, z, c: f'<div style="width:{z}px;height:{z}px;border-radius:50%;background:{c};margin-bottom:8px;display:flex;align-items:center;justify-content:center;flex:none">{ic(i, round(z * .56), "#0F2230")}</div>'
    tx = lambda s, z, su=False: f'<div style="font-size:{z}px;line-height:1.3;{"color:var(--s)" if su else ""}">{s}</div>'
    dato = lambda i, s, f: f'<div style="display:flex;align-items:center;margin-top:5px;font-size:16px;line-height:22px">{ic(i, 20, "#0F2230" if f else "#FFC857")}<span style="margin-left:8px">{s}</span></div>'
    V, A, F = "#9BE3B0", "#FFC857", "#FF9B85"
    prf = lambda i, a, b, c, f=False: carta(274, 214, aro(84, a, 60, f) + tx(S[f"perfil_{i}"], 22) + dato("pausa", x("gu_despues", f"{b} h"), f) + dato("dormir", x("gu_duerme", c), f), 1 if f else -1, f)
    est = lambda ok: f'<div style="margin-top:7px;padding:1px 12px;border-radius:11px;font-size:15px;line-height:20px;color:#0F2230;background:{V if ok else "#FF9B9B"}">{S["gu_listo" if ok else "gu_falta"]}</div>'
    prm = lambda i, n, d, ok: carta(206, 212, bola(i, 58, V if ok else A) + tx(S[n], 18) + tx(S[d], 15, True) + est(ok), -1)
    tmp = lambda i, n, m, t, f=False: carta(134, 206, aro(92, m, t, f, i) + tx(S[n], 16), f=f, flechas=f)
    apg = lambda l, c, n, m: carta(134, 206, f'<div style="margin-bottom:8px">{ico(l, c, 46)}</div>' + aro(62, m, 180) + tx(n, 16) + tx(S["gu_al_dia"] if m > 0 else S["sin_limite"], 14, True))
    res = lambda i, n, d, m, c: carta(206, 138, bola(i, 46, c) + tx(S[n], 18) + tx(d, 14, True), m)
    luna = lambda l: f'<div style="position:absolute;left:{l}px;top:5px">{ic("dormir", 16, "#B9CCD8")}</div>'
    barra_dia = (f'<div style="font-size:15px;color:#B9CCD8;padding:12px 0 6px">{S["gu_hoy"]}</div><div style="position:relative;width:850px;height:48px;font-size:15px"><div style="height:26px;border-radius:13px;background:#2C4A5D"></div><div style="position:absolute;top:0;left:283px;width:443px;height:26px;border-radius:13px;background:#FFC857;display:flex;align-items:center;justify-content:center">{ic("tema", 18, "#0F2230")}</div>{luna(133)}{luna(780)}'
                 '<div style="position:absolute;top:28px;left:263px">08:00</div><div style="position:absolute;top:28px;left:706px">20:30</div></div>')
    G = {
        "guia-0": guia(0, "g-baile.png", "".join(carta(206, 176, bola(i, 72, A) + tx(f"{k}. " + S[f"gu_r{k}"], 20) + tx(S[f"gu_t{k}"], 15, True)) for k, i in enumerate(("perfil", "permisos", "unamas", "listo"), 1)), bot(S["gu_empezar"], "f")),
        "guia-1": guia(1, "g-libro.png", prf(1, 20, 3, "20:00") + prf(2, 30, 2, "20:30", True) + prf(3, 60, 1, "22:00"), bot(S["perfil_no"])),
        "guia-2": guia(2, "candado.png", prm("tv", "as_sobre", "gu_p1", 1) + prm("hoy", "as_uso", "gu_p2", 1) + prm("rapida", "as_fondo", "gu_p3", 1) + prm("inicio", "au_titulo", "gu_p4", 1), bot(S["gu_continuar"], "f")).replace(x("gu_d2", "2"), S["gu_dados"]),
        "guia-3": guia(3, "g-pelota.png", tmp("ver", "gu_yt", 30, 60, True) + tmp("pausa", "gu_pausa", 120, 240) + tmp("tv", "gu_tv", 90, 240) + apg("P", "#3E63DD", "Películas", 60) + apg("J", "#30A46C", "Juegos", 30) + apg("D", "#6E56CF", "Dibujos", 0), bot(S["gu_todas"]) + bot(S["gu_continuar"], "p")),
        "guia-4": guia(4, "g-patines.png", '<div style="display:flex">' + res("perfil", "gu_r1", S["perfil_2"], 1, V) + res("permisos", "gu_r2", S["gu_bien"], 1, V) + res("unamas", "gu_r3", "YouTube 30 min · " + pl("con_limite", 2), 1, V) + res("inicio", "au_titulo", S["gu_solo_no"], 2, A) + "</div>" + barra_dia, bot(S["gu_probar"], "f") + bot(S["gu_terminar"]), "flex-direction:column"),
    }
    # Mismas medidas que Quienes.java
    def mezcla(a, b, f): return "#" + "".join(f"{round(int(a[k:k + 2], 16) * (1 - f) + int(b[k:k + 2], 16) * f):02X}" for k in (1, 3, 5))
    def personaje(osita, color, lado, izquierda=False, elegido=False):
        q = CARAS["osita" if osita else "gato"]; hx, hy = q["hombro"]; tono = lambda c: color if c == "A" else mezcla(color, "#000000", .25) if c == "B" else c or "none"
        p = "".join(f'<path d="{d}" fill="{tono(r)}" stroke="{tono(t)}" stroke-width="{g}" opacity="{o}"{f' transform="rotate(-60 {hx} {hy})"' if b else ""}/>' for d, r, t, g, o, b in q["partes"])
        n = f"{osita}{color[1:]}{izquierda}"; fondo = mezcla(color, "#10212E", .48); m = lado * 1.25
        return (f'<svg width="{m}" height="{m}" viewBox="0 0 250 250" stroke-linecap="round" stroke-linejoin="round" style="display:block"><clipPath id="{n}"><path d="M0 0H250V148H223A98 98 0 0 1 27 148H0Z"/></clipPath><circle cx="125" cy="148" r="98" fill="{fondo}" stroke="{"#FFC857" if elegido else mezcla(fondo, "#FFFFFF", .22)}" stroke-width="{7 if elegido else 3}"/>'
                f'<g clip-path="url(#{n})"><g transform="translate(125 264) scale({"-" if izquierda else ""}1.2 1.2) translate(-100 -218)">{p}</g></g></svg>')
    def circulo(i, nombre, elegido, lado=168, color=None):
        d = personaje(i % 2, color or ("#FF6F9F" if i % 2 else "#3E8EDB"), lado, i % 2 == 1, elegido) if i is not None else (
            f'<div style="width:{lado * 1.25}px;height:{lado * 1.25}px;display:flex;align-items:flex-end;justify-content:center"><div style="width:{lado}px;height:{lado}px;border-radius:50%;background:{"#FFC857" if elegido else "#9BB6C6"};display:flex;align-items:center;justify-content:center">{ic("perfil", lado // 2, "#0F2230")}</div></div>')
        return f'<div style="margin:0 8px;text-align:center;{"transform:scale(1.08);color:#FFC857" if elegido else ""}">{d}<div style="font-size:24px;line-height:33px;padding-top:8px">{nombre}</div></div>'
    FECHA = {"es": "Lun, 28 dic 2026", "en": "Mon, Dec 28, 2026", "pt": "Seg, 28 dez 2026"}[S["k_codigo"]]
    cabeza = (f'<style>@font-face{{font-family:N;src:url(data:font/ttf;base64,{NUNITO})}}</style><div style="display:flex;align-items:center;width:852px;height:66px">{logo(36)}<span style="flex:1"></span><div style="text-align:right;position:relative;top:-5px"><div style="font-size:32px;line-height:44px">18:29<span style="font-size:18px">:45</span></div><div style="font-size:14px;line-height:19px;margin-top:-9px;color:#B9CCD8">{FECHA}</div><div style="font-size:13px;line-height:18px;display:flex;align-items:center;justify-content:flex-end;gap:3px">{ic("grados", 16, "#FFC857")}19 °C</div></div></div>')
    esquina = lambda l: '<div style="position:absolute;right:48px;bottom:12px;display:flex">' + "".join(f'<div style="width:52px;height:50px;box-sizing:border-box;margin-left:10px;padding:10px 12px 14px;border-radius:16px;background:#22394A;border-bottom:4px solid #0D171E">{ic(i, 26, "#F2F6F7")}</div>' for i in l) + "</div>"
    def bienvenida():
        dato = lambda a, b: f'<div style="width:196px;box-sizing:border-box;margin:0 4px;padding:7px;border-radius:14px;background:#1A3141;font-size:16px;line-height:22px;text-align:center">{a}<br>{b}</div>'
        una = lambda l, c, n, m, si=False: f'<div style="width:140px;box-sizing:border-box;margin:0 6px;padding:12px 8px 10px;border-radius:18px;background:#1A3141;display:flex;flex-direction:column;align-items:center;{"transform:scale(1.05);box-shadow:inset 0 0 0 4px #FFC857;color:#FFC857" if si else ""}">{ico(l, c, 56)}<div style="font-size:17px;line-height:23px;padding-top:6px">{n}</div><div style="font-size:14px;line-height:19px;color:#B9CCD8">{m}</div></div>'
        P = {"es": ("Dibujos", "Películas", "Música"), "en": ("Cartoons", "Movies", "Music"), "pt": ("Desenhos", "Filmes", "Música")}[S["k_codigo"]]
        return (f'<div style="font-family:N;height:100%;position:relative;background:#14222C;color:#F2F6F7;display:flex;flex-direction:column;align-items:center;justify-content:center">{cabeza}<div style="display:flex;align-items:center">{personaje(0, "#3E8EDB", 132.8)}'
                f'<div style="position:relative;margin-left:8px;width:560px;height:112px;display:flex;align-items:center"><svg style="position:absolute;inset:0" width="560" height="112"><path d="M34,1.5H538.5q20,0 20,20V90.5q0,20 -20,20H34q-20,0 -20,-20V67L1.5,56L14,45V21.5q0,-20 20,-20z" fill="#1D3140" stroke="#3A5568" stroke-width="3"/></svg><div style="position:relative;padding-left:36px;font-size:26px;line-height:35px">{x("ni_hola", NINOS[0])}<br>{x("ni_tienes", dur(60))}</div></div></div>'
                f'<div style="display:flex;margin-top:6px">{dato(S["ni_queda"], "1 h")}{dato(S["ni_visto"], "1 h")}{dato(S["ni_duerme"], "20:30")}</div><div style="display:flex;padding:12px 14px 10px">{una("Y", "#E5484D", "YouTube", "30 min", True)}{una("D", "#6E56CF", P[0], "1 h")}{una("P", "#3E63DD", P[1], "1 h")}{una("M", "#F76B15", P[2], "1 h")}</div>'
                f'<div style="font-size:16px;color:#B9CCD8">{S["in_ayuda"]}</div>{esquina(["perfil", "ajustes"])}</div>')
    RAYA = '<i style="width:1px;height:11px;margin:0 10px;background:#2C4A5D"></i>'
    pastilla = lambda i, s: f'<div style="display:flex;align-items:center;gap:7px;height:28px;margin:0 4px;padding:0 14px 0 12px;border-radius:14px;background:#1A3141;font-size:15px">{ic(i, 17, "#FFC857")}{s}</div>'
    def candado():
        return (f'<div style="font-family:N;height:100%;position:relative;background:#14222C;color:#F2F6F7;display:flex;flex-direction:column;align-items:center;justify-content:center">{cabeza}<div style="width:176px;height:176px;box-sizing:border-box;padding:38px;border-radius:50%;background:#FF9B85">{ic("candado", 100, "#0F2230")}</div>'
                f'<div style="font-size:34px;line-height:46px;padding-top:12px;color:#FFC857">{x("ca_titulo_n", NINOS[0])}</div><div style="font-size:54px;line-height:74px">0:14:32</div><div style="font-size:20px;line-height:27px;padding-top:2px">{S["ca_solo"]}</div><div style="font-size:15px;line-height:20px;padding-top:18px;color:#B9CCD8">{S["ca_ayuda"]}</div></div>')
    def proteccion():
        t = lambda i, c, a, b, barra="": f'<div style="width:196px;box-sizing:border-box;margin:0 5px;padding:14px 12px 12px;border-radius:18px;background:#1A3141;display:flex;flex-direction:column;align-items:center;text-align:center"><div style="width:58px;height:58px;box-sizing:border-box;padding:14px;border-radius:50%;background:{c}">{ic(i, 30, "#0F2230")}</div><div style="font-size:23px;line-height:31px;padding-top:6px">{a}</div>{barra}<div style="font-size:15px;line-height:20px;color:#B9CCD8">{b}</div></div>'
        b = '<div style="align-self:stretch;height:10px;margin:4px 0;border-radius:5px;background:#2C4A5D"><div style="width:62%;height:10px;border-radius:5px;background:#FFC857"></div></div>'
        return (f'<div style="font-family:N;height:100%;position:relative;background:#14222C;color:#F2F6F7;display:flex;flex-direction:column;align-items:center;justify-content:center">{cabeza}<div style="display:flex;align-items:center">{personaje(0, "#3E8EDB", 104)}'
                f'<div style="position:relative;margin-left:8px;width:620px;height:104px;display:flex;align-items:center"><svg style="position:absolute;inset:0" width="620" height="104"><path d="M34,1.5H598.5q20,0 20,20V82.5q0,20 -20,20H34q-20,0 -20,-20V63L1.5,52L14,41V21.5q0,-20 20,-20z" fill="#1D3140" stroke="#3A5568" stroke-width="3"/></svg><div style="position:relative;padding-left:36px;font-size:22px;line-height:30px">{S["pr_titulo"]}<br>{S["pr_d"]}</div></div></div>'
                f'<div style="display:flex;margin-top:10px">{t("hoy", "#FFC857", "1 h 15 min", S["pr_tiempo"], b)}{t("youtube", "#FF9B85", "30 min", x("pr_youtube", "2 h"))}{t("dormir", "#B9A7F5", "20:30", S["pr_dormir"])}{t("apps", "#9BE3B0", x("ap_valor", "5", "12"), S["pr_apps"])}</div>'
                f'<div style="font-size:17px;color:#B9CCD8;padding:12px 0 14px">{S["pr_volver"]}</div></div>')
    def ingreso(circulos): return f'<div style="font-family:N;height:100%;position:relative;background:#14222C;color:#F2F6F7;display:flex;flex-direction:column;align-items:center;justify-content:center">{cabeza}<div style="font-size:34px;line-height:46px;color:#FFC857;padding:8px 0 0">{S["in_quien"]}</div><div style="display:flex">{circulos}</div><div style="font-size:17px;color:#B9CCD8;padding:12px 0 14px">{S["in_ayuda"]}</div>{esquina(["ajustes"])}<div style="position:absolute;left:54px;bottom:20px;padding:6px 14px;border-radius:14px;background:#9BE3B0;color:#0F2230;font-size:15px;line-height:20px;display:flex;align-items:center;gap:7px">{ic("candado", 18, "#0F2230")}{S["activa"]}</div><div style="position:absolute;left:225px;right:225px;bottom:10px;display:flex;flex-direction:column;align-items:center"><div style="display:flex;margin-bottom:5px">{pastilla("hoy", x("in_hoy_de", "45 min", "2 h"))}{pastilla("dormir", x("in_duerme", "20:30"))}</div><div style="display:flex;align-items:center;font-size:13px;line-height:18px;color:#B9CCD8">{RAYA.join(("TV Sala", "192.168.1.40", x("in_activo", "3 h 12 min"), "TV Timer " + VERSION))}</div></div></div>'
    NINOS = {"es": ("Mateo", "Lucía"), "en": ("Leo", "Emma"), "pt": ("Davi", "Lara")}[S["k_codigo"]]
    sigue = (f'<style>@font-face{{font-family:N;src:url(data:font/ttf;base64,{NUNITO})}}</style><div style="font-family:N;height:100%;background:linear-gradient(#8FD3F4,#A8C8F8 55%,#5FC27E 55%,#3E8E5E)"><div style="position:absolute;top:32px;left:0;right:0;display:flex;justify-content:center"><div style="display:flex;align-items:center;background:#FFC857;color:#0F2230;border-bottom:4px solid #D99A2B;border-radius:16px;padding:16px 30px 16px 22px">'
             f'<svg width="54" height="54"><circle cx="27" cy="27" r="22" fill="none" stroke="#E0A93C" stroke-width="7"/><circle cx="27" cy="27" r="22" fill="none" stroke="#0F2230" stroke-width="7" stroke-linecap="round" stroke-dasharray="104 200" transform="rotate(-90 27 27)"/></svg><div style="padding-left:18px"><div style="font-size:26px">{S["in_sigue"]}</div><div style="font-size:18px">{x("in_sigue_d", 45)}</div></div></div></div></div>')
    tarjeta = lambda d, n, f=False: f'<div style="font-family:inherit;width:120px;margin-right:8px;border-radius:14px;padding:6px 0 8px;display:flex;flex-direction:column;align-items:center;font-size:16px;background:{"#F2F6F7;color:#0F2230" if f else "#1A3141"}">{d}<div style="padding-top:4px">{n}</div></div>'
    hijos_tv = '<div style="display:flex;margin:0 0 10px">' + tarjeta(personaje(0, "#3E8EDB", 73.6), NINOS[0]) + tarjeta(personaje(1, "#FF6F9F", 73.6, True), NINOS[1], True) + tarjeta('<div style="height:92px;font-size:54px;line-height:92px;color:#FFC857">+</div>', S["in_agregar"]) + "</div>"
    sec = lambda s: f'<div class="s">{s}</div>'
    return {**G,
        "ingreso": ingreso(circulo(0, S["in_nino"], True) + circulo(None, S["in_padre"], False)),
        "ingreso-hijos": ingreso(circulo(0, NINOS[0], False) + circulo(1, NINOS[1], True) + circulo(None, S["in_padre"], False)),
        "proteccion": proteccion(),
        "candado": candado(),
        "ingreso-sigue": sigue,
        "ingreso-ajustes": paneles(S["in_titulo"], S["in_nota"], tit(S["pe_encender"], 0) + fila(S["in_preguntar"], on, S["in_preguntar_sub"], on=True) + tit(S["in_hijos"]) + hijos_tv + fila(S["in_modo"], on, S["in_modo_sub"], on=True) + tit(S["in_padre"]) + fila(S["in_dura"], "3 h")),
        "actualizaciones": paneles(S["up_titulo"], x("ac_version", VERSION) + "\n\n" + S["up_d"], tit(S["up_canal"], 0) + fila(S["up_oficial"], "✓", S["up_oficial_d"], f=True) + fila(S["up_desarrollo"], "", S["up_desarrollo_d"])
                                   + tit(S["up_buscar_t"]) + fila(S["up_buscar"], S["up_al_dia"]) + fila(S["up_avisar"], on, S["up_avisar_d"], on=True)),
        "bienvenida": bienvenida(),
        "permitidas": paneles(S["ap_titulo"], S["ap_nota"], '<div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-bottom:10px">' + fila(S["ap_todas"], "", S["ap_todas_sub"]) + fila(S["ap_ninguna"], "", S["ap_ninguna_sub"]) + "</div>" + '<div style="display:grid;grid-template-columns:repeat(4,1fr);gap:10px">' + "".join(tarj(l, c, n, S["ap_si" if si else "ap_no"], None, f, not si) for l, c, n, si, f in (("Y", "#E5484D", "YouTube", 1, 0), ("D", "#6E56CF", {"es": "Dibujos", "en": "Cartoons", "pt": "Desenhos"}[S["k_codigo"]], 1, 1), ("P", "#3E63DD", {"es": "Películas", "en": "Movies", "pt": "Filmes"}[S["k_codigo"]], 1, 0), ("T", "#AB4ABA", {"es": "Tienda", "en": "Store", "pt": "Loja"}[S["k_codigo"]], 0, 0), ("J", "#30A46C", {"es": "Juegos", "en": "Games", "pt": "Jogos"}[S["k_codigo"]], 0, 0), ("M", "#F76B15", {"es": "Música", "en": "Music", "pt": "Música"}[S["k_codigo"]], 1, 0))) + "</div>"),
        "ingreso-hijo": paneles(NINOS[1], S["in_editar_d"], sec(S["in_nombre"]) + f'<div style="border:2px solid #3A5568;background:#1B3242;border-radius:12px;padding:12px 20px;font-size:17px;margin-bottom:10px">{NINOS[1]}</div>' + sec(S["in_quien_es"])
                                + '<div style="display:flex;margin:0 0 10px">' + tarjeta(personaje(0, "#FF6F9F", 73.6), S["in_es_nino"]) + tarjeta(personaje(1, "#FF6F9F", 73.6), S["in_es_nina"]).replace("border-radius:14px", "border-radius:14px;box-shadow:inset 0 0 0 3px #FFC857") + "</div>" + sec(S["in_mono"])
                                + '<div style="display:flex;margin-bottom:12px">' + "".join(f'<div style="width:44px;height:44px;box-sizing:border-box;border-radius:50%;margin-right:10px;background:{c};{"border:4px solid #F2F6F7;" if n == 6 else ""}display:flex;align-items:center;justify-content:center;font-size:20px">{"✓" if n == 6 else ""}</div>' for n, c in enumerate(("#3E8EDB", "#35B6C8", "#3FB573", "#F2C230", "#F08A3C", "#E5484D", "#FF6F9F", "#9B6BE0"))) + "</div>" + fila(S["guardar"]),
                                f'<div style="margin-top:20px">{personaje(1, "#FF6F9F", 152)}</div>'),
        "permisos-tcl": paneles(S["permisos_pin"], S["d_permisos"], fila(S["au_titulo"], off, S["au_listo_tcl"], on=False) + fila(S["as_titulo"], "", S["as_menu_sub"], True) + fila(S["p_sobre_ob"], on, on=True) + fila(S["p_uso_ob"], on, on=True) + fila(S["cambiar_pin"])),
        "acerca": paneles(S["ac_titulo"], S["lema"] + "\n\n" + x("ac_version", "3.47.8"), f'<style>@font-face{{font-family:N;src:url(data:font/ttf;base64,{NUNITO})}}</style><div style="display:flex;align-items:center;background:#1A3141;border-radius:14px;padding:14px 20px;margin-bottom:14px"><div style="font-size:40px;color:#E5484D;padding:0 18px 4px 0">♥</div><div style="font:21px/1.4 N">{S["ac_nota"]}</div></div>'
                          + tit(S["sb_app"], 0) + fila(S["ac_novedades"], "3.47.8", f=True) + fila(S["dv_titulo"], "TCL Smart TV Pro") + fila(S["rg_titulo"]) + tit(S["sb_creditos"]) + fila(S["ac_dev"], S["ac_autor"]) + fila(S["ac_tec"]) + fila(S["ac_lic"], "GPL-3.0"), f'<img style="width:112px;margin-top:24px" src="data:image/png;base64,{LOGO}">'),
        "web": paneles(S["w_titulo"], S["w_nota"], '<div style="align-self:stretch;height:484px;overflow:hidden">' + tit(S["sb_acceso"], 0) + fila(S["w_activar"], on, S["w_activar_sub"], True, on=True) + fila(S["w_codigo"], "", S["w_codigo_sub"]) + fila(S["us_titulo"], "admin", S["us_sub"]) + fila(S["ol_titulo"], "", S["ol_sub"]) + fila(S["w_cerrar"], "2", S["w_cerrar_sub"]) + tit(S["sb_tv"]) + fila(S["nt_titulo"], IDEA, x("nt_sub", fija)) + tit(S["sb_vista"]) + fila(S["v_titulo"], on, S["v_sub"], on=True) + "</div>",
                      f'<div style="margin-top:10px">{QR_WEB}</div><div style="font-size:15px;font-weight:500;margin-top:8px">{fija}</div><div class="g" style="font-size:15px">192.168.1.50:9994</div><div style="font-size:17px;color:#FFC857">{x("w_el_codigo", "K7M2PXQ4")}</div>'),
        "registro": paneles(S["rg_titulo"], S["rg_d"], '<div style="align-self:stretch;height:484px;overflow:hidden">' + fila(S["rg_tv"], "", S["rg_tv_sub"], True) + fila(S["rg_borrar"])
                            + "".join(f'<div style="font:13px/17px \'DejaVu Sans Mono\',monospace;padding:3px 4px;{"color:#FF9B85" if " ! " in l else ""}">{l}</div>' for l in REGISTRO) + "</div>",
                            f'<div style="font-size:15px;padding:12px 0 8px">{S["rg_celular"]}</div>{QR}<div class="g" style="font-size:15px;margin-top:6px">192.168.1.50:8090/4839</div>'),
        "novedades": paneles(S["ac_novedades"], S["ac_todas"], '<div style="align-self:stretch;height:484px;overflow:hidden">' + "".join(f'<div class="s" style="margin:{12 if i else 0}px 0 6px 4px">TV Timer {a}</div><div style="font-size:17px;padding:6px 4px 10px">{b}</div>' for i, (a, b) in enumerate(e.text.split("|") for e in raiz.find("string-array[@name='ac_cambios']"))) + "</div>"),
        "asistente-1": ayud("✗–✗✗✗–", S["as_ve_dep"], extra=False),
        "asistente": ayud("✓✓✓✓✓✓", S["as_ok"] + "\n" + x("adb_cambio", "AUTO_START ignore", "AUTO_START allow, ASSOC_START allow"), 2, conf=True),
        "asistente-3": ayud("✓–✓✓✓✓", S["as_prueba_si"]),
        "n-reposo": tenue,
        "apps": paneles(S["limites_app"], S["d_apps"], cuad, med(S["s_con"], 4) + med(S["usado_hoy"], dur(65))),
        "tema": paneles(S["tema"], S["d_tema"].replace("\\n", "\n"), '<div style="align-self:stretch;height:484px;overflow:hidden">' + tit(S["sb_colores"], 0) + fila(S["tema_hora"], "✓", f=True) + fila(S["tema_claro"]) + fila(S["tema_oscuro"]) + fila(S["claro_desde"], "06:00") + fila(S["oscuro_desde"], "18:00") + tit(S["color_tv"]) + "".join(fila(S["color_" + c], "✓" if c == "azul" else "").replace('<div class="f">', f'<div class="f"><img style="width:48px;margin-right:16px;border-radius:22%" src="data:image/svg+xml;base64,{ICONOS[c]}">', 1).replace(".f>div", ".f>div") for c in COLORES) + "</div>"),
        "acceso": paneles(S["acceso"], S["d_acceso"], fila(S["acc_pin"], "", S["acc_pin_d"]) + fila(S["acc_mixto"], "✓", S["acc_mixto_d"], True) + fila(S["acc_op"], "", S["acc_op_d"]) + f'<div class="s">{S["dificultad"]}</div>' + fila(S["dif_1"], "✓", "7x − 12 = 4x + 72") + fila(S["dif_0"], "", "7 × 8 = ?") + f'<div class="g" style="font-size:16px;padding:6px 4px">{S["nota_op"]}</div>'),
        "pin": paneles(S["pin_ingresa"], S["d_pin"], entrada, vistazo + f'<div style="position:absolute;left:48px;width:254px;bottom:28px;box-sizing:border-box;display:flex;align-items:center;padding:10px 12px 10px 10px;border-radius:18px;background:#1A3141">{_qr("http://192.168.1.50:9994", 104)}<div style="margin-left:14px;font-size:14px;line-height:18px"><div class="g">{S["pi_celular"]}</div><div style="font-size:15px;font-weight:500">tv-sala.local:9994</div><div class="g">192.168.1.50:9994</div></div></div>', False),
        "menu": paneles("TV Timer", S["d_menu"], "<div>" + "".join(f'<div class="q">{S[g]}</div><div class="c">{"".join(l)}</div>' for g, l in (
            ("g_ahora", (ficha("hoy", S["f_hoy"], "1 h 5 min", True), ficha("unamas", S["una_mas_t"]), ficha("bloquear", S["f_bloquear"]))),
            ("g_tiempos", (ficha("tv", S["f_tv"], dur(120)), ficha("youtube", "YouTube", "30 / 120 min"), ficha("apps", S["f_apps"], pl("con_limite", 3)),
                           ficha("dormir", S["f_dormir"], x("h_hoy", "20:30")), ficha("shorts", "Shorts", off), ficha("rapida", S["rapida"]))),
            ("g_ninos", (ficha("perfil", S["in_titulo"], "Mateo, Lucía"), ficha("permisos", S["f_permisos"], S["listo"]), ficha("web", S["w_titulo"], on))),
            ("g_tv", (ficha("tema", S["tema"], S["tema_hora"]), ficha("idioma", S["idioma"], S["f_auto"]), ficha("ayuda", S["ac_titulo"], VERSION))))) + "</div>", lado, False),
        "rapida": paneles(S["rapida"], S["d_rapida"], tit(S["sb_perfiles"], 0) + perfil(1, 20, 180, "20:00", "21:00") + perfil(2, 30, 120, "20:30", "22:00", True) + perfil(3, 60, 60, "22:00", "23:00") + tit(S["sb_otras"]) + fila(S["gu_repetir"], "", S["gu_repetir_sub"]) + fila(S["perfil_no"])),
        "youtube": paneles(S["yt_sesion"], S["ciclo_nota"] + "\n\n" + S["d_ajuste"], tit(S["sb_limite"], 0) + fila(S["yt_sesion"], on, on=True) + fila(S["sesion"], dur(30), f=True, ajuste=True) + fila(S["descanso"], dur(120)) + tit(S["sb_probar"]) + fila(S["probar"]) + fila(S["sesion_cero"])),
        "limites": paneles("YouTube", S["nota_app"] + "\n\n" + S["d_ajuste"], fila(S["lun_vie"], dur(60), f=True, ajuste=True) + fila(S["sab_dom"], dur(90)) + fila(S["horario"], S["horario_2"])),
        "dormir": paneles(S["hora_dormir"], S["d_dormir"] + "\n\n" + S["d_ajuste"], f'<div class="s" style="margin-top:0">{S["noche_lun_jue"]}</div>' + fila(S["se_apaga"], "20:30", f=True, ajuste=True) + fila(S["abre"], "07:00")
                          + f'<div class="s">{S["noche_vie"]}</div>' + fila(S["se_apaga"], "22:00") + fila(S["abre"], "08:00")),
        "hoy": paneles(S["hoy"], S["d_hoy"] + "\n" + x("reinicia", "04:00"), uso("TV", 65, 55, f=True) + uso("Netflix", 45, 15, 1) + uso("YouTube", 20, 40, 2)),
        "permisos": paneles(S["permisos_pin"], S["d_permisos"], f'<div class="s" style="margin-top:0">{S["pe_permisos"]}</div>' + fila(S["au_titulo"], on, S["au_libre"], True, on=True) + fila(S["as_titulo"], "", S["as_menu_sub"]) + fila(S["p_sobre_ob"], on, on=True) + fila(S["p_uso_ob"], on, on=True) + f'<div class="s">{S["pe_codigo"]}</div>' + fila(S["acceso"], S["acc_pin"]) + fila(S["cambiar_pin"]))}


NOMBRES = {"es": ("Sala", "Dormitorio", "Cuarto de niños", "Cocina"), "en": ("Living room", "Bedroom", "Kids' room", "Kitchen"), "pt-BR": ("Sala", "Quarto", "Quarto das crianças", "Cozinha")}
LEMAS = {"es": "es", "en": "en", "pt-BR": "pt"}  # el idioma del logo con lema


PAREJA = base64.b64encode((SALIDA / "pareja.png").read_bytes()).decode()  # la crea animaciones/icono.py


def banner(lema):
    """La portada del manual de marca: el logo con lema a la izquierda y los personajes a la derecha, cada uno en su zona."""
    return f"""<div style="height:100%;display:flex;align-items:center;padding:0 72px">
<div style="flex:1">{logo(178, lema)}</div>
<div style="width:470px;height:420px;margin-right:-72px;background:radial-gradient(circle at 50% 56%,#3A7EC9 190px,#2C6CB5 191px);display:flex;align-items:flex-end;justify-content:center"><img style="height:400px" src="data:image/png;base64,{PAREJA}"></div></div>"""


def de_tienda(lema, w, h):
    """Los gráficos que pide Google Play: el mismo banner, en otras medidas."""
    alto, html = int(min(h * .84, w * .36)), banner(lema)
    for a, b in (("padding:0 72px", "padding:0 56px"), ("-72px", "-56px"), ('<div style="flex:1">', f'<div style="flex:1;zoom:{w / 1200:.2f}">'),
                 ("width:470px", f"width:{int(w * .37)}px"), ("height:420px", f"height:{h}px"), ("height:400px", f"height:{alto}px"), ("50% 56%", f"50% {100 - 50 * alto / h:.0f}%"),
                 ("190px", f"{alto * .5:.0f}px"), ("191px", f"{alto * .5 + 1:.0f}px")):
        assert a in html, a
        html = html.replace(a, b)
    return html


def aclarar(h):
    """Mismos colores que Ui.tema(true)."""
    for a, b in ((".l{width:330px;flex:none;background:#0F2230", ".l{width:330px;flex:none;background:#E6EEF4"), ("body{", "body{/*claro*/"), ("background:#14222C;color:#F2F6F7", "background:#F2F6F7;color:#14222C"),
                 (".foco{background:#F2F6F7!important;color:#0F2230", ".foco{background:#2C6CB5!important;color:#fff"), (".foco small{color:#48606E", ".foco small{color:#D6E6F7"), (".foco span:not(.si){color:#0F2230", ".foco span:not(.si){color:#fff"),
                 ("#1A3141", "#FFFFFF"), ("#2C4A5D", "#C9D8E4"), ("#B9CCD8", "#465B69"), ("#48606E", "#D6E6F7"), ("#FF9B85", "#B3261E"), ("color:#FFC857", "color:#2C6CB5"), ("stroke:#FFC857", "stroke:#2C6CB5"), ("background:#1B3242;color:#fff", "background:#fff;color:#14222C"), ("#3A5568", "#9DB4C6")):
        h = h.replace(a, b)
    return h.replace(".k.foco svg{stroke:#0F2230}", ".k.foco svg{stroke:#fff}")


def cuatro(menus):
    """El menú en los cuatro colores, para los README."""
    return '<div style="width:1920px;height:1080px;display:grid;grid-template-columns:960px 960px;transform:scale(.5);transform-origin:0 0">' + "".join(f'<iframe style="width:960px;height:540px;border:0" srcdoc="{escape(m)}"></iframe>' for m in menus) + "</div>"


with sync_playwright() as p:
    n = p.chromium.launch()
    for nombre, html, w, h, e in [(f"{i}/{k}", v, 960, 540, 1.5) for i, c in (("es", "values-es"), ("en", "values"), ("pt-BR", "values-pt")) for k, v in pantallas(c).items()] + [(f"{i}/{k}-claro", v, 960, 540, 1.5) for i, c in (("es", "values-es"), ("en", "values"), ("pt-BR", "values-pt")) for k, v in pantallas(c).items() if k in ("menu", "apps", "tema")] + [(f"{i}/colores", cuatro([de_color(BASE % (960, 540) + pantallas(c)["menu"].replace("TV Sala", q), k) for k, q in zip(COLORES, NOMBRES[i])]), 960, 540, 2) for i, c in (("es", "values-es"), ("en", "values"), ("pt-BR", "values-pt"))] + [(f"banner-{k}", banner(v), 1280, 420, 1.5) for k, v in LEMAS.items()] + [*[(f"../../tienda/google/ficha/{k}/{n}", de_tienda(v, w, h), w, h, 1) for k, v in LEMAS.items() for n, w, h in (("grafico-1024x500", 1024, 500), ("banner-tv-1280x720", 1280, 720))], ("social", f'<div style="height:100%;display:flex;align-items:center;justify-content:center">{logo(230, "es")}</div>', 1280, 640, 1)]:
        if len(sys.argv) > 1 and not nombre.startswith(sys.argv[1]): continue
        g = n.new_page(viewport={"width": w, "height": h}, device_scale_factor=e)
        g.set_content('<meta charset="utf-8">' + (aclarar if nombre.endswith("-claro") else str)(BASE % (w, h) + html))
        g.evaluate("document.fonts.ready")
        (SALIDA / nombre).parent.mkdir(parents=True, exist_ok=True)
        g.screenshot(path=str(SALIDA / f"{nombre}.png"))
        g.close()
    n.close()
