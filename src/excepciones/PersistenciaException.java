package excepciones;

/** Representa un error al guardar o recuperar información persistente. */
public class PersistenciaException extends FarmaciaException {
    // Hija de FarmaciaException: hereda su manejo no verificado y especializa los errores de almacenamiento.
    private static final long serialVersionUID = 1L;

    // Constructor que crea la excepción con el mensaje del fallo de persistencia.
    public PersistenciaException(String message) {
        super(message);
    }

    // Constructor que crea la excepción de persistencia y conserva la causa original.
    public PersistenciaException(String message, Throwable cause) {
        super(message, cause);
    }
}
