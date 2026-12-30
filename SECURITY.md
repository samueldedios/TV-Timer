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
| El control web viene apagado y solo atiende a la red de casa | Nadie de fuera llega, salvo que abras el puerto. No lo hagas: usa una VPN |
| La contraseña del control web nunca viaja ni se guarda | El navegador demuestra que la sabe con el esquema de SCRAM (RFC 5802, PBKDF2 de 20 000 vueltas). El TV guarda un resumen que no sirve para entrar. Quien grabe un ingreso por `http` sí puede probar contraseñas por su cuenta: una corta o común se adivina. Usa una larga, o activa la conexión segura |
| El historial importado se revisa entero antes de guardar nada, y solo se lee con sesión | Un archivo dañado o preparado no cambia los datos ni agota la memoria |
| El informe en PDF se arma en el navegador y la copia exportada puede llevar títulos de videos | Nada sale de la red de casa, pero el archivo queda donde lo guardes: trátalo como privado |
| El usuario del control web se muestra antes de entrar | Sirve para reconocer la cuenta y para el gestor de contraseñas. No es un secreto: lo que protege es la contraseña |
| Tres contraseñas equivocadas desde un equipo lo hacen esperar 5 minutos | Impide probar muchas |
| La contraseña se crea con un código del TV, detrás del PIN, de un solo uso y 10 minutos | Solo un adulto con acceso al TV puede ponerla o cambiarla |
| Se exige la dirección IP o el nombre de este TV, el mismo origen y una cabecera propia | Una página web ajena no puede dar órdenes al TV a través de tu navegador |
| Cambiar el PIN desde la web pide otra vez la contraseña. El PIN va tapado con un resumen de ella y un número de un solo uso, y la prueba lo incluye | Copiar la sesión no alcanza para cambiarlo, y quien espíe la red no lo lee ni lo altera |
| **Conexión segura** cifra el control web con TLS 1.2 o 1.3 y un certificado que crea el TV. Al activarla se cierran las sesiones, y por `http` solo queda la página que instala el certificado | Nadie en la red puede leer ni copiar la sesión. La galleta lleva `Secure` y el prefijo `__Host-` |
| La raíz de ese certificado solo vale para nombres `.local`, `.lan` y `.home.arpa` y para direcciones privadas (restricción crítica, RFC 5280) | Aunque alguien robara su clave del TV, no podría suplantar una página de internet en los celulares que la instalaron |
| El certificado se baja por `http`: antes de instalarlo hay que comparar su huella SHA-256 con la que muestra el TV | Es el único momento en que alguien que controle la red podría entregar otro |
| Sin conexión, la página instalada guarda solo sus archivos | Nada de `/api/` queda en el celular |
| La pantalla del PIN muestra la dirección del control web, en QR y escrita | La ve cualquiera en la sala: sin la contraseña no se entra. El código para crearla o cambiarla solo sale en **Control web**, después del PIN |
| El nombre del TV solo se anuncia en la red de casa, con el control web activo | Usa mDNS (RFC 6762). Publica el nombre y la IP, nada más. Los finales aceptados (`.local`, `.lan`, `.home.arpa`) no se pueden registrar en internet, así que una página ajena no puede usarlos para llegar al TV |
| La hora se pide por NTP a un servidor público y luego avanza con un contador que no se puede cambiar | Mover el reloj de Android no da más tiempo. NTP no va firmado: solo se acepta la respuesta que repite un número al azar y una hora posible. Quien controle la red de casa podría falsearla |
| La temperatura es opcional y no lleva datos de la familia | Solo si se pone una ciudad. open-meteo.com recibe por HTTPS la búsqueda de esa ciudad, la zona redondeada a unos 11 km y la IP pública de la casa; ni el modelo del TV ni su nombre |
| La app se actualiza sola solo desde su repositorio, y cuando un adulto lo pide | Busca dos veces al día en `raw.githubusercontent.com`, por HTTPS; se puede apagar. GitHub ve la IP pública de la casa, no el modelo ni el nombre del TV. La dirección está fija en el código. Se comprueba la huella SHA-256 del archivo y Android rechaza uno sin la misma firma: quien controlara el repositorio no podría instalar otra app sin la clave. La edición de F-Droid no lleva esta función |
| El archivo de configuración no lleva secretos | Trae los nombres de los hijos y las apps del TV, pero no el PIN, las contraseñas, las sesiones ni el vínculo con el panel. Exportar e importar exigen sesión |
| Para pasar de la IP al nombre sin repetir la contraseña se usa un pase de un solo uso y un minuto | Solo lo pide quien ya entró |
| **Suspender la protección** pide el PIN, con los mismos tres intentos, y dura 12 horas como máximo | Nadie la deja apagada por olvido |
| Las capturas y la vista en vivo vienen apagadas y el TV avisa a quien lo ve | Nadie debería ser visto o grabado sin saberlo |
| **Reiniciar el TV** desde la web exige la depuración activada; la vista en vivo puede usarla | Android no permite que una app lo haga sola. Dejarla activada tiene un costo: otro equipo de tu red puede pedir conexión, aunque el TV pregunta antes de aceptar. Si no usas ese botón, apágala |
| El control remoto de la web solo tiene los botones de un control, sin números ni texto. Con el bloqueo puesto, las teclas van al bloqueo y nunca a la app de atrás | Quien entra a la web ya puede desbloquear; lo que se evita es que una tecla se cuele |
| Al elegir el PIN desde la web, cada casilla empieza en una cifra al azar. Mientras se escribe un PIN no hay vista en vivo ni capturas | La página viaja sin cifrar: ni las flechas ni la imagen deben revelarlo |
| La vista en vivo no se guarda y necesita un permiso que se da en el TV | Por la depuración local, aceptada una vez, o con el aviso de Android. **Dar permisos con un botón** guarda también el permiso de Android (`PROJECT_MEDIA`), así que sigue funcionando si luego apagas la depuración. Se retira con `adb shell appops set io.github.samueldedios.tvtimer PROJECT_MEDIA default` |
| La página del registro usa un código al azar, solo atiende la red local y se cierra sola | Evita que quede abierta |
| Los envíos al servidor van firmados con HMAC-SHA256 | La clave nunca viaja. Sin HTTPS, el contenido sí se puede leer en la red |
| El vínculo con TV Timer Server usa una clave ECDSA creada en el TV, que no sale de él | El servidor solo guarda la parte pública: quien copie su base de datos no puede hacerse pasar por el TV |
| Vincular pide un código, comparar un número y el PIN | Nadie agrega el TV a su cuenta sin un adulto delante |
| Con un certificado propio, el TV muestra su huella y desde ahí solo acepta ese o uno de una autoridad conocida | Hay que compararla con la del panel: es lo que descarta a un intermediario en la red |
| El panel solo recibe datos | No existe una orden que pueda enviar al TV |
| **Activar todas las funciones** instala por `adb` un APK de este repositorio, en el mismo TV | Lo pide un adulto con el PIN puesto y el TV pregunta antes de aceptar la conexión. Se comprueba la huella SHA-256 y Android exige la misma firma. Agrega Accesibilidad y notificaciones sin quitar las de otras apps. Las ediciones de Google Play y F-Droid no lo llevan |
| Recién instalada, la app no declara Accesibilidad, notificaciones ni administrador | Menos permisos. Las pruebas automáticas lo comprueban en cada cambio |

## Lo que el control web no resuelve

Dentro de casa no hay HTTPS: ninguna autoridad da certificados para una IP privada, y uno propio obligaría a aceptar una advertencia. Por eso, alguien que ya esté dentro de tu red y espíe el tráfico **no ve la contraseña, pero podría adivinar una fácil, ver los datos o copiar una sesión abierta**. Si te preocupa, pon el TV en una red aparte, o entra por una VPN o un proxy con HTTPS que llame al TV por su IP. **Cerrar en todos los equipos** anula las sesiones.

## Clave de firma

`clave.jks` no está en el repositorio, y `.gitignore` la excluye. La contraseña que aparece en `compilar.sh` es la de un almacén local de desarrollo; para publicar tu propia versión, define `ALMACEN` y `CLAVE_ALMACEN`.
