/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.problema.programacion.lineal.algoritmos;

import com.mycompany.problema.programacion.lineal.parser.EtiquetasProblema;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Persiste el historial de cálculos (Z, restricciones, tipo y algoritmo(s)
 * usados) en history.json, en la carpeta de trabajo de la app.
 *
 * El array siempre queda ordenado con el elemento MÁS RECIENTE en la
 * posición 0 (índice 0 = arriba de la lista visual).
 *
 * "Mismo problema" = comparación simple y exacta: mismo tipo (Max/Min),
 * misma Z (trim) y las MISMAS restricciones en el MISMO orden (trim a
 * trim). Si el usuario reordena o cambia una restricción, se trata como
 * un problema distinto — decisión tomada a propósito para evitar casos
 * raros de "equivalencia" ambigua.
 *
 * @author andor
 */
public class Json_History {

    private static final Path HISTORY_PATH = obtenerRutaHistorial();

    /**
     * Carpeta de datos del usuario, fuera de donde se instalan los binarios,
     * para que reinstalar o reemplazar los archivos de Vertex no borre el
     * historial. En Windows es %APPDATA%\Vertex.
     */
    private static Path obtenerCarpetaDatos() {
        String os = System.getProperty("os.name").toLowerCase();
        String home = System.getProperty("user.home");

        if (os.contains("win")) {
            String appData = System.getenv("APPDATA");
            return Paths.get(appData != null ? appData : home, "Vertex");
        } else if (os.contains("mac")) {
            return Paths.get(home, "Library", "Application Support", "Vertex");
        } else {
            return Paths.get(home, ".config", "Vertex");
        }
    }

    private static Path obtenerRutaHistorial() {
        Path carpetaDatos = obtenerCarpetaDatos();
        try {
            Files.createDirectories(carpetaDatos);
        } catch (IOException e) {
            e.printStackTrace();
        }

        Path rutaNueva = carpetaDatos.resolve("history.json");

        // Migración de una sola vez: si venías de una versión anterior que
        // guardaba history.json junto al jar (carpeta de trabajo), y todavía
        // no hay nada en la carpeta nueva, se copia para no perder ese
        // historial previo.
        Path rutaVieja = Paths.get("history.json");
        try {
            if (!Files.exists(rutaNueva) && Files.exists(rutaVieja)) {
                Files.copy(rutaVieja, rutaNueva, StandardCopyOption.COPY_ATTRIBUTES);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return rutaNueva;
    }

    public static String generarIdHex(int longitud) {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder();

        while (sb.length() < longitud) {
            // Genera un número entero aleatorio y lo pasa a hexadecimal
            sb.append(Integer.toHexString(random.nextInt()));
        }

        // Recorta la cadena exactamente a la longitud deseada
        return sb.substring(0, longitud);
    }

    // ---------------------------------------------------------------
    // Lectura / escritura de history.json
    // ---------------------------------------------------------------

    private JSONArray leerArray() {
        try {
            if (!Files.exists(HISTORY_PATH)) {
                return new JSONArray();
            }
            String content = new String(Files.readAllBytes(HISTORY_PATH), StandardCharsets.UTF_8).trim();
            if (content.isEmpty()) {
                return new JSONArray();
            }
            if (content.startsWith("[")) {
                return new JSONArray(content);
            }
            // admitir archivo NDJSON viejo: cada línea es un JSONObject
            JSONArray arr = new JSONArray();
            for (String line : content.split("\\R")) {
                if (!line.trim().isEmpty()) {
                    arr.put(new JSONObject(line));
                }
            }
            return arr;
        } catch (IOException e) {
            e.printStackTrace();
            return new JSONArray();
        }
    }

    private void escribirArray(JSONArray arr) {
        try {
            Path carpeta = HISTORY_PATH.toAbsolutePath().getParent();
            // Escritura atómica: escribir a temp y mover, para no dejar el
            // archivo a medias si la app se cierra en mitad de la escritura.
            Path tmp = Files.createTempFile(carpeta, "history", ".json");
            try (BufferedWriter w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                w.write(arr.toString(2));
            }
            Files.move(tmp, HISTORY_PATH, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static JSONObject construirObjeto(String id, String z, String[] R, String tipo, String[] metodos,
            String modo, EtiquetasProblema etiquetas) {
        JSONObject obj = new JSONObject();
        obj.put("id", id);
        obj.put("z", z);
        obj.put("Tipo", tipo);
        if (MODO_DUAL.equals(modo)) {
            obj.put("Modo", MODO_DUAL); // ausente = primal: el history.json de antes sigue sirviendo
        }
        obj.put("R", R != null ? Arrays.asList(R) : new ArrayList<>());
        obj.put("Metodos", metodos != null ? Arrays.asList(metodos) : new ArrayList<>());
        if (etiquetas != null) {
            obj.put("Etiquetas", etiquetas.aJson());
        }
        return obj;
    }

    // ---------------------------------------------------------------
    // Comparación de "mismo problema"
    // ---------------------------------------------------------------

    private static boolean mismoProblema(JSONObject obj, String z, String[] R, String tipo, String modo) {
        if (!obj.optString("Modo", MODO_PRIMAL).equals(modo)) {
            return false;
        }
        if (!obj.optString("Tipo", "").equals(tipo)) {
            return false;
        }
        if (!obj.optString("z", "").trim().equals(z == null ? "" : z.trim())) {
            return false;
        }
        JSONArray rGuardado = obj.optJSONArray("R");
        int nGuardado = rGuardado != null ? rGuardado.length() : 0;
        int nNuevo = R != null ? R.length : 0;
        if (nGuardado != nNuevo) {
            return false;
        }
        for (int i = 0; i < nNuevo; i++) {
            String guardado = rGuardado.optString(i, "").trim();
            String nuevo = R[i] == null ? "" : R[i].trim();
            if (!guardado.equals(nuevo)) {
                return false;
            }
        }
        return true;
    }

    private static boolean mismosMetodos(JSONObject obj, String[] metodos) {
        JSONArray guardados = obj.optJSONArray("Metodos");
        int nGuardado = guardados != null ? guardados.length() : 0;
        int nNuevo = metodos != null ? metodos.length : 0;
        if (nGuardado != nNuevo) {
            return false;
        }
        for (int i = 0; i < nNuevo; i++) {
            if (!guardados.optString(i, "").equals(metodos[i])) {
                return false;
            }
        }
        return true;
    }

    // ---------------------------------------------------------------
    // API principal: se llama cada vez que el usuario presiona "Calcular"
    // ---------------------------------------------------------------

    /** Valor del campo "Modo": problema primal (variables x). Es el que se asume si falta. */
    public static final String MODO_PRIMAL = "P";
    /** Valor del campo "Modo": problema dual (variables y). */
    public static final String MODO_DUAL = "D";

    /** Igual que {@link #guardarCalculo(String, String[], String, String[], String)}, para un problema primal. */
    public String guardarCalculo(String z, String[] R, String tipo, String[] metodos) {
        return guardarCalculo(z, R, tipo, metodos, MODO_PRIMAL);
    }

    /**
     * Guarda el cálculo en el historial, o actualiza uno existente si el
     * problema (Z + restricciones + tipo + modo P/D) ya estaba guardado:
     *  - Si ya existe un elemento con el MISMO problema: se mueve a la
     *    posición 0 (más reciente) y, si la lista de métodos cambió, se
     *    reemplaza por la nueva.
     *  - Si no existe: se agrega un elemento nuevo en la posición 0.
     *
     * @param modo {@link #MODO_PRIMAL} o {@link #MODO_DUAL}
     * @return el id del elemento guardado/actualizado.
     */
    public String guardarCalculo(String z, String[] R, String tipo, String[] metodos, String modo) {
        return guardarCalculo(z, R, tipo, metodos, modo, null);
    }

    /** Guarda además las etiquetas opcionales sin cambiar la identidad del problema. */
    public String guardarCalculo(String z, String[] R, String tipo, String[] metodos, String modo,
            EtiquetasProblema etiquetas) {
        return guardarCalculo(z, R, tipo, metodos, modo, etiquetas, null);
    }

    /**
     * Guarda además el enunciado en palabras (2.4.0), cuando el problema vino de Texto libre. Es un
     * campo opcional ("Enunciado"): un history.json sin él se sigue leyendo igual, y no cambia la
     * identidad del problema (el mismo modelo con otro enunciado es el mismo cálculo).
     */
    public String guardarCalculo(String z, String[] R, String tipo, String[] metodos, String modo,
            EtiquetasProblema etiquetas, String enunciado) {
        String id = guardarSinEnunciado(z, R, tipo, metodos, modo, etiquetas);
        if (enunciado != null && !enunciado.isBlank()) {
            JSONArray arr = leerArray();
            for (int i = 0; i < arr.length(); i++) {
                if (id.equals(arr.getJSONObject(i).optString("id"))) {
                    arr.getJSONObject(i).put("Enunciado", enunciado.trim());
                    escribirArray(arr);
                    break;
                }
            }
        }
        return id;
    }

    private String guardarSinEnunciado(String z, String[] R, String tipo, String[] metodos, String modo,
            EtiquetasProblema etiquetas) {
        JSONArray arr = leerArray();

        int indiceExistente = -1;
        for (int i = 0; i < arr.length(); i++) {
            if (mismoProblema(arr.getJSONObject(i), z, R, tipo, modo)) {
                indiceExistente = i;
                break;
            }
        }

        String id;
        if (indiceExistente >= 0) {
            JSONObject existente = arr.getJSONObject(indiceExistente);
            id = existente.getString("id");
            if (!mismosMetodos(existente, metodos)) {
                existente.put("Metodos", metodos != null ? Arrays.asList(metodos) : new ArrayList<>());
            }
            if (etiquetas != null) {
                existente.put("Etiquetas", etiquetas.aJson());
            }
            // sacarlo de su posición actual y ponerlo de primero
            arr.remove(indiceExistente);
            JSONArray nuevo = new JSONArray();
            nuevo.put(existente);
            for (int i = 0; i < arr.length(); i++) {
                nuevo.put(arr.get(i));
            }
            arr = nuevo;
        } else {
            id = generarIdHex(15);
            JSONObject nuevoObj = construirObjeto(id, z, R, tipo, metodos, modo, etiquetas);
            JSONArray nuevo = new JSONArray();
            nuevo.put(nuevoObj);
            for (int i = 0; i < arr.length(); i++) {
                nuevo.put(arr.get(i));
            }
            arr = nuevo;
        }

        escribirArray(arr);
        return id;
    }

    // ---------------------------------------------------------------
    // Consulta / edición manual / borrado
    // ---------------------------------------------------------------

    /** Todos los elementos, más reciente primero (mismo orden en que se guardan). */
    public List<JSONObject> listarElementos() {
        JSONArray arr = leerArray();
        List<JSONObject> lista = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            lista.add(arr.getJSONObject(i));
        }
        return lista;
    }

    public JSONObject obtenerElemento(String id) {
        JSONArray arr = leerArray();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.getJSONObject(i);
            if (obj.getString("id").equals(id)) {
                return obj;
            }
        }
        return null;
    }

    public void editElement(String id, String z, String[] R, String Tipo, String[] Metodos) {
        JSONArray arr = leerArray();
        boolean found = false;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.getJSONObject(i);
            if (obj.getString("id").equals(id)) {
                obj.put("z", z);
                obj.put("Tipo", Tipo);
                obj.put("R", R != null ? Arrays.asList(R) : new ArrayList<>());
                obj.put("Metodos", Metodos != null ? Arrays.asList(Metodos) : new ArrayList<>());
                found = true;
                break;
            }
        }
        if (!found) {
            System.out.println("Elemento con id " + id + " no encontrado.");
            return;
        }
        escribirArray(arr);
    }

    public void deleteElement(String id) {
        JSONArray arr = leerArray();
        JSONArray nuevo = new JSONArray();
        boolean found = false;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.getJSONObject(i);
            if (obj.getString("id").equals(id)) {
                found = true; // no se copia al nuevo array -> queda eliminado
                continue;
            }
            nuevo.put(obj);
        }
        if (!found) {
            System.out.println("Elemento con id " + id + " no encontrado.");
            return;
        }
        escribirArray(nuevo);
    }
}
