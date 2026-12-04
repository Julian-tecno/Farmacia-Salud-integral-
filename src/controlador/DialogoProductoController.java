package controlador;

import excepciones.FarmaciaException;
import java.time.LocalDate;
import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import modelo.productos.MaterialCuracion;
import modelo.productos.Medicamento;
import modelo.productos.MedicamentoControlado;
import modelo.productos.MedicamentoVentaLibre;
import modelo.productos.Producto;
import modelo.productos.TipoProducto;

/**
 * Alta y edición de productos.
 *
 * Truco para editar sin dejar datos a medias: primero se construye un
 * producto TEMPORAL con los datos capturados (el constructor valida todo).
 * Solo si no hubo error se copian los valores al producto real.
 */
public class DialogoProductoController {
    // Encapsulamiento: los controles y datos del formulario son privados y se actualizan desde sus métodos.

    @FXML private Label lblTituloDialogo;
    @FXML private ComboBox<TipoProducto> cmbCategoria;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtNombre;
    @FXML private TextField txtStock;
    @FXML private VBox panelMedicamento;
    @FXML private TextField txtLote;
    @FXML private DatePicker dpCaducidad;
    @FXML private CheckBox chkAntibiotico;
    @FXML private HBox panelMaterial;
    @FXML private TextField txtUnidadesEmpaque;
    @FXML private TextField txtPrecioEmpaque;
    @FXML private Label lblErrorProducto;
    @FXML private Button btnCancelarProducto;
    @FXML private Button btnGuardarProducto;

    // Agregación: referencia al producto existente que se edita; el diálogo no controla su ciclo de vida.
    private Producto productoEditado;            // null = alta
    // Agregación: acciones recibidas de quien abre el formulario; el diálogo solo las invoca.
    private Consumer<Producto> accionGuardarNuevo;
    private Consumer<Producto> accionGuardarCambios;
    private boolean guardado = false;

    // Configura las categorías, los campos y las acciones del formulario.
    @FXML
    private void initialize() {
        cmbCategoria.getItems().setAll(TipoProducto.values());
        cmbCategoria.valueProperty().addListener((obs, a, b) -> ajustarCampos());
        btnCancelarProducto.setOnAction(e -> Vistas.cerrar(btnCancelarProducto));
        btnGuardarProducto.setOnAction(e -> guardar());
        txtUnidadesEmpaque.setPromptText("Unidades por empaque (1 = solo pieza)");
        ajustarCampos();
    }

    /** Modo ALTA. */
    public void prepararAlta(Consumer<Producto> accion) {
        this.accionGuardarNuevo = accion;
        lblTituloDialogo.setText("Registrar Producto");
    }

    /** Modo EDICIÓN: código, categoría y stock no se cambian aquí. */
    public void prepararEdicion(Producto p, Consumer<Producto> accion) {
        this.productoEditado = p;
        this.accionGuardarCambios = accion;
        lblTituloDialogo.setText("Editar Producto");
        btnGuardarProducto.setText("Guardar Cambios");
        cmbCategoria.setValue(p.getTipo());
        cmbCategoria.setDisable(true);
        txtCodigo.setText(p.getCodigo());
        txtCodigo.setDisable(true);
        txtNombre.setText(p.getNombre());
        txtPrecio.setText(String.valueOf(p.getPrecio()));
        txtStock.setText(String.valueOf(p.getStock()));
        txtStock.setDisable(true);   // el stock solo cambia con "Reponer" o ventas
        if (p instanceof Medicamento) {
            Medicamento m = (Medicamento) p;
            txtLote.setText(m.getLote());
            dpCaducidad.setValue(m.getFechaCaducidad());
        }
        if (p instanceof MedicamentoControlado) {
            chkAntibiotico.setSelected(((MedicamentoControlado) p).isAntibiotico());
        }
        if (p instanceof MaterialCuracion) {
            MaterialCuracion mc = (MaterialCuracion) p;
            txtUnidadesEmpaque.setText(String.valueOf(mc.getUnidadesPorEmpaque()));
            txtPrecioEmpaque.setText(mc.permiteEmpaque() ? String.valueOf(mc.getPrecioEmpaque()) : "");
        }
    }

    /** Muestra solo los campos que aplican a la categoría elegida. */
    private void ajustarCampos() {
        TipoProducto tipo = cmbCategoria.getValue();
        boolean esMedicamento = tipo == TipoProducto.LIBRE || tipo == TipoProducto.CONTROLADO;
        mostrar(panelMedicamento, esMedicamento);
        mostrar(chkAntibiotico, tipo == TipoProducto.CONTROLADO);
        mostrar(panelMaterial, tipo == TipoProducto.CURACION);
        if (btnGuardarProducto.getScene() != null) {
            btnGuardarProducto.getScene().getWindow().sizeToScene();
        }
    }

    // Cambia la visibilidad del nodo y su participación en el diseño.
    private void mostrar(javafx.scene.Node nodo, boolean visible) {
        nodo.setVisible(visible);
        nodo.setManaged(visible);
    }

    // Valida y guarda el producto nuevo o los cambios del producto editado.
    private void guardar() {
        try {
            Producto capturado = construirDesdeFormulario();
            if (productoEditado == null) {
                accionGuardarNuevo.accept(capturado);
            } else {
                copiarCambios(capturado, productoEditado);
                accionGuardarCambios.accept(productoEditado);
            }
            guardado = true;
            Vistas.cerrar(btnGuardarProducto);
        } catch (NumberFormatException | FarmaciaException e) {
            Formularios.mostrarError(lblErrorProducto, e.getMessage());
        }
    }

    /** Crea el objeto de la subclase correcta. Los constructores validan. */
    private Producto construirDesdeFormulario() {
        TipoProducto tipo = cmbCategoria.getValue();
        if (tipo == null) {
            throw new excepciones.DatoInvalidoException("Selecciona la categoría.");
        }
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();
        double precio = Formularios.leerDinero(txtPrecio.getText(), "Precio");
        int stock = Formularios.leerEntero(txtStock.getText(), "Stock");

        switch (tipo) {
            case LIBRE:
                return new MedicamentoVentaLibre(codigo, nombre, precio, stock, txtLote.getText(), fechaCaducidad());
            case CONTROLADO:
                return new MedicamentoControlado(codigo, nombre, precio, stock, txtLote.getText(),
                        fechaCaducidad(), chkAntibiotico.isSelected());
            case CURACION:
            default:
                String unidadesTxt = txtUnidadesEmpaque.getText().isBlank() ? "1" : txtUnidadesEmpaque.getText();
                int unidades = Formularios.leerEntero(unidadesTxt, "Unidades por empaque");
                double precioEmpaque = unidades > 1
                        ? Formularios.leerDinero(txtPrecioEmpaque.getText(), "Precio por empaque") : 0;
                return new MaterialCuracion(codigo, nombre, precio, stock, unidades, precioEmpaque);
        }
    }

    // Obtiene la fecha de caducidad, interpretando el texto escrito manualmente.
    private LocalDate fechaCaducidad() {
        // Si el usuario escribió la fecha a mano, la tomamos del editor
        if (dpCaducidad.getEditor().getText() != null && !dpCaducidad.getEditor().getText().isBlank()) {
            try {
                dpCaducidad.setValue(dpCaducidad.getConverter().fromString(dpCaducidad.getEditor().getText()));
            } catch (RuntimeException e) {
                throw new excepciones.DatoInvalidoException("La fecha de caducidad no es válida.");
            }
        }
        return dpCaducidad.getValue();
    }

    /** Copia los datos ya validados al producto real mediante sus métodos de asignación. */
    private void copiarCambios(Producto origen, Producto destino) {
        destino.setNombre(origen.getNombre());
        destino.setPrecio(origen.getPrecio());
        if (destino instanceof Medicamento) {
            ((Medicamento) destino).setLote(((Medicamento) origen).getLote());
            ((Medicamento) destino).setFechaCaducidad(((Medicamento) origen).getFechaCaducidad());
        }
        if (destino instanceof MedicamentoControlado) {
            ((MedicamentoControlado) destino).setAntibiotico(((MedicamentoControlado) origen).isAntibiotico());
        }
        if (destino instanceof MaterialCuracion) {
            MaterialCuracion o = (MaterialCuracion) origen;
            ((MaterialCuracion) destino).setEmpaque(o.getUnidadesPorEmpaque(), o.getPrecioEmpaque());
        }
    }

    // Indica si el producto se guardó correctamente.
    public boolean isGuardado() {
        return guardado;
    }
}
