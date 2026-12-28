# SPDX-License-Identifier: GPL-3.0-or-later
# Copyright (C) 2026 Samuel Dedios
"""Abre TV Timer cuando el TV se enciende. Usa el mismo servicio que la app de control remoto de Google; no necesita adb.

Uso: python -m tvtimer.encendido emparejar | vigilar
"""
import asyncio, logging, os, sys, time
from androidtvremote2 import AndroidTVRemote, CannotConnect, ConnectionClosed, InvalidAuth

ENLACE = "tvtimer://iniciar"
log = logging.getLogger("encendido")


class Vigilante:
    """Decide cuándo abrir la app: al pasar de apagado a encendido, o al volver tras un corte de más de 15 s."""

    def __init__(self, abrir, reloj=time.monotonic, corte=15):
        self.abrir, self.reloj, self.corte = abrir, reloj, corte
        self.encendido, self.desde = None, None

    def cambia_encendido(self, si):
        antes, self.encendido = self.encendido, si
        if si and antes is False: self.abrir("encendido")

    def cambia_red(self, hay):
        if not hay: self.desde = self.desde or self.reloj(); return
        fuera, self.desde = (self.reloj() - self.desde if self.desde else 0), None
        if fuera > self.corte and self.encendido is not False: self.abrir("volvió a la red")


def remoto(ip, datos): return AndroidTVRemote("TV Timer", f"{datos}/tv-cert.pem", f"{datos}/tv-clave.pem", ip)


async def emparejar(tv):
    await tv.async_generate_cert_if_missing()
    await tv.async_start_pairing()
    while True:
        try: await tv.async_finish_pairing(input("Código que muestra el TV: ").strip()); break
        except InvalidAuth: print("Ese código no es correcto.")
    print("Listo. El TV quedó emparejado.")


class SinEmparejar(Exception): pass


async def vigilar(tv, esperas=(0, 3, 5, 10), pausa=1, limite=3):
    """Mantiene la conexión. Sin ella prueba cada segundo, para notar el encendido cuanto antes."""
    tareas = set()

    async def repetir(motivo):
        # Al arrancar, el TV puede tardar en aceptar el enlace; repetirlo no hace daño.
        for s in esperas:
            await asyncio.sleep(s)
            try: tv.send_launch_app_command(ENLACE); log.info("TV %s: se abrió TV Timer", motivo)
            except ConnectionClosed: return

    def abrir(motivo):
        for t in tareas: t.cancel()
        t = asyncio.create_task(repetir(motivo)); tareas.add(t); t.add_done_callback(tareas.discard)

    v = Vigilante(abrir)
    tv.add_is_on_updated_callback(v.cambia_encendido)
    avisado = False
    while True:
        try: await asyncio.wait_for(tv.async_connect(), limite)
        except InvalidAuth: raise SinEmparejar from None
        except (CannotConnect, ConnectionClosed, asyncio.TimeoutError):
            if not avisado: log.info("El TV no responde. Se espera a que se encienda"); avisado = True
            v.cambia_red(False)
            await asyncio.sleep(pausa)
            continue
        log.info("Conectado al TV"); avisado = False
        v.cambia_red(True)
        await perdida(tv)
        v.cambia_red(False)


async def perdida(tv): await tv._remote_message_protocol.on_con_lost


async def principal(orden):
    ip = os.environ.get("TVTIMER_TV_IP", "")
    if not ip: sys.exit("Falta TVTIMER_TV_IP en .env")
    tv = remoto(ip, os.environ.get("TVTIMER_ENCENDIDO_DATOS", "/datos"))
    if orden == "vigilar": await tv.async_generate_cert_if_missing()
    await {"emparejar": emparejar, "vigilar": vigilar}[orden](tv)


if __name__ == "__main__":
    logging.basicConfig(level=logging.INFO, format="%(asctime)s %(message)s")
    logging.getLogger("androidtvremote2").setLevel(logging.WARNING)
    if len(sys.argv) != 2 or sys.argv[1] not in ("emparejar", "vigilar"): sys.exit(__doc__)
    try: asyncio.run(principal(sys.argv[1]))
    except SinEmparejar: sys.exit("Falta emparejar el TV: docker compose run --rm encendido emparejar")
    except (CannotConnect, ConnectionClosed): sys.exit("No se pudo conectar con el TV. Comprueba que esté encendido y su IP.")
    except KeyboardInterrupt: pass
