package modelo.ventas;

import config.ConfiguracionFarmacia;
import java.time.format.DateTimeFormatter;
import modelo.pagos.MetodoPago;
import modelo.productos.Presentacion;
import util.Dinero;

/** Genera el comprobante como texto plano de ancho fijo (como una impresora de tickets). */
public class FormateadorTicketTexto implements FormateadorTicket {
    // Implementa la interfaz FormateadorTicket.
    // Encapsulamiento: oculta constantes de formato que solo se usan internamente para construir el ticket.

    private static final int ANCHO = 40;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Sobrescritura.
    // Genera el ticket de la venta como texto de ancho fijo.
    @Override
    public String formatear(Venta venta) {
        // Objeto StringBuilder que construye el texto del ticket.
        StringBuilder sb = new StringBuilder();
        sb.append(centrar(ConfiguracionFarmacia.NOMBRE_FARMACIA)).append('\n');
        sb.append(centrar("COMPROBANTE DE VENTA")).append('\n');
        sb.append(linea());
        sb.append(String.format("Folio: %06d%n", venta.getFolio()));
        if (venta.getFechaHora() != null) {
            sb.append("Fecha: ").append(venta.getFechaHora().format(FORMATO_FECHA)).append('\n');
        }
        sb.append(linea());
        sb.append(String.format("%-20s %4s %13s%n", "Producto", "Cant", "Importe"));
        for (DetalleVenta d : venta.getDetalles()) {
            sb.append(String.format("%-20.20s %4d %13s%n", d.getProducto().getNombre(), d.getCantidad(),
                    Dinero.formatear(d.getSubtotal())));
            if (d.getPresentacion() == Presentacion.EMPAQUE) {
                sb.append("  Empaque de ")
                  .append(d.getProducto().obtenerUnidadesPorPresentacion(Presentacion.EMPAQUE)).append(" pzas\n");
            }
            if (d.getReceta() != null) {
                sb.append("  Receta: ").append(d.getReceta().getFolioReceta())
                  .append(" Céd. ").append(d.getReceta().getCedulaProfesional()).append('\n');
            }
        }
        sb.append(linea());
        sb.append(renglonTotal("Subtotal:", venta.getSubtotal()));
        sb.append(renglonTotal("IVA:", venta.getImpuestos()));
        sb.append(renglonTotal("TOTAL:", venta.getTotal()));
        sb.append(linea());

        MetodoPago pago = venta.getPago();
        if (pago != null) {
            // (Polimorfismo)
            sb.append("Pago: ").append(pago.getDescripcion()).append('\n');
            // (Polimorfismo)
            sb.append(renglonTotal("Recibido:", pago.getMontoRecibido()));
            // (Polimorfismo)
            sb.append(renglonTotal("Cambio:", pago.getCambio()));
        }
        sb.append('\n').append(centrar("¡Gracias por su compra!")).append('\n');
        return sb.toString();
    }

    // Devuelve una línea separadora del ancho del ticket.
    private String linea() {
        return "-".repeat(ANCHO) + "\n";
    }

    // Formatea una etiqueta y un importe en un renglón.
    private String renglonTotal(String etiqueta, double valor) {
        return String.format("%-25s %14s%n", etiqueta, Dinero.formatear(valor));
    }

    // Añade espacios iniciales para centrar el texto en el ticket.
    private String centrar(String texto) {
        int espacios = Math.max(0, (ANCHO - texto.length()) / 2);
        return " ".repeat(espacios) + texto;
    }
}
