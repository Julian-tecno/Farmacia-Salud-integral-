package modelo.productos;

/** Forma en que se vende un producto: por pieza suelta o por empaque cerrado. */
public enum Presentacion {
    // Encapsulamiento: guarda la descripción en un campo privado y la ofrece mediante un getter.
    PIEZA("Pieza"),
    EMPAQUE("Empaque");

    private final String descripcion;

    // Constructor del enum que asigna la descripción a cada presentación.
    Presentacion(String descripcion) {
        this.descripcion = descripcion;
    }

    // Devuelve la descripción de la presentación.
    public String getDescripcion() {
        return descripcion;
    }

    // Sobrescritura.
    // Devuelve la descripción como representación textual.
    @Override
    public String toString() {
        return descripcion;
    }
}
