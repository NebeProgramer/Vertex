package com.mycompany.problema.programacion.lineal;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class AlgoritmoCostosDualesTest {
    private static final double TOL = 1e-6;

    @Test
    void vogelFinalizaCuandoOfertaYDemandaSeAgotanAlMismoTiempo() {
        AlgoritmoCostosDuales algoritmo = new AlgoritmoCostosDuales();

        double[][] asignacion = algoritmo.precalculo(
                new double[][]{{3.0}},
                new double[]{5.0},
                new double[]{5.0});

        assertEquals(5.0, asignacion[0][0], TOL);
    }

    @Test
    void calculaPotencialesEnBasesDesconectadas() {
        double[][] costos = {
            {3.0, 2.0, 7.0},
            {7.0, 5.0, 2.0},
            {2.0, 2.0, 4.0}
        };
        List<int[]> basicas = new ArrayList<>();
        basicas.add(new int[]{0, 0});
        basicas.add(new int[]{2, 2});

        AlgoritmoCostosDuales algoritmo = new AlgoritmoCostosDuales();
        Double[] u = new Double[3];
        Double[] v = new Double[3];
        algoritmo.calcularUV(basicas, costos, u, v);

        assertEquals(0.0, u[0], TOL);
        assertEquals(3.0, v[0], TOL);
        assertEquals(0.0, u[2], TOL);
        assertEquals(4.0, v[2], TOL);
    }

    @Test
    void encuentraCicloBasicoConAlternanciaCorrecta() {
        AlgoritmoCostosDuales algoritmo = new AlgoritmoCostosDuales();
        List<int[]> basicas = new ArrayList<>();
        basicas.add(new int[]{0, 0});
        basicas.add(new int[]{1, 0});
        basicas.add(new int[]{1, 1});

        List<int[]> ciclo = algoritmo.encontrarCiclo(basicas, 0, 1, 2, 2);

        assertNotNull(ciclo);
        assertEquals(4, ciclo.size());
        assertEquals(0, ciclo.get(0)[0]);
        assertEquals(1, ciclo.get(0)[1]);
        assertEquals(1, ciclo.get(2)[0]);
        assertEquals(0, ciclo.get(2)[1]);
    }

    @Test
    void noEncuentraCicloCuandoLaEntranteQuedariaDesconectada() {
        AlgoritmoCostosDuales algoritmo = new AlgoritmoCostosDuales();
        List<int[]> basicas = new ArrayList<>();
        basicas.add(new int[]{0, 0});
        basicas.add(new int[]{1, 1});

        assertNull(algoritmo.encontrarCiclo(basicas, 0, 1, 2, 2));
    }
}
