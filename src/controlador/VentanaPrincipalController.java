package controlador;

import config.ConfiguracionFarmacia;
import excepciones.FarmaciaException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.css.PseudoClass;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.TilePane;
import javafx.stage.Stage;
import javafx.stage.Window;
import modelo.EventoModelo;
import modelo.FarmaciaModelo;
import modelo.ObservadorModelo;
import modelo.inventario.MovimientoInventario;
import modelo.inventario.TipoMovimiento;
import modelo.productos.Medicamento;
import modelo.productos.Producto;
import modelo.productos.TipoProducto;
import modelo.ventas.CorteCaja;
import modelo.ventas.DetalleVenta;
import modelo.ventas.RecetaMedica;
import modelo.ventas.ResumenVenta;
import modelo.ventas.Venta;
import util.Dinero;

/**
 * CONTROLADOR de la ventana principal (las 4 pestañas).
 *
 * En MVC el controlador es la estrategia de la vista:
 * recibe los eventos del usuario (clics, texto) y los traduce en llamadas
 * al modelo. Además es OBSERVADOR del modelo: cuando el modelo avisa que
 * algo cambió, refresca solo la parte de la pantalla afectada.
 *
 * Regla de oro: aquí NO se calculan totales ni se valida stock. Todo eso
 * lo hace el modelo; el controlador solo muestra resultados o errores.
 */
public class VentanaPrincipalController implements ObservadorModelo {
    // Implementa la interfaz ObservadorModelo.
    // Encapsulamiento: mantiene privados el modelo, la ventana y los controles de la interfaz.

    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final PseudoClass SELECCIONADO = PseudoClass.getPseudoClass("selected");

    // Agregación: recibe el modelo y la ventana creados/administrados fuera de este controlador.
    private FarmaciaModelo modelo;
    private Stage ventana;

    // ---------------- Encabezado ----------------
    @FXML private Label lblCajero;
    @FXML private Button btnCerrarSesion;

    // ---------------- Pestaña Ventas ----------------
    @FXML private TextField txtBuscarVenta;
    @FXML private TilePane contenedorProductos;
    @FXML private TableView<DetalleVenta> tablaTicket;
    @FXML private TableColumn<DetalleVenta, String> colTicketProducto;
    @FXML private TableColumn<DetalleVenta, String> colTicketPres;
    @FXML private TableColumn<DetalleVenta, String> colTicketCant;
    @FXML private TableColumn<DetalleVenta, String> colTicketPrecio;
    @FXML private TableColumn<DetalleVenta, String> colTicketIva;
    @FXML private TableColumn<DetalleVenta, String> colTicketSubtotal;
    @FXML private Label lblSubtotal;
    @FXML private Label lblIva;
    @FXML private Label lblTotal;
    @FXML private RadioButton rbTarjeta;

    // ---------------- Pestaña Inventario ----------------
    @FXML private TextField txtBuscarInventario;
    @FXML private Button btnNuevoProducto;
    @FXML private Button btnReponerStock;
    @FXML private Button btnVerCaducados;
    @FXML private Button btnEditarProducto;
    @FXML private Button btnBajaProducto;
    @FXML private TableView<Producto> tablaInventario;
    @FXML private TableColumn<Producto, String> colInvCodigo;
    @FXML private TableColumn<Producto, String> colInvNombre;
    @FXML private TableColumn<Producto, String> colInvCategoria;
    @FXML private TableColumn<Producto, String> colInvPrecio;
    @FXML private TableColumn<Producto, String> colInvStock;
    @FXML private TableColumn<Producto, String> colInvLote;
    @FXML private TableColumn<Producto, String> colInvCaducidad;

    // ---------------- Pestaña Corte de Caja ----------------
    @FXML private Label lblTotalRecaudado;
    @FXML private Label lblEfectivoTarjeta;
    @FXML private Label lblCantidadVentas;
    @FXML private TextField txtBuscarFolio;
    @FXML private DatePicker dpFechaVenta;
    @FXML private Button btnBuscarCorte;
    @FXML private Button btnRealizarCorte;
    @FXML private TableView<ResumenVenta> tablaVentasDia;
    @FXML private TableColumn<ResumenVenta, String> colVentaFolio;
    @FXML private TableColumn<ResumenVenta, String> colVentaHora;
    @FXML private TableColumn<ResumenVenta, String> colVentaMetodo;
    @FXML private TableColumn<ResumenVenta, String> colVentaSubtotal;
    @FXML private TableColumn<ResumenVenta, String> colVentaIva;
    @FXML private TableColumn<ResumenVenta, String> colVentaTotal;

    // ---------------- Pestaña Movimientos ----------------
    @FXML private TextField txtBuscarMovimiento;
    @FXML private ComboBox<String> cmbFiltroTipoMov;
    @FXML private TableView<MovimientoInventario> tablaMovimientos;
    @FXML private TableColumn<MovimientoInventario, String> colMovFecha;
    @FXML private TableColumn<MovimientoInventario, String> colMovTipo;
    @FXML private TableColumn<MovimientoInventario, String> colMovProducto;
    @FXML private TableColumn<MovimientoInventario, String> colMovCantidad;
    @FXML private TableColumn<MovimientoInventario, String> colMovMotivo;

    // Agregación: estas listas contienen referencias a datos del modelo; no son dueñas de esos objetos.
    // Listas observables de JavaFX: al cambiarlas, la tabla se redibuja sola
    private final ObservableList<DetalleVenta> renglonesTicket = FXCollections.observableArrayList();
    private final ObservableList<Producto> productosInventario = FXCollections.observableArrayList();
    private final ObservableList<ResumenVenta> ventasDelDia = FXCollections.observableArrayList();
    private final ObservableList<MovimientoInventario> movimientos = FXCollections.observableArrayList();

    private TipoProducto categoriaActual = null;   // null = "Todos"
    private boolean soloCaducados = false;

    // ==================================================================
    // Inicialización
    // ==================================================================

    // Configura las tablas y conecta los controles con sus acciones y filtros.
    /** JavaFX lo llama automáticamente al cargar el FXML (todavía no hay modelo). */
    @FXML
    private void initialize() {
        configurarTablaTicket();
        configurarTablaInventario();
        configurarTablaVentas();
        configurarTablaMovimientos();

        // Eventos de la vista -> métodos del controlador
        txtBuscarVenta.textProperty().addListener((o, a, b) -> mostrarCatalogo());
        txtBuscarInventario.textProperty().addListener((o, a, b) -> refrescarInventario());
        txtBuscarMovimiento.textProperty().addListener((o, a, b) -> refrescarMovimientos());
        cmbFiltroTipoMov.getItems().setAll("Todos", "ENTRADA", "SALIDA", "AJUSTE");
        cmbFiltroTipoMov.setValue("Todos");
        cmbFiltroTipoMov.valueProperty().addListener((o, a, b) -> refrescarMovimientos());

        btnCerrarSesion.setOnAction(e -> cerrarSesion());
        btnNuevoProducto.setOnAction(e -> nuevoProducto());
        btnEditarProducto.setOnAction(e -> editarProducto());
        btnBajaProducto.setOnAction(e -> darDeBaja());
        btnReponerStock.setOnAction(e -> reponerStock());
        btnVerCaducados.setOnAction(e -> alternarCaducados());
        btnBuscarCorte.setOnAction(e -> buscarVentas());
        btnRealizarCorte.setOnAction(e -> realizarCorte());
        txtBuscarFolio.setOnAction(e -> buscarVentas());
        dpFechaVenta.setValue(LocalDate.now());
        dpFechaVenta.valueProperty().addListener((o, a, b) -> {
            txtBuscarFolio.clear();
            refrescarCorte();
        });

        tablaInventario.getSelectionModel().selectedItemProperty().addListener((o, a, seleccionado) -> {
            btnEditarProducto.setDisable(seleccionado == null);
            btnBajaProducto.setDisable(seleccionado == null);
        });
    }

    // Asocia el modelo y la ventana, suscribe el observador y actualiza la vista.
    /** Lo llama LoginController después de cargar la ventana. */
    public void inicializar(FarmaciaModelo modelo, Stage ventana) {
        this.modelo = modelo;
        this.ventana = ventana;
        modelo.agregarObservador(this);           // nos suscribimos al modelo como observador
        lblCajero.setText("Cajero: " + modelo.getUsuarioActual() + " • Turno activo");
        marcarCategoria(null);
        refrescarTodo();
    }

    // ==================================================================
    // El modelo notifica a este observador cuando algo cambia.
    // ==================================================================

    // Sobrescritura.
    // Refresca la sección correspondiente al evento notificado por el modelo.
    @Override
    public void modeloActualizado(EventoModelo evento) {
        switch (evento) {
            case CARRITO:
                refrescarTicket();
                break;
            case INVENTARIO:
                mostrarCatalogo();
                refrescarInventario();
                break;
            case VENTAS:
                refrescarCorte();
                break;
            case MOVIMIENTOS:
                refrescarMovimientos();
                break;
            default:
                break;
        }
    }

    // Actualiza el ticket, el catálogo y las pestañas con los datos del modelo.
    private void refrescarTodo() {
        refrescarTicket();
        mostrarCatalogo();
        refrescarInventario();
        refrescarCorte();
        refrescarMovimientos();
    }

    // ==================================================================
    // Pestaña VENTAS
    // ==================================================================

    // Reconstruye las tarjetas del catálogo según la búsqueda y la categoría.
    private void mostrarCatalogo() {
        if (modelo == null) {
            return;
        }
        contenedorProductos.getChildren().clear();
        for (Producto p : modelo.buscarProductos(txtBuscarVenta.getText(), categoriaActual)) {
            FXMLLoader loader = Vistas.cargar("TarjetaProducto");
            TarjetaProductoController tarjeta = loader.getController();
            tarjeta.mostrar(p, this::seleccionarProducto);
            contenedorProductos.getChildren().add(loader.getRoot());
        }
        if (contenedorProductos.getChildren().isEmpty()) {
            // Objeto Label que informa que la búsqueda no encontró productos.
            contenedorProductos.getChildren().add(new Label("No hay productos que coincidan con la búsqueda."));
        }
    }

    // Selecciona la categoría del botón y actualiza las tarjetas del catálogo.
    /** Lo llaman los 4 botones de categoría desde el FXML (onAction="#filtrarCategoria"). */
    @FXML
    private void filtrarCategoria(ActionEvent evento) {
        Button boton = (Button) evento.getSource();
        categoriaActual = TipoProducto.desdeDescripcion(boton.getText());   // "Todos" -> null
        marcarCategoria(boton);
        mostrarCatalogo();
    }

    /** Resalta el botón de la categoría activa usando la clase CSS :selected. */
    private void marcarCategoria(Button activo) {
        // Los 4 botones están en el mismo HBox que la caja de búsqueda
        for (Node n : txtBuscarVenta.getParent().getChildrenUnmodifiable()) {
            if (n instanceof Button) {
                Button b = (Button) n;
                boolean esActivo = activo == null ? b.getText().equals("Todos") : b == activo;
                b.pseudoClassStateChanged(SELECCIONADO, esActivo);
            }
        }
    }

    /** Clic en una tarjeta: (receta si aplica) -> cantidad -> agregar al ticket. */
    private void seleccionarProducto(Producto p) {
        try {
            // (Polimorfismo)
            p.validarParaVenta();
        } catch (FarmaciaException e) {
            Vistas.aviso(ventana(), e.getMessage());
            return;
        }
        if (p.estaAgotado()) {
            Vistas.aviso(ventana(), p.getNombre() + " está agotado. Repón stock en la pestaña Inventario.");
            return;
        }

        RecetaMedica receta = null;
        // (Polimorfismo)
        if (p.requiereReceta()) {
            FXMLLoader loader = Vistas.cargar("DialogoReceta");
            DialogoRecetaController dlgReceta = loader.getController();
            Vistas.mostrarDialogo(ventana(), loader.getRoot(), "Receta médica");
            receta = dlgReceta.getReceta();
            if (receta == null) {
                return;   // canceló
            }
        }

        final RecetaMedica recetaFinal = receta;
        FXMLLoader loader = Vistas.cargar("DialogoAgregarProducto");
        DialogoAgregarProductoController dlg = loader.getController();
        dlg.setDatos(p, modelo.getVentaActual().unidadesEnCarrito(p),
                (presentacion, cantidad) -> modelo.agregarAlCarrito(p, cantidad, presentacion, recetaFinal));
        Vistas.mostrarDialogo(ventana(), loader.getRoot(), "Agregar al ticket");
    }

    // Vincula los renglones y las columnas de la tabla del ticket.
    private void configurarTablaTicket() {
        tablaTicket.setItems(renglonesTicket);
        tablaTicket.setPlaceholder(new Label("Aún no hay productos en el ticket"));
        colTicketProducto.setCellValueFactory(texto(d -> d.getProducto().getNombre()));
        colTicketPres.setCellValueFactory(texto(d -> d.getPresentacion().getDescripcion()));
        colTicketCant.setCellValueFactory(texto(d -> String.valueOf(d.getCantidad())));
        colTicketPrecio.setCellValueFactory(texto(d -> Dinero.formatear(d.getPrecioUnitario())));
        colTicketIva.setCellValueFactory(texto(d -> Dinero.formatear(d.getImpuesto())));
        colTicketSubtotal.setCellValueFactory(texto(d -> Dinero.formatear(d.getSubtotal())));
    }

    // Actualiza los renglones y los importes de la venta actual.
    private void refrescarTicket() {
        if (modelo == null) {
            return;
        }
        Venta venta = modelo.getVentaActual();
        renglonesTicket.setAll(venta.getDetalles());
        tablaTicket.refresh();
        lblSubtotal.setText(Dinero.formatear(venta.getSubtotal()));
        lblIva.setText(Dinero.formatear(venta.getImpuestos()));
        lblTotal.setText(Dinero.formatear(venta.getTotal()));
    }

    // Elimina del carrito el renglón seleccionado en el ticket.
    @FXML
    private void quitarRenglon() {
        DetalleVenta seleccionado = tablaTicket.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Vistas.aviso(ventana(), "Selecciona un renglón del ticket.");
            return;
        }
        ejecutar(() -> modelo.quitarDelCarrito(seleccionado));
    }

    // Solicita confirmación antes de cancelar una venta en curso.
    @FXML
    private void cancelarVenta() {
        if (modelo.getVentaActual().estaVacia()) {
            return;
        }
        if (Vistas.confirmar(ventana(), "Cancelar venta", "¿Deseas cancelar la venta actual?")) {
            modelo.cancelarVenta();
        }
    }

    // Abre el cobro de la venta y muestra el comprobante si se confirma.
    @FXML
    private void cobrar() {
        Venta venta = modelo.getVentaActual();
        if (venta.estaVacia()) {
            Vistas.aviso(ventana(), "Agrega al menos un producto antes de cobrar.");
            return;
        }
        Venta[] cobrada = new Venta[1];   // la función anónima guarda aquí la venta confirmada
        FXMLLoader loader = Vistas.cargar("DialogoCobro");
        DialogoCobroController dlg = loader.getController();
        dlg.setDatos(venta.getTotal(), rbTarjeta.isSelected(), pago -> cobrada[0] = modelo.confirmarVenta(pago));
        Vistas.mostrarDialogo(ventana(), loader.getRoot(), "Cobro");

        if (cobrada[0] != null) {
            mostrarTicket(modelo.generarTicket(cobrada[0]));
        }
    }

    // Abre el diálogo con el comprobante de venta proporcionado.
    private void mostrarTicket(String contenido) {
        FXMLLoader loader = Vistas.cargar("DialogoTicket");
        DialogoTicketController dlg = loader.getController();
        dlg.setContenido(contenido);
        Vistas.mostrarDialogo(ventana(), loader.getRoot(), "Comprobante");
    }

    // ==================================================================
    // Pestaña INVENTARIO
    // ==================================================================

    // Configura las columnas, los indicadores de estado y la edición del inventario.
    private void configurarTablaInventario() {
        tablaInventario.setItems(productosInventario);
        tablaInventario.setPlaceholder(new Label("No hay productos registrados en el inventario"));
        colInvCodigo.setCellValueFactory(texto(Producto::getCodigo));
        colInvNombre.setCellValueFactory(texto(Producto::getNombre));
        colInvCategoria.setCellValueFactory(texto(Producto::getCategoria));
        colInvPrecio.setCellValueFactory(texto(p -> Dinero.formatear(p.getPrecio())));
        colInvStock.setCellValueFactory(texto(p -> String.valueOf(p.getStock())));
        colInvLote.setCellValueFactory(texto(p -> p instanceof Medicamento ? ((Medicamento) p).getLote() : "—"));
        colInvCaducidad.setCellValueFactory(texto(p -> {
            if (!(p instanceof Medicamento)) {
                return "—";
            }
            Medicamento m = (Medicamento) p;
            String marca = m.estaCaducado() ? "  ✖ CADUCADO"
                    : m.proximoACaducar(ConfiguracionFarmacia.DIAS_AVISO_CADUCIDAD) ? "  ⚠ PRÓXIMO" : "";
            return m.getFechaCaducidad() + marca;
        }));

        // Colorea filas: rojo = caducado, amarillo = poco stock o por caducar
        tablaInventario.setRowFactory(tabla -> new TableRow<>() {
            // Sobrescritura.
            // Colorea la fila según la caducidad o el stock del producto.
            @Override
            protected void updateItem(Producto p, boolean vacio) {
                super.updateItem(p, vacio);
                setStyle("");
                if (vacio || p == null) {
                    return;
                }
                if (p instanceof Medicamento && ((Medicamento) p).estaCaducado()) {
                    setStyle("-fx-background-color: #FEE2E2;");
                } else if (p.estaAgotado() || p.tienePocoStock(ConfiguracionFarmacia.STOCK_MINIMO)
                        || (p instanceof Medicamento
                            && ((Medicamento) p).proximoACaducar(ConfiguracionFarmacia.DIAS_AVISO_CADUCIDAD))) {
                    setStyle("-fx-background-color: #FEF3C7;");
                }
            }
        });
        tablaInventario.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && tablaInventario.getSelectionModel().getSelectedItem() != null) {
                editarProducto();
            }
        });
    }

    // Actualiza la tabla con los productos buscados o próximos a caducar.
    private void refrescarInventario() {
        if (modelo == null) {
            return;
        }
        List<Producto> lista = soloCaducados ? modelo.getCaducadosOProximos()
                : modelo.buscarProductos(txtBuscarInventario.getText(), null);
        productosInventario.setAll(lista);
        tablaInventario.refresh();
    }

    // Alterna el filtro de productos caducados o próximos a caducar.
    private void alternarCaducados() {
        soloCaducados = !soloCaducados;
        btnVerCaducados.setText(soloCaducados ? "Ver todos" : "Ver Caducados / Próximos");
        txtBuscarInventario.setDisable(soloCaducados);
        refrescarInventario();
    }

    // Abre el formulario de alta e informa si se registró el producto.
    private void nuevoProducto() {
        FXMLLoader loader = Vistas.cargar("DialogoProducto");
        DialogoProductoController dlg = loader.getController();
        dlg.prepararAlta(modelo::registrarProducto);
        Vistas.mostrarDialogo(ventana(), loader.getRoot(), "Nuevo producto");
        if (dlg.isGuardado()) {
            Vistas.exito(ventana(), "Producto registrado", "El producto se guardó correctamente.");
        }
    }

    // Abre el formulario de edición del producto seleccionado.
    private void editarProducto() {
        Producto p = tablaInventario.getSelectionModel().getSelectedItem();
        if (p == null) {
            return;
        }
        FXMLLoader loader = Vistas.cargar("DialogoProducto");
        DialogoProductoController dlg = loader.getController();
        dlg.prepararEdicion(p, modelo::guardarCambiosProducto);
        Vistas.mostrarDialogo(ventana(), loader.getRoot(), "Editar producto");
    }

    // Confirma y solicita la baja del producto seleccionado.
    private void darDeBaja() {
        Producto p = tablaInventario.getSelectionModel().getSelectedItem();
        if (p == null) {
            return;
        }
        if (Vistas.confirmar(ventana(), "Dar de baja",
                "¿Dar de baja " + p.getNombre() + "? Ya no aparecerá en el catálogo, pero su historial se conserva.")) {
            ejecutar(() -> modelo.darDeBaja(p.getCodigo()));
        }
    }

    // Abre el diálogo de reposición para buscar y añadir existencias.
    private void reponerStock() {
        FXMLLoader loader = Vistas.cargar("DialogoReponerStock");
        DialogoReponerStockController dlg = loader.getController();
        dlg.setDatos(tablaInventario.getSelectionModel().getSelectedItem(), modelo::buscarProducto,
                (codigo, cantidad) -> modelo.reponerStock(codigo, cantidad, "Reposición de stock"));
        Vistas.mostrarDialogo(ventana(), loader.getRoot(), "Reponer stock");
    }

    // ==================================================================
    // Pestaña CORTE DE CAJA
    // ==================================================================

    // Vincula las ventas y sus columnas a la tabla del corte.
    private void configurarTablaVentas() {
        tablaVentasDia.setItems(ventasDelDia);
        tablaVentasDia.setPlaceholder(new Label("Aún no se registran ventas en esta jornada"));
        colVentaFolio.setCellValueFactory(texto(v -> String.format("%06d", v.getFolio())));
        colVentaHora.setCellValueFactory(texto(v -> v.getFechaHora().format(FORMATO_FECHA_HORA)));
        colVentaMetodo.setCellValueFactory(texto(v -> v.esEfectivo() ? "Efectivo" : "Tarjeta"));
        colVentaSubtotal.setCellValueFactory(texto(v -> Dinero.formatear(v.getSubtotal())));
        colVentaIva.setCellValueFactory(texto(v -> Dinero.formatear(v.getImpuestos())));
        colVentaTotal.setCellValueFactory(texto(v -> Dinero.formatear(v.getTotal())));
    }

    // Actualiza las ventas, los totales y el estado del corte para la fecha elegida.
    private void refrescarCorte() {
        if (modelo == null) {
            return;
        }
        ejecutar(() -> {
            CorteCaja corte = modelo.getCorteDelDia(dpFechaVenta.getValue());
            ventasDelDia.setAll(corte.getVentas());
            lblTotalRecaudado.setText(Dinero.formatear(corte.getTotalGeneral()));
            lblEfectivoTarjeta.setText(Dinero.formatear(corte.getTotalEfectivo()) + " / "
                    + Dinero.formatear(corte.getTotalTarjeta()));
            lblCantidadVentas.setText(String.valueOf(corte.getNumeroVentas()));
            boolean yaHecho = modelo.existeCorte(corte.getFecha());
            btnRealizarCorte.setDisable(yaHecho);
            btnRealizarCorte.setText(yaHecho ? "Corte ya realizado" : "Realizar Corte de Jornada");
        });
    }

    // Busca una venta por folio o restaura el corte si el campo está vacío.
    private void buscarVentas() {
        String texto = txtBuscarFolio.getText().trim();
        if (texto.isEmpty()) {
            refrescarCorte();
            return;
        }
        try {
            long folio = Long.parseLong(texto);
            Optional<ResumenVenta> venta = modelo.buscarVentaPorFolio(folio);
            if (venta.isPresent()) {
                ventasDelDia.setAll(venta.get());
            } else {
                ventasDelDia.clear();
                Vistas.aviso(ventana(), "No existe la venta con folio " + folio + ".");
            }
        } catch (NumberFormatException e) {
            Vistas.aviso(ventana(), "El folio debe ser un número.");
        } catch (FarmaciaException e) {
            Vistas.error(ventana(), e.getMessage());
        }
    }

    // Abre y confirma el corte de caja de la fecha seleccionada.
    private void realizarCorte() {
        try {
            CorteCaja corte = modelo.getCorteDelDia(dpFechaVenta.getValue());
            if (corte.getNumeroVentas() == 0) {
                Vistas.aviso(ventana(), "No hay ventas en la fecha seleccionada.");
                return;
            }
            CorteCaja[] realizado = new CorteCaja[1];
            FXMLLoader loader = Vistas.cargar("DialogoCorte");
            DialogoCorteController dlg = loader.getController();
            dlg.setDatos(corte, modelo.getUsuarioActual(),
                    contado -> realizado[0] = modelo.realizarCorte(corte.getFecha(), contado));
            Vistas.mostrarDialogo(ventana(), loader.getRoot(), "Corte de caja");
            if (realizado[0] != null) {
                Vistas.exito(ventana(), "Corte realizado", "Corte del " + realizado[0].getFecha()
                        + " guardado. Diferencia: " + Dinero.formatear(realizado[0].getDiferencia()));
            }
        } catch (FarmaciaException e) {
            Vistas.error(ventana(), e.getMessage());
        }
    }

    // ==================================================================
    // Pestaña MOVIMIENTOS
    // ==================================================================

    // Vincula el historial y sus columnas a la tabla de movimientos.
    private void configurarTablaMovimientos() {
        tablaMovimientos.setItems(movimientos);
        tablaMovimientos.setPlaceholder(new Label("No hay movimientos registrados en el historial"));
        colMovFecha.setCellValueFactory(texto(m -> m.getFechaHora().format(FORMATO_FECHA_HORA)));
        colMovTipo.setCellValueFactory(texto(m -> m.getTipo().name()));
        colMovProducto.setCellValueFactory(texto(m -> m.getCodigoProducto() + " - "
                + (m.getNombreProducto() == null ? "" : m.getNombreProducto())));
        colMovCantidad.setCellValueFactory(texto(m ->
                (m.getTipo() == TipoMovimiento.ENTRADA ? "+" : "-") + m.getCantidad()));
        colMovMotivo.setCellValueFactory(texto(MovimientoInventario::getMotivo));
    }

    // Actualiza el historial según el texto y el tipo de movimiento seleccionados.
    private void refrescarMovimientos() {
        if (modelo == null) {
            return;
        }
        String filtro = cmbFiltroTipoMov.getValue();
        TipoMovimiento tipo = (filtro == null || filtro.equals("Todos")) ? null : TipoMovimiento.desdeTexto(filtro);
        ejecutar(() -> movimientos.setAll(modelo.getMovimientos(txtBuscarMovimiento.getText(), tipo)));
    }

    // ==================================================================
    // Sesión y utilidades
    // ==================================================================

    // Confirma la salida si hay una venta y vuelve a la pantalla de inicio de sesión.
    private void cerrarSesion() {
        if (!modelo.getVentaActual().estaVacia()
                && !Vistas.confirmar(ventana(), "Cerrar sesión", "Hay una venta en curso que se cancelará. ¿Continuar?")) {
            return;
        }
        modelo.quitarObservador(this);   // esta ventana deja de escuchar al modelo
        modelo.cerrarSesion();
        FXMLLoader loader = Vistas.cargar("Login");
        LoginController login = loader.getController();
        login.inicializar(modelo, ventana);
        // Objeto Scene que contiene la vista de inicio de sesión.
        ventana.setScene(new Scene(loader.getRoot(), 1000, 680));
        ventana.setTitle(ConfiguracionFarmacia.NOMBRE_FARMACIA);
        ventana.centerOnScreen();
    }

    /**
     * Ejecuta una acción del modelo atrapando las excepciones de negocio para
     * mostrarlas en pantalla. Así ningún error de regla cierra el programa.
     */
    private void ejecutar(Runnable accion) {
        try {
            accion.run();
        } catch (FarmaciaException e) {
            Vistas.error(ventana(), e.getMessage());
        }
    }

    // Obtiene la ventana principal o la ventana asociada a la tabla del ticket.
    private Window ventana() {
        return ventana != null ? ventana : (tablaTicket.getScene() == null ? null : tablaTicket.getScene().getWindow());
    }

    /** Convierte una función "objeto -> texto" en el formato que necesita una columna de tabla. */
    private static <T> javafx.util.Callback<TableColumn.CellDataFeatures<T, String>, ObservableValue<String>>
            texto(Function<T, String> extractor) {
        return datos -> new SimpleStringProperty(extractor.apply(datos.getValue()));
    }
}
