package com.textreplacer.service;

import com.textreplacer.model.ReplaceResult;
import com.textreplacer.model.SearchOptions;
import com.textreplacer.model.SearchResult;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Servicio para reemplazar texto en archivos.
 * <p>
 * Proporciona funcionalidad para reemplazar cadenas de texto en uno o
 * múltiples archivos, con opciones para crear backups antes de modificar,
 * soporte para expresiones regulares y reportes de progreso.
 * </p>
 * 
 * <h3>Ejemplo de uso:</h3>
 * 
 * <pre>{@code
 * SearchOptions options = new SearchOptions.Builder()
 *         .createBackup(true)
 *         .build();
 * 
 * TextReplacer replacer = new TextReplacer(options);
 * ReplaceResult result = replacer.replaceInFile(file, "antiguo", "nuevo");
 * }</pre>
 * 
 * @author Proyecto Técnicas de Programación 3
 * @version 1.0.0
 * @since 2026-01-25
 */
public class TextReplacer {

    /** Opciones de reemplazo */
    private SearchOptions options;

    /** Flag para cancelar la operación */
    private volatile boolean cancelled = false;

    /** Listener para reportar progreso */
    private ReplaceProgressListener progressListener;

    /** Formato de fecha para nombres de backup */
    private static final SimpleDateFormat BACKUP_DATE_FORMAT = new SimpleDateFormat("yyyyMMdd_HHmmss");

    /**
     * Interfaz para escuchar el progreso del reemplazo.
     */
    public interface ReplaceProgressListener {
        /**
         * Llamado cuando se procesa un archivo.
         *
         * @param currentFile  Archivo actual
         * @param current      Número de archivo actual
         * @param total        Total de archivos
         * @param replacements Reemplazos realizados hasta ahora
         */
        void onProgress(File currentFile, int current, int total, int replacements);

        /**
         * Llamado cuando se completa el reemplazo en un archivo.
         *
         * @param result Resultado del reemplazo
         */
        void onFileProcessed(ReplaceResult result);
    }

    /**
     * Constructor con opciones por defecto.
     */
    public TextReplacer() {
        this.options = SearchOptions.getDefault();
    }

    /**
     * Constructor con opciones específicas.
     *
     * @param options Opciones de reemplazo
     */
    public TextReplacer(SearchOptions options) {
        this.options = options != null ? options : SearchOptions.getDefault();
    }

    /**
     * Configura las opciones de reemplazo.
     *
     * @param options Nuevas opciones
     */
    public void setOptions(SearchOptions options) {
        this.options = options != null ? options : SearchOptions.getDefault();
    }

    /**
     * Obtiene las opciones actuales.
     *
     * @return Opciones configuradas
     */
    public SearchOptions getOptions() {
        return options;
    }

    /**
     * Configura el listener de progreso.
     *
     * @param listener Listener
     */
    public void setProgressListener(ReplaceProgressListener listener) {
        this.progressListener = listener;
    }

    /**
     * Cancela la operación en curso.
     */
    public void cancel() {
        this.cancelled = true;
    }

    /**
     * Reinicia el estado de cancelación.
     */
    public void reset() {
        this.cancelled = false;
    }

    /**
     * Verifica si la operación está cancelada.
     *
     * @return true si está cancelada
     */
    public boolean isCancelled() {
        return cancelled;
    }

    /**
     * Reemplaza texto en un archivo específico.
     *
     * @param file        Archivo a modificar
     * @param searchText  Texto a buscar
     * @param replaceText Texto de reemplazo
     * @return Resultado de la operación
     */
    public ReplaceResult replaceInFile(File file, String searchText, String replaceText) {
        if (file == null || !file.exists()) {
            return ReplaceResult.failure(file, "El archivo no existe");
        }
        if (!file.canRead() || !file.canWrite()) {
            return ReplaceResult.failure(file, "No hay permisos de lectura/escritura");
        }
        if (searchText == null || searchText.isEmpty()) {
            return ReplaceResult.failure(file, "El texto de búsqueda está vacío");
        }

        try {
            // Leer contenido del archivo
            String content = readFileContent(file);

            // Compilar patrón
            Pattern pattern = compilePattern(searchText);
            Matcher matcher = pattern.matcher(content);

            // Contar reemplazos
            int count = 0;
            StringBuffer sb = new StringBuffer();
            while (matcher.find()) {
                count++;
                matcher.appendReplacement(sb, Matcher.quoteReplacement(replaceText));
            }
            matcher.appendTail(sb);

            String newContent = sb.toString();

            // Si no hay cambios, retornar éxito sin modificar
            if (count == 0) {
                return ReplaceResult.success(file, 0);
            }

            // Crear backup si está configurado
            String backupPath = null;
            if (options.isCreateBackup()) {
                backupPath = createBackup(file);
            }

            // Escribir nuevo contenido
            writeFileContent(file, newContent);

            return ReplaceResult.successWithBackup(file, count, backupPath);

        } catch (IOException e) {
            return ReplaceResult.failure(file, "Error de E/S: " + e.getMessage());
        } catch (Exception e) {
            return ReplaceResult.failure(file, "Error inesperado: " + e.getMessage());
        }
    }

    /**
     * Reemplaza texto en múltiples archivos basándose en resultados de búsqueda.
     *
     * @param searchResults Resultados de búsqueda previos
     * @param replaceText   Texto de reemplazo
     * @return Lista de resultados de reemplazo
     */
    public List<ReplaceResult> replaceAll(List<SearchResult> searchResults, String replaceText) {
        reset();
        List<ReplaceResult> results = new ArrayList<>();

        if (searchResults == null || searchResults.isEmpty()) {
            return results;
        }

        // Agrupar por archivo
        Map<File, List<SearchResult>> fileGroups = new LinkedHashMap<>();
        for (SearchResult sr : searchResults) {
            fileGroups.computeIfAbsent(sr.getFile(), k -> new ArrayList<>()).add(sr);
        }

        int totalFiles = fileGroups.size();
        int processedFiles = 0;
        int totalReplacements = 0;

        for (Map.Entry<File, List<SearchResult>> entry : fileGroups.entrySet()) {
            if (cancelled) {
                break;
            }

            File file = entry.getKey();
            List<SearchResult> fileResults = entry.getValue();
            processedFiles++;

            // Obtener el texto que se buscó del primer resultado
            String searchText = fileResults.get(0).getMatchedText();

            ReplaceResult result = replaceInFile(file, searchText, replaceText);
            results.add(result);

            if (result.isSuccess()) {
                totalReplacements += result.getReplacementCount();
            }

            if (progressListener != null) {
                progressListener.onProgress(file, processedFiles, totalFiles, totalReplacements);
                progressListener.onFileProcessed(result);
            }
        }

        return results;
    }

    /**
     * Reemplaza texto en un directorio completo.
     *
     * @param directory   Directorio donde buscar
     * @param searchText  Texto a buscar
     * @param replaceText Texto de reemplazo
     * @return Lista de resultados
     */
    public List<ReplaceResult> replaceInDirectory(File directory, String searchText, String replaceText) {
        reset();

        // Primero buscar todas las coincidencias
        FileSearcher searcher = new FileSearcher(options);
        List<SearchResult> searchResults = searcher.search(directory, searchText);

        // Luego reemplazar
        return replaceAll(searchResults, replaceText);
    }

    /**
     * Crea un backup del archivo.
     *
     * @param file Archivo a respaldar
     * @return Ruta del archivo de backup
     * @throws IOException si hay error al crear el backup
     */
    public String createBackup(File file) throws IOException {
        String timestamp = BACKUP_DATE_FORMAT.format(new Date());
        String backupName = file.getName() + ".backup_" + timestamp;
        File backupFile = new File(file.getParentFile(), backupName);

        Files.copy(file.toPath(), backupFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

        return backupFile.getAbsolutePath();
    }

    /**
     * Restaura un archivo desde su backup.
     *
     * @param originalFile Archivo original
     * @param backupPath   Ruta del backup
     * @return true si se restauró correctamente
     */
    public boolean restoreFromBackup(File originalFile, String backupPath) {
        try {
            File backupFile = new File(backupPath);
            if (!backupFile.exists()) {
                return false;
            }

            Files.copy(backupFile.toPath(), originalFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;

        } catch (IOException e) {
            System.err.println("Error al restaurar backup: " + e.getMessage());
            return false;
        }
    }

    /**
     * Lee el contenido completo de un archivo.
     *
     * @param file Archivo a leer
     * @return Contenido del archivo
     * @throws IOException si hay error de lectura
     */
    private String readFileContent(File file) throws IOException {
        return Files.readString(file.toPath(), StandardCharsets.UTF_8);
    }

    /**
     * Escribe contenido a un archivo.
     *
     * @param file    Archivo destino
     * @param content Contenido a escribir
     * @throws IOException si hay error de escritura
     */
    private void writeFileContent(File file, String content) throws IOException {
        Files.writeString(file.toPath(), content, StandardCharsets.UTF_8);
    }

    /**
     * Compila el patrón de búsqueda.
     *
     * @param searchPattern Patrón de búsqueda
     * @return Patrón compilado
     */
    private Pattern compilePattern(String searchPattern) {
        String patternStr;

        if (options.isUseRegex()) {
            patternStr = searchPattern;
        } else {
            patternStr = Pattern.quote(searchPattern);
        }

        int flags = 0;
        if (!options.isCaseSensitive()) {
            flags |= Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
        }

        return Pattern.compile(patternStr, flags);
    }

    /**
     * Genera una vista previa del reemplazo en un archivo.
     *
     * @param file        Archivo a previsualizar
     * @param searchText  Texto a buscar
     * @param replaceText Texto de reemplazo
     * @return Mapa con línea original -> línea modificada
     */
    public Map<String, String> previewReplacements(File file, String searchText, String replaceText) {
        Map<String, String> preview = new LinkedHashMap<>();

        try {
            String content = readFileContent(file);
            Pattern pattern = compilePattern(searchText);

            String[] lines = content.split("\n");
            for (String line : lines) {
                Matcher matcher = pattern.matcher(line);
                if (matcher.find()) {
                    String modifiedLine = matcher.replaceAll(Matcher.quoteReplacement(replaceText));
                    preview.put(line, modifiedLine);
                }
            }

        } catch (IOException e) {
            System.err.println("Error al generar vista previa: " + e.getMessage());
        }

        return preview;
    }

    /**
     * Obtiene estadísticas de reemplazo.
     *
     * @param results Lista de resultados
     * @return Resumen de estadísticas
     */
    public ReplacementStats getStats(List<ReplaceResult> results) {
        int filesModified = 0;
        int filesWithErrors = 0;
        int totalReplacements = 0;

        for (ReplaceResult result : results) {
            if (result.isSuccess()) {
                if (result.getReplacementCount() > 0) {
                    filesModified++;
                    totalReplacements += result.getReplacementCount();
                }
            } else {
                filesWithErrors++;
            }
        }

        return new ReplacementStats(filesModified, filesWithErrors, totalReplacements);
    }

    /**
     * Clase interna para estadísticas de reemplazo.
     */
    public static class ReplacementStats {
        private final int filesModified;
        private final int filesWithErrors;
        private final int totalReplacements;

        public ReplacementStats(int filesModified, int filesWithErrors, int totalReplacements) {
            this.filesModified = filesModified;
            this.filesWithErrors = filesWithErrors;
            this.totalReplacements = totalReplacements;
        }

        public int getFilesModified() {
            return filesModified;
        }

        public int getFilesWithErrors() {
            return filesWithErrors;
        }

        public int getTotalReplacements() {
            return totalReplacements;
        }

        @Override
        public String toString() {
            return String.format(
                    "Archivos modificados: %d | Errores: %d | Total reemplazos: %d",
                    filesModified, filesWithErrors, totalReplacements);
        }
    }
}
