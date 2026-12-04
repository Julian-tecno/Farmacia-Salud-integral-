package controlador;

import excepciones.FarmaciaException;
import java.util.function.BiConsumer;
import java.util.function.Function;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import modelo.productos.Producto;

/** Registra una ENTRADA de mercancía (compra a proveedor). */
public class DialogoReponerStockController {
    // Encapsulamiento: sus controles y acciones permanecen privados y se coordinan desde el controlador.

    @FXML private Label lblProductoReponer;
    @FXML private TextField txtCodigoReponer;
    @FXML private TextField txtCantidadReponer;
    @FXML private Label lblErrorReponer;
    @FXML private Button btnCancelarReponer;
    @FXML private Button btnConfirmarReponer;

    // Agregación: buscador y acción los proporciona la ventana que abre el diálogo.
    private Function<String, Producto> buscador;
    private BiConsumer<String, Integer> accionReponer;

    // Vincula los botones y la búsqueda al cambiar el código del producto.
    @FXML
    private void initialize() {
        btnCancelarReponer.setOnAction(e -> Vistas.cerrar(btnCancelarReponer));
        btnConfirmarReponer.setOnAction(e -> confirmar());
        txtCodigoReponer.textProperty().addListener((obs, a, b) -> mostrarProducto());
    }

    // Prepara la búsqueda y reposición, usando el producto seleccionado si existe.
    /**
     * @param seleccionado producto elegido en la tabla (puede ser null)
     * @param buscador     función para buscar por código (modelo::buscarProducto)
     * @param accion       acción al confirmar (modelo.reponerStock)
     */
    public void setDatos(Producto seleccionado, Function<String, Producto> buscador,
                         BiConsumer<String, Integer> accion) {
        this.buscador = buscador;
        this.accionReponer = accion;
        if (seleccionado != null) {
            txtCodigoReponer.setText(seleccionado.getCodigo());
            txtCantidadReponer.requestFocus();
        }
        mostrarProducto();
    }

    // Busca el código capturado y muestra el producto y su stock actual.
    private void mostrarProducto() {
        if (buscador == null) {
            return;
        }
        try {
            Producto p = buscador.apply(txtCodigoReponer.getText());
            lblProductoReponer.setText("Producto: " + p.getNombre() + " • Stock actual: " + p.getStock());
        } catch (FarmaciaException e) {
            lblProductoReponer.setText("Producto: (escribe un código válido)");
        }
    }

    // Solicita la reposición con el código y la cantidad capturados.
    private void confirmar() {
        try {
            int cantidad = Formularios.leerEntero(txtCantidadReponer.getText(), "Cantidad");
            accionReponer.accept(txtCodigoReponer.getText(), cantidad);
            Vistas.cerrar(btnConfirmarReponer);
        } catch (NumberFormatException | FarmaciaException e) {
            Formularios.mostrarError(lblErrorReponer, e.getMessage());
        }
    }
}
