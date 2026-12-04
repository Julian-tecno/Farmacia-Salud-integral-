package persistencia;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import modelo.ventas.ResumenVenta;
import modelo.ventas.Venta;

/** INTERFAZ de persistencia de ventas. */
public interface RepositorioVentas {
    // Interfaz/contrato: RepositorioVentas.

    /**
     * Guarda la venta completa como UNA transacción: encabezado, renglones,
     * recetas, descuento de stock y movimientos de salida. O se guarda todo
     * o no se guarda nada.
     */
    void guardar(Venta venta, String usuario);

    /** Folio más alto guardado (0 si no hay ventas). */
    long obtenerUltimoFolio();

    // Devuelve los resúmenes de ventas de la fecha indicada.
    List<ResumenVenta> listarPorFecha(LocalDate fecha);

    // Busca el resumen de una venta por folio.
    Optional<ResumenVenta> buscarPorFolio(long folio);
}
