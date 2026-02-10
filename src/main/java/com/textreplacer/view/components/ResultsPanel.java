package com.textreplacer.view.components;

import com.textreplacer.model.SearchResult;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Panel para mostrar los resultados de búsqueda en una tabla.
 * <p>
 * Proporciona una tabla con los resultados de búsqueda, incluyendo
 * archivo, línea, contenido y texto coincidente. Soporta doble clic
 * para abrir vista previa.
 * </p>
 * 
 * @author Proyecto Técnicas de Programación 3
 * @version 1.0.0
 * @since 2026-01-25
 */
public class ResultsPanel extends JPanel {

    /** Tabla de resultados */
    private JTable table;

    /** Modelo de datos de la tabla */
    private ResultsTableModel tableModel;

    /** Scroll pane para la tabla */
    private JScrollPane scrollPane;

    /** Label con contador de resultados */
    private JLabel lblCount;

    /** Lista de resultados de búsqueda */
    private List<SearchResult> results;

    /** Listener para doble clic en filas */
    private Consumer<SearchResult> rowDoubleClickListener;

    /**
     * Constructor del panel.
     */
    public ResultsPanel() {
        this.results = new ArrayList<>();
        initializeComponents();
        initializeLayout();
        initializeEventHandlers();
    }

    /**
     * Inicializa los componentes.
     */
    private void initializeComponents() {
        // Modelo de tabla
        tableModel = new ResultsTableModel();

        // Tabla
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(22);
        table.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);

        // Configurar anchos de columna
        TableColumnModel columnModel = table.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(200); // Archivo
        columnModel.getColumn(1).setPreferredWidth(60); // Línea
        columnModel.getColumn(2).setPreferredWidth(400); // Contenido
        columnModel.getColumn(3).setPreferredWidth(100); // Coincidencia

        // Renderer para resaltar texto
        table.setDefaultRenderer(Object.class, new HighlightCellRenderer());

        // Header
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        header.setBackground(new Color(70, 130, 180));
        header.setForeground(Color.WHITE);

        // Scroll pane
        scrollPane = new JScrollPane(table);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        // Label de contador
        lblCount = new JLabel("0 resultados");
        lblCount.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 11));
    }

    /**
     * Configura el layout del panel.
     */
    private void initializeLayout() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Resultados"),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));

        add(scrollPane, BorderLayout.CENTER);
        add(lblCount, BorderLayout.SOUTH);
    }

    /**
     * Configura los manejadores de eventos.
     */
    private void initializeEventHandlers() {
        // Doble clic en fila
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row >= 0 && row < results.size() && rowDoubleClickListener != null) {
                        rowDoubleClickListener.accept(results.get(row));
                    }
                }
            }
        });

        // Menú contextual
        JPopupMenu popupMenu = createPopupMenu();
        table.setComponentPopupMenu(popupMenu);
    }

    /**
     * Crea el menú contextual.
     *
     * @return Menú popup
     */
    private JPopupMenu createPopupMenu() {
        JPopupMenu menu = new JPopupMenu();

        JMenuItem openItem = new JMenuItem("Abrir archivo");
        openItem.addActionListener(e -> openSelectedFile());

        JMenuItem copyItem = new JMenuItem("Copiar línea");
        copyItem.addActionListener(e -> copySelectedLine());

        JMenuItem copyPathItem = new JMenuItem("Copiar ruta");
        copyPathItem.addActionListener(e -> copySelectedPath());

        menu.add(openItem);
        menu.addSeparator();
        menu.add(copyItem);
        menu.add(copyPathItem);

        return menu;
    }

    /**
     * Abre el archivo del resultado seleccionado.
     */
    private void openSelectedFile() {
        int row = table.getSelectedRow();
        if (row >= 0 && row < results.size()) {
            SearchResult result = results.get(row);
            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(result.getFile());
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "No se pudo abrir el archivo: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Copia la línea del resultado seleccionado al portapapeles.
     */
    private void copySelectedLine() {
        int row = table.getSelectedRow();
        if (row >= 0 && row < results.size()) {
            String line = results.get(row).getLineContent();
            copyToClipboard(line);
        }
    }

    /**
     * Copia la ruta del resultado seleccionado al portapapeles.
     */
    private void copySelectedPath() {
        int row = table.getSelectedRow();
        if (row >= 0 && row < results.size()) {
            String path = results.get(row).getFilePath();
            copyToClipboard(path);
        }
    }

    /**
     * Copia texto al portapapeles.
     *
     * @param text Texto a copiar
     */
    private void copyToClipboard(String text) {
        java.awt.datatransfer.StringSelection selection = new java.awt.datatransfer.StringSelection(text);
        java.awt.Toolkit.getDefaultToolkit().getSystemClipboard()
                .setContents(selection, selection);
    }

    /**
     * Agrega un resultado a la tabla.
     *
     * @param result Resultado a agregar
     */
    public void addResult(SearchResult result) {
        results.add(result);
        tableModel.addRow(new Object[] {
                result.getFileName(),
                result.getLineNumber(),
                result.getLineContentTruncated(100),
                result.getMatchedText()
        });
        updateCount();
    }

    /**
     * Establece todos los resultados.
     *
     * @param newResults Lista de resultados
     */
    public void setResults(List<SearchResult> newResults) {
        clearResults();
        for (SearchResult result : newResults) {
            addResult(result);
        }
    }

    /**
     * Limpia todos los resultados.
     */
    public void clearResults() {
        results.clear();
        tableModel.setRowCount(0);
        updateCount();
    }

    /**
     * Actualiza el contador de resultados.
     */
    private void updateCount() {
        int count = results.size();
        lblCount.setText(count + " resultado" + (count != 1 ? "s" : ""));
    }

    /**
     * Obtiene el resultado seleccionado.
     *
     * @return Resultado seleccionado o null
     */
    public SearchResult getSelectedResult() {
        int row = table.getSelectedRow();
        if (row >= 0 && row < results.size()) {
            return results.get(row);
        }
        return null;
    }

    /**
     * Obtiene todos los resultados.
     *
     * @return Lista de resultados
     */
    public List<SearchResult> getResults() {
        return new ArrayList<>(results);
    }

    /**
     * Establece el listener para doble clic en filas.
     *
     * @param listener Consumer que recibe el resultado
     */
    public void setRowDoubleClickListener(Consumer<SearchResult> listener) {
        this.rowDoubleClickListener = listener;
    }

    /**
     * Modelo de tabla personalizado para los resultados.
     */
    private static class ResultsTableModel extends DefaultTableModel {
        private static final String[] COLUMNS = { "Archivo", "Línea", "Contenido", "Coincidencia" };

        public ResultsTableModel() {
            super(COLUMNS, 0);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    }

    /**
     * Renderer personalizado para resaltar celdas.
     */
    private static class HighlightCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {

            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);

            if (!isSelected) {
                if (row % 2 == 0) {
                    c.setBackground(new Color(245, 245, 250));
                } else {
                    c.setBackground(Color.WHITE);
                }
            }

            return c;
        }
    }
}
