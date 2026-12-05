/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.problema.programacion.lineal;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import com.mycompany.problema.programacion.lineal.parser.ParserTransporte;
import com.mycompany.problema.programacion.lineal.algoritmos.MetodoPL;

/**
 * Algoritmo Húngaro. Misma estructura visual que el resto de las ventanas
 * de algoritmo: tabla con los pasos (Anterior/Siguiente, con resaltado de
 * color) arriba, y el resumen de la solución abajo — sin el botón de
 * alternar "Paso a paso"/"Resultados" que tenía antes.
 *
 * @author PC-ANDERSON
 */
public class AlgoritmoHungaro extends javax.swing.JFrame implements MetodoPL {

    private static final double EPS = 1e-9;


    private int numInter = 1;
    private final List<double[][]> matricesPasos = new ArrayList<>();
    private final List<String> nombresPasos = new ArrayList<>();
    private final List<int[][]> matricesAux = new ArrayList<>();
    /** Pasos de reducción: valor restado a cada fila / columna, por índice de paso (margen "Restado"). */
    private final java.util.Map<Integer, double[]> restadoPorFila = new java.util.HashMap<>();
    private final java.util.Map<Integer, double[]> restadoPorColumna = new java.util.HashMap<>();
    /** Tamaño de la matriz del paso mostrado: lo que queda fuera es margen (pintado como encabezado). */
    private int filasMatrizActual;
    private int columnasMatrizActual;

    private int pasoActual = 0;
    private String resultadoTexto;
    private int[][] auxMatActual;

    /** Nombres de filas y columnas de Personalizar (2.4.0); vacías = "Origen i" / "Destino j". */
    private com.mycompany.problema.programacion.lineal.parser.EtiquetasProblema etiquetas
            = com.mycompany.problema.programacion.lineal.parser.EtiquetasProblema.vacias();

    @Override
    public void setEtiquetas(com.mycompany.problema.programacion.lineal.parser.EtiquetasProblema etiquetas) {
        this.etiquetas = etiquetas == null
                ? com.mycompany.problema.programacion.lineal.parser.EtiquetasProblema.vacias() : etiquetas;
    }

    /** Nombre de la fila i (desde 0): el de Personalizar o "Origen i+1". */
    private String fila(int i) {
        return etiquetas.nombreFila(i + 1, "Origen " + (i + 1));
    }

    /** Nombre de la columna j (desde 0): el de Personalizar o "Destino j+1". */
    private String columna(int j) {
        return etiquetas.nombreColumna(j + 1, "Destino " + (j + 1));
    }

    /** Tooltip de una celda de la tabla: el identificador técnico detrás de los nombres personalizados. */
    private String tooltipCelda(int row, int column) {
        if (!etiquetas.tieneFilasOColumnas() || row >= filasMatrizActual) {
            return null;
        }
        if (column == 0) {
            return "Origen " + (row + 1);
        }
        if (column <= columnasMatrizActual) {
            return "x" + (row + 1) + column + ": " + fila(row) + " → " + columna(column - 1)
                    + "  (Origen " + (row + 1) + " → Destino " + column + ")";
        }
        return null;
    }

    @Override
    public void resolver(String FO, String[] R, String tipo) {
        calculos(FO, R, tipo);
    }

    @Override
    public void mostrar() {
        setVisible(true);
    }

    public AlgoritmoHungaro() {
        initComponents();
        Recursos.aplicarIcono(this);
        VentanaPrefs.aplicar(this);
        Recursos.instalarAyudaEnBarraTitulo(this, "Algoritmo Húngaro",
                "<html><b>Colorimetría — Húngaro</b><br>Verde claro: ceros candidatos<br>Amarillo: celdas cubiertas<br>Naranja: elemento que se resta<br>Verde bosque: asignación óptima</html>",
                Dualidad.teoria(VentanaAyudaAlgoritmo.TEORIA_HUNGARO, VentanaAyudaAlgoritmo.TEORIA_HUNGARO_DUAL));
        Recursos.envolverEnFondoAzul(this);
        Recursos.modernizarVentana(this);
        instalarRendererColores(TablaTablero);
    }

    /**
     * Pinta cada celda según auxMatActual: 1 = cubierta, 2 = cero candidato,
     * 3 = mínimo no cubierto, 4 = asignación óptima final.
     */
    private void instalarRendererColores(JTable tabla) {
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(CENTER);
                Color fondo = Tema.campo();
                int marca = 0;
                int columnaMatriz = column - 1;
                if (auxMatActual != null && row < auxMatActual.length
                        && columnaMatriz >= 0 && columnaMatriz < auxMatActual[row].length) {
                    marca = auxMatActual[row][columnaMatriz];
                }
                Colorimetria.Significado significado;
                switch (marca) {
                    case 4: significado = Colorimetria.Significado.OPTIMO; break;
                    case 3: significado = Colorimetria.Significado.PIVOTE; break;
                    case 2: significado = Colorimetria.Significado.CANDIDATO; break;
                    case 1: significado = Colorimetria.Significado.INFLUENCIA; break;
                    default: significado = null;
                }
                // margen "Restado" de los pasos de reducción: con color de encabezado, como en Costos Duales
                boolean margen = row >= filasMatrizActual || column > columnasMatrizActual;
                if (margen) {
                    significado = null;
                    fondo = Tema.encabezadoTabla();
                }
                c.setBackground(fondo);
                c.setForeground(Tema.tinta());
                Colorimetria.aplicar(this, significado);
                setToolTipText(tooltipCelda(row, column));
                c.setFont(table.getFont().deriveFont(marca == 4 || margen ? Font.BOLD : Font.PLAIN));
                return c;
            }
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        TablaTablero = new javax.swing.JTable();
        btnAnterior = new javax.swing.JButton();
        lblPaso = new javax.swing.JLabel();
        btnSiguiente = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtResultado = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Algoritmo Húngaro");
        setBackground(new java.awt.Color(255, 255, 255));
        setPreferredSize(new java.awt.Dimension(712, 460));
        setMinimumSize(new java.awt.Dimension(712, 460));
        setResizable(true);

        TablaTablero.setEnabled(false);
        TablaTablero.setFont(new java.awt.Font("Consolas", 0, 13)); // NOI18N
        TablaTablero.setRowHeight(26);
        jScrollPane1.setViewportView(TablaTablero);

        btnAnterior.setText("< Anterior");
        btnAnterior.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAnteriorActionPerformed(evt);
            }
        });

        lblPaso.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblPaso.setForeground(new java.awt.Color(40, 60, 110));
        lblPaso.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPaso.setText("Tabla 1");

        btnSiguiente.setText("Siguiente >");
        btnSiguiente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSiguienteActionPerformed(evt);
            }
        });

        txtResultado.setEditable(false);
        txtResultado.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtResultado.setLineWrap(true);
        txtResultado.setRows(4);
        jScrollPane2.setViewportView(txtResultado);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnAnterior)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblPaso, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnSiguiente)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAnterior)
                    .addComponent(lblPaso)
                    .addComponent(btnSiguiente))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 113, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnAnteriorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAnteriorActionPerformed
        if (pasoActual > 0) {
            pasoActual--;
            mostrarPaso(pasoActual);
        }
    }//GEN-LAST:event_btnAnteriorActionPerformed

    private void btnSiguienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSiguienteActionPerformed
        if (pasoActual < matricesPasos.size() - 1) {
            pasoActual++;
            mostrarPaso(pasoActual);
        }
    }//GEN-LAST:event_btnSiguienteActionPerformed

    public static void main(String args[]) {
        com.formdev.flatlaf.FlatLightLaf.setup();

        java.awt.EventQueue.invokeLater(() -> {
            new AlgoritmoHungaro().setVisible(true);
        });
    }

    public void calculos(String FO, String[] R, String Tipo) {
        if (!"Max".equals(Tipo) && !"Min".equals(Tipo)) {
            throw new IllegalArgumentException("El tipo de problema debe ser \"Max\" o \"Min\" (recibido: \"" + Tipo + "\").");
        }

        double[][] Zvalidacion = buildZmat(FO);
        if (Zvalidacion.length == 0 || Zvalidacion[0].length == 0) {
            throw new IllegalArgumentException(
                    "El método Húngaro necesita variables de doble índice, tipo x_ij (ej: x11, x23),\n"
                    + "no variables de una sola posición como x1. Revisa el formato de tu función objetivo.");
        }
        if (Zvalidacion.length != Zvalidacion[0].length) {
            throw new IllegalArgumentException(
                    "El método Húngaro requiere una matriz de costos cuadrada (mismo número de\n"
                    + "orígenes que de destinos). Tu problema tiene " + Zvalidacion.length + " fila(s) y "
                    + Zvalidacion[0].length + " columna(s).");
        }
        ParserTransporte.validarMatrizCompleta(FO);

        matricesPasos.clear();
        nombresPasos.clear();
        matricesAux.clear();
        restadoPorFila.clear();
        restadoPorColumna.clear();
        pasoActual = 0;
        numInter = 1;

        boolean esMax = "Max".equals(Tipo);
        double[][] ZmatOrigin = buildZmat(FO);
        double[][] Zmat = buildZmat(FO);
        matricesPasos.add(cloneMatrix(Zmat));
        nombresPasos.add("Matriz original (Zmat)");
        matricesAux.add(null);

        if (esMax) {
            // Max → Min: cada costo se cambia por θ − cij, con θ el mayor costo de la matriz.
            // Es un paso propio (antes se hacía sin mostrarlo y la reducción por filas no cuadraba
            // con la matriz original). θ empieza en −∞: con costos negativos, 0 no es el mayor.
            double theta = Double.NEGATIVE_INFINITY;
            for (double[] fila : Zmat) {
                for (double v : fila) {
                    theta = Math.max(theta, v);
                }
            }
            int[][] marcasTheta = new int[Zmat.length][Zmat[0].length];
            for (int i = 0; i < Zmat.length; i++) {
                for (int j = 0; j < Zmat[i].length; j++) {
                    if (Math.abs(Zmat[i][j] - theta) <= EPS) {
                        marcasTheta[i][j] = 3; // de aquí sale θ (ahora vale 0): naranja, el número causante
                    }
                    Zmat[i][j] = theta - Zmat[i][j];
                }
            }
            matricesPasos.add(cloneMatrix(Zmat));
            nombresPasos.add("Conversión a minimización: θ = " + fmt(theta));
            matricesAux.add(marcasTheta);
        }

        Zmat = precalculo(Zmat);
        int[] asignacion = Tableros(Zmat, getInter(), null);

        double total = 0;
        StringBuilder sb = new StringBuilder("Asignación óptima:\n");
        for (int i = 0; i < asignacion.length; i++) {
            int j = asignacion[i];
            double costo = ZmatOrigin[i][j];
            total += costo;
            sb.append(fila(i)).append(" → ").append(columna(j))
                    .append("  (costo ").append(fmt(costo)).append(")\n");
        }
        sb.append("Total = ").append(fmt(total));
        resultadoTexto = sb.toString();

        mostrarPaso(0);
    }

    /**
     * Reducción por filas y por columnas. En cada paso se marca en naranja (el
     * "número causante", marca 3) la celda donde estaba el mínimo que se restó
     * —si hay empate, todas, porque todas quedan en 0— y el valor restado va
     * en un margen: la columna "Restado" (filas) o la fila "Restado" (columnas).
     */
    private double[][] precalculo(double[][] Zmat) {
        int filas = Zmat.length;
        int columnas = Zmat[0].length;
        double[] restaFila = new double[filas];
        int[][] marcasFilas = new int[filas][columnas];
        for (int i = 0; i < filas; i++) {
            double menorFila = Zmat[i][0];
            for (int j = 1; j < columnas; j++) {
                if (menorFila > Zmat[i][j]) {
                    menorFila = Zmat[i][j];
                }
            }
            restaFila[i] = menorFila;
            for (int j = 0; j < columnas; j++) {
                if (Math.abs(menorFila) > EPS && Math.abs(Zmat[i][j] - menorFila) <= EPS) { // restar 0 no es una resta
                    marcasFilas[i][j] = 3;
                }
                Zmat[i][j] -= menorFila;
            }
        }
        matricesPasos.add(cloneMatrix(Zmat));
        nombresPasos.add("Paso 1: reducción por filas");
        matricesAux.add(marcasFilas);
        restadoPorFila.put(matricesPasos.size() - 1, restaFila);

        double[] restaColumna = new double[columnas];
        int[][] marcasColumnas = new int[filas][columnas];
        for (int j = 0; j < columnas; j++) {
            double menorColumna = Zmat[0][j];
            for (int i = 1; i < filas; i++) {
                if (Zmat[i][j] < menorColumna) {
                    menorColumna = Zmat[i][j];
                }
            }
            restaColumna[j] = menorColumna;
            for (int i = 0; i < filas; i++) {
                if (Math.abs(menorColumna) > EPS && Math.abs(Zmat[i][j] - menorColumna) <= EPS) { // restar 0 no es una resta
                    marcasColumnas[i][j] = 3;
                }
                Zmat[i][j] -= menorColumna;
            }
        }
        matricesPasos.add(cloneMatrix(Zmat));
        nombresPasos.add("Paso 2: reducción por columnas");
        matricesAux.add(marcasColumnas);
        restadoPorColumna.put(matricesPasos.size() - 1, restaColumna);

        return Zmat;
    }

    private double[][] buildZmat(String FO) {
        return ParserTransporte.construirMatrizCostos(FO);
    }

    /**
     * Núcleo correcto del método Húngaro sobre la matriz ya reducida
     * (filas y columnas). En cada vuelta:
     *  1) Calcula el matching máximo usando solo aristas de costo 0
     *     (algoritmo de caminos de aumento / Kuhn).
     *  2) Si el matching cubre las n filas, ya es la asignación óptima.
     *  3) Si no, calcula el número mínimo de líneas que cubren todos los
     *     ceros mediante el teorema de König (a partir del matching
     *     máximo, NO con la heurística de "cubrir la fila/columna con
     *     más ceros", que puede fallar).
     *  4) Resta el menor valor no cubierto a las celdas no cubiertas y
     *     lo suma a las celdas cubiertas dos veces (intersección de
     *     línea de fila y línea de columna), y repite.
     */
    public int[] Tableros(double[][] Zmat, int numit, int[][] auxSinUsar) {
        int n = Zmat.length;
        int iteracion = numit;

        while (true) {
            int[] matchRow = new int[n];
            Arrays.fill(matchRow, -1);
            int[] matchCol = new int[n];
            Arrays.fill(matchCol, -1);

            for (int i = 0; i < n; i++) {
                boolean[] visitada = new boolean[n];
                intentarAsignar(i, Zmat, visitada, matchCol, matchRow);
            }

            int asignados = 0;
            for (int i = 0; i < n; i++) {
                if (matchRow[i] != -1) {
                    asignados++;
                }
            }

            boolean[] filaMarcada = new boolean[n];
            boolean[] colMarcada = new boolean[n];
            java.util.Deque<Integer> pendientes = new java.util.ArrayDeque<>();
            for (int i = 0; i < n; i++) {
                if (matchRow[i] == -1) {
                    filaMarcada[i] = true;
                    pendientes.push(i);
                }
            }
            while (!pendientes.isEmpty()) {
                int i = pendientes.pop();
                for (int j = 0; j < n; j++) {
                    if (Math.abs(Zmat[i][j]) <= EPS && !colMarcada[j]) {
                        colMarcada[j] = true;
                        int filaAsociada = matchCol[j];
                        if (filaAsociada != -1 && !filaMarcada[filaAsociada]) {
                            filaMarcada[filaAsociada] = true;
                            pendientes.push(filaAsociada);
                        }
                    }
                }
            }
            boolean[] filaCubierta = new boolean[n];
            for (int i = 0; i < n; i++) {
                filaCubierta[i] = !filaMarcada[i];
            }
            boolean[] colCubierta = colMarcada;

            // aux: 0 normal, 1 = cubierta, 2 = cero candidato, 3 = mínimo libre, 4 = asignación final
            int[][] aux = new int[n][n];
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    boolean cubierta = filaCubierta[i] || colCubierta[j];
                    aux[i][j] = (Math.abs(Zmat[i][j]) <= EPS) ? 2 : (cubierta ? 1 : 0);
                }
            }

            double menorNoCubierto = Double.MAX_VALUE;
            int minI = -1, minJ = -1;
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (!filaCubierta[i] && !colCubierta[j] && Zmat[i][j] < menorNoCubierto) {
                        menorNoCubierto = Zmat[i][j];
                        minI = i;
                        minJ = j;
                    }
                }
            }
            if (menorNoCubierto == Double.MAX_VALUE) {
                menorNoCubierto = 0;
            }
            // El mínimo no cubierto es el elemento causante del ajuste.
            if (asignados < n && minI != -1) {
                aux[minI][minJ] = 3;
            }
            if (asignados == n) {
                for (int i = 0; i < n; i++) {
                    aux[i][matchRow[i]] = 4;
                }
            }

            matricesPasos.add(cloneMatrix(Zmat));
            String nombrePaso = asignados == n
                    ? "Húngaro: asignación completa (" + asignados + "/" + n + ")"
                    : "Húngaro: cubrir ceros (" + asignados + "/" + n + "), θ = " + fmt(menorNoCubierto);
            nombresPasos.add(nombrePaso);
            matricesAux.add(aux);

            if (asignados == n) {
                return matchRow;
            }

            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (!filaCubierta[i] && !colCubierta[j]) {
                        Zmat[i][j] -= menorNoCubierto;
                    } else if (filaCubierta[i] && colCubierta[j]) {
                        Zmat[i][j] += menorNoCubierto;
                    }
                }
            }

            iteracion++;
            setInter(iteracion);
        }
    }

    /**
     * Busca un camino de aumento desde la fila dada usando solo aristas de
     * costo 0 (algoritmo de Kuhn para matching bipartito máximo).
     */
    private boolean intentarAsignar(int fila, double[][] Zmat, boolean[] colVisitada, int[] matchCol, int[] matchRow) {
        int n = Zmat[0].length;
        for (int j = 0; j < n; j++) {
            if (Math.abs(Zmat[fila][j]) <= EPS && !colVisitada[j]) {
                colVisitada[j] = true;
                if (matchCol[j] == -1 || intentarAsignar(matchCol[j], Zmat, colVisitada, matchCol, matchRow)) {
                    matchCol[j] = fila;
                    matchRow[fila] = j;
                    return true;
                }
            }
        }
        return false;
    }

    private void mostrarPaso(int idx) {
        if (matricesPasos.isEmpty()) {
            return;
        }
        double[][] mat = matricesPasos.get(idx);
        String titulo = nombresPasos.get(idx);
        int[][] auxMat = (idx < matricesAux.size()) ? matricesAux.get(idx) : null;
        auxMatActual = auxMat;

        int columnas = mat[0].length;
        double[] restaFila = restadoPorFila.get(idx);       // reducción por filas: columna "Restado"
        double[] restaColumna = restadoPorColumna.get(idx); // reducción por columnas: fila "Restado"
        filasMatrizActual = mat.length;
        columnasMatrizActual = columnas;

        String[] nombresColumnas = new String[columnas + 1 + (restaFila != null ? 1 : 0)];
        nombresColumnas[0] = etiquetas.tieneFilasOColumnas() ? "Origen / Destino" : "Origen";
        for (int j = 0; j < columnas; j++) {
            nombresColumnas[j + 1] = columna(j);
        }
        if (restaFila != null) {
            nombresColumnas[columnas + 1] = "Restado";
        }

        Object[][] datos = new Object[mat.length + (restaColumna != null ? 1 : 0)][nombresColumnas.length];
        for (int i = 0; i < mat.length; i++) {
            datos[i][0] = fila(i);
            for (int j = 0; j < columnas; j++) {
                datos[i][j + 1] = fmt(mat[i][j]);
            }
            if (restaFila != null) {
                datos[i][columnas + 1] = restado(restaFila[i]);
            }
        }
        if (restaColumna != null) {
            datos[mat.length][0] = "Restado";
            for (int j = 0; j < columnas; j++) {
                datos[mat.length][j + 1] = restado(restaColumna[j]);
            }
        }

        DefaultTableModel modelo = new DefaultTableModel(datos, nombresColumnas) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        TablaTablero.setModel(modelo);
        AjusteColumnas.ajustar(TablaTablero);

        String textoPaso = "Tabla " + (idx + 1) + " de " + matricesPasos.size() + (titulo != null ? "  —  " + titulo : "");
        lblPaso.setText("<html><div style='text-align:center;width:350px'>" + textoPaso + "</div></html>");
        btnAnterior.setEnabled(idx > 0);
        btnSiguiente.setEnabled(idx < matricesPasos.size() - 1);

        if (resultadoTexto != null) {
            txtResultado.setText(resultadoTexto);
        }
        TablaTablero.repaint();
    }

    /** Texto del margen "Restado": "−9" si se restó 9; "0" si esa fila o columna ya tenía un cero. */
    private static String restado(double valor) {
        return Math.abs(valor) <= EPS ? "0" : "−" + com.mycompany.problema.programacion.lineal.algoritmos.FormatoNumero.fmt(valor);
    }

    private double[][] cloneMatrix(double[][] original) {
        double[][] copy = new double[original.length][original[0].length];
        for (int i = 0; i < original.length; i++) {
            copy[i] = original[i].clone();
        }
        return copy;
    }

    private String fmt(double v) {
        return com.mycompany.problema.programacion.lineal.algoritmos.FormatoNumero.fmt(v);
    }

    private int getInter() {
        return numInter;
    }

    private void setInter(int inter) {
        numInter = inter;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable TablaTablero;
    private javax.swing.JButton btnAnterior;
    private javax.swing.JButton btnSiguiente;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblPaso;
    private javax.swing.JTextArea txtResultado;
    // End of variables declaration//GEN-END:variables
}
