# Verificación y auditoría

Se hace antes de publicar cada versión. Tiene dos partes: un comando en la PC y una lista en un TV.

## 1. En la PC

```
./herramientas/verificar.sh
```

| Parte | Qué comprueba |
|---|---|
| Código | El formato |
| Reglas | Límites, descansos, horarios, PIN, intentos y registro |
| Turnos | El `Control` real de la app con un TV simulado. Incluye a un niño que toca todo al azar: no debe conseguir más tiempo, ver TV a la hora de dormir ni quedarse en el inicio del TV |
| Página web | Órdenes, sesión y peticiones hostiles; cada ajuste, en celular y PC, en tres idiomas |
| Conexiones | `adb`, vínculo con el panel y servidor de medición |
| Textos | Completos en tres idiomas; enlaces de la documentación que existen |
| APK | Firma, versión, y que la edición directa no pida permisos sensibles |
| Google Play | Con `BUNDLETOOL`: arma el paquete y comprueba permisos, declaraciones, código y gráficos |
| Claves | Ni archivos de claves ni contraseñas en el historial |
| Dependencias | Sin fallos conocidos |

Lo que falte instalar se salta y se dice. GitHub repite lo esencial con cada cambio en `main`.

Para buscar más a fondo en los turnos, después de compilar:

```
java -cp "build/turnos:/usr/share/java/json-android.jar:/usr/lib/android-sdk/platforms/android-23/android.jar" io.github.samueldedios.tvtimer.PruebaTurnos 1500
```

## 2. En un TV

Esto no se puede comprobar en la PC. Conviene hacerlo en un TV con la marca que más se use.

- [ ] **Encender:** tras reiniciar, salen la entrada y los círculos.
- [ ] **Niño:** entra, abre una app y la cierra con Atrás y con Inicio. Vuelve a su bienvenida.
- [ ] **App pesada:** la bienvenida no aparece mientras carga.
- [ ] **Padre:** entra con el PIN, abre TV Timer y pulsa Atrás. Su turno sigue.
- [ ] **Un programa más:** se da de 10 minutos, se apaga y se prende el TV. Al cumplirse pide el código de un adulto.
- [ ] **Horario permitido:** el cierre de hoy se pone dentro de 5 minutos. El TV se bloquea y salen los personajes durmiendo.
- [ ] **Control web con el TV apagado:** se activa, se apaga el TV con el control y a los 10 minutos la página sigue abriendo desde el celular.
- [ ] **PIN equivocado** tres veces: hay que esperar 5 minutos, también después de reiniciar.
- [ ] **Activar todas las funciones:** desde la app recién instalada, con y sin la depuración encendida. Se cierra, vuelve sola, conserva el PIN y los límites, y dice «Todas las funciones están activas».
- [ ] **Acceso a uso:** la primera vez explica qué mide; con **Ahora no** no abre los ajustes.
- [ ] **Menú:** entra completo en la pantalla y las flechas llegan a cada botón. Cada submenú baja hasta el final.
- [ ] **Web:** se entra desde el celular, se bloquea y se desbloquea.
- [ ] **Control remoto de la web:** en los círculos, en los ajustes, en el inicio del TV y en YouTube. Con el TV bloqueado, nada se mueve detrás.
- [ ] **Encender y apagar** desde la web, también tras 10 minutos en espera.
- [ ] **Sonido:** nada sigue sonando detrás del bloqueo.
- [ ] **Actualizar desde la app** a la versión siguiente, desde el TV y desde la web: baja, pide aceptar si hace falta, y al volver la protección sigue activa.
- [ ] **Actualizar** encima de la versión anterior conserva el PIN, los hijos y los límites.

## 3. Si algo falla

Un arreglo en las reglas o en los turnos lleva una prueba que falle sin él. Para lo que solo pasa en un TV, el registro está en **Acerca de > Registro de errores**.
