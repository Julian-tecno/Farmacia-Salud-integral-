package controlador;

import config.ConfiguracionFarmacia;
import excepciones.FarmaciaException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import modelo.FarmaciaModelo;

/** Pantalla de inicio de sesión. Al entrar, abre la ventana principal. */
public class LoginController {
    // Encapsulamiento: limita el acceso a los controles y dependencias de la pantalla de inicio.

    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblErrorLogin;
    @FXML private Button btnIniciarTurno;

    // Agregación: recibe referencias al modelo y a la ventana, que administra App por separado.
    private FarmaciaModelo modelo;
    private Stage ventana;

    // Configura el botón de inicio de turno y la indicación del usuario.
    @FXML
    private void initialize() {
        btnIniciarTurno.setOnAction(e -> iniciarTurno());
        btnIniciarTurno.setDefaultButton(true);   // Tecla Intro = iniciar
        txtUsuario.setPromptText("Usuario (" + ConfiguracionFarmacia.USUARIO_ADMIN + ")");
    }

    // Guarda el modelo y la ventana que utilizará el inicio de sesión.
    /** App llama a este método justo después de cargar el FXML. */
    public void inicializar(FarmaciaModelo modelo, Stage ventana) {
        this.modelo = modelo;
        this.ventana = ventana;
    }

    // Inicia la sesión y abre la ventana principal o muestra el error de acceso.
    private void iniciarTurno() {
        try {
            modelo.iniciarSesion(txtUsuario.getText(), txtPassword.getText());
            abrirVentanaPrincipal();
        } catch (FarmaciaException e) {
            lblErrorLogin.setText(e.getMessage());
            lblErrorLogin.setVisible(true);
            lblErrorLogin.setManaged(true);
            txtPassword.clear();
        }
    }

    // Carga e inicializa la ventana principal en el escenario actual.
    private void abrirVentanaPrincipal() {
        FXMLLoader loader = Vistas.cargar("VentanaPrincipal");
        VentanaPrincipalController principal = loader.getController();
        principal.inicializar(modelo, ventana);
        Parent raiz = loader.getRoot();
        // Objeto Scene que contiene la ventana principal.
        ventana.setScene(new Scene(raiz));
        ventana.setTitle(ConfiguracionFarmacia.NOMBRE_FARMACIA + " • Punto de Venta");
        ventana.setResizable(true);
        ventana.centerOnScreen();
    }
}
