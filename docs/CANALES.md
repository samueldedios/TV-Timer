# Canales de versiones

Cada versión pasa por tres canales antes de llegar a todas las casas. Un TV elige el suyo en **Acerca de > Actualizaciones**.

| Canal | Rama | Para quién | Sale cuando |
|---|---|---|---|
| Alfa | `alfa` | El TV de pruebas de quien desarrolla | Pasan las pruebas en la PC |
| Beta | `beta` | Pocos TV de personas que aceptan probar | La alfa se vio funcionar en un TV real |
| Oficial | `main` | Todos | La beta lleva unos días sin fallas |

```
trabajo ──> alfa ──> beta ──> main (oficial)
```

- **El APK no se vuelve a compilar al subir de canal.** El que llega a oficial es, byte por byte, el que se probó.
- **Un TV en beta también mira el oficial, y uno en alfa mira los tres.** Se queda con la versión más nueva.
- **No se puede bajar de versión.** Al volver al canal oficial, el TV espera a que salga una oficial más nueva.

## Paso a paso

| Paso | Orden |
|---|---|
| 1. Ponerse en la rama de trabajo | `git checkout alfa && git pull` |
| 2. Cambiar el número | `python3 herramientas/version.py 3.44` |
| 3. Escribir el cambio y sus notas, y guardarlos | `git commit` |
| 4. Publicar en alfa | `./herramientas/canal.sh alfa` |
| 5. Probarla en un TV real | La lista de [VERIFICACION.md](VERIFICACION.md#2-en-un-tv) |
| 6. Subirla a beta | `./herramientas/canal.sh beta` |
| 7. Esperar unos días sin fallas | |
| 8. Subirla a oficial | `./herramientas/canal.sh oficial` |

Si la alfa falla, se corrige y se publica otra con el último número más alto: 3.44, 3.44.1, 3.44.2. A oficial llega la que pasó las pruebas, aunque se salten números.

`canal.sh` se detiene si hay cambios sin guardar, si la verificación falla, si las pruebas de GitHub no terminaron bien o si el canal de destino tiene algo que falta en el de origen. Para firmar necesita la clave: `ALMACEN` y `CLAVE_ALMACEN`, como en `compilar.sh`.

## Si una versión sale mal

1. **Retirarla.** Se devuelve el anterior `apk/actualizacion.json` del canal, con sus APK: `git revert` del commit y `git push`. Los TV que aún no la instalaron dejan de verla.
2. **Corregirla.** Los que ya la instalaron solo salen de ella con una versión más nueva. Se corrige en alfa y se sube.

Una corrección urgente sigue el mismo camino, solo que más rápido. Si se hizo directo en `main`, hay que unirla después: `git checkout alfa && git merge origin/main`.

## Qué lee el TV

`apk/actualizacion.json` de cada rama: versión, notas, tamaño y huella SHA-256 de los APK. Lo escribe `herramientas/anunciar.py`. Android exige además la firma de siempre, así que ningún canal puede instalar otra app.
