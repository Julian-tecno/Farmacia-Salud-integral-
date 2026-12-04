package excepciones;

/** Indica que un dato recibido no cumple el formato o las reglas esperadas. */
public class DatoInvalidoException extends FarmaciaException {
    // Hija de FarmaciaException: hereda su manejo no verificado y representa datos que incumplen las reglas.
    private static final long serialVersionUID = 1L;

    // Constructor que crea la excepción con un mensaje sobre el dato no válido.
    public DatoInvalidoException(String message) {
        super(message);
    }

    // Constructor que guarda el mensaje y conserva la causa original del error.
    public DatoInvalidoException(String message, Throwable cause) {
        super(message, cause);
    }
    
}
