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
    for par in filter(None, (x.strip() for x in env.get("PAUSA_DISPOSITIVOS", "").split(","))):
        nombre, _, clave = par.partition(":")
        if not re.fullmatch(r"[a-z0-9_-]{1,32}", nombre):
            raise SystemExit(f"Nombre de dispositivo no válido: {nombre!r}")
        if len(clave) < 32:
            raise SystemExit(f"La clave de {nombre} debe tener al menos 32 caracteres (openssl rand -hex 32)")
        dispositivos[nombre] = clave.encode()
    if not dispositivos:
        raise SystemExit("Falta PAUSA_DISPOSITIVOS")
    token = env.get("PAUSA_TOKEN_LECTURA", "").encode()
    if len(token) < 32:
        raise SystemExit("PAUSA_TOKEN_LECTURA debe tener al menos 32 caracteres")
    return Config(dispositivos, token, env.get("PAUSA_BD", "/datos/pausa.db"), int(env.get("PAUSA_RETENCION_DIAS", "180")))
