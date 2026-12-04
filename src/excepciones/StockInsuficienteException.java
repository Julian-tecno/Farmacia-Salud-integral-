package excepciones;

/** Indica que no hay existencias suficientes para realizar una operación. */
public class StockInsuficienteException extends FarmaciaException {
    // Hija de FarmaciaException: hereda su manejo común y representa operaciones sin stock suficiente.
    private static final long serialVersionUID = 1L;

    // Constructor que crea la excepción con el detalle de existencias insuficientes.
    public StockInsuficienteException(String message) {
        super(message);
    }

    // Constructor que crea la excepción y conserva la causa original del error.
    public StockInsuficienteException(String message, Throwable cause) {
        super(message, cause);
    }
}
