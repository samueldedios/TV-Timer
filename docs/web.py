"""Capturas del control web para los README, con el servidor de la app y un TV simulado (test/web/Demo.java).
Antes: ./compilar.sh. Necesita: poppler-utils; pip install playwright pillow; playwright install chromium"""
import pathlib, shutil, subprocess, tempfile
from PIL import Image, ImageDraw
from playwright.sync_api import sync_playwright

RAIZ = pathlib.Path(__file__).resolve().parents[1]
SALIDA, CP = RAIZ / "docs/img", "build/web:/usr/share/java/json-android.jar"


def juntar(rutas, destino, margen=36):
    fotos = [Image.open(r).convert("RGB") for r in rutas]
    lienzo = Image.new("RGB", (sum(f.width for f in fotos) + margen * (len(fotos) + 1), fotos[0].height + 2 * margen), "#C9D8E4")
    x = margen
    for f in fotos:
        m = Image.new("L", (f.width * 2, f.height * 2)); ImageDraw.Draw(m).rounded_rectangle((0, 0, m.width - 1, m.height - 1), 56, 255)
        lienzo.paste(f, (x, margen), m.resize(f.size, Image.LANCZOS)); x += f.width + margen
    lienzo.save(destino)


for idioma, sufijo in (("es-PE", "es"), ("en-US", "en"), ("pt-BR", "pt-BR")):
    dir_ = pathlib.Path(tempfile.mkdtemp())
    demo = subprocess.Popen(["java", "-Djava.awt.headless=true", "-cp", CP, "io.github.samueldedios.tvtimer.Demo", str(dir_ / "h"), "0", "lleno", "fijo"],
                            stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.DEVNULL, text=True, cwd=RAIZ)
    puerto, codigo = demo.stdout.readline().split()
    url = f"http://127.0.0.1:{puerto}/"

    def manda(x):
        demo.stdin.write(x + "\n"); demo.stdin.flush(); demo.stdout.readline()

    with sync_playwright() as p:
        n = p.chromium.launch()
        c = n.new_context(viewport={"width": 390, "height": 820}, device_scale_factor=1.25, locale=idioma, color_scheme="light")
        g = c.new_page()
        g.goto(url + "#" + codigo)
        g.wait_for_selector("form")
        for i in g.locator("input[type=password]").all(): i.fill("clave-de-ejemplo")
        g.locator("button[type=submit]").click(); g.wait_for_selector(".tele"); g.wait_for_timeout(500)
        g.locator(".vidrio .boton").click(); g.wait_for_selector(".directo"); g.wait_for_timeout(4500)
        g.screenshot(path=dir_ / "1.png")
        manda("ciclo"); g.reload(); g.wait_for_selector(".tele"); g.wait_for_timeout(400); g.screenshot(path=dir_ / "2.png"); manda("libre")
        for i, k in ((3, "historial"), (4, "configuracion")):
            g.locator(f"nav button[data-k={k}]").click(); g.wait_for_timeout(700)
            if k == "historial": g.locator(".malla .con:not([aria-pressed=true])").last.click(); g.wait_for_timeout(700)
            g.screenshot(path=dir_ / f"{i}.png")
        juntar([dir_ / f"{i}.png" for i in (1, 2, 3, 4)], SALIDA / sufijo / "web-celular.png")
        r = c.new_page(); r.goto(url + "#tv"); r.wait_for_selector(".poderes"); r.wait_for_timeout(2500); r.evaluate("scrollTo(0, 0)"); r.screenshot(path=dir_ / "r1.png")
        r.goto(url + "#tv/control"); r.reload(); r.wait_for_selector(".remoto"); r.wait_for_timeout(2500); r.screenshot(path=dir_ / "r2.png"); r.close()
        juntar([dir_ / "r1.png", dir_ / "r2.png"], SALIDA / sufijo / "web-control.png")
        h = c.new_page(); h.goto(url + "#configuracion/ninos"); h.wait_for_selector(".hijos"); h.wait_for_timeout(500)
        h.evaluate("scrollTo(0, document.querySelector('.hijos').closest('section').getBoundingClientRect().top + scrollY - 80)"); h.wait_for_timeout(300); h.screenshot(path=dir_ / "h1.png")
        h.locator(".hijo").nth(1).click(); h.wait_for_timeout(400); h.screenshot(path=dir_ / "h2.png")
        h.goto(url + "#configuracion/apps"); h.reload(); h.wait_for_selector(".permiso"); h.locator(".permiso input").nth(0).click(); h.wait_for_timeout(600); h.screenshot(path=dir_ / "p1.png")
        h.goto(url + "#configuracion/copia"); h.reload(); h.wait_for_selector(".detalle a.fuerte"); h.wait_for_timeout(400); h.screenshot(path=dir_ / "p2.png")
        h.evaluate("pedir('orden', {que: 'permitirTodas'})"); h.close()
        juntar([dir_ / "p1.png", dir_ / "p2.png"], SALIDA / sufijo / "web-apps.png")
        juntar([dir_ / "h1.png", dir_ / "h2.png"], SALIDA / sufijo / "web-hijos.png")
        q = n.new_context(viewport={"width": 1280, "height": 800}, locale=idioma, color_scheme="dark", storage_state=c.storage_state()).new_page()
        q.goto(url + "#estadisticas"); q.wait_for_selector(".elige"); q.locator(".elige button").nth(1).click(); q.wait_for_timeout(600)
        q.locator("nav button[data-k=informe]").click(); q.wait_for_selector(".informe a.fuerte")
        with q.expect_download() as baja: q.locator(".informe a.fuerte").click()
        q.locator("nav button[data-k=estadisticas]").click(); q.wait_for_selector(".grafico"); q.wait_for_timeout(4500)
        baja.value.save_as(dir_ / "i.pdf")
        subprocess.run(["pdftoppm", "-r", "60", "-l", "3", "-png", dir_ / "i.pdf", dir_ / "i"], check=True)
        juntar(sorted(dir_.glob("i-*.png")), SALIDA / sufijo / "informe.png", 20)
        q.locator(".grafico g[tabindex]").nth(20).hover(); q.screenshot(path=SALIDA / sufijo / "web-pc.png")
        n.close()
    demo.kill(); shutil.rmtree(dir_)
