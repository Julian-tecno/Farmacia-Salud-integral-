package controlador;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.text.Font;

/** Muestra el comprobante de venta ya formateado. */
public class DialogoTicketController {
    // Encapsulamiento: el texto y botón del diálogo son privados y solo los gestiona este controlador.

    @FXML private TextArea txtContenidoTicket;
    @FXML private Button btnCerrarTicket;

    // Configura la fuente del comprobante y la acción para cerrar el diálogo.
    @FXML
    private void initialize() {
        txtContenidoTicket.setFont(Font.font("Monospaced", 12));   // ancho fijo, como impresora
        btnCerrarTicket.setOnAction(e -> Vistas.cerrar(btnCerrarTicket));
    }

    // Coloca el texto del comprobante en el área del ticket.
    public void setContenido(String texto) {
        txtContenidoTicket.setText(texto);
    }
}
