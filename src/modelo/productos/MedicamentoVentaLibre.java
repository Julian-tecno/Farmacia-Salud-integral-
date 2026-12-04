package modelo.productos;

import java.time.LocalDate;

/** Medicamento que se vende sin receta (paracetamol, ibuprofeno, etc.). */
public class MedicamentoVentaLibre extends Medicamento {
    // Hija de Medicamento: hereda datos de producto, lote y caducidad; define la venta sin receta.

    // Constructor que inicializa los datos comunes de un medicamento de venta libre.
    public MedicamentoVentaLibre(String codigo, String nombre, double precio, int stock,
                                 String lote, LocalDate fechaCaducidad) {
        super(codigo, nombre, precio, stock, lote, fechaCaducidad);
    }

    // Sobrescritura.
    // Indica que el medicamento de venta libre no requiere receta.
    // (Polimorfismo)
    @Override
    public boolean requiereReceta() {
        return false;
    }

    // Sobrescritura.
    // Devuelve la categoría de medicamento de venta libre.
    // (Polimorfismo)
    @Override
    public TipoProducto getTipo() {
        return TipoProducto.LIBRE;
    }
}
