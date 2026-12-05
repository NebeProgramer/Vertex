package com.mycompany.problema.programacion.lineal.parser;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Qué escribe la tecla Tab en el Editor (Ajustes › Editor › Autocompletar
 * con Tab), según lo que hay antes del cursor en esa línea:
 *
 * <ul>
 * <li>después de un coeficiente ("3", "2.5"), al inicio de la línea o
 * después de + / − → la letra y el número de la variable que sigue
 * ("3" → "3x2");</li>
 * <li>después de la letra sola ("3x") → el número ("3x2");</li>
 * <li>después de un término completo ("3x2") → "+";</li>
 * <li>en el lado derecho (después de &lt;=, &gt;= o =) → nada.</li>
 * </ul>
 *
 * La variable que sigue respeta el orden de Z (decisión del autor): en una
 * restricción es la siguiente variable de Z que todavía no está en esa
 * línea, contando desde la última escrita; si ya están todas, la mayor más
 * uno. En Z es la última escrita más uno.
 */
public final class AutocompletadoTab {

    private static final Pattern COMPARADOR = Pattern.compile("(<=|>=|=|<|>)");

    private AutocompletadoTab() {
    }

    /**
     * @param antes  texto de la línea antes del cursor
     * @param textoZ texto de la función objetivo (para el orden de las variables)
     * @param letra  'x' en el primal, 'y' en el dual
     * @param esZ    true si se está escribiendo la función objetivo
     * @return lo que hay que insertar en el cursor ("" si nada)
     */
    public static String completar(String antes, String textoZ, char letra, boolean esZ) {
        String linea = antes == null ? "" : antes;
        if (!esZ && COMPARADOR.matcher(linea).find()) {
            return ""; // lado derecho: ahí va un número, no una variable
        }
        String sinEspacios = linea.replaceAll("\\s+", "");
        char minuscula = Character.toLowerCase(letra);
        Pattern patron = Pattern.compile("(?i)" + minuscula + "(\\d+)");
        List<Integer> enLinea = new ArrayList<>();
        Matcher m = patron.matcher(sinEspacios);
        while (m.find()) {
            enLinea.add(Integer.parseInt(m.group(1)));
        }

        if (sinEspacios.matches("(?is).*" + minuscula + "\\d+")) {
            return "+"; // término completo: sigue otro término
        }
        if (sinEspacios.matches("(?is).*" + minuscula)) {
            return String.valueOf(siguiente(enLinea, textoZ, letra, esZ)); // falta el número
        }
        if (sinEspacios.isEmpty() || sinEspacios.matches(".*[+\\-]") || sinEspacios.matches(".*[+\\-]?\\d+(\\.\\d*)?")
                || sinEspacios.matches(".*[+\\-]?\\d+/\\d+")) {
            return minuscula + String.valueOf(siguiente(enLinea, textoZ, letra, esZ));
        }
        return "";
    }

    /** Índice de la variable que sigue, según el orden de Z (ver la documentación de la clase). */
    static int siguiente(List<Integer> enLinea, String textoZ, char letra, boolean esZ) {
        int ultima = enLinea.isEmpty() ? 0 : enLinea.get(enLinea.size() - 1);
        if (esZ) {
            return ultima + 1;
        }
        List<Integer> ordenZ = new ArrayList<>(ValidadorLinea.variablesDe(textoZ, letra));
        Set<Integer> usadas = new LinkedHashSet<>(enLinea);
        if (ordenZ.isEmpty()) {
            return ultima + 1;
        }
        int desde = enLinea.isEmpty() ? 0 : ordenZ.indexOf(ultima) + 1; // -1 + 1 = 0 si la última no está en Z
        for (int k = 0; k < ordenZ.size(); k++) {
            int candidata = ordenZ.get((desde + k) % ordenZ.size());
            if (!usadas.contains(candidata)) {
                return candidata;
            }
        }
        int mayor = ultima;
        for (int v : ordenZ) {
            mayor = Math.max(mayor, v);
        }
        return mayor + 1;
    }
}
