package com.mycompany.problema.programacion.lineal.ia;

import java.io.IOException;
import java.util.List;

import org.json.JSONObject;

/**
 * Motor de lenguaje que convierte un enunciado en el modelo de Vertex.
 * Separado de {@link ClienteOllama} para poder probar
 * {@link AnalizadorProblema} con un motor falso y, más adelante, enchufar
 * otros proveedores (LM Studio, llama.cpp server...).
 */
public interface MotorIA {

    /**
     * Envía una conversación (mensajes {"role", "content"}) y devuelve el
     * texto de la respuesta, que debe respetar {@code esquemaJson} (JSON
     * schema como texto: el orden de las propiedades importa, porque el
     * modelo las genera en ese orden, y JSONObject no lo conserva).
     */
    String chat(List<JSONObject> mensajes, String esquemaJson) throws IOException, InterruptedException;

    /**
     * Igual que {@link #chat}, pero va entregando la respuesta a medida que el
     * modelo la escribe (streaming, 2.4.0): {@code parcial} recibe cada trozo
     * nuevo. Con {@code esquemaJson} null la respuesta es texto libre (para
     * explicar resultados o el modo tutor). Por defecto, sin streaming: espera
     * la respuesta completa y la entrega de una vez.
     */
    default String chatStream(List<JSONObject> mensajes, String esquemaJson,
            java.util.function.Consumer<String> parcial) throws IOException, InterruptedException {
        String respuesta = chat(mensajes, esquemaJson);
        if (parcial != null) {
            parcial.accept(respuesta);
        }
        return respuesta;
    }
}
