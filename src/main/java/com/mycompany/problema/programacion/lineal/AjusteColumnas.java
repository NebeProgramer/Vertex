package com.mycompany.problema.programacion.lineal;

import java.awt.Component;
import java.awt.Container;
import javax.swing.JTable;
import javax.swing.JViewport;
import javax.swing.table.TableColumn;

/**
 * Ancho de las columnas de una tabla según su contenido, para que ningún
 * encabezado ni celda quede cortado ("A1 · Arti…"). Hace falta sobre todo
 * con los nombres personalizados, que pueden tener hasta 64 caracteres.
 *
 * <ul>
 *   <li>Cada columna mide lo que su encabezado o su celda más ancha, más un
 *       margen, y no puede achicarse por debajo de eso.</li>
 *   <li>Si la tabla está en un JScrollPane y entra en lo visible, las
 *       columnas se estiran para llenarlo; si no entra, aparece el scroll
 *       horizontal en vez de apretarlas. Se recalcula al cambiar el tamaño
 *       de la ventana.</li>
 *   <li>Si la tabla no está en un JScrollPane (el tablero del Simplex
 *       Revisado va dentro de un panel con su propio scroll), las columnas se
 *       estiran si sobra espacio y el panel crece con la tabla si no.</li>
 * </ul>
 */
final class AjusteColumnas {

    /** Espacio a los lados del texto de cada celda. */
    private static final int MARGEN = 18;
    /**
     * Filas que se miden. Alcanzan para tablas de tableros; el Numérico puede
     * tener miles de combinaciones, todas con números del mismo estilo.
     */
    private static final int FILAS_MEDIDAS = 300;
    private static final String ANCHO_NATURAL = "vertex.anchoNatural";
    private static final String ESCUCHA_INSTALADA = "vertex.ajusteColumnas";

    private AjusteColumnas() {
    }

    /**
     * Ajusta todas las columnas de la tabla a su contenido.
     *
     * @return el ancho total natural de la tabla (suma de las columnas)
     */
    static int ajustar(JTable tabla) {
        int total = 0;
        int filas = Math.min(tabla.getRowCount(), FILAS_MEDIDAS);
        for (int col = 0; col < tabla.getColumnCount(); col++) {
            TableColumn columna = tabla.getColumnModel().getColumn(col);
            Component encabezado = tabla.getTableHeader().getDefaultRenderer()
                    .getTableCellRendererComponent(tabla, columna.getHeaderValue(), false, false, -1, col);
            int ancho = encabezado.getPreferredSize().width;
            for (int fila = 0; fila < filas; fila++) {
                Component celda = tabla.prepareRenderer(tabla.getCellRenderer(fila, col), fila, col);
                ancho = Math.max(ancho, celda.getPreferredSize().width);
            }
            ancho += MARGEN;
            columna.setMinWidth(ancho);
            columna.setPreferredWidth(ancho);
            total += ancho;
        }
        tabla.putClientProperty(ANCHO_NATURAL, total);

        Container padre = tabla.getParent();
        if (padre instanceof JViewport) {
            if (!Boolean.TRUE.equals(tabla.getClientProperty(ESCUCHA_INSTALADA))) {
                tabla.putClientProperty(ESCUCHA_INSTALADA, true);
                padre.addComponentListener(new java.awt.event.ComponentAdapter() {
                    @Override
                    public void componentResized(java.awt.event.ComponentEvent e) {
                        actualizarModo(tabla);
                    }
                });
            }
            actualizarModo(tabla);
        } else {
            tabla.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        }
        return total;
    }

    /** Columnas estiradas si la tabla entra en lo visible; scroll horizontal si no. */
    static void actualizarModo(JTable tabla) {
        if (!(tabla.getParent() instanceof JViewport)) {
            return;
        }
        Object natural = tabla.getClientProperty(ANCHO_NATURAL);
        int ancho = natural instanceof Integer ? (Integer) natural : 0;
        int visible = tabla.getParent().getWidth();
        tabla.setAutoResizeMode(visible > 0 && ancho > visible
                ? JTable.AUTO_RESIZE_OFF : JTable.AUTO_RESIZE_ALL_COLUMNS);
    }
}
