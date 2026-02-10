package com.textreplacer.view.dialogs;

import javax.swing.*;
import java.awt.*;

/**
 * Diálogo "Acerca de" de la aplicación.
 * <p>
 * Muestra información sobre la aplicación, versión,
 * autores e información académica.
 * </p>
 * 
 * @author Proyecto Técnicas de Programación 3
 * @version 1.0.0
 * @since 2026-01-25
 */
public class AboutDialog extends JDialog {

    /** Versión de la aplicación */
    private static final String VERSION = "1.0.0";

    /** Año de desarrollo */
    private static final String YEAR = "2026";

    /**
     * Constructor del diálogo.
     *
     * @param parent Ventana padre
     */
    public AboutDialog(Frame parent) {
        super(parent, "Acerca de Text Replacer", true);
        initializeComponents();
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    /**
     * Inicializa los componentes del diálogo.
     */
    private void initializeComponents() {
        setLayout(new BorderLayout(10, 10));

        // Panel principal
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        mainPanel.setBackground(Color.WHITE);

        // Título
        JLabel titleLabel = new JLabel("Text Replacer");
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        titleLabel.setForeground(new Color(70, 130, 180));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Subtítulo
        JLabel subtitleLabel = new JLabel("Buscador y Reemplazador de Texto");
        subtitleLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Versión
        JLabel versionLabel = new JLabel("Versión " + VERSION);
        versionLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        versionLabel.setForeground(Color.GRAY);
        versionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Separador
        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(300, 1));

        // Descripción
        JTextArea descriptionArea = new JTextArea();
        descriptionArea.setText(
                "Programa para buscar y reemplazar cadenas de texto\n" +
                        "en múltiples archivos dentro de un directorio.\n\n" +
                        "Características:\n" +
                        "• Búsqueda recursiva en subdirectorios\n" +
                        "• Soporte para expresiones regulares\n" +
                        "• Vista previa antes de reemplazar\n" +
                        "• Creación automática de backups\n" +
                        "• Filtrado por extensión de archivo");
        descriptionArea.setEditable(false);
        descriptionArea.setOpaque(false);
        descriptionArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        descriptionArea.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Información académica
        JPanel academicPanel = new JPanel();
        academicPanel.setLayout(new BoxLayout(academicPanel, BoxLayout.Y_AXIS));
        academicPanel.setOpaque(false);
        academicPanel.setBorder(BorderFactory.createTitledBorder("Información Académica"));

        JLabel uniLabel = new JLabel("Universidad Nacional Experimental de Guayana");
        uniLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        uniLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel courseLabel = new JLabel("Técnicas de Programación 3");
        courseLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        courseLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel profLabel = new JLabel("Profesora: Dubraska Roca");
        profLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        profLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel periodLabel = new JLabel("Período: 2025-2 | Sección: 3");
        periodLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        periodLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        academicPanel.add(uniLabel);
        academicPanel.add(Box.createVerticalStrut(3));
        academicPanel.add(courseLabel);
        academicPanel.add(Box.createVerticalStrut(3));
        academicPanel.add(profLabel);
        academicPanel.add(Box.createVerticalStrut(3));
        academicPanel.add(periodLabel);

        // Copyright
        JLabel copyrightLabel = new JLabel("© " + YEAR + " - Proyecto Académico");
        copyrightLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
        copyrightLabel.setForeground(Color.GRAY);
        copyrightLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Agregar componentes
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(5));
        mainPanel.add(subtitleLabel);
        mainPanel.add(Box.createVerticalStrut(5));
        mainPanel.add(versionLabel);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(separator);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(descriptionArea);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(academicPanel);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(copyrightLabel);

        add(mainPanel, BorderLayout.CENTER);

        // Botón cerrar
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton closeButton = new JButton("Cerrar");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }
}
