package controlador;

import excepciones.FarmaciaException;
import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import modelo.pagos.MetodoPago;
import modelo.pagos.PagoEfectivo;
import modelo.pagos.PagoTarjeta;
import util.Dinero;

/**
 * Diálogo de cobro. Crea el objeto MetodoPago correcto (efectivo o tarjeta)
 * y se lo entrega a la acción de cobro. Si el modelo rechaza el pago, el
 * mensaje se muestra aquí mismo y el diálogo no se cierra.
 */
public class DialogoCobroController {
    // Encapsulamiento: mantiene privados los controles y datos del cobro para gestionarlos desde sus métodos.

    @FXML private Label lblMetodoCobro;
    @FXML private Label lblTotalCobrar;
    @FXML private Label lblCambio;
    @FXML private Label lblErrorCobro;
    @FXML private VBox panelEfectivo;
    @FXML private VBox panelTarjeta;
    @FXML private TextField txtMontoRecibido;
    @FXML private TextField txtUltimosDigitos;
    @FXML private TextField txtAutorizacion;
    @FXML private Button btnCancelarCobro;
    @FXML private Button btnFinalizarVenta;

    private double total;
    private boolean conTarjeta;
    // Agregación: recibe de la ventana la acción externa que procesa el método de pago.
    private Consumer<MetodoPago> accionCobrar;
    private boolean cobrado = false;

    // Enlaza las acciones de los botones y actualiza el cambio cuando se edita el monto.
    @FXML
    private void initialize() {
        btnCancelarCobro.setOnAction(e -> Vistas.cerrar(btnCancelarCobro));
        btnFinalizarVenta.setOnAction(e -> finalizar());
        txtMontoRecibido.textProperty().addListener((obs, viejo, nuevo) -> calcularCambio());
    }

    // Guarda los datos del cobro y muestra los campos correspondientes al método elegido.
    public void setDatos(double total, boolean conTarjeta, Consumer<MetodoPago> accionCobrar) {
        this.total = Dinero.redondear(total);
        this.conTarjeta = conTarjeta;
        this.accionCobrar = accionCobrar;
        lblTotalCobrar.setText(Dinero.formatear(this.total));
        lblMetodoCobro.setText("Método: " + (conTarjeta ? "Tarjeta" : "Efectivo"));
        panelEfectivo.setVisible(!conTarjeta);
        panelEfectivo.setManaged(!conTarjeta);
        panelTarjeta.setVisible(conTarjeta);
        panelTarjeta.setManaged(conTarjeta);
    }

    /** Solo es informativo: el cálculo oficial del cambio lo hace PagoEfectivo. */
    private void calcularCambio() {
        try {
            double recibido = Dinero.leer(txtMontoRecibido.getText());
            lblCambio.setText(Dinero.formatear(Math.max(0, recibido - total)));
        } catch (NumberFormatException e) {
            lblCambio.setText(Dinero.formatear(0));
        }
    }

    // Crea el pago elegido, lo entrega para confirmar la venta y cierra si tiene éxito.
    private void finalizar() {
        try {
            // (Polimorfismo)
            MetodoPago pago;
            if (conTarjeta) {
                pago = new PagoTarjeta(txtUltimosDigitos.getText(), txtAutorizacion.getText());
            } else {
                // Objeto PagoEfectivo con el monto capturado por el usuario.
                pago = new PagoEfectivo(Formularios.leerDinero(txtMontoRecibido.getText(), "Monto recibido"));
            }
            accionCobrar.accept(pago);   // aquí el modelo confirma y guarda la venta
            cobrado = true;
            Vistas.cerrar(btnFinalizarVenta);
        } catch (NumberFormatException | FarmaciaException e) {
            Formularios.mostrarError(lblErrorCobro, e.getMessage());
        }
    }

    // Indica si el cobro terminó correctamente.
    public boolean isCobrado() {
        return cobrado;
    }
}
