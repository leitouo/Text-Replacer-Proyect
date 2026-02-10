package com.textreplacer.util;

import java.io.*;
import java.nio.charset.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Clase de utilidades para operaciones con archivos.
 * <p>
 * Proporciona métodos estáticos para lectura, escritura, backup
 * y manipulación de archivos y directorios.
 * </p>
 * 
 * @author Proyecto Técnicas de Programación 3
 * @version 1.0.0
 * @since 2026-01-25
 */
public final class FileUtils {

    /** Formato de fecha para timestamps en nombres de archivo */
    private static final SimpleDateFormat TIMESTAMP_FORMAT = new SimpleDateFormat("yyyyMMdd_HHmmss");

    /** Charset por defecto para lectura/escritura */
    private static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;

    /**
     * Constructor privado para prevenir instanciación.
     */
    private FileUtils() {
        throw new AssertionError("Clase de utilidades - no instanciable");
    }

    /**
     * Lee el contenido completo de un archivo como String.
     *
     * @param file Archivo a leer
     * @return Contenido del archivo
     * @throws IOException si hay error de lectura
     */
    public static String readFileToString(File file) throws IOException {
        return Files.readString(file.toPath(), DEFAULT_CHARSET);
    }

    /**
     * Lee el contenido de un archivo con charset específico.
     *
     * @param file    Archivo a leer
     * @param charset Charset a usar
     * @return Contenido del archivo
     * @throws IOException si hay error de lectura
     */
    public static String readFileToString(File file, Charset charset) throws IOException {
        return Files.readString(file.toPath(), charset);
    }

    /**
     * Lee todas las líneas de un archivo.
     *
     * @param file Archivo a leer
     * @return Lista de líneas
     * @throws IOException si hay error de lectura
     */
    public static List<String> readLines(File file) throws IOException {
        return Files.readAllLines(file.toPath(), DEFAULT_CHARSET);
    }

    /**
     * Escribe contenido a un archivo.
     *
     * @param file    Archivo destino
     * @param content Contenido a escribir
     * @throws IOException si hay error de escritura
     */
    public static void writeStringToFile(File file, String content) throws IOException {
        Files.writeString(file.toPath(), content, DEFAULT_CHARSET);
    }

    /**
     * Escribe contenido a un archivo con charset específico.
     *
     * @param file    Archivo destino
     * @param content Contenido a escribir
     * @param charset Charset a usar
     * @throws IOException si hay error de escritura
     */
    public static void writeStringToFile(File file, String content, Charset charset)
            throws IOException {
        Files.writeString(file.toPath(), content, charset);
    }

    /**
     * Escribe líneas a un archivo.
     *
     * @param file  Archivo destino
     * @param lines Líneas a escribir
     * @throws IOException si hay error de escritura
     */
    public static void writeLines(File file, List<String> lines) throws IOException {
        Files.write(file.toPath(), lines, DEFAULT_CHARSET);
    }

    /**
     * Crea un backup de un archivo.
     *
     * @param file Archivo a respaldar
     * @return Archivo de backup creado
     * @throws IOException si hay error al crear el backup
     */
    public static File createBackup(File file) throws IOException {
        String timestamp = TIMESTAMP_FORMAT.format(new Date());
        String backupName = file.getName() + ".bak_" + timestamp;
        File backupFile = new File(file.getParentFile(), backupName);

        Files.copy(file.toPath(), backupFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

        return backupFile;
    }

    /**
     * Copia un archivo a otra ubicación.
     *
     * @param source      Archivo origen
     * @param destination Archivo destino
     * @throws IOException si hay error en la copia
     */
    public static void copyFile(File source, File destination) throws IOException {
        Files.copy(source.toPath(), destination.toPath(),
                StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * Mueve un archivo a otra ubicación.
     *
     * @param source      Archivo origen
     * @param destination Archivo destino
     * @throws IOException si hay error en el movimiento
     */
    public static void moveFile(File source, File destination) throws IOException {
        Files.move(source.toPath(), destination.toPath(),
                StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * Obtiene la extensión de un archivo.
     *
     * @param file Archivo
     * @return Extensión sin el punto, o cadena vacía
     */
    public static String getExtension(File file) {
        return getExtension(file.getName());
    }

    /**
     * Obtiene la extensión de un nombre de archivo.
     *
     * @param fileName Nombre del archivo
     * @return Extensión sin el punto, o cadena vacía
     */
    public static String getExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot > 0 && lastDot < fileName.length() - 1) {
            return fileName.substring(lastDot + 1).toLowerCase();
        }
        return "";
    }

    /**
     * Obtiene el nombre base de un archivo (sin extensión).
     *
     * @param file Archivo
     * @return Nombre sin extensión
     */
    public static String getBaseName(File file) {
        return getBaseName(file.getName());
    }

    /**
     * Obtiene el nombre base de un archivo (sin extensión).
     *
     * @param fileName Nombre del archivo
     * @return Nombre sin extensión
     */
    public static String getBaseName(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot > 0) {
            return fileName.substring(0, lastDot);
        }
        return fileName;
    }

    /**
     * Formatea el tamaño de un archivo de forma legible.
     *
     * @param bytes Tamaño en bytes
     * @return Tamaño formateado (KB, MB, etc.)
     */
    public static String formatFileSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }

        String[] units = { "KB", "MB", "GB", "TB" };
        int unitIndex = 0;
        double size = bytes / 1024.0;

        while (size >= 1024 && unitIndex < units.length - 1) {
            size /= 1024;
            unitIndex++;
        }

        return String.format("%.2f %s", size, units[unitIndex]);
    }

    /**
     * Lista todos los archivos en un directorio.
     *
     * @param directory Directorio a listar
     * @param recursive Si buscar recursivamente
     * @return Lista de archivos
     */
    public static List<File> listFiles(File directory, boolean recursive) {
        List<File> files = new ArrayList<>();
        listFilesRecursive(directory, files, recursive);
        return files;
    }

    /**
     * Lista archivos recursivamente.
     *
     * @param directory Directorio actual
     * @param files     Lista donde agregar archivos
     * @param recursive Si continuar recursivamente
     */
    private static void listFilesRecursive(File directory, List<File> files, boolean recursive) {
        File[] children = directory.listFiles();
        if (children == null) {
            return;
        }

        for (File child : children) {
            if (child.isDirectory()) {
                if (recursive) {
                    listFilesRecursive(child, files, true);
                }
            } else {
                files.add(child);
            }
        }
    }

    /**
     * Obtiene la ruta relativa de un archivo respecto a un directorio base.
     *
     * @param baseDir Directorio base
     * @param file    Archivo
     * @return Ruta relativa
     */
    public static String getRelativePath(File baseDir, File file) {
        try {
            Path basePath = baseDir.toPath().toAbsolutePath();
            Path filePath = file.toPath().toAbsolutePath();
            return basePath.relativize(filePath).toString();
        } catch (Exception e) {
            return file.getAbsolutePath();
        }
    }

    /**
     * Verifica si un archivo existe y es legible.
     *
     * @param file Archivo a verificar
     * @return true si existe y es legible
     */
    public static boolean isReadable(File file) {
        return file != null && file.exists() && file.isFile() && file.canRead();
    }

    /**
     * Verifica si un archivo existe y es escribible.
     *
     * @param file Archivo a verificar
     * @return true si existe y es escribible
     */
    public static boolean isWritable(File file) {
        return file != null && file.exists() && file.isFile() && file.canWrite();
    }

    /**
     * Crea un directorio y todos sus padres si no existen.
     *
     * @param directory Directorio a crear
     * @return true si se creó o ya existía
     */
    public static boolean ensureDirectoryExists(File directory) {
        if (directory.exists()) {
            return directory.isDirectory();
        }
        return directory.mkdirs();
    }

    /**
     * Genera un nombre de archivo único en un directorio.
     *
     * @param directory Directorio destino
     * @param baseName  Nombre base deseado
     * @param extension Extensión del archivo
     * @return Archivo con nombre único
     */
    public static File getUniqueFile(File directory, String baseName, String extension) {
        String ext = extension.startsWith(".") ? extension : "." + extension;
        File file = new File(directory, baseName + ext);
        int counter = 1;

        while (file.exists()) {
            file = new File(directory, baseName + "_" + counter + ext);
            counter++;
        }

        return file;
    }
}
