package modelo.ventas;

import excepciones.DatoInvalidoException;
import excepciones.RecetaInvalidaException;
import excepciones.StockInsuficienteException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import modelo.pagos.MetodoPago;
import modelo.productos.Presentacion;
import modelo.productos.Producto;
import util.Dinero;

/**
 * Una venta (el "carrito" mientras se arma y el ticket cuando se confirma).
 *
 * Composición conceptual: Venta es el contenedor de los DetalleVenta de su
 * ticket; agregarProducto crea los renglones y quitarDetalle los retira.
 * reabrir() reutiliza referencias a esos detalles para conservar el carrito.
 */
public class Venta {
    // Encapsulamiento: protege el carrito y su estado; las operaciones públicas validan cambios y confirmación.

    private long folio;                 // 0 mientras no se confirma
    private LocalDateTime fechaHora;
    // Composición: la lista contiene los renglones que forman el ticket de esta venta.
    private final List<DetalleVenta> detalles = new ArrayList<>();
    // Agregación: el método de pago se recibe desde fuera y puede existir sin esta venta.
    private MetodoPago pago;
    private boolean confirmada;

    // ------------------------------------------------------------------
    // Armado del carrito
    // ------------------------------------------------------------------

    /**
     * Agrega un producto aplicando TODAS las reglas de negocio.
     * Si algo no se cumple se lanza una excepción y el carrito no cambia.
     */
    public void agregarProducto(Producto producto, int cantidad, Presentacion presentacion, RecetaMedica receta) {
        verificarQueNoEsteConfirmada();
        if (producto == null) {
            throw new DatoInvalidoException("Selecciona un producto.");
        }
        // (Polimorfismo)
        producto.validarParaVenta();
        // (Polimorfismo)
        if (producto.requiereReceta() && receta == null) {
            throw new RecetaInvalidaException(producto.getNombre() + " requiere receta médica.");
        }

        // Objeto DetalleVenta que representa el renglón que se agrega al ticket.
        DetalleVenta nuevo = new DetalleVenta(producto, cantidad, presentacion, receta);
        int unidadesTotales = unidadesEnCarrito(producto) + nuevo.getUnidadesADescontar();
        if (unidadesTotales > producto.getStock()) {
            throw new StockInsuficienteException("Stock insuficiente de " + producto.getNombre()
                    + ": disponibles " + producto.getStock() + ", en el ticket quedarían " + unidadesTotales + ".");
        }

        for (DetalleVenta d : detalles) {
            if (d.esMismoArticulo(producto, presentacion)) {
                d.incrementar(cantidad);
                return;
            }
        }
        detalles.add(nuevo);
    }

    // Quita un detalle de la venta si aún no está confirmada.
    public void quitarDetalle(DetalleVenta detalle) {
        verificarQueNoEsteConfirmada();
        if (!detalles.remove(detalle)) {
            throw new DatoInvalidoException("Ese renglón no está en el ticket.");
        }
    }

    /** Piezas de un producto que ya están en el carrito (sumando presentaciones). */
    public int unidadesEnCarrito(Producto producto) {
        int total = 0;
        for (DetalleVenta d : detalles) {
            if (d.getProducto().equals(producto)) {
                total += d.getUnidadesADescontar();
            }
        }
        return total;
    }

    // Indica si la venta no tiene detalles.
    public boolean estaVacia() {
        return detalles.isEmpty();
    }

    // ------------------------------------------------------------------
    // Totales
    // ------------------------------------------------------------------

    // Calcula el subtotal redondeado de los detalles.
    public double getSubtotal() {
        return Dinero.redondear(detalles.stream().mapToDouble(DetalleVenta::getSubtotal).sum());
    }

    // Calcula los impuestos redondeados de los detalles.
    public double getImpuestos() {
        return Dinero.redondear(detalles.stream().mapToDouble(DetalleVenta::getImpuesto).sum());
    }

    // Calcula el total redondeado con impuestos.
    public double getTotal() {
        return Dinero.redondear(getSubtotal() + getImpuestos());
    }

    // ------------------------------------------------------------------
    // Confirmación
    // ------------------------------------------------------------------

    /**
     * Cierra la venta: valida el pago, asigna folio y fecha.
     * Después de esto ya no se pueden agregar ni quitar productos.
     */
    public void confirmar(long folio, MetodoPago pago) {
        verificarQueNoEsteConfirmada();
        if (estaVacia()) {
            throw new DatoInvalidoException("No se puede cobrar un ticket vacío.");
        }
        if (pago == null) {
            throw new DatoInvalidoException("Selecciona un método de pago.");
        }
        if (folio <= 0) {
            throw new DatoInvalidoException("El folio debe ser positivo.");
        }
        // (Polimorfismo)
        pago.procesar(getTotal());   // puede lanzar PagoInvalidoException
        this.pago = pago;
        this.folio = folio;
        this.fechaHora = LocalDateTime.now();
        this.confirmada = true;
    }

    /**
     * Crea una venta nueva SIN confirmar con los mismos renglones.
     * Se usa si el cobro falla al guardar en la BD, para no perder el carrito.
     */
    public Venta reabrir() {
        // Objeto Venta que recupera el carrito con los mismos renglones.
        Venta copia = new Venta();
        copia.detalles.addAll(this.detalles);
        return copia;
    }

    // Impide modificar una venta ya confirmada.
    private void verificarQueNoEsteConfirmada() {
        if (confirmada) {
            throw new DatoInvalidoException("La venta " + folio + " ya fue cobrada y no se puede modificar.");
        }
    }

    // ------------------------------------------------------------------
    // Getters (sin setters públicos: el estado solo cambia con las reglas)
    // ------------------------------------------------------------------

    // Devuelve el folio de la venta.
    public long getFolio() {
        return folio;
    }

    // Devuelve la fecha y hora de confirmación.
    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    /** Copia de solo lectura: nadie de afuera puede meter renglones sin validar. */
    public List<DetalleVenta> getDetalles() {
        return Collections.unmodifiableList(detalles);
    }

    // Devuelve el pago asociado a la venta.
    public MetodoPago getPago() {
        return pago;
    }

    // Indica si la venta está confirmada.
    public boolean isConfirmada() {
        return confirmada;
    }
}
