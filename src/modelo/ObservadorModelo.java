package modelo;

/**
 * Patrón observador: recibe notificaciones cuando cambia el modelo.
 *
 * Cualquier clase que quiera enterarse de cambios en el modelo implementa
 * esta interfaz. El modelo NO sabe que del otro lado hay una pantalla de
 * JavaFX: solo conoce esta interfaz. Eso es lo que lo mantiene desacoplado.
 */
public interface ObservadorModelo {
    // Interfaz/contrato: ObservadorModelo.

    // Recibe la notificación de un evento del modelo.
    void modeloActualizado(EventoModelo evento);
}
