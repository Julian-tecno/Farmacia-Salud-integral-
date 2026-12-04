package excepciones;

/** Indica que un pago no es válido para completar una venta. */
public class PagoInvalidoException extends FarmaciaException {
    // Hija de FarmaciaException: hereda su manejo común y distingue los errores que impiden completar un pago.
    private static final long serialVersionUID = 1L;

    // Constructor que crea la excepción con el motivo del pago no válido.
    public PagoInvalidoException(String message) {
        super(message);
    }

    // Constructor que crea la excepción y conserva la causa original del error.
    public PagoInvalidoException(String message, Throwable cause) {
        super(message, cause);
    }
}
