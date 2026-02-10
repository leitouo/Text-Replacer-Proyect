package com.textreplacer.model;

import java.io.File;
import java.util.Objects;

/**
 * Guarda la info de un resultado de búsqueda.
 * Básicamente tiene el archivo donde se encontró algo,
 * la línea, el contenido y dónde está la coincidencia.
 * 
 * @author Proyecto TP3
 */
public class SearchResult {

    // Archivo donde encontramos la coincidencia
    private final File file;

    // Número de línea (empieza en 1)
    private final int lineNumber;

    // El contenido completo de esa línea
    private final String lineContent;

    // Dónde empieza la coincidencia en la línea
    private final int startIndex;

    // Dónde termina
    private final int endIndex;

    // El texto que encontramos
    private final String matchedText;

    /**
     * Constructor principal.
     * 
     * @param file        El archivo donde está
     * @param lineNumber  Número de línea
     * @param lineContent Contenido de la línea
     * @param startIndex  Dónde empieza
     * @param endIndex    Dónde termina
     * @param matchedText Lo que coincidió
     */
    public SearchResult(File file, int lineNumber, String lineContent,
            int startIndex, int endIndex, String matchedText) {
        if (file == null) {
            throw new IllegalArgumentException("El archivo no puede ser null");
        }
        if (lineNumber < 1) {
            throw new IllegalArgumentException("El número de línea debe ser mayor a 0");
        }
        if (startIndex < 0 || endIndex < startIndex) {
            throw new IllegalArgumentException("Los índices de coincidencia son inválidos");
        }

        this.file = file;
        this.lineNumber = lineNumber;
        this.lineContent = lineContent != null ? lineContent : "";
        this.startIndex = startIndex;
        this.endIndex = endIndex;
        this.matchedText = matchedText != null ? matchedText : "";
    }

    /**
     * Constructor más simple sin índices.
     */
    public SearchResult(File file, int lineNumber, String lineContent, String matchedText) {
        this(file, lineNumber, lineContent,
                lineContent != null ? lineContent.indexOf(matchedText) : 0,
                lineContent != null ? lineContent.indexOf(matchedText) + matchedText.length() : 0,
                matchedText);
    }

    // Getters básicos

    public File getFile() {
        return file;
    }

    public String getFilePath() {
        return file.getAbsolutePath();
    }

    public String getFileName() {
        return file.getName();
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public String getLineContent() {
        return lineContent;
    }

    /**
     * Devuelve el contenido recortado si es muy largo.
     */
    public String getLineContentTruncated(int maxLength) {
        if (lineContent.length() <= maxLength) {
            return lineContent;
        }
        return lineContent.substring(0, maxLength - 3) + "...";
    }

    /**
     * Obtiene el índice de inicio de la coincidencia.
     *
     * @return Índice de inicio
     */
    public int getStartIndex() {
        return startIndex;
    }

    /**
     * Obtiene el índice de fin de la coincidencia.
     *
     * @return Índice de fin
     */
    public int getEndIndex() {
        return endIndex;
    }

    /**
     * Obtiene el texto exacto que coincidió con el patrón.
     *
     * @return Texto coincidente
     */
    public String getMatchedText() {
        return matchedText;
    }

    /**
     * Obtiene el contexto alrededor de la coincidencia.
     *
     * @param charsAround Número de caracteres a mostrar a cada lado
     * @return Texto con contexto
     */
    public String getContextSnippet(int charsAround) {
        int start = Math.max(0, startIndex - charsAround);
        int end = Math.min(lineContent.length(), endIndex + charsAround);

        StringBuilder sb = new StringBuilder();
        if (start > 0) {
            sb.append("...");
        }
        sb.append(lineContent.substring(start, end));
        if (end < lineContent.length()) {
            sb.append("...");
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return String.format("%s:%d - %s", getFileName(), lineNumber, getLineContentTruncated(50));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        SearchResult that = (SearchResult) o;
        return lineNumber == that.lineNumber &&
                startIndex == that.startIndex &&
                Objects.equals(file, that.file);
    }

    @Override
    public int hashCode() {
        return Objects.hash(file, lineNumber, startIndex);
    }
}
