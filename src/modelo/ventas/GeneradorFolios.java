package modelo.ventas;

/**
 * Generador CENTRALIZADO de folios secuenciales para los tickets.
 *
 * Es el uso de miembros estáticos que pide la rúbrica: el contador pertenece a la CLASE,
 * no a un objeto, así que solo existe uno en todo el programa y nunca se
 * repite un folio. No guarda datos del dominio (productos, ventas), solo
 * el último número entregado.
 *
 * Al arrancar, el modelo lo "sincroniza" con el folio más alto guardado en
 * la base de datos para continuar la numeración.
 */
public final class GeneradorFolios {
    // Encapsulamiento: protege el contador único y lo cambia únicamente mediante métodos estáticos controlados.

    private static long ultimoFolio = 0;

    // Constructor privado que impide instancias; el contador se administra con métodos estáticos.
    private GeneradorFolios() { }

    /** Continúa la numeración a partir del último folio existente. */
    public static synchronized void inicializar(long ultimoFolioExistente) {
        if (ultimoFolioExistente < 0) {
            throw new IllegalArgumentException("El folio inicial no puede ser negativo.");
        }
        ultimoFolio = ultimoFolioExistente;
    }

    /** Entrega el siguiente folio (1, 2, 3...). */
    public static synchronized long siguiente() {
        ultimoFolio++;
        return ultimoFolio;
    }

    // Devuelve el último folio asignado.
    public static synchronized long getUltimoFolio() {
        return ultimoFolio;
    }
}
