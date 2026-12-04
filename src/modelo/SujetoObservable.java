package modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Patrón observador: mantiene y notifica a quienes observan el modelo.
 *
 * Guarda la lista de observadores y les avisa cuando algo cambia.
 * Es abstracta para que FarmaciaModelo la herede y reutilice este código.
 */
public abstract class SujetoObservable {
    // Clase abstracta.
    // Padre de FarmaciaModelo: le proporciona el registro de observadores y la notificación de eventos.
    // Encapsulamiento: protege la lista de observadores y permite modificarla solo mediante sus operaciones.

    // Agregación: este sujeto contiene referencias a observadores externos que pueden vivir independientemente.
    private final List<ObservadorModelo> observadores = new ArrayList<>();

    // Agrega el observador si no es nulo ni está registrado.
    public void agregarObservador(ObservadorModelo observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    // Elimina un observador de la lista.
    public void quitarObservador(ObservadorModelo observador) {
        observadores.remove(observador);
    }

    /** Avisa a todos los observadores de uno o varios eventos. */
    protected void notificar(EventoModelo... eventos) {
        // Se recorre una copia por si un observador se quita mientras se notifica
        for (ObservadorModelo o : new ArrayList<>(observadores)) {
            for (EventoModelo e : eventos) {
                o.modeloActualizado(e);
            }
        }
    }
}
