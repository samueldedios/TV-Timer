#!/usr/bin/env python3
"""Arma el APK para volver de desarrollo a la versión oficial.

Android no deja instalar un número interno (versionCode) menor que el que tiene el TV. Aquí se toma
el APK oficial tal cual, se le pone un número mayor y se firma de nuevo. El código es el mismo.

Uso: ALMACEN=clave.jks python3 herramientas/regreso.py OFICIAL.apk NUMERO SALIDA.apk
"""
import os, pathlib, struct, subprocess, sys, tempfile, zipfile

VERSION_CODE = 0x0101021B


def numerar(datos, numero):
    """Cambia android:versionCode en el manifiesto compilado."""
    b, ids, cambios, pos = bytearray(datos), (), 0, 8
    while pos < len(b):
        tipo, cab, tam = struct.unpack_from("<HHI", b, pos)
        if tipo == 0x0180:  # mapa de recursos
            ids = struct.unpack_from(f"<{(tam - cab) // 4}I", b, pos + cab)
        elif tipo == 0x0102:  # inicio de elemento
            ini, ancho, n = struct.unpack_from("<HHH", b, pos + cab + 8)
            for i in range(n):
                a = pos + cab + ini + i * ancho
                nombre = struct.unpack_from("<I", b, a + 4)[0]
                if nombre < len(ids) and ids[nombre] == VERSION_CODE:
                    if numero <= struct.unpack_from("<I", b, a + 16)[0]: sys.exit("el número debe ser mayor que el oficial")
                    struct.pack_into("<I", b, a + 16, numero)
                    cambios += 1
        pos += tam
    if cambios != 1: sys.exit(f"se esperaba un versionCode y hay {cambios}")
    return bytes(b)


if len(sys.argv) != 4: sys.exit(__doc__)
oficial, numero, salida = sys.argv[1], int(sys.argv[2]), sys.argv[3]
os.environ.setdefault("CLAVE_ALMACEN", "tvtimer")
with tempfile.TemporaryDirectory() as t:
    a, b = pathlib.Path(t, "a.apk"), pathlib.Path(t, "b.apk")
    with zipfile.ZipFile(oficial) as e, zipfile.ZipFile(a, "w") as s:
        for i in e.infolist():
            if i.filename.startswith("META-INF/"): continue  # la firma anterior
            n = zipfile.ZipInfo(i.filename)
            n.compress_type = i.compress_type
            d = e.read(i)
            s.writestr(n, numerar(d, numero) if i.filename == "AndroidManifest.xml" else d)
    subprocess.run(["zipalign", "-f", "-p", "4", a, b], check=True)
    subprocess.run(["apksigner", "sign", "--ks", os.environ.get("ALMACEN", "clave.jks"), "--ks-pass", "env:CLAVE_ALMACEN",
                    "--ks-key-alias", os.environ.get("ALIAS", "tvtimer"), "--out", salida, b], check=True)
subprocess.run(["apksigner", "verify", "--min-sdk-version", "21", salida], check=True)
