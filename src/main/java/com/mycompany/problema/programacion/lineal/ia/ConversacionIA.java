package com.mycompany.problema.programacion.lineal.ia;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import org.json.JSONObject;

/**
 * Una conversación en texto libre con la IA (2.4.0), con su propio prompt de
 * sistema y el historial de lo dicho. La usan "Explicar (IA)" en las ventanas
 * de métodos (prompt-explicar.txt) y el modo tutor de Texto libre
 * (prompt-tutor.txt). El historial vive solo en memoria: no se guarda.
 */
public final class ConversacionIA {

    /** Prompt de "Explicar (IA)": explica en palabras el paso o el resultado que se está viendo. */
    public static final String EXPLICAR = "prompt-explicar.txt";
    /** Prompt del modo tutor: guía con preguntas, sin dar el modelo. */
    public static final String TUTOR = "prompt-tutor.txt";

    /** Cuántos mensajes (sin contar el del sistema) se conservan: una conversación larga no cabe en el contexto. */
    private static final int MAX_MENSAJES = 16;

    private final MotorIA motor;
    private final JSONObject sistema;
    private final List<JSONObject> historial = new ArrayList<>();

    public ConversacionIA(MotorIA motor, String recursoPrompt) {
        this.motor = motor;
        this.sistema = mensaje("system", cargar(recursoPrompt));
    }

    /**
     * Envía un mensaje del usuario y devuelve la respuesta completa. Con
     * {@code parcial} distinto de null la respuesta llega por trozos
     * (streaming) mientras se escribe.
     */
    public String preguntar(String texto, Consumer<String> parcial) throws IOException, InterruptedException {
        historial.add(mensaje("user", texto));
        List<JSONObject> mensajes = new ArrayList<>();
        mensajes.add(sistema);
        int desde = Math.max(0, historial.size() - MAX_MENSAJES);
        mensajes.addAll(historial.subList(desde, historial.size()));
        String respuesta = parcial != null ? motor.chatStream(mensajes, null, parcial) : motor.chat(mensajes, null);
        historial.add(mensaje("assistant", respuesta));
        return respuesta;
    }

    /**
     * Agrega al historial un mensaje que la IA debe tener en cuenta sin
     * responderlo (por ejemplo, el modelo de referencia del tutor).
     */
    public void agregarContexto(String texto) {
        historial.add(mensaje("user", texto));
        historial.add(mensaje("assistant", "Entendido."));
    }

    /** Lo conversado hasta ahora (sin el prompt de sistema), para mostrarlo o probarlo. */
    public List<JSONObject> historial() {
        return Collections.unmodifiableList(historial);
    }

    private static JSONObject mensaje(String rol, String contenido) {
        return new JSONObject().put("role", rol).put("content", contenido);
    }

    private static String cargar(String recurso) {
        try (InputStream in = ConversacionIA.class.getResourceAsStream("/ia/" + recurso)) {
            if (in == null) {
                throw new IllegalStateException("No se encontró el recurso /ia/" + recurso);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo leer /ia/" + recurso, ex);
        }
    }
}
