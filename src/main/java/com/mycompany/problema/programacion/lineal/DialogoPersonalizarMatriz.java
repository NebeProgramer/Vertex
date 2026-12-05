package com.mycompany.problema.programacion.lineal;

import com.mycompany.problema.programacion.lineal.parser.EtiquetasProblema;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.Map;
import java.util.TreeMap;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Personalizar nombres en transporte y asignación (2.4.0): nombre de cada
 * fila (origen / trabajador) y de cada columna (destino / tarea). Las
 * variables siguen siendo xij y las celdas no se llenan de texto: los nombres
 * van en los encabezados de las tablas de Húngaro y Costos Duales, y el
 * identificador técnico (Origen 1, x12) queda en el tooltip.
 */
final class DialogoPersonalizarMatriz extends JDialog {

    private final int filas;
    private final int columnas;
    private final JTable tablaFilas;
    private final JTable tablaColumnas;
    private final EtiquetasProblema inicial;
    private EtiquetasProblema resultado;
    private boolean aceptado;

    DialogoPersonalizarMatriz(java.awt.Window owner, int filas, int columnas, EtiquetasProblema inicial) {
        super(owner, "Personalizar nombres — transporte y asignación", ModalityType.APPLICATION_MODAL);
        this.filas = filas;
        this.columnas = columnas;
        this.inicial = inicial;
        this.resultado = inicial;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        Recursos.instalarAyudaEnBarraTitulo(this, "Personalizar nombres",
                "<html><b>Ayuda sobre nombres personalizados</b><br>Qué cambia y cómo se conservan las etiquetas.</html>",
                VentanaAyudaAlgoritmo.TEORIA_PERSONALIZACION);

        JLabel explicacion = new JLabel("<html><div style='width:520px'>Ponle nombre a cada fila (de donde sale: "
                + "planta, bodega, trabajador) y a cada columna (a donde llega: ciudad, cliente, tarea). Se verán en "
                + "los encabezados de las tablas y en el resultado; las variables siguen siendo x<sub>ij</sub>.</div></html>");
        explicacion.setBorder(BorderFactory.createEmptyBorder(10, 12, 0, 12));
        add(explicacion, BorderLayout.NORTH);

        JPanel tablas = new JPanel(new java.awt.GridLayout(1, 2, 12, 0));
        tablas.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        tablaFilas = tabla(filas, "Fila", "Origen", inicial.filas());
        tablaColumnas = tabla(columnas, "Columna", "Destino", inicial.columnas());
        tablas.add(panelTabla("Filas: orígenes o trabajadores (i)", tablaFilas));
        tablas.add(panelTabla("Columnas: destinos o tareas (j)", tablaColumnas));
        add(tablas, BorderLayout.CENTER);

        JButton aceptar = new JButton("Aceptar");
        JButton cancelar = PantallaTextoLibre.crearBotonSecundario("Cancelar");
        aceptar.addActionListener(e -> aceptar());
        cancelar.addActionListener(e -> dispose());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(cancelar);
        botones.add(aceptar);
        add(botones, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(aceptar);

        setMinimumSize(new Dimension(600, 400));
        setSize(700, 460);
        setLocationRelativeTo(owner);
    }

    EtiquetasProblema resultado() {
        return resultado;
    }

    boolean aceptado() {
        return aceptado;
    }

    private static JPanel panelTabla(String titulo, JTable tabla) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.add(new JLabel(titulo), BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return panel;
    }

    private static JTable tabla(int cantidad, String encabezado, String predeterminado, Map<Integer, String> nombres) {
        Object[][] datos = new Object[cantidad][2];
        for (int k = 0; k < cantidad; k++) {
            datos[k][0] = predeterminado + " " + (k + 1);
            datos[k][1] = nombres.getOrDefault(k + 1, "");
        }
        JTable t = new JTable(new DefaultTableModel(datos, new String[]{encabezado, "Nombre visible"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 1;
            }
        });
        t.setRowHeight(26);
        t.getTableHeader().setReorderingAllowed(false);
        t.setDefaultEditor(Object.class, new javax.swing.DefaultCellEditor(new javax.swing.JTextField()));
        t.setToolTipText("Deja vacío un nombre para conservar el predeterminado.");
        t.getAccessibleContext().setAccessibleName(encabezado.equals("Fila") ? "Nombres de las filas" : "Nombres de las columnas");
        return t;
    }

    private void aceptar() {
        for (JTable t : new JTable[]{tablaFilas, tablaColumnas}) {
            if (t.isEditing()) {
                t.getCellEditor().stopCellEditing();
            }
        }
        try {
            resultado = inicial.conFilasYColumnas(leer(tablaFilas, filas), leer(tablaColumnas, columnas));
            aceptado = true;
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Nombre no válido", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static Map<Integer, String> leer(JTable tabla, int cantidad) {
        Map<Integer, String> r = new TreeMap<>();
        for (int k = 0; k < cantidad; k++) {
            Object v = tabla.getValueAt(k, 1);
            r.put(k + 1, v == null ? "" : v.toString());
        }
        return r;
    }

    /** Filas y columnas de un problema xij según su Z: el mayor i y el mayor j de las variables x<sub>ij</sub>. */
    static int[] dimensiones(String fo) {
        int filas = 0;
        int columnas = 0;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?i)x(\\d)(\\d)(?!\\d)").matcher(fo == null ? "" : fo);
        while (m.find()) {
            filas = Math.max(filas, Integer.parseInt(m.group(1)));
            columnas = Math.max(columnas, Integer.parseInt(m.group(2)));
        }
        return new int[]{filas, columnas};
    }
}
