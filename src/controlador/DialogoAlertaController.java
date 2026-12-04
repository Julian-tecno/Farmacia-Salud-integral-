package controlador;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/** Controlador de la ventana de aviso/confirmación con el estilo de la farmacia. */
// No declara constructor: Java genera uno sin parámetros para que FXMLLoader cree el controlador.
public class DialogoAlertaController {
    // Encapsulamiento: mantiene privados los controles y el resultado del diálogo.

    /** Tipos de aviso que determinan el icono y el estilo visual del diálogo. */
    public enum Tipo { EXITO, AVISO, ERROR }

    @FXML private Label lblIconoAlerta;
    @FXML private Label lblTituloAlerta;
    @FXML private Label lblMensajeAlerta;
    @FXML private Button btnCancelarAlerta;
    @FXML private Button btnAceptarAlerta;

    private boolean aceptado = false;

    // Vincula los botones de aceptación y cancelación del aviso.
    @FXML
    private void initialize() {
        btnAceptarAlerta.setOnAction(e -> {
            aceptado = true;
            Vistas.cerrar(btnAceptarAlerta);
        });
        btnCancelarAlerta.setOnAction(e -> Vistas.cerrar(btnCancelarAlerta));
    }

    // Configura el contenido, el estilo y la opción de cancelar del aviso.
    public void configurar(Tipo tipo, String titulo, String mensaje, boolean conCancelar) {
        lblTituloAlerta.setText(titulo);
        lblMensajeAlerta.setText(mensaje);
        lblIconoAlerta.getStyleClass().removeAll("alerta-exito", "alerta-aviso", "alerta-error");
        switch (tipo) {
            case EXITO:
                lblIconoAlerta.setText("✔");
                lblIconoAlerta.getStyleClass().add("alerta-exito");
                break;
            case ERROR:
                lblIconoAlerta.setText("✖");
                lblIconoAlerta.getStyleClass().add("alerta-error");
                break;
            default:
                lblIconoAlerta.setText("⚠");
                lblIconoAlerta.getStyleClass().add("alerta-aviso");
        }
        btnCancelarAlerta.setVisible(conCancelar);
        btnCancelarAlerta.setManaged(conCancelar);
    }

    // Indica si el usuario aceptó el aviso.
    public boolean isAceptado() {
        return aceptado;
    }
}
