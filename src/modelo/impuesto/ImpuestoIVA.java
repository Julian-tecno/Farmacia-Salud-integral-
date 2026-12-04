package modelo.impuesto;

import config.ConfiguracionFarmacia;

/** IVA general (16 %). Aplica a material de curación e higiene. */
public class ImpuestoIVA implements CalculadoraImpuesto {
    // Implementa la interfaz CalculadoraImpuesto.

    // Sobrescritura.
    // Calcula el IVA del subtotal.
    // (Polimorfismo)
    @Override
    public double calcular(double subtotal) {
        return subtotal * getTasa();
    }

    // Sobrescritura.
    // Devuelve la tasa de IVA configurada.
    // (Polimorfismo)
    @Override
    public double getTasa() {
        return ConfiguracionFarmacia.TASA_IVA;
    }
}
