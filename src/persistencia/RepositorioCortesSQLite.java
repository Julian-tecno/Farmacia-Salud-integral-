package persistencia;

import excepciones.PersistenciaException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import modelo.ventas.CorteCaja;

/** Implementación SQLite de RepositorioCortes. */
public class RepositorioCortesSQLite implements RepositorioCortes {
    // Implementa la interfaz RepositorioCortes.
    // Encapsulamiento: solo el repositorio usa su conexión privada al ejecutar operaciones de cortes.

    // Agregación: el repositorio recibe una conexión compartida que existe independientemente de él.
    private final ConexionBD conexion;

    // Constructor que recibe la conexión compartida para guardar y consultar cortes.
    public RepositorioCortesSQLite(ConexionBD conexion) {
        this.conexion = conexion;
    }

    // Sobrescritura.
    // Guarda en SQLite el corte y el usuario que lo realizó.
    @Override
    public void guardar(CorteCaja corte, String usuario) {
        String sql = "INSERT INTO corte_caja (fecha, num_ventas, total_efectivo, total_tarjeta, "
                   + "efectivo_contado, diferencia, cajero, realizado_en) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection c = conexion.obtener();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, FechasBD.aTexto(corte.getFecha()));
            ps.setInt(2, corte.getNumeroVentas());
            ps.setDouble(3, corte.getTotalEfectivo());
            ps.setDouble(4, corte.getTotalTarjeta());
            ps.setDouble(5, corte.getEfectivoContado());
            ps.setDouble(6, corte.getDiferencia());
            ps.setString(7, usuario);
            ps.setString(8, FechasBD.aTexto(LocalDateTime.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el corte del " + corte.getFecha() + ".", e);
        }
    }

    // Sobrescritura.
    // Comprueba en SQLite si ya hay un corte para la fecha indicada.
    @Override
    public boolean existeCorte(LocalDate fecha) {
        try (Connection c = conexion.obtener();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM corte_caja WHERE fecha = ?")) {
            ps.setString(1, FechasBD.aTexto(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar el corte del " + fecha + ".", e);
        }
    }
}
