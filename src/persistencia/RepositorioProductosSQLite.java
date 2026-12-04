package persistencia;

import excepciones.DatoInvalidoException;
import excepciones.PersistenciaException;
import excepciones.ProductoNoEncontradoException;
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
import modelo.productos.MaterialCuracion;
import modelo.productos.Medicamento;
import modelo.productos.MedicamentoControlado;
import modelo.productos.MedicamentoVentaLibre;
import modelo.productos.Producto;
import modelo.productos.TipoProducto;

/**
 * Implementación SQLite de RepositorioProductos.
 *
 * Toda la jerarquía de productos se guarda en UNA tabla ("single table
 * inheritance"): la columna "tipo" dice qué clase hay que crear al leer.
 */
public class RepositorioProductosSQLite implements RepositorioProductos {
    // Implementa la interfaz RepositorioProductos.
    // Encapsulamiento: oculta la conexión y los detalles SQL para que se usen solo en las operaciones del repositorio.

    private static final String COLUMNAS =
            "codigo, nombre, precio, stock, tipo, lote, fecha_caducidad, es_antibiotico, unidades_empaque, precio_empaque";

    // Agregación: el repositorio recibe una conexión compartida que existe independientemente de él.
    private final ConexionBD conexion;

    // Constructor que recibe la conexión compartida para guardar y consultar productos.
    public RepositorioProductosSQLite(ConexionBD conexion) {
        this.conexion = conexion;
    }

    // ------------------------------------------------------------------
    // Escritura
    // ------------------------------------------------------------------

    // Sobrescritura.
    // Guarda el producto y registra su inventario inicial en una transacción.
    @Override
    public void guardar(Producto p, String usuario) {
        if (existe(p.getCodigo())) {
            throw new DatoInvalidoException("Ya existe un producto con el código " + p.getCodigo()
                    + " (puede estar dado de baja).");
        }
        String sql = "INSERT INTO producto (" + COLUMNAS + ") VALUES (?,?,?,?,?,?,?,?,?,?)";
        Connection c = null;
        try {
            c = conexion.obtener();
            c.setAutoCommit(false);                       // inicia la transacción
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                llenarParametros(ps, p);
                ps.executeUpdate();
            }
            if (p.getStock() > 0) {
                String motivo = "Alta de producto" + (usuario == null ? "" : " • " + usuario);
                RepositorioMovimientosSQLite.insertar(c, new MovimientoInventario(
                        p.getCodigo(), p.getNombre(), TipoMovimiento.ENTRADA, p.getStock(), motivo));
            }
            c.commit();                                   // confirma todo junto
        } catch (SQLException e) {
            ConexionBD.deshacer(c);
            throw new PersistenciaException("No se pudo guardar el producto " + p.getCodigo() + ".", e);
        } finally {
            ConexionBD.cerrar(c);
        }
    }

    // Sobrescritura.
    // Actualiza los datos editables de un producto activo.
    @Override
    public void actualizar(Producto p) {
        String sql = "UPDATE producto SET nombre=?, precio=?, lote=?, fecha_caducidad=?, es_antibiotico=?, "
                   + "unidades_empaque=?, precio_empaque=? WHERE codigo=? AND activo=1";
        try (Connection c = conexion.obtener();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setDouble(2, p.getPrecio());
            if (p instanceof Medicamento) {
                Medicamento m = (Medicamento) p;
                ps.setString(3, m.getLote());
                ps.setString(4, FechasBD.aTexto(m.getFechaCaducidad()));
            } else {
                ps.setNull(3, Types.VARCHAR);
                ps.setNull(4, Types.VARCHAR);
            }
            ps.setInt(5, (p instanceof MedicamentoControlado && ((MedicamentoControlado) p).isAntibiotico()) ? 1 : 0);
            if (p instanceof MaterialCuracion) {
                MaterialCuracion mc = (MaterialCuracion) p;
                ps.setInt(6, mc.getUnidadesPorEmpaque());
                ps.setDouble(7, mc.getPrecioEmpaque());
            } else {
                ps.setInt(6, 1);
                ps.setDouble(7, 0);
            }
            ps.setString(8, p.getCodigo());
            if (ps.executeUpdate() == 0) {
                throw new ProductoNoEncontradoException("No existe el producto " + p.getCodigo() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el producto " + p.getCodigo() + ".", e);
        }
    }

    // Sobrescritura.
    // Cambia el stock y guarda el movimiento, si se proporciona, en una transacción.
    @Override
    public void ajustarStock(String codigo, int nuevoStock, MovimientoInventario movimiento) {
        if (nuevoStock < 0) {
            throw new DatoInvalidoException("El stock no puede quedar negativo.");
        }
        Connection c = null;
        try {
            c = conexion.obtener();
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE producto SET stock=? WHERE codigo=? AND activo=1")) {
                ps.setInt(1, nuevoStock);
                ps.setString(2, normalizar(codigo));
                if (ps.executeUpdate() == 0) {
                    throw new ProductoNoEncontradoException("No existe el producto " + codigo + ".");
                }
            }
            if (movimiento != null) {
                RepositorioMovimientosSQLite.insertar(c, movimiento);
            }
            c.commit();
        } catch (SQLException e) {
            ConexionBD.deshacer(c);
            throw new PersistenciaException("No se pudo actualizar el stock de " + codigo + ".", e);
        } catch (RuntimeException e) {
            ConexionBD.deshacer(c);          // también deshacemos si fue un error de negocio
            throw e;
        } finally {
            ConexionBD.cerrar(c);
        }
    }

    // Sobrescritura.
    // Da de baja el producto y guarda el movimiento opcional en una transacción.
    @Override
    public void darDeBaja(String codigo, MovimientoInventario movimiento) {
        Connection c = null;
        try {
            c = conexion.obtener();
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE producto SET activo=0 WHERE codigo=? AND activo=1")) {
                ps.setString(1, normalizar(codigo));
                if (ps.executeUpdate() == 0) {
                    throw new ProductoNoEncontradoException("No existe el producto " + codigo + ".");
                }
            }
            if (movimiento != null) {
                RepositorioMovimientosSQLite.insertar(c, movimiento);
            }
            c.commit();
        } catch (SQLException e) {
            ConexionBD.deshacer(c);
            throw new PersistenciaException("No se pudo dar de baja el producto " + codigo + ".", e);
        } catch (RuntimeException e) {
            ConexionBD.deshacer(c);
            throw e;
        } finally {
            ConexionBD.cerrar(c);
        }
    }

    // ------------------------------------------------------------------
    // Lectura
    // ------------------------------------------------------------------

    // Sobrescritura.
    // Comprueba si el código existe, incluidos los productos dados de baja.
    @Override
    public boolean existe(String codigo) {
        try (Connection c = conexion.obtener();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM producto WHERE codigo=?")) {
            ps.setString(1, normalizar(codigo));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar el producto " + codigo + ".", e);
        }
    }

    // Sobrescritura.
    // Busca por código un producto activo en SQLite.
    @Override
    public Optional<Producto> buscarPorCodigo(String codigo) {
        String sql = "SELECT " + COLUMNAS + " FROM producto WHERE codigo=? AND activo=1";
        try (Connection c = conexion.obtener();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, normalizar(codigo));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(crearDesdeFila(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar el producto " + codigo + ".", e);
        }
    }

    // Sobrescritura.
    // Devuelve los productos activos ordenados por tipo y nombre.
    @Override
    public List<Producto> listarActivos() {
        String sql = "SELECT " + COLUMNAS + " FROM producto WHERE activo=1 ORDER BY tipo, nombre";
        List<Producto> lista = new ArrayList<>();
        try (Connection c = conexion.obtener();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(crearDesdeFila(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo leer el catálogo de productos.", e);
        }
        return lista;
    }

    // ------------------------------------------------------------------
    // Conversión objeto <-> fila
    // ------------------------------------------------------------------

    /** "Fábrica": según la columna tipo crea la subclase correcta. */
    private Producto crearDesdeFila(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nombre");
        double precio = rs.getDouble("precio");
        int stock = rs.getInt("stock");
        LocalDate caducidad = FechasBD.aFecha(rs.getString("fecha_caducidad"));
        String lote = rs.getString("lote");

        switch (TipoProducto.desdeCodigoBD(rs.getString("tipo"))) {
            case LIBRE:
                return new MedicamentoVentaLibre(codigo, nombre, precio, stock, lote, caducidad);
            case CONTROLADO:
                return new MedicamentoControlado(codigo, nombre, precio, stock, lote, caducidad,
                        rs.getInt("es_antibiotico") == 1);
            case CURACION:
            default:
                return new MaterialCuracion(codigo, nombre, precio, stock,
                        rs.getInt("unidades_empaque"), rs.getDouble("precio_empaque"));
        }
    }

    // Asigna al INSERT los campos del producto según su tipo.
    private void llenarParametros(PreparedStatement ps, Producto p) throws SQLException {
        ps.setString(1, p.getCodigo());
        ps.setString(2, p.getNombre());
        ps.setDouble(3, p.getPrecio());
        ps.setInt(4, p.getStock());
        // (Polimorfismo)
        ps.setString(5, p.getTipo().getCodigoBD());
        if (p instanceof Medicamento) {
            Medicamento m = (Medicamento) p;
            ps.setString(6, m.getLote());
            ps.setString(7, FechasBD.aTexto(m.getFechaCaducidad()));
        } else {
            ps.setNull(6, Types.VARCHAR);
            ps.setNull(7, Types.VARCHAR);
        }
        ps.setInt(8, (p instanceof MedicamentoControlado && ((MedicamentoControlado) p).isAntibiotico()) ? 1 : 0);
        if (p instanceof MaterialCuracion) {
            MaterialCuracion mc = (MaterialCuracion) p;
            ps.setInt(9, mc.getUnidadesPorEmpaque());
            ps.setDouble(10, mc.getPrecioEmpaque());
        } else {
            ps.setInt(9, 1);
            ps.setDouble(10, 0);
        }
    }

    // Elimina espacios y convierte el código a mayúsculas; usa vacío para null.
    private String normalizar(String codigo) {
        return codigo == null ? "" : codigo.trim().toUpperCase();
    }
}
