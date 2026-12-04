package modelo.ventas;

import excepciones.DatoInvalidoException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import util.Dinero;

/**
 * Corte de caja de un día: suma lo cobrado en efectivo y con tarjeta y
 * compara el efectivo esperado contra el que el cajero contó físicamente.
 */
public class CorteCaja {
    // Encapsulamiento: protege los datos del corte y permite registrar el efectivo por una operación controlada.

    private final LocalDate fecha;
    // Agregación: CorteCaja es el contenedor de resúmenes copiados desde el repositorio;
    // cada ResumenVenta puede consultarse y existir sin este corte.
    private final List<ResumenVenta> ventas;
    private double efectivoContado;
    private boolean realizado;

    // Constructor que valida la fecha y guarda una copia de las ventas del corte.
    public CorteCaja(LocalDate fecha, List<ResumenVenta> ventas) {
        if (fecha == null) {
            throw new DatoInvalidoException("La fecha del corte es obligatoria.");
        }
        this.fecha = fecha;
        this.ventas = new ArrayList<>(ventas == null ? List.of() : ventas);
    }

    // Devuelve la fecha del corte.
    public LocalDate getFecha() {
        return fecha;
    }

    // Devuelve una vista de solo lectura de las ventas.
    public List<ResumenVenta> getVentas() {
        return Collections.unmodifiableList(ventas);
    }

    // Devuelve el número de ventas del corte.
    public int getNumeroVentas() {
        return ventas.size();
    }

    // Calcula el total redondeado de ventas en efectivo.
    public double getTotalEfectivo() {
        return Dinero.redondear(ventas.stream().filter(ResumenVenta::esEfectivo)
                .mapToDouble(ResumenVenta::getTotal).sum());
    }

    // Calcula el total redondeado de ventas que no son en efectivo.
    public double getTotalTarjeta() {
        return Dinero.redondear(ventas.stream().filter(v -> !v.esEfectivo())
                .mapToDouble(ResumenVenta::getTotal).sum());
    }

    // Calcula el total general redondeado del corte.
    public double getTotalGeneral() {
        return Dinero.redondear(getTotalEfectivo() + getTotalTarjeta());
    }

    // Devuelve el efectivo contado.
    public double getEfectivoContado() {
        return efectivoContado;
    }

    /** Registra el efectivo contado y marca el corte como realizado. */
    public void registrarEfectivoContado(double efectivoContado) {
        if (efectivoContado < 0) {
            throw new DatoInvalidoException("El efectivo contado no puede ser negativo.");
        }
        this.efectivoContado = Dinero.redondear(efectivoContado);
        this.realizado = true;
    }

    /** Positivo = sobra dinero, negativo = falta dinero. */
    public double getDiferencia() {
        return Dinero.redondear(efectivoContado - getTotalEfectivo());
    }

    // Indica si se registró el efectivo contado.
    public boolean isRealizado() {
        return realizado;
    }
}
