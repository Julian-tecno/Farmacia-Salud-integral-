package persistencia;

import java.util.List;
import java.util.Optional;
import modelo.inventario.MovimientoInventario;
import modelo.productos.Producto;

/**
 * INTERFAZ de persistencia de productos (contrato).
 * El modelo depende de esta interfaz, no de SQLite. Si mañana se cambia a
 * MySQL o a archivos, solo se escribe otra clase que la implemente.
 */
public interface RepositorioProductos {
    // Interfaz/contrato: RepositorioProductos.

    /** Inserta el producto y su movimiento de "inventario inicial" (si tiene stock). */
    void guardar(Producto producto, String usuario);

    /** Actualiza datos editables: nombre, precio, lote, caducidad, empaque, antibiótico. */
    void actualizar(Producto producto);

    /** Cambia el stock y registra el movimiento EN LA MISMA transacción. */
    void ajustarStock(String codigo, int nuevoStock, MovimientoInventario movimiento);

    /** Baja lógica (activo = 0). El movimiento puede ser null si no había stock. */
    void darDeBaja(String codigo, MovimientoInventario movimiento);

    // Indica si existe el código, incluso si el producto está dado de baja.
    boolean existe(String codigo);

    // Busca un producto activo por código y devuelve un resultado opcional.
    Optional<Producto> buscarPorCodigo(String codigo);

    // Devuelve los productos activos del catálogo.
    List<Producto> listarActivos();
}
