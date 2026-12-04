package excepciones;

/**
 * Excepción BASE de todas las reglas de negocio de la farmacia.
 *
 * Hereda de RuntimeException (excepción "no verificada"): no obliga a poner
 * try-catch en cada llamada, pero los controladores SÍ la atrapan para
 * mostrar el mensaje al usuario sin que el programa se cierre.
 *
 * Tener una clase base permite atrapar TODAS las de negocio con un solo
 * catch (FarmaciaException e) y, si se necesita, una específica antes.
 */
public class FarmaciaException extends RuntimeException {
    // FarmaciaException hereda de RuntimeException: conserva el manejo no verificado y sirve de padre a las excepciones específicas.
    // Sus hijas directas son DatoInvalidoException, PagoInvalidoException, PersistenciaException,
    // ProductoCaducadoException, ProductoNoEncontradoException, RecetaInvalidaException y StockInsuficienteException.
    private static final long serialVersionUID = 1L;

    // Constructor de la excepción base del negocio; guarda un mensaje descriptivo.
    public FarmaciaException(String message) {
        super(message);
    }

    // Constructor que guarda el mensaje y la causa original del error.
    public FarmaciaException(String message, Throwable cause) {
        super(message, cause);
    }
}
