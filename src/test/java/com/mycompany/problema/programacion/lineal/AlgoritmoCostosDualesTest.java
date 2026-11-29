package com.mycompany.problema.programacion.lineal;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    /**
     * n_000030: Vogel deja 4 celdas con envío para una base de 3 + 4 − 1 = 6 (degenerada) y MODI
     * hace entrar x24 con θ = 0. Antes la base se rehacía desde "envío > 0" en cada vuelta, x24 se
     * perdía y volvía a entrar hasta agotar las iteraciones. Óptimo (fuerza bruta): Z = 32.
     */
    @Test
    void baseDegeneradaConThetaCeroConverge() {
        AlgoritmoCostosDuales algoritmo = new AlgoritmoCostosDuales();
        try {
            algoritmo.resolver("3x11+7x12+6x13+4x14+2x21+4x22+3x23+2x24+4x31+3x32+8x33+5x34", new String[]{
                "x11+x12+x13+x14<=5", "x21+x22+x23+x24<=2", "x31+x32+x33+x34<=3",
                "x11+x21+x31=3", "x12+x22+x32=3", "x13+x23+x33=2", "x14+x24+x34=2"}, "Min");
            assertTrue(algoritmo.isConvergio());
            assertEquals(32, algoritmo.getZOptimo(), TOL);
        } finally {
            algoritmo.dispose();
        }
    }

    /** n_000031: un destino con demanda 0 dejaba a Vogel sin ruta. Todo va al destino 2: Z = 3·1 + 1·1 = 4. */
    @Test
    void demandaCeroNoDetieneAVogel() {
        AlgoritmoCostosDuales algoritmo = new AlgoritmoCostosDuales();
        try {
            algoritmo.resolver("9x11+1x12+2x21+1x22",
                    new String[]{"x11+x12=3", "x21+x22=1", "x11+x21=0", "x12+x22=4"}, "Min");
            assertTrue(algoritmo.isConvergio());
            assertEquals(4, algoritmo.getZOptimo(), TOL);
        } finally {
            algoritmo.dispose();
        }
    }
}
