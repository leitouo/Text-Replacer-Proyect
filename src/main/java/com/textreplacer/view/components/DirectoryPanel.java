package com.textreplacer.view.components;

import javax.swing.*;
import java.awt.*;
import java.io.File;

/**
 * Panel para selección de directorio de trabajo.
 * <p>
 * Proporciona un campo de texto para mostrar el directorio actual
 * y un botón para abrir el diálogo de selección de directorios.
 * </p>
 * 
 * @author Proyecto Técnicas de Programación 3
 * @version 1.0.0
 * @since 2026-01-25
 */
public class DirectoryPanel extends JPanel {

    /** Campo de texto para mostrar la ruta del directorio */
    private JTextField txtDirectory;

    /** Botón para seleccionar directorio */
    private JButton btnBrowse;

    /** Directorio seleccionado actualmente */
    private File selectedDirectory;

    /** Selector de archivos */
    private JFileChooser fileChooser;

    /**
     * Constructor del panel.
     */
    public DirectoryPanel() {
        initializeComponents();
        initializeLayout();
    }

    /**
     * Inicializa los componentes.
     */
    private void initializeComponents() {
        // Campo de texto
        txtDirectory = new JTextField();
        txtDirectory.setEditable(false);
        txtDirectory.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        txtDirectory.setToolTipText("Directorio seleccionado para búsqueda");

        // Botón de explorar
        btnBrowse = new JButton("Examinar...");
        btnBrowse.setToolTipText("Seleccionar directorio");
        btnBrowse.addActionListener(e -> selectDirectory());

        // Selector de archivos
        fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        fileChooser.setDialogTitle("Seleccionar directorio para búsqueda");

        // Establecer directorio actual como inicial
        fileChooser.setCurrentDirectory(new File(System.getProperty("user.home")));
    }

    /**
     * Configura el layout del panel.
     */
    private void initializeLayout() {
        setLayout(new BorderLayout(10, 0));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Directorio"),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));

        add(txtDirectory, BorderLayout.CENTER);
        add(btnBrowse, BorderLayout.EAST);
    }

    /**
     * Abre el diálogo de selección de directorio.
     */
    public void selectDirectory() {
        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            setSelectedDirectory(fileChooser.getSelectedFile());
        }
    }

    /**
     * Establece el directorio seleccionado.
     *
     * @param directory Directorio a establecer
     */
    public void setSelectedDirectory(File directory) {
        this.selectedDirectory = directory;
        if (directory != null) {
            txtDirectory.setText(directory.getAbsolutePath());
            fileChooser.setCurrentDirectory(directory);
        } else {
            txtDirectory.setText("");
        }
    }

    /**
     * Obtiene el directorio seleccionado.
     *
     * @return Directorio actual o null
     */
    public File getSelectedDirectory() {
        return selectedDirectory;
    }

    /**
     * Obtiene la ruta del directorio como texto.
     *
     * @return Ruta del directorio
     */
    public String getDirectoryPath() {
        return txtDirectory.getText();
    }

    /**
     * Verifica si hay un directorio seleccionado.
     *
     * @return true si hay directorio válido
     */
    public boolean hasValidDirectory() {
        return selectedDirectory != null && selectedDirectory.isDirectory();
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        btnBrowse.setEnabled(enabled);
        txtDirectory.setEnabled(enabled);
    }
}
