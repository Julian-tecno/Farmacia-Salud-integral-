package controlador;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Ayudante para cargar archivos FXML y mostrar diálogos y alertas.
 * Solo tiene métodos estáticos porque no guarda estado: así no se repite
 * el mismo código de "cargar FXML / crear Stage" en cada controlador.
 */
public final class Vistas {
    // Encapsulamiento: oculta la ruta interna de las vistas y expone su carga mediante métodos estáticos.

    private static final String CARPETA = "/vista/";

    // Constructor privado que impide instancias; las operaciones de vistas son estáticas.
    private Vistas() {
    }

    /** Carga una vista FXML y permite obtener su elemento raíz y su controlador. */
    public static FXMLLoader cargar(String nombreSinExtension) {
        // Objeto FXMLLoader que carga la vista y expone su raíz y controlador.
        FXMLLoader loader = new FXMLLoader(Vistas.class.getResource(CARPETA + nombreSinExtension + ".fxml"));
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo cargar la pantalla " + nombreSinExtension + ".fxml: "
                    + e.getMessage(), e);
        }
        return loader;
    }

    /** Muestra una ventana modal (bloquea la de atrás) y espera a que se cierre. */
    public static void mostrarDialogo(Window duenio, Parent raiz, String titulo) {
        // Objeto Stage que representa la ventana modal.
        Stage dialogo = new Stage();
        if (duenio != null) {
            dialogo.initOwner(duenio);
        }
        dialogo.initModality(Modality.APPLICATION_MODAL);
        dialogo.setTitle(titulo);
        dialogo.setResizable(false);
        // Objeto Scene que contiene la vista mostrada en el diálogo.
        dialogo.setScene(new Scene(raiz));
        dialogo.showAndWait();
    }

    // Cierra la ventana que contiene el nodo proporcionado.
    public static void cerrar(javafx.scene.Node nodoDeLaVentana) {
        ((Stage) nodoDeLaVentana.getScene().getWindow()).close();
    }

    // ------------------------------------------------------------------
    // Alertas con el diseño de DialogoAlerta.fxml
    // ------------------------------------------------------------------

    // Muestra una alerta de éxito con el título y mensaje indicados.
    public static void exito(Window duenio, String titulo, String mensaje) {
        alerta(duenio, DialogoAlertaController.Tipo.EXITO, titulo, mensaje, false);
    }

    // Muestra un aviso del sistema con el mensaje indicado.
    public static void aviso(Window duenio, String mensaje) {
        alerta(duenio, DialogoAlertaController.Tipo.AVISO, "Aviso del sistema", mensaje, false);
    }

    // Muestra una alerta de error con el mensaje indicado.
    public static void error(Window duenio, String mensaje) {
        alerta(duenio, DialogoAlertaController.Tipo.ERROR, "No se pudo completar", mensaje, false);
    }

    /** Regresa true si el usuario presionó Aceptar. */
    public static boolean confirmar(Window duenio, String titulo, String mensaje) {
        return alerta(duenio, DialogoAlertaController.Tipo.AVISO, titulo, mensaje, true);
    }

    // Abre la alerta personalizada o usa la alerta estándar si no puede cargarla.
    private static boolean alerta(Window duenio, DialogoAlertaController.Tipo tipo, String titulo,
                                  String mensaje, boolean conCancelar) {
        try {
            FXMLLoader loader = cargar("DialogoAlerta");
            DialogoAlertaController c = loader.getController();
            c.configurar(tipo, titulo, mensaje, conCancelar);
            mostrarDialogo(duenio, loader.getRoot(), titulo);
            return c.isAceptado();
        } catch (RuntimeException e) {
            // Si el FXML no carga, usamos la alerta estándar de JavaFX
            Alert a = new Alert(conCancelar ? Alert.AlertType.CONFIRMATION : Alert.AlertType.INFORMATION, mensaje);
            a.setHeaderText(titulo);
            return a.showAndWait().filter(b -> b == ButtonType.OK).isPresent();
        }
    }
}
