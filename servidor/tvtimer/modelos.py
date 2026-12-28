# SPDX-License-Identifier: GPL-3.0-or-later
# Copyright (C) 2026 Samuel Dedios
import datetime as dt
from typing import Annotated, Literal
from uuid import UUID

from pydantic import BaseModel, ConfigDict, Field

Segundos = Annotated[int, Field(ge=0, le=172800)]
Paquete = Annotated[str, Field(pattern=r"^[A-Za-z0-9_.]{1,150}$")]
Motivo = Literal["ninguno", "manual", "ciclo", "dormir", "total_tv", "app", "permiso"]


class Base(BaseModel):
    model_config = ConfigDict(extra="forbid")


class Tv(Base):
    usado_s: Segundos
    limite_s: Segundos | None


class Ciclo(Base):
    activo: bool
    usado_s: Segundos
    restante_s: Segundos


class App(Base):
    paquete: Paquete
    nombre: Annotated[str, Field(min_length=1, max_length=150)]
    usado_s: Segundos
    limite_s: Segundos | None
    pausas: Annotated[int, Field(ge=0, le=100000)]


class Evento(Base):
    id: UUID
    t: Annotated[int, Field(ge=0, le=4102444800)]
    tipo: Literal["bloqueo", "libre", "extra"]
    motivo: Motivo
    minutos: Annotated[int, Field(ge=-1, le=1440)]


class Resumen(Base):
    esquema: Literal[1]
    id: UUID
    enviado: Annotated[int, Field(ge=0, le=4102444800)]
    version: Annotated[str, Field(max_length=20)]
    dia: dt.date
    app_actual: Annotated[str, Field(pattern=r"^[A-Za-z0-9_.]{0,150}$")]
    bloqueo: Motivo
    tv: Tv
    ciclo: Ciclo
    apps: Annotated[list[App], Field(max_length=300)]
    eventos: Annotated[list[Evento], Field(max_length=200)]
