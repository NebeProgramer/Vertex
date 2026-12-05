/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.problema.programacion.lineal;

import java.awt.Color;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import com.mycompany.problema.programacion.lineal.algoritmos.MetodoPL;
import com.mycompany.problema.programacion.lineal.parser.ParserLP;

/**
 * Método Numérico (enumeración de soluciones básicas / puntos extremos):
 * arma el sistema en forma estándar (con holguras y excesos como columnas
 * reales, igual que Simplex/Big M), genera TODAS las combinaciones posibles
 * de m variables básicas entre las n totales (C(n,m)), resuelve cada
 * sistema cuadrado con eliminación de Gauss, y marca cuáles son factibles
 * (todas las variables >= 0). La mejor solución factible es el óptimo.
 *
 * @author PC-ANDERSON
 */
public class MetodoNumerico extends javax.swing.JFrame implements MetodoPL {

    // Colores de la colorimetría: ver Colorimetria (OPTIMO verde bosque, FACTIBLE verde lima,
    // NO_FACTIBLE rojo). Naranja queda reservado en todo el proyecto para "pivote/causante" (Simplex, Big M,
    // Dual, Húngaro, Costos Duales), así que aquí "óptimo" pasa a verde bosque para no
    // chocar con ese significado. Los dos verdes se diferencian por tono, no solo brillo,
    // para que sigan siendo distinguibles con daltonismo (deuteranopía).
    private static final double EPS = 1e-7;
    private static final int MAX_VARS_TOTALES = 18; // evita que C(n,m) explote

    private String[] varNames;
    private int filaOptima = -1;
    private String resultadoTexto;
    private int[] filaEstado; // por fila: 0 = infactible/singular (rojo), 1 = factible (verde lima), 2 = óptima (verde bosque)

    /** Nombres a mostrar (xij originales); identidad = "x" + k, como siempre. */
    private com.mycompany.problema.programacion.lineal.parser.MapeoVariables mapeo
            = com.mycompany.problema.programacion.lineal.parser.MapeoVariables.identidad();
    private PresentacionProblema presentacion = new PresentacionProblema(
            com.mycompany.problema.programacion.lineal.parser.EtiquetasProblema.vacias(),
            com.mycompany.problema.programacion.lineal.parser.MapeoVariables.identidad(), new String[0]);

    @Override
    public void setNombresVariables(com.mycompany.problema.programacion.lineal.parser.MapeoVariables mapeo) {
        this.mapeo = mapeo;
    }

    @Override
    public void setPresentacionProblema(PresentacionProblema presentacion) {
        this.presentacion = presentacion;
        this.presentacion.instalarTooltip(txtResultado);
        this.presentacion.instalarTooltipsEncabezados(TablaSoluciones);
    }

    @Override
    public void resolver(String FO, String[] R, String tipo) {
        calculos(FO, R, tipo);
    }

    @Override
    public void mostrar() {
        setVisible(true);
    }

    public MetodoNumerico() {
        initComponents();
        Recursos.aplicarIcono(this);
        VentanaPrefs.aplicar(this);
        Recursos.instalarAyudaEnBarraTitulo(this, "Método Numérico",
                "<html><b>Colorimetría — Numérico</b><br>Rojo: no factible<br>Verde lima: factible no óptima<br>Verde bosque: solución óptima</html>",
                Dualidad.teoria(VentanaAyudaAlgoritmo.TEORIA_NUMERICO, VentanaAyudaAlgoritmo.TEORIA_NUMERICO_DUAL));
        Recursos.envolverEnFondoAzul(this);
        Recursos.modernizarVentana(this);
        instalarRendererColores(TablaSoluciones);
    }

    /**
     * Colorea cada fila completa según filaEstado: verde lima si la solución
     * básica es factible, verde bosque si además es la óptima, rojo si es
     * infactible o el sistema salió singular.
     */
    private void instalarRendererColores(JTable tabla) {
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(CENTER);
                Colorimetria.Significado significado = null;
                if (filaEstado != null && row < filaEstado.length) {
                    switch (filaEstado[row]) {
                        case 2: significado = Colorimetria.Significado.OPTIMO; break;
                        case 1: significado = Colorimetria.Significado.FACTIBLE; break;
                        default: significado = Colorimetria.Significado.NO_FACTIBLE;
                    }
                }
                c.setBackground(Tema.campo());
                c.setForeground(Tema.tinta());
                // los resaltados de la colorimetría son pastel: encima, texto oscuro también en modo oscuro
                Colorimetria.aplicar(this, significado);
                // el símbolo va solo en la primera columna, para no repetirlo en toda la fila
                if (column != 0) {
                    setIcon(null);
                }
                return c;
            }
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        TablaSoluciones = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtResultado = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Metodo Numerico (enumeracion de puntos extremos)");
        setBackground(new java.awt.Color(255, 255, 255));
        setPreferredSize(new java.awt.Dimension(712, 460));
        setMinimumSize(new java.awt.Dimension(712, 460));
        setResizable(true);

        TablaSoluciones.setEnabled(false);
        TablaSoluciones.setFont(new java.awt.Font("Consolas", 0, 13)); // NOI18N
        TablaSoluciones.setRowHeight(24);
        jScrollPane1.setViewportView(TablaSoluciones);

        txtResultado.setEditable(false);
        txtResultado.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtResultado.setLineWrap(true);
        txtResultado.setRows(3);
        jScrollPane2.setViewportView(txtResultado);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addComponent(jScrollPane2))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 90, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String args[]) {
        com.formdev.flatlaf.FlatLightLaf.setup();

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new MetodoNumerico().setVisible(true);
            }
        });
    }

    // ======================================================================
    // LÓGICA: ENUMERACIÓN DE SOLUCIONES BÁSICAS
    // ======================================================================
    /**
     * @param FO   función objetivo, ej: "3x1+5x2"
     * @param R    restricciones, admite &lt;=, &gt;= y =
     * @param tipo "Max" o "Min"
     */
    public void calculos(String FO, String[] R, String tipo) {
        ParserLP.validarVariablesCompletas(FO, R);
        boolean esMin = tipo != null && tipo.trim().equalsIgnoreCase("Min");
        String foLimpia = FO.replaceAll("\\s+", "");

        // ---- 1) variables de decisión ----
        Pattern varPattern = Pattern.compile("x(\\d+)", Pattern.CASE_INSENSITIVE);
        TreeSet<Integer> idxs = new TreeSet<>();
        Matcher mfo = varPattern.matcher(foLimpia);
        while (mfo.find()) {
            idxs.add(Integer.parseInt(mfo.group(1)));
        }
        if (idxs.isEmpty()) {
            throw new IllegalArgumentException("No se encontraron variables (x1, x2, ...) en la función objetivo.");
        }
        List<Integer> ordered = new ArrayList<>(idxs);
        int numVars = ordered.size();

        Map<Integer, String> foCoefs = PrincipalPage.parseCoefficientsMap(foLimpia);
        double[] c = new double[numVars];
        for (int k = 0; k < numVars; k++) {
            c[k] = parseNum(foCoefs.getOrDefault(ordered.get(k), "0"));
        }

        // ---- 2) restricciones -> forma estándar con holguras/excesos reales ----
        int m = R.length;
        double[][] A = new double[m][numVars];
        double[] b = new double[m];
        String[] ops = new String[m];

        for (int i = 0; i < m; i++) {
            String[] partes = PrincipalPage.parseRestriction(R[i]);
            Map<Integer, String> coefs = PrincipalPage.parseCoefficientsMap(partes[0]);
            double[] fila = new double[numVars];
            for (int k = 0; k < numVars; k++) {
                fila[k] = parseNum(coefs.getOrDefault(ordered.get(k), "0"));
            }
            A[i] = fila;
            b[i] = parseNum(partes[2]);
            ops[i] = partes[1];
        }

        int holguras = 0, excesos = 0;
        for (String op : ops) {
            if (op.equals("<=")) {
                holguras++;
            } else if (op.equals(">=")) {
                excesos++;
            } else if (!op.equals("=")) {
                throw new IllegalArgumentException("Operador de restricción no reconocido: " + op);
            }
        }

        int n = numVars + holguras + excesos; // variables totales del sistema
        if (n > MAX_VARS_TOTALES) {
            throw new IllegalArgumentException(
                    "Este problema tiene " + n + " variables en total (decisión + holguras/excesos).\n"
                    + "La enumeración de C(" + n + "," + m + ") soluciones básicas sería demasiado lenta.\n"
                    + "El método numérico solo es práctico para problemas pequeños.");
        }
        if (n < m) {
            throw new IllegalArgumentException("El sistema tiene menos variables (" + n + ") que restricciones (" + m + "); no se pueden formar bases.");
        }

        varNames = new String[n];
        for (int k = 0; k < numVars; k++) {
            varNames[k] = presentacion.nombreVariable(mapeo.nombreDe(ordered.get(k)));
        }
        double[][] Amp = new double[m][n]; // matriz ampliada [decisión | s1 ... sm]
        for (int i = 0; i < m; i++) {
            for (int k = 0; k < numVars; k++) {
                Amp[i][k] = A[i][k];
            }
        }
        // Como en los apuntes: cada restricción <= suma su holgura s_i y cada
        // >= resta su exceso s_i (i = número de la restricción); las = no llevan s.
        int colLibre = numVars;
        for (int i = 0; i < m; i++) {
            if (ops[i].equals("<=") || ops[i].equals(">=")) {
                int col = colLibre++;
                varNames[col] = presentacion.nombreAuxiliar("s", i + 1, i);
                Amp[i][col] = ops[i].equals("<=") ? 1.0 : -1.0;
            }
        }

        // ---- 3) generar combinaciones C(n, m) de columnas básicas ----
        List<int[]> combinaciones = new ArrayList<>();
        generarCombinaciones(combinaciones, new int[m], 0, n, m, 0);

        int filaOptimaZ = -1;
        double mejorZ = esMin ? Double.POSITIVE_INFINITY : Double.NEGATIVE_INFINITY;

        // con 2 variables se agrega la columna Punto (x1, x2), el vértice del método gráfico
        boolean conPunto = numVars == 2;
        Object[][] datos = new Object[combinaciones.size()][n + (conPunto ? 4 : 3)];
        filaEstado = new int[combinaciones.size()];
        for (int fila = 0; fila < combinaciones.size(); fila++) {
            int[] basicas = combinaciones.get(fila);
            double[] solucion = new double[n];

            double[][] Absica = new double[m][m];
            double[] B = new double[m];
            for (int i = 0; i < m; i++) {
                B[i] = b[i];
                for (int j = 0; j < m; j++) {
                    Absica[i][j] = Amp[i][basicas[j]];
                }
            }

            boolean singular = false;
            double[] resultado = null;
            try {
                resultado = gauss(Absica, B);
            } catch (RuntimeException ex) {
                singular = true;
            }

            boolean factible = !singular;
            if (!singular) {
                for (int j = 0; j < m; j++) {
                    solucion[basicas[j]] = resultado[j];
                }
                for (double v : solucion) {
                    if (v < -EPS) {
                        factible = false;
                        break;
                    }
                }
            }

            double z = 0;
            if (factible) {
                for (int k = 0; k < numVars; k++) {
                    z += c[k] * solucion[k];
                }
            }

            datos[fila][0] = fila + 1;
            for (int k = 0; k < n; k++) {
                datos[fila][k + 1] = singular ? "—" : fmt(solucion[k]);
            }
            datos[fila][n + 1] = singular ? "Singular" : (factible ? "Sí" : "No");
            datos[fila][n + 2] = factible ? fmt(z) : "—";
            if (conPunto) {
                datos[fila][n + 3] = singular ? "—" : "(" + fmt(solucion[0]) + ", " + fmt(solucion[1]) + ")";
            }
            filaEstado[fila] = factible ? 1 : 0;

            if (factible) {
                boolean mejor = esMin ? (z < mejorZ - EPS) : (z > mejorZ + EPS);
                if (mejor) {
                    mejorZ = z;
                    filaOptimaZ = fila;
                }
            }
        }

        filaOptima = filaOptimaZ;
        if (filaOptima != -1) {
            filaEstado[filaOptima] = 2;
        }

        String[] columnas = new String[datos.length > 0 ? datos[0].length : n + 3];
        columnas[0] = "Nº";
        for (int k = 0; k < n; k++) {
            columnas[k + 1] = varNames[k];
        }
        columnas[n + 1] = "¿Fact.?";
        columnas[n + 2] = "Z";
        if (conPunto) {
            columnas[n + 3] = "Punto";
        }

        DefaultTableModel model = new DefaultTableModel(datos, columnas) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        TablaSoluciones.setModel(model);
        presentacion.instalarTooltips(TablaSoluciones);
        AjusteColumnas.ajustar(TablaSoluciones); // sin cortar nombres largos ni "¿Fact.?" / "Punto"

        if (filaOptima == -1) {
            resultadoTexto = "No se encontró ninguna solución básica factible: el problema no tiene solución.";
        } else {
            StringBuilder sb = new StringBuilder("Solución óptima (fila " + (filaOptima + 1) + "):  \n");
            for (int k = 0; k < numVars; k++) {
                sb.append(varNames[k]).append(" = ").append(datos[filaOptima][k + 1]).append("\n");
            }
            sb.append("Z = ").append(datos[filaOptima][n + 2]);
            resultadoTexto = sb.toString();
        }
        txtResultado.setText(resultadoTexto);
        TablaSoluciones.repaint();
    }

    private void generarCombinaciones(List<int[]> lista, int[] combinacionActual, int inicio, int n, int m, int indiceActual) {
        if (indiceActual == m) {
            lista.add(combinacionActual.clone());
            return;
        }
        for (int i = inicio; i < n; i++) {
            combinacionActual[indiceActual] = i;
            generarCombinaciones(lista, combinacionActual, i + 1, n, m, indiceActual + 1);
        }
    }

    /** Eliminación de Gauss con pivoteo parcial. Lanza RuntimeException si el sistema es singular. */
    private double[] gauss(double[][] A, double[] B) {
        int n = B.length;
        double[][] M = new double[n][n];
        double[] R = new double[n];
        for (int i = 0; i < n; i++) {
            System.arraycopy(A[i], 0, M[i], 0, n);
            R[i] = B[i];
        }

        for (int k = 0; k < n; k++) {
            int max = k;
            for (int i = k + 1; i < n; i++) {
                if (Math.abs(M[i][k]) > Math.abs(M[max][k])) {
                    max = i;
                }
            }
            double[] tempFila = M[k];
            M[k] = M[max];
            M[max] = tempFila;
            double temp = R[k];
            R[k] = R[max];
            R[max] = temp;

            if (Math.abs(M[k][k]) < 1e-9) {
                throw new RuntimeException("Sistema sin solución única (base singular).");
            }

            for (int i = k + 1; i < n; i++) {
                double factor = M[i][k] / M[k][k];
                for (int j = k; j < n; j++) {
                    M[i][j] -= factor * M[k][j];
                }
                R[i] -= factor * R[k];
            }
        }

        double[] X = new double[n];
        for (int i = n - 1; i >= 0; i--) {
            double suma = R[i];
            for (int j = i + 1; j < n; j++) {
                suma -= M[i][j] * X[j];
            }
            X[i] = suma / M[i][i];
        }
        return X;
    }

    private double parseNum(String s) {
        if (s == null || s.isEmpty()) {
            return 0;
        }
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String fmt(double v) {
        return com.mycompany.problema.programacion.lineal.algoritmos.FormatoNumero.fmt(v);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable TablaSoluciones;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTextArea txtResultado;
    // End of variables declaration//GEN-END:variables
}
