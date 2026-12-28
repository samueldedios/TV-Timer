# Seguridad

Para avisar de una vulnerabilidad, usa **Security > Report a vulnerability** en GitHub si está disponible. Si no, abre un issue que diga solo que encontraste un problema de seguridad, sin los detalles. Solo se corrige la última versión.

*To report a vulnerability, use GitHub's private reporting if available; otherwise open an issue without details.*

## Contra quién protege

TV Timer está hecha para que un niño con el control remoto no se salte la regla. No protege de alguien con una PC, `adb`, o acceso a los ajustes de fábrica del TV.

| Decisión | Motivo |
|---|---|
| El PIN se guarda como SHA-256 con sal, en datos privados de la app | Evita leerlo a simple vista. Son cuatro cifras: quien pueda leer los datos de la app puede probar las 10 000. Lo que lo protege es el límite de intentos |
| Tres errores bloquean 5 minutos, y la espera sobrevive a un reinicio | Impide probar todas las combinaciones con el control |
| `allowBackup="false"` | El PIN y los límites no salen en una copia de seguridad |
| La clave de la depuración local se crea en el TV y no sale de él | Es la que usa **Dar permisos con un botón**, que solo se conecta a `127.0.0.1`. Al terminar conviene apagar la depuración |
| La página del registro usa un código al azar, solo atiende la red local y se cierra sola | Evita que quede abierta |
| Los envíos al servidor van firmados con HMAC-SHA256 | La clave nunca viaja. Sin HTTPS, el contenido sí se puede leer en la red |
| La edición directa no declara Accesibilidad, notificaciones ni administrador | Menos permisos. Las pruebas automáticas lo comprueban en cada cambio |

## Clave de firma

`clave.jks` no está en el repositorio, y `.gitignore` la excluye. La contraseña que aparece en `compilar.sh` es la de un almacén local de desarrollo; para publicar tu propia versión, define `ALMACEN` y `CLAVE_ALMACEN`.
