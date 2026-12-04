package persistencia;

import java.time.LocalDate;
import modelo.ventas.CorteCaja;

/** INTERFAZ de persistencia de cortes de caja. */
public interface RepositorioCortes {
    // Interfaz/contrato: RepositorioCortes.

    // Guarda un corte de caja asociado al usuario que lo realizó.
    void guardar(CorteCaja corte, String usuario);

    // Indica si ya existe un corte para la fecha indicada.
    boolean existeCorte(LocalDate fecha);
}
