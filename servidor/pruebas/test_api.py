"""Pruebas de extremo a extremo: servidor real + el cliente Java de la app."""
import json, os, pathlib, socket, subprocess, sys, time, urllib.error, urllib.request, uuid
import pytest

RAIZ = pathlib.Path(__file__).resolve().parents[2]
CLAVE, TOKEN = "k" * 40, "t" * 40


@pytest.fixture(scope="session")
def srv(tmp_path_factory):
    tmp = tmp_path_factory.mktemp("s")
    subprocess.run(["javac", "-encoding", "UTF-8", "-d", tmp, RAIZ / "src/io/github/samueldedios/tvtimer/Cliente.java", RAIZ / "servidor/pruebas/Envio.java"], check=True, capture_output=True)
    with socket.socket() as s:
        s.bind(("127.0.0.1", 0)); puerto = s.getsockname()[1]
    env = os.environ | {"TVTIMER_DISPOSITIVOS": f"sala:{CLAVE}", "TVTIMER_TOKEN_LECTURA": TOKEN, "TVTIMER_BD": str(tmp / "p.db")}
    p = subprocess.Popen([sys.executable, "-m", "uvicorn", "tvtimer.api:app", "--port", str(puerto), "--log-level", "warning"], cwd=RAIZ / "servidor", env=env)
    url = f"http://127.0.0.1:{puerto}"
    for _ in range(50):
        try: urllib.request.urlopen(url + "/salud"); break
        except OSError: time.sleep(.2)
    yield url, tmp
    p.terminate(); p.wait()


def resumen(**k):
    ahora = int(time.time())
    return {"esquema": 1, "id": str(uuid.uuid4()), "enviado": ahora, "version": "2.1", "dia": time.strftime("%Y-%m-%d"), "app_actual": "com.google.android.youtube.tv",
            "bloqueo": "ninguno", "tv": {"usado_s": 600, "limite_s": None}, "ciclo": {"activo": True, "usado_s": 600, "restante_s": 0},
            "apps": [{"paquete": "com.google.android.youtube.tv", "nombre": "YouTube «ñ»", "usado_s": 600, "limite_s": 3600, "pausas": 2}],
            "eventos": [{"id": str(uuid.uuid4()), "t": ahora, "tipo": "bloqueo", "motivo": "ciclo", "minutos": 0}]} | k


def enviar(srv, cuerpo, clave=CLAVE, disp="sala", desfase=0):
    r = subprocess.run(["java", "-cp", srv[1], "io.github.samueldedios.tvtimer.Envio", srv[0], disp, clave, json.dumps(cuerpo, ensure_ascii=True), str(desfase)], capture_output=True, text=True)
    assert r.returncode == 0, r.stderr
    return int(r.stdout)


def leer(srv, ruta, token=TOKEN):
    q = urllib.request.Request(srv[0] + ruta, headers={"Authorization": f"Bearer {token}"} if token else {})
    try:
        with urllib.request.urlopen(q) as r: return r.status, r.read().decode()
    except urllib.error.HTTPError as e: return e.code, ""


def test_envio_lectura_y_repeticion(srv):
    r = resumen()
    assert enviar(srv, r) == 200 and enviar(srv, r) == 200
    d = r["dia"]
    uso = json.loads(leer(srv, f"/v1/uso?desde={d}&hasta={d}")[1])
    assert uso["apps"][0]["nombre"] == "YouTube «ñ»" and uso["apps"][0]["usado_s"] == 600 and len(uso["tv"]) == 1
    assert len(json.loads(leer(srv, "/v1/eventos")[1])) == 1
    assert json.loads(leer(srv, "/v1/estado")[1])[0]["dispositivo"] == "sala"


def test_un_reporte_atrasado_no_pisa_el_actual(srv):
    assert enviar(srv, resumen(enviado=int(time.time()) + 5, tv={"usado_s": 900, "limite_s": None})) == 200
    assert enviar(srv, resumen(tv={"usado_s": 100, "limite_s": None})) == 200
    assert json.loads(leer(srv, "/v1/estado")[1])[0]["tv_usado_s"] == 900


def test_rechaza_firmas_malas(srv):
    assert enviar(srv, resumen(), clave="x" * 40) == 401
    assert enviar(srv, resumen(), disp="otro") == 401
    assert enviar(srv, resumen(), desfase=-400) == 401


def test_rechaza_datos_malos(srv):
    assert enviar(srv, resumen(titulo="no permitido")) == 422
    assert enviar(srv, resumen(tv={"usado_s": -1, "limite_s": None})) == 422
    assert enviar(srv, resumen(version="x" * 100000)) == 422


def test_limite_de_tamano(srv):
    q = urllib.request.Request(srv[0] + "/v1/ingesta", data=b"x" * 300000, headers={"X-TVTimer-Dispositivo": "sala", "X-TVTimer-Tiempo": "1", "X-TVTimer-Firma": "0" * 64})
    with pytest.raises(urllib.error.HTTPError) as e: urllib.request.urlopen(q)
    assert e.value.code == 413


def test_lectura_exige_token(srv):
    for r in ("/v1/estado", "/v1/eventos", "/metrics", "/v1/uso?desde=2026-01-01&hasta=2026-01-02"):
        assert leer(srv, r, None)[0] == 401 and leer(srv, r, "malo")[0] == 401 and leer(srv, r)[0] == 200


def test_metricas(srv):
    enviar(srv, resumen(enviado=int(time.time()) + 10, bloqueo="ciclo"))
    m = leer(srv, "/metrics")[1]
    assert 'tvtimer_bloqueado{dispositivo="sala",motivo="ciclo"} 1.0' in m
    assert 'tvtimer_app_usado_segundos{app="com.google.android.youtube.tv",dispositivo="sala"} 600.0' in m


def test_http_publico_prohibido(srv):
    r = subprocess.run(["java", "-cp", srv[1], "io.github.samueldedios.tvtimer.Envio", "http://8.8.8.8", "sala", CLAVE, "{}"], capture_output=True, text=True)
    assert r.returncode != 0 and "red local" in r.stderr


def test_openapi(srv):
    c, t = leer(srv, "/openapi.json", None)
    d = json.loads(t)
    assert c == 200 and {"Resumen", "App", "Evento"} <= d["components"]["schemas"].keys()
