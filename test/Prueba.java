package io.github.samueldedios.tvtimer;

public class Prueba {
    static int c;

    /** Cada color deja leer lo que va encima, en los dos temas. */
    static void colores() {
        for (int c = 0; c < Colores.NOMBRES.length; c++) {
            for (int k = 0; k < 2; k++) {
                int[] m = Colores.tema(c, k == 1);
                String q = "color " + Colores.NOMBRES[c] + (k == 1 ? ", claro" : ", oscuro");
                for (int f : new int[] {Colores.FONDO, Colores.PANEL, Colores.TARJETA}) {
                    ok(
                            contraste(m[Colores.TEXTO], m[f]) >= 7
                                    && contraste(m[Colores.SUAVE], m[f]) >= 4.5
                                    // Los títulos van a 30 y los demás acentos, sobre el fondo.
                                    && contraste(m[Colores.ACENTO], m[f])
                                            >= (f == Colores.PANEL ? 3 : 4.5)
                                    && contraste(m[Colores.ALERTA], m[f]) >= 4.5,
                            q + ": se lee sobre " + f);
                }
                ok(
                        contraste(m[Colores.SOBRE], m[Colores.FOCO]) >= 4.5
                                && contraste(m[Colores.SOBRE2], m[Colores.FOCO]) >= 4.5,
                        q + ": se lee la opción con el foco");
            }
            ok(
                    contraste(Colores.claro(c), Colores.tv(c)) >= 4.5
                            && contraste(Colores.tinta(c), Colores.luz(c)) >= 4.5,
                    "color " + Colores.NOMBRES[c] + ": se leen el nombre y lo elegido");
        }
    }

    /** Relación de contraste de WCAG 2. */
    static double contraste(int a, int b) {
        double x = luz(a), y = luz(b);
        return (Math.max(x, y) + .05) / (Math.min(x, y) + .05);
    }

    private static double luz(int c) {
        double r = 0;
        double[] k = {.2126, .7152, .0722};
        for (int i = 0; i < 3; i++) {
            double v = (c >> (16 - 8 * i) & 255) / 255.0;
            r += k[i] * (v <= .04045 ? v / 12.92 : Math.pow((v + .055) / 1.055, 2.4));
        }
        return r;
    }

    static void ok(boolean b, String s) {
        if (!b) throw new AssertionError(s);
        c++;
        System.out.println("OK  " + s);
    }

    static final long T = 1798000000000L;

    static void nombreEnRed() {
        ok(
                NombreRed.enRed("TV Niños").equals("tv-ninos")
                        && NombreRed.enRed("  Sala  2 ").equals("sala-2")
                        && NombreRed.enRed("2").equals("tv-2")
                        && NombreRed.enRed("\u4e2d").equals("tv")
                        && NombreRed.limpiar("a\"<b>\\n", "x").equals("abn")
                        && NombreRed.limpiar("  ", NombreRed.INICIAL).equals(NombreRed.INICIAL),
                "nombre: de lo escrito a la direccion");
        byte[] ip = {(byte) 192, (byte) 168, 1, 50}, q = NombreRed.pregunta("tv-sala");
        byte[] a = NombreRed.responder(q, q.length, "tv-sala", ip, false);
        ok(
                java.util.Arrays.equals(NombreRed.direccion(a, a.length, "tv-sala"), ip)
                        && NombreRed.direccion(a, a.length, "otra") == null
                        && NombreRed.responder(q, q.length, "otra", ip, false) == null
                        && NombreRed.responder(a, a.length, "tv-sala", ip, false) == null,
                "nombre: responde solo por el suyo");
        java.util.Random z = new java.util.Random(3);
        for (int i = 0; i < 200000; i++) {
            byte[] b = (i % 2 == 0 ? q : a).clone();
            for (int k = z.nextInt(6); k >= 0; k--) b[z.nextInt(b.length)] = (byte) z.nextInt(256);
            int n = z.nextInt(b.length + 1);
            NombreRed.responder(b, n, "tv-sala", ip, z.nextBoolean());
            NombreRed.direccion(b, n, "tv-sala");
        }
        ok(true, "nombre: 200000 paquetes dañados no lo tumban");
    }

    /** Un servidor de hora de mentira: responde lo que arma cada caso. */
    static void hora() throws Exception {
        final long real = Ntp.MINIMA + 123456789L;
        String[] casos = {"bien", "ajena", "sin hora", "corta", "imposible", "2036"};
        for (final String caso : casos) {
            final java.net.DatagramSocket s =
                    new java.net.DatagramSocket(0, java.net.InetAddress.getLoopbackAddress());
            Thread t =
                    new Thread() {
                        @Override
                        public void run() {
                            try {
                                java.net.DatagramPacket p =
                                        new java.net.DatagramPacket(new byte[48], 48);
                                s.receive(p);
                                s.send(
                                        new java.net.DatagramPacket(
                                                respuesta(p.getData(), caso, real),
                                                caso.equals("corta") ? 20 : 48,
                                                p.getSocketAddress()));
                            } catch (java.io.IOException e) {
                                throw new IllegalStateException(e);
                            }
                        }
                    };
            t.start();
            long r = 0;
            try {
                r = Ntp.pedir("127.0.0.1", s.getLocalPort())[0];
            } catch (java.io.IOException e) {
                /* rechazada */
            }
            t.join();
            s.close();
            long debe =
                    caso.equals("bien") ? real : caso.equals("2036") ? 2085978496000L + 5000 : 0;
            ok(debe == 0 ? r == 0 : Math.abs(r - debe) < 2000, "hora de internet: " + caso);
        }
        ok(
                Ntp.valido("time.cloudflare.com")
                        && Ntp.valido("192.168.88.1")
                        && !Ntp.valido("a b")
                        && !Ntp.valido("x:123")
                        && !Ntp.valido("http://x")
                        && !Ntp.valido(""),
                "servidor de hora: nombre o IP");
        ok(
                Zonas.valida("America/Lima")
                        && !Zonas.valida("Luna/Mar")
                        && Zonas.nombre("America/Lima", real).equals("Lima (GMT-5)")
                        && Zonas.nombre("Asia/Kolkata", real).equals("Kolkata (GMT+5:30)"),
                "zonas horarias");
        int[] m = {0, 30, 419, 720, 1230, 1439};
        String h24 = "", h12 = "";
        for (int x : m) h24 += Equipo.hora(x) + ",";
        Equipo.doce = true;
        for (int x : m) h12 += Equipo.hora(x) + ",";
        Equipo.doce = false;
        ok(
                h24.equals("00:00,00:30,06:59,12:00,20:30,23:59,")
                        && h12.equals("12:00 AM,12:30 AM,6:59 AM,12:00 PM,8:30 PM,11:59 PM,"),
                "horas de 24 y de 12");
        for (String z : Zonas.LISTA) ok(Zonas.valida(z), "zona " + z);
    }

    private static byte[] respuesta(byte[] q, String caso, long real) {
        byte[] r = new byte[48];
        r[0] = 0x24;
        r[1] = (byte) (caso.equals("sin hora") ? 0 : 3);
        System.arraycopy(q, 40, r, 24, 8);
        if (caso.equals("ajena")) r[24]++;
        long s =
                caso.equals("2036")
                        ? 5
                        : caso.equals("imposible") ? 2208988800L : real / 1000 + 2208988800L;
        for (int i = 0; i < 4; i++) r[40 + i] = (byte) (s >> 24 - 8 * i);
        return r;
    }

    public static void main(String[] a) throws Exception {
        hora();
        long M = Motor.MIN;
        Motor m = new Motor();
        long t = T, e = 5000;
        m.reanudar(t, e);
        int av = 0, r = 0;
        long s = 0;
        m.dia = T / 86400000L;
        while (r != Motor.BLOQUEAR && s < 4000) {
            s++;
            r = m.tick(t += 1000, e += 1000, 0, true);
            if (r >= 5) av++;
        }
        ok(s == 1800, "bloquea a los 30 min exactos");
        ok(av == 2, "avisa a los 5 y 1 min");
        ok(Motor.minutos(m.restante) == 120, "el bloqueo dura 2 horas");
        s = 0;
        do {
            s++;
            r = m.tick(t += 1000, e += 1000, 0, true);
        } while (r != Motor.LIBERAR && s < 9000);
        ok(s == 7200 && m.usado == 0, "libera a las 2 h con contador en cero");
        s = 0;
        do {
            s++;
            r = m.tick(t += 1000, e += 1000, 0, true);
        } while (r != Motor.BLOQUEAR && s < 9000);
        ok(s == 1800, "el ciclo se repite");
        for (int i = 0; i < 600; i++) m.tick(t += 1000, e += 1000, 0, false);
        ok(m.restante == 110 * M, "el bloqueo corre aunque YouTube no este abierto");
        Motor b = copia(m);
        b.reanudar(t + 60 * M, 1000);
        b.tick(t + 60 * M + 1000, 2000, 0, false);
        ok(Math.abs(b.restante - 50 * M) <= 1000, "apagado 1 h: descuenta 1 h");
        b = copia(m);
        b.reanudar(1000, 1000);
        b.tick(2000, 2000, 0, false);
        ok(Math.abs(b.restante - 110 * M) <= 1000, "arranca con reloj en 1970: sigue bloqueado");
        b.tick(t + 60 * M, 12000, 0, false);
        ok(Math.abs(b.restante - 50 * M) <= 1000, "al sincronizar la hora descuenta lo apagado");
        b = copia(m);
        b.reanudar(t + 500 * M, 1000);
        r = b.tick(t + 500 * M + 1000, 2000, 0, false);
        ok(r == Motor.LIBERAR, "apagado mas de 2 h: libera");
        Motor d = new Motor();
        d.reanudar(T, 0);
        d.tick(T, 1000, 0, true);
        d.tick(T + 1000, 2000, 0, true);
        d.tick(T + 1000 + 600000, 602000, 0, true);
        ok(d.usado <= 7000, "la suspension del TV no cuenta como uso");
        d.tick(T + 86400000L, 603000, 0, false);
        ok(d.usado == 0, "dia nuevo: contador en cero");
        Pin p = new Pin();
        p.tecla(1);
        p.tecla(5);
        p.tecla(2);
        p.tecla(5);
        p.tecla(5);
        p.tecla(1);
        p.tecla(1);
        ok(p.tecla(5) && p.valor().equals("1902"), "PIN con flechas");
        p.limpiar();
        p.numero(4);
        p.numero(3);
        p.numero(2);
        ok(p.numero(1) && p.valor().equals("4321"), "PIN con numeros");
        ok(Motor.minutos(60 * M + 1) == 61 && Motor.cuenta(7199000).equals("1:59:59"), "textos");
        reglas();
        System.out.println(c + " pruebas correctas");
    }

    static Motor copia(Motor m) {
        Motor b = new Motor();
        b.restante = m.restante;
        b.usado = m.usado;
        b.reloj = m.reloj;
        b.dia = m.dia;
        return b;
    }

    static final long H = 3600000L, D = 24 * H, Z = -5 * H;

    /** Lunes 2026-12-28 a la hora local indicada (Lima). */
    static long lunes(double h) {
        return 1798416000000L + (long) (h * H) - Z;
    }

    static Reglas nueva() {
        Reglas r = new Reglas();
        r.zona = Z;
        r.ciclo = false;
        return r;
    }

    static long[] correr(Reglas r, long t, long e, int seg, String app, boolean yt) {
        for (int i = 0; i < seg; i++) r.tick(t += 1000, e += 1000, app, true, yt);
        return new long[] {t, e};
    }

    static void reglas() {
        long M = Reglas.MIN;
        Reglas r = nueva();
        ok(r.diaDe(lunes(23.9)) + 1 == r.diaDe(lunes(24)), "el dia cambia a las 00:00");
        r.limites.put("yt", new int[] {15, 15, 15, 15, 15, 60, 0});
        r.tick(lunes(10), 0, "yt", true, true);
        long[] x = correr(r, lunes(10), 0, 899, "yt", true);
        ok(
                r.decidir(x[0], "yt", true) == Reglas.LIBRE && r.queda(x[0], "yt", true) == 1000,
                "limite por app: libre hasta 15 min");
        x = correr(r, x[0], x[1], 1, "yt", true);
        ok(
                r.decidir(x[0], "yt", true) == Reglas.APP && r.hasta == lunes(24),
                "bloquea la app hasta las 00:00 del dia siguiente");
        ok(r.decidir(x[0], "nf", false) == Reglas.LIBRE, "las demas apps siguen libres");
        r.decidir(x[0], "yt", true);
        r.extra(Reglas.APP, "yt", 15 * M, x[0]);
        ok(r.queda(x[0], "yt", true) == 15 * M, "bono de 15 min");
        x = correr(r, x[0], x[1], 900, "yt", true);
        ok(r.decidir(x[0], "yt", true) == Reglas.APP, "el bono se agota");
        r.tick(lunes(24.1), x[1] + 14 * H, "", false, false);
        ok(
                r.decidir(lunes(24.1), "yt", true) == Reglas.LIBRE && r.usado.isEmpty(),
                "se reinicia a las 00:00");
        ok(
                r.limiteApp(lunes(10) + 5 * D, "yt") == 60
                        && r.decidir(lunes(10) + 6 * D, "yt", true) == Reglas.APP,
                "horario por dia y limite 0 bloquea");

        r = nueva();
        r.tv = new int[] {30, 30, 30, 30, 30, 30, 30};
        r.tick(lunes(10), 0, "a", true, false);
        x = correr(r, lunes(10), 0, 900, "a", false);
        x = correr(r, x[0], x[1], 900, "b", false);
        ok(r.decidir(x[0], "c", false) == Reglas.TV, "tiempo total suma todas las apps");
        r.extra(Reglas.TV, "c", -1, x[0]);
        ok(r.decidir(x[0], "c", false) == Reglas.LIBRE, "quitar bloqueo por hoy");

        r = nueva();
        r.ponerNoches(new int[] {20 * 60 + 30, 22 * 60}, new int[] {420, 480});
        ok(
                r.decidir(lunes(20.4), "a", false) == Reglas.LIBRE
                        && r.queda(lunes(20.4), "a", false) == 6 * M,
                "antes de dormir avisa");
        ok(
                r.decidir(lunes(20.5), "a", false) == Reglas.SUENO && r.hasta == lunes(31),
                "dormir de 20:30 a 7:00");
        ok(
                r.decidir(lunes(30), "a", false) == Reglas.SUENO
                        && r.decidir(lunes(31), "a", false) == Reglas.LIBRE,
                "abre a las 7:00");
        long vie = 4 * D;
        ok(
                r.decidir(lunes(21) + vie, "a", false) == Reglas.LIBRE
                        && r.decidir(lunes(22) + vie, "a", false) == Reglas.SUENO,
                "viernes usa horario de fin de semana");
        r.decidir(lunes(21), "a", false);
        r.extra(Reglas.SUENO, "a", 30 * M, lunes(21));
        ok(
                r.decidir(lunes(21.4), "a", false) == Reglas.LIBRE
                        && r.decidir(lunes(21.5), "a", false) == Reglas.SUENO,
                "bono de 30 min al dormir");

        r = nueva();
        r.unaMas = 5 * M;
        r.tick(lunes(10), 0, "a", true, false);
        x = correr(r, lunes(10), 0, 299, "a", false);
        ok(r.decidir(x[0], "a", false) == Reglas.LIBRE, "un programa mas: libre");
        x = correr(r, x[0], x[1], 1, "a", false);
        ok(
                r.decidir(x[0], "a", false) == Reglas.MANUAL && r.hasta == -1,
                "al terminar bloquea hasta el PIN");
        r.extra(Reglas.MANUAL, "a", 60 * M, x[0]);
        ok(!r.manual && r.unaMas == 60 * M, "bono sobre bloqueo manual");

        r = nueva();
        r.ciclo = true;
        r.tick(lunes(10), 0, "yt", true, true);
        x = correr(r, lunes(10), 0, 1800, "yt", true);
        ok(
                r.decidir(x[0], "nf", false) == Reglas.CICLO && r.motor.restante == 120 * M,
                "ciclo: 30 min y TV completo 2 h");
        r.extra(Reglas.CICLO, "yt", 15 * M, x[0]);
        ok(r.queda(x[0], "yt", true) == 15 * M, "bono en el ciclo");
        x = correr(r, x[0], x[1], 900, "yt", true);
        ok(r.decidir(x[0], "yt", true) == Reglas.CICLO, "ciclo vuelve a bloquear");

        r = nueva();
        r.manipulado = true;
        r.limites.put("yt", new int[] {60, 60, 60, 60, 60, 60, 60});
        ok(
                r.decidir(lunes(10), "yt", true) == Reglas.MANIPULADO
                        && r.decidir(lunes(10), "nf", false) == Reglas.LIBRE,
                "permiso quitado: bloquea apps con limite");

        Reloj k = new Reloj();
        k.ahora(lunes(10), 0, false);
        ok(
                k.ahora(lunes(34), 1000, false) == lunes(10) + 1000,
                "adelantar la hora a mano no sirve");
        Reloj k2 = new Reloj();
        k2.desfase = k.desfase;
        ok(Math.abs(k2.ahora(lunes(35), 500, false) - lunes(11)) <= 1000, "tampoco tras reiniciar");
        ok(k2.ahora(lunes(12), 900, true) == lunes(12), "con hora automatica usa la real");
        Reloj k3 = new Reloj();
        k3.fijar(lunes(10), 1000);
        ok(
                k3.ahora(lunes(50), 61000, true) == lunes(10) + 60000
                        && k3.ahora(lunes(3), 62000, false) == lunes(10) + 61000,
                "con hora de internet, la del TV no importa");
        Reloj k4 = new Reloj();
        k4.desfase = k3.desfase;
        ok(k4.ahora(lunes(4), 5, false) == lunes(11) + 61000, "y al reiniciar sigue corregida");
        k3.soltar();
        ok(k3.ahora(lunes(3), 63000, true) == lunes(3), "al volver a la del TV, manda la del TV");

        // El TV venía 30 horas adelantado
        Reglas ad = nueva();
        ad.tick(lunes(40), 0, "", false, false);
        ad.usadoTv = 20 * M;
        ad.ponerCandado(lunes(40), 15 * M);
        ad.corregirHora(lunes(10), -30 * H);
        ok(
                ad.dia == ad.diaDe(lunes(10))
                        && ad.usadoTv == 20 * M
                        && ad.abre(lunes(10), Reglas.MANUAL, null) == lunes(10) + 15 * M,
                "corregir la hora: vuelve el dia, sigue lo visto y el candado dura lo mismo");

        // Corte de luz: el TV arranca 400 días atrás y la hora de internet llega antes que Android
        long real = lunes(500 * 24), atras = 400 * 24 * H;
        Reglas luz = nueva();
        luz.tick(real, 0, "", false, false);
        luz.permisoSueno = luz.permisoManip = real - 5 * 24 * H;
        luz.ponerCandado(real, 15 * M);
        luz.corregirHora(real, atras);
        ok(
                luz.permisoSueno < real
                        && luz.permisoManip < real
                        && luz.abre(real, Reglas.MANUAL, null) == real + 15 * M,
                "tras un corte de luz, corregir la hora no revive permisos ni alarga el candado");
        Reglas adel = nueva();
        adel.permisoSueno = lunes(35);
        adel.corregirHora(lunes(10), -30 * H);
        ok(adel.permisoSueno <= lunes(10), "un permiso vencido sigue vencido al atrasar la hora");
        Reloj k5 = new Reloj();
        k5.minima = real;
        k5.ahora(real - atras, 1000, false);
        ok(
                k5.ahora(real + 9000, 10000, false) == real + 9000,
                "a mano: Android recupera la fecha tras un corte");
        ok(
                k5.ahora(real + 9000 + 5 * H, 11000, false) == real + 10000,
                "y después un salto se ignora");

        java.util.Set<String> l = new java.util.HashSet<String>();
        l.add("Canal A");
        ok(
                Contenido.canalProhibido("Canal A", 1, l)
                        && !Contenido.canalProhibido("B", 1, l)
                        && !Contenido.canalProhibido("Canal A ", 2, l)
                        && Contenido.canalProhibido("B", 2, l)
                        && !Contenido.canalProhibido(null, 2, l),
                "canales: bloquear y permitir solo");
        ok(
                Contenido.esShort("hola #Shorts", 90000)
                        && Contenido.esShort("x", 45000)
                        && !Contenido.esShort("x", 300000)
                        && !Contenido.esShort("x", 0),
                "deteccion de Shorts");

        // Hallazgos de la revisión independiente
        r = nueva();
        r.tv = new int[] {30, 30, 30, 30, 30, 30, 30};
        r.ponerNoches(new int[] {20 * 60 + 30, 22 * 60}, new int[] {420, 480});
        r.usadoTv = 30 * M;
        r.dia = r.diaDe(lunes(18));
        ok(
                r.decidir(lunes(18), "a", false) == Reglas.TV && r.hasta == lunes(31),
                "promete volver al terminar de dormir, no a las 00:00");
        r = nueva();
        r.limites.put("x", new int[7]);
        ok(
                r.decidir(lunes(18), "x", false) == Reglas.APP && r.hasta == -1,
                "app bloqueada siempre: no promete una hora");
        r.limites.put("x", new int[] {0, 0, 0, 0, 0, 60, 60});
        ok(
                r.decidir(lunes(18), "x", false) == Reglas.APP && r.hasta == lunes(0) + 5 * D,
                "bloqueada entre semana: vuelve el sabado");
        Motor q = new Motor();
        q.reanudar(lunes(10), 0);
        q.dia = Reglas.div(lunes(10), D);
        long t = lunes(10), e = 0;
        for (int i = 0; i < 1500; i++) q.tick(t += 1000, e += 1000, 0, true);
        q.tick(t + H, e + H, 0, true);
        ok(q.usado > 24 * M, "una pausa de 1 h no renueva la sesion");
        q.tick(t + 4 * H, e + 4 * H, 0, true);
        ok(q.usado <= 5000, "descansar 2 h por cuenta propia si la renueva");
        q.bloquear(M);
        ok(q.total == M, "la barra usa la duracion real del bloqueo");
        r = nueva();
        r.sinUso = true;
        ok(r.decidir(lunes(10), "", false) == Reglas.MANIPULADO, "sin acceso a uso: bloquea el TV");
        r.extra(Reglas.MANIPULADO, "", -1, lunes(10));
        ok(r.decidir(lunes(11), "", false) == Reglas.LIBRE, "un adulto puede entrar a repararlo");
        {
            // Lunes 5 de enero de 1970, en hora UTC.
            long lun = 4 * Reglas.DIA;
            Reglas hh = new Reglas();
            hh.ponerNoches(new int[] {1230, 1320}, new int[] {420, 480});
            hh.dia = hh.diaDe(lun + 12 * Reglas.HORA);
            hh.motor.restante = 2 * Reglas.HORA;
            ok(
                    hh.abre(lun + 16 * Reglas.HORA, Reglas.CICLO, null) == lun + 18 * Reglas.HORA,
                    "un descanso de tarde abre al terminar");
            ok(
                    hh.abre(lun + 19 * Reglas.HORA, Reglas.CICLO, null) == lun + 31 * Reglas.HORA,
                    "un descanso que termina de noche abre a las 7:00");
            hh.motor.restante = 0;
            hh.tv = new int[] {60, 0, 60, 60, 60, -1, -1};
            hh.usadoTv = Reglas.HORA;
            ok(
                    hh.abre(lun + 16 * Reglas.HORA, Reglas.TV, null) == lun + 55 * Reglas.HORA,
                    "límite gastado y mañana sin TV: abre el miércoles a las 7:00");
            ok(hh.abre(lun, Reglas.MANUAL, null) == -1, "el bloqueo de un adulto no tiene hora");
            hh.tv = new int[] {-1, -1, -1, -1, -1, -1, -1};
            java.util.List<int[]> sm = hh.semanal(null);
            ok(
                    sm.size() == 4
                            && java.util.Arrays.equals(sm.get(0), new int[] {0, 3, 420, 1230, -1})
                            && java.util.Arrays.equals(sm.get(1), new int[] {4, 4, 420, 1320, -1})
                            && java.util.Arrays.equals(sm.get(2), new int[] {5, 5, 480, 1320, -1})
                            && java.util.Arrays.equals(sm.get(3), new int[] {6, 6, 480, 1230, -1}),
                    "horario semanal agrupado");
            hh.ponerNoches(new int[] {-1, -1}, new int[] {420, 480});
            hh.limites.put("a", new int[] {30, 30, 30, 30, 30, 90, 90});
            ok(
                    hh.semanal(null).size() == 1
                            && hh.semanal("a").size() == 2
                            && hh.semanal("a").get(1)[4] == 90,
                    "horario de una app");
            ok(
                    Equipo.modelo("TCL", "TCL 55C745").equals("TCL 55C745")
                            && Equipo.modelo("Google", "Chromecast").equals("Google Chromecast")
                            && Equipo.modelo(null, "X96").equals("X96"),
                    "dispositivo: la marca no se repite");
            ok(
                    Equipo.gigas(2040109466L, 1L << 30, false).equals("1.9 GB")
                            && Equipo.gigas(8000000000L, 1000000000L, false).equals("8 GB")
                            && Equipo.gigas(1500000000L, 1000000000L, true).equals("1,5 GB")
                            && Equipo.lleva(200).equals("3 h 20 min")
                            && Equipo.lleva(3180).equals("2 d 5 h"),
                    "dispositivo: memoria y tiempo encendido");
            ok(
                    Equipo.leePantalla("Media Projection: \n(com.ejemplo.graba, uid=0): SCREEN\n")
                                    .equals("com.ejemplo.graba")
                            && Equipo.leePantalla("Media Projection: \nnull").isEmpty(),
                    "dispositivo: quien lee la pantalla");
            long h = Reglas.HORA, cero = 1000 * Reglas.DIA;
            Ingreso in = new Ingreso();
            in.encender();
            ok(in.pregunta && !in.padre && in.quien.isEmpty(), "ingreso: al encender se pregunta");
            in.nino("Mateo");
            ok(
                    !in.pregunta
                            && in.quien.equals("Mateo")
                            && in.revisar(cero, cero, 60) == Ingreso.NADA,
                    "ingreso: un ni\u00f1o no abre el turno del padre");
            in.padre(cero, 60);
            ok(
                    in.revisar(cero + h - 1, cero + 3 * h, 60) == Ingreso.NADA
                            && in.revisar(cero + h, cero + 3 * h, 60) == Ingreso.PREGUNTAR
                            && in.plazo(cero + h + 20000) == 40000
                            && in.revisar(cero + h + 59999, cero + 3 * h, 60) == Ingreso.PREGUNTAR
                            && in.revisar(cero + h + 60000, cero + 3 * h, 60) == Ingreso.VENCIDO,
                    "ingreso: pregunta a la hora y espera un minuto");
            in.sigue(cero + h + 30000, 60);
            ok(
                    in.revisar(cero + 2 * h, cero + 3 * h, 60) == Ingreso.NADA
                            && in.revisar(cero + 2 * h + 30000, cero + 3 * h, 60)
                                    == Ingreso.PREGUNTAR,
                    "ingreso: al responder cuenta otra hora");
            in.sigue(cero + 2 * h + 40000, 60);
            ok(
                    in.revisar(cero + 3 * h - 1, cero + 3 * h, 60) == Ingreso.NADA
                            && in.revisar(cero + 3 * h, cero + 3 * h, 60) == Ingreso.VENCIDO,
                    "ingreso: a las tres horas se bloquea");
            in.padre(cero, 0);
            ok(
                    in.revisar(cero + 2 * h, cero + 3 * h, 0) == Ingreso.NADA
                            && in.revisar(cero + 3 * h, cero + 3 * h, 0) == Ingreso.VENCIDO,
                    "ingreso: sin preguntas, solo el final");
            in.padre(cero + 9 * h, 60);
            in.revisar(cero, cero + 3 * h, 60);
            ok(in.proxima == cero + h, "ingreso: si el reloj retrocede, no se salta la pregunta");
            in.salir();
            ok(!in.padre && in.quien.isEmpty(), "ingreso: terminar el turno del padre");
            ok(
                    Ingreso.limpiar("  Ana \t Luc\u00eda ", "x").equals("Ana Luc\u00eda")
                            && Ingreso.limpiar("<b>*", "Ni\u00f1o 1").equals("b")
                            && Ingreso.limpiar(" ", "Ni\u00f1o 1").equals("Ni\u00f1o 1")
                            && Ingreso.limpiar("Maximiliano Alejandro", "x").length() <= 14,
                    "ingreso: el nombre se limpia");
            ok(
                    Equipo.oculto(0, 50000) == 1
                            && Equipo.oculto(700, 50000) < 0
                            && Equipo.oculto(800, 50000) == 0
                            && Equipo.oculto(49400, 50000) == 0
                            && Equipo.oculto(49750, 50000) == .25f
                            && Equipo.oculto(50000, 50000) == 1,
                    "saludo: sale, se queda y se oculta");
            ok(
                    Equipo.asoma(0) == 0
                            && Equipo.asoma(1500) == 1
                            && Equipo.asoma(3000) == 0
                            && Equipo.cuadroSaludo(1000) == 1000
                            && Equipo.cuadroSaludo(Equipo.SALUDO) == Equipo.SALUDO
                            && Equipo.cuadroSaludo(
                                            Equipo.SALUDO + Equipo.QUIETO + Equipo.VAIVEN / 2)
                                    == Equipo.SALUDO - Equipo.VAIVEN / 2
                            && Equipo.cuadroSaludo(Equipo.CICLO - 1) == Equipo.SALUDO,
                    "saludo: se asoma del circulo, vuelve y descansa");
            // Mientras dice que está quieto, el cuadro no cambia; y nunca salta de golpe.
            boolean fijo = true;
            long mueve = 0, salto = 0;
            for (long y = -5000; y < 300000; y += 10) {
                long c = Equipo.cuadroSaludo(Equipo.enCiclo(y)),
                        d = Equipo.cuadroSaludo(Equipo.enCiclo(y + 10));
                if (Equipo.quieto(y) > 10) fijo &= c == d;
                else mueve += 10;
                if (c != Equipo.SALUDO || d != 0) salto = Math.max(salto, Math.abs(c - d));
            }
            ok(fijo && salto <= 10, "saludo: quieto de verdad y sin saltos");
            ok(mueve < 50000, "saludo: en cinco minutos se mueve menos de uno: " + mueve);
            ok(
                    Ingreso.mira(0, 1) == 0
                            && Ingreso.mira(0, 2) == 1
                            && Ingreso.mira(1, 2) == -1
                            && Ingreso.mira(2, 3) == -1
                            && Ingreso.mira(2, 4) == 1,
                    "hijos: se miran de dos en dos");
            Reglas pe = new Reglas();
            pe.permitidas = new java.util.TreeSet<String>();
            pe.permitidas.add("si");
            pe.sistema.add("inicio");
            ok(
                    pe.decidir(0, "si", false) == Reglas.LIBRE
                            && pe.decidir(0, "inicio", false) == Reglas.LIBRE
                            && pe.decidir(0, "", false) == Reglas.LIBRE
                            && pe.decidir(0, "no", false) == Reglas.APP
                            && pe.hasta == -1
                            && pe.queda(0, "no", false) == 0,
                    "permitidas: solo las marcadas, sin tocar el inicio del TV");
            pe.extra(Reglas.APP, "no", 15 * Reglas.MIN, 0);
            ok(
                    pe.decidir(0, "no", false) == Reglas.LIBRE
                            && pe.queda(0, "no", false) == 15 * Reglas.MIN,
                    "permitidas: un adulto da tiempo a otra app");
            pe.suspender(0, Reglas.HORA);
            ok(pe.decidir(1, "otra", false) == Reglas.LIBRE, "permitidas: el padre las ve todas");
            ok(
                    Equipo.herramienta("com.android.tv.settings")
                            && Equipo.herramienta("com.android.vending")
                            && !Equipo.herramienta("com.google.android.youtube.tv")
                            && !Equipo.herramienta("com.netflix.ninja"),
                    "permitidas: ajustes y tiendas no se ofrecen a los ninos");
            // 1970-01-01 fue jueves: el día 1 es viernes y el 2, sábado.
            Reglas ma = new Reglas();
            ma.ponerNoches(
                    new int[] {20 * 60 + 30, 21 * 60, 21 * 60, 20 * 60 + 30}, new int[] {420, 480});
            long vi = Reglas.DIA;
            ok(
                    !ma.manana(vi + 5 * Reglas.HORA + 59 * Reglas.MIN)
                            && ma.manana(vi + 6 * Reglas.HORA)
                            && ma.manana(vi + 6 * Reglas.HORA + 59 * Reglas.MIN)
                            && !ma.manana(vi + 7 * Reglas.HORA)
                            && !ma.manana(vi + 22 * Reglas.HORA),
                    "manana: desde las 6 y hasta que abre");
            ok(
                    !ma.finde(vi + 6 * Reglas.HORA)
                            && ma.finde(vi + Reglas.DIA + Reglas.HORA)
                            && ma.finde(vi + 2 * Reglas.DIA + 7 * Reglas.HORA)
                            && !ma.finde(vi + 3 * Reglas.DIA),
                    "manana: el fin de semana no hay colegio");
            Ingreso bi = new Ingreso();
            bi.nino("Ana");
            bi.bienvenida = true;
            bi.salir();
            ok(!bi.bienvenida && bi.quien.equals("Ana"), "bienvenida: termina y recuerda quien");
            bi.nino("Ana");
            bi.sesion = true;
            bi.abre(1000);
            ok(
                    !bi.volvio(true, false, 5000)
                            && !bi.volvio(false, true, 6000)
                            && !bi.volvio(false, false, 7000)
                            && bi.volvio(true, false, 8000),
                    "sesion: al cerrar la app vuelve a la bienvenida, no mientras se abre");
            bi.abre(10000);
            ok(
                    !bi.volvio(true, false, 29000) && bi.volvio(true, false, 31000),
                    "sesion: si la app no llega a abrirse, tambien vuelve");
            bi.padre(0, 60);
            ok(!bi.volvio(true, false, 99000), "sesion: el padre usa el inicio del TV");
            java.util.List<Ingreso.Hijo> hs = new java.util.ArrayList<Ingreso.Hijo>();
            for (int i = 0; i < 5; i++) hs.add(new Ingreso.Hijo("N" + i, i % 2, i));
            java.util.List<Ingreso.Hijo> le =
                    Ingreso.leer(Ingreso.escribir(hs) + "roto\nx\ty\tz\n");
            ok(
                    le.size() == Ingreso.MAX_HIJOS
                            && le.get(3).nombre.equals("N3")
                            && le.get(3).quien == Ingreso.OSITA
                            && le.get(3).color == 3
                            && new Ingreso.Hijo("", 9, 99).color == 0
                            && Ingreso.leer("").isEmpty(),
                    "hijos: se guardan y se leen, sin pasar de cuatro");
            ok(
                    Equipo.via("wlan0") == Equipo.WIFI
                            && Equipo.via("eth0") == Equipo.CABLE
                            && Equipo.via("tun0") == Equipo.OTRA,
                    "dispositivo: tipo de red");
            ok(
                    Equipo.breve(150).equals("2 h 30 min")
                            && Equipo.breve(120).equals("2 h")
                            && Equipo.breve(45).equals("45 min"),
                    "duración breve");
        }
        ok(
                !Equipo.recuperar(1999, 9999, false)
                        && Equipo.recuperar(2000, 4000, false)
                        && !Equipo.recuperar(9000, 3999, false)
                        && !Equipo.recuperar(7999, 9999, true),
                "recupera el bloqueo tapado, sin insistir de más");
        try {
            java.io.File dir = java.nio.file.Files.createTempDirectory("reg").toFile();
            Registro.abrir(dir, 7, 0);
            Registro.nota("uno");
            Registro.problema("dos\nlíneas");
            Registro.error("tres", new RuntimeException("x", new java.io.IOException("raíz")));
            java.util.List<String> lin = Registro.leer(10);
            ok(
                    lin.size() == 3
                            && lin.get(2).endsWith("uno")
                            && !Registro.esProblema(lin.get(2))
                            && Registro.esProblema(lin.get(1))
                            && lin.get(1).contains("dos líneas")
                            && lin.get(0).contains("raíz")
                            && lin.get(0).contains("Prueba.java"),
                    "registro: orden, problemas y errores");
            Compartir comp =
                    new Compartir("Título <b>", "Copiar", "Copiado", "Bajar", "WhatsApp", "Correo");
            String url = "http://127.0.0.1:" + comp.puerto() + "/";
            try (java.util.Scanner sc =
                    new java.util.Scanner(
                            new java.net.URL(url + comp.codigo).openStream(), "UTF-8")) {
                ok(
                        sc.useDelimiter("\\A").next().contains("dos líneas"),
                        "el registro se lee por la red con el código");
            }
            Registro.nota("malo </pre><script>x</script>");
            try (java.util.Scanner sc =
                    new java.util.Scanner(
                            new java.net.URL(url + comp.codigo).openStream(), "UTF-8")) {
                String pg = sc.useDelimiter("\\A").next();
                ok(
                        !pg.contains("<script>x")
                                && pg.contains("Título &lt;b&gt;")
                                && pg.contains("https://wa.me/?text=TV%20Timer%0A")
                                && pg.contains("mailto:"),
                        "la página del celular limpia los textos y trae los botones");
            }
            try (java.util.Scanner sc =
                    new java.util.Scanner(
                            new java.net.URL(url + comp.codigo + "/txt").openStream(), "UTF-8")) {
                ok(
                        sc.useDelimiter("\\A").next().contains("</pre><script>x"),
                        "el archivo trae el registro tal cual");
            }
            for (int i = 0; i < 10; i++) {
                java.net.HttpURLConnection hc =
                        (java.net.HttpURLConnection) new java.net.URL(url + "123").openConnection();
                ok(hc.getResponseCode() == 404, "código equivocado");
            }
            Thread.sleep(200);
            boolean cerrado = false;
            try {
                new java.net.URL(url + comp.codigo).openStream();
            } catch (java.io.IOException err) {
                cerrado = true;
            }
            ok(
                    cerrado && Compartir.resumen(1500).length() <= 1510,
                    "se cierra tras 10 códigos equivocados");
            for (int i = 0; i < 6000; i++)
                Registro.nota("relleno para comprobar que el archivo no crece sin límite");
            long tam = 0;
            for (java.io.File fi : dir.listFiles()) tam += fi.length();
            ok(tam < 2.1 * Registro.TOPE, "el registro no crece sin límite");
            Registro.borrar();
            ok(Registro.leer(5).isEmpty(), "borrar el registro");
        } catch (Exception err) {
            throw new AssertionError(err);
        }
        boolean[][] qr = Qr.crear("http://192.168.88.250:8090/4839");
        StringBuilder dib = new StringBuilder();
        for (boolean[] fl : qr) for (boolean x1 : fl) dib.append(x1 ? 1 : 0);
        if (System.getenv("QR") != null) System.out.println("QR " + dib);
        ok(
                dib.length() == 841
                        && Integer.toHexString(dib.toString().hashCode()).equals("5baf4f7e"),
                "código QR igual al que leyó un lector");
        StringBuilder largo = new StringBuilder();
        for (boolean[] fl :
                Qr.crear("https://panel-de-la-familia.ejemplo.com.pe:18443/agregar#ABCDEFGH")) {
            for (boolean x1 : fl) largo.append(x1 ? 1 : 0);
        }
        if (System.getenv("QR") != null) System.out.println("QR " + largo);
        ok(
                largo.length() == 37 * 37
                        && Integer.toHexString(largo.toString().hashCode()).equals("63c0bb2e"),
                "código QR largo igual al que leyó un lector: "
                        + Integer.toHexString(largo.toString().hashCode()));
        {
            // Lunes 5 de enero de 1970, en hora UTC.
            long lu = 4 * Reglas.DIA;
            Reglas vg = new Reglas();
            vg.dia = vg.diaDe(lu + 12 * Reglas.HORA);
            ok(
                    vg.vigente(lu + 12 * Reglas.HORA) == Reglas.LIBRE,
                    "sin nada en curso, al encender se pide el PIN");
            vg.motor.restante = Reglas.HORA;
            vg.manual = true;
            ok(
                    vg.vigente(lu + 12 * Reglas.HORA) == Reglas.CICLO,
                    "apagar y prender conserva el descanso");
            vg.motor.restante = 0;
            vg.ponerNoches(new int[] {1230, 1320}, new int[] {420, 480});
            ok(
                    vg.vigente(lu + 21 * Reglas.HORA) == Reglas.SUENO
                            && vg.vigente(lu + 12 * Reglas.HORA) == Reglas.LIBRE,
                    "y la hora de dormir");
            vg.permisoSueno = lu + 22 * Reglas.HORA;
            ok(
                    vg.vigente(lu + 21 * Reglas.HORA) == Reglas.LIBRE,
                    "salvo que un adulto diera más tiempo");
            vg.tv = new int[] {60, 60, 60, 60, 60, 60, 60};
            vg.usadoTv = Reglas.HORA;
            ok(vg.vigente(lu + 12 * Reglas.HORA) == Reglas.TV, "y el límite del día");
        }
        ok(
                Equipo.siguenAjustes(false, false, false, false, 7999)
                        && !Equipo.siguenAjustes(false, false, false, false, 8000),
                "engranaje: espera a que abran los ajustes");
        ok(
                Equipo.siguenAjustes(true, true, false, false, 89999)
                        && !Equipo.siguenAjustes(true, true, false, false, 90000)
                        && Equipo.siguenAjustes(true, true, true, false, 299999)
                        && !Equipo.siguenAjustes(true, true, true, false, 300000),
                "engranaje: el bloqueo vuelve si nadie toca nada");
        ok(
                !Equipo.siguenAjustes(false, true, true, false, 0)
                        && Equipo.siguenAjustes(false, true, true, true, 1000),
                "engranaje: al salir vuelve el bloqueo, salvo en una pantalla de permisos");
        ok(
                Equipo.reposo(119999, 2) == 0
                        && Equipo.reposo(120000, 2) == 1
                        && Equipo.reposo(419999, 2) == 1
                        && Equipo.reposo(420000, 2) == 2
                        && Equipo.reposo(9999999, 0) == 0,
                "reposo de la pantalla: normal, tenue, negra, nunca");
        java.util.HashSet<Integer> zonas = new java.util.HashSet<Integer>();
        boolean dentro = true;
        for (int i = 0; i < 60; i++) {
            float lx = Equipo.lugar(i, false), ly = Equipo.lugar(i, true);
            dentro &= lx >= 0 && lx < 1 && ly >= 0 && ly < 1;
            zonas.add((int) (lx * 4) * 4 + (int) (ly * 4));
        }
        ok(dentro && zonas.size() == 16, "en una hora, la hora tenue pasa por toda la pantalla");
        for (final int tv : new int[] {0, 1, 2})
            try {
                // 0: TV común, sin ese permiso. 1: TCL con AUTO_START. 2: TCL que no obedece.
                final boolean[] dado = new boolean[1];
                final StringBuilder todo = new StringBuilder();
                Ayudante.Consola falso =
                        new Ayudante.Consola() {
                            public String orden(String c) {
                                todo.append(c).append('\n');
                                if (tv == 0 && c.contains("_START"))
                                    return "Error: Unknown operation string: X";
                                if (tv != 0 && c.contains("APP_AUTO_START"))
                                    return "Error: Unknown operation string: APP_AUTO_START";
                                if (tv == 1 && c.contains(" AUTO_START allow")) dado[0] = true;
                                return c.startsWith("appops get")
                                        ? (dado[0]
                                                ? "AUTO_START: allow; time=+1s"
                                                : "No operations.\nDefault mode: ignore")
                                        : "";
                            }
                        };
                int antes = Ayudante.inicio(falso, "x");
                Ayudante.dar(falso, "x");
                int luego = Ayudante.inicio(falso, "x");
                ok(
                        antes == (tv == 0 ? Ayudante.NO_HACE_FALTA : Ayudante.NO)
                                && luego
                                        == (tv == 0
                                                ? Ayudante.NO_HACE_FALTA
                                                : tv == 1 ? Ayudante.SI : Ayudante.NO),
                        "asistente de permisos, TV " + tv);
                ok(
                        todo.indexOf("write-settings") > todo.lastIndexOf("appops set"),
                        "guarda al final");
            } catch (java.io.IOException err) {
                throw new AssertionError(err);
            }
        ok(
                Equipo.permisosInicio(
                                        "CAMERA: allow\n"
                                                + "AUTO_START: ignore; rejectTime=+2m\n"
                                                + "ASSOC_START: allow")
                                .equals("AUTO_START ignore, ASSOC_START allow")
                        && Equipo.permisosInicio("").equals("-"),
                "resumen de permisos de inicio");
        colores();
        ok(Colores.valido(7) == 0 && Colores.valido(-1) == 0 && Colores.valido(3) == 3, "color");
        Intentos n = new Intentos();
        n.mal(1000);
        n.mal(1000);
        ok(n.espera(1000) == 0 && n.quedan() == 1, "2 errores: sin espera");
        n.mal(1000);
        ok(
                n.espera(1000) == 300
                        && n.espera(1000 + 299000) == 1
                        && n.espera(1000 + 300000) == 0,
                "al tercer error, 5 minutos");
        for (int i = 0; i < 3; i++) n.mal(400000);
        ok(n.espera(400000) == 300, "otros 3 errores, otros 5 minutos");
        Intentos n2 = new Intentos();
        n2.retomar(1000000, 880000, 50);
        ok(n2.espera(50) == 120, "la espera sigue tras reiniciar el TV");
        n2 = new Intentos();
        n2.retomar(1000000, 5, 0);
        ok(n2.espera(0) == 300, "con la hora atrasada no pasa de 5 minutos");
        n2 = new Intentos();
        n2.retomar(1000, 2000, 0);
        ok(n2.espera(0) == 0, "una espera vencida no vuelve");
        n.bien();
        ok(n.espera(100000) == 0, "el PIN correcto borra la espera");

        ok(
                !Reglas.pedirAlArrancar(2, -1, 7)
                        && Reglas.pedirAlArrancar(1, 7, 8)
                        && !Reglas.pedirAlArrancar(2, 8, 8)
                        && !Reglas.pedirAlArrancar(0, 7, 8),
                "PIN al arrancar: una vez por arranque y no al instalar");
        r = nueva();
        r.unaMas = 5 * M;
        r.bloquearAlEncender();
        ok(
                r.decidir(lunes(10), "a", false) == Reglas.MANUAL && r.unaMas == 5 * M,
                "encender bloquea y conserva lo que queda de un programa mas");
        // Un nino elige y el programa sigue: al terminar, bloquea como lo pidio el adulto.
        r.manual = false;
        r.tick(lunes(10), 0, "a", true, false);
        ok(!r.tick(lunes(10), 4 * M, "a", true, false), "un programa mas: todavia no termina");
        ok(
                r.tick(lunes(10), 6 * M, "a", true, false)
                        && r.decidir(lunes(10), "a", false) == Reglas.MANUAL,
                "un programa mas: avisa al terminar, para que un nino no lo quite eligiendo");
        ok(!r.tick(lunes(10), 7 * M, "a", true, false), "un programa mas: avisa una sola vez");
        r.manual = false;
        r.unaMas = 5 * M;
        r.tick(lunes(10) + 24 * 60 * M, 7 * M + 24 * 60 * M, "a", true, false);
        ok(r.unaMas == 0 && !r.manual, "un programa mas no pasa al dia siguiente");
        r.extra(Reglas.MANUAL, "a", -1, lunes(10));
        ok(r.decidir(lunes(10), "a", false) == Reglas.LIBRE, "el PIN lo libera");
        ok(
                Reglas.inicio(7, -1, 7, 9 * M) == 0
                        && Reglas.inicio(7, 7, 8, M) == 0
                        && Reglas.inicio(7, 7, 8, 9 * M) == 2
                        && Reglas.inicio(7, 8, 8, M) == 1,
                "detecta si el TV impide el inicio automático");
        r = nueva();
        r.ponerNoches(new int[] {1230, 1320}, new int[] {420, 480});
        ok(
                r.cierraHoy(lunes(10)) == 1230 && r.cierraHoy(lunes(10) + 4 * 24 * H) == 1320,
                "hora de dormir de esta noche");
        Intentos in = new Intentos();
        in.mal(0);
        in.mal(0);
        ok(in.quedan() == 1, "intentos que quedan antes de la espera");
        ok(
                Reglas.trasCorte(2, 0, 3 * M)
                        && !Reglas.trasCorte(2, 0, M)
                        && !Reglas.trasCorte(1, 0, 9 * M)
                        && !Reglas.trasCorte(2, -1, 9 * M)
                        && !Reglas.trasCorte(2, 9 * M, M),
                "pide el PIN si la app estuvo cerrada");
        ok(
                Equipo.densidad(1920, 1080) == 320
                        && Equipo.densidad(1280, 720) == 213
                        && Equipo.densidad(3840, 2160) == 640
                        && Equipo.densidad(1080, 1920) == 320
                        && Equipo.densidad(1024, 768) == 170,
                "la pantalla mide 960 x 540 dp en cualquier equipo");
        ok(
                Equipo.esYoutube("com.google.android.youtube.tvkids")
                        && Equipo.esYoutube("com.amazon.firetv.youtube")
                        && !Equipo.esYoutube("com.netflix.ninja"),
                "reconoce YouTube en TV, TV box y Fire TV");
        ok(
                Equipo.hueca("com.google.android.tv.frameworkpackagestubs")
                        && !Equipo.hueca("com.android.tv.settings")
                        && !Equipo.hueca(null),
                "detecta ajustes vacíos");
        String YT = "com.google.android.youtube.tv",
                ST = "org.smarttube.stable",
                TT = "io.gh.reisxd.tizentube.cobalt",
                KD = "com.google.android.youtube.tvkids";
        ok(
                Equipo.esYoutube(TT)
                        && Equipo.esYoutube(ST)
                        && Equipo.esYoutube("com.teamsmart.videomanager.tv")
                        && Equipo.nombreYoutube("TizenTube Cobalt")
                        && Equipo.nombreYoutube("Smart Tube beta")
                        && !Equipo.nombreYoutube("Tubi"),
                "reconoce TizenTube y SmartTube");
        r = nueva();
        r.ciclo = false;
        r.limites.put(YT, new int[] {0, 0, 0, 0, 0, 0, 0});
        ok(
                r.decidir(lunes(10), ST, true) == Reglas.APP
                        && r.decidir(lunes(10), TT, true) == Reglas.APP
                        && r.decidir(lunes(10), KD, true) == Reglas.LIBRE
                        && r.decidir(lunes(10), "com.netflix.ninja", false) == Reglas.LIBRE,
                "bloquear YouTube bloquea SmartTube y TizenTube, no Kids");
        r.limites.put(YT, new int[] {60, 60, 60, 60, 60, 60, 60});
        r.usado.put(YT, 30 * M);
        r.usado.put(ST, 20 * M);
        r.usado.put(TT, 9 * M);
        ok(
                r.usadoApp(TT) == 59 * M
                        && r.queda(lunes(10), ST, true) == M
                        && r.decidir(lunes(10), YT, true) == Reglas.LIBRE,
                "el tiempo se suma entre todas");
        r.usado.put(TT, 10 * M);
        ok(
                r.decidir(lunes(10), ST, true) == Reglas.APP
                        && r.decidir(lunes(10), YT, true) == Reglas.APP,
                "al llegar al limite se bloquean todas");
        r.extra(Reglas.APP, ST, 15 * M, lunes(10));
        ok(r.queda(lunes(10), TT, true) == 15 * M, "el tiempo extra tambien es comun");
        r.limites.put(ST, new int[] {-1, -1, -1, -1, -1, -1, -1});
        ok(
                r.decidir(lunes(10), ST, true) == Reglas.LIBRE && r.usadoApp(YT) == 40 * M,
                "un limite propio la separa");
        r = nueva();
        r.ciclo = false;
        r.juntas = false;
        r.limites.put(YT, new int[] {0, 0, 0, 0, 0, 0, 0});
        ok(r.decidir(lunes(10), ST, true) == Reglas.LIBRE, "se puede desactivar");
        r = nueva();
        r.limites.put(ST, new int[] {0, 0, 0, 0, 0, 0, 0});
        ok(r.decidir(lunes(10), YT, true) == Reglas.LIBRE, "bloquear SmartTube no bloquea YouTube");
        java.util.Random az = new java.util.Random(7);
        boolean bien = true;
        java.util.Set<Integer> vistas = new java.util.HashSet<Integer>();
        for (int i = 0; i < 20000 && bien; i++) {
            Reto rt = Reto.nuevo(az, Reto.SECUNDARIA);
            vistas.add(rt.respuesta);
            // Se vuelve a resolver desde el texto, sin usar los números con que se creó.
            java.util.regex.Matcher
                    m =
                            java.util.regex.Pattern.compile(
                                            "(\\d+)x \u2212 (\\d+) = (\\d+)x \\+ (\\d+)")
                                    .matcher(rt.texto),
                    w =
                            java.util.regex.Pattern.compile(
                                            "(\\d+)\\(x \\+ (\\d+)\\) = (\\d+)x \\+ (\\d+)")
                                    .matcher(rt.texto);
            java.util.regex.Matcher g = m.matches() ? m : w.matches() ? w : null;
            if (g == null) {
                bien = false;
                break;
            }
            int A = Integer.parseInt(g.group(1)),
                    B = Integer.parseInt(g.group(2)),
                    C = Integer.parseInt(g.group(3)),
                    D = Integer.parseInt(g.group(4)),
                    num = g == m ? D + B : D - A * B;
            bien =
                    A > C
                            && num % (A - C) == 0
                            && num / (A - C) == rt.respuesta
                            && rt.respuesta > 9
                            && rt.respuesta < 100
                            && rt.correcto("" + rt.respuesta)
                            && !rt.correcto("00");
        }
        ok(bien && vistas.size() == 49, "ecuaciones con una sola respuesta de dos cifras");
        for (int i = 0; i < 2000 && bien; i++) {
            Reto rt = Reto.nuevo(az, Reto.BASICO);
            String[] z = rt.texto.split("\\D+");
            bien =
                    Integer.parseInt(z[0]) * Integer.parseInt(z[1]) == rt.respuesta
                            && rt.respuesta > 9
                            && rt.respuesta < 100;
        }
        ok(bien, "multiplicaciones de dos cifras");
        // Control remoto: solo los botones de un control, y ninguno escribe un número.
        ok(
                Teclas.codigo("arriba") == 19
                        && Teclas.codigo("ok") == 23
                        && Teclas.codigo("reproducir") == 85,
                "teclas: codigos de Android");
        ok(
                Teclas.codigo("7") == 0
                        && Teclas.codigo("") == 0
                        && Teclas.codigo("26") == 0
                        && Teclas.codigo("OK") == 0,
                "teclas: ni numeros, ni encendido, ni nada mas");
        ok(
                Teclas.accion(19, 33) == 16
                        && Teclas.accion(23, 33) == 20
                        && Teclas.accion(19, 32) == 0
                        && Teclas.accion(Teclas.ATRAS, 21) == 1
                        && Teclas.accion(82, 36) == 0,
                "teclas: por Accesibilidad, las flechas desde Android 13");
        // Desde la web, cada casilla empieza al azar: las mismas flechas no dicen el mismo PIN.
        java.util.Random azar = new java.util.Random(1);
        java.util.Set<String> salen = new java.util.HashSet<String>();
        for (int i = 0; i < 50; i++) {
            Pin web = new Pin();
            web.mezclar(azar);
            for (int j = 0; j < 4; j++) {
                web.tecla(Pin.ARRIBA);
                web.tecla(Pin.OK);
            }
            salen.add(web.valor());
        }
        ok(salen.size() > 45, "pin desde la web: las flechas no lo delatan");
        Pin medio = new Pin();
        medio.numero(9);
        medio.mezclar(azar);
        ok(medio.valor().startsWith("9"), "pin desde la web: no toca lo ya escrito");
        Pin p2 = new Pin(2);
        ok(!p2.numero(4) && p2.numero(7) && p2.valor().equals("47"), "resultado de dos cifras");
        ok(
                Equipo.cronometro(1, true, true, 30 * M)
                        && !Equipo.cronometro(1, false, true, 30 * M)
                        && Equipo.cronometro(2, false, true, 30 * M)
                        && !Equipo.cronometro(0, true, true, 30 * M)
                        && !Equipo.cronometro(1, true, false, 30 * M)
                        && !Equipo.cronometro(1, true, true, Reglas.INF)
                        && !Equipo.cronometro(1, true, true, 0),
                "cronometro: solo en YouTube, con limite y con el TV en uso");
        ok(
                Equipo.corto(24 * M + 35000).equals("24:35")
                        && Equipo.corto(48000).equals("0:48")
                        && Equipo.corto(65 * M).equals("1:05:00"),
                "formato del cronometro");
        ok(
                Equipo.urgencia(6 * M) == 0
                        && Equipo.urgencia(5 * M) == 1
                        && Equipo.urgencia(M) == 2,
                "colores del cronometro");
        r = nueva();
        r.limites.put(YT, new int[] {20, 20, 20, 20, 20, 20, 20});
        ok(r.queda(lunes(10), YT, true) == 20 * M, "cronometro: manda el limite mas cercano");
        r = nueva();
        r.ponerNoches(new int[] {1200, 1290, 1320, 1230}, new int[] {420, 480, 540, 390});
        long dd = 24 * H;
        ok(
                r.cierraHoy(lunes(12)) == 1200
                        && r.cierraHoy(lunes(12) + 3 * dd) == 1200
                        && r.cierraHoy(lunes(12) + 4 * dd) == 1290
                        && r.cierraHoy(lunes(12) + 5 * dd) == 1320
                        && r.cierraHoy(lunes(12) + 6 * dd) == 1230,
                "dormir: viernes, sabado y domingo por separado");
        ok(
                r.finSueno(lunes(23) + 5 * dd) == lunes(9) + 6 * dd
                        && r.finSueno(lunes(1) + 7 * dd) == lunes(6) + 7 * dd + 30 * M
                        && r.semanal(null).size() == 5,
                "dormir: cada noche abre a su hora la manana siguiente");
        Reglas dos = new Reglas();
        dos.ponerNoches(new int[] {1230, 1320}, new int[] {420, 480});
        ok(
                java.util.Arrays.equals(
                                dos.cierra, new int[] {1230, 1230, 1230, 1230, 1320, 1320, 1230})
                        && java.util.Arrays.equals(
                                dos.desde, new int[] {420, 420, 420, 420, 420, 480, 480}),
                "horario: los dos grupos de antes se conservan");
        horarioPermitido();
        ok(
                Equipo.callar(0, true, false, false) == Equipo.PAUSAR
                        && Equipo.callar(2000, true, false, false) == Equipo.TAPAR
                        && Equipo.callar(2000, true, true, false) == Equipo.PAUSAR + Equipo.TAPAR
                        && Equipo.callar(2000, true, false, true) == Equipo.NADA,
                "sonido: un video se detiene aunque el TV no diga que suena");
        ok(
                Equipo.callar(9000, false, false, false) == Equipo.NADA
                        && Equipo.callar(9000, false, true, true)
                                == Equipo.PAUSAR + Equipo.SILENCIAR,
                "sonido: si nada lo para, se silencia el TV");
        r = nueva();
        r.tv = new int[] {30, 30, 30, 30, 30, 30, 30};
        r.tick(lunes(12), 0, "a", true, false);
        for (int seg = 1; seg <= 31 * 60; seg++) {
            r.tick(lunes(12) + seg * 1000L, seg * 1000L, "a", true, false);
        }
        int bloqueado = r.decidir(lunes(13), "a", false);
        long llevaba = r.usadoTv;
        r.ponerEnCero();
        ok(
                bloqueado == Reglas.TV
                        && r.decidir(lunes(13), "a", false) == Reglas.LIBRE
                        && r.usadoTv == 0
                        && r.queda(lunes(13), "a", false) == 30 * M,
                "contador en cero: vuelve el tiempo completo");
        r.tick(lunes(13), 2000000, "a", true, false);
        r.tick(lunes(13) + 1000, 2001000, "a", true, false);
        ok(
                r.vistoTv() == llevaba + r.usadoTv
                        && r.usadoTv > 0
                        && r.vistoApp("a") == r.vistoTv(),
                "contador en cero: lo visto en el dia no se pierde");
        r.tick(lunes(12) + 24 * H, 3000000, "a", false, false);
        ok(r.vistoTv() == 0 && r.vistoApp("a") == 0, "contador en cero: al dia siguiente, nada");
        java.util.HashSet<String> casa =
                new java.util.HashSet<String>(java.util.Arrays.asList("tv.inicio"));
        ok(
                Equipo.cuenta("com.app", casa, "yo")
                        && !Equipo.cuenta("tv.inicio", casa, "yo")
                        && !Equipo.cuenta("yo", casa, "yo")
                        && !Equipo.cuenta("", casa, "yo")
                        && !Equipo.cuenta("com.android.systemui", casa, "yo"),
                "uso: cuentan las apps, no el TV encendido");
        r = nueva();
        r.usado.put("tv.inicio", 40 * M);
        r.usado.put("com.app", 20 * M);
        r.usadoTv = 60 * M;
        r.descontar("tv.inicio");
        ok(r.usadoTv == 20 * M && r.usado.size() == 1, "uso: se descuenta lo sumado de mas");
        r = nueva();
        r.tv = new int[] {60, 60, 60, 60, 60, 60, 60};
        r.usadoTv = 60 * M;
        r.manual = true;
        r.suspender(lunes(15), 3 * Reglas.HORA);
        ok(
                r.decidir(lunes(15), "a", true) == Reglas.LIBRE
                        && r.vigente(lunes(15)) == Reglas.LIBRE
                        && r.queda(lunes(15), "a", true) == Reglas.INF,
                "suspender: nada bloquea");
        r.dia = r.diaDe(lunes(15));
        r.tick(lunes(15), 1000, "a", true, true);
        r.tick(lunes(15) + 1000, 2000, "a", true, true);
        ok(
                r.usadoTv == 60 * M && r.vistoTv() == 60 * M + 1000 && r.motor.usado == 0,
                "suspender: se ve en las estadisticas y no gasta el tiempo");
        ok(
                r.decidir(lunes(15) + 3 * Reglas.HORA, "a", true) == Reglas.TV && !r.manual,
                "suspender: al terminar vuelven las reglas");
        ok(
                r.decidir(lunes(15) - Reglas.DIA, "a", false) != Reglas.LIBRE,
                "suspender: un reloj sin hora no la alarga");
        r.suspender(lunes(15), 0);
        ok(r.decidir(lunes(15), "a", true) == Reglas.TV, "suspender: se puede reanudar antes");
        r.suspender(lunes(15), 3 * Reglas.HORA);
        r.unaMas = 500;
        r.tick(lunes(15) + 3000, 4000, "a", true, false);
        ok(
                r.decidir(lunes(15) + 3000, "a", false) == Reglas.MANUAL,
                "suspender: un programa mas manda");
        nombreEnRed();
        for (int conColor = 0; conColor < 2; conColor++) {
            // 960 x 542: cada bloque de 2 x 2 tiene un color; la mitad inferior es azul.
            java.nio.ByteBuffer bb =
                    java.nio.ByteBuffer.allocate(12 + 4 * conColor + 960 * 542 * 4)
                            .order(java.nio.ByteOrder.LITTLE_ENDIAN);
            bb.putInt(960).putInt(542).putInt(1);
            if (conColor == 1) bb.putInt(0);
            for (int yy = 0; yy < 542; yy++) {
                for (int xx = 0; xx < 960; xx++) {
                    bb.put((byte) (yy < 271 ? 250 : 0)).put((byte) (xx % 2 * 100));
                    bb.put((byte) (yy < 271 ? 0 : 200)).put((byte) 0);
                }
            }
            Cuadro cu = new Cuadro(conColor == 1);
            byte[] bytesPantalla = bb.array();
            boolean antesDelFin = false;
            for (int trozo = 0; trozo < bytesPantalla.length; trozo += 4099) {
                antesDelFin = cu.completo();
                cu.recibir(
                        java.util.Arrays.copyOfRange(
                                bytesPantalla,
                                trozo,
                                Math.min(bytesPantalla.length, trozo + 4099)));
            }
            ok(
                    !antesDelFin
                            && cu.completo()
                            && cu.ancho == 480
                            && cu.alto == 271
                            && cu.puntos[0] == 0xFFFA3200
                            && cu.puntos[480 * 271 - 1] == 0xFF0032C8,
                    "pantalla: reduce la imagen por trozos, cabecera " + (12 + 4 * conColor));
        }
        Cuadro malo = new Cuadro(true);
        malo.recibir("WARNING: esto no es una imagen, es un texto".getBytes());
        ok(!malo.completo(), "pantalla: un mensaje de error no pasa por imagen");
        ok(
                Equipo.esClaro(0, 360, 360, 1080)
                        && !Equipo.esClaro(0, 359, 360, 1080)
                        && !Equipo.esClaro(0, 1080, 360, 1080)
                        && Equipo.esClaro(1, 0, 360, 1080)
                        && !Equipo.esClaro(2, 720, 360, 1080)
                        && Equipo.esClaro(0, 30, 1200, 60)
                        && !Equipo.esClaro(0, 720, 1200, 60),
                "tema segun la hora");
    }

    /** Minutos desde el lunes a las 00:00, hora de Lima. */
    static long en(int dia, int min) {
        return lunes(0) + dia * D + min * Reglas.MIN;
    }

    /** De madrugada no se usa, aunque a las 00:00 se haya renovado el tiempo. */
    static void horarioPermitido() {
        Reglas r = nueva();
        ok(!r.conHorario() && r.finSueno(en(1, 180)) == 0, "horario: sin elegirlo, no bloquea");
        r.horarioInicial();
        r.tv = new int[] {120, 120, 120, 120, 120, 120, 120};
        boolean bien = r.conHorario();
        for (int d = 0; d < 7; d++) {
            for (int m = 0; m < 1440; m += 5) {
                boolean abierto = m >= r.desde[d] && m < r.cierra[d];
                bien &= (r.decidir(en(d, m), "a", false) == Reglas.LIBRE) == abierto;
            }
        }
        ok(bien, "horario: cada minuto de la semana, abierto solo en su rango");
        long t = en(4, 23 * 60);
        ok(
                r.finSueno(t) == en(5, 480) && r.abre(t, Reglas.SUENO, null) == en(5, 480),
                "horario: el viernes de noche promete el sabado a las 8:00");
        r = nueva();
        r.horarioInicial();
        r.tv = new int[] {30, 30, 30, 30, 30, 30, 30};
        r.tick(en(0, 1140), 0, "a", true, false);
        long[] x = correr(r, en(0, 1140), 0, 1799, "a", false);
        x = correr(r, x[0], x[1], 1, "a", false);
        ok(r.usadoTv == 30 * Reglas.MIN, "horario: usa todo su tiempo del lunes");
        r.tick(en(1, 1), x[1] + 4 * H, "a", true, false);
        ok(
                r.usadoTv == 0 && r.decidir(en(1, 1), "a", false) == Reglas.SUENO,
                "horario: a las 00:00 se renueva el tiempo, y el TV sigue cerrado");
        for (int i = 1; i <= 600; i++)
            r.tick(en(1, 1) + i * 1000L, x[1] + 4 * H + i * 1000L, "a", true, false);
        ok(r.usadoTv == 0, "horario: insistir de madrugada no gasta el tiempo del dia");
        ok(
                r.decidir(en(1, 419), "a", false) == Reglas.SUENO
                        && r.decidir(en(1, 420), "a", false) == Reglas.LIBRE,
                "horario: abre a las 7:00 en punto");
        r.decidir(en(1, 60), "a", false);
        r.extra(Reglas.SUENO, "a", 15 * Reglas.MIN, en(1, 60));
        ok(
                r.decidir(en(1, 74), "a", false) == Reglas.LIBRE
                        && r.queda(en(1, 74), "a", false) == Reglas.MIN
                        && r.decidir(en(1, 75), "a", false) == Reglas.SUENO,
                "horario: el tiempo extra de un adulto se cierra solo");
        r = nueva();
        r.desde[2] = 15 * 60;
        r.cierra[2] = 20 * 60;
        ok(
                r.espera(en(2, 13 * 60))
                        && !r.espera(en(2, 11 * 60))
                        && !r.espera(en(2, 21 * 60))
                        && r.manana(en(2, 11 * 60)),
                "horario: de dia y cerrado, ni duermen ni se alistan");
        ok(
                r.finSueno(en(2, 21 * 60)) == en(3, 0) && r.cierraHoy(en(5, 600)) == -1,
                "horario: si el dia siguiente es libre, abre a las 00:00");
        r.desde[4] = 7 * 60;
        ok(
                r.cierraHoy(en(3, 600)) == Reglas.TODO
                        && r.queda(en(3, 1430), "a", false) == 10 * Reglas.MIN
                        && r.finSueno(en(4, 0)) == en(4, 420),
                "horario: un dia hasta las 24:00 avisa si el siguiente abre mas tarde");
        r = nueva();
        r.ponerNoches(new int[] {30, -1, -1, -1}, new int[] {420, 480, 480, 420});
        ok(
                r.desde[0] == 420 && r.cierra[0] == Reglas.TODO && r.desde[4] == 0,
                "horario: dormir pasada la medianoche se convierte en la madrugada de ese dia");
        r = nueva();
        r.desde[0] = 9 * 60;
        r.aplicarPerfil(1);
        ok(
                r.perfil() == 1
                        && r.desde[0] == 9 * 60
                        && r.desde[1] == 7 * 60
                        && r.cierra[4] == 22 * 60,
                "horario: un perfil respeta la hora de abrir ya elegida");
        ok(
                Equipo.hora(Reglas.TODO).equals("24:00") && Equipo.hora(0).equals("00:00"),
                "horario: 24:00");
    }
}
