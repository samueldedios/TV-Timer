package io.github.samueldedios.tvtimer;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.function.Consumer;

import javax.imageio.ImageIO;

/**
 * Reproduce los .lottie con Lottie.java, comprueba que los bucles empalmen y, si se pide, guarda
 * los cuadros. Uso: Previa res/raw [salida fuente.ttf]
 */
public class Previa {
    static final String[] N = {
        "pelota",
        "libro",
        "baile",
        "pintar",
        "bicicleta",
        "patines",
        "dormir",
        "levantar",
        "desayuno",
        "dientes",
        "colegio",
        "candado",
        "reloj",
        "saluda_gato",
        "saluda_osita",
        "mira_gato",
        "mira_osita",
        "feliz_gato",
        "feliz_osita",
        "intro"
    };

    static BufferedImage cuadro(int w, int h, Consumer<android.graphics.Canvas> f) {
        BufferedImage b = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = b.createGraphics();
        f.accept(new android.graphics.Canvas(g));
        g.dispose();
        return b;
    }

    /** Diferencia media por canal entre dos imágenes. */
    static double dif(BufferedImage a, BufferedImage b) {
        long s = 0;
        int n = a.getWidth() * a.getHeight();
        for (int i = 0; i < n; i++) {
            int x = a.getRGB(i % a.getWidth(), i / a.getWidth()),
                    y = b.getRGB(i % a.getWidth(), i / a.getWidth());
            int ax = x >>> 24, ay = y >>> 24;
            for (int c = 0; c < 24; c += 8)
                s += Math.abs((x >> c & 255) * ax - (y >> c & 255) * ay) / 255;
            s += Math.abs(ax - ay);
        }
        return s / 4.0 / n;
    }

    public static void main(String[] a) throws Exception {
        Dibujo d = new Dibujo();
        final boolean cl = a.length > 3;
        Dibujo.claro = cl;
        if (a.length > 2)
            android.graphics.Canvas.fuente = Font.createFont(Font.TRUETYPE_FONT, new File(a[2]));
        for (String n : N) {
            Lottie l;
            try (InputStream i = new FileInputStream(a[0] + "/" + n + ".lottie")) {
                l = Lottie.abrir(i);
            }
            int w = (int) l.ancho, h = (int) l.alto;
            if (l.duracion() != Dibujo.BUCLE) throw new AssertionError(n + ": duración");
            Lottie.claro = cl && !n.equals("dormir") && !n.equals("reloj");
            Lottie.marca = n.equals("intro") ? Colores.entrada(0, cl) : null;
            // Salvo en las que se ven una vez, el último cuadro debe parecerse al primero tanto
            // como dos cuadros seguidos
            // cualesquiera.
            double corte =
                    dif(
                            cuadro(w, h, c -> l.dibujar(c, 1, 4767)),
                            cuadro(w, h, c -> l.dibujar(c, 1, 0)));
            if (corte > 3 && !n.equals("intro") && !n.startsWith("feliz"))
                throw new AssertionError(n + ": el bucle salta " + corte);
            if (a.length > 1)
                for (int i = 0; i < 144; i++) {
                    final long t = Math.round(i * 1000 / 30.0);
                    ImageIO.write(
                            cuadro(w, h, c -> l.dibujar(c, 1, t)),
                            "png",
                            new File(a[1], String.format("%s_%03d.png", n, i)));
                }
        }
        // La entrada usa el tema y el color de cada TV, y no queda ninguno de los otros.
        try (InputStream i = new FileInputStream(a[0] + "/intro.lottie")) {
            Lottie l = Lottie.abrir(i);
            for (int q = 0; q < 8; q++) {
                int[] m = Colores.entrada(q / 2, q % 2 == 1);
                Lottie.claro = q % 2 == 1;
                Lottie.marca = m;
                BufferedImage b = cuadro(480, 270, c -> l.dibujar(c, 1, 3400));
                String nombre = "intro_" + Colores.NOMBRES[q / 2] + (q % 2 == 1 ? "_claro" : "");
                if (a.length > 1) ImageIO.write(b, "png", new File(a[1], nombre + ".png"));
                java.util.Set<Integer> hay = new java.util.HashSet<>();
                for (int y = 0; y < 270; y++) for (int x = 0; x < 480; x++) hay.add(b.getRGB(x, y));
                for (int k : new int[] {0, 3, 4})
                    if (!hay.contains(m[k])) throw new AssertionError(nombre + ": falta un color");
                for (int o = 0; o < 4; o++)
                    if (Colores.coral(o) != Colores.coral(q / 2))
                        for (int k : new int[] {0, 3, 4})
                            for (int t = 0; t < 2; t++)
                                if (hay.contains(Colores.entrada(o, t == 1)[k]))
                                    throw new AssertionError(nombre + ": mezcla estilos");
            }
            Lottie.marca = null;
            Lottie.claro = false;
        }
        System.out.println(
                "animaciones: " + N.length + " archivos dotLottie válidos, con bucle continuo");
        if (a.length > 1)
            for (int i = 0; i < 144; i++) {
                final long t = Math.round(i * 1000 / 30.0), q = 4800 - t;
                ImageIO.write(
                        cuadro(386, 22, c -> d.barra(c, 386, 22, .7f, t)),
                        "png",
                        new File(a[1], String.format("b_%03d.png", i)));
                if (i == 0)
                    for (int h : new int[] {109, 147})
                        ImageIO.write(
                                cuadro(400, h, c -> d.globo(c, 400, h, 1)),
                                "png",
                                new File(a[1], "globo" + h + ".png"));
                ImageIO.write(
                        cuadro(200, 200, c -> d.segundos(c, 200, q, 10000, "" + (q + 999) / 1000)),
                        "png",
                        new File(a[1], String.format("s_%03d.png", i)));
                ImageIO.write(
                        cuadro(36, 36, c -> d.contador(c, 36, 60000 - t, 60000)),
                        "png",
                        new File(a[1], String.format("c_%03d.png", i)));
            }
    }
}
