package clubDeportivoSeneca.gui;

import java.awt.Component;
import java.time.format.DateTimeParseException;

import javax.swing.JOptionPane;

// cuadros de dialogo que usan varios paneles
public class Dialogos {

    // pide un texto, null si el usuario cancela
    public static String pedirTexto(Component padre, String mensaje) {
        return JOptionPane.showInputDialog(padre, mensaje);
    }

    // pide un texto con un valor inicial, null si el usuario cancela
    public static String pedirTexto(Component padre, String mensaje, String inicial) {
        return JOptionPane.showInputDialog(padre, mensaje, inicial);
    }

    // muestra una lista desplegable. devuelve la posicion elegida, o -1 si cancela
    public static int elegir(Component padre, String mensaje, String[] opciones) {
        // opciones numeradas
        String[] numeradas = new String[opciones.length];
        
        for (int i = 0; i < opciones.length; i++) {
            numeradas[i] = (i + 1) + ". " + opciones[i];
        }
        Object elegido = JOptionPane.showInputDialog(padre, mensaje, "Elegir",
                JOptionPane.QUESTION_MESSAGE, null, numeradas, numeradas[0]);
        
        if (elegido == null) {
            return -1;
        }
        
        for (int i = 0; i < numeradas.length; i++) {
            if (numeradas[i].equals(elegido)) {
                return i;
            }
        }
        return -1;
    }

    // texto para mostrar error de una excepción
    public static String mensajeDe(Exception ex) {
        if (ex instanceof NumberFormatException) {
            return "Escribe solo números enteros.";
        }
        if (ex instanceof DateTimeParseException) {
            return "La fecha debe tener el formato AAAA-MM-DD.";
        }
        if (ex.getMessage() == null || ex.getMessage().isEmpty()) {
            return ex.toString();
        }
        return ex.getMessage();
    }
}
