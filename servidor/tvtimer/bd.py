# SPDX-License-Identifier: GPL-3.0-or-later
# Copyright (C) 2026 Samuel Dedios
import contextlib
import sqlite3
import time

ESQUEMA = """
CREATE TABLE IF NOT EXISTS estado(
  dispositivo TEXT PRIMARY KEY, enviado INTEGER NOT NULL, recibido INTEGER NOT NULL, version TEXT NOT NULL,
  dia TEXT NOT NULL, app_actual TEXT NOT NULL, bloqueo TEXT NOT NULL, tv_usado_s INTEGER NOT NULL, tv_limite_s INTEGER,
  ciclo_activo INTEGER NOT NULL, ciclo_usado_s INTEGER NOT NULL, ciclo_restante_s INTEGER NOT NULL);
CREATE TABLE IF NOT EXISTS uso_tv(
  dispositivo TEXT, dia TEXT, usado_s INTEGER NOT NULL, limite_s INTEGER, PRIMARY KEY(dispositivo, dia)) WITHOUT ROWID;
CREATE TABLE IF NOT EXISTS uso_app(
  dispositivo TEXT, dia TEXT, paquete TEXT, nombre TEXT NOT NULL, usado_s INTEGER NOT NULL, limite_s INTEGER,
  pausas INTEGER NOT NULL, PRIMARY KEY(dispositivo, dia, paquete)) WITHOUT ROWID;
CREATE TABLE IF NOT EXISTS eventos(
  id TEXT PRIMARY KEY, dispositivo TEXT NOT NULL, t INTEGER NOT NULL, tipo TEXT NOT NULL, motivo TEXT NOT NULL,
  minutos INTEGER NOT NULL) WITHOUT ROWID;
CREATE INDEX IF NOT EXISTS eventos_t ON eventos(dispositivo, t);
CREATE TABLE IF NOT EXISTS recibidos(id TEXT PRIMARY KEY, t INTEGER NOT NULL) WITHOUT ROWID;
"""


@contextlib.contextmanager
def abrir(ruta: str):
    c = sqlite3.connect(ruta, timeout=5)
    c.row_factory = sqlite3.Row
    try:
        with c:
            yield c
    finally:
        c.close()


def crear(ruta: str) -> None:
    with abrir(ruta) as c:
        c.execute("PRAGMA journal_mode=WAL")
        c.executescript(ESQUEMA)


def guardar(c, dispositivo: str, r, retencion: int) -> bool:
    """Guarda el resumen. Devuelve False si ya se había recibido (reintento o repetición)."""
    ahora = int(time.time())
    if c.execute("INSERT OR IGNORE INTO recibidos VALUES(?,?)", (str(r.id), ahora)).rowcount == 0:
        return False
    c.executemany("INSERT OR IGNORE INTO eventos VALUES(?,?,?,?,?,?)",
                  [(str(e.id), dispositivo, e.t, e.tipo, e.motivo, e.minutos) for e in r.eventos])
    previo = c.execute("SELECT enviado FROM estado WHERE dispositivo=?", (dispositivo,)).fetchone()
    if previo and previo["enviado"] > r.enviado:
        return True  # llegó tarde: sus eventos sirven, sus totales ya están superados
    dia = r.dia.isoformat()
    c.execute("INSERT OR REPLACE INTO estado VALUES(?,?,?,?,?,?,?,?,?,?,?,?)",
              (dispositivo, r.enviado, ahora, r.version, dia, r.app_actual, r.bloqueo, r.tv.usado_s, r.tv.limite_s,
               r.ciclo.activo, r.ciclo.usado_s, r.ciclo.restante_s))
    c.execute("INSERT OR REPLACE INTO uso_tv VALUES(?,?,?,?)", (dispositivo, dia, r.tv.usado_s, r.tv.limite_s))
    c.executemany("INSERT OR REPLACE INTO uso_app VALUES(?,?,?,?,?,?,?)",
                  [(dispositivo, dia, a.paquete, a.nombre, a.usado_s, a.limite_s, a.pausas) for a in r.apps])
    c.execute("DELETE FROM recibidos WHERE t<?", (ahora - 86400,))
    corte = f"-{retencion} days"
    c.execute("DELETE FROM uso_tv WHERE dia<date('now',?)", (corte,))
    c.execute("DELETE FROM uso_app WHERE dia<date('now',?)", (corte,))
    c.execute("DELETE FROM eventos WHERE t<?", (ahora - retencion * 86400,))
    return True
