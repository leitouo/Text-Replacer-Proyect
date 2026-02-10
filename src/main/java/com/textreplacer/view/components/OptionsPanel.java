package com.textreplacer.view.components;

import javax.swing.*;
import java.awt.*;

/**
 * Panel de opciones de búsqueda y reemplazo.
 * <p>
 * Proporciona controles para configurar las opciones de búsqueda:
 * sensibilidad a mayúsculas, uso de regex, búsqueda recursiva,
 * creación de backups y filtrado por extensión.
 * </p>
 * 
 * @author Proyecto Técnicas de Programación 3
 * @version 1.0.0
 * @since 2026-01-25
 */
public class OptionsPanel extends JPanel {

    /** Checkbox para sensibilidad a mayúsculas */
    private JCheckBox chkCaseSensitive;

    /** Checkbox para usar expresiones regulares */
    private JCheckBox chkUseRegex;

    /** Checkbox para búsqueda recursiva */
    private JCheckBox chkRecursive;

    /** Checkbox para crear backups */
    private JCheckBox chkCreateBackup;

    /** Campo de texto para filtrar extensiones */
    private JTextField txtExtensions;

    /**
     * Constructor del panel.
     */
    public OptionsPanel() {
        initializeComponents();
        initializeLayout();
    }

    /**
     * Inicializa los componentes.
     */
    private void initializeComponents() {
        chkCaseSensitive = new JCheckBox("Case Sensitive");
        chkCaseSensitive.setToolTipText("Distinguir entre mayúsculas y minúsculas");

        chkUseRegex = new JCheckBox("Regex");
        chkUseRegex.setToolTipText("Usar expresiones regulares");

        chkRecursive = new JCheckBox("Recursivo");
        chkRecursive.setSelected(true);
        chkRecursive.setToolTipText("Buscar en subdirectorios");

        chkCreateBackup = new JCheckBox("Crear Backup");
        chkCreateBackup.setSelected(true);
        chkCreateBackup.setToolTipText("Crear copia de seguridad antes de modificar");

        txtExtensions = new JTextField(10);
        txtExtensions.setToolTipText("Extensiones separadas por coma (ej: txt,java,xml)");
    }

    /**
     * Configura el layout del panel.
     */
    private void initializeLayout() {
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Opciones"),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 5, 2, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Fila 1: Case Sensitive y Regex
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(chkCaseSensitive, gbc);

        gbc.gridx = 1;
        add(chkUseRegex, gbc);

        // Fila 2: Recursivo y Backup
        gbc.gridx = 0;
        gbc.gridy = 1;
        add(chkRecursive, gbc);

        gbc.gridx = 1;
        add(chkCreateBackup, gbc);

        // Fila 3: Extensiones
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(new JLabel("Extensiones:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        add(txtExtensions, gbc);
    }

    /**
     * Verifica si está activada la sensibilidad a mayúsculas.
     *
     * @return true si case sensitive está activo
     */
    public boolean isCaseSensitive() {
        return chkCaseSensitive.isSelected();
    }

    /**
     * Establece la opción de sensibilidad a mayúsculas.
     *
     * @param selected Estado de la opción
     */
    public void setCaseSensitive(boolean selected) {
        chkCaseSensitive.setSelected(selected);
    }

    /**
     * Verifica si está activado el uso de regex.
     *
     * @return true si regex está activo
     */
    public boolean isUseRegex() {
        return chkUseRegex.isSelected();
    }

    /**
     * Establece la opción de regex.
     *
     * @param selected Estado de la opción
     */
    public void setUseRegex(boolean selected) {
        chkUseRegex.setSelected(selected);
    }

    /**
     * Verifica si está activada la búsqueda recursiva.
     *
     * @return true si recursivo está activo
     */
    public boolean isRecursive() {
        return chkRecursive.isSelected();
    }

    /**
     * Establece la opción de búsqueda recursiva.
     *
     * @param selected Estado de la opción
     */
    public void setRecursive(boolean selected) {
        chkRecursive.setSelected(selected);
    }

    /**
     * Verifica si está activada la creación de backups.
     *
     * @return true si crear backup está activo
     */
    public boolean isCreateBackup() {
        return chkCreateBackup.isSelected();
    }

    /**
     * Establece la opción de creación de backups.
     *
     * @param selected Estado de la opción
     */
    public void setCreateBackup(boolean selected) {
        chkCreateBackup.setSelected(selected);
    }

    /**
     * Obtiene el filtro de extensiones.
     *
     * @return Extensiones separadas por coma
     */
    public String getExtensionsFilter() {
        return txtExtensions.getText().trim();
    }

    /**
     * Establece el filtro de extensiones.
     *
     * @param extensions Extensiones separadas por coma
     */
    public void setExtensionsFilter(String extensions) {
        txtExtensions.setText(extensions);
    }

    /**
     * Restaura todas las opciones a sus valores por defecto.
     */
    public void resetToDefaults() {
        chkCaseSensitive.setSelected(false);
        chkUseRegex.setSelected(false);
        chkRecursive.setSelected(true);
        chkCreateBackup.setSelected(true);
        txtExtensions.setText("");
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        chkCaseSensitive.setEnabled(enabled);
        chkUseRegex.setEnabled(enabled);
        chkRecursive.setEnabled(enabled);
        chkCreateBackup.setEnabled(enabled);
        txtExtensions.setEnabled(enabled);
    }
}
