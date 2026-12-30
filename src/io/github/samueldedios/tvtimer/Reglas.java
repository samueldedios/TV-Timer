// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Todas las reglas de bloqueo, sin dependencias de Android. Días: 0 = lunes ... 6 = domingo. */
final class Reglas {
    static final int LIBRE = 0, MANUAL = 1, CICLO = 2, SUENO = 3, TV = 4, APP = 5, MANIPULADO = 6;

    /** Nombre de cada tipo de bloqueo en los datos que salen de la app. */
    static final String[] MOTIVOS = {
        "ninguno", "manual", "ciclo", "dormir", "total_tv", "app", "permiso"
    };

    static final long MIN = 60000L, HORA = 60 * MIN, DIA = 24 * HORA, INF = Long.MAX_VALUE / 4;

    /** Una suspensión más larga que esto no vale: el reloj del TV aún no tiene la hora. */
    static final long MAX_SUSPENSION = 12 * HORA;

    // Configuración. Límites en minutos: -1 sin límite, 0 bloqueada.
    final Motor motor = new Motor();
    boolean ciclo = true;
    final Map<String, int[]> limites = new HashMap<String, int[]>();
    int[] tv = {-1, -1, -1, -1, -1, -1, -1};

    /** Cierra a la medianoche. */
    static final int TODO = 1440;

    /**
     * Horario permitido de cada día, en minutos: se puede usar desde uno y hasta el otro. De 0 a
     * {@link #TODO} es el día entero. Como el día empieza a las 00:00, un rato nunca lo cruza.
     */
    final int[] desde = new int[7], cierra = {TODO, TODO, TODO, TODO, TODO, TODO, TODO};

    // Estado
    final Map<String, Long> usado = new HashMap<String, Long>(), bono = new HashMap<String, Long>();

    /** Lo visto hoy antes de poner el contador en cero. */
    final Map<String, Long> previo = new HashMap<String, Long>();

    long previoTv;
    final Map<String, Integer> pausas = new HashMap<String, Integer>();
    long usadoTv, bonoTv, dia, unaMas, permisoSueno, permisoManip, zona;

    /** Candado sin hora: hasta que un adulto lo quite. */
    static final long SIN_HORA = Long.MAX_VALUE;

    /**
     * Hasta cuándo dura el candado que puso un adulto; 0 si el bloqueo manual no es un candado.
     * Solo vale con {@link #manual}.
     */
    private long candado;

    /** Hasta cuándo un adulto suspendió la protección; 0 si no lo hizo. */
    long suspendido;

    /** sinUso: la edición directa perdió "Acceso a uso" y ya no sabe qué app está en pantalla. */
    boolean manual, manipulado, sinUso;

    /** Hora de reapertura del último decidir(); -1 si depende de un adulto. */
    long hasta;

    private long ultimo = -1;

    static long de(Map<String, Long> m, String k) {
        Long v = m.get(k);
        return v == null ? 0 : v;
    }

    /** División hacia abajo; Math.floorDiv exige Android 7. */
    static long div(long a, long b) {
        long q = a / b;
        return a % b < 0 ? q - 1 : q;
    }

    long diaDe(long pared) {
        return div(pared + zona, DIA);
    }

    long finDia(long pared) {
        return (diaDe(pared) + 1) * DIA - zona;
    }

    static int semana(long d) {
        return (int) (d + 3 - 7 * div(d + 3, 7));
    }

    int hoy(long pared) {
        return semana(diaDe(pared));
    }

    /** Apps que un adulto marcó como permitidas; null si no lo ha hecho y valen todas. */
    Set<String> permitidas;

    /** La pantalla de inicio y otras partes del TV, que no se pueden marcar ni deben bloquearse. */
    final Set<String> sistema = new HashSet<String>();

    boolean negada(String app) {
        return permitidas != null
                && app.length() > 0
                && !permitidas.contains(app)
                && !sistema.contains(app);
    }

    /** Cierra el TV aunque quede tiempo. ms = 0: hasta que un adulto lo quite. */
    void ponerCandado(long pared, long ms) {
        manual = true;
        candado = ms > 0 ? pared + ms : SIN_HORA;
        unaMas = 0;
        suspendido = 0;
    }

    boolean conCandado() {
        return manual && candado > 0;
    }

    /** Para guardarlo; 0 si no hay. */
    long candado() {
        return conCandado() ? candado : 0;
    }

    void leerCandado(long fin) {
        candado = fin;
    }

    /** Se cumplió el tiempo del candado. */
    private boolean vencido(long pared) {
        return conCandado() && pared >= candado;
    }

    int limiteApp(long pared, String app) {
        // Una app sin permitir es como una con cero minutos: un adulto puede darle tiempo.
        if (negada(app)) return 0;
        int[] l = limites.get(clave(app));
        return l == null ? -1 : l[hoy(pared)];
    }

    /**
     * El límite de YouTube vale también para SmartTube, TizenTube y similares, salvo que tengan uno
     * propio.
     */
    boolean juntas = true;

    /** Sesión, descanso y cierre (domingo a jueves, viernes y sábado), en minutos. */
    static final int[][] PERFILES = {
        {20, 180, 20 * 60, 21 * 60}, {30, 120, 20 * 60 + 30, 22 * 60}, {60, 60, 22 * 60, 23 * 60}
    };

    void aplicarPerfil(int i) {
        int[] k = PERFILES[i];
        ciclo = true;
        motor.limite = k[0] * MIN;
        motor.bloqueo = k[1] * MIN;
        Reglas base = new Reglas();
        base.horarioInicial();
        for (int d = 0; d < 7; d++) {
            cierra[d] = cierreDePerfil(k, d);
            // La hora de abrir que ya eligió un adulto se conserva.
            if (desde[d] == 0 || desde[d] >= cierra[d]) desde[d] = base.desde[d];
        }
    }

    /** Perfil que coincide con los valores actuales, o -1 si se ajustaron a mano. */
    int perfil() {
        for (int i = 0; i < PERFILES.length; i++) {
            int[] k = PERFILES[i];
            if (ciclo
                    && motor.limite == k[0] * MIN
                    && motor.bloqueo == k[1] * MIN
                    && cierraComo(k)) {
                return i;
            }
        }
        return -1;
    }

    private static int cierreDePerfil(int[] k, int d) {
        return d == 4 || d == 5 ? k[3] : k[2];
    }

    private boolean cierraComo(int[] k) {
        for (int d = 0; d < 7; d++) if (cierra[d] != cierreDePerfil(k, d)) return false;
        return true;
    }

    /**
     * App cuyo límite, uso y tiempo extra se aplican a esta: ella misma o, si lo hereda, YouTube.
     */
    String clave(String app) {
        if (!juntas || !Equipo.heredaYoutube(app) || limites.containsKey(app)) return app;
        String r = null;
        for (String k : limites.keySet()) {
            if (Equipo.oficial(k) && Equipo.heredaYoutube(k) && (r == null || k.compareTo(r) < 0)) {
                r = k;
            }
        }
        return r == null ? app : r;
    }

    /**
     * Uso de hoy que cuenta para el límite de esta app. YouTube y las que heredan su límite suman
     * juntas.
     */
    long usadoApp(String app) {
        String c = clave(app);
        if (!juntas || !limites.containsKey(c) || !Equipo.oficial(c) || !Equipo.heredaYoutube(c)) {
            return de(usado, app);
        }
        long t = 0;
        for (Map.Entry<String, Long> e : usado.entrySet()) {
            if (clave(e.getKey()).equals(c)) t += e.getValue();
        }
        return t;
    }

    long bonoApp(String app) {
        return de(bono, clave(app));
    }

    /**
     * El contador del día empieza de nuevo, con el tiempo completo. Lo ya visto pasa a previo: los
     * límites lo olvidan, las estadísticas no. No toca la sesión ni el descanso de YouTube.
     */
    void ponerEnCero() {
        for (Map.Entry<String, Long> e : usado.entrySet()) {
            previo.put(e.getKey(), de(previo, e.getKey()) + e.getValue());
        }
        previoTv += usadoTv;
        usado.clear();
        bono.clear();
        pausas.clear();
        usadoTv = 0;
        bonoTv = 0;
    }

    /** Descuenta del día lo que se había sumado a algo que no es una app. */
    void descontar(String app) {
        usadoTv = Math.max(0, usadoTv - de(usado, app));
        previoTv = Math.max(0, previoTv - de(previo, app));
        usado.remove(app);
        previo.remove(app);
    }

    /** Todo lo visto hoy en una app, aunque el contador se haya puesto en cero. */
    long vistoApp(String app) {
        return de(usado, app) + de(previo, app);
    }

    long vistoTv() {
        return usadoTv + previoTv;
    }

    boolean tick(long pared, long elapsed, String app, boolean activo, boolean youtube) {
        long delta = ultimo < 0 ? 0 : Math.max(0, elapsed - ultimo);
        boolean seguido = ultimo >= 0 && delta < 10 * MIN;
        ultimo = elapsed;
        if (vencido(pared)) soltar();
        long d = diaDe(pared);
        if (d > dia) {
            // Si el TV estuvo apagado, un programa a medias no pasa de un día a otro.
            if (dia > 0 && !seguido) unaMas = 0;
            dia = d;
            ponerEnCero();
            previo.clear();
            previoTv = 0;
        }
        boolean termina = unaMas > 0 && unaMas <= delta;
        if (unaMas > 0) {
            unaMas -= delta;
            if (unaMas <= 0) {
                unaMas = 0;
                manual = true;
                candado = 0;
                suspendido = 0;
            }
        }
        boolean cuenta = activo && decidir(pared, app, youtube) == LIBRE,
                aparte = suspendida(pared);
        motor.tick(pared, elapsed, zona, ciclo && cuenta && youtube && !aparte);
        if (!cuenta) return termina;
        long x = Math.min(delta, 5000);
        if (aparte) {
            // Lo que se ve con la protección suspendida va a las estadísticas, no a los límites.
            previoTv += x;
            if (app.length() > 0) previo.put(app, de(previo, app) + x);
        } else {
            usadoTv += x;
            if (app.length() > 0) usado.put(app, de(usado, app) + x);
        }
        return termina;
    }

    /** Quita el bloqueo de un adulto, con candado o sin él. */
    void soltar() {
        manual = false;
        candado = 0;
    }

    /**
     * La hora se corrigió en delta. Lo que dura hasta una hora se mueve con ella, para que nadie
     * gane ni pierda tiempo. Si el reloj venía adelantado, el día vuelve al verdadero.
     */
    void corregirHora(long pared, long delta) {
        if (candado != SIN_HORA) candado = mover(candado, pared, delta);
        suspendido = mover(suspendido, pared, delta);
        permisoSueno = mover(permisoSueno, pared, delta);
        permisoManip = mover(permisoManip, pared, delta);
        dia = Math.min(dia, diaDe(pared));
        motor.corregirHora(pared, delta, zona);
    }

    /**
     * Solo se mueve lo que estaba corriendo. Lo vencido sigue vencido, y lo que quedaba a más de un
     * día se guardó con la hora verdadera, antes de que el TV arrancara con otra.
     */
    private static long mover(long fin, long pared, long delta) {
        long falta = fin - (pared - delta);
        return falta <= 0 ? Math.min(fin, pared) : falta <= DIA ? fin + delta : fin;
    }

    boolean suspendida(long pared) {
        return pared < suspendido && suspendido - pared <= MAX_SUSPENSION + HORA;
    }

    /** Sin bloqueos durante un tiempo; al terminar, vuelven las reglas. ms = 0 la termina ya. */
    void suspender(long pared, long ms) {
        suspendido = ms > 0 ? pared + Math.min(ms, MAX_SUSPENSION) : 0;
        if (ms <= 0) return;
        soltar();
        unaMas = 0;
    }

    int decidir(long pared, String app, boolean youtube) {
        if (suspendida(pared)) {
            hasta = 0;
            return LIBRE;
        }
        hasta = -1;
        if (manual && !vencido(pared)) return MANUAL;
        if (motor.restante > 0) {
            hasta = pared + motor.restante;
            return CICLO;
        }
        long f = finSueno(pared);
        if (f > 0 && pared >= permisoSueno) {
            hasta = f;
            return SUENO;
        }
        hasta = finDia(pared);
        int l = limiteApp(pared, app);
        if ((sinUso || manipulado)
                && pared >= permisoManip
                && (sinUso || l >= 0 || (ciclo && youtube))) {
            return MANIPULADO;
        }
        int t = tv[hoy(pared)];
        if (t >= 0 && usadoTv >= t * MIN + bonoTv) {
            hasta = proximaLibre(pared, null);
            return TV;
        }
        if (l >= 0 && usadoApp(app) >= l * MIN + bonoApp(app)) {
            hasta = proximaLibre(pared, app);
            return APP;
        }
        hasta = 0;
        return LIBRE;
    }

    /**
     * Primer momento en que habrá tiempo de verdad: después de dormir y en un día con límite mayor
     * que cero. -1 si no lo hay en una semana.
     */
    private long proximaLibre(long pared, String app) {
        long c = finDia(pared);
        for (int i = 0; i < 8; i++) {
            long s = finSueno(c);
            if (s > 0) c = s;
            if (tv[hoy(c)] != 0 && (app == null || limiteApp(c, app) != 0)) return c;
            c = finDia(c);
        }
        return -1;
    }

    /**
     * Bloqueo de todo el TV que sigue corriendo por tiempo (descanso, dormir o límite del día), sin
     * contar el de un adulto. LIBRE si no hay ninguno.
     */
    int vigente(long pared) {
        if (suspendida(pared)) return LIBRE;
        if (motor.restante > 0) return CICLO;
        if (finSueno(pared) > 0 && pared >= permisoSueno) return SUENO;
        int t = tv[hoy(pared)];
        return t >= 0 && usadoTv >= t * MIN + bonoTv ? TV : LIBRE;
    }

    /**
     * Cuándo se podrá usar de verdad lo que está bloqueado: un descanso que termina de noche espera
     * a la mañana, y un límite gastado, al día siguiente. app es null si el bloqueo es de todo el
     * TV. -1 si depende de un adulto.
     */
    long abre(long pared, int tipo, String app) {
        boolean conHora = tipo == MANUAL && conCandado() && candado != SIN_HORA;
        if (tipo == LIBRE || (tipo == MANUAL && !conHora) || tipo == MANIPULADO) return -1;
        long c = tipo == CICLO ? pared + motor.restante : conHora ? candado : pared,
                hoy = diaDe(pared);
        for (int i = 0; i < 20; i++) {
            long s = finSueno(c);
            if (s > 0 && c >= permisoSueno) {
                c = s;
                continue;
            }
            int t = tv[hoy(c)], l = app == null ? -1 : limiteApp(c, app);
            boolean mismo = diaDe(c) == hoy;
            if ((t >= 0 && (mismo ? usadoTv >= t * MIN + bonoTv : t == 0))
                    || (l >= 0 && (mismo ? usadoApp(app) >= l * MIN + bonoApp(app) : l == 0))) {
                c = finDia(c);
                continue;
            }
            return c;
        }
        return -1;
    }

    /**
     * Horario de la semana, con los días iguales y seguidos juntos: {primer día, último, abre,
     * cierra, límite}, en minutos.
     */
    List<int[]> semanal(String app) {
        List<int[]> r = new ArrayList<int[]>();
        int[] l = app == null ? null : limites.get(clave(app));
        for (int d = 0; d < 7; d++) {
            int x = desde[d], y = cierra[d];
            int m = l == null || tv[d] == 0 ? tv[d] : l[d];
            int[] u = r.isEmpty() ? null : r.get(r.size() - 1);
            if (u != null && u[2] == x && u[3] == y && u[4] == m) {
                u[1] = d;
            } else {
                r.add(new int[] {d, d, x, y, m});
            }
        }
        return r;
    }

    /** Tiempo hasta el próximo bloqueo de lo que está en pantalla. */
    long queda(long pared, String app, boolean youtube) {
        long q = INF;
        if (unaMas > 0) q = unaMas;
        if (suspendida(pared)) return q;
        if (ciclo && youtube) q = Math.min(q, motor.limite - motor.usado);
        int t = tv[hoy(pared)], l = limiteApp(pared, app);
        if (t >= 0) q = Math.min(q, t * MIN + bonoTv - usadoTv);
        if (l >= 0) q = Math.min(q, l * MIN + bonoApp(app) - usadoApp(app));
        return Math.min(q, faltaSueno(pared));
    }

    /** Cuándo empieza el próximo rato permitido, si ahora no lo es; 0 si se puede usar. */
    long finSueno(long pared) {
        long local = pared + zona, c = div(local, DIA), m = local - c * DIA;
        int d = semana(c);
        if (m < desde[d] * MIN) return c * DIA + desde[d] * MIN - zona;
        if (m < cierra[d] * MIN) return 0;
        return (c + 1) * DIA + desde[semana(c + 1)] * MIN - zona;
    }

    /** Desde aquí, si el TV aún no abre, los personajes ya no duermen: se alistan. */
    static final int MANANA = 6 * 60, MEDIODIA = 12 * 60;

    /** Sigue el horario de dormir, pero ya es de mañana. */
    boolean manana(long pared) {
        long local = pared + zona, m = (local - div(local, DIA) * DIA) / MIN;
        return m >= MANANA && m < MEDIODIA && finSueno(pared) > 0;
    }

    /**
     * Pasó el mediodía y el horario de hoy aún no empieza: no es hora de dormir ni de alistarse.
     */
    boolean espera(long pared) {
        long local = pared + zona, c = div(local, DIA), m = (local - c * DIA) / MIN;
        return m >= MEDIODIA && m < desde[semana(c)];
    }

    /** Es sábado o domingo. */
    boolean finde(long pared) {
        return semana(div(pared + zona, DIA)) > 4;
    }

    private long faltaSueno(long pared) {
        long local = pared + zona, d = div(local, DIA);
        if (finSueno(pared) > 0) {
            return permisoSueno > pared && permisoSueno < finSueno(pared)
                    ? permisoSueno - pared
                    : INF;
        }
        int cierre = cierre(d);
        return cierre < 0 ? INF : d * DIA + cierre * MIN - local;
    }

    /** Minuto en que deja de poder usarse ese día; -1 si sigue abierto al pasar la medianoche. */
    private int cierre(long d) {
        int x = cierra[semana(d)];
        return x == TODO && desde[semana(d + 1)] == 0 ? -1 : x;
    }

    /** Hora de cierre de hoy, en minutos del día; -1 si hoy no cierra. */
    int cierraHoy(long pared) {
        return cierre(div(pared + zona, DIA));
    }

    /** Algún día tiene un horario; sin ninguno, de madrugada se podría usar. */
    boolean conHorario() {
        for (int d = 0; d < 7; d++) if (desde[d] > 0 || cierra[d] < TODO) return true;
        return false;
    }

    /** El horario recomendado, que trae una instalación nueva. */
    void horarioInicial() {
        for (int d = 0; d < 7; d++) {
            desde[d] = d < 4 ? 7 * 60 : 8 * 60;
            cierra[d] = d == 4 || d == 5 ? 22 * 60 : 20 * 60 + 30;
        }
    }

    /**
     * Pasa la hora de dormir de antes de la 3.50 al horario de cada día. Había una por noche: de
     * lunes a jueves, viernes, sábado y domingo. duerme es -1 si no había, y despierta, la mañana
     * siguiente. Con dos valores, son de domingo a jueves y de viernes y sábado.
     */
    void ponerNoches(int[] duerme, int[] despierta) {
        int[] n = noches(duerme), p = noches(despierta);
        for (int d = 0; d < 7; d++) {
            desde[d] = 0;
            cierra[d] = TODO;
        }
        for (int d = 0; d < 7; d++) {
            int g = Math.max(0, d - 3), manana = (d + 1) % 7;
            if (n[g] < 0) continue;
            if (p[g] > n[g]) {
                // Se dormía pasada la medianoche: es la madrugada de ese mismo día.
                desde[d] = Math.max(desde[d], p[g]);
            } else {
                cierra[d] = Math.max(1, n[g]);
                desde[manana] = Math.max(desde[manana], p[g]);
            }
        }
        // Un cierre anterior a la apertura dejaría el día sin horas: gana la apertura.
        for (int d = 0; d < 7; d++) if (cierra[d] <= desde[d]) cierra[d] = TODO;
    }

    /** Hasta la 3.26 había dos grupos: se reparten entre los cuatro que hubo después. */
    private static int[] noches(int[] v) {
        return v.length == 2 ? new int[] {v[0], v[1], v[1], v[0]} : v;
    }

    /**
     * modo: 0 nunca, 1 al reiniciar, 2 también al salir de la espera. visto es el último arranque
     * atendido (-1 si es la primera vez), para pedir el PIN una sola vez por arranque.
     */
    static boolean pedirAlArrancar(int modo, int visto, int actual) {
        return modo > 0 && visto >= 0 && visto != actual;
    }

    /**
     * Si el TV avisa a la app cuando arranca: 0 sin comprobar, 1 sí, 2 no. Algunos fabricantes,
     * como TCL, lo impiden. base es el arranque en que se instaló; recibido, el último avisado.
     */
    static int inicio(int base, int recibido, int actual, long encendido) {
        return recibido == actual ? 1 : actual == base || encendido < 3 * MIN ? 0 : 2;
    }

    /**
     * Si la app estuvo cerrada más de dos minutos sin que el TV se reiniciara, no pudo ver el
     * apagado con el control: se trata como un encendido. latido es el último momento en que estuvo
     * activa.
     */
    static boolean trasCorte(int modo, long latido, long ahora) {
        return modo == 2 && latido >= 0 && ahora - latido > 2 * MIN;
    }

    /**
     * Deja el TV bloqueado hasta que un adulto ingrese el PIN o un niño elija. Lo que queda de "un
     * programa más" sigue corriendo: apagar y prender no lo quita.
     */
    void bloquearAlEncender() {
        manual = true;
        candado = 0;
    }

    /** Tiempo extra autorizado con PIN. ms < 0 quita el bloqueo por completo. */
    void extra(int tipo, String app, long ms, long pared) {
        long fin = hasta;
        if (tipo == MANUAL) {
            soltar();
            unaMas = Math.max(0, ms);
        } else if (tipo == CICLO) {
            motor.liberar();
            if (ms > 0) motor.usado = motor.limite - ms;
        } else if (tipo == SUENO) {
            permisoSueno = ms < 0 ? fin : pared + ms;
        } else if (tipo == MANIPULADO) {
            permisoManip = ms < 0 ? fin : pared + ms;
        } else if (tipo == TV) {
            bonoTv = ms < 0 ? DIA : usadoTv - tv[hoy(pared)] * MIN + ms;
        } else if (tipo == APP) {
            bono.put(clave(app), ms < 0 ? DIA : usadoApp(app) - limiteApp(pared, app) * MIN + ms);
        }
    }
}
