"""La página del control web en un navegador real, con un TV simulado: cada ajuste llega al TV y nada se sale de la pantalla.
Antes: ./compilar.sh. Necesita: pip install playwright; playwright install chromium"""
import json, pathlib, re, shutil, subprocess, sys, tempfile
from playwright.sync_api import sync_playwright

RAIZ, CP = pathlib.Path(__file__).resolve().parents[2], "build/web:/usr/share/java/json-android.jar"
TEMAS = "tiempo youtube apps dormir rapida ninos seguridad contenido pantalla tv copia conexiones".split()
SECCIONES = ["tv", "estadisticas", "informe", "historial", "configuracion", "ayuda", "acerca"]
mal, n = [], 0


def ok(x, s):
    global n
    n += 1
    if not x: mal.append(s); print("FALLA", s)


def abrir():
    d = tempfile.mkdtemp()
    p = subprocess.Popen(["java", "-Djava.awt.headless=true", "-cp", CP, "io.github.samueldedios.tvtimer.Demo", d + "/h", "0", "lleno", "fijo"],
                         stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.DEVNULL, text=True, cwd=RAIZ)
    puerto, codigo = p.stdout.readline().split()
    return p, d, f"http://127.0.0.1:{puerto}/", codigo


def manda(x):
    demo.stdin.write(x + "\n"); demo.stdin.flush(); demo.stdout.readline()


def entrar(w, url, codigo):
    c = w.new_context(locale="es-PE", viewport={"width": 390, "height": 844}); g = c.new_page()
    g.goto(url + "#" + codigo); g.wait_for_selector("form")
    for i in g.locator("input[type=password]").all(): i.fill("clave-de-ejemplo")
    g.locator("button[type=submit]").click(); g.wait_for_selector(".tele")
    return c.storage_state()


def pagina(w, estado, idioma, ancho, alto, tema="light"):
    g = w.new_context(locale=idioma, viewport={"width": ancho, "height": alto}, color_scheme=tema, storage_state=estado, accept_downloads=True).new_page()
    g.on("pageerror", lambda e: ok(False, f"error de la pagina: {e}"))
    g.on("console", lambda m: m.type == "error" and "400" not in m.text and ok(False, f"consola: {m.text}"))
    return g


def ver(g, url, ruta, espera=350):
    g.goto(url + "#" + ruta); g.reload(); g.wait_for_selector("main > *", state="attached"); g.wait_for_timeout(espera)


demo, dir_, url, codigo = abrir()
with sync_playwright() as p:
    w = p.chromium.launch()
    st = entrar(w, url, codigo)
    # Nada se sale ni se corta, en cada idioma y tamaño
    MIDE = """() => { const r = []; if (document.documentElement.scrollWidth > innerWidth) r.push('se sale a lo ancho');
      for (const e of document.querySelectorAll('button, h1, h2, h3, .campo > span, a.boton')) if (e.offsetParent && e.scrollWidth > e.clientWidth + 1 && getComputedStyle(e).display !== 'inline') r.push(e.textContent);
      return r; }"""
    SUELTOS = "() => /\\b(false|undefined|null|NaN)\\b/.test(document.querySelector('main').innerText)"
    for idioma in ("es-PE", "en-US", "pt-BR"):
        for ancho, alto in ((360, 740), (768, 1024), (900, 700), (1280, 720), (1816, 900)):
            g = pagina(w, st, idioma, ancho, alto)
            for r in SECCIONES + ["configuracion/" + t for t in TEMAS]:
                ver(g, url, r, 700 if r == "informe" else 250)
                ok(not g.evaluate(SUELTOS), f"{idioma} {ancho} {r}: valor suelto en la pagina")
                x = g.evaluate(MIDE); ok(not x, f"{idioma} {ancho} {r}: {x}")
            g.context.close()
    # Navegación
    g = pagina(w, st, "es-PE", 390, 844); ver(g, url, "tv")
    ok([b.inner_text().strip() for b in g.locator("nav button:visible").all()] == ["TV", "Estadísticas", "Informe", "Historial", "Configuración", "Ayuda"], "los seis botones")
    g.locator("footer .acerca-de").click(); g.wait_for_selector(".creditos"); ok(g.locator("#titulo").inner_text() == "Acerca de" and g.locator(".datos").count() == 1 and g.locator("nav [aria-current]").count() == 1, "celular: acerca de, al final de la pagina")
    h = pagina(w, st, "es-PE", 1280, 720); ver(h, url, "ayuda"); a = h.locator("nav .acerca-de"); c = a.bounding_box()
    ok("TV Timer 3." in a.inner_text() and c["x"] < 60 and c["y"] + c["height"] > 660 and not h.locator("footer").is_visible() and h.locator("nav [data-k=ayuda]").inner_text().strip() == "Ayuda", "PC: ayuda sola y acerca de abajo a la izquierda")
    a.click(); h.wait_for_selector(".creditos"); ok(a.get_attribute("aria-current") == "page" and h.locator(".creditos").count() == 1, "PC: acerca de"); h.context.close()
    g.locator("nav button[data-k=configuracion]").click(); g.wait_for_selector(".temas"); ok(not g.locator(".detalle").is_visible(), "celular: primero la lista")
    g.locator(".temas button").nth(3).click(); g.wait_for_selector(".noche"); ok(not g.locator(".temas").is_visible(), "celular: al entrar, solo el tema")
    g.go_back(); g.wait_for_selector(".temas:visible"); ok(g.url.endswith("#configuracion"), "atras vuelve a la lista")
    for viejo, nuevo in (("ahora", "tv"), ("reglas", "configuracion"), ("nada", "tv")):
        ver(g, url, viejo); ok(g.evaluate("location.hash") == "#" + nuevo, f"enlace viejo {viejo}")
    # Cada ajuste llega al TV
    leer = lambda: g.evaluate("pedir('ajustes')")
    for t in TEMAS:
        ver(g, url, "configuracion/" + t)
        for i in range(g.locator(".detalle > section > .campo .llave").count()):
            b = g.locator(".detalle > section > .campo .llave").nth(i); a = leer(); antes = b.get_attribute("aria-checked")
            nombre = b.get_attribute("aria-label"); b.click(); g.wait_for_timeout(300)
            ok(b.get_attribute("aria-checked") != antes and leer() != a, f"{t}: interruptor {nombre}"); b.click(); g.wait_for_timeout(300)
            ok(leer() == a, f"{t}: interruptor {nombre}, de vuelta")
        for i in range(g.locator(".detalle label.campo select").count()):
            s = g.locator(".detalle label.campo select").nth(i); a, v = leer(), s.input_value()
            otra = next(x for x in s.locator("option").evaluate_all("l => l.map(x => x.value)") if x != v)
            s.select_option(otra); g.wait_for_timeout(500); s = g.locator(".detalle label.campo select").nth(i)
            ok(leer() != a and s.input_value() == otra, f"{t}: lista {i}"); s.select_option(v); g.wait_for_timeout(500)
            ok(leer() == a, f"{t}: lista {i}, de vuelta")
    ver(g, url, "configuracion/rapida"); g.locator(".perfiles button").first.click(); g.locator("dialog button.fuerte, dialog button").last.click(); g.wait_for_timeout(600)
    ok(leer()["perfil"] == 0 and g.locator(".usa .en-uso").count() == 1, "configuracion rapida")
    ver(g, url, "configuracion/tiempo"); g.locator(".semana select").first.select_option("90"); g.locator(".detalle .enlace", has_text="Copiar").or_(g.locator(".semana + .enlace")).first.click(); g.locator(".guardar").click(); g.wait_for_timeout(400)
    ok(leer()["tv"] == [90] * 7, "tiempo: un valor para toda la semana")
    ver(g, url, "configuracion/dormir"); g.locator("input[type=time]").first.fill("19:45"); g.locator(".llave").nth(3).click(); g.locator(".guardar").click(); g.wait_for_timeout(400)
    ok(leer()["desde"][0] == 1185 and leer()["cierra"][3] == 1440 and leer()["desde"][3] == 0, "horario: hora de un dia, y otro sin horario")
    ver(g, url, "configuracion/apps"); g.locator(".lista .abre").last.click(); g.locator(".dentro select:visible").first.select_option("45"); g.locator(".dentro .boton:visible").click(); g.wait_for_timeout(400)
    ok(sum(1 for x in leer()["apps"] if x["limite"] and x["limite"][0] == 45) == 1, "apps: limite de una")
    ver(g, url, "configuracion/pantalla"); g.locator("input[type=time]").first.fill("06:30"); g.locator("input[type=time]").first.dispatch_event("change"); g.wait_for_timeout(400)
    ok(leer()["opciones"]["claroDesde"] == 390, "pantalla: hora del tema claro")
    for i, k in enumerate(("noche", "rojo", "marino", "azul")):
        g.locator(".colores-tv label").nth((i + 1) % 4).click(); g.wait_for_function("k => document.documentElement.dataset.color === k", arg=k); ok(leer()["opciones"]["colorTv"] == (i + 1) % 4 and k in g.locator(".cabeza .figura").get_attribute("src"), "color del TV: " + k)
    ver(g, url, "configuracion/seguridad"); g.locator("input[type=radio]").nth(2).click(); g.wait_for_timeout(600)
    ok(leer()["opciones"]["acceso"] == 2 and g.locator(".detalle label.campo", has_text="Dificultad").count() == 1, "proteccion: por operacion aparece la dificultad")
    ver(g, url, "configuracion/ninos"); g.locator(".hijo").first.click(); g.locator(".editar input[type=text]").fill("Sofía"); g.locator(".quienes input").nth(1).check(force=True); g.locator(".colores input").nth(7).check(force=True); g.locator(".editar .fuerte").click(); g.wait_for_timeout(700)
    ok(leer()["hijos"][0] == {"nombre": "Sofía", "quien": 1, "color": 7} and g.locator(".hijo b").first.inner_text() == "Sofía", "hijos: cambiar nombre, personaje y color")
    g.locator(".hijo.nuevo").click(); g.locator(".editar input[type=text]").fill("Leo"); g.keyboard.press("Enter"); g.wait_for_timeout(700)
    ok(len(leer()["hijos"]) == 3 and g.locator(".hijo").count() == 4, "hijos: agregar, con Enter")
    g.locator(".hijo").nth(2).click(); g.locator(".editar .rojo").click(); ok(len(leer()["hijos"]) == 3, "hijos: quitar pide confirmar"); g.locator(".editar .rojo").click(); g.wait_for_timeout(700)
    ok(len(leer()["hijos"]) == 2 and g.locator(".editar").count() == 0, "hijos: quitar")
    ver(g, url, "configuracion/apps"); g.locator(".permiso input").first.click(); g.wait_for_timeout(500); a = leer()
    ok(a["soloPermitidas"] and sum(not x["permitida"] for x in a["apps"]) == 1 and g.locator(".negada").count() == 1, "apps: quitar el permiso de una")
    ver(g, url, "configuracion/copia")
    with g.expect_download() as d: g.locator(".detalle a.fuerte").click()
    t0 = pathlib.Path(d.value.path()).read_text(); o = json.loads(t0)
    ok(d.value.suggested_filename.startswith("configuracion-") and o["hijos"][0]["nombre"] == "Sofía" and "\n  " in t0, "configuracion: se descarga y se lee")
    def sube(t): g.locator("input[type=file]").set_input_files({"name": "c.json", "mimeType": "application/json", "buffer": t.encode()}); g.wait_for_timeout(400)
    o["hijos"].append({"nombre": "Leo", "color": "Verde"}); sube(json.dumps(o)); g.locator("dialog .rojo").click(); g.wait_for_timeout(700)
    ok([h["nombre"] for h in leer()["hijos"]][-1] == "Leo" and leer()["hijos"][-1]["color"] == 2, "configuracion: agregar un hijo en el archivo")
    o["hijos"][2]["color"] = "fucsia"; sube(json.dumps(o)); g.locator("dialog .rojo").click(); g.wait_for_timeout(500)
    ok("hijos 3, color" in g.locator("dialog .mal").inner_text() and "turquesa" in g.locator("dialog .mal").inner_text(), "configuracion: dice donde esta el error"); g.keyboard.press("Escape")
    sube(t0.replace('"hijos": [', '"hijos": [,')); ok(f"línea {t0[:t0.index('"hijos": [')].count(chr(10)) + 1}." in g.locator(".detalle .mal").inner_text(), "configuracion: dice la linea mal escrita")
    ok(g.evaluate("[lineaDelError('{\\n\"a\": 1\\n\"b\": 2}'), lineaDelError('{\"a\": [1, 2\\n}'), lineaDelError('{\\n\\n\"a: 1}')]") == [3, 2, 3], "configuracion: falta una coma, un corchete o una comilla")
    g.evaluate("pedir('orden', {que: 'quitarHijo', cual: 2})"); g.evaluate("pedir('orden', {que: 'permitirTodas'})")
    ver(g, url, "historial"); ok({"Mateo", "Lucía"} & {x.inner_text() for x in g.locator(".quien").all()}, "historial: dice quien inicio")
    # Filtros por hijo: la lista, las estadísticas y el informe
    todos = g.locator(".ratos li").count(); chips = [x.inner_text() for x in g.locator(".filtro button").all()]
    ok(chips[0] == "Todos" and len(chips) >= 3 and g.locator(".filtro [aria-pressed=true]").inner_text() == "Todos", f"filtro: todos y cada hijo {chips}")
    partes = 0
    for x in chips[1:]:
        g.locator(".filtro button", has_text=x).click(); g.wait_for_timeout(400)
        ok({y.inner_text() for y in g.locator(".ratos .quien").all()} <= {x}, f"filtro: solo lo de {x}")
        partes += g.locator(".ratos li").count()
    ok(partes >= todos, "filtro: entre todos no falta ningun rato")
    g.locator(".filtro button", has_text="Lucía").click(); g.wait_for_timeout(300)
    ver(g, url, "estadisticas"); g.wait_for_selector(".gente"); suma = g.locator(".gente li").count(); ok(suma >= 3 and "Sin identificar" in g.locator(".gente").inner_text(), "estadisticas: compara a cada hijo, y lo que quedo sin identificar")
    g.locator(".filtro button", has_text="Lucía").click(); g.wait_for_timeout(500); ok(g.locator(".gente").count() == 0 and g.locator(".cifras").count() == 1, "estadisticas: solo las de uno")
    g.evaluate("ir('informe')"); g.wait_for_selector(".informe a[download]", timeout=20000); ok("lucia" in g.locator(".informe a[download]").get_attribute("download"), "informe: el archivo dice de quien es")
    g.locator(".filtro button").first.click(); g.wait_for_timeout(1500)
    ver(g, url, "historial")
    # Calendario: los días marcados son los que tienen datos
    con = lambda: {int(b.get_attribute("data-d")) for b in g.locator(".malla .con").all()}
    dias = {int(k) for k in g.evaluate("pedir('calendario')")["dias"]}; hoy = g.evaluate("estado.dia"); vistos = con()
    ok(g.locator(".historial select").count() == 0 and hoy in vistos and g.locator(".malla .hoy[aria-pressed=true]").count() == 1, "calendario: abre en hoy")
    while g.locator(".mes button").nth(1).is_enabled(): g.locator(".mes button").nth(1).click(); vistos |= con()
    ok(vistos == dias, "calendario: marca todos los dias con informacion y ninguno mas")
    otro = sorted(dias)[0]
    while not g.locator(f".malla [data-d='{otro}']").count(): g.locator(".mes button").nth(2).click()
    g.locator(f".malla [data-d='{otro}']").click(); g.wait_for_timeout(500)
    ok(g.evaluate("+document.activeElement.dataset.d") == otro and g.locator(f".malla [data-d='{otro}'][aria-pressed=true]").count() == 1 and g.locator(".ratos li").count() > 0, "calendario: al tocar un dia sale su historial")
    g.keyboard.press("ArrowRight"); a = g.evaluate("+document.activeElement.dataset.d"); ok(a in dias and a > otro, "calendario: con las flechas del teclado")
    g.evaluate("""d => pedir('importar', {formato: 'tvtimer-historial', version: 1, tv: 'x', nombres: {'app.vieja': 'App vieja'}, dias: [{dia: d, apps: {'app.vieja': 5400000}, horas: [...Array(20).fill(0), 5400000, 0, 0, 0], bloqueos: 2}]})""", hoy - 100)
    ver(g, url, "historial")
    while not g.locator(f".malla [data-d='{hoy - 100}']").count(): g.locator(".mes button").nth(1).click()
    g.locator(f".malla [data-d='{hoy - 100}']").click(); g.wait_for_selector(".resumen"); ok("App vieja" in g.locator(".resumen").inner_text() and "1 h 30 min" in g.locator(".total-dia").inner_text(), "calendario: un dia de hace meses muestra su resumen")
    g.locator(".mes button").last.click(); ok(g.locator(".malla .hoy").count() == 1 and g.locator(".mes button").last.is_disabled(), "calendario: el salto de un ano se queda en el mes de hoy")
    for ancho in (320, 390, 1280):
        h = pagina(w, st, "es-PE", ancho, 740); ver(h, url, "historial"); ok(not h.evaluate(MIDE) and h.evaluate("[...document.querySelectorAll('.malla button')].every(b => b.offsetWidth >= 32 && b.offsetHeight >= 44)"), f"calendario: entra en {ancho}"); h.context.close()
    ver(g, url, "configuracion/contenido"); g.evaluate("pedir('orden', {que: 'opcion', cual: 'modoCanales', valor: 1})"); ver(g, url, "configuracion/contenido")
    g.locator(".canales input").first.click(); g.wait_for_timeout(300); ok(leer()["canales"][0]["marcado"] == g.locator(".canales input").first.is_checked(), "canales: marcar")
    ver(g, url, "configuracion/tv"); g.locator("input[type=text]").first.fill("TV Cocina"); g.locator(".detalle .boton").first.click(); g.wait_for_timeout(700)
    ok(g.locator(".cabeza .tv-nombre").inner_text() == "TV Cocina", "nombre: cambia arriba")
    # Informe, registro e historial
    ver(g, url, "informe", 1500)
    with g.expect_download() as d: g.locator(".informe a.fuerte").click()
    ok(pathlib.Path(d.value.path()).read_bytes()[:5] == b"%PDF-", "informe: descarga el PDF")
    ver(g, url, "acerca"); g.evaluate("document.addEventListener('copy', () => { window.copiado = getSelection().toString() || document.activeElement.value; })")
    g.locator(".datos + .boton").click(); g.wait_for_timeout(200); c = g.evaluate("window.copiado")
    ok(c and "TCL" in c and "Android" in c and "192.168" not in c, "dispositivo: se copia sin la direccion de red")
    ver(g, url, "ayuda"); g.locator("section .boton", has_text="registro").first.click(); g.wait_for_selector(".registro:visible"); total = len(g.locator(".registro").inner_text())
    g.locator(".marca-solo input").check(); ok(0 < len(g.locator(".registro").inner_text()) < total, "registro: solo problemas")
    with g.expect_download() as d: g.locator(".registro + .fila .boton").nth(1).click()
    ok(d.value.suggested_filename.endswith(".txt"), "registro: se descarga")
    # Acciones y estado en todas las secciones
    # Con la cuenta del bloqueo arriba, el título más largo sigue en una línea
    manda("ciclo")
    for idioma in ("es-PE", "en-US", "pt-BR"):
        for ancho in (360, 390):
            h = pagina(w, st, idioma, ancho, 740); ver(h, url, "tv"); ok(not h.evaluate(SUELTOS), f"{idioma} {ancho}: valor suelto con el TV bloqueado"); ver(h, url, "configuracion")
            ok(h.evaluate("(() => { const e = document.getElementById('titulo'); return e.offsetHeight < 1.5 * parseFloat(getComputedStyle(e).fontSize) && e.scrollWidth <= e.clientWidth && document.documentElement.scrollWidth <= innerWidth; })()"), f"{idioma} {ancho}: el titulo cabe en una linea con el TV bloqueado")
            h.context.close()
    manda("libre")
    ver(g, url, "tv"); g.locator(".mando > .fuerte").click(); g.wait_for_timeout(500); ok(g.locator(".pildora.mal").count() == 1 and g.locator(".tres .boton").count() == 3, "bloquear")
    g.locator("nav button[data-k=ayuda]").click(); g.wait_for_timeout(400); ok(g.locator(".pildora.mal").is_visible(), "el estado se ve en las demas secciones")
    g.locator(".pildora").click(); g.wait_for_selector(".tres"); g.locator(".tres .boton").first.click(); g.wait_for_timeout(500); ok(g.locator(".pildora.mal").count() == 0, "dar 15 minutos")
    g.locator(".accion").first.click(); g.locator("dialog button").last.click(); g.wait_for_timeout(500); ok(g.locator(".pildora.luz").count() == 1, "suspender")
    # Versión nueva: se avisa, se pide confirmar y se ve cómo va
    for idioma in ("es-PE", "en-US", "pt-BR"):
        h = pagina(w, st, idioma, 360, 740)
        for e in ("nada", "hay", "bajando", "instalando", "confirmar", "al_dia"):
            manda("version " + e); ver(h, url, "acerca"); ok(not h.evaluate(MIDE) and not h.evaluate(SUELTOS) and h.locator("#actualizar .fuerte").count() == (e == "hay"), f"{idioma} version {e}")
        h.context.close()
    ver(g, url, "tv"); ok(g.locator(".nueva").count() == 0, "version: sin aviso si esta al dia")
    manda("version hay"); ver(g, url, "tv"); g.locator(".nueva button").click(); g.wait_for_selector("#actualizar .fuerte"); ok("9.9" in g.locator("#actualizar").inner_text(), "version: el aviso lleva a actualizar")
    g.locator("#actualizar .fuerte").click(); g.locator("dialog .rojo").click(); g.wait_for_timeout(600); ok("45" in g.locator("#actualizar .protege").inner_text() and g.locator("#actualizar .fuerte").count() == 0, "version: al confirmar empieza a bajar")
    g.locator("#actualizar .llave").click(); g.wait_for_timeout(500); ok(g.evaluate("pedir('estado')")["actualizacion"]["avisa"] is False, "version: se puede dejar de buscar")
    manda("version hay"); g.evaluate("refrescar()"); g.wait_for_timeout(500)
    g.locator("#actualizar select").select_option("desarrollo"); g.wait_for_timeout(500); ok(g.evaluate("pedir('estado')")["actualizacion"]["canal"] == "desarrollo" and "errores" in g.locator("#actualizar label.campo").inner_text(), "version: cambiar de canal")
    ok(g.locator("#actualizar select").input_value() == "desarrollo", "version: la lista muestra el canal elegido")
    g.locator("#actualizar select").evaluate("e => { window.lista = e; e.focus(); }"); g.evaluate("refrescar()"); g.wait_for_timeout(500); ok(g.evaluate("window.lista.isConnected"), "version: al refrescar no se cierra la lista de canales")
    g.evaluate("document.activeElement.blur()"); manda("version bajando"); g.evaluate("refrescar()"); g.wait_for_timeout(500); g.locator("#actualizar select").select_option("oficial"); g.wait_for_timeout(500)
    ok(g.evaluate("pedir('estado')")["actualizacion"]["canal"] == "desarrollo" and g.locator("#actualizar select").input_value() == "desarrollo", "version: mientras baja no se cambia de canal"); manda("version hay")
    g.evaluate("refrescar()"); g.wait_for_timeout(500); g.locator("#actualizar select").select_option("oficial"); g.wait_for_timeout(500); ok(g.evaluate("pedir('estado')")["actualizacion"]["canal"] == "oficial", "version: se vuelve al canal oficial")
    ok(g.evaluate("pedir('orden', {que: 'canalVersion', canal: 'otro'}).then(() => 1, e => e.clave)") == "valor", "version: un canal que no existe se rechaza")
    manda("version al_dia")
    # Cada apartado, ajuste y botón dice para qué sirve
    for idioma in ("es-PE", "en-US", "pt-BR"):
        h = pagina(w, st, idioma, 390, 740); ver(h, url, "configuracion"); temas = [x.get_attribute("data-k") for x in h.locator(".temas button").all()]
        ok(len(temas) == 12 and all(x.inner_text().strip() for x in h.locator(".temas .para").all()), f"{idioma}: la lista explica los 12 temas")
        for k in ["tv", "tv/control", "estadisticas", "historial", "informe", "configuracion", "ayuda", "acerca"] + ["configuracion/" + x for x in temas]:
            ver(h, url, k); dice = h.locator(".para-que" if "configuracion/" in k else ".informe .tarjeta p" if k == "informe" else "#que-es").first.inner_text().strip()
            ok(dice and not re.search(r"\bq[abc]?_[a-z]", h.locator("body").inner_text()), f"{idioma} {k}: dice para que sirve")
            faltan = h.evaluate("[...document.querySelectorAll('.accion, .poderes .boton, .botones li')].filter(e => !e.querySelector('small')?.textContent.trim()).map(e => e.textContent)")
            ok(not faltan, f"{idioma} {k}: botones sin explicar {faltan}")
        h.context.close()
    # Control remoto y encendido
    for idioma in ("es-PE", "en-US", "pt-BR"):
        for ancho, alto in ((320, 640), (390, 740), (768, 1024), (1280, 720)):
            h = pagina(w, st, idioma, ancho, alto); ver(h, url, "tv/control"); ok(not h.evaluate(MIDE) and not h.evaluate(SUELTOS), f"{idioma} {ancho}: el control remoto entra")
            ok(h.evaluate("[...document.querySelectorAll('.tecla')].every(b => b.getAttribute('aria-label') && b.offsetWidth >= 48 && b.offsetHeight >= 48)"), f"{idioma} {ancho}: botones con nombre y de 48 o mas"); h.context.close()
    g = pagina(w, st, "es-PE", 390, 740); idas = []
    g.on("request", lambda r: r.url.endswith("/api/tecla") and idas.append(r.post_data_json["tecla"]))
    ver(g, url, "tv"); g.get_by_role("button", name="Control remoto").click(); g.wait_for_selector(".remoto")
    for b in ("Arriba", "OK", "Atrás", "Inicio", "Subir volumen"): g.get_by_role("button", name=b, exact=True).click(); g.wait_for_timeout(120)
    ok(idas == ["arriba", "ok", "atras", "inicio", "subir"], f"control remoto: cada toque manda un boton {idas}")
    idas.clear(); g.keyboard.press("ArrowLeft"); g.keyboard.press("Escape"); g.wait_for_timeout(300); ok(idas == ["izquierda", "atras"], f"control remoto: con el teclado {idas}")
    idas.clear(); g.locator(".tecla.abajo").hover(); g.mouse.down(); g.wait_for_timeout(1300); g.mouse.up(); g.wait_for_timeout(400); k = len(idas); g.wait_for_timeout(600)
    ok(3 <= k <= 7 and len(idas) == k and set(idas) == {"abajo"}, f"control remoto: mantener repite y al soltar para {idas}")
    antes = g.locator(".tecla.ok").element_handle(); g.evaluate("refrescar()"); g.wait_for_timeout(500); ok(antes.evaluate("e => e.isConnected"), "control remoto: al refrescar los botones no cambian")
    g.locator(".tecla.poder").click(); g.wait_for_timeout(700); ok(g.locator(".tecla.ok").is_disabled() and g.locator(".pildora").inner_text() == "Apagado", "control remoto: apagar")
    g.locator(".tecla.poder").click(); g.wait_for_timeout(700); ok(g.locator(".tecla.ok").is_enabled(), "control remoto: encender")
    g.go_back(); g.wait_for_selector(".mando"); ok(g.locator(".remoto").count() == 0, "control remoto: atras vuelve a TV")
    idas.clear(); g.keyboard.press("ArrowDown"); g.wait_for_timeout(200); ok(not idas, "fuera del control, las flechas no van al TV")
    g.locator(".poderes .boton").first.click(); g.locator("dialog button").last.click(); g.wait_for_timeout(700); ok(g.locator(".poderes .fuerte").count() == 1, "TV: apagar pide confirmar, y despues ofrece encender")
    g.locator(".poderes .fuerte").click(); g.wait_for_timeout(700); ok(g.locator(".poderes .boton").count() == 2, "TV: encender")
    demo.kill(); g.wait_for_timeout(300)
    w.close()
shutil.rmtree(dir_, ignore_errors=True)
print(n, "comprobaciones de la pagina,", len(mal), "fallas")
sys.exit(bool(mal))
