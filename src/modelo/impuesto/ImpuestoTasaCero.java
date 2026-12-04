package modelo.impuesto;

/** Tasa 0 %. En México los medicamentos de patente pagan IVA tasa cero. */
public class ImpuestoTasaCero implements CalculadoraImpuesto {
    // Implementa la interfaz CalculadoraImpuesto.

    // Sobrescritura.
    // Devuelve cero como impuesto del subtotal.
    // (Polimorfismo)
    @Override
    public double calcular(double subtotal) {
        return 0.0;
    }

    // Sobrescritura.
    // Devuelve la tasa de impuesto cero.
    // (Polimorfismo)
    @Override
    public double getTasa() {
        return 0.0;
    }
}
