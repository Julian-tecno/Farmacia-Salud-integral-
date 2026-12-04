package controlador;

import excepciones.FarmaciaException;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import modelo.ventas.RecetaMedica;

/** Captura los datos de la receta. La validación la hace la clase RecetaMedica. */
public class DialogoRecetaController {
    // Encapsulamiento: mantiene privados los campos de captura y la receta del diálogo.

    @FXML private TextField txtMedico;
    @FXML private TextField txtCedula;
    @FXML private TextField txtFolioReceta;
    @FXML private Label lblErrorReceta;
    @FXML private Button btnCancelar;
    @FXML private Button btnConfirmar;

    // Agregación: conserva la receta creada para devolverla; la receta puede seguir existiendo al cerrar el diálogo.
    private RecetaMedica receta;   // queda en null si se cancela

    // Vincula los botones para cancelar o confirmar la receta.
    @FXML
    private void initialize() {
        btnCancelar.setOnAction(e -> Vistas.cerrar(btnCancelar));
        btnConfirmar.setOnAction(e -> confirmar());
    }

    // Crea la receta con los datos capturados o muestra el error de validación.
    private void confirmar() {
        try {
            // Si algún dato es inválido el constructor lanza RecetaInvalidaException
            receta = new RecetaMedica(txtMedico.getText(), txtCedula.getText(), txtFolioReceta.getText());
            Vistas.cerrar(btnConfirmar);
        } catch (FarmaciaException e) {
            Formularios.mostrarError(lblErrorReceta, e.getMessage());
        }
    }

    // Devuelve la receta capturada, o null si no se confirmó.
    public RecetaMedica getReceta() {
        return receta;
    }
}
