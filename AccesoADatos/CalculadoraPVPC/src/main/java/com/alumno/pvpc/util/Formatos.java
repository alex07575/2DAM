package com.alumno.pvpc.util;

import java.util.Locale;

/**
 * Métodos de formato para mostrar importes en español.
 */
public final class Formatos {

    public static final Locale ES = Locale.forLanguageTag("es-ES");

    private Formatos() {
    }

    public static String dinero(double valor) {
        return String.format(ES, "%.2f", valor);
    }

    public static String precioKwh(double valor) {
        return String.format(ES, "%.5f", valor);
    }

    public static String porcentaje(double valor) {
        return String.format(ES, "%.2f", valor);
    }

    public static String valorDefecto(double valor) {
        return String.format(ES, "%.4f", valor);
    }

    public static String kwh(double valor) {
        return String.format(ES, "%.2f", valor);
    }
}
