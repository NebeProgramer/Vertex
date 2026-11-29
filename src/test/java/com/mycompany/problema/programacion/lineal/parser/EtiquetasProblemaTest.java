package com.mycompany.problema.programacion.lineal.parser;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EtiquetasProblemaTest {

    @Test
    void lasEtiquetasDeRestriccionesSiguenLaExpresionAlReordenarYNoLaFila() {
        EtiquetasProblema etiquetas = EtiquetasProblema.crear(
                Collections.emptyMap(),
                Map.of("2x1 <= 8", "Madera", "x1 + x2 <= 5", "Horas"));

        assertEquals("Horas", etiquetas.nombreRestriccion("x1+x2<=5", "R1"));
        assertEquals("Madera", etiquetas.nombreRestriccion("2x1<=8", "R2"));
        assertEquals("R1", etiquetas.nombreRestriccion("3x1<=8", "R1"));
    }

    @Test
    void igualdadesDuplicadasNoPuedenRecibirNombresDistintosPorLaMismaClave() {
        Map<String, String> restricciones = new LinkedHashMap<>();
        restricciones.put("x1 <= 4", "Madera");
        restricciones.put("x1<=4", "Horas");

        assertThrows(IllegalArgumentException.class,
                () -> EtiquetasProblema.crear(Collections.emptyMap(), restricciones));
    }

    @Test
    void admiteCambioDeModoDualSinPerderLaIdentidadDeLaRestriccion() {
        EtiquetasProblema etiquetas = EtiquetasProblema.crear(
                Collections.emptyMap(), Map.of("x1 <= 4", "Madera"));

        assertEquals("Madera", etiquetas.nombreRestriccion("y1 <= 4", "R1"));
    }

    @Test
    void losNombresSeValidanYSonUnicosPorCategoria() {
        assertThrows(IllegalArgumentException.class,
                () -> EtiquetasProblema.crear(
                        Map.of("x1", "Mesas", "x2", "mesas"),
                        Collections.emptyMap()));
        assertThrows(IllegalArgumentException.class,
                () -> EtiquetasProblema.crear(
                        Map.of("x1", "<b>Mesas</b>"),
                        Collections.emptyMap()));
    }

    @Test
    void conservaEtiquetasFueraDelModeloHastaQueSeConfirmaUnaResolucionExitosa() {
        EtiquetasProblema etiquetas = EtiquetasProblema.crear(
                Map.of("x1", "Mesas", "x2", "Sillas"),
                Map.of("x1 <= 4", "Madera", "x2 <= 7", "Horas"));

        EtiquetasProblema podadas = etiquetas.conservarSolo(
                Collections.singleton("x1"), Collections.singleton("x1 <= 4"));

        assertEquals("Sillas", etiquetas.nombreVariable("x2", ""));
        assertEquals("Horas", etiquetas.nombreRestriccion("x2 <= 7", ""));
        assertEquals("", podadas.nombreVariable("x2", ""));
        assertEquals("", podadas.nombreRestriccion("x2 <= 7", ""));
    }

    @Test
    void laIdentidadDeUnaRestriccionEsSuExpresionYNoLaPosicionDeFila() {
        EtiquetasProblema etiquetas = EtiquetasProblema.crear(
                Collections.emptyMap(), Map.of("x1 <= 4", "Madera"));

        assertEquals("Madera", etiquetas.nombreRestriccion("x1<=4", ""));
        assertEquals("Madera", etiquetas.nombreRestriccion("x1 <= 4", ""));
        assertEquals("", etiquetas.nombreRestriccion("x2 <= 7", ""));
    }

    @Test
    void jsonOpcionalEsRetrocompatibleYConservaLasEtiquetas() {
        EtiquetasProblema etiquetas = EtiquetasProblema.crear(
                Map.of("x1", "Mesas"), Map.of("x1 <= 4", "Madera"));

        assertEquals("Mesas", EtiquetasProblema.desdeJson(etiquetas.aJson()).nombreVariable("x1", ""));
        assertEquals("Madera", EtiquetasProblema.desdeJson(etiquetas.aJson()).nombreRestriccion("x1<=4", ""));
        assertTrue(EtiquetasProblema.desdeJson(new JSONObject()).variables().isEmpty());
        assertEquals(Arrays.asList("x1"), new java.util.ArrayList<>(etiquetas.variables().keySet()));
    }
}
