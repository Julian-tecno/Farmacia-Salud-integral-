package pruebas;

import excepciones.DatoInvalidoException;
import excepciones.PagoInvalidoException;
import excepciones.ProductoCaducadoException;
import excepciones.RecetaInvalidaException;
import excepciones.StockInsuficienteException;
import java.io.File;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import modelo.EventoModelo;
import modelo.FarmaciaModelo;
import modelo.inventario.MovimientoInventario;
import modelo.inventario.TipoMovimiento;
import modelo.pagos.PagoEfectivo;
import modelo.pagos.PagoTarjeta;
import modelo.productos.MaterialCuracion;
import modelo.productos.MedicamentoVentaLibre;
import modelo.productos.Presentacion;
import modelo.productos.Producto;
import modelo.productos.TipoProducto;
import modelo.ventas.CorteCaja;
import modelo.ventas.FormateadorTicketTexto;
import modelo.ventas.GeneradorFolios;
import modelo.ventas.RecetaMedica;
import modelo.ventas.Venta;
import persistencia.ConexionBD;
import persistencia.RepositorioCortesSQLite;
import persistencia.RepositorioMovimientosSQLite;
import persistencia.RepositorioProductosSQLite;
import persistencia.RepositorioVentasSQLite;

/**
 * Pruebas automáticas del BACKEND (sin interfaz gráfica).
 *
 * Usa una base de datos aparte (prueba_farmacia.db) que se borra al inicio,
 * así nunca toca los datos reales de farmacia.db.
 *
 * Ejecutar: botón "Run" sobre este archivo en VS Code, o ver el manual técnico.
 * Al final imprime cuántas pruebas pasaron y termina con código 1 si alguna falló.
 */
public class PruebaBackend {
    // Encapsulamiento: mantiene privados los contadores y objetos auxiliares de la ejecución de pruebas.

    private static final String ARCHIVO_PRUEBA = "prueba_farmacia.db";

    private static int pasaron = 0;
    private static int fallaron = 0;

    private static ConexionBD conexion;
    private static FarmaciaModelo modelo;

    // Prepara una base de pruebas, ejecuta las comprobaciones y comunica el resultado.
    public static void main(String[] args) throws Exception {
        new File(ARCHIVO_PRUEBA).delete();
        conexion = new ConexionBD(ARCHIVO_PRUEBA);
        conexion.inicializar();
        modelo = crearModelo();
        modelo.iniciarSesion("admin", "1234");

        titulo("1. Base de datos y catálogo inicial");
        verificar(modelo.getProductos().size() == 10, "Se cargan los 10 productos de ejemplo");
        verificar(GeneradorFolios.getUltimoFolio() == 0, "El generador de folios inicia en 0");
        verificar(contarFilas("movimiento_inventario") == 10, "Hay 10 movimientos de 'Inventario inicial'");

        titulo("2. Encapsulamiento: los setters validan");
        Producto paracetamol = modelo.buscarProducto("7501");
        esperarExcepcion(DatoInvalidoException.class, () -> paracetamol.setPrecio(0), "Precio 0 se rechaza");
        esperarExcepcion(DatoInvalidoException.class, () -> paracetamol.setPrecio(-5), "Precio negativo se rechaza");
        esperarExcepcion(DatoInvalidoException.class, () -> paracetamol.setNombre("   "), "Nombre vacío se rechaza");
        esperarExcepcion(DatoInvalidoException.class, () -> paracetamol.setStock(-1), "Stock negativo se rechaza");
        esperarExcepcion(DatoInvalidoException.class,
                () -> new MaterialCuracion("X1", "Prueba", 10, 5, 10, 0), "Empaque sin precio se rechaza");
        esperarExcepcion(DatoInvalidoException.class, () -> modelo.iniciarSesion("admin", "mala"),
                "Contraseña incorrecta se rechaza");

        titulo("3. Polimorfismo: impuestos y presentaciones");
        Producto alcohol = modelo.buscarProducto("7702");
        // (Polimorfismo)
        verificar(paracetamol.getCalculadoraImpuesto().getTasa() == 0.0, "Medicamento -> tasa 0 %");
        // (Polimorfismo)
        verificar(alcohol.getCalculadoraImpuesto().getTasa() == 0.16, "Material de curación -> IVA 16 %");
        verificar(paracetamol.getCategoria().equals("Venta Libre"), "getCategoria() de venta libre");
        // (Polimorfismo)
        verificar(modelo.buscarProducto("7601").requiereReceta(), "Controlado requiere receta");
        // (Polimorfismo)
        verificar(!paracetamol.requiereReceta(), "Venta libre NO requiere receta");
        verificar(modelo.buscarProductos("", TipoProducto.CURACION).size() == 4, "Filtro por categoría (4 de curación)");
        verificar(modelo.buscarProductos("amox", null).size() == 1, "Búsqueda por texto 'amox'");
        verificar(modelo.getCaducadosOProximos().size() == 2, "Caducados o próximos: Omeprazol y Loratadina");

        titulo("4. Observer: el modelo avisa a sus observadores");
        List<EventoModelo> recibidos = new ArrayList<>();
        modelo.agregarObservador(recibidos::add);

        titulo("5. Carrito y reglas de negocio");
        modelo.agregarAlCarrito(paracetamol, 2, Presentacion.PIEZA, null);
        verificar(recibidos.contains(EventoModelo.CARRITO), "Al agregar llegó el evento CARRITO");
        modelo.agregarAlCarrito(paracetamol, 1, Presentacion.PIEZA, null);
        Venta carrito = modelo.getVentaActual();
        verificar(carrito.getDetalles().size() == 1 && carrito.getDetalles().get(0).getCantidad() == 3,
                "El mismo producto se junta en un renglón (cantidad 3)");
        verificar(carrito.getSubtotal() == 135.0 && carrito.getImpuestos() == 0.0, "Subtotal $135, IVA $0");

        Producto amoxicilina = modelo.buscarProducto("7601");
        esperarExcepcion(RecetaInvalidaException.class,
                () -> modelo.agregarAlCarrito(amoxicilina, 1, Presentacion.PIEZA, null), "Controlado sin receta se rechaza");
        esperarExcepcion(RecetaInvalidaException.class,
                () -> new RecetaMedica("Dra. Ana López", "12AB", "R-1"), "Cédula con letras se rechaza");
        modelo.agregarAlCarrito(amoxicilina, 1, Presentacion.PIEZA,
                new RecetaMedica("Dra. Ana López", "1234567", "r-100"));
        verificar(carrito.getDetalles().size() == 2, "Controlado con receta válida se agrega");

        esperarExcepcion(ProductoCaducadoException.class,
                () -> modelo.agregarAlCarrito(modelo.buscarProducto("7504"), 1, Presentacion.PIEZA, null),
                "Medicamento caducado no se puede vender");
        esperarExcepcion(StockInsuficienteException.class,
                () -> modelo.agregarAlCarrito(modelo.buscarProducto("7704"), 4, Presentacion.PIEZA, null),
                "Pedir 4 vendas con stock 3 se rechaza");
        esperarExcepcion(DatoInvalidoException.class,
                () -> modelo.agregarAlCarrito(paracetamol, 1, Presentacion.EMPAQUE, null),
                "Medicamento por empaque se rechaza");
        esperarExcepcion(DatoInvalidoException.class,
                () -> modelo.agregarAlCarrito(paracetamol, 0, Presentacion.PIEZA, null), "Cantidad 0 se rechaza");

        Producto gasas = modelo.buscarProducto("7701");
        modelo.agregarAlCarrito(gasas, 1, Presentacion.EMPAQUE, null);
        verificar(carrito.unidadesEnCarrito(gasas) == 10, "1 empaque de gasas = 10 piezas");
        verificar(carrito.getTotal() == 135.0 + 120.0 + 50.0 + 8.0, "Total con IVA de las gasas = $313.00");

        titulo("6. Cobro con efectivo");
        esperarExcepcion(PagoInvalidoException.class,
                () -> modelo.confirmarVenta(new PagoEfectivo(100)), "Efectivo insuficiente se rechaza");
        verificar(!modelo.getVentaActual().estaVacia() && !modelo.getVentaActual().isConfirmada(),
                "Tras el error el carrito sigue intacto");
        verificar(GeneradorFolios.getUltimoFolio() == 0, "El folio no se 'gasta' si el pago falla");

        recibidos.clear();
        Venta venta1 = modelo.confirmarVenta(new PagoEfectivo(500));
        verificar(venta1.getFolio() == 1, "La primera venta recibe el folio 1");
        verificar(venta1.getPago().getCambio() == 187.0, "Cambio correcto: $187.00");
        verificar(modelo.getVentaActual().estaVacia(), "Se inicia un carrito nuevo");
        verificar(paracetamol.getStock() == 37, "Stock en memoria: 40 - 3 = 37");
        verificar(gasas.getStock() == 90, "Stock de gasas: 100 - 10 = 90");
        verificar(stockEnBD("7501") == 37, "Stock en la BD también es 37");
        verificar(contarFilas("detalle_venta") == 3, "Se guardaron 3 renglones");
        verificar(contarFilas("receta") == 1, "Se guardó la receta");
        verificar(modelo.getMovimientos("", TipoMovimiento.SALIDA).size() == 3, "3 movimientos de SALIDA");
        verificar(recibidos.contains(EventoModelo.INVENTARIO) && recibidos.contains(EventoModelo.VENTAS),
                "La vista recibió INVENTARIO y VENTAS");
        String ticket = modelo.generarTicket(venta1);
        verificar(ticket.contains("Folio: 000001") && ticket.contains("$313.00"), "El ticket tiene folio y total");
        esperarExcepcion(DatoInvalidoException.class,
                () -> venta1.agregarProducto(paracetamol, 1, Presentacion.PIEZA, null), "Venta cobrada ya no se modifica");

        titulo("7. Cobro con tarjeta");
        esperarExcepcion(PagoInvalidoException.class, () -> new PagoTarjeta("12a4", "AUT1"), "Tarjeta con letras se rechaza");
        esperarExcepcion(PagoInvalidoException.class, () -> new PagoTarjeta("1234", " "), "Autorización vacía se rechaza");
        modelo.agregarAlCarrito(alcohol, 2, Presentacion.PIEZA, null);
        Venta venta2 = modelo.confirmarVenta(new PagoTarjeta("4321", "A99881"));
        verificar(venta2.getFolio() == 2, "Segunda venta: folio 2");
        verificar(venta2.getTotal() == 74.24, "2 alcoholes: $64 + IVA $10.24 = $74.24");

        titulo("8. Transacción: si algo falla, no se guarda NADA");
        Producto ibuprofeno = modelo.buscarProducto("7502");
        modelo.agregarAlCarrito(ibuprofeno, 5, Presentacion.PIEZA, null);
        ejecutarSQL("UPDATE producto SET stock = 2 WHERE codigo = '7502'");   // simulamos otra caja
        int ventasAntes = contarFilas("venta");
        int movsAntes = contarFilas("movimiento_inventario");
        esperarExcepcion(StockInsuficienteException.class,
                () -> modelo.confirmarVenta(new PagoEfectivo(1000)), "La BD detecta stock insuficiente");
        verificar(contarFilas("venta") == ventasAntes, "No se insertó la venta (rollback)");
        verificar(contarFilas("movimiento_inventario") == movsAntes, "No se insertaron movimientos (rollback)");
        verificar(GeneradorFolios.getUltimoFolio() == 2, "El folio regresa a 2");
        verificar(!modelo.getVentaActual().estaVacia() && !modelo.getVentaActual().isConfirmada(),
                "El carrito se reabre para corregir");
        modelo.cancelarVenta();
        ejecutarSQL("UPDATE producto SET stock = 30 WHERE codigo = '7502'");

        titulo("9. Inventario: reponer, alta y baja");
        modelo.reponerStock("7704", 20, "Compra a proveedor");
        verificar(modelo.buscarProducto("7704").getStock() == 23 && stockEnBD("7704") == 23, "Reponer: 3 + 20 = 23");
        esperarExcepcion(DatoInvalidoException.class, () -> modelo.reponerStock("7704", 0, null), "Reponer 0 se rechaza");

        modelo.registrarProducto(new MedicamentoVentaLibre("7505", "Naproxeno 250 mg", 49.9, 12,
                "NAP01", LocalDate.now().plusYears(1)));
        verificar(modelo.getProductos().size() == 11, "Alta de producto nuevo");
        esperarExcepcion(DatoInvalidoException.class,
                () -> modelo.registrarProducto(new MedicamentoVentaLibre("7505", "Repetido", 10, 1, "L", LocalDate.now())),
                "Código duplicado se rechaza");

        modelo.darDeBaja("7505");
        verificar(modelo.getProductos().size() == 10, "Baja lógica: ya no aparece en el catálogo");
        verificar(contarFilas("producto") == 11, "...pero sigue en la BD (activo = 0)");
        List<MovimientoInventario> ajustes = modelo.getMovimientos("7505", TipoMovimiento.AJUSTE);
        verificar(ajustes.size() == 1 && ajustes.get(0).getCantidad() == 12, "Se registró el AJUSTE de 12 piezas");

        titulo("10. Corte de caja");
        CorteCaja corte = modelo.getCorteDelDia(LocalDate.now());
        verificar(corte.getNumeroVentas() == 2, "2 ventas hoy");
        verificar(corte.getTotalEfectivo() == 313.0 && corte.getTotalTarjeta() == 74.24, "Efectivo $313, tarjeta $74.24");
        CorteCaja hecho = modelo.realizarCorte(LocalDate.now(), 300);
        verificar(hecho.getDiferencia() == -13.0, "Faltan $13.00 (diferencia negativa)");
        esperarExcepcion(DatoInvalidoException.class,
                () -> modelo.realizarCorte(LocalDate.now(), 313), "No se permite un segundo corte el mismo día");
        verificar(modelo.buscarVentaPorFolio(2).isPresent(), "Buscar venta por folio");

        titulo("11. Reinicio del programa: los folios continúan");
        FarmaciaModelo otroModelo = crearModelo();
        verificar(otroModelo.getProductos().size() == 10, "El catálogo se recarga desde la BD");
        verificar(GeneradorFolios.getUltimoFolio() == 2, "El generador continúa en 2");
        verificar(otroModelo.buscarProducto("7501").getStock() == 37, "El stock guardado se conserva");

        System.out.println();
        System.out.println("==============================================");
        System.out.printf("RESULTADO: %d pruebas pasaron, %d fallaron%n", pasaron, fallaron);
        System.out.println("==============================================");
        System.exit(fallaron == 0 ? 0 : 1);
    }

    // ------------------------------------------------------------------
    // Pequeña infraestructura auxiliar de pruebas
    // ------------------------------------------------------------------

    // Objeto FarmaciaModelo de prueba, configurado con repositorios y formateador.
    private static FarmaciaModelo crearModelo() {
        FarmaciaModelo m = new FarmaciaModelo(
                new RepositorioProductosSQLite(conexion),
                new RepositorioVentasSQLite(conexion),
                new RepositorioMovimientosSQLite(conexion),
                new RepositorioCortesSQLite(conexion),
                new FormateadorTicketTexto());
        m.iniciar();
        return m;
    }

    // Imprime el encabezado de una sección de pruebas.
    private static void titulo(String texto) {
        System.out.println();
        System.out.println("--- " + texto + " ---");
    }

    // Registra e imprime si una comprobación pasó o falló.
    private static void verificar(boolean condicion, String descripcion) {
        if (condicion) {
            pasaron++;
            System.out.println("  [OK]    " + descripcion);
        } else {
            fallaron++;
            System.out.println("  [FALLO] " + descripcion);
        }
    }

    /** Pasa si el código lanza EXACTAMENTE el tipo de excepción esperado. */
    private static void esperarExcepcion(Class<? extends Throwable> esperada, Runnable codigo, String descripcion) {
        try {
            codigo.run();
            verificar(false, descripcion + " (no lanzó " + esperada.getSimpleName() + ")");
        } catch (Throwable t) {
            boolean ok = esperada.isInstance(t);
            verificar(ok, descripcion + (ok ? " -> " + t.getMessage()
                    : " (lanzó " + t.getClass().getSimpleName() + ": " + t.getMessage() + ")"));
        }
    }

    // Cuenta las filas de la tabla indicada en la base de pruebas.
    private static int contarFilas(String tabla) {
        try (Connection c = conexion.obtener(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tabla)) {
            return rs.getInt(1);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // Consulta el stock guardado para el código de producto indicado.
    private static int stockEnBD(String codigo) {
        try (Connection c = conexion.obtener(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT stock FROM producto WHERE codigo = '" + codigo + "'")) {
            return rs.getInt(1);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // Ejecuta una instrucción SQL sobre la base de pruebas.
    private static void ejecutarSQL(String sql) {
        try (Connection c = conexion.obtener(); Statement st = c.createStatement()) {
            st.execute(sql);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
