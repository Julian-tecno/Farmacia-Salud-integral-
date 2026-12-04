package persistencia;

import java.util.List;
import modelo.inventario.MovimientoInventario;

/** INTERFAZ para consultar el historial de inventario. */
public interface RepositorioMovimientos {
    // Interfaz/contrato: RepositorioMovimientos.

    /** Todos los movimientos, del más reciente al más antiguo. */
    List<MovimientoInventario> listarTodos();
}
