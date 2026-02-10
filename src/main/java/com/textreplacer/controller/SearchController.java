package com.textreplacer.controller;

import com.textreplacer.model.*;
import com.textreplacer.service.*;
import com.textreplacer.view.MainFrame;

import javax.swing.*;
import java.io.File;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;

/**
 * Controlador principal que coordina la lógica de búsqueda y reemplazo.
 * <p>
 * Esta clase implementa el patrón MVC, actuando como intermediario entre
 * la vista ({@link MainFrame}) y los servicios de negocio
 * ({@link FileSearcher},
 * {@link TextReplacer}). Utiliza {@link SwingWorker} para ejecutar operaciones
 * en segundo plano sin bloquear la interfaz de usuario.
 * </p>
 * 
 * @author Proyecto Técnicas de Programación 3
 * @version 1.0.0
 * @since 2026-01-25
 */
public class SearchController {

    /** Vista principal de la aplicación */
    private MainFrame view;

    /** Servicio de búsqueda de archivos */
    private final FileSearcher fileSearcher;

    /** Servicio de reemplazo de texto */
    private final TextReplacer textReplacer;

    /** Opciones de búsqueda actuales */
    private SearchOptions currentOptions;

    /** Worker actual para operaciones en segundo plano */
    private SwingWorker<?, ?> currentWorker;

    /** Resultados de la última búsqueda */
    private List<SearchResult> lastSearchResults;

    /** Directorio de trabajo actual */
    private File currentDirectory;

    /** Último patrón de búsqueda utilizado */
    private String lastSearchPattern;

    /**
     * Constructor del controlador.
     */
    public SearchController() {
        this.fileSearcher = new FileSearcher();
        this.textReplacer = new TextReplacer();
        this.currentOptions = SearchOptions.getDefault();
    }

    /**
     * Constructor con vista asociada.
     *
     * @param view Vista principal
     */
    public SearchController(MainFrame view) {
        this();
        this.view = view;
    }

    /**
     * Asocia una vista al controlador.
     *
     * @param view Vista principal
     */
    public void setView(MainFrame view) {
        this.view = view;
    }

    /**
     * Obtiene la vista asociada.
     *
     * @return Vista principal
     */
    public MainFrame getView() {
        return view;
    }

    /**
     * Configura las opciones de búsqueda.
     *
     * @param options Nuevas opciones
     */
    public void setSearchOptions(SearchOptions options) {
        this.currentOptions = options != null ? options : SearchOptions.getDefault();
        this.fileSearcher.setOptions(currentOptions);
        this.textReplacer.setOptions(currentOptions);
    }

    /**
     * Obtiene las opciones de búsqueda actuales.
     *
     * @return Opciones configuradas
     */
    public SearchOptions getSearchOptions() {
        return currentOptions;
    }

    /**
     * Configura el directorio de trabajo.
     *
     * @param directory Nuevo directorio
     */
    public void setCurrentDirectory(File directory) {
        this.currentDirectory = directory;
    }

    /**
     * Obtiene el directorio de trabajo actual.
     *
     * @return Directorio actual
     */
    public File getCurrentDirectory() {
        return currentDirectory;
    }

    /**
     * Obtiene los resultados de la última búsqueda.
     *
     * @return Lista de resultados o null
     */
    public List<SearchResult> getLastSearchResults() {
        return lastSearchResults;
    }

    /**
     * Inicia una operación de búsqueda en segundo plano.
     *
     * @param directory     Directorio donde buscar
     * @param searchPattern Patrón de búsqueda
     */
    public void startSearch(File directory, String searchPattern) {
        // Validaciones
        if (directory == null || !directory.exists() || !directory.isDirectory()) {
            showError("Directorio inválido", "Por favor seleccione un directorio válido.");
            return;
        }

        if (searchPattern == null || searchPattern.trim().isEmpty()) {
            showError("Patrón vacío", "Por favor ingrese un texto a buscar.");
            return;
        }

        // Cancelar operación anterior si existe
        cancelCurrentOperation();

        this.currentDirectory = directory;
        this.lastSearchPattern = searchPattern.trim();

        // Preparar la vista
        view.setSearching(true);
        view.clearResults();
        view.setStatusMessage("Buscando en " + directory.getName() + "...");

        // Crear worker para búsqueda en segundo plano
        SwingWorker<List<SearchResult>, SearchResult> worker = new SwingWorker<>() {
            @Override
            protected List<SearchResult> doInBackground() throws Exception {
                fileSearcher.setOptions(currentOptions);

                // Configurar listener de progreso
                fileSearcher.setProgressListener(new FileSearcher.SearchProgressListener() {
                    @Override
                    public void onProgress(File currentFile, int current, int total, int resultsFound) {
                        int percent = (int) ((current * 100.0) / total);
                        view.setProgress(percent);
                        view.setStatusMessage(String.format(
                                "Buscando... %d/%d archivos (%d coincidencias)",
                                current, total, resultsFound));
                    }

                    @Override
                    public void onResultFound(SearchResult result) {
                        publish(result);
                    }
                });

                return fileSearcher.search(directory, lastSearchPattern);
            }

            @Override
            protected void process(List<SearchResult> chunks) {
                // Actualizar la tabla con resultados parciales
                for (SearchResult result : chunks) {
                    view.addSearchResult(result);
                }
            }

            @Override
            protected void done() {
                try {
                    lastSearchResults = get();
                    view.setSearching(false);
                    view.setProgress(100);

                    String message = String.format(
                            "Búsqueda completada: %d coincidencia(s) encontrada(s)",
                            lastSearchResults.size());
                    view.setStatusMessage(message);

                    if (lastSearchResults.isEmpty()) {
                        showInfo("Sin resultados",
                                "No se encontraron coincidencias para '" + lastSearchPattern + "'");
                    }

                } catch (CancellationException e) {
                    view.setSearching(false);
                    view.setStatusMessage("Búsqueda cancelada");
                } catch (InterruptedException | ExecutionException e) {
                    view.setSearching(false);
                    showError("Error de búsqueda", e.getCause().getMessage());
                }
            }
        };

        currentWorker = worker;
        worker.execute();
    }

    /**
     * Inicia una operación de reemplazo en segundo plano.
     *
     * @param replaceText Texto de reemplazo
     */
    public void startReplace(String replaceText) {
        // Validaciones
        if (lastSearchResults == null || lastSearchResults.isEmpty()) {
            showError("Sin resultados", "Primero realice una búsqueda.");
            return;
        }

        if (replaceText == null) {
            replaceText = "";
        }

        // Confirmar reemplazo
        int confirm = JOptionPane.showConfirmDialog(
                view,
                String.format("¿Reemplazar %d coincidencia(s)?\n\n'%s' → '%s'",
                        lastSearchResults.size(), lastSearchPattern, replaceText),
                "Confirmar reemplazo",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        cancelCurrentOperation();

        final String finalReplaceText = replaceText;

        view.setSearching(true);
        view.setStatusMessage("Reemplazando...");

        SwingWorker<List<ReplaceResult>, ReplaceResult> worker = new SwingWorker<>() {
            @Override
            protected List<ReplaceResult> doInBackground() throws Exception {
                textReplacer.setOptions(currentOptions);

                textReplacer.setProgressListener(new TextReplacer.ReplaceProgressListener() {
                    @Override
                    public void onProgress(File currentFile, int current, int total, int replacements) {
                        int percent = (int) ((current * 100.0) / total);
                        view.setProgress(percent);
                        view.setStatusMessage(String.format(
                                "Reemplazando... %d/%d archivos (%d reemplazos)",
                                current, total, replacements));
                    }

                    @Override
                    public void onFileProcessed(ReplaceResult result) {
                        publish(result);
                    }
                });

                return textReplacer.replaceAll(lastSearchResults, finalReplaceText);
            }

            @Override
            protected void process(List<ReplaceResult> chunks) {
                for (ReplaceResult result : chunks) {
                    if (!result.isSuccess()) {
                        view.setStatusMessage("Error: " + result.getErrorMessage());
                    }
                }
            }

            @Override
            protected void done() {
                try {
                    List<ReplaceResult> results = get();
                    view.setSearching(false);
                    view.setProgress(100);

                    TextReplacer.ReplacementStats stats = textReplacer.getStats(results);

                    String message = String.format(
                            "Reemplazo completado: %d archivo(s), %d reemplazo(s)",
                            stats.getFilesModified(),
                            stats.getTotalReplacements());
                    view.setStatusMessage(message);

                    // Limpiar resultados después de reemplazar
                    lastSearchResults = null;
                    view.clearResults();

                    showInfo("Reemplazo completado", message);

                } catch (CancellationException e) {
                    view.setSearching(false);
                    view.setStatusMessage("Reemplazo cancelado");
                } catch (InterruptedException | ExecutionException e) {
                    view.setSearching(false);
                    showError("Error de reemplazo", e.getCause().getMessage());
                }
            }
        };

        currentWorker = worker;
        worker.execute();
    }

    /**
     * Cancela la operación actual en segundo plano.
     */
    public void cancelCurrentOperation() {
        if (currentWorker != null && !currentWorker.isDone()) {
            currentWorker.cancel(true);
            fileSearcher.cancel();
            textReplacer.cancel();
        }
    }

    /**
     * Verifica si hay una operación en curso.
     *
     * @return true si hay operación activa
     */
    public boolean isOperationRunning() {
        return currentWorker != null && !currentWorker.isDone();
    }

    /**
     * Abre un archivo en la ubicación del resultado seleccionado.
     *
     * @param result Resultado de búsqueda
     */
    public void openFileAtResult(SearchResult result) {
        if (result == null || result.getFile() == null) {
            return;
        }

        try {
            File file = result.getFile();
            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().open(file);
            } else {
                showInfo("Archivo", "Ruta: " + file.getAbsolutePath() +
                        "\nLínea: " + result.getLineNumber());
            }
        } catch (Exception e) {
            showError("Error", "No se pudo abrir el archivo: " + e.getMessage());
        }
    }

    /**
     * Muestra la vista previa de reemplazo para un resultado.
     *
     * @param result      Resultado de búsqueda
     * @param replaceText Texto de reemplazo
     */
    public void showPreview(SearchResult result, String replaceText) {
        if (result == null) {
            return;
        }

        String original = result.getLineContent();
        String replaced = original.replace(result.getMatchedText(), replaceText);

        String preview = String.format(
                "Archivo: %s\nLínea: %d\n\nOriginal:\n%s\n\nReemplazo:\n%s",
                result.getFileName(),
                result.getLineNumber(),
                original,
                replaced);

        JOptionPane.showMessageDialog(
                view,
                preview,
                "Vista Previa",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Muestra un mensaje de error.
     *
     * @param title   Título del diálogo
     * @param message Mensaje de error
     */
    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(
                view,
                message,
                title,
                JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Muestra un mensaje informativo.
     *
     * @param title   Título del diálogo
     * @param message Mensaje
     */
    private void showInfo(String title, String message) {
        JOptionPane.showMessageDialog(
                view,
                message,
                title,
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Limpia el estado del controlador.
     */
    public void reset() {
        cancelCurrentOperation();
        lastSearchResults = null;
        lastSearchPattern = null;
        currentDirectory = null;
        fileSearcher.reset();
        textReplacer.reset();
    }
}
