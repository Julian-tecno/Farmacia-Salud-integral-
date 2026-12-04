package modelo.impuesto;

/**
 * INTERFAZ (contrato de servicio) para calcular impuestos.
 *
 * Cada producto devuelve "su" calculadora y la venta solo llama a calcular(),
 * sin saber si es IVA o tasa cero. Eso es POLIMORFISMO: el método que se
 * ejecuta se decide en tiempo de ejecución según el objeto real.
 */
public interface CalculadoraImpuesto {
    // Interfaz/contrato: CalculadoraImpuesto.

    /** Regresa el impuesto que corresponde a un subtotal. */
    double calcular(double subtotal);

    /** Regresa la tasa, por ejemplo 0.16 para IVA o 0.0 para tasa cero. */
    double getTasa();
}
