package excepciones;

/** Indica que no existe un producto con el código solicitado. */
public class ProductoNoEncontradoException extends FarmaciaException {
    // Hija de FarmaciaException: hereda su manejo común y representa búsquedas de productos sin resultado.
    private static final long serialVersionUID = 1L;

    // Constructor que crea la excepción con el detalle de la búsqueda fallida.
    public ProductoNoEncontradoException(String message) {
        super(message);
    }

    // Constructor que crea la excepción y conserva la causa original de la búsqueda.
    public ProductoNoEncontradoException(String message, Throwable cause) {
        super(message, cause);
    }
}
