package com.textreplacer.model;

import java.io.File;
import java.util.Objects;

/**
 * Representa el resultado de una operación de reemplazo de texto en un archivo.
 * <p>
 * Esta clase almacena información sobre el éxito o fracaso del reemplazo,
 * el número de reemplazos realizados y cualquier mensaje de error.
 * </p>
 * 
 * @author Proyecto Técnicas de Programación 3
 * @version 1.0.0
 * @since 2026-01-25
 */
public class ReplaceResult {

    /** Archivo donde se realizó el reemplazo */
    private final File file;

    /** Número de reemplazos realizados */
    private final int replacementCount;

    /** Indica si la operación fue exitosa */
    private final boolean success;

    /** Mensaje de error (si la operación falló) */
    private final String errorMessage;

    /** Ruta del archivo de backup (si se creó) */
    private final String backupPath;

    /**
     * Constructor para un resultado exitoso.
     *
     * @param file             Archivo modificado
     * @param replacementCount Número de reemplazos realizados
     * @param backupPath       Ruta del archivo de backup (puede ser null)
     */
    public ReplaceResult(File file, int replacementCount, String backupPath) {
        this.file = file;
        this.replacementCount = replacementCount;
        this.success = true;
        this.errorMessage = null;
        this.backupPath = backupPath;
    }

    /**
     * Constructor para un resultado fallido.
     *
     * @param file         Archivo que se intentó modificar
     * @param errorMessage Mensaje describiendo el error
     */
    public ReplaceResult(File file, String errorMessage) {
        this.file = file;
        this.replacementCount = 0;
        this.success = false;
        this.errorMessage = errorMessage;
        this.backupPath = null;
    }

    /**
     * Crea un resultado exitoso sin backup.
     *
     * @param file             Archivo modificado
     * @param replacementCount Número de reemplazos
     * @return Nuevo resultado exitoso
     */
    public static ReplaceResult success(File file, int replacementCount) {
        return new ReplaceResult(file, replacementCount, null);
    }

    /**
     * Crea un resultado exitoso con backup.
     *
     * @param file             Archivo modificado
     * @param replacementCount Número de reemplazos
     * @param backupPath       Ruta del backup
     * @return Nuevo resultado exitoso
     */
    public static ReplaceResult successWithBackup(File file, int replacementCount, String backupPath) {
        return new ReplaceResult(file, replacementCount, backupPath);
    }

    /**
     * Crea un resultado fallido.
     *
     * @param file         Archivo
     * @param errorMessage Mensaje de error
     * @return Nuevo resultado fallido
     */
    public static ReplaceResult failure(File file, String errorMessage) {
        return new ReplaceResult(file, errorMessage);
    }

    /**
     * Obtiene el archivo asociado al resultado.
     *
     * @return Archivo
     */
    public File getFile() {
        return file;
    }

    /**
     * Obtiene el nombre del archivo.
     *
     * @return Nombre del archivo
     */
    public String getFileName() {
        return file != null ? file.getName() : "Desconocido";
    }

    /**
     * Obtiene la ruta del archivo.
     *
     * @return Ruta absoluta
     */
    public String getFilePath() {
        return file != null ? file.getAbsolutePath() : "";
    }

    /**
     * Obtiene el número de reemplazos realizados.
     *
     * @return Número de reemplazos
     */
    public int getReplacementCount() {
        return replacementCount;
    }

    /**
     * Verifica si la operación fue exitosa.
     *
     * @return true si fue exitosa
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Obtiene el mensaje de error.
     *
     * @return Mensaje de error o null si fue exitoso
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Verifica si se creó un backup.
     *
     * @return true si hay backup
     */
    public boolean hasBackup() {
        return backupPath != null && !backupPath.isEmpty();
    }

    /**
     * Obtiene la ruta del archivo de backup.
     *
     * @return Ruta del backup o null
     */
    public String getBackupPath() {
        return backupPath;
    }

    /**
     * Obtiene un resumen del resultado.
     *
     * @return Descripción del resultado
     */
    public String getSummary() {
        if (success) {
            String msg = String.format("%s: %d reemplazo(s)", getFileName(), replacementCount);
            if (hasBackup()) {
                msg += " (backup creado)";
            }
            return msg;
        } else {
            return String.format("%s: Error - %s", getFileName(), errorMessage);
        }
    }

    @Override
    public String toString() {
        return getSummary();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        ReplaceResult that = (ReplaceResult) o;
        return replacementCount == that.replacementCount &&
                success == that.success &&
                Objects.equals(file, that.file);
    }

    @Override
    public int hashCode() {
        return Objects.hash(file, replacementCount, success);
    }
}
