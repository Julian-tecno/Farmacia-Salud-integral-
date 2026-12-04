package modelo.productos;

import excepciones.DatoInvalidoException;
import excepciones.ProductoCaducadoException;
import java.time.LocalDate;
import modelo.impuesto.CalculadoraImpuesto;
import modelo.impuesto.ImpuestoTasaCero;

/**
 * Clase abstracta intermedia: todo medicamento ES-UN producto (herencia)
 * y además tiene lote y fecha de caducidad.
 * Sigue siendo abstracta porque solo se venden medicamentos "de venta libre"
 * o "controlados", nunca un medicamento genérico.
 */
public abstract class Medicamento extends Producto {
    // Clase abstracta.
    // Hija de Producto: hereda sus datos y reglas; añade lote y caducidad.
    // Es padre de MedicamentoControlado y MedicamentoVentaLibre, que comparten esos datos.
    // Encapsulamiento: lote y caducidad son privados y sus setters validan las modificaciones.

    // Agregación compartida: Medicamento usa una calculadora externa al producto; no pertenece a cada instancia.
    /** Una sola instancia compartida: la calculadora no guarda estado. */
    private static final CalculadoraImpuesto IMPUESTO = new ImpuestoTasaCero();

    private String lote;
    private LocalDate fechaCaducidad;

    // Constructor que inicializa los datos comunes del producto, el lote y la caducidad.
    protected Medicamento(String codigo, String nombre, double precio, int stock,
                          String lote, LocalDate fechaCaducidad) {
        super(codigo, nombre, precio, stock);
        setLote(lote);
        setFechaCaducidad(fechaCaducidad);
    }

    // Devuelve el lote del medicamento.
    public String getLote() {
        return lote;
    }

    // Valida y normaliza el lote del medicamento.
    public final void setLote(String lote) {
        if (lote == null || lote.trim().isEmpty()) {
            throw new DatoInvalidoException("El lote del medicamento no puede estar vacío.");
        }
        this.lote = lote.trim().toUpperCase();
    }

    // Devuelve la fecha de caducidad.
    public LocalDate getFechaCaducidad() {
        return fechaCaducidad;
    }

    // Valida y asigna la fecha de caducidad.
    public final void setFechaCaducidad(LocalDate fechaCaducidad) {
        if (fechaCaducidad == null) {
            throw new DatoInvalidoException("La fecha de caducidad es obligatoria.");
        }
        this.fechaCaducidad = fechaCaducidad;
    }

    // Indica si la fecha de caducidad ya pasó.
    public boolean estaCaducado() {
        return fechaCaducidad.isBefore(LocalDate.now());
    }

    // Indica si caduca dentro del plazo y aún no está caducado.
    public boolean proximoACaducar(int dias) {
        LocalDate limite = LocalDate.now().plusDays(dias);
        return !estaCaducado() && !fechaCaducidad.isAfter(limite);
    }

    // Sobrescritura.
    // (Polimorfismo)
    /** Sobrescribe la regla de Producto: un medicamento caducado no se vende. */
    @Override
    public void validarParaVenta() {
        if (estaCaducado()) {
            throw new ProductoCaducadoException("El medicamento " + getNombre() + " (lote " + lote
                    + ") caducó el " + fechaCaducidad + " y no se puede vender.");
        }
    }

    // Sobrescritura.
    // (Polimorfismo)
    /** Los medicamentos pagan IVA tasa cero. */
    @Override
    public CalculadoraImpuesto getCalculadoraImpuesto() {
        return IMPUESTO;
    }
}
