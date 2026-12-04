package persistencia;

import excepciones.PersistenciaException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Se encarga de abrir conexiones a SQLite y de crear las tablas.
 *
 * Es un objeto normal (no estático) que se crea UNA vez en App y se pasa a los
 * repositorios por su constructor. Así las pruebas pueden usar otro archivo
 * de base de datos sin tocar el código.
 */
public class ConexionBD {
    // Encapsulamiento: mantiene privada la URL para que la conexión se obtenga mediante el método controlado.

    private final String url;

    // Constructor que valida la ruta y prepara la URL JDBC para conectarse a SQLite.
    public ConexionBD(String rutaArchivo) {
        if (rutaArchivo == null || rutaArchivo.isBlank()) {
            throw new IllegalArgumentException("La ruta de la base de datos es obligatoria.");
        }
        this.url = "jdbc:sqlite:" + rutaArchivo;
    }

    /** Abre una conexión nueva con llaves foráneas activadas. Quien la pide la cierra. */
    public Connection obtener() throws SQLException {
        Connection c = DriverManager.getConnection(url);
        try (Statement st = c.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return c;
    }

    /**
     * Crea las tablas (schema.sql), actualiza bases viejas que no tengan las
     * columnas nuevas y, si no hay productos, carga datos de ejemplo.
     */
    public void inicializar() {
        try (Connection c = obtener(); Statement st = c.createStatement()) {
            ejecutarScript(st, leerRecurso("schema.sql"));
            migrarColumnas(c);
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM producto")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    ejecutarScript(st, leerRecurso("datos_iniciales.sql"));
                }
            }
        } catch (SQLException | IOException e) {
            throw new PersistenciaException("No se pudo preparar la base de datos: " + e.getMessage(), e);
        }
    }

    /** Lee un .sql que está junto a esta clase (dentro de src/persistencia). */
    private String leerRecurso(String nombre) throws IOException {
        try (InputStream in = ConexionBD.class.getResourceAsStream(nombre)) {
            if (in == null) {
                throw new IOException("No se encontró el archivo " + nombre + " en el paquete persistencia.");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    /** Quita comentarios "--" y ejecuta cada instrucción separada por ';'. */
    private void ejecutarScript(Statement st, String script) throws SQLException {
        // Objeto StringBuilder que reúne el script sin sus comentarios.
        StringBuilder sinComentarios = new StringBuilder();
        for (String linea : script.split("\\R")) {
            if (!linea.trim().startsWith("--")) {
                sinComentarios.append(linea).append('\n');
            }
        }
        for (String instruccion : sinComentarios.toString().split(";")) {
            if (!instruccion.isBlank()) {
                st.execute(instruccion);
            }
        }
    }

    /** Si la BD se creó con el esquema anterior, le agrega las columnas que faltan. */
    private void migrarColumnas(Connection c) throws SQLException {
        agregarColumnaSiFalta(c, "producto", "es_antibiotico", "INTEGER NOT NULL DEFAULT 0");
        agregarColumnaSiFalta(c, "producto", "unidades_empaque", "INTEGER NOT NULL DEFAULT 1");
        agregarColumnaSiFalta(c, "producto", "precio_empaque", "REAL NOT NULL DEFAULT 0");
        agregarColumnaSiFalta(c, "venta", "cajero", "TEXT");
        agregarColumnaSiFalta(c, "detalle_venta", "impuesto", "REAL NOT NULL DEFAULT 0");
        agregarColumnaSiFalta(c, "receta", "codigo_producto", "TEXT");
    }

    // Agrega una columna al esquema solo si aún no existe en la tabla.
    private void agregarColumnaSiFalta(Connection c, String tabla, String columna, String definicion)
            throws SQLException {
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA table_info(" + tabla + ")")) {
            while (rs.next()) {
                if (rs.getString("name").equalsIgnoreCase(columna)) {
                    return;
                }
            }
        }
        try (Statement st = c.createStatement()) {
            st.execute("ALTER TABLE " + tabla + " ADD COLUMN " + columna + " " + definicion);
        }
    }

    // ------------------------------------------------------------------
    // Ayudantes de transacción (se usan en el bloque finally)
    // ------------------------------------------------------------------

    // Revierte la transacción de la conexión, ignorando errores al hacerlo.
    public static void deshacer(Connection c) {
        if (c != null) {
            try {
                c.rollback();
            } catch (SQLException ignorada) {
                // Si ni el rollback funciona, no hay más que hacer aquí.
            }
        }
    }

    // Restablece el modo automático y cierra la conexión, si está disponible.
    public static void cerrar(Connection c) {
        if (c != null) {
            try {
                c.setAutoCommit(true);
                c.close();
            } catch (SQLException ignorada) {
                // La conexión ya no sirve; se ignora.
            }
        }
    }
}
