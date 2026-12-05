package com.mycompany.problema.programacion.lineal.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AutocompletadoTabTest {

    private static final String Z = "3x1+5x2+4x3";

    @Test
    void enZCadaTabSigueLaSecuencia() {
        assertEquals("x1", AutocompletadoTab.completar("", "", 'x', true));
        assertEquals("x1", AutocompletadoTab.completar("3", "", 'x', true));
        assertEquals("+", AutocompletadoTab.completar("3x1", "", 'x', true));
        assertEquals("x2", AutocompletadoTab.completar("3x1+5", "", 'x', true));
        assertEquals("2", AutocompletadoTab.completar("3x1+5x", "", 'x', true));
        assertEquals("x2", AutocompletadoTab.completar("3x1-2.5", "", 'x', true));
    }

    @Test
    void enLasRestriccionesSigueElOrdenDeZ() {
        assertEquals("x1", AutocompletadoTab.completar("2", Z, 'x', false));
        assertEquals("x2", AutocompletadoTab.completar("2x1+", Z, 'x', false));
        assertEquals("3", AutocompletadoTab.completar("2x1+x2+7x", Z, 'x', false));
        // se salta las que ya están en la línea
        assertEquals("x1", AutocompletadoTab.completar("x2+x3+", Z, 'x', false));
        // si ya están todas, la mayor más uno
        assertEquals("x4", AutocompletadoTab.completar("x1+x2+x3+", Z, 'x', false));
    }

    @Test
    void elOrdenDeZNoEsElNumerico() {
        String z = "x3+x1+x2";
        assertEquals("x3", AutocompletadoTab.completar("", z, 'x', false));
        assertEquals("x1", AutocompletadoTab.completar("x3+", z, 'x', false));
        assertEquals("x2", AutocompletadoTab.completar("x3+x1+", z, 'x', false));
    }

    @Test
    void transporteConXij() {
        String z = "5x11+8x12+6x13+7x21+4x22+9x23";
        assertEquals("x12", AutocompletadoTab.completar("x11+", z, 'x', false));
        assertEquals("x21", AutocompletadoTab.completar("x11+x12+x13+", z, 'x', false));
    }

    @Test
    void despuesDelSignoNoCompletaNada() {
        assertEquals("", AutocompletadoTab.completar("2x1+x2<=", Z, 'x', false));
        assertEquals("", AutocompletadoTab.completar("2x1+x2>=4", Z, 'x', false));
    }

    @Test
    void enElDualUsaY() {
        assertEquals("y1", AutocompletadoTab.completar("4", "4y1+12y2", 'y', false));
        assertEquals("+", AutocompletadoTab.completar("4y1", "4y1+12y2", 'y', false));
        assertEquals("2", AutocompletadoTab.completar("4y1+3y", "4y1+12y2", 'y', false));
    }
}
