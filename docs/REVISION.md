# Revisión independiente

Hecha el 27 de diciembre de 2026 sobre la versión 2.5, por un revisor automático que no participó en el desarrollo. No hubo fallos críticos. Todo lo encontrado se corrigió en la 2.6. Las correcciones pasan las pruebas automáticas, pero no tuvieron una segunda revisión independiente ni se probaron en un TV.

| Hallazgo | Corrección en 2.6 |
|---|---|
| El protector de pantalla contaba como uso | Se detiene la cuenta en ambas ediciones |
| `conectar-tv.sh` podía apagar Accesibilidad | Ya no fuerza la detención de la app |
| La edición directa podía no volver si Android la cerraba | Comprobación cada 15 minutos y opción de seguir en segundo plano |
| Cambiar la zona horaria reiniciaba los límites | Una zona nueva exige el PIN |
| Los enlaces de descarga apuntaban a archivos no publicados | APK publicados con su suma |
| El límite de intentos de PIN se evitaba reabriendo la app | Contador único y guardado; espera de 1, 5, 15 y 30 minutos. Desde la 3.8, 5 minutos cada 3 errores |
| Quitar un permiso desactivaba la edición directa sin aviso | Bloquea el TV o avisa, según el permiso |
| Faltaba explicar los ajustes restringidos de Android 15 | Añadido en los tres README |
| La hora de regreso podía ser falsa | Calcula el primer momento realmente libre |
| Mantener OK enviaba el PIN 0000 | Se ignoran las repeticiones |
| Una pausa voluntaria larga no renovaba la sesión | Ahora sí |
| Barra casi vacía en la prueba y globo desincronizado | Usan la duración y la animación reales |
| SmartTube de F-Droid no contaba como YouTube | Añadido |

## Sin comprobar

Lo agregado desde la 2.6 no ha pasado por una revisión independiente.

- Todo lo que depende de un TV real: foco, botón Inicio, fluidez y pantallas de ajustes de cada marca.
- Que un anuncio corto no se confunda con un Short en la edición completa.
