package modelo.ventas;

/**
 * INTERFAZ para dar formato a un ticket. Hoy existe la versión de texto;
 * mañana podría existir una en PDF o HTML sin tocar el resto del sistema.
 */
public interface FormateadorTicket {
    // Interfaz/contrato: FormateadorTicket.

    // Genera una representación del ticket de la venta.
    String formatear(Venta venta);
}
