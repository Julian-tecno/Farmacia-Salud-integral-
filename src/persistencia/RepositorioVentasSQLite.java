package persistencia;

import excepciones.PersistenciaException;
import excepciones.StockInsuficienteException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import modelo.inventario.MovimientoInventario;
import modelo.inventario.TipoMovimiento;
import modelo.pagos.MetodoPago;
import modelo.pagos.PagoTarjeta;
import modelo.productos.Presentacion;
import modelo.ventas.DetalleVenta;
import modelo.ventas.RecetaMedica;
import modelo.ventas.ResumenVenta;
import modelo.ventas.Venta;

/** Implementación SQLite de RepositorioVentas. */
public class RepositorioVentasSQLite implements RepositorioVentas {
    // Implementa la interfaz RepositorioVentas.
    // Encapsulamiento: protege la conexión y la usa internamente al guardar y consultar ventas.

    // Agregación: el repositorio recibe una conexión compartida que existe independientemente de él.
    private final ConexionBD conexion;

    // Constructor que recibe la conexión compartida para guardar y consultar ventas.
    public RepositorioVentasSQLite(ConexionBD conexion) {
        this.conexion = conexion;
    }

    // Sobrescritura.
    /**
     * TRANSACCIÓN: todas las instrucciones usan la MISMA conexión con
     * autoCommit apagado. Solo al final se hace commit(). Si cualquier paso
     * falla (por ejemplo, otro equipo vendió el último producto) se hace
     * rollback() y la base de datos queda exactamente como estaba.
     */
    @Override
    public void guardar(Venta venta, String usuario) {
        if (!venta.isConfirmada()) {
            throw new IllegalStateException("Solo se guardan ventas confirmadas.");
        }
        Connection c = null;
        try {
            c = conexion.obtener();
            c.setAutoCommit(false);

            insertarEncabezado(c, venta, usuario);
            for (DetalleVenta d : venta.getDetalles()) {
                insertarDetalle(c, venta.getFolio(), d);
                descontarStock(c, d);
                if (d.getReceta() != null) {
                    insertarReceta(c, venta.getFolio(), d);
                }
                RepositorioMovimientosSQLite.insertar(c, new MovimientoInventario(
                        d.getProducto().getCodigo(), d.getProducto().getNombre(), TipoMovimiento.SALIDA,
                        d.getUnidadesADescontar(), "Venta folio " + venta.getFolio() + " • " + usuario));
            }

            c.commit();
        } catch (SQLException e) {
            ConexionBD.deshacer(c);
            throw new PersistenciaException("No se pudo guardar la venta " + venta.getFolio()
                    + ". No se descontó nada del inventario.", e);
        } catch (RuntimeException e) {
            ConexionBD.deshacer(c);
            throw e;
        } finally {
            ConexionBD.cerrar(c);
        }
    }

    // Inserta los datos generales y de pago de la venta en la conexión indicada.
    private void insertarEncabezado(Connection c, Venta v, String usuario) throws SQLException {
        String sql = "INSERT INTO venta (folio, fecha, subtotal, impuestos, total, metodo_pago, "
                   + "monto_recibido, cambio, ultimos4, autorizacion, cajero) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        MetodoPago pago = v.getPago();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, v.getFolio());
            ps.setString(2, FechasBD.aTexto(v.getFechaHora()));
            ps.setDouble(3, v.getSubtotal());
            ps.setDouble(4, v.getImpuestos());
            ps.setDouble(5, v.getTotal());
            // (Polimorfismo)
            ps.setString(6, pago.getCodigoBD());
            // (Polimorfismo)
            ps.setDouble(7, pago.getMontoRecibido());
            // (Polimorfismo)
            ps.setDouble(8, pago.getCambio());
            if (pago instanceof PagoTarjeta) {
                PagoTarjeta t = (PagoTarjeta) pago;
                ps.setString(9, t.getUltimos4());
                ps.setString(10, t.getAutorizacion());
            } else {
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.VARCHAR);
            }
            ps.setString(11, usuario);
            ps.executeUpdate();
        }
    }

    // Inserta un renglón de la venta asociado a su folio.
    private void insertarDetalle(Connection c, long folio, DetalleVenta d) throws SQLException {
        String sql = "INSERT INTO detalle_venta (folio_venta, codigo_producto, cantidad, precio_unitario, "
                   + "por_empaque, impuesto) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, folio);
            ps.setString(2, d.getProducto().getCodigo());
            ps.setInt(3, d.getCantidad());
            ps.setDouble(4, d.getPrecioUnitario());
            ps.setInt(5, d.getPresentacion() == Presentacion.EMPAQUE ? 1 : 0);
            ps.setDouble(6, d.getImpuesto());
            ps.executeUpdate();
        }
    }

    /**
     * Descuenta stock SOLO si alcanza ("AND stock >= ?"). Si no se actualizó
     * ninguna fila es que no había suficiente: se lanza la excepción y la
     * transacción completa se deshace.
     */
    private void descontarStock(Connection c, DetalleVenta d) throws SQLException {
        String sql = "UPDATE producto SET stock = stock - ? WHERE codigo = ? AND activo = 1 AND stock >= ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, d.getUnidadesADescontar());
            ps.setString(2, d.getProducto().getCodigo());
            ps.setInt(3, d.getUnidadesADescontar());
            if (ps.executeUpdate() == 0) {
                throw new StockInsuficienteException("Stock insuficiente en la base de datos para "
                        + d.getProducto().getNombre() + ". La venta no se guardó.");
            }
        }
    }

    // Guarda la receta del producto asociada a la venta y su folio.
    private void insertarReceta(Connection c, long folio, DetalleVenta d) throws SQLException {
        String sql = "INSERT INTO receta (folio_venta, codigo_producto, medico, cedula, folio_receta) VALUES (?,?,?,?,?)";
        RecetaMedica r = d.getReceta();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, folio);
            ps.setString(2, d.getProducto().getCodigo());
            ps.setString(3, r.getNombreMedico());
            ps.setString(4, r.getCedulaProfesional());
            ps.setString(5, r.getFolioReceta());
            ps.executeUpdate();
        }
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    // Sobrescritura.
    // Consulta el mayor folio de venta guardado, o cero si no hay ventas.
    @Override
    public long obtenerUltimoFolio() {
        try (Connection c = conexion.obtener();
             PreparedStatement ps = c.prepareStatement("SELECT COALESCE(MAX(folio), 0) FROM venta");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar el último folio.", e);
        }
    }

    // Sobrescritura.
    // Consulta los resúmenes de una fecha en orden descendente de folio.
    @Override
    public List<ResumenVenta> listarPorFecha(LocalDate fecha) {
        String sql = "SELECT folio, fecha, metodo_pago, subtotal, impuestos, total FROM venta "
                   + "WHERE substr(fecha, 1, 10) = ? ORDER BY folio DESC";
        List<ResumenVenta> lista = new ArrayList<>();
        try (Connection c = conexion.obtener();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, FechasBD.aTexto(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(crearResumen(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer las ventas del " + fecha + ".", e);
        }
        return lista;
    }

    // Sobrescritura.
    // Busca en SQLite el resumen de la venta con el folio indicado.
    @Override
    public Optional<ResumenVenta> buscarPorFolio(long folio) {
        String sql = "SELECT folio, fecha, metodo_pago, subtotal, impuestos, total FROM venta WHERE folio = ?";
        try (Connection c = conexion.obtener();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, folio);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(crearResumen(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar la venta " + folio + ".", e);
        }
    }

    // Construye un resumen de venta a partir de la fila actual del resultado.
    private ResumenVenta crearResumen(ResultSet rs) throws SQLException {
        return new ResumenVenta(
                rs.getLong("folio"),
                FechasBD.aFechaHora(rs.getString("fecha")),
                rs.getString("metodo_pago"),
                rs.getDouble("subtotal"),
                rs.getDouble("impuestos"),
                rs.getDouble("total"));
    }
}
