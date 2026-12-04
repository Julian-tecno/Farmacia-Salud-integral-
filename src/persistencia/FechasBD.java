package persistencia;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * SQLite no tiene tipo DATE: las fechas se guardan como TEXTO en formato ISO
 * ("2026-12-01T19:30:00"), que además se ordena bien alfabéticamente.
 * Esta clase centraliza la conversión para no repetirla en cada repositorio.
 */
final class FechasBD {
    // Encapsulamiento: oculta el formato interno y centraliza su uso en los métodos de conversión.

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    // Constructor privado que impide instancias; las conversiones son métodos estáticos.
    private FechasBD() {
    }

    // Convierte una fecha y hora al formato de texto usado en la base de datos.
    static String aTexto(LocalDateTime fechaHora) {
        return fechaHora.format(FORMATO);
    }

    // Convierte una fecha a texto en formato ISO.
    static String aTexto(LocalDate fecha) {
        return fecha.toString();   // yyyy-MM-dd
    }

    // Interpreta una fecha y hora de la base de datos; una fecha sola empieza a medianoche.
    static LocalDateTime aFechaHora(String texto) {
        if (texto == null) {
            return null;
        }
        String t = texto.trim().replace(' ', 'T');
        return t.length() == 10 ? LocalDate.parse(t).atStartOfDay() : LocalDateTime.parse(t.substring(0, 19));
    }

    // Extrae la fecha de un texto de la base de datos o devuelve null si está vacío.
    static LocalDate aFecha(String texto) {
        return (texto == null || texto.isBlank()) ? null : LocalDate.parse(texto.trim().substring(0, 10));
    }
}
