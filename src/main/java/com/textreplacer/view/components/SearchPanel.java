package com.textreplacer.view.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * Panel para entrada de texto de búsqueda y reemplazo.
 * <p>
 * Proporciona campos de texto para ingresar el texto a buscar
 * y el texto de reemplazo, junto con los botones de acción.
 * </p>
 * 
 * @author Proyecto Técnicas de Programación 3
 * @version 1.0.0
 * @since 2026-01-25
 */
public class SearchPanel extends JPanel {

    /** Campo de texto para búsqueda */
    private JTextField txtSearch;

    /** Campo de texto para reemplazo */
    private JTextField txtReplace;

    /** Botón de buscar */
    private JButton btnSearch;

    /** Botón de reemplazar */
    private JButton btnReplace;

    /** Botón de reemplazar todo */
    private JButton btnReplaceAll;

    /**
     * Constructor del panel.
     */
    public SearchPanel() {
        initializeComponents();
        initializeLayout();
    }

    /**
     * Inicializa los componentes.
     */
    private void initializeComponents() {
        // Campos de texto
        txtSearch = new JTextField(20);
        txtSearch.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        txtSearch.setToolTipText("Texto a buscar");

        txtReplace = new JTextField(20);
        txtReplace.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        txtReplace.setToolTipText("Texto de reemplazo");

        // Botones
        btnSearch = new JButton("Buscar");
        btnSearch.setToolTipText("Iniciar búsqueda (Ctrl+F)");
        btnSearch.setBackground(new Color(70, 130, 180));
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFocusPainted(false);

        btnReplace = new JButton("Reemplazar");
        btnReplace.setToolTipText("Reemplazar seleccionado");

        btnReplaceAll = new JButton("Reemplazar Todo");
        btnReplaceAll.setToolTipText("Reemplazar todas las coincidencias (Ctrl+H)");
        btnReplaceAll.setBackground(new Color(60, 179, 113));
        btnReplaceAll.setForeground(Color.WHITE);
        btnReplaceAll.setFocusPainted(false);

        // Acción al presionar Enter en el campo de búsqueda
        txtSearch.addActionListener(e -> btnSearch.doClick());
    }

    /**
     * Configura el layout del panel.
     */
    private void initializeLayout() {
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Buscar y Reemplazar"),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Fila 1: Buscar
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        add(new JLabel("Buscar:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        add(txtSearch, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        add(btnSearch, gbc);

        // Fila 2: Reemplazar
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        add(new JLabel("Reemplazar:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        add(txtReplace, gbc);

        // Panel de botones de reemplazo
        JPanel replaceButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        replaceButtonsPanel.add(btnReplace);
        replaceButtonsPanel.add(btnReplaceAll);

        gbc.gridx = 2;
        gbc.weightx = 0;
        add(replaceButtonsPanel, gbc);
    }

    /**
     * Obtiene el texto de búsqueda.
     *
     * @return Texto ingresado
     */
    public String getSearchText() {
        return txtSearch.getText().trim();
    }

    /**
     * Establece el texto de búsqueda.
     *
     * @param text Texto a establecer
     */
    public void setSearchText(String text) {
        txtSearch.setText(text);
    }

    /**
     * Obtiene el texto de reemplazo.
     *
     * @return Texto de reemplazo
     */
    public String getReplaceText() {
        return txtReplace.getText();
    }

    /**
     * Establece el texto de reemplazo.
     *
     * @param text Texto a establecer
     */
    public void setReplaceText(String text) {
        txtReplace.setText(text);
    }

    /**
     * Limpia los campos de texto.
     */
    public void clearFields() {
        txtSearch.setText("");
        txtReplace.setText("");
    }

    /**
     * Establece el listener para el botón de buscar.
     *
     * @param listener ActionListener
     */
    public void setSearchButtonListener(ActionListener listener) {
        btnSearch.addActionListener(listener);
    }

    /**
     * Establece el listener para el botón de reemplazar.
     *
     * @param listener ActionListener
     */
    public void setReplaceButtonListener(ActionListener listener) {
        btnReplace.addActionListener(listener);
    }

    /**
     * Establece el listener para el botón de reemplazar todo.
     *
     * @param listener ActionListener
     */
    public void setReplaceAllButtonListener(ActionListener listener) {
        btnReplaceAll.addActionListener(listener);
    }

    /**
     * Enfoca el campo de búsqueda.
     */
    public void focusSearchField() {
        txtSearch.requestFocusInWindow();
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        txtSearch.setEnabled(enabled);
        txtReplace.setEnabled(enabled);
        btnSearch.setEnabled(enabled);
        btnReplace.setEnabled(enabled);
        btnReplaceAll.setEnabled(enabled);
    }
}
