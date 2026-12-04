package modelo.productos;

import java.time.LocalDate;

/** Medicamento controlado o antibiótico: SIEMPRE requiere receta médica. */
public class MedicamentoControlado extends Medicamento {
    // Hija de Medicamento: hereda datos de producto, lote y caducidad; agrega si es antibiótico.
    // Encapsulamiento: protege el indicador de antibiótico mediante su getter y setter.

    private boolean antibiotico;

    // Constructor que inicializa el medicamento controlado y su indicador de antibiótico.
    public MedicamentoControlado(String codigo, String nombre, double precio, int stock,
                                 String lote, LocalDate fechaCaducidad, boolean antibiotico) {
        super(codigo, nombre, precio, stock, lote, fechaCaducidad);
        this.antibiotico = antibiotico;
    }

    // Indica si el medicamento es antibiótico.
    public boolean isAntibiotico() {
        return antibiotico;
    }

    // Establece si el medicamento es antibiótico.
    public void setAntibiotico(boolean antibiotico) {
        this.antibiotico = antibiotico;
    }

    // Sobrescritura.
    // Indica que el medicamento controlado requiere receta.
    // (Polimorfismo)
    @Override
    public boolean requiereReceta() {
        return true;
    }

    // Sobrescritura.
    // Devuelve la categoría de medicamento controlado.
    // (Polimorfismo)
    @Override
    public TipoProducto getTipo() {
        return TipoProducto.CONTROLADO;
    }
}
