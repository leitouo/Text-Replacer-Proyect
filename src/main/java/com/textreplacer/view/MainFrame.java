package com.textreplacer.view;

import com.textreplacer.controller.SearchController;
import com.textreplacer.model.SearchOptions;
import com.textreplacer.model.SearchResult;
import com.textreplacer.view.components.*;
import com.textreplacer.view.dialogs.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

/**
 * Ventana principal de la aplicación Text Replacer.
 * <p>
 * Esta clase representa la interfaz gráfica principal del programa,
 * implementada con Swing. Contiene todos los componentes necesarios
 * para la búsqueda y reemplazo de texto en archivos.
 * </p>
 * 
 * <h3>Estructura de la ventana:</h3>
 * <ul>
 * <li>Panel superior: Selección de directorio</li>
 * <li>Panel central: Campos de búsqueda/reemplazo y opciones</li>
 * <li>Panel inferior: Tabla de resultados</li>
 * <li>Barra de estado: Progreso e información</li>
 * </ul>
 * 
 * @author Proyecto Técnicas de Programación 3
 * @version 1.0.0
 * @since 2026-01-25
 */
public class MainFrame extends JFrame {

    /** Título de la aplicación */
    private static final String APP_TITLE = "Text Replacer - Buscador y Reemplazador de Texto";

    /** Ancho inicial de la ventana */
    private static final int INITIAL_WIDTH = 900;

    /** Alto inicial de la ventana */
    private static final int INITIAL_HEIGHT = 700;

    // Componentes de la interfaz
    private DirectoryPanel directoryPanel;
    private SearchPanel searchPanel;
    private OptionsPanel optionsPanel;
    private ResultsPanel resultsPanel;

    // Barra de estado
    private JProgressBar progressBar;
    private JLabel statusLabel;

    // Menú
    private JMenuBar menuBar;

    // Controlador
    private SearchController controller;

    /**
     * Constructor de la ventana principal.
     */
    public MainFrame() {
        initializeController();
        initializeFrame();
        initializeMenuBar();
        initializeComponents();
        initializeLayout();
        initializeEventHandlers();
    }

    /**
     * Inicializa el controlador.
     */
    private void initializeController() {
        controller = new SearchController(this);
    }

    /**
     * Configura las propiedades básicas de la ventana.
     */
    private void initializeFrame() {
        setTitle(APP_TITLE);
        setSize(INITIAL_WIDTH, INITIAL_HEIGHT);
        setMinimumSize(new Dimension(700, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Icono de la aplicación (si existe)
        try {
            setIconImage(new ImageIcon(getClass().getResource("/icon.png")).getImage());
        } catch (Exception e) {
            // Usar icono por defecto
        }
    }

    /**
     * Inicializa la barra de menú.
     */
    private void initializeMenuBar() {
        menuBar = new JMenuBar();

        // Menú Archivo
        JMenu fileMenu = new JMenu("Archivo");
        fileMenu.setMnemonic(KeyEvent.VK_A);

        JMenuItem openDirItem = new JMenuItem("Abrir directorio...");
        openDirItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        openDirItem.addActionListener(e -> directoryPanel.selectDirectory());

        JMenuItem exitItem = new JMenuItem("Salir");
        exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
        exitItem.addActionListener(e -> {
            controller.cancelCurrentOperation();
            dispose();
            System.exit(0);
        });

        fileMenu.add(openDirItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // Menú Editar
        JMenu editMenu = new JMenu("Editar");
        editMenu.setMnemonic(KeyEvent.VK_E);

        JMenuItem clearResultsItem = new JMenuItem("Limpiar resultados");
        clearResultsItem.addActionListener(e -> {
            clearResults();
            setStatusMessage("Resultados limpiados");
        });

        editMenu.add(clearResultsItem);

        // Menú Buscar
        JMenu searchMenu = new JMenu("Buscar");
        searchMenu.setMnemonic(KeyEvent.VK_B);

        JMenuItem searchItem = new JMenuItem("Buscar");
        searchItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK));
        searchItem.addActionListener(e -> startSearch());

        JMenuItem replaceItem = new JMenuItem("Reemplazar todo");
        replaceItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, InputEvent.CTRL_DOWN_MASK));
        replaceItem.addActionListener(e -> startReplace());

        JMenuItem cancelItem = new JMenuItem("Cancelar operación");
        cancelItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0));
        cancelItem.addActionListener(e -> controller.cancelCurrentOperation());

        searchMenu.add(searchItem);
        searchMenu.add(replaceItem);
        searchMenu.addSeparator();
        searchMenu.add(cancelItem);

        // Menú Ayuda
        JMenu helpMenu = new JMenu("Ayuda");
        helpMenu.setMnemonic(KeyEvent.VK_Y);

        JMenuItem aboutItem = new JMenuItem("Acerca de...");
        aboutItem.addActionListener(e -> showAboutDialog());

        JMenuItem helpItem = new JMenuItem("Guía de uso");
        helpItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        helpItem.addActionListener(e -> showHelpDialog());

        helpMenu.add(helpItem);
        helpMenu.addSeparator();
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(searchMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    /**
     * Inicializa los componentes de la interfaz.
     */
    private void initializeComponents() {
        // Panel de directorio
        directoryPanel = new DirectoryPanel();

        // Panel de búsqueda
        searchPanel = new SearchPanel();
        searchPanel.setSearchButtonListener(e -> startSearch());
        searchPanel.setReplaceButtonListener(e -> startReplace());
        searchPanel.setReplaceAllButtonListener(e -> startReplace());

        // Panel de opciones
        optionsPanel = new OptionsPanel();

        // Panel de resultados
        resultsPanel = new ResultsPanel();
        resultsPanel.setRowDoubleClickListener(this::onResultDoubleClick);

        // Barra de estado
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(new Dimension(200, 20));

        statusLabel = new JLabel("Listo");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
    }

    /**
     * Organiza los componentes en el layout de la ventana.
     */
    private void initializeLayout() {
        setLayout(new BorderLayout(5, 5));

        // Panel superior (directorio + búsqueda + opciones)
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        topPanel.add(directoryPanel, BorderLayout.NORTH);

        JPanel searchOptionsPanel = new JPanel(new BorderLayout(10, 5));
        searchOptionsPanel.add(searchPanel, BorderLayout.CENTER);
        searchOptionsPanel.add(optionsPanel, BorderLayout.EAST);

        topPanel.add(searchOptionsPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        // Panel central (resultados)
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 5, 10));
        centerPanel.add(resultsPanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // Panel inferior (barra de estado)
        JPanel statusPanel = new JPanel(new BorderLayout(5, 0));
        statusPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.GRAY),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));

        statusPanel.add(statusLabel, BorderLayout.CENTER);
        statusPanel.add(progressBar, BorderLayout.EAST);

        add(statusPanel, BorderLayout.SOUTH);
    }

    /**
     * Configura los manejadores de eventos.
     */
    private void initializeEventHandlers() {
        // Cerrar aplicación
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controller.cancelCurrentOperation();
            }
        });

        // Atajos de teclado globales
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
            if (e.getID() == KeyEvent.KEY_PRESSED && e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                if (controller.isOperationRunning()) {
                    controller.cancelCurrentOperation();
                    setStatusMessage("Operación cancelada");
                    return true;
                }
            }
            return false;
        });
    }

    /**
     * Inicia la operación de búsqueda.
     */
    public void startSearch() {
        File directory = directoryPanel.getSelectedDirectory();
        String searchText = searchPanel.getSearchText();

        if (directory == null) {
            showError("Sin directorio", "Por favor seleccione un directorio.");
            return;
        }

        if (searchText.isEmpty()) {
            showError("Sin texto", "Por favor ingrese texto a buscar.");
            return;
        }

        // Obtener opciones actuales
        SearchOptions options = buildSearchOptions();
        controller.setSearchOptions(options);

        // Iniciar búsqueda
        controller.startSearch(directory, searchText);
    }

    /**
     * Inicia la operación de reemplazo.
     */
    public void startReplace() {
        String replaceText = searchPanel.getReplaceText();
        controller.startReplace(replaceText);
    }

    /**
     * Construye las opciones de búsqueda desde los controles de la GUI.
     *
     * @return Opciones configuradas
     */
    private SearchOptions buildSearchOptions() {
        return new SearchOptions.Builder()
                .caseSensitive(optionsPanel.isCaseSensitive())
                .useRegex(optionsPanel.isUseRegex())
                .recursive(optionsPanel.isRecursive())
                .createBackup(optionsPanel.isCreateBackup())
                .extensionsFromString(optionsPanel.getExtensionsFilter())
                .build();
    }

    /**
     * Manejador para doble clic en un resultado.
     *
     * @param result Resultado seleccionado
     */
    private void onResultDoubleClick(SearchResult result) {
        String replaceText = searchPanel.getReplaceText();
        controller.showPreview(result, replaceText);
    }

    /**
     * Actualiza el estado de la interfaz cuando hay búsqueda en progreso.
     *
     * @param searching true si está buscando
     */
    public void setSearching(boolean searching) {
        searchPanel.setEnabled(!searching);
        optionsPanel.setEnabled(!searching);
        directoryPanel.setEnabled(!searching);

        if (searching) {
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        } else {
            setCursor(Cursor.getDefaultCursor());
            progressBar.setValue(0);
        }
    }

    /**
     * Actualiza la barra de progreso.
     *
     * @param percent Porcentaje de progreso (0-100)
     */
    public void setProgress(int percent) {
        SwingUtilities.invokeLater(() -> {
            progressBar.setValue(percent);
            progressBar.setString(percent + "%");
        });
    }

    /**
     * Actualiza el mensaje de estado.
     *
     * @param message Mensaje a mostrar
     */
    public void setStatusMessage(String message) {
        SwingUtilities.invokeLater(() -> statusLabel.setText(message));
    }

    /**
     * Agrega un resultado de búsqueda a la tabla.
     *
     * @param result Resultado a agregar
     */
    public void addSearchResult(SearchResult result) {
        SwingUtilities.invokeLater(() -> resultsPanel.addResult(result));
    }

    /**
     * Limpia todos los resultados de la tabla.
     */
    public void clearResults() {
        SwingUtilities.invokeLater(() -> resultsPanel.clearResults());
    }

    /**
     * Muestra un mensaje de error.
     *
     * @param title   Título del diálogo
     * @param message Mensaje
     */
    public void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Muestra un mensaje informativo.
     *
     * @param title   Título
     * @param message Mensaje
     */
    public void showInfo(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Muestra el diálogo "Acerca de".
     */
    private void showAboutDialog() {
        AboutDialog dialog = new AboutDialog(this);
        dialog.setVisible(true);
    }

    /**
     * Muestra el diálogo de ayuda.
     */
    private void showHelpDialog() {
        String helpText = """
                GUÍA DE USO - TEXT REPLACER
                ============================

                1. SELECCIONAR DIRECTORIO
                   Haga clic en "Examinar" para elegir el directorio donde buscar.

                2. INGRESAR TEXTO
                   - Buscar: Escriba el texto que desea encontrar.
                   - Reemplazar: Escriba el texto de reemplazo (opcional).

                3. CONFIGURAR OPCIONES
                   - Case Sensitive: Distinguir mayúsculas de minúsculas.
                   - Regex: Usar expresiones regulares.
                   - Recursivo: Buscar en subdirectorios.
                   - Crear Backup: Crear copia de seguridad antes de modificar.
                   - Extensiones: Filtrar por tipo de archivo (ej: txt,java,xml).

                4. EJECUTAR
                   - Buscar (Ctrl+F): Inicia la búsqueda.
                   - Reemplazar (Ctrl+H): Reemplaza todas las coincidencias.
                   - Escape: Cancela la operación actual.

                5. RESULTADOS
                   - Doble clic en un resultado para ver la vista previa.
                   - Los resultados muestran archivo, línea y contenido.

                ATAJOS DE TECLADO:
                   Ctrl+O  - Abrir directorio
                   Ctrl+F  - Buscar
                   Ctrl+H  - Reemplazar
                   Escape  - Cancelar
                   F1      - Ayuda
                """;

        JTextArea textArea = new JTextArea(helpText);
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));

        JOptionPane.showMessageDialog(this, scrollPane, "Guía de Uso",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Obtiene el controlador de la aplicación.
     *
     * @return Controlador
     */
    public SearchController getController() {
        return controller;
    }
}
