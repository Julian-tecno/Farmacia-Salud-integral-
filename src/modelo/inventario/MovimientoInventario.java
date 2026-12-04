package modelo.inventario;

import excepciones.DatoInvalidoException;
import java.time.LocalDateTime;

/** Un renglón del historial: qué entró o salió del inventario, cuándo y por qué. */
public class MovimientoInventario {
    // Encapsulamiento: conserva privados los datos del movimiento y los expone mediante getters de solo lectura.

    private final long id;                 // 0 si todavía no se guarda
    private final LocalDateTime fechaHora;
    private final String codigoProducto;
    private final String nombreProducto;   // solo para mostrar
    private final TipoMovimiento tipo;
    private final int cantidad;
    private final String motivo;

    /** Constructor para movimientos NUEVOS (fecha = ahora). */
    // Constructor que crea un movimiento nuevo con identificador provisional y fecha/hora actuales.
    public MovimientoInventario(String codigoProducto, String nombreProducto,
                                TipoMovimiento tipo, int cantidad, String motivo) {
        this(0, LocalDateTime.now(), codigoProducto, nombreProducto, tipo, cantidad, motivo);
    }

    /** Constructor completo, usado al leer de la base de datos. */
    // Constructor que asigna los datos completos y valida producto, tipo y cantidad.
    public MovimientoInventario(long id, LocalDateTime fechaHora, String codigoProducto, String nombreProducto,
                                TipoMovimiento tipo, int cantidad, String motivo) {
        if (codigoProducto == null || codigoProducto.isBlank()) {
            throw new DatoInvalidoException("El movimiento necesita el código del producto.");
        }
        if (tipo == null) {
            throw new DatoInvalidoException("El tipo de movimiento es obligatorio.");
        }
        if (cantidad <= 0) {
            throw new DatoInvalidoException("La cantidad del movimiento debe ser mayor a cero.");
        }
        this.id = id;
        this.fechaHora = fechaHora == null ? LocalDateTime.now() : fechaHora;
        this.codigoProducto = codigoProducto.trim().toUpperCase();
        this.nombreProducto = nombreProducto;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.motivo = motivo == null ? "" : motivo.trim();
    }

    // Devuelve el identificador del movimiento.
    public long getId() {
        return id;
    }

    // Devuelve la fecha y hora del movimiento.
    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    // Devuelve el código del producto.
    public String getCodigoProducto() {
        return codigoProducto;
    }

    // Devuelve el nombre del producto.
    public String getNombreProducto() {
        return nombreProducto;
    }

    // Devuelve el tipo de movimiento.
    public TipoMovimiento getTipo() {
        return tipo;
    }

    // Devuelve la cantidad del movimiento.
    public int getCantidad() {
        return cantidad;
    }

    // Devuelve el motivo del movimiento.
    public String getMotivo() {
        return motivo;
    }
}
