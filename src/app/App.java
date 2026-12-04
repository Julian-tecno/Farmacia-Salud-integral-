package app;

import config.ConfiguracionFarmacia;
import controlador.LoginController;
import controlador.Vistas;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import modelo.FarmaciaModelo;
import modelo.ventas.FormateadorTicketTexto;
import persistencia.ConexionBD;
import persistencia.RepositorioCortesSQLite;
import persistencia.RepositorioMovimientosSQLite;
import persistencia.RepositorioProductosSQLite;
import persistencia.RepositorioVentasSQLite;

/**
 * Punto de entrada del programa: inicia JavaFX y prepara los componentes
 * principales de la farmacia antes de mostrar la pantalla de inicio de sesión.
 *
 * Aquí se "arma" toda la aplicación (punto central de composición): se crea la conexión,
 * los repositorios concretos de SQLite y el modelo. Es el ÚNICO lugar que
 * conoce las clases concretas; el resto del código trabaja con interfaces.
 * No declara atributos propios; su acción principal es preparar y mostrar la aplicación.
 *
 * Al compilar este archivo fuente (.java), Java genera App.class con bytecode
 * que ejecuta la JVM. El .class no es código fuente para editar o comentar:
 * si se cambia este archivo, hay que volver a compilar el proyecto.
 */
public class App extends Application {
    // App hereda de Application: recibe el ciclo de vida de JavaFX y redefine start para iniciar la farmacia.

    // Sobrescritura.
    // Inicializa los componentes y muestra el inicio de sesión al arrancar JavaFX.
    // Indica que este método redefine el start de Application, llamado por JavaFX al iniciar.
    @Override
    public void start(Stage ventana) {
        // Red de seguridad: cualquier error no previsto se muestra en un mensaje
        // en lugar de cerrar el programa de golpe.
        Thread.currentThread().setUncaughtExceptionHandler((hilo, error) -> {
            error.printStackTrace();
            Platform.runLater(() -> mostrarErrorGrave("Ocurrió un error inesperado: " + error.getMessage()));
        });

        // Agrupa la inicialización; si ocurre un error de ejecución, se atiende en el catch.
        try {
            // Objeto de conexión que centraliza el acceso a la base de datos configurada.
            ConexionBD conexion = new ConexionBD(ConfiguracionFarmacia.ARCHIVO_BD);
            conexion.inicializar();

            // Objeto del modelo que coordina inventario, ventas y persistencia.
            FarmaciaModelo modelo = new FarmaciaModelo(
                    // Repositorios concretos que guardan y consultan los datos en SQLite.
                    new RepositorioProductosSQLite(conexion),
                    new RepositorioVentasSQLite(conexion),
                    new RepositorioMovimientosSQLite(conexion),
                    new RepositorioCortesSQLite(conexion),
                    // Formateador que construye el contenido de los tickets como texto.
                    new FormateadorTicketTexto());
            modelo.iniciar();

            // Cargador que obtiene la vista de inicio de sesión y su controlador.
            FXMLLoader loader = Vistas.cargar("Login");
            // Controlador asociado a la vista para conectarla con el modelo y la ventana.
            LoginController login = loader.getController();
            login.inicializar(modelo, ventana);

            // Objeto raíz de la vista que se colocará dentro de la escena.
            Parent raiz = loader.getRoot();
            // Escena que contiene la vista y define el tamaño inicial de la ventana.
            ventana.setScene(new Scene(raiz, 1000, 680));
            ventana.setTitle(ConfiguracionFarmacia.NOMBRE_FARMACIA);
            ventana.show();
        } catch (RuntimeException e) {
            // Atrapa el error de arranque, lo informa y cierra JavaFX de forma controlada.
            // Excepción que contiene el error de ejecución ocurrido durante el arranque.
            e.printStackTrace();
            mostrarErrorGrave("No se pudo iniciar el sistema:\n" + e.getMessage());
            Platform.exit();
        }
    }

    // Muestra al usuario una alerta con el mensaje de error grave.
    private static void mostrarErrorGrave(String mensaje) {
        // Objeto Alert que presenta al usuario un mensaje de error crítico.
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje);
        alerta.setHeaderText("Farmacia Salud");
        alerta.showAndWait();
    }

    // Inicia la aplicación JavaFX con los argumentos recibidos.
    public static void main(String[] args) {
        launch(args);
    }
}
