package app;

import javax.swing.SwingUtilities;

//Clase principal que solo se encarga de iniciar la interfaz gráfica.

public class Main {
    public static void main(String[] args) {
        // Se ejecuta la creación de la ventana en el hilo de eventos de Swing
        SwingUtilities.invokeLater(() -> {
            Graficos ventana = new Graficos();
            ventana.setVisible(true); // Hace visible la ventana
        });
    }
}