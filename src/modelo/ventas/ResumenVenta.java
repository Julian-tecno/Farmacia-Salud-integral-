package modelo.ventas;

import java.time.LocalDateTime;

/**
 * Versión "ligera" de una venta ya guardada, con solo los datos que se
 * muestran en la pestaña de Corte de Caja. Se llena desde la base de datos.
 */
public class ResumenVenta {
    // Encapsulamiento: protege los datos del resumen, que solo pueden consultarse mediante getters.

    private final long folio;
    private final LocalDateTime fechaHora;
    private final String metodoPago;   // "EFECTIVO" o "TARJETA"
    private final double subtotal;
    private final double impuestos;
    private final double total;

    // Constructor que guarda los datos de venta mostrados en consultas y cortes.
    public ResumenVenta(long folio, LocalDateTime fechaHora, String metodoPago,
                        double subtotal, double impuestos, double total) {
        this.folio = folio;
        this.fechaHora = fechaHora;
        this.metodoPago = metodoPago;
        this.subtotal = subtotal;
        this.impuestos = impuestos;
        this.total = total;
    }

    // Devuelve el folio de la venta.
    public long getFolio() {
        return folio;
    }

    // Devuelve la fecha y hora de la venta.
    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    // Devuelve el código del método de pago.
    public String getMetodoPago() {
        return metodoPago;
    }

    // Indica si el método de pago es efectivo.
    public boolean esEfectivo() {
        return "EFECTIVO".equals(metodoPago);
    }

    // Devuelve el subtotal de la venta.
    public double getSubtotal() {
        return subtotal;
    }

    // Devuelve los impuestos de la venta.
    public double getImpuestos() {
        return impuestos;
    }

    // Devuelve el total de la venta.
    public double getTotal() {
        return total;
    }
}
