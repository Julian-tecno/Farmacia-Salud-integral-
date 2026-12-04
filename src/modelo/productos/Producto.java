package modelo.productos;

import excepciones.DatoInvalidoException;
import excepciones.StockInsuficienteException;
import java.util.Objects;
import modelo.impuesto.CalculadoraImpuesto;

/**
 * CLASE ABSTRACTA base de toda la jerarquía de productos.
 *
 * Es abstracta porque en la farmacia no existe "un producto" genérico:
 * siempre es un medicamento (libre o controlado) o un material de curación.
 * Aquí vive lo que TODOS comparten (código, nombre, precio, stock) y se
 * declaran métodos abstractos que cada hija está obligada a implementar.
 *
 * ENCAPSULAMIENTO: todos los atributos son private y los setters validan
 * las reglas de negocio lanzando DatoInvalidoException.
 */
public abstract class Producto {
    // Clase abstracta.
    // Padre de Medicamento y MaterialCuracion: comparte datos y operaciones de producto, como código, precio y stock.

    /** Contador global de instancias creadas (uso válido de un miembro estático). */
    private static int contadorInstancias = 0;

    private String codigo;
    private String nombre;
    private double precio;   // precio unitario SIN impuestos
    private int stock;       // existencias en piezas

    // Constructor que valida los datos comunes de los productos y cuenta la instancia.
    protected Producto(String codigo, String nombre, double precio, int stock) {
        setCodigo(codigo);
        setNombre(nombre);
        setPrecio(precio);
        setStock(stock);
        contadorInstancias++;
    }

    // Devuelve el número de instancias de productos creadas.
    public static int getContadorInstancias() {
        return contadorInstancias;
    }

    // ------------------------------------------------------------------
    // Getters y setters defensivos
    // ------------------------------------------------------------------

    // Devuelve el código del producto.
    public String getCodigo() {
        return codigo;
    }

    /** El código se guarda sin espacios y en mayúsculas. Solo se asigna al crear. */
    private void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new DatoInvalidoException("El código del producto no puede estar vacío.");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    // Devuelve el nombre del producto.
    public String getNombre() {
        return nombre;
    }

    // Valida y guarda el nombre sin espacios exteriores.
    public final void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatoInvalidoException("El nombre del producto no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    // Devuelve el precio unitario sin impuestos.
    public double getPrecio() {
        return precio;
    }

    // Valida y asigna un precio positivo.
    public final void setPrecio(double precio) {
        if (precio <= 0) {
            throw new DatoInvalidoException("El precio debe ser mayor a cero.");
        }
        this.precio = precio;
    }

    // Devuelve las existencias en piezas.
    public int getStock() {
        return stock;
    }

    // Valida y asigna las existencias no negativas.
    public final void setStock(int stock) {
        if (stock < 0) {
            throw new DatoInvalidoException("El stock no puede ser negativo.");
        }
        this.stock = stock;
    }

    // ------------------------------------------------------------------
    // Operaciones de inventario
    // ------------------------------------------------------------------

    // Aumenta las existencias en una cantidad positiva.
    public void aumentarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new DatoInvalidoException("La cantidad a aumentar debe ser mayor a cero.");
        }
        this.stock += cantidad;
    }

    // Descuenta una cantidad positiva si hay existencias suficientes.
    public void descontarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new DatoInvalidoException("La cantidad a descontar debe ser mayor a cero.");
        }
        if (cantidad > this.stock) {
            throw new StockInsuficienteException("Stock insuficiente de " + nombre
                    + ": hay " + stock + " y se pidieron " + cantidad + ".");
        }
        this.stock -= cantidad;
    }

    // Indica si hay existencias positivas iguales o inferiores al mínimo.
    public boolean tienePocoStock(int minimo) {
        return stock > 0 && stock <= minimo;
    }

    // Indica si las existencias son cero.
    public boolean estaAgotado() {
        return stock == 0;
    }

    // ------------------------------------------------------------------
    // (Polimorfismo)
    // ------------------------------------------------------------------

    // (Polimorfismo)
    // Indica si el producto requiere receta.
    public abstract boolean requiereReceta();

    // (Polimorfismo)
    // Devuelve la calculadora de impuestos del producto.
    public abstract CalculadoraImpuesto getCalculadoraImpuesto();

    // (Polimorfismo)
    // Devuelve el tipo del producto.
    public abstract TipoProducto getTipo();

    // ------------------------------------------------------------------
    // Métodos con comportamiento por defecto que las hijas pueden SOBRESCRIBIR
    // ------------------------------------------------------------------

    // Devuelve la descripción de la categoría del producto.
    public final String getCategoria() {
        // (Polimorfismo)
        return getTipo().getDescripcion();
    }

    // (Polimorfismo)
    /** Por defecto un producto solo se vende por pieza. */
    public boolean permiteEmpaque() {
        return false;
    }

    // (Polimorfismo)
    /** Precio de UNA unidad de la presentación elegida (sin impuestos). */
    public double obtenerPrecioPorPresentacion(Presentacion presentacion) {
        if (presentacion == Presentacion.EMPAQUE) {
            throw new DatoInvalidoException(nombre + " no se vende por empaque.");
        }
        return precio;
    }

    // (Polimorfismo)
    /** Cuántas piezas del inventario representa UNA unidad de la presentación. */
    public int obtenerUnidadesPorPresentacion(Presentacion presentacion) {
        if (presentacion == Presentacion.EMPAQUE) {
            throw new DatoInvalidoException(nombre + " no se vende por empaque.");
        }
        return 1;
    }

    // (Polimorfismo)
    /**
     * Revisa que el producto se pueda vender. Por defecto no hay restricción;
     * Medicamento lo sobrescribe para impedir vender caducados.
     */
    public void validarParaVenta() {
        // Sin reglas extra para un producto genérico.
    }

    // ------------------------------------------------------------------
    // Dos productos son iguales si tienen el mismo código
    // ------------------------------------------------------------------

    // Sobrescritura.
    // Compara productos por su código.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Producto)) return false;
        return codigo.equals(((Producto) o).codigo);
    }

    // Sobrescritura.
    // Calcula el código hash a partir del código del producto.
    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    // Sobrescritura.
    // Devuelve el código, nombre y precio como texto.
    @Override
    public String toString() {
        return codigo + " - " + nombre + String.format(" ($%.2f)", precio);
    }
}
