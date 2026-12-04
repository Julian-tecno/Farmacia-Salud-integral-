package util;

import java.util.Locale;

/**
 * Utilidades para manejar dinero. Son métodos estáticos porque no necesitan
 * guardar ningún estado: reciben un número y regresan un resultado.
 */
public final class Dinero {

    // Constructor privado que impide instancias; las operaciones se realizan con métodos estáticos.
    private Dinero() {
    }

    /** Redondea a 2 decimales (centavos). */
    public static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    /** Da formato "$1234.50". */
    public static String formatear(double valor) {
        return String.format(Locale.US, "$%.2f", valor);
    }

    /**
     * Convierte el texto que escribió el usuario en número.
     * Acepta "$1,250.50", "1250.5", etc. Lanza NumberFormatException si no es número.
     */
    public static double leer(String texto) {
        if (texto == null) {
            throw new NumberFormatException("Texto vacío");
        }
        String limpio = texto.replace("$", "").replace(",", "").trim();
        return Double.parseDouble(limpio);
    }
}
