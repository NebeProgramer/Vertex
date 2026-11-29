package com.mycompany.problema.programacion.lineal;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.mycompany.problema.programacion.lineal.algoritmos.AnalisisSensibilidad;
import org.junit.jupiter.api.Test;

class MetodoBigMTest {

    private static final double TOL = 1e-6;

    /**
     * n_000027: Wyndor con una >= de más. La base final queda en orden x2, s2, s1, x1, así que
     * la s básica de una fila no es la de esa restricción; antes daba Z = −18 y x = (14, −12).
     * Con x1 + x2 >= 2 inactiva, todo debe coincidir con Wyndor: Z = 36, x = (2, 6),
     * precios sombra (0, 0, 1.5, 1).
     */
    @Test
    void sensibilidadConBaseDesordenada() {
        MetodoBigM bigM = new MetodoBigM();
        try {
            bigM.resolver("3x1 + 5x2", new String[]{"x1 + x2 >= 2", "x1 <= 4", "2x2 <= 12", "3x1 + 2x2 <= 18"}, "Max");
            AnalisisSensibilidad s = bigM.analisisSensibilidad();
            assertNotNull(s);
            assertEquals(36, s.z, TOL);
            assertArrayEquals(new double[]{2, 6}, s.valor, TOL);
            assertArrayEquals(new double[]{0, 0, 1.5, 1}, s.precioSombra, TOL);
            assertArrayEquals(new double[]{6, 2, 0, 0}, s.holgura, TOL); // exceso 6 en la >=, sobran 2 en x1 <= 4
            assertArrayEquals(new double[]{2, 4, 12, 18}, s.ladoDerecho, TOL);
        } finally {
            bigM.dispose();
        }
    }
}
