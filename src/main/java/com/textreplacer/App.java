package com.textreplacer;

import com.textreplacer.view.MainFrame;

import javax.swing.*;
import java.awt.*;

/**
 * Clase principal del programa.
 * Aquí arranca todo - configura la interfaz y muestra la ventana.
 * 
 * @author Proyecto TP3 - UNEG
 */
public class App {

    /** Nombre de la aplicación */
    public static final String APP_NAME = "Text Replacer";

    /** Versión de la aplicación */
    public static final String APP_VERSION = "1.0.0";

    /**
     * Método main - punto de entrada del programa.
     * Configura el look and feel y lanza la ventana principal.
     */
    public static void main(String[] args) {
        // Configurar el look and feel del sistema
        configureLookAndFeel();

        // Configurar renderizado
        configureRendering();

        // Lanzar la interfaz en el hilo de Swing
        SwingUtilities.invokeLater(() -> {
            try {
                MainFrame mainFrame = new MainFrame();
                mainFrame.setVisible(true);

                System.out.println("=================================");
                System.out.println("  " + APP_NAME + " v" + APP_VERSION);
                System.out.println("  Aplicación iniciada correctamente");
                System.out.println("=================================");

            } catch (Exception e) {
                showErrorAndExit("Error al iniciar la aplicación", e);
            }
        });
    }

    /**
     * Configura el look and feel para que se vea como el sistema operativo.
     */
    private static void configureLookAndFeel() {
        try {
            // Usar el look and feel del sistema
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            // Configuraciones adicionales de UI
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 5);

        } catch (Exception e) {
            System.err.println("No se pudo configurar el look and feel: " + e.getMessage());
        }
    }

    /**
     * Configura el renderizado para que el texto se vea mejor.
     */
    private static void configureRendering() {
        // Habilitar antialiasing para que las letras se vean suaves
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // Configurar comportamiento de JFileChooser
        System.setProperty("swing.defaultlaf", UIManager.getSystemLookAndFeelClassName());
    }

    /**
     * Muestra un error y cierra el programa.
     */
    private static void showErrorAndExit(String message, Exception exception) {
        String errorDetails = String.format(
                "%s\n\nDetalles: %s\n\nLa aplicación se cerrará.",
                message,
                exception.getMessage());

        JOptionPane.showMessageDialog(
                null,
                errorDetails,
                "Error Fatal",
                JOptionPane.ERROR_MESSAGE);

        exception.printStackTrace();
        System.exit(1);
    }

    /**
     * Obtiene información de la aplicación formateada.
     *
     * @return Información de la aplicación
     */
    public static String getAppInfo() {
        return String.format("%s v%s", APP_NAME, APP_VERSION);
    }

    /**
     * Obtiene información del sistema.
     *
     * @return Información del sistema
     */
    public static String getSystemInfo() {
        return String.format(
                "Java %s | %s %s | %s",
                System.getProperty("java.version"),
                System.getProperty("os.name"),
                System.getProperty("os.version"),
                System.getProperty("os.arch"));
    }
}
