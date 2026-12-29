# TV Timer en F-Droid

Todo está listo para enviarlo. **No antes del 27 de junio de 2027:** F-Droid pide [seis meses de desarrollo público](https://f-droid.org/docs/Inclusion_Policy/), y este repositorio empezó el 27 de diciembre de 2026.

| Qué | Dónde |
|---|---|
| Receta de compilación | [`io.github.samueldedios.tvtimer.yml`](io.github.samueldedios.tvtimer.yml) |
| Ficha en español, inglés y portugués | [`../fastlane/metadata/android`](../fastlane/metadata/android) |
| Prueba en el entorno de F-Droid | [`probar.sh`](probar.sh), en cada cambio |

Se envía la **edición directa**: se instala desde el TV y no pide Accesibilidad ni administrador del dispositivo.

## Antes de enviar

- [x] **Identificador.** `io.github.samueldedios.tvtimer`, que corresponde a esta cuenta de GitHub.
- [ ] **Capturas.** Las de la ficha son recreaciones. Cámbialas por capturas de un TV real, con los mismos nombres.
- [ ] **Probar en un TV** el APK que produce esta receta: usa el compilador `d8` de Google, y los APK de GitHub usan `dx`.
- [ ] **Etiqueta** `vX.Y` en el commit de la versión que se envía.
- [ ] En la receta, actualizar `versionName`, `versionCode`, `commit` (los 40 caracteres), `CurrentVersion` y `CurrentVersionCode`.

## Enviar

1. Crea una cuenta en [GitLab](https://gitlab.com) y haz un *fork* de [fdroiddata](https://gitlab.com/fdroid/fdroiddata).
2. En una rama llamada `io.github.samueldedios.tvtimer`, copia la receta a `metadata/io.github.samueldedios.tvtimer.yml`. Mensaje: `New App: io.github.samueldedios.tvtimer`.
3. Abre el *merge request*, completa la lista que aparece y espera a que las pruebas pasen.
4. Responde las preguntas de los revisores.

Con la receta aceptada, F-Droid detecta cada etiqueta nueva y publica la versión.

## En cada versión nueva

Agrega `changelogs/<versionCode>.txt` en los tres idiomas, con 500 letras como máximo. `compilar.sh` avisa si falta.

## Actualizaciones

Lo que pide cada tienda está en [docs/TIENDAS.md](../docs/TIENDAS.md). La app de GitHub se actualiza sola; la de F-Droid no. Con `SIN_FIRMA`, `compilar.sh` quita del manifiesto los permisos de instalar, y sin ellos la función no aparece ni consulta nada.

## Firma

F-Droid firma con su propia clave. Quien instaló el APK de GitHub debe desinstalarlo para pasar a la versión de F-Droid, y al revés. La compilación ya es repetible; para compartir la misma firma, los APK de GitHub tendrían que armarse con esta misma receta y declararse en `Binaries` y `AllowedAPKSigningKeys`.
