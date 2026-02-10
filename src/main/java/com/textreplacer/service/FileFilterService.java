package com.textreplacer.service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Servicio para filtrar archivos según criterios específicos.
 * <p>
 * Esta clase proporciona funcionalidad para determinar si un archivo
 * es apto para búsqueda de texto, verificando que sea legible, que
 * no sea binario y que coincida con los filtros de extensión.
 * </p>
 * 
 * @author Proyecto Técnicas de Programación 3
 * @version 1.0.0
 * @since 2026-01-25
 */
public class FileFilterService {

    /** Extensiones conocidas de archivos de texto */
    private static final Set<String> TEXT_EXTENSIONS = new HashSet<>(Arrays.asList(
            // Texto plano
            "txt", "text", "log", "csv", "tsv",
            // Código fuente
            "java", "py", "js", "ts", "jsx", "tsx", "c", "cpp", "h", "hpp",
            "cs", "go", "rs", "rb", "php", "swift", "kt", "kts", "scala",
            // Web
            "html", "htm", "css", "scss", "sass", "less", "xml", "xhtml",
            // Datos
            "json", "yaml", "yml", "toml", "ini", "cfg", "conf", "properties",
            // Documentación
            "md", "markdown", "rst", "adoc", "tex",
            // Scripts
            "sh", "bash", "zsh", "ps1", "bat", "cmd",
            // SQL
            "sql", "ddl", "dml",
            // Otros
            "gradle", "cmake", "makefile", "dockerfile"));

    /** Extensiones conocidas de archivos binarios */
    private static final Set<String> BINARY_EXTENSIONS = new HashSet<>(Arrays.asList(
            // Imágenes
            "jpg", "jpeg", "png", "gif", "bmp", "ico", "svg", "webp", "tiff",
            // Audio
            "mp3", "wav", "ogg", "flac", "aac", "wma",
            // Video
            "mp4", "avi", "mkv", "mov", "wmv", "flv", "webm",
            // Comprimidos
            "zip", "rar", "7z", "tar", "gz", "bz2", "xz",
            // Ejecutables
            "exe", "dll", "so", "dylib", "class", "jar", "war", "ear",
            // Documentos
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "odt",
            // Otros
            "bin", "dat", "db", "sqlite", "sqlite3"));

    /** Tamaño máximo de archivo para procesar (10 MB) */
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    /** Bytes a leer para detectar archivos binarios */
    private static final int BINARY_CHECK_SIZE = 8192;

    /**
     * Constructor por defecto.
     */
    public FileFilterService() {
        // Constructor vacío
    }

    /**
     * Verifica si un archivo es un archivo de texto legible.
     * <p>
     * Comprueba:
     * <ul>
     * <li>Que el archivo exista y sea legible</li>
     * <li>Que no exceda el tamaño máximo</li>
     * <li>Que tenga extensión de texto (o desconocida)</li>
     * <li>Que no sea binario según su contenido</li>
     * </ul>
     *
     * @param file Archivo a verificar
     * @return true si es un archivo de texto procesable
     */
    public boolean isReadableTextFile(File file) {
        // Verificaciones básicas
        if (file == null || !file.exists() || !file.isFile()) {
            return false;
        }

        if (!file.canRead()) {
            return false;
        }

        // Verificar tamaño
        if (file.length() > MAX_FILE_SIZE) {
            return false;
        }

        // Verificar extensión
        String extension = getExtension(file).toLowerCase();

        // Si es extensión binaria conocida, rechazar
        if (BINARY_EXTENSIONS.contains(extension)) {
            return false;
        }

        // Si es extensión de texto conocida, aceptar
        if (TEXT_EXTENSIONS.contains(extension)) {
            return true;
        }

        // Para extensiones desconocidas, verificar contenido
        return !isBinaryContent(file);
    }

    /**
     * Verifica si un archivo tiene contenido binario.
     * <p>
     * Lee los primeros bytes del archivo y busca caracteres
     * no imprimibles que indiquen contenido binario.
     *
     * @param file Archivo a verificar
     * @return true si parece ser binario
     */
    public boolean isBinaryContent(File file) {
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buffer = new byte[BINARY_CHECK_SIZE];
            int bytesRead = fis.read(buffer);

            if (bytesRead <= 0) {
                return false; // Archivo vacío, considerarlo texto
            }

            int nullCount = 0;
            int controlCount = 0;

            for (int i = 0; i < bytesRead; i++) {
                int b = buffer[i] & 0xFF;

                // Byte nulo indica binario
                if (b == 0) {
                    nullCount++;
                    if (nullCount > 1) {
                        return true;
                    }
                }

                // Caracteres de control (excepto tab, newline, carriage return)
                if (b < 9 || (b > 13 && b < 32)) {
                    controlCount++;
                }
            }

            // Si más del 10% son caracteres de control, probablemente es binario
            return controlCount > bytesRead * 0.1;

        } catch (IOException e) {
            // Si no se puede leer, asumir binario
            return true;
        }
    }

    /**
     * Obtiene la extensión de un archivo.
     *
     * @param file Archivo
     * @return Extensión sin el punto, o cadena vacía
     */
    public String getExtension(File file) {
        String name = file.getName();
        int lastDot = name.lastIndexOf('.');
        if (lastDot > 0 && lastDot < name.length() - 1) {
            return name.substring(lastDot + 1);
        }
        return "";
    }

    /**
     * Verifica si una extensión es de archivo de texto conocido.
     *
     * @param extension Extensión a verificar
     * @return true si es extensión de texto
     */
    public boolean isTextExtension(String extension) {
        if (extension == null) {
            return false;
        }
        String ext = extension.startsWith(".") ? extension.substring(1) : extension;
        return TEXT_EXTENSIONS.contains(ext.toLowerCase());
    }

    /**
     * Verifica si una extensión es de archivo binario conocido.
     *
     * @param extension Extensión a verificar
     * @return true si es extensión binaria
     */
    public boolean isBinaryExtension(String extension) {
        if (extension == null) {
            return false;
        }
        String ext = extension.startsWith(".") ? extension.substring(1) : extension;
        return BINARY_EXTENSIONS.contains(ext.toLowerCase());
    }

    /**
     * Obtiene todas las extensiones de texto conocidas.
     *
     * @return Set de extensiones de texto
     */
    public Set<String> getTextExtensions() {
        return new HashSet<>(TEXT_EXTENSIONS);
    }

    /**
     * Obtiene todas las extensiones binarias conocidas.
     *
     * @return Set de extensiones binarias
     */
    public Set<String> getBinaryExtensions() {
        return new HashSet<>(BINARY_EXTENSIONS);
    }

    /**
     * Verifica si un archivo está oculto.
     *
     * @param file Archivo a verificar
     * @return true si está oculto
     */
    public boolean isHiddenFile(File file) {
        if (file == null) {
            return false;
        }
        return file.isHidden() || file.getName().startsWith(".");
    }

    /**
     * Obtiene el tamaño máximo de archivo permitido.
     *
     * @return Tamaño máximo en bytes
     */
    public long getMaxFileSize() {
        return MAX_FILE_SIZE;
    }

    /**
     * Filtra una lista de archivos, retornando solo los que son texto.
     *
     * @param files Lista de archivos
     * @return Lista filtrada de archivos de texto
     */
    public List<File> filterTextFiles(List<File> files) {
        List<File> textFiles = new ArrayList<>();
        for (File file : files) {
            if (isReadableTextFile(file)) {
                textFiles.add(file);
            }
        }
        return textFiles;
    }

    /**
     * Cuenta los archivos de texto en un directorio.
     *
     * @param directory Directorio a analizar
     * @param recursive Si buscar recursivamente
     * @return Número de archivos de texto
     */
    public int countTextFiles(File directory, boolean recursive) {
        if (directory == null || !directory.isDirectory()) {
            return 0;
        }

        int count = 0;
        File[] files = directory.listFiles();

        if (files == null) {
            return 0;
        }

        for (File file : files) {
            if (file.isDirectory() && recursive) {
                count += countTextFiles(file, true);
            } else if (isReadableTextFile(file)) {
                count++;
            }
        }

        return count;
    }
}
