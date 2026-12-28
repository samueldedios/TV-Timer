# SPDX-License-Identifier: GPL-3.0-or-later
# Copyright (C) 2026 Samuel Dedios
"""API de mediciones de TV Timer. Los TV escriben con firma HMAC; los paneles leen con un token."""
import datetime as dt
import hashlib
import hmac
import time
from contextlib import asynccontextmanager
from typing import Annotated

from fastapi import Depends, FastAPI, Header, HTTPException, Query, Request, Response
from fastapi.concurrency import run_in_threadpool
from fastapi.openapi.utils import get_openapi
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from prometheus_client import CONTENT_TYPE_LATEST, CollectorRegistry, Gauge, generate_latest
from pydantic import ValidationError

from . import bd
from .config import leer
from .modelos import Resumen

CFG = leer()
MAX_CUERPO = 256 * 1024
VENTANA = 300  # segundos de diferencia de reloj aceptados


@asynccontextmanager
async def vida(_):
    bd.crear(CFG.bd)
    yield


app = FastAPI(title="TV Timer", version="1.0.0", description=__doc__, lifespan=vida, redoc_url=None)
portador = HTTPBearer(auto_error=False)


def lectura(c: Annotated[HTTPAuthorizationCredentials | None, Depends(portador)]) -> None:
    if c is None or not hmac.compare_digest(c.credentials.encode(), CFG.token):
        raise HTTPException(401, "No autorizado", {"WWW-Authenticate": "Bearer"})


Lectura = [Depends(lectura)]
Dispositivo = Annotated[str | None, Query(pattern=r"^[a-z0-9_-]{1,32}$")]


async def cuerpo_limitado(p: Request) -> bytes:
    b = bytearray()
    async for parte in p.stream():
        b += parte
        if len(b) > MAX_CUERPO:
            raise HTTPException(413, "Cuerpo demasiado grande")
    return bytes(b)


def firma_valida(dispositivo: str, tiempo: str, firma: str, cuerpo: bytes) -> bool:
    clave = CFG.dispositivos.get(dispositivo)
    base = f"v1\n{tiempo}\n{dispositivo}\n{hashlib.sha256(cuerpo).hexdigest()}".encode()
    # Se calcula también con un nombre desconocido, para no revelar cuáles existen.
    esperada = hmac.new(clave or b"\0" * 32, base, hashlib.sha256).hexdigest().encode()
    igual = hmac.compare_digest(esperada, firma.encode())
    return igual and clave is not None and abs(time.time() - int(tiempo)) <= VENTANA


@app.post("/v1/ingesta", tags=["TV"], openapi_extra={"requestBody": {"required": True, "content": {
    "application/json": {"schema": {"$ref": "#/components/schemas/Resumen"}}}}})
async def ingesta(p: Request,
                  x_tvtimer_dispositivo: Annotated[str, Header(max_length=32)],
                  x_tvtimer_tiempo: Annotated[str, Header(pattern=r"^[0-9]{1,12}$")],
                  x_tvtimer_firma: Annotated[str, Header(pattern=r"^[0-9a-f]{64}$")]):
    """Recibe un resumen firmado. Repetir el mismo envío no duplica datos."""
    cuerpo = await cuerpo_limitado(p)
    if not firma_valida(x_tvtimer_dispositivo, x_tvtimer_tiempo, x_tvtimer_firma, cuerpo):
        raise HTTPException(401, "Firma no válida")
    try:
        r = Resumen.model_validate_json(cuerpo)
    except ValidationError as e:
        raise HTTPException(422, e.errors(include_url=False, include_input=False, include_context=False))

    def escribir():
        with bd.abrir(CFG.bd) as c:
            return bd.guardar(c, x_tvtimer_dispositivo, r, CFG.retencion)
    return {"nuevo": await run_in_threadpool(escribir)}


def filas(sql: str, args=()) -> list[dict]:
    with bd.abrir(CFG.bd) as c:
        return [dict(f) for f in c.execute(sql, args)]


@app.get("/v1/estado", tags=["Lectura"], dependencies=Lectura)
def estado():
    """Último reporte de cada TV."""
    ahora = int(time.time())
    return [f | {"ciclo_activo": bool(f["ciclo_activo"]), "antiguedad_s": ahora - f["recibido"]}
            for f in filas("SELECT * FROM estado ORDER BY dispositivo")]


@app.get("/v1/uso", tags=["Lectura"], dependencies=Lectura)
def uso(desde: dt.date, hasta: dt.date, dispositivo: Dispositivo = None):
    """Uso diario por app y total del TV, con ambos días incluidos."""
    if hasta < desde or (hasta - desde).days > 366:
        raise HTTPException(422, "El rango debe ir de 0 a 366 días")
    a = (desde.isoformat(), hasta.isoformat(), dispositivo, dispositivo)
    donde = "WHERE dia BETWEEN ? AND ? AND (? IS NULL OR dispositivo=?) ORDER BY dia, dispositivo"
    return {"tv": filas(f"SELECT * FROM uso_tv {donde}", a), "apps": filas(f"SELECT * FROM uso_app {donde}, usado_s DESC", a)}


@app.get("/v1/eventos", tags=["Lectura"], dependencies=Lectura)
def eventos(dispositivo: Dispositivo = None, limite: Annotated[int, Query(ge=1, le=1000)] = 100):
    """Bloqueos, desbloqueos y tiempo extra, del más reciente al más antiguo."""
    return filas("SELECT * FROM eventos WHERE (? IS NULL OR dispositivo=?) ORDER BY t DESC LIMIT ?", (dispositivo, dispositivo, limite))


@app.get("/metrics", tags=["Lectura"], dependencies=Lectura)
def metricas():
    """Formato Prometheus."""
    reg = CollectorRegistry()

    def g(nombre, ayuda, *etiquetas):
        return Gauge(f"tvtimer_{nombre}", ayuda, ["dispositivo", *etiquetas], registry=reg)
    tv, tvl = g("tv_usado_segundos", "Uso del TV hoy"), g("tv_limite_segundos", "Límite del TV hoy")
    bl, ul = g("bloqueado", "1 si hay un bloqueo", "motivo"), g("ultimo_reporte_segundos", "Hora Unix del último reporte")
    ci = g("descanso_restante_segundos", "Descanso de YouTube pendiente")
    ap, al = g("app_usado_segundos", "Uso de la app hoy", "app"), g("app_limite_segundos", "Límite de la app hoy", "app")
    pa = g("app_pausas", "Pausas de hoy", "app")
    for e in filas("SELECT * FROM estado"):
        d = e["dispositivo"]
        tv.labels(d).set(e["tv_usado_s"])
        if e["tv_limite_s"] is not None:
            tvl.labels(d).set(e["tv_limite_s"])
        bl.labels(d, e["bloqueo"]).set(e["bloqueo"] != "ninguno")
        ul.labels(d).set(e["recibido"])
        ci.labels(d).set(e["ciclo_restante_s"])
        for a in filas("SELECT * FROM uso_app WHERE dispositivo=? AND dia=?", (d, e["dia"])):
            ap.labels(d, a["paquete"]).set(a["usado_s"])
            pa.labels(d, a["paquete"]).set(a["pausas"])
            if a["limite_s"] is not None:
                al.labels(d, a["paquete"]).set(a["limite_s"])
    return Response(generate_latest(reg), media_type=CONTENT_TYPE_LATEST)


def documento():
    """Añade a OpenAPI el esquema de la ingesta, que se valida a mano después de la firma."""
    if app.openapi_schema is None:
        d = get_openapi(title=app.title, version=app.version, description=app.description, routes=app.routes)
        e = Resumen.model_json_schema(ref_template="#/components/schemas/{model}")
        d.setdefault("components", {}).setdefault("schemas", {}).update(e.pop("$defs"), Resumen=e)
        app.openapi_schema = d
    return app.openapi_schema


app.openapi = documento


@app.get("/salud", tags=["Sistema"])
def salud():
    filas("SELECT 1")
    return {"ok": True}
