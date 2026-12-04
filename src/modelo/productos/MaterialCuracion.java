package modelo.productos;

import excepciones.DatoInvalidoException;
import modelo.impuesto.CalculadoraImpuesto;
import modelo.impuesto.ImpuestoIVA;

/**
 * Material de curación e higiene (gasas, alcohol, cubrebocas...).
 * No caduca para fines del sistema, paga IVA 16 % y PUEDE venderse por
 * pieza o por empaque cerrado (por ejemplo, una caja de 10 gasas).
 */
public class MaterialCuracion extends Producto {
    // Hija de Producto: hereda sus datos y reglas comunes, y añade la venta de materiales por empaque.
    // Encapsulamiento: mantiene privados los datos del empaque y los actualiza mediante setEmpaque.

    // Agregación compartida: MaterialCuracion usa una calculadora independiente, común a todos sus productos.
    private static final CalculadoraImpuesto IMPUESTO = new ImpuestoIVA();

    private int unidadesPorEmpaque;   // 1 = no se vende por empaque
    private double precioEmpaque;     // 0 cuando no aplica

    // Constructor que inicializa los datos comunes del producto y configura su empaque.
    public MaterialCuracion(String codigo, String nombre, double precio, int stock,
                            int unidadesPorEmpaque, double precioEmpaque) {
        super(codigo, nombre, precio, stock);
        setEmpaque(unidadesPorEmpaque, precioEmpaque);
    }

    // Devuelve las unidades por empaque.
    public int getUnidadesPorEmpaque() {
        return unidadesPorEmpaque;
    }

    // Devuelve el precio del empaque.
    public double getPrecioEmpaque() {
        return precioEmpaque;
    }

    /**
     * Las dos propiedades se validan juntas porque dependen una de la otra:
     * si hay empaque (más de 1 unidad) su precio debe ser mayor a cero.
     */
    public final void setEmpaque(int unidadesPorEmpaque, double precioEmpaque) {
        if (unidadesPorEmpaque < 1) {
            throw new DatoInvalidoException("Las unidades por empaque deben ser 1 o más.");
        }
        if (unidadesPorEmpaque > 1 && precioEmpaque <= 0) {
            throw new DatoInvalidoException("Si se vende por empaque, el precio del empaque debe ser mayor a cero.");
        }
        this.unidadesPorEmpaque = unidadesPorEmpaque;
        this.precioEmpaque = unidadesPorEmpaque > 1 ? precioEmpaque : 0;
    }

    // Sobrescritura.
    // Indica que el material no requiere receta.
    // (Polimorfismo)
    @Override
    public boolean requiereReceta() {
        return false;
    }

    // Sobrescritura.
    // Devuelve la calculadora de IVA del material.
    // (Polimorfismo)
    @Override
    public CalculadoraImpuesto getCalculadoraImpuesto() {
        return IMPUESTO;
    }

    // Sobrescritura.
    // Devuelve la categoría de material de curación.
    // (Polimorfismo)
    @Override
    public TipoProducto getTipo() {
        return TipoProducto.CURACION;
    }

    // Sobrescritura.
    // Indica si el producto se vende por empaque.
    // (Polimorfismo)
    @Override
    public boolean permiteEmpaque() {
        return unidadesPorEmpaque > 1;
    }

    // Sobrescritura.
    // Devuelve el precio del empaque o el de la presentación base.
    // (Polimorfismo)
    @Override
    public double obtenerPrecioPorPresentacion(Presentacion presentacion) {
        if (presentacion == Presentacion.EMPAQUE && permiteEmpaque()) {
            return precioEmpaque;
        }
        return super.obtenerPrecioPorPresentacion(presentacion);
    }

    // Sobrescritura.
    // Devuelve las unidades del empaque o de la presentación base.
    // (Polimorfismo)
    @Override
    public int obtenerUnidadesPorPresentacion(Presentacion presentacion) {
        if (presentacion == Presentacion.EMPAQUE && permiteEmpaque()) {
            return unidadesPorEmpaque;
        }
        return super.obtenerUnidadesPorPresentacion(presentacion);
    }
}
