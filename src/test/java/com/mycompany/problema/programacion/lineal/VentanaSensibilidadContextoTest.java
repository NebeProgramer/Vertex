package com.mycompany.problema.programacion.lineal;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mycompany.problema.programacion.lineal.algoritmos.AnalisisSensibilidad;
import com.mycompany.problema.programacion.lineal.algoritmos.SimplexRevisado;
import org.junit.jupiter.api.Test;

class VentanaSensibilidadContextoTest {

    @Test
    void serializaLosResultadosDeSensibilidadConSusEtiquetas() {
        double[] c = {3, 5};
        double[][] a = {{1, 0}, {0, 2}, {3, 2}};
        double[] b = {4, 12, 18};
        SimplexRevisado.Resultado resultado = SimplexRevisado.resolver(c, a, b, false);
        AnalisisSensibilidad sensibilidad = AnalisisSensibilidad.calcular(c, a, b, false, resultado.baseFinal);

        String contexto = VentanaSensibilidad.contextoParaIA(sensibilidad,
                new String[]{"x1", "x2"}, new String[]{"R1", "R2", "R3"});

        assertTrue(contexto.contains("Z óptimo: 36"));
        assertTrue(contexto.contains("- x1: 2, 0, 3"));
        assertTrue(contexto.contains("- R2: 0, 1.500, 12"), contexto);
        assertTrue(contexto.contains("- R3: 0, 1, 18"));
        assertTrue(contexto.contains("rango"));
    }
}
