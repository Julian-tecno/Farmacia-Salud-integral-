package modelo.ventas;

import excepciones.RecetaInvalidaException;

/**
 * Datos de la receta que exige la venta de un medicamento controlado.
 * Los setters validan y lanzan RecetaInvalidaException si falta algo.
 */
public class RecetaMedica {
    // Encapsulamiento: mantiene privados los datos de la receta y valida sus cambios mediante setters.

    private String nombreMedico;
    private String cedulaProfesional;
    private String folioReceta;

    // Constructor que guarda los datos de la receta usando setters que validan cada campo.
    public RecetaMedica(String nombreMedico, String cedulaProfesional, String folioReceta) {
        setNombreMedico(nombreMedico);
        setCedulaProfesional(cedulaProfesional);
        setFolioReceta(folioReceta);
    }

    // Devuelve el nombre del médico.
    public String getNombreMedico() {
        return nombreMedico;
    }

    // Valida y guarda el nombre del médico sin espacios exteriores.
    public final void setNombreMedico(String nombreMedico) {
        if (nombreMedico == null || nombreMedico.trim().length() < 3) {
            throw new RecetaInvalidaException("Escribe el nombre completo del médico.");
        }
        this.nombreMedico = nombreMedico.trim();
    }

    // Devuelve la cédula profesional.
    public String getCedulaProfesional() {
        return cedulaProfesional;
    }

    /** En México la cédula profesional tiene de 7 a 8 dígitos. */
    public final void setCedulaProfesional(String cedulaProfesional) {
        if (cedulaProfesional == null || !cedulaProfesional.trim().matches("\\d{7,8}")) {
            throw new RecetaInvalidaException("La cédula profesional debe tener 7 u 8 dígitos.");
        }
        this.cedulaProfesional = cedulaProfesional.trim();
    }

    // Devuelve el folio de la receta.
    public String getFolioReceta() {
        return folioReceta;
    }

    // Valida y normaliza el folio de la receta.
    public final void setFolioReceta(String folioReceta) {
        if (folioReceta == null || folioReceta.trim().isEmpty()) {
            throw new RecetaInvalidaException("El folio de la receta es obligatorio.");
        }
        this.folioReceta = folioReceta.trim().toUpperCase();
    }

    // Sobrescritura.
    // Devuelve los datos de la receta como texto.
    @Override
    public String toString() {
        return "Dr(a). " + nombreMedico + " • Céd. " + cedulaProfesional + " • Folio " + folioReceta;
    }
}
