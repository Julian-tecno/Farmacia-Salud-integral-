package controlador;

import excepciones.FarmaciaException;
import java.util.function.BiConsumer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.ToggleGroup;
import modelo.productos.Presentacion;
import modelo.productos.Producto;
import util.Dinero;

/**
 * Diálogo para elegir presentación y cantidad antes de agregar al ticket.
 * No aplica reglas de negocio: solo junta los datos y llama a la acción
 * que le pasa la ventana principal (que a su vez llama al modelo).
 */
public class DialogoAgregarProductoController {

    // Encapsulamiento: solo este controlador gestiona sus controles y estado privados.
    // @FXML permite que JavaFX conecte este campo con el Label definido en la vista.
    // Muestra el nombre del producto que se va a agregar.
    @FXML private Label lblProductoSeleccionado;
    // @FXML conecta el Label que informa las existencias disponibles y las piezas ya en el ticket.
    @FXML private Label lblInfoStock;
    // @FXML conecta la opción para agregar el producto por pieza.
    @FXML private RadioButton rbPieza;
    // @FXML conecta la opción para agregar el producto por empaque.
    @FXML private RadioButton rbEmpaque;
    // @FXML conecta el grupo que mantiene relacionadas las opciones de presentación.
    @FXML private ToggleGroup grupoPresentacion;
    // @FXML conecta el control donde se elige cuántas unidades agregar.
    @FXML private Spinner<Integer> spCantidad;
    // @FXML conecta el Label que muestra el subtotal y los impuestos del artículo.
    @FXML private Label lblSubtotalItem;
    // @FXML conecta el espacio donde se muestran errores al agregar el artículo.
    @FXML private Label lblErrorAgregar;
    // @FXML conecta el botón que cancela y cierra este diálogo.
    @FXML private Button btnCancelarAgregar;
    // @FXML conecta el botón que confirma y agrega el artículo al ticket.
    @FXML private Button btnConfirmarAgregar;

    // Agregación: el diálogo conserva temporalmente un producto que existe en el inventario.
    private Producto producto;
    // Agregación: la acción se recibe de quien abre el diálogo y puede existir sin él.
    private BiConsumer<Presentacion, Integer> accionAgregar;
    private boolean agregado = false;

    // Configura la cantidad, el subtotal y las acciones del diálogo.
    // @FXML permite que FXMLLoader invoque este método al terminar de cargar la vista.
    @FXML
    private void initialize() {
        spCantidad.setEditable(true);
        spCantidad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 999, 1));
        spCantidad.valueProperty().addListener((obs, a, b) -> actualizarSubtotal());
        grupoPresentacion.selectedToggleProperty().addListener((obs, a, b) -> actualizarSubtotal());
        btnCancelarAgregar.setOnAction(e -> Vistas.cerrar(btnCancelarAgregar));
        btnConfirmarAgregar.setOnAction(e -> confirmar());
    }

    // Prepara el producto, su disponibilidad y la acción para agregarlo al ticket.
    /**
      @param yaEnTicket // piezas de este producto que ya están en el ticket
      @param accion     //lo que se ejecuta al confirmar (normalmente modelo.agregarAlCarrito)
     */
    public void setDatos(Producto p, int yaEnTicket, BiConsumer<Presentacion, Integer> accion) {
        this.producto = p;
        this.accionAgregar = accion;
        lblProductoSeleccionado.setText(p.getNombre());
        String info = "Stock disponible: " + p.getStock() + " piezas";
        if (yaEnTicket > 0) {
            info += " (" + yaEnTicket + " ya en el ticket)";
        }
        // (Polimorfismo)
        if (p.permiteEmpaque()) {
            // (Polimorfismo)
            info += " • Empaque con " + p.obtenerUnidadesPorPresentacion(Presentacion.EMPAQUE) + " pzas";
        }
        lblInfoStock.setText(info);
        // (Polimorfismo)
        rbEmpaque.setDisable(!p.permiteEmpaque());
        rbPieza.setSelected(true);
        actualizarSubtotal();
    }

    // Obtiene la presentación seleccionada para el producto.
    private Presentacion presentacionElegida() {
        return rbEmpaque.isSelected() ? Presentacion.EMPAQUE : Presentacion.PIEZA;
    }

    // Actualiza el subtotal y el IVA según la cantidad y presentación elegidas.
    private void actualizarSubtotal() {
        if (producto == null || spCantidad.getValue() == null) {
            return;
        }
        // (Polimorfismo)
        double precio = producto.obtenerPrecioPorPresentacion(presentacionElegida());
        double subtotal = precio * spCantidad.getValue();
        // (Polimorfismo)
        double impuesto = producto.getCalculadoraImpuesto().calcular(subtotal);
        String texto = "Subtotal: " + Dinero.formatear(subtotal);
        if (impuesto > 0) {
            texto += "  + IVA " + Dinero.formatear(impuesto);
        }
        lblSubtotalItem.setText(texto);
    }

    // Agrega la selección al ticket y muestra cualquier error de captura.
    private void confirmar() {
        try {
            spCantidad.commitValue();   // toma lo que se haya escrito a mano
            accionAgregar.accept(presentacionElegida(), spCantidad.getValue());
            agregado = true;
            Vistas.cerrar(btnConfirmarAgregar);
        } catch (FarmaciaException e) {
            Formularios.mostrarError(lblErrorAgregar, e.getMessage());
        } catch (RuntimeException e) {
            Formularios.mostrarError(lblErrorAgregar, "Cantidad no válida.");
        }
    }

    // Indica si se confirmó la incorporación del producto.
    public boolean isAgregado() {
        return agregado;
    }
}
