package modelo.pagos;

import excepciones.PagoInvalidoException;
import util.Dinero;

/** Pago en efectivo: el cliente entrega dinero y se le da cambio. */
public class PagoEfectivo extends MetodoPago {
    // Hija de MetodoPago: hereda procesar(total) y el estado común; valida el monto y calcula el cambio.
    // Encapsulamiento: conserva privado el monto recibido y lo modifica mediante un setter validado.

    private double montoRecibido;

    // Constructor que inicializa el pago en efectivo con el monto recibido y lo valida.
    public PagoEfectivo(double montoRecibido) {
        setMontoRecibido(montoRecibido);
    }

    // Valida y redondea el monto recibido.
    public final void setMontoRecibido(double montoRecibido) {
        if (montoRecibido <= 0) {
            throw new PagoInvalidoException("El monto recibido debe ser mayor a cero.");
        }
        this.montoRecibido = Dinero.redondear(montoRecibido);
    }

    // Sobrescritura.
    // Verifica que el monto recibido cubra el total.
    // (Polimorfismo)
    @Override
    protected void validar(double total) {
        if (montoRecibido < total) {
            throw new PagoInvalidoException("Monto insuficiente: faltan "
                    + Dinero.formatear(total - montoRecibido) + ".");
        }
    }

    // Sobrescritura.
    // Devuelve el monto recibido en efectivo.
    // (Polimorfismo)
    @Override
    public double getMontoRecibido() {
        return montoRecibido;
    }

    // Sobrescritura.
    // Calcula el cambio si el pago fue procesado.
    // (Polimorfismo)
    @Override
    public double getCambio() {
        return isProcesado() ? Dinero.redondear(montoRecibido - getTotalCobrado()) : 0.0;
    }

    // Sobrescritura.
    // Devuelve el código de pago en efectivo para la base de datos.
    // (Polimorfismo)
    @Override
    public String getCodigoBD() {
        return "EFECTIVO";
    }

    // Sobrescritura.
    // Devuelve la descripción del pago en efectivo.
    // (Polimorfismo)
    @Override
    public String getDescripcion() {
        return "Efectivo";
    }
}
