package com.mycompany.problema.programacion.lineal.parser;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

class ValidadorLineaTest {

    private static final Set<Integer> Z = Set.of(1, 2);

    @Test
    void lineasCorrectasNoTienenError() {
        assertNull(ValidadorLinea.errorFuncionObjetivo("3x1+5x2", 'x'));
        assertNull(ValidadorLinea.errorFuncionObjetivo("", 'x'));
        assertNull(ValidadorLinea.errorRestriccion("x1+2x2<=8", 'x', Z));
        assertNull(ValidadorLinea.errorRestriccion("  ", 'x', Z));
        assertNull(ValidadorLinea.errorRestriccion("-x1 + 2.5x2 >= -4", 'x', Z));
        assertNull(ValidadorLinea.errorRestriccion("4y1+y2>=3", 'y', Set.of(1, 2)));
    }

    @Test
    void erroresDeLaRestriccion() {
        assertTrue(ValidadorLinea.errorRestriccion("x1+2x2", 'x', Z).contains("Falta el signo"));
        assertTrue(ValidadorLinea.errorRestriccion("x1<=x2<=4", 'x', Z).contains("más de un signo"));
        assertTrue(ValidadorLinea.errorRestriccion("x1+2x2<=", 'x', Z).contains("lado derecho"));
        assertTrue(ValidadorLinea.errorRestriccion("x1+2x2<=x1", 'x', Z).contains("un solo número"));
        assertTrue(ValidadorLinea.errorRestriccion("x1++x2<=4", 'x', Z).contains("signo repetido"));
        assertTrue(ValidadorLinea.errorRestriccion("x1+x3<=4", 'x', Z).startsWith("x3 no está"));
    }

    @Test
    void sinZLegibleNoExigeQueLasVariablesEstenEnZ() {
        assertNull(ValidadorLinea.errorRestriccion("x1+x3<=4", 'x', null));
    }

    @Test
    void laOtraLetraSeAvisa() {
        assertTrue(ValidadorLinea.errorRestriccion("y1+y2<=4", 'x', Z).contains("con x"));
        assertTrue(ValidadorLinea.errorFuncionObjetivo("3x1+2x2", 'y').contains("con y"));
    }

    @Test
    void zSinSignos() {
        assertNotNull(ValidadorLinea.errorFuncionObjetivo("3x1+5x2<=4", 'x'));
        assertTrue(ValidadorLinea.errorRestriccion("y1+y3<=4", 'y', Set.of(1, 2)).startsWith("y3 no está"));
    }
}
