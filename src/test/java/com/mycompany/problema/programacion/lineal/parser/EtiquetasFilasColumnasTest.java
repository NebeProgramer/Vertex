package com.mycompany.problema.programacion.lineal.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;

/** Nombres de filas y columnas de transporte y asignación (2.4.0). */
class EtiquetasFilasColumnasTest {

    @Test
    void seGuardanYSeLeenDelHistorial() {
        EtiquetasProblema e = EtiquetasProblema.vacias()
                .conFilasYColumnas(Map.of(1, "Planta Medellín", 2, "Planta Cali"), Map.of(2, "Bogotá"));
        JSONObject json = e.aJson();
        EtiquetasProblema leida = EtiquetasProblema.desdeJson(new JSONObject(json.toString()));
        assertEquals("Planta Cali", leida.nombreFila(2, "Origen 2"));
        assertEquals("Destino 1", leida.nombreColumna(1, "Destino 1"));
        assertEquals("Bogotá", leida.nombreColumna(2, "Destino 2"));
        assertTrue(leida.tieneFilasOColumnas());
    }

    @Test
    void unHistorialViejoSinFilasSigueSirviendo() {
        JSONObject viejo = new JSONObject("{\"version\":1,\"variables\":{\"x1\":\"Mesas\"},\"restricciones\":{}}");
        EtiquetasProblema e = EtiquetasProblema.desdeJson(viejo);
        assertFalse(e.tieneFilasOColumnas());
        assertEquals("Mesas", e.nombreVariable("x1", "x1"));
        assertFalse(e.aJson().has("filas"), "sin nombres de filas no se agrega el campo");
    }

    @Test
    void losNombresDeFilaSeValidanYNoSeRepiten() {
        assertThrows(IllegalArgumentException.class,
                () -> EtiquetasProblema.vacias().conFilasYColumnas(Map.of(1, "A", 2, "a"), Map.of()));
        assertThrows(IllegalArgumentException.class,
                () -> EtiquetasProblema.vacias().conFilasYColumnas(Map.of(1, "<script>"), Map.of()));
    }

    @Test
    void personalizarLaPLGeneralNoBorraLasFilas() {
        EtiquetasProblema e = EtiquetasProblema.vacias().conFilasYColumnas(Map.of(1, "Norte"), Map.of(1, "Sur"));
        EtiquetasProblema nuevas = EtiquetasProblema.crear(Map.of("x1", "Mesas"), Map.of());
        EtiquetasProblema r = e.actualizarParaModelo(nuevas, java.util.List.of("x1"), java.util.List.of());
        assertEquals("Norte", r.nombreFila(1, ""));
        assertEquals("Mesas", r.nombreVariable("x1", ""));
    }
}
