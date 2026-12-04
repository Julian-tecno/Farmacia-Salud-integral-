package config;

/**
 * Constantes globales del sistema (miembros estáticos y finales).
 *
 * Son valores de CONFIGURACIÓN que nunca cambian mientras corre el programa,
 * por eso es correcto que sean estáticos: no guardan estado del dominio.
 * El constructor es privado para que nadie pueda crear objetos de esta clase.
 * No hay composición ni agregación entre instancias: solo expone constantes estáticas.
 */
public final class ConfiguracionFarmacia {

    public static final String NOMBRE_FARMACIA = "Farmacia Salud ∫";

    /** Tasa de IVA general en México (16 %). */
    public static final double TASA_IVA = 0.16;

    /** Archivo de la base de datos SQLite (se crea junto al proyecto). */
    public static final String ARCHIVO_BD = "farmacia.db";

    /** Si un producto tiene este stock o menos, se marca "POCO STOCK". */
    public static final int STOCK_MINIMO = 5;

    /** Días de anticipación para avisar que un medicamento está por caducar. */
    public static final int DIAS_AVISO_CADUCIDAD = 30;

    /** Usuario de acceso  */
    public static final String USUARIO_ADMIN = "admin";
    public static final String PASSWORD_ADMIN = "1234";

    // Constructor privado que impide instancias; la clase solo contiene constantes.
    private ConfiguracionFarmacia() {
    }
}
