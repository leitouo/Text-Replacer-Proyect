package com.textreplacer.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Clase de utilidades para manipulación de cadenas de texto.
 * <p>
 * Proporciona métodos estáticos para operaciones comunes con strings,
 * como resaltado de coincidencias, truncamiento y escape de caracteres.
 * </p>
 * 
 * @author Proyecto Técnicas de Programación 3
 * @version 1.0.0
 * @since 2026-01-25
 */
public final class StringUtils {

    /** Caracteres especiales de expresiones regulares */
    private static final String REGEX_SPECIAL_CHARS = "\\^$.|?*+()[]{}";

    /**
     * Constructor privado para prevenir instanciación.
     */
    private StringUtils() {
        throw new AssertionError("Clase de utilidades - no instanciable");
    }

    /**
     * Verifica si una cadena está vacía o es null.
     *
     * @param str Cadena a verificar
     * @return true si es null o vacía
     */
    public static boolean isEmpty(String str) {
        return str == null || str.isEmpty();
    }

    /**
     * Verifica si una cadena está vacía, es null o solo tiene espacios.
     *
     * @param str Cadena a verificar
     * @return true si es null, vacía o solo espacios
     */
    public static boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Trunca una cadena a un máximo de caracteres.
     *
     * @param str       Cadena a truncar
     * @param maxLength Longitud máxima
     * @return Cadena truncada con "..." si excede el máximo
     */
    public static String truncate(String str, int maxLength) {
        if (str == null || str.length() <= maxLength) {
            return str;
        }
        if (maxLength <= 3) {
            return str.substring(0, maxLength);
        }
        return str.substring(0, maxLength - 3) + "...";
    }

    /**
     * Trunca una cadena desde el centro.
     *
     * @param str       Cadena a truncar
     * @param maxLength Longitud máxima
     * @return Cadena con parte central reemplazada por "..."
     */
    public static String truncateMiddle(String str, int maxLength) {
        if (str == null || str.length() <= maxLength) {
            return str;
        }
        if (maxLength <= 5) {
            return str.substring(0, maxLength);
        }

        int half = (maxLength - 3) / 2;
        return str.substring(0, half) + "..." + str.substring(str.length() - half);
    }

    /**
     * Escapa caracteres especiales de expresiones regulares.
     *
     * @param str Cadena a escapar
     * @return Cadena con caracteres especiales escapados
     */
    public static String escapeRegex(String str) {
        if (str == null) {
            return null;
        }
        return Pattern.quote(str);
    }

    /**
     * Verifica si una cadena contiene caracteres de regex.
     *
     * @param str Cadena a verificar
     * @return true si contiene caracteres especiales de regex
     */
    public static boolean containsRegexChars(String str) {
        if (str == null) {
            return false;
        }
        for (char c : REGEX_SPECIAL_CHARS.toCharArray()) {
            if (str.indexOf(c) >= 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * Resalta las coincidencias de un patrón en un texto usando HTML.
     *
     * @param text          Texto donde buscar
     * @param pattern       Patrón a resaltar
     * @param caseSensitive Si es sensible a mayúsculas
     * @return Texto con coincidencias resaltadas en HTML
     */
    public static String highlightMatches(String text, String pattern, boolean caseSensitive) {
        if (text == null || pattern == null || pattern.isEmpty()) {
            return text;
        }

        try {
            int flags = caseSensitive ? 0 : Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
            Pattern p = Pattern.compile(Pattern.quote(pattern), flags);
            Matcher m = p.matcher(text);

            StringBuilder sb = new StringBuilder();
            while (m.find()) {
                m.appendReplacement(sb, "<b style='background-color:#ffff00'>" +
                        Matcher.quoteReplacement(m.group()) + "</b>");
            }
            m.appendTail(sb);

            return sb.toString();

        } catch (Exception e) {
            return text;
        }
    }

    /**
     * Resalta coincidencias usando marcadores de texto plano.
     *
     * @param text          Texto donde buscar
     * @param pattern       Patrón a resaltar
     * @param startMarker   Marcador de inicio
     * @param endMarker     Marcador de fin
     * @param caseSensitive Si es sensible a mayúsculas
     * @return Texto con coincidencias resaltadas
     */
    public static String highlightMatchesPlain(String text, String pattern,
            String startMarker, String endMarker, boolean caseSensitive) {
        if (text == null || pattern == null || pattern.isEmpty()) {
            return text;
        }

        try {
            int flags = caseSensitive ? 0 : Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
            Pattern p = Pattern.compile(Pattern.quote(pattern), flags);
            Matcher m = p.matcher(text);

            StringBuilder sb = new StringBuilder();
            while (m.find()) {
                m.appendReplacement(sb, Matcher.quoteReplacement(
                        startMarker + m.group() + endMarker));
            }
            m.appendTail(sb);

            return sb.toString();

        } catch (Exception e) {
            return text;
        }
    }

    /**
     * Cuenta el número de ocurrencias de un patrón en un texto.
     *
     * @param text          Texto donde buscar
     * @param pattern       Patrón a buscar
     * @param caseSensitive Si es sensible a mayúsculas
     * @return Número de ocurrencias
     */
    public static int countOccurrences(String text, String pattern, boolean caseSensitive) {
        if (text == null || pattern == null || pattern.isEmpty()) {
            return 0;
        }

        int flags = caseSensitive ? 0 : Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
        Pattern p = Pattern.compile(Pattern.quote(pattern), flags);
        Matcher m = p.matcher(text);

        int count = 0;
        while (m.find()) {
            count++;
        }
        return count;
    }

    /**
     * Obtiene un fragmento de texto alrededor de una posición.
     *
     * @param text        Texto completo
     * @param position    Posición central
     * @param contextSize Caracteres de contexto a cada lado
     * @return Fragmento de texto con contexto
     */
    public static String getContextSnippet(String text, int position, int contextSize) {
        if (text == null || position < 0 || position >= text.length()) {
            return "";
        }

        int start = Math.max(0, position - contextSize);
        int end = Math.min(text.length(), position + contextSize);

        StringBuilder sb = new StringBuilder();
        if (start > 0) {
            sb.append("...");
        }
        sb.append(text.substring(start, end));
        if (end < text.length()) {
            sb.append("...");
        }
        return sb.toString();
    }

    /**
     * Formatea un número con separadores de miles.
     *
     * @param number Número a formatear
     * @return Número formateado
     */
    public static String formatNumber(long number) {
        return String.format("%,d", number);
    }

    /**
     * Normaliza espacios en blanco en una cadena.
     * Reemplaza múltiples espacios por uno solo y elimina espacios al inicio/fin.
     *
     * @param str Cadena a normalizar
     * @return Cadena normalizada
     */
    public static String normalizeWhitespace(String str) {
        if (str == null) {
            return null;
        }
        return str.trim().replaceAll("\\s+", " ");
    }

    /**
     * Convierte la primera letra a mayúscula.
     *
     * @param str Cadena a capitalizar
     * @return Cadena capitalizada
     */
    public static String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }

    /**
     * Repite una cadena un número de veces.
     *
     * @param str   Cadena a repetir
     * @param times Número de repeticiones
     * @return Cadena repetida
     */
    public static String repeat(String str, int times) {
        if (str == null || times <= 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder(str.length() * times);
        for (int i = 0; i < times; i++) {
            sb.append(str);
        }
        return sb.toString();
    }

    /**
     * Rellena una cadena a la izquierda hasta alcanzar un tamaño.
     *
     * @param str     Cadena original
     * @param length  Tamaño final deseado
     * @param padChar Carácter de relleno
     * @return Cadena rellenada
     */
    public static String padLeft(String str, int length, char padChar) {
        if (str == null) {
            str = "";
        }
        if (str.length() >= length) {
            return str;
        }
        return repeat(String.valueOf(padChar), length - str.length()) + str;
    }

    /**
     * Rellena una cadena a la derecha hasta alcanzar un tamaño.
     *
     * @param str     Cadena original
     * @param length  Tamaño final deseado
     * @param padChar Carácter de relleno
     * @return Cadena rellenada
     */
    public static String padRight(String str, int length, char padChar) {
        if (str == null) {
            str = "";
        }
        if (str.length() >= length) {
            return str;
        }
        return str + repeat(String.valueOf(padChar), length - str.length());
    }
}
