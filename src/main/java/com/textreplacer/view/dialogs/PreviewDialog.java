package com.textreplacer.view.dialogs;

import com.textreplacer.model.SearchResult;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

/**
 * Diálogo para mostrar vista previa de reemplazos.
 * <p>
 * Muestra una comparación lado a lado del texto original
 * y el texto después del reemplazo antes de aplicar cambios.
 * </p>
 * 
 * @author Proyecto Técnicas de Programación 3
 * @version 1.0.0
 * @since 2026-01-25
 */
public class PreviewDialog extends JDialog {

    /** Panel de texto original */
    private JTextArea originalTextArea;

    /** Panel de texto modificado */
    private JTextArea modifiedTextArea;

    /** Resultado de búsqueda a previsualizar */
    private SearchResult searchResult;

    /** Texto de reemplazo */
    private String replacementText;

    /** Indica si el usuario confirmó el reemplazo */
    private boolean confirmed = false;

    /**
     * Constructor del diálogo.
     *
     * @param parent          Ventana padre
     * @param result          Resultado de búsqueda
     * @param replacementText Texto de reemplazo
     */
    public PreviewDialog(Frame parent, SearchResult result, String replacementText) {
        super(parent, "Vista Previa de Reemplazo", true);
        this.searchResult = result;
        this.replacementText = replacementText;

        initializeComponents();
        loadPreview();

        setSize(700, 500);
        setLocationRelativeTo(parent);
    }

    /**
     * Constructor para preview de múltiples líneas.
     *
     * @param parent  Ventana padre
     * @param preview Mapa de líneas originales a modificadas
     */
    public PreviewDialog(Frame parent, Map<String, String> preview) {
        super(parent, "Vista Previa de Reemplazos", true);

        initializeComponents();
        loadPreview(preview);

        setSize(700, 500);
        setLocationRelativeTo(parent);
    }

    /**
     * Inicializa los componentes del diálogo.
     */
    private void initializeComponents() {
        setLayout(new BorderLayout(10, 10));

        // Panel de información
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        if (searchResult != null) {
            JLabel fileLabel = new JLabel("Archivo: " + searchResult.getFileName());
            fileLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
            infoPanel.add(fileLabel);

            JLabel lineLabel = new JLabel(" | Línea: " + searchResult.getLineNumber());
            infoPanel.add(lineLabel);
        }

        add(infoPanel, BorderLayout.NORTH);

        // Panel central con split
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.5);
        splitPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel original
        JPanel originalPanel = new JPanel(new BorderLayout());
        originalPanel.setBorder(BorderFactory.createTitledBorder("Original"));

        originalTextArea = new JTextArea();
        originalTextArea.setEditable(false);
        originalTextArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        originalTextArea.setBackground(new Color(255, 240, 240));
        originalTextArea.setLineWrap(true);
        originalTextArea.setWrapStyleWord(true);

        JScrollPane originalScroll = new JScrollPane(originalTextArea);
        originalPanel.add(originalScroll, BorderLayout.CENTER);

        // Panel modificado
        JPanel modifiedPanel = new JPanel(new BorderLayout());
        modifiedPanel.setBorder(BorderFactory.createTitledBorder("Después del Reemplazo"));

        modifiedTextArea = new JTextArea();
        modifiedTextArea.setEditable(false);
        modifiedTextArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        modifiedTextArea.setBackground(new Color(240, 255, 240));
        modifiedTextArea.setLineWrap(true);
        modifiedTextArea.setWrapStyleWord(true);

        JScrollPane modifiedScroll = new JScrollPane(modifiedTextArea);
        modifiedPanel.add(modifiedScroll, BorderLayout.CENTER);

        splitPane.setLeftComponent(originalPanel);
        splitPane.setRightComponent(modifiedPanel);

        add(splitPane, BorderLayout.CENTER);

        // Panel de botones
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        JButton cancelButton = new JButton("Cancelar");
        cancelButton.addActionListener(e -> {
            confirmed = false;
            dispose();
        });

        JButton confirmButton = new JButton("Aplicar Reemplazo");
        confirmButton.setBackground(new Color(60, 179, 113));
        confirmButton.setForeground(Color.WHITE);
        confirmButton.addActionListener(e -> {
            confirmed = true;
            dispose();
        });

        buttonPanel.add(cancelButton);
        buttonPanel.add(confirmButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Carga la vista previa para un resultado de búsqueda.
     */
    private void loadPreview() {
        if (searchResult == null) {
            return;
        }

        String original = searchResult.getLineContent();
        String modified = original.replace(searchResult.getMatchedText(), replacementText);

        originalTextArea.setText(original);
        modifiedTextArea.setText(modified);
    }

    /**
     * Carga la vista previa desde un mapa de líneas.
     *
     * @param preview Mapa de líneas originales a modificadas
     */
    private void loadPreview(Map<String, String> preview) {
        StringBuilder original = new StringBuilder();
        StringBuilder modified = new StringBuilder();

        for (Map.Entry<String, String> entry : preview.entrySet()) {
            original.append(entry.getKey()).append("\n");
            modified.append(entry.getValue()).append("\n");
        }

        originalTextArea.setText(original.toString());
        modifiedTextArea.setText(modified.toString());
    }

    /**
     * Verifica si el usuario confirmó el reemplazo.
     *
     * @return true si se confirmó
     */
    public boolean isConfirmed() {
        return confirmed;
    }

    /**
     * Muestra el diálogo y retorna si se confirmó.
     *
     * @return true si el usuario confirmó
     */
    public boolean showDialog() {
        setVisible(true);
        return confirmed;
    }
}
