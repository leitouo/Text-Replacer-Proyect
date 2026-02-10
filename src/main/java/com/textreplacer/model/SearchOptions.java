package com.textreplacer.model;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Representa las opciones de configuración para una operación de búsqueda.
 * <p>
 * Esta clase utiliza el patrón Builder para facilitar la construcción
 * de objetos con múltiples opciones configurables. Permite configurar
 * sensibilidad a mayúsculas, uso de expresiones regulares, búsqueda
 * recursiva y filtrado por extensiones de archivo.
 * </p>
 * 
 * <h3>Ejemplo de uso:</h3>
 * 
 * <pre>{@code
 * SearchOptions options = new SearchOptions.Builder()
 *         .caseSensitive(true)
 *         .useRegex(false)
 *         .recursive(true)
 *         .extensions("txt", "java", "xml")
 *         .build();
 * }</pre>
 * 
 * @author Proyecto Técnicas de Programación 3
 * @version 1.0.0
 * @since 2026-01-25
 */
public class SearchOptions {

    /** Indica si la búsqueda es sensible a mayúsculas/minúsculas */
    private final boolean caseSensitive;

    /** Indica si se deben usar expresiones regulares */
    private final boolean useRegex;

    /** Indica si se debe buscar recursivamente en subdirectorios */
    private final boolean recursive;

    /** Conjunto de extensiones de archivo permitidas (sin el punto) */
    private final Set<String> extensions;

    /** Indica si se debe crear backup antes de reemplazar */
    private final boolean createBackup;

    /**
     * Constructor privado. Usar {@link Builder} para crear instancias.
     *
     * @param builder Builder con la configuración deseada
     */
    private SearchOptions(Builder builder) {
        this.caseSensitive = builder.caseSensitive;
        this.useRegex = builder.useRegex;
        this.recursive = builder.recursive;
        this.extensions = new HashSet<>(builder.extensions);
        this.createBackup = builder.createBackup;
    }

    /**
     * Crea instancia con opciones por defecto.
     * <ul>
     * <li>caseSensitive: false</li>
     * <li>useRegex: false</li>
     * <li>recursive: true</li>
     * <li>createBackup: true</li>
     * <li>extensions: vacío (todos los archivos de texto)</li>
     * </ul>
     *
     * @return Nueva instancia con valores por defecto
     */
    public static SearchOptions getDefault() {
        return new Builder().build();
    }

    /**
     * Verifica si la búsqueda es sensible a mayúsculas/minúsculas.
     *
     * @return true si es sensible a mayúsculas
     */
    public boolean isCaseSensitive() {
        return caseSensitive;
    }

    /**
     * Verifica si se usan expresiones regulares.
     *
     * @return true si se usan regex
     */
    public boolean isUseRegex() {
        return useRegex;
    }

    /**
     * Verifica si la búsqueda es recursiva.
     *
     * @return true si es recursiva
     */
    public boolean isRecursive() {
        return recursive;
    }

    /**
     * Obtiene las extensiones de archivo permitidas.
     *
     * @return Set de extensiones (sin el punto)
     */
    public Set<String> getExtensions() {
        return new HashSet<>(extensions);
    }

    /**
     * Verifica si hay filtro de extensiones activo.
     *
     * @return true si hay extensiones configuradas
     */
    public boolean hasExtensionFilter() {
        return !extensions.isEmpty();
    }

    /**
     * Verifica si una extensión está permitida.
     *
     * @param extension Extensión a verificar (con o sin punto)
     * @return true si está permitida o no hay filtro
     */
    public boolean isExtensionAllowed(String extension) {
        if (!hasExtensionFilter()) {
            return true;
        }
        String ext = extension.startsWith(".") ? extension.substring(1) : extension;
        return extensions.contains(ext.toLowerCase());
    }

    /**
     * Verifica si se debe crear backup antes de reemplazar.
     *
     * @return true si se deben crear backups
     */
    public boolean isCreateBackup() {
        return createBackup;
    }

    @Override
    public String toString() {
        return String.format(
                "SearchOptions[caseSensitive=%s, useRegex=%s, recursive=%s, extensions=%s, createBackup=%s]",
                caseSensitive, useRegex, recursive, extensions, createBackup);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        SearchOptions that = (SearchOptions) o;
        return caseSensitive == that.caseSensitive &&
                useRegex == that.useRegex &&
                recursive == that.recursive &&
                createBackup == that.createBackup &&
                Objects.equals(extensions, that.extensions);
    }

    @Override
    public int hashCode() {
        return Objects.hash(caseSensitive, useRegex, recursive, extensions, createBackup);
    }

    /**
     * Builder para construir instancias de {@link SearchOptions}.
     * <p>
     * Permite configurar las opciones de búsqueda de forma fluida.
     * </p>
     */
    public static class Builder {
        private boolean caseSensitive = false;
        private boolean useRegex = false;
        private boolean recursive = true;
        private Set<String> extensions = new HashSet<>();
        private boolean createBackup = true;

        /**
         * Crea un nuevo Builder con valores por defecto.
         */
        public Builder() {
            // Valores por defecto ya asignados
        }

        /**
         * Configura la sensibilidad a mayúsculas/minúsculas.
         *
         * @param caseSensitive true para búsqueda sensible
         * @return Este builder para encadenamiento
         */
        public Builder caseSensitive(boolean caseSensitive) {
            this.caseSensitive = caseSensitive;
            return this;
        }

        /**
         * Configura el uso de expresiones regulares.
         *
         * @param useRegex true para usar regex
         * @return Este builder para encadenamiento
         */
        public Builder useRegex(boolean useRegex) {
            this.useRegex = useRegex;
            return this;
        }

        /**
         * Configura la búsqueda recursiva.
         *
         * @param recursive true para buscar en subdirectorios
         * @return Este builder para encadenamiento
         */
        public Builder recursive(boolean recursive) {
            this.recursive = recursive;
            return this;
        }

        /**
         * Configura las extensiones de archivo permitidas.
         *
         * @param extensions Extensiones a permitir (sin el punto)
         * @return Este builder para encadenamiento
         */
        public Builder extensions(String... extensions) {
            this.extensions.clear();
            for (String ext : extensions) {
                if (ext != null && !ext.trim().isEmpty()) {
                    String cleanExt = ext.startsWith(".") ? ext.substring(1) : ext;
                    this.extensions.add(cleanExt.toLowerCase().trim());
                }
            }
            return this;
        }

        /**
         * Configura las extensiones desde una cadena separada por comas.
         *
         * @param extensionsString Extensiones separadas por coma (ej: "txt,java,xml")
         * @return Este builder para encadenamiento
         */
        public Builder extensionsFromString(String extensionsString) {
            if (extensionsString != null && !extensionsString.trim().isEmpty()) {
                String[] parts = extensionsString.split("[,;\\s]+");
                return extensions(parts);
            }
            this.extensions.clear();
            return this;
        }

        /**
         * Configura la creación de backups.
         *
         * @param createBackup true para crear backups
         * @return Este builder para encadenamiento
         */
        public Builder createBackup(boolean createBackup) {
            this.createBackup = createBackup;
            return this;
        }

        /**
         * Construye la instancia de SearchOptions.
         *
         * @return Nueva instancia configurada
         */
        public SearchOptions build() {
            return new SearchOptions(this);
        }
    }
}
