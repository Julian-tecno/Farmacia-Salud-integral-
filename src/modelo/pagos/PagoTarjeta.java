package modelo.pagos;

import excepciones.PagoInvalidoException;

/** Pago con tarjeta: se registran los últimos 4 dígitos y la autorización de la terminal. */
public class PagoTarjeta extends MetodoPago {
    // Hija de MetodoPago: hereda procesar(total) y el estado común; agrega validación y datos de tarjeta.
    // Encapsulamiento: mantiene privados los datos de tarjeta y controla sus cambios con setters.

    private String ultimos4;
    private String autorizacion;

    // Constructor que inicializa el pago con tarjeta y valida dígitos y autorización.
    public PagoTarjeta(String ultimos4, String autorizacion) {
        setUltimos4(ultimos4);
        setAutorizacion(autorizacion);
    }

    // Devuelve los últimos cuatro dígitos de la tarjeta.
    public String getUltimos4() {
        return ultimos4;
    }

    // Valida y guarda los últimos cuatro dígitos de la tarjeta.
    public final void setUltimos4(String ultimos4) {
        if (ultimos4 == null || !ultimos4.trim().matches("\\d{4}")) {
            throw new PagoInvalidoException("Escribe exactamente los últimos 4 dígitos de la tarjeta.");
        }
        this.ultimos4 = ultimos4.trim();
    }

    // Devuelve la autorización del pago.
    public String getAutorizacion() {
        return autorizacion;
    }

    // Valida y guarda la autorización del pago.
    public final void setAutorizacion(String autorizacion) {
        if (autorizacion == null || autorizacion.trim().isEmpty()) {
            throw new PagoInvalidoException("El número de autorización es obligatorio.");
        }
        this.autorizacion = autorizacion.trim();
    }

    // Sobrescritura.
    // (Polimorfismo)
    /** Con tarjeta se cobra exacto, así que no hay nada extra que validar. */
    @Override
    protected void validar(double total) {
    }

    // Sobrescritura.
    // Devuelve el total cobrado como monto recibido.
    // (Polimorfismo)
    @Override
    public double getMontoRecibido() {
        return getTotalCobrado();
    }

    // Sobrescritura.
    // Devuelve el código de pago con tarjeta para la base de datos.
    // (Polimorfismo)
    @Override
    public String getCodigoBD() {
        return "TARJETA";
    }

    // Sobrescritura.
    // Devuelve la descripción con los últimos dígitos y la autorización.
    // (Polimorfismo)
    @Override
    public String getDescripcion() {
        return "Tarjeta ****" + ultimos4 + " Aut. " + autorizacion;
    }
}
