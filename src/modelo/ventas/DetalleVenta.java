package modelo.ventas;

import excepciones.DatoInvalidoException;
import modelo.productos.Presentacion;
import modelo.productos.Producto;
import util.Dinero;

/**
 * Un renglón del ticket: qué producto, cuántos, en qué presentación.
 *
 * Agregación: DetalleVenta mantiene referencias a Producto y RecetaMedica,
 * objetos recibidos desde fuera que existen independientemente del renglón.
 * La Venta contenedora agrega estos detalles al ticket.
 */
public class DetalleVenta {
    // Encapsulamiento: mantiene privados los datos del renglón y controla cambios de cantidad y cálculos.

    // Agregación: el producto permanece en el inventario aunque se quite este detalle.
    private final Producto producto;
    private final Presentacion presentacion;
    private final double precioUnitario;   // se "congela" al momento de agregar
    // Agregación: receta opcional recibida desde el diálogo; no la crea ni la posee el detalle.
    private final RecetaMedica receta;     // null si no se requiere
    private int cantidad;

    // Constructor que valida producto y presentación, y conserva el precio del momento de venta.
    public DetalleVenta(Producto producto, int cantidad, Presentacion presentacion, RecetaMedica receta) {
        if (producto == null) {
            throw new DatoInvalidoException("El producto es obligatorio.");
        }
        if (presentacion == null) {
            throw new DatoInvalidoException("La presentación es obligatoria.");
        }
        this.producto = producto;
        this.presentacion = presentacion;
        // (Polimorfismo)
        this.precioUnitario = producto.obtenerPrecioPorPresentacion(presentacion);
        this.receta = receta;
        setCantidad(cantidad);
    }

    // Devuelve el producto del detalle.
    public Producto getProducto() {
        return producto;
    }

    // Devuelve la presentación del producto.
    public Presentacion getPresentacion() {
        return presentacion;
    }

    // Devuelve la receta asociada al detalle.
    public RecetaMedica getReceta() {
        return receta;
    }

    // Devuelve la cantidad del detalle.
    public int getCantidad() {
        return cantidad;
    }

    // Valida y asigna una cantidad positiva.
    private void setCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new DatoInvalidoException("La cantidad debe ser mayor a cero.");
        }
        this.cantidad = cantidad;
    }

    /** Suma más unidades al mismo renglón. */
    public void incrementar(int cantidadExtra) {
        setCantidad(this.cantidad + cantidadExtra);
    }

    // Devuelve el precio unitario guardado para el detalle.
    public double getPrecioUnitario() {
        return precioUnitario;
    }

    /** Piezas que se descuentan del inventario (un empaque puede ser 10 piezas). */
    public int getUnidadesADescontar() {
        // (Polimorfismo)
        return cantidad * producto.obtenerUnidadesPorPresentacion(presentacion);
    }

    // Calcula el subtotal redondeado del detalle.
    public double getSubtotal() {
        return Dinero.redondear(precioUnitario * cantidad);
    }

    // (Polimorfismo)
    public double getImpuesto() {
        return Dinero.redondear(producto.getCalculadoraImpuesto().calcular(getSubtotal()));
    }

    // Calcula el total redondeado con impuestos.
    public double getTotal() {
        return Dinero.redondear(getSubtotal() + getImpuesto());
    }

    /** Dos renglones se pueden juntar si son el mismo producto y presentación. */
    public boolean esMismoArticulo(Producto otro, Presentacion otraPresentacion) {
        return producto.equals(otro) && presentacion == otraPresentacion;
    }
}
