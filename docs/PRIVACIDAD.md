# Política de privacidad de TV Timer

Vigente desde el 29 de diciembre de 2026. [English](PRIVACY.md) · [Português](PRIVACIDADE.md)

TV Timer es una app de control parental para el televisor. La hace Samuel Dedios, en Lima, Perú. No tiene cuentas, publicidad, analíticas ni rastreadores, y **el autor no recibe ningún dato tuyo**.

## Qué guarda en el TV

| Dato | Para qué | Cuánto tiempo |
|---|---|---|
| Qué apps se usan, a qué hora, por cuánto tiempo y qué hijo inició | Aplicar los límites y armar el historial | Detalle: 31 días. Totales por día: unos 3 años |
| Lista de apps instaladas | Que elijas sus límites | No se guarda; se lee al mostrarla |
| Límites, horarios y nombres que escribas | Aplicar tus reglas | Hasta que los cambies |
| Tu PIN y la contraseña de la web | Que solo entre un adulto | Se guardan cifrados de forma que no se pueden leer |
| Título y canal de lo que se ve, y una miniatura por minuto | Ver qué se vio. **Viene apagado** y no está en todas las versiones | 31 días o 150 MB |
| Registro de fallas | Encontrar problemas | Los últimos avisos |

## Qué sale del TV

Solo la consulta de la hora y la de versiones nuevas, que se pueden apagar. Lo demás, únicamente si lo activas:

- **Hora:** se pide a time.cloudflare.com o, si no responde, a time.google.com cada seis horas. La consulta no lleva ningún dato tuyo. Se puede apagar o usar tu propio servidor en **Idioma y hora**.
- **Control web:** muestra estos datos en un celular o una PC de tu red, con usuario y contraseña. La conexión es http y no sale de tu casa.
- **Tu servidor:** si vinculas el TV con un TV Timer Server o activas la medición, los datos van solo a la dirección que tú pongas. A un TV Timer Server le llegan también el nombre de cada hijo y qué app se vio a cada hora, sin títulos ni imágenes.
- **Temperatura:** si escribes tu ciudad, se envía el nombre y después su ubicación aproximada a [open-meteo.com](https://open-meteo.com/en/terms).
- **Versiones nuevas:** la app que se baja de GitHub consulta ahí si hay una versión nueva. Se puede apagar. Las de las tiendas no lo hacen.

Como en cualquier conexión, esos servicios ven la dirección IP de tu casa. TV Timer no vende ni comparte datos con nadie.

## Permisos

- **Acceso a uso:** saber qué app está en pantalla y contar su tiempo, también con TV Timer cerrada.
- **Mostrar sobre otras apps:** la pantalla de bloqueo y el cronómetro.
- **Accesibilidad y acceso a notificaciones,** solo si activas todas las funciones: reconocer Shorts, títulos y pausas. No se lee lo que escribes ni se guardan tus notificaciones.
- **Captura de pantalla,** solo si activas la vista en vivo. El TV avisa a quien lo ve.

## Niños

La configura un adulto, y los datos de los niños quedan en su TV. Puedes usarla sin escribir nombres.

## Borrar los datos

El historial, los totales y las capturas se borran en la web, en **Historial > Copia del historial**. Al desinstalar la app se borra todo. Android no hace copia de estos datos en la nube. Los que hayas enviado a tu servidor se borran en tu servidor.

## Preguntas

Escribe en [github.com/samueldedios/TV-Timer/issues](https://github.com/samueldedios/TV-Timer/issues). Es público: no pongas datos personales. Los cambios de esta política quedan en la [historia de este archivo](https://github.com/samueldedios/TV-Timer/commits/main/docs/PRIVACIDAD.md).
