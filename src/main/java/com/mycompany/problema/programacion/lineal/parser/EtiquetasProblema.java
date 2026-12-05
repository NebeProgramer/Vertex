package com.mycompany.problema.programacion.lineal.parser;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.json.JSONObject;

/** Etiquetas opcionales de presentación, separadas de las expresiones matemáticas. */
public final class EtiquetasProblema {

    private static final Pattern NOMBRE_VALIDO = Pattern.compile("[\\p{L}\\p{N}][\\p{L}\\p{N} _.-]{0,63}");
    private static final Pattern LETRA_DUAL = Pattern.compile("(?i)y(?=\\d)");

    private final Map<String, String> variables;
    private final Map<String, String> restricciones;
    /**
     * Transporte y asignación (2.4.0): nombre de cada fila (origen / trabajador) y de cada columna
     * (destino / tarea), por su número desde 1. Las variables siguen siendo xij.
     */
    private final Map<Integer, String> filas;
    private final Map<Integer, String> columnas;

    private EtiquetasProblema(Map<String, String> variables, Map<String, String> restricciones,
            Map<Integer, String> filas, Map<Integer, String> columnas) {
        this.variables = Collections.unmodifiableMap(new LinkedHashMap<>(variables));
        this.restricciones = Collections.unmodifiableMap(new LinkedHashMap<>(restricciones));
        this.filas = Collections.unmodifiableMap(new java.util.TreeMap<>(filas));
        this.columnas = Collections.unmodifiableMap(new java.util.TreeMap<>(columnas));
    }

    public static EtiquetasProblema vacias() {
        return new EtiquetasProblema(Collections.emptyMap(), Collections.emptyMap(),
                Collections.emptyMap(), Collections.emptyMap());
    }

    public static EtiquetasProblema crear(Map<String, String> variables, Map<String, String> restricciones) {
        return crear(variables, restricciones, Collections.emptyMap(), Collections.emptyMap());
    }

    public static EtiquetasProblema crear(Map<String, String> variables, Map<String, String> restricciones,
            Map<Integer, String> filas, Map<Integer, String> columnas) {
        Map<String, String> vars = limpiar(variables, false);
        Map<String, String> restr = limpiar(restricciones, true);
        Map<Integer, String> fil = limpiarIndices(filas);
        Map<Integer, String> col = limpiarIndices(columnas);
        validarUnicos(vars);
        validarUnicos(restr);
        validarUnicos(new LinkedHashMap<>(conClaveTexto(fil)));
        validarUnicos(new LinkedHashMap<>(conClaveTexto(col)));
        return new EtiquetasProblema(vars, restr, fil, col);
    }

    /** Las mismas etiquetas de PL general con otros nombres de filas y columnas (transporte / asignación). */
    public EtiquetasProblema conFilasYColumnas(Map<Integer, String> nuevasFilas, Map<Integer, String> nuevasColumnas) {
        return crear(variables, restricciones, nuevasFilas, nuevasColumnas);
    }

    private static Map<Integer, String> limpiarIndices(Map<Integer, String> fuente) {
        Map<Integer, String> resultado = new java.util.TreeMap<>();
        if (fuente == null) {
            return resultado;
        }
        for (Map.Entry<Integer, String> e : fuente.entrySet()) {
            String nombre = e.getValue() == null ? "" : e.getValue().trim();
            validarNombre(nombre);
            if (e.getKey() != null && e.getKey() > 0 && !nombre.isEmpty()) {
                resultado.put(e.getKey(), nombre);
            }
        }
        return resultado;
    }

    private static Map<String, String> conClaveTexto(Map<Integer, String> fuente) {
        Map<String, String> r = new LinkedHashMap<>();
        fuente.forEach((k, v) -> r.put(String.valueOf(k), v));
        return r;
    }

    private static Map<String, String> limpiar(Map<String, String> fuente, boolean esRestriccion) {
        Map<String, String> resultado = new LinkedHashMap<>();
        if (fuente == null) {
            return resultado;
        }
        for (Map.Entry<String, String> entrada : fuente.entrySet()) {
            String clave = esRestriccion
                    ? claveRestriccion(entrada.getKey())
                    : claveVariable(entrada.getKey());
            String nombre = entrada.getValue() == null ? "" : entrada.getValue().trim();
            validarNombre(nombre);
            if (!nombre.isEmpty()) {
                String anterior = resultado.putIfAbsent(clave, nombre);
                if (anterior != null && !anterior.equalsIgnoreCase(nombre)) {
                    throw new IllegalArgumentException(
                            "No se pueden asignar nombres distintos a restricciones idénticas.");
                }
            }
        }
        return resultado;
    }

    public static void validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return;
        }
        if (!NOMBRE_VALIDO.matcher(nombre.trim()).matches()) {
            throw new IllegalArgumentException(
                    "Usa hasta 64 letras, números, espacios, guiones, puntos o guiones bajos; empieza por letra o número.");
        }
    }

    private static void validarUnicos(Map<String, String> nombres) {
        Set<String> vistos = new LinkedHashSet<>();
        for (String nombre : nombres.values()) {
            String clave = nombre.toLowerCase(Locale.ROOT);
            if (!vistos.add(clave)) {
                throw new IllegalArgumentException("Los nombres personalizados deben ser únicos dentro de su categoría.");
            }
        }
    }

    public static String claveVariable(String identificador) {
        return identificador == null ? "" : identificador.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * La expresión completa es la identidad conservadora de la restricción:
     * reordenar filas no mueve etiquetas y editar la expresión crea otra clave.
     */
    public static String claveRestriccion(String expresion) {
        if (expresion == null) {
            return "";
        }
        String normalizada = expresion.replaceAll("\\s+", "").toLowerCase(Locale.ROOT);
        return LETRA_DUAL.matcher(normalizada).replaceAll("x");
    }

    public String nombreVariable(String identificador, String predeterminado) {
        return variables.getOrDefault(claveVariable(identificador), predeterminado);
    }

    public String nombreRestriccion(String expresion, String predeterminado) {
        return restricciones.getOrDefault(claveRestriccion(expresion), predeterminado);
    }

    public boolean tieneNombreVariable(String identificador) {
        return variables.containsKey(claveVariable(identificador));
    }

    public boolean tieneNombreRestriccion(String expresion) {
        return restricciones.containsKey(claveRestriccion(expresion));
    }

    public Map<String, String> variables() {
        return variables;
    }

    public Map<String, String> restricciones() {
        return restricciones;
    }

    /** Descarta únicamente identidades que ya no están en el modelo tras resolverlo con éxito. */
    public EtiquetasProblema conservarSolo(Collection<String> variablesActuales, Collection<String> restriccionesActuales) {
        Set<String> vars = new LinkedHashSet<>();
        if (variablesActuales != null) {
            for (String variable : variablesActuales) {
                vars.add(claveVariable(variable));
            }
        }
        Set<String> restr = new LinkedHashSet<>();
        if (restriccionesActuales != null) {
            for (String expresion : restriccionesActuales) {
                restr.add(claveRestriccion(expresion));
            }
        }
        Map<String, String> varsConservadas = new LinkedHashMap<>();
        variables.forEach((clave, valor) -> {
            if (vars.contains(clave)) {
                varsConservadas.put(clave, valor);
            }
        });
        Map<String, String> restrConservadas = new LinkedHashMap<>();
        restricciones.forEach((clave, valor) -> {
            if (restr.contains(clave)) {
                restrConservadas.put(clave, valor);
            }
        });
        return new EtiquetasProblema(varsConservadas, restrConservadas, filas, columnas);
    }

    /** Nombre de la fila i (desde 1) de un transporte o asignación, o el predeterminado. */
    public String nombreFila(int i, String predeterminado) {
        return filas.getOrDefault(i, predeterminado);
    }

    /** Nombre de la columna j (desde 1) de un transporte o asignación, o el predeterminado. */
    public String nombreColumna(int j, String predeterminado) {
        return columnas.getOrDefault(j, predeterminado);
    }

    public Map<Integer, String> filas() {
        return filas;
    }

    public Map<Integer, String> columnas() {
        return columnas;
    }

    /** true si hay algún nombre de fila o columna (transporte / asignación). */
    public boolean tieneFilasOColumnas() {
        return !filas.isEmpty() || !columnas.isEmpty();
    }

    /** Sustituye solo las identidades visibles del problema editado; conserva el resto de la caché. */
    public EtiquetasProblema actualizarParaModelo(EtiquetasProblema nuevas,
            Collection<String> variablesActuales, Collection<String> restriccionesActuales) {
        Map<String, String> vars = new LinkedHashMap<>(variables);
        Map<String, String> restr = new LinkedHashMap<>(restricciones);
        if (variablesActuales != null) {
            for (String variable : variablesActuales) {
                vars.remove(claveVariable(variable));
            }
        }
        if (restriccionesActuales != null) {
            for (String expresion : restriccionesActuales) {
                restr.remove(claveRestriccion(expresion));
            }
        }
        if (nuevas != null) {
            vars.putAll(nuevas.variables);
            restr.putAll(nuevas.restricciones);
        }
        boolean nuevasFilas = nuevas != null && nuevas.tieneFilasOColumnas();
        return crear(vars, restr, nuevasFilas ? nuevas.filas : filas, nuevasFilas ? nuevas.columnas : columnas);
    }

    public JSONObject aJson() {
        JSONObject json = new JSONObject()
                .put("version", 1)
                .put("variables", new JSONObject(variables))
                .put("restricciones", new JSONObject(restricciones));
        // campos opcionales (2.4.0): un history.json sin ellos se sigue leyendo igual
        if (!filas.isEmpty()) {
            json.put("filas", new JSONObject(conClaveTexto(filas)));
        }
        if (!columnas.isEmpty()) {
            json.put("columnas", new JSONObject(conClaveTexto(columnas)));
        }
        return json;
    }

    public static EtiquetasProblema desdeJson(JSONObject json) {
        if (json == null) {
            return vacias();
        }
        return crear(aMapa(json.optJSONObject("variables")), aMapa(json.optJSONObject("restricciones")),
                aMapaIndices(json.optJSONObject("filas")), aMapaIndices(json.optJSONObject("columnas")));
    }

    private static Map<Integer, String> aMapaIndices(JSONObject json) {
        Map<Integer, String> resultado = new java.util.TreeMap<>();
        for (Map.Entry<String, String> e : aMapa(json).entrySet()) {
            try {
                resultado.put(Integer.parseInt(e.getKey().trim()), e.getValue());
            } catch (NumberFormatException ignorada) {
                // clave que no es un número de fila/columna: se ignora
            }
        }
        return resultado;
    }

    private static Map<String, String> aMapa(JSONObject json) {
        Map<String, String> resultado = new LinkedHashMap<>();
        if (json == null) {
            return resultado;
        }
        for (String clave : json.keySet()) {
            Object valor = json.opt(clave);
            if (valor instanceof String) {
                resultado.put(clave, (String) valor);
            }
        }
        return resultado;
    }
}
