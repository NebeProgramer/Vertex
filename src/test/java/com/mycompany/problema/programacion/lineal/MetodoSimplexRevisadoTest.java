package com.mycompany.problema.programacion.lineal;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.mycompany.problema.programacion.lineal.algoritmos.AnalisisSensibilidad;
import org.junit.jupiter.api.Test;

class MetodoSimplexRevisadoTest {

    private static final double TOL = 1e-6;

    /** Con fases, la sensibilidad debe dar lo mismo que Big M para el mismo problema (ver MetodoBigMTest). */
    @Test
    void sensibilidadConMayorIgualCoincideConBigM() {
        String fo = "3x1 + 5x2";
        String[] r = {"x1 + x2 >= 2", "x1 <= 4", "2x2 <= 12", "3x1 + 2x2 <= 18"};
        MetodoSimplexRevisado revisado = new MetodoSimplexRevisado();
        MetodoBigM bigM = new MetodoBigM();
        try {
            revisado.resolver(fo, r.clone(), "Max");
            bigM.resolver(fo, r.clone(), "Max");
            AnalisisSensibilidad s = revisado.analisisSensibilidad();
            AnalisisSensibilidad esperado = bigM.analisisSensibilidad();
            assertNotNull(s);
            assertEquals(36, s.z, TOL);
            assertArrayEquals(esperado.valor, s.valor, TOL);
            assertArrayEquals(esperado.precioSombra, s.precioSombra, TOL);
            assertArrayEquals(esperado.holgura, s.holgura, TOL);
            assertArrayEquals(esperado.aumentoLadoDerecho, s.aumentoLadoDerecho, TOL);
            assertArrayEquals(esperado.disminucionLadoDerecho, s.disminucionLadoDerecho, TOL);
        } finally {
            revisado.dispose();
            bigM.dispose();
        }
    }

    /** Una restricción = no tiene forma <= equivalente: no se ofrece la sensibilidad. */
    @Test
    void sinSensibilidadConIgualdad() {
        MetodoSimplexRevisado revisado = new MetodoSimplexRevisado();
        try {
            revisado.resolver("2x1 + 3x2", new String[]{"x1 + x2 = 5", "x2 <= 3"}, "Max");
            assertNull(revisado.analisisSensibilidad());
        } finally {
            revisado.dispose();
        }
    }
}
