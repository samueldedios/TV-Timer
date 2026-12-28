"""Comprueba Adb.java contra un TV simulado que verifica la firma y la clave como lo hace Android."""
import base64, os, pathlib, socket, struct, subprocess, sys, tempfile, threading
from cryptography.exceptions import InvalidSignature
from cryptography.hazmat.primitives import hashes
from cryptography.hazmat.primitives.asymmetric import padding, rsa, utils
R = pathlib.Path(__file__).resolve().parents[2]
N = lambda s: struct.unpack("<I", s)[0]


class TV(threading.Thread):
    def __init__(self, acepta=True, tls=False):
        super().__init__(daemon=True); self.acepta, self.tls, self.claves, self.pedidos, self.s = acepta, tls, [], 0, socket.create_server(("127.0.0.1", 0)); self.puerto = self.s.getsockname()[1]; self.start()
    def run(self):
        while True:
            c, _ = self.s.accept()
            try: self.atiende(c)
            except (ConnectionError, struct.error): pass
            finally: c.close()
    def lee(self, c):
        def ex(n):
            b = b""
            while len(b) < n:
                q = c.recv(n - len(b))
                if not q: raise ConnectionError
                b += q
            return b
        k, a, b, l, s, m = struct.unpack("<4s5I", ex(24)); d = ex(l)
        assert m == N(k) ^ 0xffffffff and s == sum(d)
        return k, a, b, d
    def manda(self, c, k, a, b, d=b""): c.sendall(struct.pack("<4s5I", k, a, b, len(d), sum(d), N(k) ^ 0xffffffff) + d)
    def atiende(self, c):
        k, v, _, d = self.lee(c); assert k == b"CNXN" and d.startswith(b"host::")
        if self.tls: self.manda(c, b"STLS", 0x01000000, 0); return
        while True:
            reto = os.urandom(20); self.manda(c, b"AUTH", 1, 0, reto)
            k, t, _, d = self.lee(c); assert k == b"AUTH"
            if t == 2:
                ok = False
                for p in self.claves:
                    try: p.verify(d, reto, padding.PKCS1v15(), utils.Prehashed(hashes.SHA1())); ok = True
                    except InvalidSignature: pass
                if ok: break
            else:
                self.pedidos += 1
                b = base64.b64decode(d.split(b" ")[0]); w, inv = struct.unpack("<2I", b[:8]); n = int.from_bytes(b[8:264], "little"); rr = int.from_bytes(b[264:520], "little"); e = N(b[520:524])
                assert (len(b), w, e) == (524, 64, 65537) and d.endswith(b"\0") and (inv * n + 1) % 2**32 == 0 and rr == pow(2, 4096, n)
                if not self.acepta:
                    import time; time.sleep(7); return
                self.claves.append(rsa.RSAPublicNumbers(e, n).public_key()); break
        self.manda(c, b"CNXN", 0x01000000, 4096, b"device::")
        while True:
            k, a, b, d = self.lee(c)
            if k != b"OPEN": continue
            self.manda(c, b"OKAY", 9, a)
            for t in ([b"AUTO_START: ", b"allow\n"] if b"appops" in d else [b"i" * 262144] * 32 if d.startswith(b"exec:screencap") else [b"x" * 4000] * 5):
                self.manda(c, b"WRTE", 9, a, t); r = self.lee(c); assert r[0] == b"OKAY"
            self.manda(c, b"CLSE", 9, a)


def corre(puerto, clave, *mas): return subprocess.run(["java", "-cp", R / "build/adb", "io.github.samueldedios.tvtimer.PruebaAdb", str(puerto), clave, *mas], capture_output=True, text=True).stdout.split("\n")[:-1]


with tempfile.TemporaryDirectory() as t:
    k = t + "/clave"; tv = TV()
    for _ in range(2):
        r = corre(tv.puerto, k)
        assert r == ["AUTO_START: allow", "20000"], r
    assert tv.pedidos == 1, "la segunda vez no debe volver a preguntar"
    assert corre(tv.puerto, k, "ver") == [f"imagen {262144 * 32}"] and tv.pedidos == 1, "la pantalla llega entera"
    otro = TV()
    assert corre(otro.puerto, k, "ver") == ["SinPermiso"] and otro.pedidos == 0, "sin permiso previo no debe mostrar el aviso"
    assert corre(TV(acepta=False).puerto, k)[0].startswith("SinPermiso")
    assert corre(TV(tls=True).puerto, k)[0].startswith("SinConexion")
    assert corre(1, k)[0].startswith("SinConexion")
print("depuración local: conecta, firma, pide permiso una sola vez y lee respuestas")
