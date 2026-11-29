package com.mycompany.problema.programacion.lineal;

import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PrincipalPagePersonalizacionTest {

    @Test
    void soloPermitePersonalizarConFuncionObjetivoYRestriccionesCompletas() {
        assertTrue(PrincipalPage.funcionObjetivoCompleta("3x1 + 2x2"));
        assertFalse(PrincipalPage.funcionObjetivoCompleta("3x1 +"));

        assertTrue(PrincipalPage.restriccionesCompletas(
                Arrays.asList("x1 + x2 <= 5", "2x1 >= 1")));
        assertFalse(PrincipalPage.restriccionesCompletas(
                Collections.singletonList("111111111")));
        assertFalse(PrincipalPage.restriccionesCompletas(
                Collections.singletonList("x1 <= ")));
        assertFalse(PrincipalPage.restriccionesCompletas(Collections.emptyList()));
    }
}
