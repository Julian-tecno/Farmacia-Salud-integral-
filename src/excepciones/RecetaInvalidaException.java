package excepciones;

/** Indica que los datos de una receta no cumplen los requisitos de validación. */
public class RecetaInvalidaException extends FarmaciaException {
    // Hija de FarmaciaException: hereda su manejo común y distingue datos de receta inválidos.
    private static final long serialVersionUID = 1L;

    // Constructor que crea la excepción con el motivo de la receta inválida.
    public RecetaInvalidaException(String message) {
        super(message);
    }

    // Constructor que crea la excepción y conserva la causa original del error.
    public RecetaInvalidaException(String message, Throwable cause) {
        super(message, cause);
    }
}
