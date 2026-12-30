// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;

/** Rutas del control web que exigen sesión. Sin dependencias de Android. */
final class Mandos {
    /** De dónde salen las imágenes; null si no existe. */
    interface Imagenes {
        byte[] captura(String id) throws IOException;

        byte[] icono(String app) throws IOException;

        /** La pantalla de ahora. */
        Web.Respuesta pantalla() throws InterruptedException;

        /** Reinicia el TV. Espera la conexión, así que nunca desde el hilo principal. */
        Web.Respuesta reiniciar();

        /** Deja el TV en espera, como el botón de apagado del control. También espera. */
        Web.Respuesta apagar();

        /** Prende la pantalla de un TV en espera. También espera. */
        Web.Respuesta encender();

        /** Un botón del control remoto; ver {@link Teclas}. También espera. */
        Web.Respuesta tecla(int k) throws Exception;
    }

    private Mandos() {}

    static Web.Respuesta atender(
            boolean escribe,
            String ruta,
            String consulta,
            String cuerpo,
            Ordenes o,
            Historial h,
            Reglas r,
            Imagenes i)
            throws Exception {
        if (escribe) {
            if (ruta.equals("reiniciar")) return i.reiniciar();
            if (ruta.equals("apagar")) return i.apagar();
            if (ruta.equals("encender")) return i.encender();
            if (ruta.equals("tecla")) return tecla(cuerpo, i);
            if (!ruta.equals("orden")
                    && !ruta.equals("importar")
                    && !ruta.equals("importar-configuracion")) return null;
            try {
                if (ruta.equals("importar")) {
                    return Web.Respuesta.json(200, o.importar(cuerpo, h, r.dia, r.zona).toString());
                }
                if (ruta.equals("importar-configuracion")) {
                    return Web.Respuesta.json(200, o.config.importar(cuerpo).toString());
                }
                o.aplicar(cuerpo);
                return Web.Respuesta.json(200, "{}");
            } catch (Ordenes.Mal e) {
                return Web.Respuesta.error(400, e.getMessage());
            } catch (ArchivoConfig.Error e) {
                return Web.Respuesta.json(400, e.json().toString());
            }
        }
        if (ruta.equals("estado")) return Web.Respuesta.json(200, o.estado().toString());
        if (ruta.equals("ajustes")) return Web.Respuesta.json(200, o.ajustes().toString());
        if (ruta.equals("registro")) return Web.Respuesta.json(200, Ordenes.registro().toString());
        if (ruta.equals("ayuda")) {
            String k = Web.Peticion.parametro(consulta, "idioma");
            if (!k.matches("es|en|pt")) return Web.Respuesta.error(400, "valor");
            return Web.Respuesta.json(200, o.ayuda(k).toString());
        }
        if (ruta.equals("historial")) {
            String d = Web.Peticion.parametro(consulta, "dia");
            if (!d.matches("-?\\d{1,7}")) return Web.Respuesta.error(400, "valor");
            return Web.Respuesta.json(200, o.dia(h, Long.parseLong(d), quien(consulta)).toString());
        }
        if (ruta.equals("calendario")) {
            return Web.Respuesta.json(200, o.calendario(h, r.dia, r.zona).toString());
        }
        if (ruta.equals("estadisticas")) {
            String d = Web.Peticion.parametro(consulta, "dias");
            // Cuántos días antes de hoy termina, para comparar con el periodo anterior.
            String a = Web.Peticion.parametro(consulta, "antes");
            if (!d.matches("[1-9]\\d{0,2}") || !a.matches("\\d{0,3}")) {
                return Web.Respuesta.error(400, "valor");
            }
            long fin = r.dia - (a.length() == 0 ? 0 : Integer.parseInt(a));
            return Web.Respuesta.json(
                    200,
                    o.estadisticas(h, fin, Integer.parseInt(d), r.zona, quien(consulta))
                            .toString());
        }
        if (ruta.equals("exportar")) {
            Web.Respuesta x = Web.Respuesta.json(200, o.exportar(h, r.dia, r.zona).toString());
            x.archivo = "historial-" + o.archivo() + ".json";
            return x;
        }
        if (ruta.equals("exportar-configuracion")) {
            Web.Respuesta x = Web.Respuesta.json(200, o.config.exportar());
            x.archivo = "configuracion-" + o.archivo() + ".json";
            return x;
        }
        if (ruta.equals("vivo")) return i.pantalla();
        if (ruta.equals("captura")) {
            String id = Web.Peticion.parametro(consulta, "id");
            // Solo cifras: así nadie puede pedir otro archivo de la app.
            return id.matches("\\d{1,12}") ? guardable(imagen(i.captura(id))) : null;
        }
        if (ruta.equals("icono")) {
            String p = Web.Peticion.parametro(consulta, "app");
            return p.matches("[A-Za-z0-9_.]{1,150}") ? guardable(imagen(i.icono(p))) : null;
        }
        return null;
    }

    /**
     * De quién se pide el historial; null, de todos. Viene codificado: un id puede llevar tildes.
     */
    private static String quien(String consulta) {
        try {
            String q = URLDecoder.decode(Web.Peticion.parametro(consulta, "quien"), "UTF-8");
            return q.isEmpty() ? null : q;
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static Web.Respuesta tecla(String cuerpo, Imagenes i) throws Exception {
        int k = 0;
        try {
            Object x = new JSONObject(cuerpo).opt("tecla");
            if (x instanceof String) k = Teclas.codigo((String) x);
        } catch (JSONException e) {
            /* cae en el mismo error que un botón que no existe */
        }
        return k == 0 ? Web.Respuesta.error(400, "valor") : i.tecla(k);
    }

    /** El tipo se lee de los primeros bytes, no del nombre del archivo. */
    static Web.Respuesta imagen(byte[] b) {
        if (b == null || b.length < 12) return null;
        String tipo = b[0] == 'R' && b[8] == 'W' ? "webp" : b[0] == (byte) 0x89 ? "png" : "jpeg";
        return new Web.Respuesta(200, "image/" + tipo, b);
    }

    private static Web.Respuesta guardable(Web.Respuesta r) {
        if (r != null) r.guardable = true;
        return r;
    }
}
