package modelo;

import config.ConfiguracionFarmacia;
import excepciones.DatoInvalidoException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import modelo.inventario.Inventario;
import modelo.inventario.MovimientoInventario;
import modelo.inventario.TipoMovimiento;
import modelo.pagos.MetodoPago;
import modelo.productos.Presentacion;
import modelo.productos.Producto;
import modelo.productos.TipoProducto;
import modelo.ventas.CorteCaja;
import modelo.ventas.DetalleVenta;
import modelo.ventas.FormateadorTicket;
import modelo.ventas.GeneradorFolios;
import modelo.ventas.RecetaMedica;
import modelo.ventas.ResumenVenta;
import modelo.ventas.Venta;
import persistencia.RepositorioCortes;
import persistencia.RepositorioMovimientos;
import persistencia.RepositorioProductos;
import persistencia.RepositorioVentas;

/**
 * EL MODELO del MVC (la "fachada" del negocio).
 *
 * Los controladores SOLO hablan con esta clase. Ella coordina el inventario
 * en memoria, la venta actual y los repositorios de la base de datos, y
 * avisa a los observadores (la vista) cada vez que algo cambia.
 *
 * Nota: aquí NO hay ni un solo import de JavaFX. El modelo funciona igual
 * desde una prueba de consola que desde la interfaz gráfica.
 */
public class FarmaciaModelo extends SujetoObservable {
    // Hija de SujetoObservable: hereda agregarObservador, quitarObservador y notificar para emitir cambios.
    // Encapsulamiento: el estado y las dependencias son privados y se gestionan mediante operaciones del modelo.

    // Composición: FarmaciaModelo contiene y crea su Inventario privado; controla su ciclo de vida.
    private final Inventario inventario = new Inventario();
    // Agregación: FarmaciaModelo usa repositorios y formateador recibidos desde fuera; pueden existir por separado.
    private final RepositorioProductos repoProductos;
    private final RepositorioVentas repoVentas;
    private final RepositorioMovimientos repoMovimientos;
    private final RepositorioCortes repoCortes;
    private final FormateadorTicket formateador;

    // Agregación: mantiene la venta activa, que también puede crearse y utilizarse fuera del modelo.
    private Venta ventaActual = new Venta();
    private String usuarioActual;

    /**
     * Las dependencias llegan por el constructor (INYECCIÓN DE DEPENDENCIAS):
     * el modelo recibe INTERFACES, no clases SQLite concretas. Así una prueba
     * podría pasarle repositorios falsos sin cambiar nada aquí.
     */
    // Constructor que recibe y guarda las dependencias de inventario, ventas, cortes y tickets.
    public FarmaciaModelo(RepositorioProductos repoProductos, RepositorioVentas repoVentas,
                          RepositorioMovimientos repoMovimientos, RepositorioCortes repoCortes,
                          FormateadorTicket formateador) {
        this.repoProductos = repoProductos;
        this.repoVentas = repoVentas;
        this.repoMovimientos = repoMovimientos;
        this.repoCortes = repoCortes;
        this.formateador = formateador;
    }

    /** Carga el catálogo desde la BD y sincroniza el generador de folios. */
    public void iniciar() {
        inventario.cargar(repoProductos.listarActivos());
        GeneradorFolios.inicializar(repoVentas.obtenerUltimoFolio());
        notificar(EventoModelo.INVENTARIO, EventoModelo.VENTAS, EventoModelo.MOVIMIENTOS);
    }

    // ==================================================================
    // Sesión
    // ==================================================================

    // Valida las credenciales e inicia la sesión del usuario.
    public void iniciarSesion(String usuario, String password) {
        if (usuario == null || usuario.isBlank() || password == null || password.isBlank()) {
            throw new DatoInvalidoException("Escribe usuario y contraseña.");
        }
        if (!usuario.trim().equalsIgnoreCase(ConfiguracionFarmacia.USUARIO_ADMIN)
                || !password.equals(ConfiguracionFarmacia.PASSWORD_ADMIN)) {
            throw new DatoInvalidoException("Usuario o contraseña incorrectos.");
        }
        this.usuarioActual = usuario.trim().toLowerCase();
    }

    // Cierra la sesión, reinicia la venta y notifica el cambio del carrito.
    public void cerrarSesion() {
        ventaActual = new Venta();
        usuarioActual = null;
        notificar(EventoModelo.CARRITO);
    }

    // Devuelve el usuario actual o indica que no hay sesión.
    public String getUsuarioActual() {
        return usuarioActual == null ? "sin sesión" : usuarioActual;
    }

    // ==================================================================
    // Productos e inventario
    // ==================================================================

    // Devuelve los productos del inventario.
    public List<Producto> getProductos() {
        return inventario.listar();
    }

    // Busca productos por texto y categoría.
    public List<Producto> buscarProductos(String texto, TipoProducto categoria) {
        return inventario.buscar(texto, categoria);
    }

    // Devuelve los medicamentos caducados o próximos a caducar.
    public List<Producto> getCaducadosOProximos() {
        return inventario.caducadosOProximos(ConfiguracionFarmacia.DIAS_AVISO_CADUCIDAD);
    }

    // Busca un producto por su código.
    public Producto buscarProducto(String codigo) {
        return inventario.buscarPorCodigo(codigo);
    }

    /** Alta de producto: se guarda en la BD y después en memoria. */
    public void registrarProducto(Producto producto) {
        if (inventario.existe(producto.getCodigo())) {
            throw new DatoInvalidoException("Ya existe un producto con el código " + producto.getCodigo() + ".");
        }
        repoProductos.guardar(producto, usuarioActual);
        inventario.agregar(producto);
        notificar(EventoModelo.INVENTARIO, EventoModelo.MOVIMIENTOS);
    }

    /**
     * Guarda cambios de nombre, precio, lote, etc. El controlador ya modificó
     * el objeto con sus setters (que validan). Si la BD falla, se recarga el
     * catálogo para no quedarnos con datos que no se guardaron.
     */
    public void guardarCambiosProducto(Producto producto) {
        try {
            repoProductos.actualizar(producto);
        } catch (RuntimeException e) {
            inventario.cargar(repoProductos.listarActivos());
            notificar(EventoModelo.INVENTARIO);
            throw e;
        }
        notificar(EventoModelo.INVENTARIO, EventoModelo.CARRITO);
    }

    // Repone el stock, registra el movimiento y notifica los cambios.
    public void reponerStock(String codigo, int cantidad, String motivo) {
        if (cantidad <= 0) {
            throw new DatoInvalidoException("La cantidad a reponer debe ser mayor a cero.");
        }
        Producto p = inventario.buscarPorCodigo(codigo);
        String texto = (motivo == null || motivo.isBlank()) ? "Reposición de stock" : motivo;
        // Objeto MovimientoInventario que registra la reposición en el historial.
        MovimientoInventario mov = new MovimientoInventario(p.getCodigo(), p.getNombre(),
                TipoMovimiento.ENTRADA, cantidad, texto + " • " + getUsuarioActual());

        repoProductos.ajustarStock(p.getCodigo(), p.getStock() + cantidad, mov);   // 1) BD
        p.aumentarStock(cantidad);                                                 // 2) memoria
        notificar(EventoModelo.INVENTARIO, EventoModelo.MOVIMIENTOS);
    }

    /** Baja lógica: el producto se marca inactivo, no se borra (conserva el historial). */
    public void darDeBaja(String codigo) {
        Producto p = inventario.buscarPorCodigo(codigo);
        if (ventaActual.unidadesEnCarrito(p) > 0) {
            throw new DatoInvalidoException("Quita " + p.getNombre() + " del ticket antes de darlo de baja.");
        }
        MovimientoInventario mov = null;
        if (p.getStock() > 0) {
            // Objeto MovimientoInventario que registra el ajuste de stock de la baja.
            mov = new MovimientoInventario(p.getCodigo(), p.getNombre(), TipoMovimiento.AJUSTE,
                    p.getStock(), "Baja de producto • " + getUsuarioActual());
        }
        repoProductos.darDeBaja(p.getCodigo(), mov);
        inventario.quitar(p.getCodigo());
        notificar(EventoModelo.INVENTARIO, EventoModelo.MOVIMIENTOS);
    }

    // ==================================================================
    // Carrito / venta actual
    // ==================================================================

    // Devuelve la venta actual.
    public Venta getVentaActual() {
        return ventaActual;
    }

    // Agrega un producto al carrito y notifica el cambio.
    public void agregarAlCarrito(Producto producto, int cantidad, Presentacion presentacion, RecetaMedica receta) {
        ventaActual.agregarProducto(producto, cantidad, presentacion, receta);
        notificar(EventoModelo.CARRITO);
    }

    // Quita un detalle del carrito y notifica el cambio.
    public void quitarDelCarrito(DetalleVenta detalle) {
        ventaActual.quitarDetalle(detalle);
        notificar(EventoModelo.CARRITO);
    }

    // Descarta la venta actual y notifica el cambio del carrito.
    public void cancelarVenta() {
        // Objeto Venta nuevo que reemplaza el carrito cancelado.
        ventaActual = new Venta();
        notificar(EventoModelo.CARRITO);
    }

    /**
     * Cobra la venta actual. Pasos:
     *  1) pedir folio al generador (contador estático),
     *  2) confirmar la venta (valida el pago),
     *  3) guardar Ticket en la Base de datos en una sola transacción,
     *  4) descontar stock en memoria y empezar una venta nueva.
     * Si algo falla, el carrito se conserva para poder intentar de nuevo.
     */

    public Venta confirmarVenta(MetodoPago pago) {
        if (ventaActual.estaVacia()) {
            throw new DatoInvalidoException("Agrega al menos un producto antes de cobrar.");
        }
        Venta venta = ventaActual;
        long folio = GeneradorFolios.siguiente();
        try {
            venta.confirmar(folio, pago);
            repoVentas.guardar(venta, getUsuarioActual());
        } catch (RuntimeException e) {
            // Regresamos el folio y reabrimos el carrito sin perder los productos
            try {
                GeneradorFolios.inicializar(repoVentas.obtenerUltimoFolio());
            } catch (RuntimeException ignorada) {
                // Si la BD tampoco responde aquí, conservamos el folio actual.
            }
            if (venta.isConfirmada()) {
                ventaActual = venta.reabrir();
            }
            throw e;
        }

        for (DetalleVenta d : venta.getDetalles()) {
            d.getProducto().descontarStock(d.getUnidadesADescontar());
        }
        ventaActual = new Venta();
        notificar(EventoModelo.CARRITO, EventoModelo.INVENTARIO, EventoModelo.VENTAS, EventoModelo.MOVIMIENTOS);
        return venta;
    }

    // Genera el texto del ticket de la venta.
    public String generarTicket(Venta venta) {
        return formateador.formatear(venta);
    }

    // ==================================================================
    // Ventas y corte de caja
    // ==================================================================

    // Crea el corte con las ventas de la fecha indicada o de hoy.
    public CorteCaja getCorteDelDia(LocalDate fecha) {
        LocalDate dia = fecha == null ? LocalDate.now() : fecha;
        return new CorteCaja(dia, repoVentas.listarPorFecha(dia));
    }

    // Busca el resumen de una venta por folio.
    public Optional<ResumenVenta> buscarVentaPorFolio(long folio) {
        return repoVentas.buscarPorFolio(folio);
    }

    // Indica si existe un corte para la fecha.
    public boolean existeCorte(LocalDate fecha) {
        return repoCortes.existeCorte(fecha);
    }

    // Valida, guarda y devuelve el corte de caja de la fecha.
    public CorteCaja realizarCorte(LocalDate fecha, double efectivoContado) {
        LocalDate dia = fecha == null ? LocalDate.now() : fecha;
        if (repoCortes.existeCorte(dia)) {
            throw new DatoInvalidoException("Ya se realizó el corte del " + dia + ".");
        }
        CorteCaja corte = getCorteDelDia(dia);
        if (corte.getNumeroVentas() == 0) {
            throw new DatoInvalidoException("No hay ventas registradas el " + dia + ".");
        }
        corte.registrarEfectivoContado(efectivoContado);
        repoCortes.guardar(corte, getUsuarioActual());
        notificar(EventoModelo.VENTAS);
        return corte;
    }

    // ==================================================================
    // Historial de movimientos
    // ==================================================================

    // Filtra el historial de movimientos por texto y tipo.
    public List<MovimientoInventario> getMovimientos(String texto, TipoMovimiento tipo) {
        String t = texto == null ? "" : texto.trim().toLowerCase();
        List<MovimientoInventario> resultado = new ArrayList<>();
        for (MovimientoInventario m : repoMovimientos.listarTodos()) {
            boolean coincideTipo = tipo == null || m.getTipo() == tipo;
            boolean coincideTexto = t.isEmpty()
                    || m.getCodigoProducto().toLowerCase().contains(t)
                    || (m.getNombreProducto() != null && m.getNombreProducto().toLowerCase().contains(t))
                    || m.getMotivo().toLowerCase().contains(t);
            if (coincideTipo && coincideTexto) {
                resultado.add(m);
            }
        }
        return resultado;
    }
}
