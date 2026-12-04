package modelo.inventario;

/** Tipos de movimiento del historial de inventario (coinciden con la BD). */
public enum TipoMovimiento {
    ENTRADA,   // compra o reposición de mercancía
    SALIDA,    // venta
    AJUSTE;    // baja de producto, merma, corrección

    // Convierte el texto normalizado en un tipo de movimiento.
    public static TipoMovimiento desdeTexto(String texto) {
        return valueOf(texto.trim().toUpperCase());
    }
}
