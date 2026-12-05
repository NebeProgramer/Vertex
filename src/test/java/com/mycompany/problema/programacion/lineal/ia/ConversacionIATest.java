package com.mycompany.problema.programacion.lineal.ia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;

class ConversacionIATest {

    @Test
    void elStreamingDeOllamaSeArmaPorTrozos() throws Exception {
        String ndjson = "{\"message\":{\"role\":\"assistant\",\"content\":\"Entra \"},\"done\":false}\n"
                + "\n"
                + "{\"message\":{\"role\":\"assistant\",\"content\":\"x2 porque \"},\"done\":false}\n"
                + "{\"message\":{\"role\":\"assistant\",\"content\":\"su Pj es el mayor.\"},\"done\":false}\n"
                + "{\"message\":{\"role\":\"assistant\",\"content\":\"\"},\"done\":true}\n";
        List<String> trozos = new ArrayList<>();
        String completo = ClienteOllama.leerFragmentos(new BufferedReader(new StringReader(ndjson)), trozos::add);
        assertEquals("Entra x2 porque su Pj es el mayor.", completo);
        assertEquals(3, trozos.size());
    }

    @Test
    void unErrorDeOllamaEnElStreamingSeAvisa() {
        String ndjson = "{\"error\":\"model not found\"}\n";
        Exception ex = org.junit.jupiter.api.Assertions.assertThrows(java.io.IOException.class,
                () -> ClienteOllama.leerFragmentos(new BufferedReader(new StringReader(ndjson)), null));
        assertTrue(ex.getMessage().contains("model not found"));
    }

    @Test
    void laConversacionGuardaElHistorialYUsaElPromptDelTutor() throws Exception {
        List<List<JSONObject>> recibidos = new ArrayList<>();
        MotorIA falso = (mensajes, esquema) -> {
            recibidos.add(new ArrayList<>(mensajes));
            assertEquals(null, esquema, "la conversación es texto libre, sin esquema JSON");
            return "¿Qué decide el problema?";
        };
        ConversacionIA tutor = new ConversacionIA(falso, ConversacionIA.TUTOR);
        List<String> trozos = new ArrayList<>();
        assertEquals("¿Qué decide el problema?", tutor.preguntar("Enunciado: ...", trozos::add));
        assertEquals(List.of("¿Qué decide el problema?"), trozos); // sin streaming real: llega de una vez
        tutor.preguntar("Cuántas mesas y sillas hacer", null);

        List<JSONObject> segunda = recibidos.get(1);
        assertEquals("system", segunda.get(0).getString("role"));
        assertTrue(segunda.get(0).getString("content").contains("tutor de Vertex"));
        assertEquals(3, segunda.size() - 1, "lo dicho antes viaja con cada pregunta (pregunta, respuesta y la nueva)");
        assertEquals(4, tutor.historial().size());
    }

    @Test
    void elPromptDeExplicarExiste() throws Exception {
        MotorIA falso = (mensajes, esquema) -> mensajes.get(0).getString("content");
        String sistema = new ConversacionIA(falso, ConversacionIA.EXPLICAR).preguntar("Explícame este paso.", null);
        assertTrue(sistema.contains("Usa SOLO los números"));
    }
}
