package modelo.productos;

/**
 * Categorías de producto. Un enum es una lista CERRADA de valores:
 * no se pueden crear categorías nuevas por error.
 *
 * El "codigoBD" es lo que se guarda en la columna producto.tipo
 * y la "descripcion" es lo que ve el usuario en pantalla.
 */
public enum TipoProducto {
    // Encapsulamiento: mantiene privados el código y la descripción, accesibles mediante getters.
    LIBRE("LIBRE", "Venta Libre"),
    CONTROLADO("CONTROLADO", "Controlados / Antibióticos"),
    CURACION("CURACION", "Curación e Higiene");

    private final String codigoBD;
    private final String descripcion;

    // Constructor del enum que asigna el código persistido y la descripción visible.
    TipoProducto(String codigoBD, String descripcion) {
        this.codigoBD = codigoBD;
        this.descripcion = descripcion;
    }

    // Devuelve el código de la categoría para la base de datos.
    public String getCodigoBD() {
        return codigoBD;
    }

    // Devuelve la descripción de la categoría.
    public String getDescripcion() {
        return descripcion;
    }

    /** Convierte el texto guardado en la BD de regreso al enum. */
    public static TipoProducto desdeCodigoBD(String codigo) {
        for (TipoProducto t : values()) {
            if (t.codigoBD.equalsIgnoreCase(codigo)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Tipo de producto desconocido: " + codigo);
    }

    /** Busca por el texto que se muestra en pantalla (combos y botones). */
    public static TipoProducto desdeDescripcion(String descripcion) {
        for (TipoProducto t : values()) {
            if (t.descripcion.equals(descripcion)) {
                return t;
            }
        }
        return null;
    }

    // Sobrescritura.
    // Devuelve la descripción como representación textual.
    @Override
    public String toString() {
        return descripcion;
    }
}
