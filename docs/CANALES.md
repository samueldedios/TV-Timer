# Ramas y canales

Hay dos ramas, y cada una es un canal de actualizaciones de la app. Un TV elige el suyo en **Acerca de > Actualizaciones**.

| Rama | Canal en la app | Para quién |
|---|---|---|
| `develop` | Desarrollo | El TV de pruebas |
| `main` | Oficial, el que viene puesto | Todos |

```
trabajo ──> develop ──(probada en un TV)──> main
```

- **Se trabaja en `develop`.** `main` solo recibe lo que ya se probó, y nunca se edita directo.
- **El APK no se vuelve a compilar al pasar a `main`.** El oficial es, byte por byte, el que se probó.
- **Un TV en desarrollo también mira el canal oficial** y se queda con la versión más nueva.
- **Se puede volver a la oficial**, aunque sea anterior, sin perder datos: **Actualizaciones > Volver a la oficial**. Android no deja instalar un número interno menor. Por eso, con cada versión de desarrollo se publica también la oficial, con el mismo código y un número mayor: `herramientas/regreso.py`.
- **La que pasa a oficial lleva su propio número**, mayor que el de cualquier regreso. Se publica con `canal.sh develop candidata`.
- **Una versión de desarrollo se reconoce** en la pantalla de ingreso por la ficha con la cucaracha.

## Paso a paso

| Paso | Orden |
|---|---|
| 1. Ponerse en la rama de trabajo | `git checkout develop && git pull` |
| 2. Cambiar el número | `python3 herramientas/version.py 3.44` |
| 3. Escribir el cambio y sus notas, y guardarlos | `git commit` |
| 4. Publicar en desarrollo | `./herramientas/canal.sh develop` |
| 5. Probarla en un TV real, unos días | La lista de [VERIFICACION.md](VERIFICACION.md#2-en-un-tv) |
| 6. Darle su número final y publicarla sin regreso | `python3 herramientas/version.py 3.44.1`, `git commit` y `./herramientas/canal.sh develop candidata` |
| 7. Pasarla a oficial | `./herramientas/canal.sh main` |

Si falla en el TV, se corrige y se publica otra con el último número más alto: 3.44, 3.44.1, 3.44.2. A `main` llega la que pasó las pruebas, aunque se salten números.

`canal.sh` se detiene si hay cambios sin guardar, si la verificación falla, si las pruebas de GitHub no terminaron bien o si `main` tiene algo que falta en `develop`. Para firmar necesita la clave: `ALMACEN` y `CLAVE_ALMACEN`, como en `compilar.sh`. Para pasar a `main` usa [GitHub CLI](https://cli.github.com).

## Si una versión sale mal

1. **Retirarla.** Se devuelve el `apk/actualizacion.json` anterior de esa rama, con sus APK: `git revert` del commit y `git push`. Los TV que aún no la instalaron dejan de verla.
2. **Corregirla.** Los que ya la instalaron desde desarrollo pueden volver a la oficial. Si ya era la oficial, solo salen de ella con una versión más nueva. Se corrige en `develop` y se pasa a `main`.

Una corrección urgente sigue el mismo camino, solo que más rápido.

## Qué lee el TV

`apk/actualizacion.json` de cada rama: versión, notas, tamaño y huella SHA-256 de los APK. Lo escribe `herramientas/anunciar.py`. Android exige además la firma de siempre, así que ningún canal puede instalar otra app.
