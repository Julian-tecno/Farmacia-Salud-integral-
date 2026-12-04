package controlador;

import excepciones.FarmaciaException;
import java.util.function.DoubleConsumer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import modelo.ventas.CorteCaja;
import util.Dinero;

/** Corte de jornada: compara el efectivo esperado contra el contado. */
public class DialogoCorteController {
    // Encapsulamiento: conserva privados los controles y estado del corte, gestionados por este controlador.

    @FXML private Label lblInfoCorte;
    @FXML private Label lblEfectivoEsperado;
    @FXML private Label lblTotalTarjetaCorte;
    @FXML private TextField txtEfectivoContado;
    @FXML private Label lblDiferenciaCorte;
    @FXML private Label lblErrorCorte;
    @FXML private Button btnCancelarCorte;
    @FXML private Button btnConfirmarCorte;

    // Agregación: el diálogo recibe un corte creado por el modelo y lo conserva mientras se captura el efectivo.
    private CorteCaja corte;
    // Agregación: callback externo que se invoca al confirmar el corte.
    private DoubleConsumer accionConfirmar;
    private boolean confirmado = false;

    // Vincula los botones y actualiza la diferencia al cambiar el efectivo contado.
    @FXML
    private void initialize() {
        btnCancelarCorte.setOnAction(e -> Vistas.cerrar(btnCancelarCorte));
        btnConfirmarCorte.setOnAction(e -> confirmar());
        txtEfectivoContado.textProperty().addListener((obs, a, b) -> mostrarDiferencia());
    }

    // Muestra los datos del corte y registra la acción de confirmación.
    public void setDatos(CorteCaja corte, String cajero, DoubleConsumer accionConfirmar) {
        this.corte = corte;
        this.accionConfirmar = accionConfirmar;
        lblInfoCorte.setText("Cajero: " + cajero + " • Fecha: " + corte.getFecha()
                + " • " + corte.getNumeroVentas() + " ventas");
        lblEfectivoEsperado.setText("Efectivo esperado en caja: " + Dinero.formatear(corte.getTotalEfectivo()));
        lblTotalTarjetaCorte.setText("Total cobrado con tarjeta: " + Dinero.formatear(corte.getTotalTarjeta()));
        mostrarDiferencia();
    }

    // Compara el efectivo contado con el esperado y muestra la diferencia.
    private void mostrarDiferencia() {
        if (corte == null) {
            return;
        }
        try {
            double contado = Dinero.leer(txtEfectivoContado.getText());
            double dif = Dinero.redondear(contado - corte.getTotalEfectivo());
            String estado = dif == 0 ? "Cuadrado" : (dif > 0 ? "Sobrante" : "Faltante");
            lblDiferenciaCorte.setText("Diferencia: " + Dinero.formatear(dif) + " (" + estado + ")");
            lblDiferenciaCorte.setStyle(dif == 0 ? "-fx-text-fill: #059669;" : "-fx-text-fill: #DC2626;");
        } catch (NumberFormatException e) {
            lblDiferenciaCorte.setText("Diferencia: escribe el efectivo contado");
            lblDiferenciaCorte.setStyle("-fx-text-fill: #6b7280;");
        }
    }

    // Confirma el corte con el efectivo contado o muestra el error de captura.
    private void confirmar() {
        try {
            double contado = Formularios.leerDinero(txtEfectivoContado.getText(), "Efectivo contado");
            accionConfirmar.accept(contado);
            confirmado = true;
            Vistas.cerrar(btnConfirmarCorte);
        } catch (NumberFormatException | FarmaciaException e) {
            Formularios.mostrarError(lblErrorCorte, e.getMessage());
        }
    }

    // Indica si se confirmó el corte.
    public boolean isConfirmado() {
        return confirmado;
    }
}
