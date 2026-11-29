package com.mycompany.problema.programacion.lineal;

import com.mycompany.problema.programacion.lineal.algoritmos.Dualizador;
import com.mycompany.problema.programacion.lineal.parser.EtiquetasProblema;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class MapeoEtiquetasDualTest {

    @Test
    void transfiereEtiquetasEnDualidadDeIgualdadesYPermiteVolverADualizar() {
        String[] restricciones = {"x1 + x2 = 5", "x1 <= 4"};
        EtiquetasProblema etiquetas = EtiquetasProblema.crear(
                Map.of("x1", "Mesas", "x2", "Sillas"),
                Map.of("x1 + x2 = 5", "Producción total", "x1 <= 4", "Límite de mesas"));
        Dualizador.Resultado dual = Dualizador.dualizar(
                "3x1 + 2x2", restricciones, "Max", 'x', 'y');

        EtiquetasProblema etiquetasDual = MapeoEtiquetasDual.mapear(
                etiquetas, dual, restricciones, 'x', 'y');

        assertEquals("Precio sombra de Producción total y1",
                etiquetasDual.nombreVariable("y1", ""));
        assertEquals("Precio sombra de Producción total y2",
                etiquetasDual.nombreVariable("y2", ""));
        assertEquals("Precio sombra de Límite de mesas y3",
                etiquetasDual.nombreVariable("y3", ""));
        assertEquals("Mesas", etiquetasDual.nombreRestriccion(dual.getR()[0], ""));
        assertEquals("Sillas", etiquetasDual.nombreRestriccion(dual.getR()[1], ""));

        Dualizador.Resultado primal = Dualizador.dualizar(
                dual.getFO(), dual.getR(), dual.getTipo(), 'y', 'x');
        EtiquetasProblema etiquetasPrimalDerivadas = MapeoEtiquetasDual.mapear(
                etiquetasDual, primal, dual.getR(), 'y', 'x');

        assertFalse(etiquetasPrimalDerivadas.variables().isEmpty());
        assertFalse(etiquetasPrimalDerivadas.restricciones().isEmpty());
        etiquetasPrimalDerivadas.variables().values().forEach(nombre ->
                assertFalse(nombre.contains("(") || nombre.contains(")")));
    }
}
