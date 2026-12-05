package com.mycompany.problema.programacion.lineal.parser;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Revisa una sola línea del Editor (Z o una restricción) y dice qué tiene
 * mal, en palabras para el estudiante. Lo usan la validación en vivo (el
 * subrayado rojo mientras se escribe) y "señalar el error" al fallar
 * Calcular, para llevar el cursor a la línea que lo causa.
 *
 * Aplica las mismas reglas que Calcular (ParserLP y validateAndBuild), pero
 * línea por línea y sin lanzar excepciones: devuelve el mensaje o null.
 * La letra de las variables es x en el problema primal e y en el dual.
 */
public final class ValidadorLinea {

    private static final Pattern OPERADOR = Pattern.compile("(<=|>=|=|<|>)");
    private static final Pattern NUMERO = Pattern.compile("-?\\d+(\\.\\d+)?");

    private ValidadorLinea() {
    }

    /** Error de la función objetivo, o null si está bien (o vacía: vacía no es un error mientras se escribe). */
    public static String errorFuncionObjetivo(String fo, char letra) {
        if (fo == null || fo.trim().isEmpty()) {
            return null;
        }
        String otra = otraLetra(fo, letra);
        if (otra != null) {
            return otra;
        }
        if (OPERADOR.matcher(fo).find()) {
            return "La función objetivo no lleva <=, >= ni =: esos signos van en las restricciones.";
        }
        try {
            if (ParserLP.parsearTerminos(aX(fo, letra)).isEmpty()) {
                return "La función objetivo no tiene ninguna variable.";
            }
        } catch (IllegalArgumentException ex) {
            return conLetra(explicar(ex.getMessage()), letra);
        }
        return null;
    }

    /**
     * Error de una restricción, o null si está bien o la línea está en blanco.
     *
     * @param variablesZ índices de las variables de Z; null si Z todavía no se puede leer (no se
     *                   revisa entonces que las variables de la restricción estén en Z)
     */
    public static String errorRestriccion(String linea, char letra, Set<Integer> variablesZ) {
        if (linea == null || linea.trim().isEmpty()) {
            return null;
        }
        String otra = otraLetra(linea, letra);
        if (otra != null) {
            return otra;
        }
        String limpia = linea.replaceAll("\\s+", "");
        Matcher op = OPERADOR.matcher(limpia);
        int operadores = 0;
        while (op.find()) {
            operadores++;
        }
        if (operadores == 0) {
            return "Falta el signo de la restricción: <=, >= o =.";
        }
        if (operadores > 1) {
            return "La restricción tiene más de un signo (<=, >= o =): debe tener uno solo.";
        }
        String[] partes;
        try {
            partes = ParserLP.partirRestriccion(aX(limpia, letra));
        } catch (IllegalArgumentException ex) {
            return conLetra(explicar(ex.getMessage()), letra);
        }
        if (!NUMERO.matcher(partes[2]).matches()) {
            return "Después de " + partes[1] + " va un solo número (el lado derecho), no \"" + conLetra(partes[2], letra) + "\".";
        }
        java.util.Map<Integer, Double> terminos;
        try {
            terminos = ParserLP.parsearTerminos(partes[0]);
        } catch (IllegalArgumentException ex) {
            return conLetra(explicar(ex.getMessage()), letra);
        }
        if (variablesZ != null && !variablesZ.isEmpty()) {
            for (int indice : terminos.keySet()) {
                if (!variablesZ.contains(indice)) {
                    return letra + "" + indice + " no está en la función objetivo: agrégala a Z (con 0 si no aporta).";
                }
            }
        }
        return null;
    }

    /** Índices de las variables de Z, en el orden en que aparecen (vacío si no hay). */
    public static Set<Integer> variablesDe(String fo, char letra) {
        Set<Integer> r = new LinkedHashSet<>();
        if (fo == null) {
            return r;
        }
        Matcher m = Pattern.compile("(?i)" + Pattern.quote(String.valueOf(letra)) + "(\\d+)").matcher(fo);
        while (m.find()) {
            r.add(Integer.parseInt(m.group(1)));
        }
        return r;
    }

    // ---------------------------------------------------------------- auxiliares

    /** Texto pegado con la otra letra (x en el dual, y en el primal). */
    private static String otraLetra(String texto, char letra) {
        char otra = Character.toLowerCase(letra) == 'y' ? 'x' : 'y';
        if (Pattern.compile("(?i)" + otra + "\\d").matcher(texto).find()) {
            return Character.toLowerCase(letra) == 'y'
                    ? "En el problema dual las variables se escriben con y (y1, y2, ...)."
                    : "En el problema primal las variables se escriben con x (x1, x2, ...).";
        }
        return null;
    }

    private static String aX(String texto, char letra) {
        return Character.toLowerCase(letra) == 'x' ? texto : texto.replaceAll("(?i)" + letra + "(\\d)", "x$1");
    }

    private static String conLetra(String mensaje, char letra) {
        if (mensaje == null || Character.toLowerCase(letra) == 'x') {
            return mensaje;
        }
        return mensaje.replaceAll("(?<![A-Za-z])x(\\d)", "y$1");
    }

    /** Los mensajes del parser, más cortos y dirigidos al estudiante. */
    private static String explicar(String mensaje) {
        if (mensaje == null) {
            return "La línea no se puede leer.";
        }
        if (mensaje.contains("operador repetido")) {
            return "Hay un signo repetido (como ++ o +-) o un signo sin término.";
        }
        if (mensaje.contains("no hay nada antes")) {
            return "Falta el lado izquierdo de la restricción (las variables).";
        }
        if (mensaje.contains("no hay término independiente")) {
            return "Falta el número del lado derecho.";
        }
        if (mensaje.startsWith("Término inválido")) {
            int i = mensaje.lastIndexOf(": \"");
            String termino = i >= 0 ? mensaje.substring(i + 3, mensaje.length() - 2) : "";
            return "Este término no se entiende: \"" + termino + "\". Un término es un número seguido de "
                    + "una variable, como 3x1 o -2.5x2.";
        }
        return mensaje;
    }
}
