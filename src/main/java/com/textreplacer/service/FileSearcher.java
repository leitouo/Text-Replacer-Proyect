package com.textreplacer.service;

import com.textreplacer.model.SearchOptions;
import com.textreplacer.model.SearchResult;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Servicio para buscar texto en archivos de un directorio.
 * <p>
 * Esta clase proporciona funcionalidad para buscar cadenas de texto o
 * expresiones regulares en múltiples archivos, con soporte para búsqueda
 * recursiva en subdirectorios y filtrado por extensión de archivo.
 * </p>
 * 
 * <h3>Ejemplo de uso:</h3>
 * 
 * <pre>{@code
 * SearchOptions options = new SearchOptions.Builder()
 *         .recursive(true)
 *         .caseSensitive(false)
 *         .build();
 * 
 * FileSearcher searcher = new FileSearcher(options);
 * List<SearchResult> results = searcher.search(directory, "texto a buscar");
 * }</pre>
 * 
 * @author Proyecto Técnicas de Programación 3
 * @version 1.0.0
 * @since 2026-01-25
 */
public class FileSearcher {

    /** Opciones de búsqueda configuradas */
    private SearchOptions options;

    /** Servicio de filtrado de archivos */
    private final FileFilterService filterService;

    /** Flag para cancelar la operación en curso */
    private volatile boolean cancelled = false;

    /** Listener para reportar progreso */
    private SearchProgressListener progressListener;

    /**
     * Interfaz para escuchar el progreso de la búsqueda.
     */
    public interface SearchProgressListener {
        /**
         * Llamado cuando se procesa un archivo.
         *
         * @param currentFile  Archivo actual
         * @param current      Número de archivo actual
         * @param total        Total de archivos
         * @param resultsFound Resultados encontrados hasta ahora
         */
        void onProgress(File currentFile, int current, int total, int resultsFound);

        /**
         * Llamado cuando se encuentra un resultado.
         *
         * @param result Resultado encontrado
         */
        void onResultFound(SearchResult result);
    }

    /**
     * Constructor con opciones por defecto.
     */
    public FileSearcher() {
        this.options = SearchOptions.getDefault();
        this.filterService = new FileFilterService();
    }

    /**
     * Constructor con opciones específicas.
     *
     * @param options Opciones de búsqueda
     */
    public FileSearcher(SearchOptions options) {
        this.options = options != null ? options : SearchOptions.getDefault();
        this.filterService = new FileFilterService();
    }

    /**
     * Configura las opciones de búsqueda.
     *
     * @param options Nuevas opciones
     */
    public void setOptions(SearchOptions options) {
        this.options = options != null ? options : SearchOptions.getDefault();
    }

    /**
     * Obtiene las opciones de búsqueda actuales.
     *
     * @return Opciones configuradas
     */
    public SearchOptions getOptions() {
        return options;
    }

    /**
     * Configura el listener de progreso.
     *
     * @param listener Listener de progreso
     */
    public void setProgressListener(SearchProgressListener listener) {
        this.progressListener = listener;
    }

    /**
     * Cancela la operación de búsqueda en curso.
     */
    public void cancel() {
        this.cancelled = true;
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
     * Reinicia el estado de cancelación.
     */
    public void reset() {
        this.cancelled = false;
    }

    /**
     * Busca un patrón de texto en todos los archivos de un directorio.
     *
     * @param directory     Directorio donde buscar
     * @param searchPattern Texto o patrón a buscar
     * @return Lista de resultados encontrados
     * @throws IllegalArgumentException si el directorio es inválido
     * @throws PatternSyntaxException   si el patrón regex es inválido
     */
    public List<SearchResult> search(File directory, String searchPattern) {
        reset();

        if (directory == null || !directory.exists()) {
            throw new IllegalArgumentException("El directorio no existe: " + directory);
        }
        if (!directory.isDirectory()) {
            throw new IllegalArgumentException("La ruta no es un directorio: " + directory);
        }
        if (searchPattern == null || searchPattern.isEmpty()) {
            throw new IllegalArgumentException("El patrón de búsqueda no puede estar vacío");
        }

        List<SearchResult> results = new ArrayList<>();
        Pattern pattern = compilePattern(searchPattern);

        // Obtener lista de archivos a procesar
        List<File> filesToSearch = collectFiles(directory);
        int totalFiles = filesToSearch.size();
        int processedFiles = 0;

        for (File file : filesToSearch) {
            if (cancelled) {
                break;
            }

            processedFiles++;

            try {
                List<SearchResult> fileResults = searchInFile(file, pattern, searchPattern);
                results.addAll(fileResults);

                if (progressListener != null) {
                    progressListener.onProgress(file, processedFiles, totalFiles, results.size());
                    for (SearchResult result : fileResults) {
                        progressListener.onResultFound(result);
                    }
                }
            } catch (IOException e) {
                // Log error pero continuar con otros archivos
                System.err.println("Error al leer archivo " + file.getName() + ": " + e.getMessage());
            }
        }

        return results;
    }

    /**
     * Busca un patrón en un archivo específico.
     *
     * @param file            Archivo donde buscar
     * @param pattern         Patrón compilado
     * @param originalPattern Patrón original (para mostrar)
     * @return Lista de resultados en el archivo
     * @throws IOException si hay error al leer el archivo
     */
    public List<SearchResult> searchInFile(File file, Pattern pattern, String originalPattern)
            throws IOException {
        List<SearchResult> results = new ArrayList<>();

        if (!filterService.isReadableTextFile(file)) {
            return results;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {

            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                if (cancelled) {
                    break;
                }

                lineNumber++;

                Matcher matcher = pattern.matcher(line);
                while (matcher.find()) {
                    SearchResult result = new SearchResult(
                            file,
                            lineNumber,
                            line.trim(),
                            matcher.start(),
                            matcher.end(),
                            matcher.group());
                    results.add(result);
                }
            }
        }

        return results;
    }

    /**
     * Busca en un archivo usando el patrón como string.
     *
     * @param file          Archivo donde buscar
     * @param searchPattern Texto a buscar
     * @return Lista de resultados
     * @throws IOException si hay error de lectura
     */
    public List<SearchResult> searchInFile(File file, String searchPattern) throws IOException {
        Pattern pattern = compilePattern(searchPattern);
        return searchInFile(file, pattern, searchPattern);
    }

    /**
     * Compila el patrón de búsqueda según las opciones configuradas.
     *
     * @param searchPattern Patrón de búsqueda
     * @return Patrón compilado
     * @throws PatternSyntaxException si el regex es inválido
     */
    private Pattern compilePattern(String searchPattern) {
        String patternStr;

        if (options.isUseRegex()) {
            patternStr = searchPattern;
        } else {
            // Escapar caracteres especiales de regex
            patternStr = Pattern.quote(searchPattern);
        }

        int flags = 0;
        if (!options.isCaseSensitive()) {
            flags |= Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
        }

        return Pattern.compile(patternStr, flags);
    }

    /**
     * Recolecta todos los archivos a procesar del directorio.
     *
     * @param directory Directorio raíz
     * @return Lista de archivos a procesar
     */
    private List<File> collectFiles(File directory) {
        List<File> files = new ArrayList<>();
        collectFilesRecursive(directory, files);
        return files;
    }

    /**
     * Recolecta archivos recursivamente.
     *
     * @param directory Directorio actual
     * @param files     Lista donde agregar archivos
     */
    private void collectFilesRecursive(File directory, List<File> files) {
        File[] children = directory.listFiles();

        if (children == null) {
            return;
        }

        for (File child : children) {
            if (cancelled) {
                return;
            }

            if (child.isDirectory()) {
                if (options.isRecursive()) {
                    collectFilesRecursive(child, files);
                }
            } else if (child.isFile()) {
                // Verificar extensión si hay filtro
                if (shouldProcessFile(child)) {
                    files.add(child);
                }
            }
        }
    }

    /**
     * Determina si un archivo debe ser procesado según los filtros.
     *
     * @param file Archivo a verificar
     * @return true si debe ser procesado
     */
    private boolean shouldProcessFile(File file) {
        // Verificar extensión
        if (options.hasExtensionFilter()) {
            String extension = getFileExtension(file);
            if (!options.isExtensionAllowed(extension)) {
                return false;
            }
        }

        // Verificar que sea un archivo de texto
        return filterService.isReadableTextFile(file);
    }

    /**
     * Obtiene la extensión de un archivo.
     *
     * @param file Archivo
     * @return Extensión sin el punto, o vacío si no tiene
     */
    private String getFileExtension(File file) {
        String name = file.getName();
        int lastDot = name.lastIndexOf('.');
        if (lastDot > 0 && lastDot < name.length() - 1) {
            return name.substring(lastDot + 1).toLowerCase();
        }
        return "";
    }

    /**
     * Cuenta el total de archivos que se procesarán.
     *
     * @param directory Directorio a analizar
     * @return Número de archivos a procesar
     */
    public int countFilesToProcess(File directory) {
        return collectFiles(directory).size();
    }
}
