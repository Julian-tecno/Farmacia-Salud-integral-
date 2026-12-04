package modelo.pagos;

import excepciones.PagoInvalidoException;
import util.Dinero;

/**
 * CLASE ABSTRACTA para las formas de pago (segunda jerarquía del sistema).
 *
 * La venta solo conoce "un MetodoPago" y llama a procesar(total);
 * cada hija (efectivo o tarjeta) valida a su manera. Agregar un pago nuevo
 * (por ejemplo, transferencia) no obliga a cambiar la clase Venta.
 */
public abstract class MetodoPago {
    // Clase abstracta.
    // Padre de PagoEfectivo y PagoTarjeta: comparte totalCobrado, procesado y procesar(total).
    // Encapsulamiento: protege el estado del pago y permite cambiarlo mediante el proceso validado.

    private double totalCobrado;
    private boolean procesado;

    /**
     * Valida el pago contra el total de la venta.
     * Usa el patrón "método plantilla": la parte común está aquí y la
     * validación específica la hace cada hija en validar().
     */
    public final void procesar(double total) {
        if (total <= 0) {
            throw new PagoInvalidoException("No se puede cobrar una venta con total cero.");
        }
        double totalRedondeado = Dinero.redondear(total);
        // (Polimorfismo)
        validar(totalRedondeado);
        this.totalCobrado = totalRedondeado;
        this.procesado = true;
    }

    // (Polimorfismo)
    /** Cada forma de pago revisa sus propias reglas. */
    protected abstract void validar(double total);

    // (Polimorfismo)
    /** Texto que se guarda en la columna venta.metodo_pago ("EFECTIVO" o "TARJETA"). */
    public abstract String getCodigoBD();

    // (Polimorfismo)
    /** Texto para el ticket, por ejemplo "Tarjeta ****1234". */
    public abstract String getDescripcion();

    // Devuelve el monto recibido para el pago.
    // (Polimorfismo)
    public abstract double getMontoRecibido();

    // Devuelve cero como cambio por defecto.
    // (Polimorfismo)
    public double getCambio() {
        return 0.0;
    }

    // Devuelve el total cobrado.
    public double getTotalCobrado() {
        return totalCobrado;
    }

    // Indica si el pago fue procesado.
    public boolean isProcesado() {
        return procesado;
    }
}
