package com.mycompany.problema.programacion.lineal;

import com.mycompany.problema.programacion.lineal.parser.EtiquetasProblema;
import com.mycompany.problema.programacion.lineal.parser.MapeoVariables;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PresentacionProblemaTest {

    @Test
    void componeEtiquetasConElMapeoTecnicoYConservaAuxiliaresYRestricciones() {
        EtiquetasProblema etiquetas = EtiquetasProblema.crear(
                Map.of("x10", "Mesas"),
                Map.of("2x10 <= 8", "Madera"));
        MapeoVariables mapeo = MapeoVariables.compactar("3x10", new String[]{"2x10 <= 8"})
                .getMapeo();
        PresentacionProblema presentacion = new PresentacionProblema(
                etiquetas, mapeo, new String[]{"2x10 <= 8"});

        assertEquals("Mesas", presentacion.nombreVariable(mapeo.nombreDe(1)));
        assertEquals("s1 · Sobrante", presentacion.nombreAuxiliar("s", 1, 0));
        assertEquals("Madera", presentacion.nombreRestriccion(0));
        assertEquals("x10", presentacion.tooltipsVariables().get("Mesas"));
        assertEquals("Holgura de «Madera»",
                presentacion.tooltipsTablero().get("s1 · Sobrante"));
    }

    @Test
    void nombraYExplicaAuxiliaresDeAcuerdoConElSentidoDeLaRestriccion() {
        EtiquetasProblema etiquetas = EtiquetasProblema.crear(
                Map.of(),
                Map.of("x1 <= 8", "Disponibilidad", "x1 >= 3", "Producción mínima",
                        "x1 = 5", "Balance"));
        PresentacionProblema presentacion = new PresentacionProblema(
                etiquetas, MapeoVariables.identidad(),
                new String[]{"x1 <= 8", "x1 >= 3", "x1 = 5"});

        assertEquals("s1 · Sobrante", presentacion.nombreAuxiliar("s", 1, 0));
        assertEquals("s2 · Exceso", presentacion.nombreAuxiliar("s", 2, 1));
        assertEquals("A2 · Artificial", presentacion.nombreAuxiliar("A", 2, 1));
        assertEquals("A3 · Artificial", presentacion.nombreAuxiliar("A", 3, 2));
        assertEquals("Exceso de «Producción mínima»",
                presentacion.tooltipsTablero().get("s2 · Exceso"));
        assertEquals("Variable artificial asociada a «Balance»",
                presentacion.tooltipsTablero().get("A3 · Artificial"));
    }

    @Test
    void mantieneElNombreTecnicoCuandoNoHayPersonalizacion() {
        PresentacionProblema presentacion = new PresentacionProblema(
                EtiquetasProblema.vacias(), MapeoVariables.identidad(), new String[]{"x1 <= 4"});

        assertEquals("x1", presentacion.nombreVariable(1));
        assertEquals("s1 · Sobrante", presentacion.nombreAuxiliar("s", 1, 0));
        assertEquals("R1", presentacion.nombreRestriccion(0));
    }

    /**
     * n_000034: instalarTooltips reemplazaba el renderer de la tabla y el Numérico perdía su
     * colorimetría (óptima, factible, no factible). Ahora lo envuelve: colores y tooltip a la vez.
     */
    @Test
    void losTooltipsConservanLosColoresDeLaTabla() {
        java.awt.Color verde = new java.awt.Color(40, 150, 70);
        javax.swing.JTable tabla = new javax.swing.JTable(new Object[][]{{"Mesas", "5"}}, new Object[]{"Variable", "Valor"});
        tabla.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable t, Object v, boolean s,
                    boolean f, int fila, int col) {
                java.awt.Component c = super.getTableCellRendererComponent(t, v, s, f, fila, col);
                c.setBackground(verde);
                return c;
            }
        });
        PresentacionProblema presentacion = new PresentacionProblema(
                EtiquetasProblema.crear(Map.of("x1", "Mesas"), Map.of()), MapeoVariables.identidad(),
                new String[]{"x1 <= 5"});
        presentacion.instalarTooltips(tabla);
        presentacion.instalarTooltips(tabla); // dos veces: no apila envoltorios ni rompe nada

        javax.swing.JComponent celda = (javax.swing.JComponent) tabla.prepareRenderer(tabla.getCellRenderer(0, 0), 0, 0);
        assertEquals(verde, celda.getBackground());
        assertEquals("Identificador interno: x1", celda.getToolTipText());
    }
}
