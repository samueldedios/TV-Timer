"""Pone foregroundServiceType=specialUse (API 34) en el manifiesto compilado.

El aapt de Ubuntu solo conoce los tipos hasta la API 33. El manifiesto declara
"dataSync" como marcador y aquí se cambia por 0x40000000. Falla si no hay
exactamente un marcador.
"""
import struct
import sys
import zipfile

ATRIBUTO, MARCADOR, SPECIAL_USE, MEDIA_PROJECTION = 0x01010599, 0x1, 0x40000000, 0x20


def parchar(datos: bytes) -> bytes:
    b = bytearray(datos)
    ids, cambios, pos = [], 0, 8
    while pos < len(b):
        tipo, cab, tam = struct.unpack_from("<HHI", b, pos)
        if tipo == 0x0180:  # mapa de recursos
            ids = struct.unpack_from(f"<{(tam - cab) // 4}I", b, pos + cab)
        elif tipo == 0x0102:  # inicio de elemento
            ini, ancho, n = struct.unpack_from("<HHH", b, pos + cab + 8)
            for i in range(n):
                a = pos + cab + ini + i * ancho
                nombre = struct.unpack_from("<I", b, a + 4)[0]
                if nombre < len(ids) and ids[nombre] == ATRIBUTO:
                    if struct.unpack_from("<I", b, a + 16)[0] == MEDIA_PROJECTION:
                        continue  # el espejo de la pantalla ya lleva su tipo
                    assert struct.unpack_from("<I", b, a + 16)[0] == MARCADOR, "marcador inesperado"
                    struct.pack_into("<I", b, a + 16, SPECIAL_USE)
                    cambios += 1
        pos += tam
    assert cambios == 1, f"se esperaba 1 marcador y hay {cambios}"
    return bytes(b)


origen, destino = sys.argv[1:]
with zipfile.ZipFile(origen) as e, zipfile.ZipFile(destino, "w") as s:
    for i in e.infolist():
        d = e.read(i)
        # Fecha fija: el mismo código da siempre el mismo APK, y F-Droid puede comprobarlo.
        n = zipfile.ZipInfo(i.filename)
        n.compress_type = i.compress_type
        s.writestr(n, parchar(d) if i.filename == "AndroidManifest.xml" else d)
