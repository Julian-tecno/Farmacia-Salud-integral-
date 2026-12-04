package controlador;

import config.ConfiguracionFarmacia;
import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import modelo.productos.Medicamento;
import modelo.productos.Producto;
import util.Dinero;

/**
 * Controlador de UNA tarjeta del catálogo. Composición visual: el TilePane de
 * la ventana principal contiene cada VBox de tarjeta, y cada VBox contiene
 * sus Label/ImageView; esos nodos forman parte de la vista que los contiene.
 */
public class TarjetaProductoController {
    // Encapsulamiento: reserva los controles visuales de la tarjeta para su propio controlador.

    @FXML private VBox raizTarjeta;
    @FXML private Label lblCategoria;
    @FXML private Label lblEstadoProducto;
    @FXML private Label lblNombre;
    @FXML private Label lblStock;
    @FXML private Label lblPrecio;

    // Muestra los datos y el estado del producto y vincula su selección.
    public void mostrar(Producto p, Consumer<Producto> alSeleccionar) {
        // (Polimorfismo)
        lblCategoria.setText(p.getCategoria() + (p.requiereReceta() ? " • Rx" : ""));
        lblNombre.setText(p.getNombre());
        String empaque = p.permiteEmpaque() ? " • Pieza / Empaque" : "";
        lblStock.setText("Disp: " + p.getStock() + empaque);
        lblPrecio.setText(Dinero.formatear(p.getPrecio()));

        boolean caducado = p instanceof Medicamento && ((Medicamento) p).estaCaducado();
        if (caducado) {
            ponerEtiqueta("CADUCADO", "badge-caducado");
            raizTarjeta.getStyleClass().add("product-card-inactivo");
        } else if (p.estaAgotado()) {
            ponerEtiqueta("AGOTADO", "badge-agotado");
            raizTarjeta.getStyleClass().add("product-card-inactivo");
        } else if (p.tienePocoStock(ConfiguracionFarmacia.STOCK_MINIMO)) {
            ponerEtiqueta("POCO STOCK", "badge-poco-stock");
            raizTarjeta.getStyleClass().add("product-card-alerta");
        }

        raizTarjeta.setOnMouseClicked(e -> alSeleccionar.accept(p));
        raizTarjeta.setStyle("-fx-cursor: hand;");
    }

    // Muestra la etiqueta de estado con el estilo indicado.
    private void ponerEtiqueta(String texto, String claseCss) {
        lblEstadoProducto.setText(texto);
        lblEstadoProducto.getStyleClass().setAll("label", claseCss);
        lblEstadoProducto.setVisible(true);
        lblEstadoProducto.setManaged(true);
    }
}
