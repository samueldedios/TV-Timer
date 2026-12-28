# SPDX-License-Identifier: GPL-3.0-or-later
# Copyright (C) 2026 Samuel Dedios
import os
import re
from dataclasses import dataclass


@dataclass(frozen=True)
class Config:
    dispositivos: dict[str, bytes]
    token: bytes
    bd: str
    retencion: int


def leer(env=os.environ) -> Config:
    dispositivos = {}
    for par in filter(None, (x.strip() for x in env.get("TVTIMER_DISPOSITIVOS", "").split(","))):
        nombre, _, clave = par.partition(":")
        if not re.fullmatch(r"[a-z0-9_-]{1,32}", nombre):
            raise SystemExit(f"Nombre de dispositivo no válido: {nombre!r}")
        if len(clave) < 32:
            raise SystemExit(f"La clave de {nombre} debe tener al menos 32 caracteres (openssl rand -hex 32)")
        dispositivos[nombre] = clave.encode()
    if not dispositivos:
        raise SystemExit("Falta TVTIMER_DISPOSITIVOS")
    token = env.get("TVTIMER_TOKEN_LECTURA", "").encode()
    if len(token) < 32:
        raise SystemExit("TVTIMER_TOKEN_LECTURA debe tener al menos 32 caracteres")
    return Config(dispositivos, token, env.get("TVTIMER_BD", "/datos/tvtimer.db"), int(env.get("TVTIMER_RETENCION_DIAS", "180")))
