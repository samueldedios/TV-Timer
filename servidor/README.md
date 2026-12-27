# API de mediciones

El TV envía cada minuto un resumen firmado a este servidor. El TV no abre puertos y la API no puede controlarlo.

**Se envía:** tiempo por app, app en pantalla, límites, pausas, bloqueos y tiempo extra. **No se envía:** títulos, canales, PIN ni datos de personas.

## Instalar

```
./preparar.sh sala
docker compose up -d --build
curl http://localhost:8088/salud
./conectar-tv.sh IP_DEL_TV:5555 sala http://IP_SERVIDOR:8088
```

En el TV, ingresa el PIN, pulsa **Guardar** y activa el envío. También puedes escribir los datos a mano en **Medición en mi servidor**.

## Leer datos

`Authorization: Bearer TVTIMER_TOKEN_LECTURA` en todas, salvo `/salud` y `/docs`.

| Ruta | Devuelve |
|---|---|
| `GET /v1/estado` | Último reporte de cada TV |
| `GET /v1/uso?desde=2026-12-01&hasta=2026-12-31` | Uso diario del TV y por app |
| `GET /v1/eventos?limite=100` | Bloqueos y tiempo extra |
| `GET /metrics` | Formato Prometheus |
| `GET /docs` | Documentación interactiva |

Hay ejemplos para Prometheus y Home Assistant en `ejemplos/`. Consultas útiles en Grafana:

```
tvtimer_tv_usado_segundos / 60
topk(5, tvtimer_app_usado_segundos) / 60
time() - tvtimer_ultimo_reporte_segundos > 300
```

La última sirve de alerta, pero también se activa con el TV apagado.

## Seguridad

- Cada TV tiene su clave. Cada envío se firma con HMAC-SHA256 y la clave no viaja por la red al enviar.
- Se rechazan firmas con más de 5 minutos de diferencia y los envíos repetidos no duplican datos. El TV y el servidor deben tener la hora correcta.
- Con `http://` los datos van firmados pero **sin cifrar**; la app solo lo permite hacia direcciones privadas. Para cifrar, pon delante un proxy con TLS (Caddy, Traefik, Nginx) y usa `https://`.
- No publiques el puerto en Internet. Para verlo desde fuera, usa una VPN.
- El contenedor corre sin root, en solo lectura y sin privilegios. Los datos se borran a los 180 días.

## Firma

```
base  = "v1\n" + tiempo_unix + "\n" + dispositivo + "\n" + sha256_hex(cuerpo)
firma = hmac_sha256_hex(clave, base)
```

Cabeceras de `POST /v1/ingesta`: `X-TVTimer-Dispositivo`, `X-TVTimer-Tiempo`, `X-TVTimer-Firma`.

## Respaldo y pruebas

```
docker compose exec tv-timer python -c "import sqlite3; sqlite3.connect('/datos/tvtimer.db').execute(\"VACUUM INTO '/datos/respaldo.db'\")"
docker compose cp tv-timer:/datos/respaldo.db .
```

`pip install -r requirements.txt pytest && pytest pruebas` (requiere JDK: usa el cliente Java de la app).
