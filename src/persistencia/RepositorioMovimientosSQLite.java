package persistencia;

import excepciones.PersistenciaException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.inventario.MovimientoInventario;
import modelo.inventario.TipoMovimiento;

/** Implementación SQLite del historial de inventario. */
public class RepositorioMovimientosSQLite implements RepositorioMovimientos {
    // Implementa la interfaz RepositorioMovimientos.
    // Encapsulamiento: mantiene privada la conexión usada internamente para consultar movimientos.

    // Agregación: el repositorio recibe una conexión compartida que existe independientemente de él.
    private final ConexionBD conexion;

    // Constructor que recibe la conexión compartida para consultar movimientos.
    public RepositorioMovimientosSQLite(ConexionBD conexion) {
        this.conexion = conexion;
    }

    /**
     * Inserta un movimiento usando una conexión que YA está abierta.
     * Lo usan los otros repositorios para que el movimiento quede dentro de
     * su misma transacción (se guarda junto con el cambio de stock o nada).
     */
    static void insertar(Connection c, MovimientoInventario m) throws SQLException {
        String sql = "INSERT INTO movimiento_inventario (codigo_producto, tipo, cantidad, fecha, motivo) "
                   + "VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getCodigoProducto());
            ps.setString(2, m.getTipo().name());
            ps.setInt(3, m.getCantidad());
            ps.setString(4, FechasBD.aTexto(m.getFechaHora()));
            ps.setString(5, m.getMotivo());
            ps.executeUpdate();
        }
    }

    // Sobrescritura.
    // Consulta los movimientos de inventario del más reciente al más antiguo.
    @Override
    public List<MovimientoInventario> listarTodos() {
        String sql = "SELECT m.id, m.fecha, m.codigo_producto, p.nombre, m.tipo, m.cantidad, m.motivo "
                   + "FROM movimiento_inventario m LEFT JOIN producto p ON p.codigo = m.codigo_producto "
                   + "ORDER BY m.fecha DESC, m.id DESC";
        List<MovimientoInventario> lista = new ArrayList<>();
        try (Connection c = conexion.obtener();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new MovimientoInventario(
                        rs.getLong("id"),
                        FechasBD.aFechaHora(rs.getString("fecha")),
                        rs.getString("codigo_producto"),
                        rs.getString("nombre"),
                        TipoMovimiento.desdeTexto(rs.getString("tipo")),
                        rs.getInt("cantidad"),
                        rs.getString("motivo")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo leer el historial de movimientos.", e);
        }
        return lista;
    }
}
