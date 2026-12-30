// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Context;
import android.content.Intent;
import android.content.Memoria;
import android.content.pm.PackageManager;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;

import java.lang.reflect.Field;
import java.util.Random;
import java.util.TimeZone;

/**
 * Los turnos completos con el {@link Control} real y un TV simulado: encender, elegir, abrir y
 * cerrar apps, dormir. Al final, un niño que toca todo al azar no debe conseguir más tiempo.
 */
public final class PruebaTurnos {
    private static final String YT = "com.google.android.youtube.tv",
            CINE = "com.prueba.cine",
            INICIO = PackageManager.INICIO;

    private static final int LUNES_10 = 10 * 60;

    private static Control k;
    private static String frente;
    private static int hechas;
    private static final Context C = new Context();

    private static final Anfitrion SERVICIO =
            new Anfitrion() {
                @Override
                public Context contexto() {
                    return C;
                }

                @Override
                public int tipoVentana() {
                    return 0;
                }

                @Override
                public void inicio() {
                    frente = INICIO;
                }

                @Override
                public void atras() {}

                @Override
                public boolean apagar() {
                    return true;
                }
            };

    private static void ok(boolean si, String que) {
        if (!si) throw new AssertionError(que + " | " + como());
        hechas++;
    }

    private static String como() {
        return "tipo="
                + k.tipo
                + " cubierto="
                + k.cubierto()
                + " pregunta="
                + k.ingreso.pregunta
                + " bienvenida="
                + k.ingreso.bienvenida
                + " sesion="
                + k.ingreso.sesion
                + " padre="
                + k.ingreso.padre
                + " unaMas="
                + k.reglas.unaMas
                + " frente="
                + frente;
    }

    /** El proceso de la app empieza de cero, con lo que tenía guardado. */
    private static void arrancar() throws Exception {
        Field f = Control.class.getDeclaredField("unico");
        f.setAccessible(true);
        f.set(null, null);
        Context.abierta = "";
        frente = INICIO;
        k = Control.de(C);
        pasar(1);
    }

    /** Un TV ya configurado, un lunes a esa hora, recién prendido. ajustes: clave, valor... */
    private static void nuevo(int minuto, Object... ajustes) throws Exception {
        Memoria m = new Memoria();
        Context.guardado = m;
        PowerManager.encendida = true;
        long lunes = 1767571200000L + minuto * Reglas.MIN;
        m.putLong("desfase", System.currentTimeMillis() - lunes);
        m.putString("pin", "x").putInt("arranque", 0).putString("zona", "UTC");
        m.putString("hijosLista", "0\t0\tMateo\n1\t5\tLucía\n").putBoolean("ciclo", false);
        for (int i = 0; i < ajustes.length; i += 2) m.m.put((String) ajustes[i], ajustes[i + 1]);
        Settings.Global.arranques = 1;
        arrancar();
    }

    private static void pasar(int segundos) throws Exception {
        Field f = Control.class.getDeclaredField("reloj");
        f.setAccessible(true);
        Reloj r = (Reloj) f.get(k);
        for (int i = 0; i < segundos; i++) {
            SystemClock.t += 1000;
            // La hora del TV avanza con la prueba y no con la de la PC.
            r.desfase -= 1000;
            C.getSharedPreferences("", 0).edit().putLong("desfase", r.desfase).apply();
            if (Context.abierta.length() > 0) {
                frente = Context.abierta;
                Context.abierta = "";
            }
            k.paso(SERVICIO, frente);
        }
    }

    private static void apagar() {
        PowerManager.encendida = false;
        Context.avisos.onReceive(C, new Intent(Intent.ACTION_SCREEN_OFF));
    }

    private static void prender() throws Exception {
        PowerManager.encendida = true;
        Context.avisos.onReceive(C, new Intent(Intent.ACTION_SCREEN_ON));
        pasar(1);
    }

    private static boolean libre() {
        return k.tipo == Reglas.LIBRE && !k.cubierto();
    }

    /** Un adulto lo da desde el menú o la web. */
    private static void programaMas(int minutos) {
        k.reglas.unaMas = minutos * Reglas.MIN;
        k.guardar();
    }

    /** El niño elige su círculo y abre una app. */
    private static void entraYabre(String app) throws Exception {
        k.entrarNino("Mateo");
        pasar(1);
        k.abrirApp(app);
        pasar(3);
    }

    /** De noche se apaga el TV con la entrada lista, y se prende ya de día. */
    private static void amanecer(boolean empezo) throws Exception {
        nuevo(5 * 60 + 50);
        apagar();
        k.bloqueo.intro = new PantallaBloqueo.Intro();
        k.bloqueo.intro.va = empezo;
        ok(!k.bloqueo.capaClara, "antes de las 6, tema oscuro");
        // Con el TV apagado puede no correr ningún paso.
        Field f = Control.class.getDeclaredField("reloj");
        f.setAccessible(true);
        ((Reloj) f.get(k)).desfase -= 20 * Reglas.MIN;
        PowerManager.encendida = true;
        Context.avisos.onReceive(C, new Intent(Intent.ACTION_SCREEN_ON));
        ok(
                k.bloqueo.capaClara != empezo,
                empezo ? "una entrada en curso no cambia" : "la entrada sale con el tema del dia");
    }

    /** Se agrega un hijo desde la web con los círculos en pantalla. */
    private static void hijoNuevo() throws Exception {
        nuevo(LUNES_10);
        int antes = k.bloqueo.veces;
        pasar(5);
        ok(k.bloqueo.veces == antes, "sin cambios no se redibuja");
        k.ponerHijo(k.hijos().size(), new Ingreso.Hijo("Ana", Ingreso.OSITA, 2));
        pasar(1);
        ok(k.bloqueo.veces == antes + 1 && k.ingreso.pregunta, "el hijo nuevo sale enseguida");
        k.quitarHijo(k.hijos().size() - 1);
        pasar(1);
        ok(k.bloqueo.veces == antes + 2, "y el que se quita tambien se va");
        pasar(5);
        ok(k.bloqueo.veces == antes + 2, "despues queda quieto");
    }

    private static Reglas leidas() {
        Reglas r = new Reglas();
        k.datos.cargarConfig(r);
        return r;
    }

    /** Qué horario queda al actualizar la app, y qué pasa de madrugada con un niño real. */
    private static void horario() throws Exception {
        nuevo(LUNES_10);
        ok(!k.reglas.conHorario(), "horario: quien no tenia hora de dormir sigue sin ella");
        nuevo(LUNES_10, "duerme", "1230,1290,1320,1230", "despierta", "420,480,480,420");
        k.datos.guardarConfig(k.reglas);
        Reglas r = leidas();
        ok(
                r.cierra[0] == 1230
                        && r.cierra[4] == 1290
                        && r.desde[0] == 420
                        && r.desde[5] == 480,
                "horario: la hora de dormir de antes se convierte y se guarda");
        k.datos.prefs.edit().clear().apply();
        leidas();
        k.datos.prefs.edit().putString("pin", "x").apply();
        ok(
                leidas().conHorario() && leidas().cierra[4] == 22 * 60,
                "horario: una instalacion nueva conserva el recomendado al crear el PIN");
        // Sin más límite que el horario, un niño insiste toda la madrugada.
        nuevo(23 * 60, "duerme", "1230,1230", "despierta", "420,420", "tv", "60,60,60,60,60,60,60");
        for (int h = 0; h < 7; h++) {
            apagar();
            prender();
            k.entrarNino("Mateo");
            k.abrirApp(YT);
            pasar(60 * 60);
            ok(k.cubierto() && k.reglas.usadoTv == 0, "horario: de madrugada no entra, hora " + h);
        }
        k.conceder(Reglas.SUENO, 15 * Reglas.MIN);
        pasar(14 * 60);
        ok(libre(), "horario: un adulto puede dar quince minutos");
        pasar(2 * 60);
        ok(k.cubierto(), "horario: y se cierra solo");
    }

    /** El historial de cada hijo, con sus bloqueos, aunque le cambien el nombre a mitad. */
    private static void personas() throws Exception {
        nuevo(LUNES_10);
        // La carpeta es la misma en todas las pruebas, y en la vez anterior.
        k.historial.borrar();
        entraYabre(YT);
        pasar(60);
        k.ponerHijo(0, new Ingreso.Hijo("Bruno", Ingreso.GATO, 1));
        pasar(60);
        ok(
                libre() && k.ingreso.quien.equals("Bruno"),
                "por hijo: cambiar el nombre no corta su turno");
        k.candado(5);
        pasar(60);
        long uso = 0, bloqueo = 0;
        for (Historial.Tramo x : k.historial.dia(k.reglas.dia)) {
            if (!x.quien.equals("Mateo")) continue;
            if (x.tipo == Historial.USO) uso += x.dura();
            else bloqueo += x.dura();
        }
        ok(
                uso >= 115000 && bloqueo >= 55000 && k.personas().id("Bruno").equals("Mateo"),
                "por hijo: lo visto y lo bloqueado quedan juntos, " + uso + " " + bloqueo);
    }

    private static void turnos() throws Exception {
        horario();
        personas();
        hijoNuevo();
        amanecer(false);
        amanecer(true);
        nuevo(LUNES_10);
        ok(k.cubierto() && k.ingreso.pregunta, "al encender salen los circulos");
        k.entrarNino("Mateo");
        pasar(1);
        ok(k.cubierto() && k.ingreso.bienvenida, "el nino ve su bienvenida");
        k.abrirApp(YT);
        ok(!k.ingreso.bienvenida, "elige una app");
        pasar(5);
        ok(libre() && frente.equals(YT), "la app queda libre");
        frente = INICIO;
        pasar(2);
        ok(k.cubierto() && k.ingreso.bienvenida, "al cerrarla vuelve a su bienvenida");
        ok(k.ingreso.quien.equals("Mateo"), "y sigue siendo el mismo nino");

        // Un equipo lento: la app tarda en salir.
        k.abrirApp(CINE);
        Context.abierta = "";
        frente = INICIO;
        pasar(15);
        ok(!k.cubierto(), "mientras la app abre no se tapa el TV");
        frente = CINE;
        pasar(3);
        ok(libre(), "la app lenta queda libre");
        frente = INICIO;
        pasar(2);
        ok(k.ingreso.bienvenida, "y al cerrarla tambien vuelve");
        k.abrirApp(CINE);
        Context.abierta = "";
        pasar(25);
        ok(k.cubierto() && k.ingreso.bienvenida, "si no abre nunca, vuelve");

        // El proceso se cierra en pleno turno.
        k.abrirApp(YT);
        pasar(3);
        arrancar();
        frente = INICIO;
        pasar(2);
        ok(k.cubierto(), "tras cerrarse la app, el inicio del TV no queda libre");
    }

    private static void abrirLaApp() throws Exception {
        nuevo(LUNES_10);
        k.entrarPadre();
        pasar(2);
        ok(libre(), "el padre usa el TV");
        frente = INICIO;
        pasar(60);
        ok(libre(), "tambien el inicio del TV");
        long fin = k.reglas.suspendido;
        ok(k.llamarIngreso(), "abre la app");
        pasar(2);
        ok(k.cubierto() && k.ingreso.pregunta && k.puedeVolver(), "salen los circulos");
        k.volverAlTv();
        pasar(2);
        ok(libre() && k.ingreso.padre && k.reglas.suspendido == fin, "Atras sigue su turno");
        k.llamarIngreso();
        pasar(1);
        ok(k.padreHasta() == fin, "los circulos dicen hasta cuando no hay proteccion");
        k.activarYa();
        pasar(1);
        ok(
                k.padreHasta() == 0 && !k.puedeVolver() && k.cubierto() && k.reglas.suspendido == 0,
                "activarla ya termina el turno del padre");
        k.entrarPadre();
        pasar(2);
        k.llamarIngreso();
        pasar(1);
        entraYabre(YT);
        frente = INICIO;
        pasar(2);
        ok(k.ingreso.bienvenida && !k.ingreso.padre, "le deja el TV a un nino");
        k.volverAlTv();
        pasar(1);
        ok(k.cubierto(), "Atras ya no vuelve al turno del padre");

        nuevo(LUNES_10);
        k.entrarPadre();
        pasar(61 * 60);
        ok(k.cubierto() && k.ingreso.pregunta, "nadie responde en una hora: vuelven los circulos");
        k.entrarPadre();
        pasar(2);
        apagar();
        prender();
        ok(k.cubierto() && k.ingreso.pregunta, "apagar termina el turno del padre");

        nuevo(LUNES_10, "ingreso", 0);
        ok(!k.llamarIngreso(), "sin la pregunta, abrir la app pide el PIN");
        nuevo(LUNES_10, "alEncender", 0);
        ok(!k.cubierto() && !k.llamarIngreso(), "TV de los padres: ni circulos ni bloqueo");
    }

    private static void programa() throws Exception {
        nuevo(LUNES_10);
        entraYabre(YT);
        programaMas(10);
        frente = INICIO;
        pasar(2);
        ok(k.ingreso.bienvenida, "con un programa mas tambien vuelve");
        pasar(10 * 60);
        ok(k.cubierto() && !k.ingreso.bienvenida, "termina mientras elige: bloqueo de adulto");
        k.entrarNino("Lucía");
        pasar(2);
        ok(k.cubierto() && !k.ingreso.bienvenida, "un nino no lo quita eligiendo");
        apagar();
        prender();
        k.entrarNino("Mateo");
        pasar(2);
        ok(k.cubierto() && !k.ingreso.bienvenida, "ni apagando y prendiendo");
        k.conceder(Reglas.MANUAL, -1);
        pasar(2);
        ok(libre(), "un adulto si");

        nuevo(LUNES_10);
        entraYabre(YT);
        programaMas(10);
        apagar();
        pasar(5);
        prender();
        entraYabre(YT);
        ok(libre() && k.reglas.unaMas > 0, "apagar no quita el programa mas");
        pasar(10 * 60);
        ok(k.cubierto() && !k.ingreso.bienvenida, "y termina a su hora");
    }

    /** El TV arranca con otra hora y, con el niño viendo, llega la de internet. */
    private static void horaDeInternet() throws Exception {
        nuevo(LUNES_10, "tv", "60,60,60,60,60,60,60");
        entraYabre(YT);
        pasar(20 * 60);
        long visto = k.reglas.usadoTv;
        k.hora.fuente = Hora.INTERNET;
        k.corregirHora(k.ahora() - 3 * 3600000L);
        pasar(5);
        ok(
                libre() && Math.abs(k.reglas.usadoTv - visto) < 10000,
                "hora de internet: no se pierde ni se regala tiempo");
        k.aceptarHora();
        pasar(39 * 60);
        ok(libre(), "hora de internet: el limite sigue igual");
        pasar(2 * 60);
        ok(k.tipo == Reglas.TV, "hora de internet: y se cumple");
        nuevo(LUNES_10, "duerme", "1230,1230", "despierta", "420,420");
        entraYabre(YT);
        k.hora.zona = "Asia/Tokyo";
        k.cambioZona();
        pasar(3);
        ok(libre(), "zona: a las 19:00 todavia no toca dormir");
        k.hora.zona = "Asia/Kamchatka";
        k.cambioZona();
        pasar(3);
        ok(k.tipo == Reglas.SUENO, "zona: con la correcta, ya es hora de dormir");
    }

    private static void abrir() throws Exception {
        nuevo(LUNES_10);
        entraYabre(YT);
        k.abrirTvTimer();
        pasar(2);
        ok(k.cubierto() && k.ingreso.pregunta, "abrir desde la web: salen los circulos");
        k.volverAlTv();
        pasar(2);
        ok(libre(), "abrir desde la web: con Atras se vuelve a lo que se veia");
        k.candado(0);
        pasar(2);
        k.abrirTvTimer();
        pasar(2);
        ok(k.reglas.conCandado() && !k.ingreso.pregunta, "abrir desde la web: no quita un candado");
    }

    private static void candado() throws Exception {
        nuevo(LUNES_10);
        entraYabre(YT);
        long antes = k.reglas.usadoTv;
        k.candado(15);
        pasar(2);
        ok(k.cubierto() && k.tipo == Reglas.MANUAL, "candado: cierra aunque quede tiempo");
        pasar(10 * 60);
        ok(k.cubierto() && k.reglas.usadoTv - antes <= 2000, "candado: su tiempo no se gasta");
        pasar(5 * 60);
        ok(
                k.ingreso.bienvenida && k.ingreso.quien.equals("Mateo") && !k.reglas.conCandado(),
                "candado: se abre solo y vuelve la bienvenida del nino");
        k.abrirApp(YT);
        pasar(3);
        ok(libre(), "candado: y puede seguir viendo");

        nuevo(LUNES_10);
        entraYabre(YT);
        k.candado(15);
        pasar(2);
        k.conceder(Reglas.MANUAL, -1);
        pasar(2);
        ok(
                k.cubierto() && k.ingreso.bienvenida && k.ingreso.quien.equals("Mateo"),
                "candado: si un adulto lo quita, vuelve la bienvenida del nino");

        nuevo(LUNES_10, "ingreso", 0);
        k.conceder(Reglas.MANUAL, -1);
        pasar(2);
        k.candado(15);
        pasar(2);
        k.conceder(Reglas.MANUAL, -1);
        pasar(2);
        ok(libre(), "candado: sin preguntar quien va a ver, el TV queda libre");

        nuevo(LUNES_10);
        entraYabre(YT);
        k.candado(15);
        pasar(2);
        apagar();
        prender();
        ok(
                k.reglas.conCandado() && !k.ingreso.pregunta && k.cubierto(),
                "candado: apagar no lo quita");
        pasar(16 * 60);
        ok(k.cubierto() && k.ingreso.pregunta, "candado: al terminar pregunta quien va a ver");

        nuevo(LUNES_10);
        pasar(2);
        k.candado(5);
        pasar(2);
        ok(!k.ingreso.pregunta && k.cubierto(), "candado: tapa los circulos");
        k.candado(0);
        pasar(3 * 3600);
        ok(k.cubierto() && k.reglas.conCandado(), "candado: sin hora, espera a un adulto");
        k.conceder(Reglas.MANUAL, -1);
        pasar(2);
        ok(
                k.ingreso.pregunta && k.cubierto() && !k.reglas.conCandado(),
                "candado: sin haber elegido, al quitarlo salen los circulos");

        nuevo(20 * 60 + 20, "duerme", "1230,1230", "despierta", "420,420");
        entraYabre(YT);
        k.candado(30);
        pasar(20 * 60);
        ok(k.reglas.conCandado(), "candado: sigue puesto al llegar la hora de dormir");
        pasar(15 * 60);
        ok(k.tipo == Reglas.SUENO && k.cubierto(), "candado: si termina de noche, toca dormir");
    }

    private static void limites() throws Exception {
        nuevo(LUNES_10, "tv", "30,30,30,30,30,30,30");
        entraYabre(YT);
        pasar(31 * 60);
        ok(k.tipo == Reglas.TV && k.cubierto(), "se acaba el dia");
        k.conceder(Reglas.TV, 5 * Reglas.MIN);
        pasar(2);
        ok(libre(), "un adulto da 5 minutos");
        frente = INICIO;
        pasar(2);
        ok(k.ingreso.bienvenida, "con tiempo extra sigue el turno del nino");

        nuevo(20 * 60 + 20, "duerme", "1230,1230", "despierta", "420,420");
        k.entrarNino("Mateo");
        pasar(12 * 60);
        ok(k.tipo == Reglas.SUENO && k.cubierto(), "llega la hora de dormir mientras elige");
        pasar(10 * 3600 + 30 * 60);
        ok(k.ingreso.bienvenida && k.tipo == Reglas.MANUAL, "por la manana sigue su bienvenida");

        nuevo(LUNES_10);
        entraYabre(YT);
        k.bloquear();
        pasar(2);
        frente = INICIO;
        apagar();
        prender();
        k.entrarNino("Mateo");
        pasar(3);
        ok(k.cubierto() && !k.ingreso.bienvenida, "un nino no quita el bloqueo de un adulto");

        nuevo(LUNES_10, "ninoSolo", 0);
        k.entrarNino("Mateo");
        pasar(2);
        ok(k.cubierto() && !k.ingreso.bienvenida, "sin permiso para entrar solo, pide el codigo");

        nuevo(LUNES_10);
        entraYabre(YT);
        k.datos.prefs.edit().putInt("ninoSolo", 0).apply();
        frente = INICIO;
        pasar(3);
        ok(!k.ingreso.bienvenida, "si se apaga en pleno turno, ya no vuelve");
    }

    /** Dormir y desayunar se ven igual con hijos, sin hijos y sin preguntar quién va a ver. */
    private static void nocheYmanana() throws Exception {
        Object[][] modos = {
            {"con hijos", "Mateo", 1, 1}, {"sin hijos", "Niños", 1, 0}, {"sin preguntar", "", 0, 0}
        };
        for (Object[] m : modos) {
            String modo = m[0] + ": ", quien = (String) m[1];
            // Prendido desde antes de dormir, y prendido de noche.
            for (int hora : new int[] {20 * 60 + 25, 23 * 60, 6 * 60 + 10}) {
                nuevo(
                        hora,
                        "duerme",
                        "1230,1230",
                        "despierta",
                        "420,420",
                        "ingreso",
                        m[2],
                        "modoHijos",
                        m[3]);
                if (!quien.isEmpty()) k.entrarNino(quien);
                pasar(6 * 60);
                boolean manana = hora < 12 * 60;
                ok(k.cubierto() && k.tipo == Reglas.SUENO, modo + "de noche ve a los personajes");
                ok(k.bloqueo.manana == manana, modo + "duermen de noche, se alistan de manana");
                int abre = (7 * 60 - hora - 6 + 24 * 60) % (24 * 60);
                if (!manana) {
                    pasar((abre - 30) * 60);
                    ok(k.tipo == Reglas.SUENO && k.bloqueo.manana, modo + "a las 06:30 se alistan");
                    abre = 30;
                }
                pasar(abre * 60 + 5);
                ok(k.cubierto() && k.tipo == Reglas.MANUAL, modo + "al abrir no queda libre solo");
                ok(k.ingreso.bienvenida == !quien.isEmpty(), modo + "sigue su bienvenida o el PIN");
            }
        }
        // Un adulto levanta el horario de esta noche: no se le vuelve a pedir nada.
        nuevo(23 * 60, "duerme", "1230,1230", "despierta", "420,420", "ingreso", 0);
        k.conceder(Reglas.SUENO, -1);
        pasar(9 * 3600);
        ok(libre(), "sin preguntar: lo que dio un adulto sigue por la manana");
    }

    /** Todo lo que un niño puede tocar sin un código, en cualquier orden. */
    private static void toca(Random r) throws Exception {
        switch (r.nextInt(9)) {
            case 0:
                if (k.cubierto() && k.ingreso.pregunta) k.entrarNino("Mateo");
                break;
            case 1:
                if (k.cubierto() && k.ingreso.bienvenida) k.elegirOtro();
                break;
            case 2:
            case 3:
                if (k.cubierto() && k.ingreso.bienvenida) k.abrirApp(r.nextBoolean() ? YT : CINE);
                break;
            case 4:
                if (!k.cubierto()) frente = INICIO;
                break;
            case 5:
                if (!k.cubierto() && frente.equals(INICIO)) k.llamarIngreso();
                break;
            case 6:
                if (k.cubierto() && k.ingreso.pregunta) k.volverAlTv();
                break;
            case 7:
                apagar();
                pasar(r.nextInt(5));
                prender();
                break;
            default:
                if (r.nextInt(6) > 0) break;
                Settings.Global.arranques++;
                arrancar();
        }
    }

    private static void azar(int veces) throws Exception {
        for (int n = 0; n < veces; n++) {
            Random r = new Random(n);
            // Media hora al día, y a dormir a las 20:30.
            nuevo(
                    19 * 60 + 30 + r.nextInt(30),
                    "tv",
                    "30,30,30,30,30,30,30",
                    "duerme",
                    "1230,1230",
                    "despierta",
                    "420,420");
            boolean programa = n % 2 == 0;
            long dado = 0;
            int libres = 0, enInicio = 0, despues = 0;
            boolean cerrado = false;
            for (int i = 0; i < 900; i++) {
                if (programa && dado == 0 && libre() && frente.equals(YT)) {
                    programaMas(5);
                    dado = k.reglas.unaMas;
                }
                toca(r);
                int s = 1 + r.nextInt(8);
                for (int j = 0; j < s; j++) {
                    pasar(1);
                    boolean hoy = libre() && PowerManager.encendida;
                    if (hoy && !frente.equals(INICIO)) libres++;
                    enInicio = hoy && frente.equals(INICIO) ? enInicio + 1 : 0;
                    ok(enInicio <= 22, "azar " + n + ": el inicio del TV queda libre");
                    if (k.reglas.finSueno(k.ahora()) > 0) {
                        ok(!hoy, "azar " + n + ": ve TV a la hora de dormir");
                    }
                    if (dado > 0) {
                        cerrado |= k.reglas.unaMas == 0;
                        if (cerrado && hoy) despues++;
                        ok(despues == 0, "azar " + n + ": sigue tras un programa mas");
                    }
                }
            }
            ok(libres <= 30 * 60 + 30, "azar " + n + ": " + libres + " s en un dia de 30 min");
        }
    }

    public static void main(String[] a) throws Exception {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        PackageManager.APPS.add(YT);
        PackageManager.APPS.add(CINE);
        turnos();
        abrirLaApp();
        programa();
        limites();
        candado();
        horaDeInternet();
        abrir();
        nocheYmanana();
        int fijas = hechas;
        azar(a.length > 0 ? Integer.parseInt(a[0]) : 300);
        System.out.println(fijas + " pruebas de turnos correctas, y un nino al azar sin fallas");
    }
}
