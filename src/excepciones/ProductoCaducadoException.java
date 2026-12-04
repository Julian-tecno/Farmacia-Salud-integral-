package excepciones;

/** Indica que un medicamento caducado no puede venderse. */
public class ProductoCaducadoException extends FarmaciaException {
    // Hija de FarmaciaException: hereda el manejo común y representa operaciones con productos caducados.
    private static final long serialVersionUID = 1L;

    // Constructor que crea la excepción del producto caducado con su motivo.
    public ProductoCaducadoException(String message) {
        super(message);
    }

    // Constructor que crea la excepción y conserva la causa original del error.
    public ProductoCaducadoException(String message, Throwable cause) {
        super(message, cause);
    }
}
