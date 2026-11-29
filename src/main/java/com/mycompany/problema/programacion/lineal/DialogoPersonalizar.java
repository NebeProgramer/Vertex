package com.mycompany.problema.programacion.lineal;

import com.mycompany.problema.programacion.lineal.parser.EtiquetasProblema;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Edición modal de etiquetas; las expresiones del problema son de solo lectura. */
final class DialogoPersonalizar extends JDialog {

    private final List<String> variables;
    private final List<String> restricciones;
    private final Set<String> restriccionesDuplicadas;
    private final JTable tablaVariables;
    private final JTable tablaRestricciones;
    private EtiquetasProblema resultado;
    private boolean aceptado;

    DialogoPersonalizar(java.awt.Window owner, List<String> variables, List<String> restricciones,
            EtiquetasProblema inicial) {
        super(owner, "Personalizar nombres", ModalityType.APPLICATION_MODAL);
        this.variables = new ArrayList<>(variables);
        this.restricciones = new ArrayList<>(restricciones);
        this.restriccionesDuplicadas = clavesDuplicadas(restricciones);
        this.resultado = inicial;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        Recursos.instalarAyudaEnBarraTitulo(this, "Personalizar nombres",
                "<html><b>Ayuda sobre nombres personalizados</b><br>Qué cambia y cómo se conservan las etiquetas.</html>",
                VentanaAyudaAlgoritmo.TEORIA_PERSONALIZACION);

        JPanel tablas = new JPanel(new java.awt.GridLayout(2, 1, 0, 10));
        tablas.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        tablaVariables = crearTablaVariables(inicial);
        tablaRestricciones = crearTablaRestricciones(inicial);
        tablas.add(panelTabla("Variables de decisión", tablaVariables));
        tablas.add(panelTabla("Restricciones", tablaRestricciones));
        add(tablas, BorderLayout.CENTER);

        JButton aceptar = new JButton("Aceptar");
        JButton cancelar = new JButton("Cancelar");
        aceptar.addActionListener(e -> aceptar());
        cancelar.addActionListener(e -> dispose());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(cancelar);
        botones.add(aceptar);
        add(botones, BorderLayout.SOUTH);

        setMinimumSize(new Dimension(620, 480));
        setSize(760, 580);
        setLocationRelativeTo(owner);
    }

    EtiquetasProblema resultado() {
        return resultado;
    }

    boolean aceptado() {
        return aceptado;
    }

    private JPanel panelTabla(String titulo, JTable tabla) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.add(new JLabel(titulo), BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return panel;
    }

    private JTable crearTablaVariables(EtiquetasProblema inicial) {
        Object[][] filas = new Object[variables.size()][2];
        for (int i = 0; i < variables.size(); i++) {
            String variable = variables.get(i);
            filas[i][0] = variable;
            filas[i][1] = inicial.nombreVariable(variable, "");
        }
        return tabla(filas, new String[]{"Identificador", "Nombre visible"}, null);
    }

    private JTable crearTablaRestricciones(EtiquetasProblema inicial) {
        Object[][] filas = new Object[restricciones.size()][3];
        Map<String, Integer> apariciones = new HashMap<>();
        for (int i = 0; i < restricciones.size(); i++) {
            String expresion = restricciones.get(i);
            String clave = EtiquetasProblema.claveRestriccion(expresion);
            int numero = apariciones.merge(clave, 1, Integer::sum);
            filas[i][0] = "R" + (i + 1);
            filas[i][1] = expresion;
            filas[i][2] = restriccionesDuplicadas.contains(clave)
                    ? "Ambigua: edita la expresión para nombrarla"
                    : inicial.nombreRestriccion(expresion, "");
            if (numero > 1) {
                filas[i][0] = "R" + (i + 1);
            }
        }
        return tabla(filas, new String[]{"Predeterminado", "Expresión", "Nombre visible"}, restriccionesDuplicadas);
    }

    private JTable tabla(Object[][] filas, String[] columnas, Set<String> clavesBloqueadas) {
        JTable tabla = new JTable(new DefaultTableModel(filas, columnas) {
            @Override
            public boolean isCellEditable(int row, int column) {
                if (clavesBloqueadas == null) {
                    return column == 1;
                }
                return column == 2 && !clavesBloqueadas.contains(
                        EtiquetasProblema.claveRestriccion(restricciones.get(row)));
            }
        });
        tabla.setRowHeight(26);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setDefaultEditor(Object.class, new javax.swing.DefaultCellEditor(new javax.swing.JTextField()));
        tabla.setToolTipText("Deja vacío un nombre para conservar la etiqueta predeterminada.");
        return tabla;
    }

    private void aceptar() {
        if (tablaVariables.isEditing()) {
            tablaVariables.getCellEditor().stopCellEditing();
        }
        if (tablaRestricciones.isEditing()) {
            tablaRestricciones.getCellEditor().stopCellEditing();
        }
        Map<String, String> vars = new LinkedHashMap<>();
        for (int i = 0; i < variables.size(); i++) {
            vars.put(variables.get(i), String.valueOf(tablaVariables.getValueAt(i, 1)));
        }
        Map<String, String> restr = new LinkedHashMap<>();
        for (int i = 0; i < restricciones.size(); i++) {
            String expresion = restricciones.get(i);
            if (!restriccionesDuplicadas.contains(EtiquetasProblema.claveRestriccion(expresion))) {
                restr.put(expresion, String.valueOf(tablaRestricciones.getValueAt(i, 2)));
            }
        }
        try {
            resultado = EtiquetasProblema.crear(vars, restr);
            aceptado = true;
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Nombre no válido", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static Set<String> clavesDuplicadas(List<String> restricciones) {
        Set<String> vistas = new HashSet<>();
        Set<String> duplicadas = new HashSet<>();
        for (String expresion : restricciones) {
            String clave = EtiquetasProblema.claveRestriccion(expresion);
            if (!vistas.add(clave)) {
                duplicadas.add(clave);
            }
        }
        return duplicadas;
    }
}
