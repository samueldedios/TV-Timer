import asyncio, sys, pathlib
import pytest
sys.path.insert(0, str(pathlib.Path(__file__).parents[1]))
pytest.importorskip("androidtvremote2")
from androidtvremote2 import CannotConnect, InvalidAuth
from tvtimer.encendido import ENLACE, Vigilante, SinEmparejar, vigilar


def nuevo():
    v, h = [], [0]
    return Vigilante(v.append, lambda: h[0]), v, h


def test_abre_al_encender_y_no_al_apagar():
    x, v, _ = nuevo()
    for e in (True, False, True, True): x.cambia_encendido(e)
    assert v == ["encendido"]


def test_un_corte_breve_de_wifi_no_abre():
    x, v, h = nuevo(); x.encendido = True
    x.cambia_red(False); h[0] = 8; x.cambia_red(True)
    assert v == []


def test_un_reinicio_abre_y_en_espera_no():
    x, v, h = nuevo(); x.encendido = True
    x.cambia_red(False); h[0] = 10; x.cambia_red(False); h[0] = 45; x.cambia_red(True)
    assert v == ["volvió a la red"]
    x.encendido = False; x.cambia_red(False); h[0] = 200; x.cambia_red(True)
    assert len(v) == 1


class TV:
    """Imita la librería. guion: qué pasa en cada intento de conexión."""
    def __init__(self, guion): self.guion, self.enviados, self.intentos = guion, [], 0
    def add_is_on_updated_callback(self, f): self.on = f
    def send_launch_app_command(self, e): self.enviados.append(e)
    async def async_connect(self):
        self.intentos += 1
        p = self.guion.pop(0) if self.guion else InvalidAuth()
        if isinstance(p, Exception): raise p
        self._remote_message_protocol = type("P", (), {"on_con_lost": asyncio.get_running_loop().create_future()})()
        self.on(p)


def corre(tv, pasos):
    async def f():
        t = asyncio.create_task(vigilar(tv, (0, 0), pausa=.01))
        await asyncio.sleep(.03); await pasos(tv); await asyncio.sleep(.05)
        tv._remote_message_protocol.on_con_lost.set_result(None)
        with pytest.raises(SinEmparejar): await t
    asyncio.run(f())


def test_envia_el_enlace_al_salir_de_la_espera():
    tv = TV([False])
    async def pasos(x): x.on(True)
    corre(tv, pasos)
    assert tv.enviados == [ENLACE] * 2


def test_envia_el_enlace_tras_un_reinicio(monkeypatch):
    h = iter(range(0, 10000, 20)); monkeypatch.setattr(Vigilante.__init__, "__defaults__", (lambda: next(h), 15))
    tv = TV([CannotConnect(), CannotConnect(), CannotConnect(), True])
    async def pasos(x): pass
    corre(tv, pasos)
    assert tv.enviados == [ENLACE] * 2 and tv.intentos >= 4
