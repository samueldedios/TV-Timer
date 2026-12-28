"""Genera los botones y los iconos del README como SVG (pip install fonttools).

El texto va convertido en trazos con la letra de la app: GitHub no carga fuentes dentro de un SVG.
Los iconos salen de res/drawable. Uso: python3 docs/botones.py
"""

import pathlib
import re

from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen
from fontTools.ttLib import TTFont

R = pathlib.Path(__file__).resolve().parent.parent
IMG = R / "docs/img"
LETRA = TTFont(R / "assets/nunito.ttf")
EM = LETRA["head"].unitsPerEm

AZUL, NOCHE, LUZ, CLARO, VERDE = "#1F5FA8", "#14222C", "#FFC857", "#F2F7FB", "#2E7D5B"

TEXTOS = {
    "es": {
        "descargar": ("Descargar para el TV", "Edición directa, sin PC"),
        "completa": ("Edición completa", "Con PC y adb"),
        "instalar": ("Cómo instalar", "Guía paso a paso"),
        "web": ("Control web", "Desde el celular o la PC"),
        "servidor": ("Servidor local: TV Timer Server", "Panel propio para ver todos tus TV"),
    },
    "en": {
        "descargar": ("Download for the TV", "Direct edition, no PC"),
        "completa": ("Full edition", "With a PC and adb"),
        "instalar": ("How to install", "Step by step guide"),
        "web": ("Web control", "From a phone or PC"),
        "servidor": ("Local server: TV Timer Server", "Your own panel to see all your TVs"),
    },
    "pt-BR": {
        "descargar": ("Baixar para a TV", "Edição direta, sem PC"),
        "completa": ("Edição completa", "Com PC e adb"),
        "instalar": ("Como instalar", "Guia passo a passo"),
        "web": ("Controle web", "Pelo celular ou PC"),
        "servidor": ("Servidor local: TV Timer Server", "Painel próprio para ver todas as suas TVs"),
    },
}

# Fondo, texto, y trazo del icono en una caja de 24.
ESTILO = {
    "descargar": (LUZ, NOCHE, "M12,3v12M7,11l5,5 5,-5M4,21h16"),
    "completa": (AZUL, "#FFFFFF", "M4,5h16v11H4zM2,20h20"),
    "instalar": (NOCHE, "#FFFFFF", "M5,4h11l3,3v13H5zM9,11h6M9,15h6"),
    "web": (NOCHE, "#FFFFFF", None),
    "servidor": (VERDE, "#FFFFFF", "M4,4h16v7H4zM4,13h16v7H4zM8,7.5h0.01M8,16.5h0.01"),
}


def texto(s, x, y, cuerpo):
    """Trazos de un texto con la línea base en y. Devuelve (trazos, ancho)."""
    dibujos, mapa, k, r = LETRA.getGlyphSet(), LETRA.getBestCmap(), cuerpo / EM, []
    ini = x
    for c in s:
        g = dibujos[mapa[ord(c)]]
        p = SVGPathPen(dibujos, ntos=lambda v: f"{v:.2f}".rstrip("0").rstrip("."))
        g.draw(TransformPen(p, (k, 0, 0, -k, x, y)))
        r.append(p.getCommands())
        x += g.width * k
    return "".join(r), x - ini


def trazo(nombre):
    s = (R / f"res/drawable/i_{nombre}.xml").read_text()
    return " ".join(re.findall(r'pathData="([^"]+)"', s))


def boton(clave, titulo, nota):
    fondo, tinta, icono = ESTILO[clave]
    t, a = texto(titulo, 58, 28, 19)
    n, b = texto(nota, 58, 47, 13)
    w = round(58 + max(a, b) + 24)
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="64" viewBox="0 0 {w} 64" role="img" aria-label="{titulo}. {nota}">
<rect x=".75" y=".75" width="{w - 1.5}" height="62.5" rx="14" fill="{fondo}" stroke="#7F93A3" stroke-opacity=".45" stroke-width="1.5"/>
<path transform="translate(20 20)" d="{icono or trazo("web")}" fill="none" stroke="{tinta}" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/>
<path d="{t}" fill="{tinta}"/>
<path d="{n}" fill="{tinta}" fill-opacity=".82"/>
</svg>
'''


def icono(nombre):
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 48 48" aria-hidden="true">
<rect width="48" height="48" rx="14" fill="{AZUL}"/>
<path transform="translate(12 12)" d="{trazo(nombre)}" fill="none" stroke="{CLARO}" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
</svg>
'''


if __name__ == "__main__":
    for idioma, botones in TEXTOS.items():
        for clave, (titulo, nota) in botones.items():
            (IMG / idioma / f"boton-{clave}.svg").write_text(boton(clave, titulo, nota))
    (IMG / "iconos").mkdir(exist_ok=True)
    for n in ("youtube", "apps", "dormir", "web", "hoy", "permisos"):
        (IMG / "iconos" / f"{n}.svg").write_text(icono(n))
