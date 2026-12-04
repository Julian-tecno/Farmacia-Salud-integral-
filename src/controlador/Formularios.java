package controlador;

import javafx.scene.control.Label;
import util.Dinero;

/** Pequeñas utilidades para leer números de los campos de texto y mostrar errores. */
final class Formularios {

    // Constructor privado que impide instancias; las utilidades se usan de forma estática.
    private Formularios() {
    }

    // Muestra el mensaje de error y ajusta el tamaño de la ventana.
    static void mostrarError(Label etiqueta, String mensaje) {
        etiqueta.setText(mensaje);
        etiqueta.setVisible(true);
        etiqueta.setManaged(true);
        etiqueta.getScene().getWindow().sizeToScene();
    }

    // Oculta la etiqueta de error y libera su espacio en el formulario.
    static void ocultarError(Label etiqueta) {
        etiqueta.setVisible(false);
        etiqueta.setManaged(false);
    }

    /** Convierte el texto a entero; si no se puede, lanza una excepción con un mensaje claro. */
    static int leerEntero(String texto, String campo) {
        try {
            return Integer.parseInt(texto == null ? "" : texto.trim());
        } catch (NumberFormatException e) {
            throw new NumberFormatException("El campo \"" + campo + "\" debe ser un número entero.");
        }
    }

    // Interpreta una cantidad en pesos o informa qué campo contiene un valor inválido.
    static double leerDinero(String texto, String campo) {
        try {
            return Dinero.leer(texto);
        } catch (NumberFormatException e) {
            throw new NumberFormatException("El campo \"" + campo + "\" debe ser una cantidad en pesos.");
        }
    }
}
