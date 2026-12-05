/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.problema.programacion.lineal;

import java.awt.Color;
import java.awt.Component;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import com.mycompany.problema.programacion.lineal.parser.ParserTransporte;
import com.mycompany.problema.programacion.lineal.algoritmos.MetodoPL;

/**
 * Método de Costos Duales (MODI / distribución modificada) para problemas
 * de transporte:
 *  1) Vogel (VAM) para la solución básica inicial (ya lo tenías).
 *  2) Calcular u_i, v_j resolviendo u_i + v_j = costo_ij sobre las celdas
 *     básicas (árbol de expansión filas+columnas).
 *  3) Costo de oportunidad de cada celda no básica: costo_ij - u_i - v_j.
 *     Si todos son &gt;= 0, ya es óptimo.
 *  4) Si no, entra la celda más negativa; se busca su ciclo cerrado
 *     (stepping-stone) sobre celdas básicas, se le da +/- alternado, y se
 *     reasigna la cantidad mínima entre las celdas "-".
 *
 * Si oferta total != demanda total, se agrega automáticamente una fila u
 * columna ficticia con costo 0 para balancear.
 *
 * @author PC-ANDERSON
 */
public class AlgoritmoCostosDuales extends javax.swing.JFrame implements MetodoPL {

    private static final double EPS = 1e-6;

    private final List<double[][]> pasosAsigna = new ArrayList<>();
    private final List<String> pasoInfo = new ArrayList<>();
    private final List<int[][]> pasoResaltado = new ArrayList<>(); // 0 normal, 1 cambió, 2 entra, 3 '+', 4 '-'
    private final List<DatosPaso> datosPasos = new ArrayList<>();
    private int pasoActual = 0;

    private double[][] costoReal; // matriz de costos original (con fila/columna ficticia si se agregó)
    private String[] nombresFilas;
    private String[] nombresColumnas;
    private boolean factible = true;
    private boolean convergio = false;
    private int pivotesModi;
    private double zOptimo;
    private String resultadoTexto;
    private int[][] auxMatActual;
    private double[] ofertaObjetivo;
    private double[] demandaObjetivo;

    private static final class DatosPaso {
        private final double[] ofertaRestante;
        private final double[] demandaRestante;
        private final double[] penalizacionFilas;
        private final double[] penalizacionColumnas;
        private final Double[] u;
        private final Double[] v;
        private final double[][] costosReducidos;
        private final boolean[][] basicas;

        private DatosPaso(double[] ofertaRestante, double[] demandaRestante,
                double[] penalizacionFilas, double[] penalizacionColumnas,
                Double[] u, Double[] v, double[][] costosReducidos, boolean[][] basicas) {
            this.ofertaRestante = ofertaRestante == null ? null : ofertaRestante.clone();
            this.demandaRestante = demandaRestante == null ? null : demandaRestante.clone();
            this.penalizacionFilas = penalizacionFilas == null ? null : penalizacionFilas.clone();
            this.penalizacionColumnas = penalizacionColumnas == null ? null : penalizacionColumnas.clone();
            this.u = u == null ? null : u.clone();
            this.v = v == null ? null : v.clone();
            this.costosReducidos = copiar(costosReducidos);
            this.basicas = copiar(basicas);
        }

        private static double[][] copiar(double[][] matriz) {
            if (matriz == null) return null;
            double[][] copia = new double[matriz.length][];
            for (int i = 0; i < matriz.length; i++) copia[i] = matriz[i].clone();
            return copia;
        }

        private static boolean[][] copiar(boolean[][] matriz) {
            if (matriz == null) return null;
            boolean[][] copia = new boolean[matriz.length][];
            for (int i = 0; i < matriz.length; i++) copia[i] = matriz[i].clone();
            return copia;
        }
    }

    /** Nombres de filas y columnas de Personalizar (2.4.0); vacías = "Origen i" / "Destino j". */
    private com.mycompany.problema.programacion.lineal.parser.EtiquetasProblema etiquetas
            = com.mycompany.problema.programacion.lineal.parser.EtiquetasProblema.vacias();
    /** Filas y columnas reales (sin la ficticia), para los tooltips con el identificador técnico. */
    private int filasReales;
    private int columnasReales;

    @Override
    public void setEtiquetas(com.mycompany.problema.programacion.lineal.parser.EtiquetasProblema etiquetas) {
        this.etiquetas = etiquetas == null
                ? com.mycompany.problema.programacion.lineal.parser.EtiquetasProblema.vacias() : etiquetas;
    }

    /** Tooltip de una celda: el identificador técnico detrás de los nombres personalizados. */
    private String tooltipCelda(int row, int column) {
        if (!etiquetas.tieneFilasOColumnas() || row >= filasReales) {
            return null;
        }
        if (column == 0) {
            return "Origen " + (row + 1);
        }
        if (column <= columnasReales) {
            return "x" + (row + 1) + column + ": " + nombresFilas[row] + " → " + nombresColumnas[column - 1]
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

    public AlgoritmoCostosDuales() {
        initComponents();
        Recursos.aplicarIcono(this);
        VentanaPrefs.aplicar(this);
        Recursos.instalarAyudaEnBarraTitulo(this, "Costos Duales (MODI)",
                "<html><b>Colorimetría — Costos Duales</b><br>Verde claro: cambia o suma &theta;<br>Naranja: ruta que entra a la base<br>Rojo: resta &theta;</html>",
                Dualidad.teoria(VentanaAyudaAlgoritmo.TEORIA_COSTOS_DUALES, VentanaAyudaAlgoritmo.TEORIA_COSTOS_DUALES_DUAL));
        Recursos.envolverEnFondoAzul(this);
        Recursos.modernizarVentana(this);
        instalarRendererColores(TablaTransporte);
    }

    /**
     * Pinta cada celda según auxMatActual: 1 = cambió respecto a la tabla
     * anterior (verde), 2 = celda que entra a la base (naranja, el "número
     * causante" del ciclo), 3 = celda del ciclo que suma theta (verde),
     * 4 = celda del ciclo que resta theta (rojo).
     */
    private void instalarRendererColores(JTable tabla) {
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(CENTER);
                Color fondo = Tema.campo();
                boolean rotulo = false;
                Colorimetria.Significado significado = null;
                if (auxMatActual != null && row < auxMatActual.length && column < auxMatActual[row].length) {
                    switch (auxMatActual[row][column]) {
                        case 2: significado = Colorimetria.Significado.ENTRA; break;
                        case 3: significado = Colorimetria.Significado.SUMA_THETA; break;
                        case 4: significado = Colorimetria.Significado.RESTA_THETA; break;
                        case 1: significado = Colorimetria.Significado.CAMBIO; break;
                        case RESALTE_ROTULO: fondo = Tema.encabezadoTabla(); rotulo = true; break;
                        default: fondo = Tema.campo();
                    }
                }
                c.setBackground(fondo);
                c.setFont(table.getFont().deriveFont(rotulo ? java.awt.Font.BOLD : java.awt.Font.PLAIN));
                c.setForeground(Tema.tinta());
                // los resaltados de la colorimetría son pastel: encima, texto oscuro también en modo oscuro
                Colorimetria.aplicar(this, significado);
                setToolTipText(tooltipCelda(row, column));
                return c;
            }
        });
    }

    /** auxMatActual: rótulo de fila o fila de resumen (oferta, demanda, penalizaciones, potenciales). */
    private static final int RESALTE_ROTULO = 5;

    /**
     * Alto de cada fila según sus líneas (rutas: c y x, más Δ en MODI; filas de
     * resumen: una sola) y ancho de cada columna según su encabezado y su
     * contenido, para que nada quede cortado ni con espacio de sobra. Si la
     * tabla no entra en el ancho visible, aparece el scroll horizontal en vez
     * de apretar las columnas.
     */
    private void ajustarTamanos(int filasRutas, int filasTabla, boolean conDelta) {
        JTable t = TablaTransporte;
        java.awt.FontMetrics fm = t.getFontMetrics(t.getFont());
        int linea = fm.getHeight();
        for (int i = 0; i < filasTabla; i++) {
            int lineas = i < filasRutas ? (conDelta ? 3 : 2) : 1;
            t.setRowHeight(i, lineas * linea + 14);
        }
        anchoTabla = AjusteColumnas.ajustar(t);
    }

    /** Ancho natural de la tabla del paso actual (suma de sus columnas). */
    private int anchoTabla;

    /**
     * Agranda la ventana para que la tabla entre sin scroll (nunca la achica:
     * respeta el tamaño que el usuario dejó guardado) y sin pasarse de la
     * pantalla. Recibe el tamaño de la tabla más grande de todos los pasos.
     * Se hace en varias vueltas porque el alto extra se reparte entre la tabla
     * y el cuadro de resultado.
     */
    private void agrandarParaLaTabla(int anchoNecesario, int altoNecesario) {
        if (getWidth() == 0 || getHeight() == 0) {
            setSize(getPreferredSize()); // todavía sin tamaño (ni guardado ni pack)
        }
        if (!isDisplayable()) {
            addNotify(); // sin mostrarla: así el layout ya conoce los bordes de la ventana (lo mismo que hace pack)
        }
        java.awt.Rectangle pantalla = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        for (int vuelta = 0; vuelta < 4; vuelta++) {
            validate();
            java.awt.Dimension visible = jScrollPane1.getViewport().getSize();
            int faltaAncho = anchoNecesario + 4 - visible.width;
            int faltaAlto = altoNecesario + 4 - visible.height;
            if (faltaAncho <= 0 && faltaAlto <= 0) {
                break;
            }
            int ancho = Math.min(pantalla.width, getWidth() + Math.max(faltaAncho, 0));
            int alto = Math.min(pantalla.height, getHeight() + Math.max(faltaAlto, 0));
            if (ancho == getWidth() && alto == getHeight()) {
                break; // ya está en el borde de la pantalla: el resto, con scroll
            }
            setSize(ancho, alto);
        }
        if (getX() + getWidth() > pantalla.x + pantalla.width || getY() + getHeight() > pantalla.y + pantalla.height) {
            setLocation(Math.max(pantalla.x, Math.min(getX(), pantalla.x + pantalla.width - getWidth())),
                    Math.max(pantalla.y, Math.min(getY(), pantalla.y + pantalla.height - getHeight())));
        }
        validate();
        AjusteColumnas.actualizarModo(TablaTransporte);
    }

    /** Alto de la tabla del paso actual: encabezado más todas sus filas. */
    private int altoTabla() {
        int alto = TablaTransporte.getTableHeader().getPreferredSize().height;
        for (int i = 0; i < TablaTransporte.getRowCount(); i++) {
            alto += TablaTransporte.getRowHeight(i);
        }
        return alto;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        TablaTransporte = new javax.swing.JTable();
        btnAnterior = new javax.swing.JButton();
        lblPaso = new javax.swing.JLabel();
        btnSiguiente = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtResultado = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Costos Duales (MODI)");
        setBackground(new java.awt.Color(255, 255, 255));
        setPreferredSize(new java.awt.Dimension(712, 460));
        setMinimumSize(new java.awt.Dimension(712, 460));
        setResizable(true);

        TablaTransporte.setFont(new java.awt.Font("Consolas", 0, 13)); // NOI18N
        TablaTransporte.setEnabled(false);
        TablaTransporte.setRowHeight(26);
        jScrollPane1.setViewportView(TablaTransporte);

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
        txtResultado.setRows(6);
        jScrollPane2.setViewportView(txtResultado);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnAnterior)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblPaso, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnSiguiente))
                    .addComponent(jScrollPane2))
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
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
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
        if (pasoActual < pasosAsigna.size() - 1) {
            pasoActual++;
            mostrarPaso(pasoActual);
        }
    }//GEN-LAST:event_btnSiguienteActionPerformed

    public static void main(String args[]) {
        com.formdev.flatlaf.FlatLightLaf.setup();

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new AlgoritmoCostosDuales().setVisible(true);
            }
        });
    }

    public void calculos(String FO, String[] R, String Tipo) {
        boolean esMax = "Max".equalsIgnoreCase(Tipo);
        if (!esMax && !"Min".equalsIgnoreCase(Tipo)) {
            throw new IllegalArgumentException("El tipo de problema no es Maximización ni Minimización.");
        }

        double[][] Zmat = buildZmat(FO);
        if (Zmat.length == 0 || Zmat[0].length == 0) {
            throw new IllegalArgumentException(
                    "El método de Costos Duales necesita variables de doble índice, tipo x_ij (ej: x11, x23),\n"
                    + "una por cada ruta origen-destino, no variables de una sola posición como x1.\n"
                    + "Revisa el formato de tu función objetivo.");
        }
        ParserTransporte.validarMatrizCompleta(FO);

        double[] oferta = getOferta(R, Zmat.length, Zmat[0].length);
        double[] demanda = getDemanda(R, Zmat.length, Zmat[0].length);

        if (Arrays.stream(oferta).allMatch(v -> v == 0) || Arrays.stream(demanda).allMatch(v -> v == 0)) {
            throw new IllegalArgumentException(
                    "No se pudieron identificar las restricciones de oferta y demanda.\n"
                    + "Cada restricción debe agrupar un solo origen (ej: \"x11+x12+x13=20\") o\n"
                    + "un solo destino (ej: \"x11+x21+x31=10\") — no mezcles orígenes y destinos en la misma línea.");
        }

        resolverTransporte(Zmat, oferta, demanda, esMax);
    }

    private void resolverTransporte(double[][] ZmatOriginal, double[] ofertaOriginal, double[] demandaOriginal, boolean esMax) {
        pasosAsigna.clear();
        pasoInfo.clear();
        pasoResaltado.clear();
        datosPasos.clear();
        pasoActual = 0;
        factible = true;
        convergio = false;
        pivotesModi = 0;

        int filas = ZmatOriginal.length;
        int columnas = ZmatOriginal[0].length;

        // ---- balancear oferta/demanda agregando fila o columna ficticia ----
        double totalOferta = Arrays.stream(ofertaOriginal).sum();
        double totalDemanda = Arrays.stream(demandaOriginal).sum();

        int filasF = filas, columnasF = columnas;
        boolean agregoFila = false, agregoColumna = false;
        if (totalOferta > totalDemanda + EPS) {
            columnasF++;
            agregoColumna = true;
        } else if (totalDemanda > totalOferta + EPS) {
            filasF++;
            agregoFila = true;
        }

        costoReal = new double[filasF][columnasF];
        for (int i = 0; i < filas; i++) {
            System.arraycopy(ZmatOriginal[i], 0, costoReal[i], 0, columnas);
        }
        // filas/columnas ficticias quedan en 0 (ya inicializado por defecto)

        double[] oferta = new double[filasF];
        double[] demanda = new double[columnasF];
        System.arraycopy(ofertaOriginal, 0, oferta, 0, filas);
        System.arraycopy(demandaOriginal, 0, demanda, 0, columnas);
        if (agregoColumna) {
            demanda[columnasF - 1] = totalOferta - totalDemanda;
        }
        if (agregoFila) {
            oferta[filasF - 1] = totalDemanda - totalOferta;
        }
        ofertaObjetivo = oferta.clone();
        demandaObjetivo = demanda.clone();

        // nombres de Personalizar (2.4.0); la fila o columna ficticia conserva su nombre
        filasReales = filas;
        columnasReales = columnas;
        nombresFilas = new String[filasF];
        for (int i = 0; i < filas; i++) {
            nombresFilas[i] = etiquetas.nombreFila(i + 1, "Origen " + (i + 1));
        }
        if (agregoFila) {
            nombresFilas[filasF - 1] = "Ficticio";
        }
        nombresColumnas = new String[columnasF];
        for (int j = 0; j < columnas; j++) {
            nombresColumnas[j] = etiquetas.nombreColumna(j + 1, "Destino " + (j + 1));
        }
        if (agregoColumna) {
            nombresColumnas[columnasF - 1] = "Ficticio";
        }

        // ---- matriz interna: para Max, se trabaja con costos negados (siempre se minimiza) ----
        double[][] cInterno = new double[filasF][columnasF];
        for (int i = 0; i < filasF; i++) {
            for (int j = 0; j < columnasF; j++) {
                cInterno[i][j] = esMax ? -costoReal[i][j] : costoReal[i][j];
            }
        }

        // ---- 1) Vogel para la solución inicial ----
        double[] ofertaRestante = oferta.clone();
        double[] demandaRestante = demanda.clone();
        double[][] Asigna = precalculo(cInterno, ofertaRestante, demandaRestante);

        // ---- 2) iterar MODI hasta que no haya costos de oportunidad negativos ----
        // La base se arma una sola vez (Vogel + celdas en 0 si está degenerada) y después se
        // actualiza en cada pivote. Rehacerla desde "envío > 0" en cada vuelta perdía las celdas
        // básicas en 0: con θ = 0 el pivote no cambiaba nada y la misma celda volvía a entrar
        // indefinidamente (n_000030).
        List<int[]> basicas = obtenerCeldasBasicas(Asigna, cInterno, filasF, columnasF);
        int iterMax = 100;
        int iter = 0;
        while (iter++ < iterMax) {
            Double[] u = new Double[filasF];
            Double[] v = new Double[columnasF];
            calcularUV(basicas, cInterno, u, v);

            // costo de oportunidad de cada celda no básica
            boolean[][] esBasica = new boolean[filasF][columnasF];
            for (int[] cel : basicas) {
                esBasica[cel[0]][cel[1]] = true;
            }

            int entI = -1, entJ = -1;
            double masNegativo = -EPS;
            double[][] costosReducidos = new double[filasF][columnasF];
            for (double[] fila : costosReducidos) Arrays.fill(fila, Double.NaN);
            for (int i = 0; i < filasF; i++) {
                for (int j = 0; j < columnasF; j++) {
                    if (esBasica[i][j] || u[i] == null || v[j] == null) {
                        continue;
                    }
                    double costoOp = cInterno[i][j] - u[i] - v[j];
                    costosReducidos[i][j] = costoOp;
                    if (costoOp < masNegativo) {
                        masNegativo = costoOp;
                        entI = i;
                        entJ = j;
                    }
                }
            }

            if (entI == -1) {
                guardarPaso(Asigna, "MODI: óptimo (Δ ≥ 0)", null,
                        new DatosPaso(null, null, null, null, u, v, costosReducidos, esBasica));
                convergio = true;
                break; // óptimo: ningún costo de oportunidad negativo
            }

            // ---- 3) ciclo cerrado desde la celda entrante ----
            List<int[]> ciclo = encontrarCiclo(basicas, entI, entJ, filasF, columnasF);
            if (ciclo == null) {
                // no debería pasar con una base válida, pero por seguridad:
                factible = false;
                break;
            }

            // celdas en posiciones pares del ciclo = '+', impares = '-'; sale UNA de las '-' con el
            // menor envío (θ), aunque sea 0: así la base sigue teniendo filas + columnas − 1 celdas
            double theta = Double.MAX_VALUE;
            int[] sale = null;
            for (int k = 1; k < ciclo.size(); k += 2) {
                int[] cel = ciclo.get(k);
                if (Asigna[cel[0]][cel[1]] < theta - EPS) {
                    theta = Asigna[cel[0]][cel[1]];
                    sale = cel;
                }
            }
            theta = Math.max(theta, 0);

            int[][] resaltado = new int[filasF][columnasF];
            for (int k = 0; k < ciclo.size(); k++) {
                int[] cel = ciclo.get(k);
                resaltado[cel[0]][cel[1]] = (k == 0) ? 2 : (k % 2 == 0 ? 3 : 4);
            }
            guardarPaso(Asigna, "MODI: entra x" + (entI + 1) + (entJ + 1)
                    + ", Δ=" + fmt(masNegativo) + ", θ=" + fmt(theta), resaltado,
                    new DatosPaso(null, null, null, null, u, v, costosReducidos, esBasica));

            for (int k = 0; k < ciclo.size(); k++) {
                int[] cel = ciclo.get(k);
                if (k % 2 == 0) {
                    Asigna[cel[0]][cel[1]] += theta;
                } else {
                    Asigna[cel[0]][cel[1]] -= theta;
                }
            }
            final int[] celdaSale = sale;
            basicas.removeIf(cel -> cel[0] == celdaSale[0] && cel[1] == celdaSale[1]);
            basicas.add(new int[]{entI, entJ});
            Asigna[celdaSale[0]][celdaSale[1]] = Math.max(Asigna[celdaSale[0]][celdaSale[1]], 0); // sin −0 ni ruido
            pivotesModi++;
        }

        // ---- 4) resultado ----
        zOptimo = 0;
        for (int i = 0; i < filasF; i++) {
            for (int j = 0; j < columnasF; j++) {
                zOptimo += costoReal[i][j] * Asigna[i][j];
            }
        }

        StringBuilder sb = new StringBuilder();
        if (!factible) {
            sb.append("No se pudo completar el método (base degenerada sin ciclo válido).");
        } else if (!convergio) {
            sb.append("No se pudo completar el método (se excedió el máximo de iteraciones).");
        } else {
            sb.append("Asignación óptima:\n");
            for (int i = 0; i < filasF; i++) {
                for (int j = 0; j < columnasF; j++) {
                    if (Asigna[i][j] > EPS) {
                        sb.append(nombresFilas[i]).append(" → ").append(nombresColumnas[j])
                                .append("  (envío ").append(fmt(Asigna[i][j]))
                                .append(", costo unitario ").append(fmt(costoReal[i][j])).append(")\n");
                    }
                }
            }
            sb.append("Z = ").append(fmt(zOptimo));
            if (pivotesModi == 0) {
                sb.append("\n(La solución inicial ya es óptima.");
            }
            if (agregoFila || agregoColumna) {
                sb.append("  (problema desbalanceado: se agregó un ").append(agregoFila ? "origen" : "destino").append(" ficticio con costo 0)");
            }
        }
        resultadoTexto = sb.toString();

        // la ventana se dimensiona con la tabla más grande de todos los pasos: los de Vogel son más
        // anchos (oferta restante y penalización) y los de MODI más altos (Δ y potenciales)
        int anchoNecesario = 0;
        int altoNecesario = 0;
        for (int k = 0; k < pasosAsigna.size(); k++) {
            mostrarPaso(k);
            anchoNecesario = Math.max(anchoNecesario, anchoTabla);
            altoNecesario = Math.max(altoNecesario, altoTabla());
        }
        agrandarParaLaTabla(anchoNecesario, altoNecesario);
        mostrarPaso(0);
    }

    /**
     * Obtiene las celdas básicas actuales (asignación &gt; 0) y, si la base
     * está degenerada (menos de filas+columnas-1 celdas, o no conecta todas
     * las filas/columnas), completa el árbol agregando celdas de costo 0
     * en las posiciones más baratas que no formen ciclo.
     */
    private List<int[]> obtenerCeldasBasicas(double[][] Asigna, double[][] cInterno, int filasF, int columnasF) {
        List<int[]> basicas = new ArrayList<>();
        for (int i = 0; i < filasF; i++) {
            for (int j = 0; j < columnasF; j++) {
                if (Asigna[i][j] > EPS) {
                    basicas.add(new int[]{i, j});
                }
            }
        }

        int necesarias = filasF + columnasF - 1;
        UnionFind uf = new UnionFind(filasF + columnasF);
        for (int[] cel : basicas) {
            uf.union(cel[0], filasF + cel[1]);
        }

        if (basicas.size() < necesarias) {
            // completar con celdas de menor costo que conecten componentes distintas
            List<int[]> candidatas = new ArrayList<>();
            for (int i = 0; i < filasF; i++) {
                for (int j = 0; j < columnasF; j++) {
                    if (Asigna[i][j] <= EPS) {
                        candidatas.add(new int[]{i, j});
                    }
                }
            }
            candidatas.sort((a, b) -> Double.compare(cInterno[a[0]][a[1]], cInterno[b[0]][b[1]]));
            for (int[] cel : candidatas) {
                if (basicas.size() >= necesarias) {
                    break;
                }
                if (uf.find(cel[0]) != uf.find(filasF + cel[1])) {
                    uf.union(cel[0], filasF + cel[1]);
                    basicas.add(cel);
                }
            }
        }
        return basicas;
    }

    /** Resuelve u_i + v_j = costo_ij sobre el árbol de celdas básicas (BFS). */
    void calcularUV(List<int[]> basicas, double[][] cInterno, Double[] u, Double[] v) {
        // lista de adyacencia: fila i <-> columna j por cada celda básica
        int filasF = u.length;
        List<List<int[]>> adyFila = new ArrayList<>();
        List<List<int[]>> adyCol = new ArrayList<>();
        for (int i = 0; i < filasF; i++) {
            adyFila.add(new ArrayList<>());
        }
        for (int j = 0; j < v.length; j++) {
            adyCol.add(new ArrayList<>());
        }
        for (int[] cel : basicas) {
            adyFila.get(cel[0]).add(cel);
            adyCol.get(cel[1]).add(cel);
        }

        boolean[] visFila = new boolean[filasF];
        boolean[] visCol = new boolean[v.length];

        // Una base degenerada puede dejar componentes desconectadas.
        // Cada componente recibe un potencial inicial u_i = 0 propio.
        for (int inicio = 0; inicio < filasF; inicio++) {
            if (visFila[inicio]) continue;
            u[inicio] = 0.0;
            visFila[inicio] = true;
            java.util.Deque<int[]> pendientes = new java.util.ArrayDeque<>();
            pendientes.add(new int[]{0, inicio});

            while (!pendientes.isEmpty()) {
                int[] actual = pendientes.poll();
                if (actual[0] == 0) {
                    int i = actual[1];
                    for (int[] cel : adyFila.get(i)) {
                        int j = cel[1];
                        if (!visCol[j]) {
                            v[j] = cInterno[i][j] - u[i];
                            visCol[j] = true;
                            pendientes.add(new int[]{1, j});
                        }
                    }
                } else {
                    int j = actual[1];
                    for (int[] cel : adyCol.get(j)) {
                        int i = cel[0];
                        if (!visFila[i]) {
                            u[i] = cInterno[i][j] - v[j];
                            visFila[i] = true;
                            pendientes.add(new int[]{0, i});
                        }
                    }
                }
            }
        }
    }

    /**
     * Encuentra el ciclo cerrado (stepping-stone) que se forma al agregar la
     * celda entrante (entI, entJ) al conjunto de celdas básicas, buscando
     * el camino básico entre su fila y su columna en el grafo bipartito.
     */
    List<int[]> encontrarCiclo(List<int[]> basicas, int entI, int entJ, int filasF, int columnasF) {
        // El grafo bipartito representa filas y columnas. Al agregar la celda
        // entrante, existe un ciclo exactamente si hay un camino básico entre
        // su fila y su columna.
        int nodeCount = filasF + columnasF;
        int start = entI;
        int target = filasF + entJ;
        List<List<Integer>> adyacencia = new ArrayList<>();
        for (int i = 0; i < nodeCount; i++) adyacencia.add(new ArrayList<>());

        for (int[] cel : basicas) {
            int fila = cel[0];
            int columna = filasF + cel[1];
            adyacencia.get(fila).add(columna);
            adyacencia.get(columna).add(fila);
        }

        int[] anterior = new int[nodeCount];
        Arrays.fill(anterior, -1);
        boolean[] visitado = new boolean[nodeCount];
        java.util.Deque<Integer> cola = new java.util.ArrayDeque<>();
        cola.add(start);
        visitado[start] = true;

        while (!cola.isEmpty()) {
            int nodo = cola.poll();
            if (nodo == target) break;
            for (int vecino : adyacencia.get(nodo)) {
                if (!visitado[vecino]) {
                    visitado[vecino] = true;
                    anterior[vecino] = nodo;
                    cola.add(vecino);
                }
            }
        }
        if (!visitado[target]) return null;

        List<int[]> camino = new ArrayList<>();
        int nodo = target;
        while (nodo != start) {
            int padre = anterior[nodo];
            // Convierte una arista fila-columna en su celda.
            int celI, celJ;
            if (nodo < filasF) {
                celI = nodo;
                celJ = padre - filasF;
            } else {
                celI = padre;
                celJ = nodo - filasF;
            }
            if (celJ >= 0) camino.add(new int[]{celI, celJ});
            nodo = padre;
        }

        List<int[]> ciclo = new ArrayList<>();
        ciclo.add(new int[]{entI, entJ});
        for (int k = camino.size() - 1; k >= 0; k--) {
            ciclo.add(camino.get(k));
        }
        return ciclo.size() >= 4 && ciclo.size() % 2 == 0 ? ciclo : null;
    }

    /** Union-Find simple para detectar ciclos al completar la base. */
    private static class UnionFind {
        private final int[] padre;

        UnionFind(int n) {
            padre = new int[n];
            for (int i = 0; i < n; i++) {
                padre[i] = i;
            }
        }

        int find(int x) {
            while (padre[x] != x) {
                padre[x] = padre[padre[x]];
                x = padre[x];
            }
            return x;
        }

        void union(int a, int b) {
            int ra = find(a), rb = find(b);
            if (ra != rb) {
                padre[ra] = rb;
            }
        }
    }

    double[][] precalculo(double[][] Zmat, double[] oferta, double[] demanda) {
        int filas = Zmat.length;
        int columnas = Zmat[0].length;
        double[][] Asigna = new double[filas][columnas];
        boolean[] filaActiva = new boolean[filas];
        boolean[] columnaActiva = new boolean[columnas];

        // una fila o columna sin nada que repartir (oferta o demanda 0) no participa: si quedaba
        // activa, Vogel terminaba eligiéndola sin ninguna ruta disponible (n_000031). La base de
        // MODI la conecta después con una celda básica en 0 (ver obtenerCeldasBasicas).
        for (int i = 0; i < filas; i++) {
            filaActiva[i] = oferta[i] > EPS;
        }
        for (int j = 0; j < columnas; j++) {
            columnaActiva[j] = demanda[j] > EPS;
        }

        while (true) {
            double[] penaFila = calcularPenalizacionesFilas(Zmat, filaActiva, columnaActiva);
            double[] penaColumna = calcularPenalizacionesColumnas(Zmat, filaActiva, columnaActiva);

            double maxPena = -1;
            boolean esFila = true;
            int idx = -1;
            for (int i = 0; i < filas; i++) {
                if (filaActiva[i] && penaFila[i] > maxPena) {
                    maxPena = penaFila[i];
                    idx = i;
                    esFila = true;
                }
            }
            for (int j = 0; j < columnas; j++) {
                if (columnaActiva[j] && penaColumna[j] > maxPena) {
                    maxPena = penaColumna[j];
                    idx = j;
                    esFila = false;
                }
            }

            if (idx == -1) {
                break;
            }

            int selI = -1, selJ = -1;
            double menorCosto = Double.MAX_VALUE;
            if (esFila) {
                selI = idx;
                for (int j = 0; j < columnas; j++) {
                    if (columnaActiva[j] && Zmat[selI][j] < menorCosto) {
                        menorCosto = Zmat[selI][j];
                        selJ = j;
                    }
                }
            } else {
                selJ = idx;
                for (int i = 0; i < filas; i++) {
                    if (filaActiva[i] && Zmat[i][selJ] < menorCosto) {
                        menorCosto = Zmat[i][selJ];
                        selI = i;
                    }
                }
            }

            if (selI < 0 || selJ < 0) {
                throw new IllegalStateException("Vogel no encontró una ruta activa para la oferta y demanda restantes.");
            }

            double asignar = Math.min(oferta[selI], demanda[selJ]);
            Asigna[selI][selJ] += asignar;
            oferta[selI] -= asignar;
            demanda[selJ] -= asignar;

            int[][] resaltado = new int[filas][columnas];
            resaltado[selI][selJ] = 2;
            String tipoSeleccion = esFila ? "F" + (selI + 1) : "C" + (selJ + 1);
            String info = "Vogel: " + tipoSeleccion + ", P=" + fmt(maxPena)
                    + ", x" + (selI + 1) + (selJ + 1) + "=" + fmt(asignar);

            boolean filaAgotada = oferta[selI] <= EPS;
            boolean columnaAgotada = demanda[selJ] <= EPS;
            double[] penalizacionesFilasPaso = penaFila.clone();
            double[] penalizacionesColumnasPaso = penaColumna.clone();
            for (int i = 0; i < filas; i++) {
                if (!filaActiva[i]) penalizacionesFilasPaso[i] = Double.NaN;
            }
            for (int j = 0; j < columnas; j++) {
                if (!columnaActiva[j]) penalizacionesColumnasPaso[j] = Double.NaN;
            }

            guardarPaso(Asigna, info, resaltado,
                    new DatosPaso(oferta, demanda, penalizacionesFilasPaso, penalizacionesColumnasPaso,
                            null, null, null, null));

            if (filaAgotada) filaActiva[selI] = false;
            if (columnaAgotada) columnaActiva[selJ] = false;

            boolean fin = true;
            for (boolean f : filaActiva) {
                if (f) {
                    fin = false;
                    break;
                }
            }
            for (boolean cAct : columnaActiva) {
                if (cAct) {
                    fin = false;
                    break;
                }
            }
            if (fin) {
                break;
            }
        }

        return Asigna;
    }

    private double[] calcularPenalizacionesFilas(double[][] costos, boolean[] filaActiva, boolean[] colActiva) {
        int m = costos.length;
        int n = costos[0].length;
        double[] penas = new double[m];
        Arrays.fill(penas, 0);

        for (int i = 0; i < m; i++) {
            if (!filaActiva[i]) {
                continue;
            }
            double menor = Double.MAX_VALUE, segundo = Double.MAX_VALUE;
            for (int j = 0; j < n; j++) {
                if (!colActiva[j]) {
                    continue;
                }
                double c = costos[i][j];
                if (c < menor) {
                    segundo = menor;
                    menor = c;
                } else if (c < segundo) {
                    segundo = c;
                }
            }
            penas[i] = (segundo == Double.MAX_VALUE) ? 0 : segundo - menor;
        }
        return penas;
    }

    private double[] calcularPenalizacionesColumnas(double[][] costos, boolean[] filaActiva, boolean[] colActiva) {
        int m = costos.length;
        int n = costos[0].length;
        double[] penas = new double[n];
        Arrays.fill(penas, 0);

        for (int j = 0; j < n; j++) {
            if (!colActiva[j]) {
                continue;
            }
            double menor = Double.MAX_VALUE, segundo = Double.MAX_VALUE;
            for (int i = 0; i < m; i++) {
                if (!filaActiva[i]) {
                    continue;
                }
                double c = costos[i][j];
                if (c < menor) {
                    segundo = menor;
                    menor = c;
                } else if (c < segundo) {
                    segundo = c;
                }
            }
            penas[j] = (segundo == Double.MAX_VALUE) ? 0 : segundo - menor;
        }
        return penas;
    }

    private double[][] buildZmat(String FO) {
        return ParserTransporte.construirMatrizCostos(FO);
    }

    private double[] getOferta(String[] R, int filas, int columnas) {
        return ParserTransporte.getOferta(R, filas);
    }

    private double[] getDemanda(String[] R, int filas, int columnas) {
        return ParserTransporte.getDemanda(R, columnas);
    }

    public double getZOptimo() {
        return zOptimo;
    }

    public boolean isFactible() {
        return factible;
    }

    /** true si MODI llegó al óptimo (ningún costo de oportunidad negativo) antes del límite de iteraciones. */
    public boolean isConvergio() {
        return convergio;
    }

    private void guardarPaso(double[][] Asigna, String info, int[][] resaltado, DatosPaso datos) {
        double[][] clone = new double[Asigna.length][];
        for (int i = 0; i < Asigna.length; i++) {
            clone[i] = Asigna[i].clone();
        }
        pasosAsigna.add(clone);
        pasoInfo.add(info);
        pasoResaltado.add(resaltado);
        datosPasos.add(datos);
    }

    private void mostrarPaso(int idx) {
        if (pasosAsigna.isEmpty()) {
            return;
        }
        double[][] Asigna = pasosAsigna.get(idx);
        int filasF = Asigna.length;
        int columnasF = Asigna[0].length;
        DatosPaso datosPaso = datosPasos.get(idx);
        boolean esPasoVogel = datosPaso != null && datosPaso.penalizacionFilas != null;

        // Solo las columnas y filas de resumen que este paso usa: Vogel lleva penalizaciones,
        // MODI lleva potenciales uᵢ y vⱼ. Antes había siempre las cuatro y quedaban huecos vacíos.
        boolean conU = datosPaso != null && datosPaso.u != null;
        boolean conV = datosPaso != null && datosPaso.v != null;
        boolean conPenaFila = datosPaso != null && datosPaso.penalizacionFilas != null;
        boolean conPenaColumna = datosPaso != null && datosPaso.penalizacionColumnas != null;

        int colOferta = columnasF + 1;
        int colExtra = conPenaFila || conU ? columnasF + 2 : -1; // penalización de fila (Vogel) o uᵢ (MODI)
        int columnasTabla = colExtra >= 0 ? columnasF + 3 : columnasF + 2;
        String[] columnas = new String[columnasTabla];
        columnas[0] = etiquetas.tieneFilasOColumnas() ? "Origen / Destino" : "Origen";
        for (int j = 0; j < columnasF; j++) {
            columnas[j + 1] = nombresColumnas[j];
        }
        columnas[colOferta] = esPasoVogel ? "Oferta restante" : "Oferta";
        if (colExtra >= 0) {
            columnas[colExtra] = conPenaFila ? "Penalización" : "uᵢ";
        }

        int filaDemanda = filasF;
        int filaExtra = conPenaColumna || conV ? filasF + 1 : -1; // penalización de columna (Vogel) o vⱼ (MODI)
        int filasTabla = filaExtra >= 0 ? filasF + 2 : filasF + 1;
        Object[][] datos = new Object[filasTabla][columnasTabla];
        for (int i = 0; i < filasF; i++) {
            datos[i][0] = nombresFilas[i];
            for (int j = 0; j < columnasF; j++) {
                datos[i][j + 1] = construirCeldaTransporte(i, j, Asigna[i][j], datosPaso);
            }
            double oferta = esPasoVogel ? datosPaso.ofertaRestante[i] : ofertaObjetivo[i];
            datos[i][colOferta] = fmt(oferta);
            if (conPenaFila && !Double.isNaN(datosPaso.penalizacionFilas[i])) {
                datos[i][colExtra] = fmt(datosPaso.penalizacionFilas[i]);
            } else if (conU && datosPaso.u[i] != null) {
                datos[i][colExtra] = fmt(datosPaso.u[i]);
            }
        }

        datos[filaDemanda][0] = esPasoVogel ? "Demanda restante" : "Demanda";
        for (int j = 0; j < columnasF; j++) {
            double demanda = esPasoVogel ? datosPaso.demandaRestante[j] : demandaObjetivo[j];
            datos[filaDemanda][j + 1] = fmt(demanda);
        }
        if (filaExtra >= 0) {
            datos[filaExtra][0] = conPenaColumna ? "Penalización" : "vⱼ";
            for (int j = 0; j < columnasF; j++) {
                if (conPenaColumna && !Double.isNaN(datosPaso.penalizacionColumnas[j])) {
                    datos[filaExtra][j + 1] = fmt(datosPaso.penalizacionColumnas[j]);
                } else if (conV && datosPaso.v[j] != null) {
                    datos[filaExtra][j + 1] = fmt(datosPaso.v[j]);
                }
            }
        }

        int[][] aux = new int[filasTabla][columnasTabla];
        // márgenes de la tabla de transporte con color de encabezado: la columna Origen, las columnas
        // de la derecha (oferta y penalización o uᵢ) y las filas de abajo (demanda y penalización o vⱼ).
        // Así las rutas quedan enmarcadas en un cuadro, con todos los márgenes iguales.
        for (int i = 0; i < filasTabla; i++) {
            aux[i][0] = RESALTE_ROTULO;
            for (int j = colOferta; j < columnasTabla; j++) {
                aux[i][j] = RESALTE_ROTULO;
            }
        }
        for (int i = filasF; i < filasTabla; i++) {
            for (int j = 0; j < columnasTabla; j++) {
                aux[i][j] = RESALTE_ROTULO;
            }
        }
        int[][] resaltadoPaso = pasoResaltado.get(idx);
        if (resaltadoPaso != null) {
            for (int i = 0; i < filasF; i++) {
                for (int j = 0; j < columnasF; j++) {
                    aux[i][j + 1] = resaltadoPaso[i][j];
                }
            }
        } else if (idx > 0) {
            double[][] anterior = pasosAsigna.get(idx - 1);
            for (int i = 0; i < filasF; i++) {
                for (int j = 0; j < columnasF; j++) {
                    if (Math.abs(Asigna[i][j] - anterior[i][j]) > EPS) {
                        aux[i][j + 1] = 1;
                    }
                }
            }
        }
        auxMatActual = aux;

        DefaultTableModel model = new DefaultTableModel(datos, columnas) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        TablaTransporte.setModel(model);
        ajustarTamanos(filasF, filasTabla, conU || datosPaso != null && datosPaso.costosReducidos != null);

        String info = pasoInfo.get(idx);
        lblPaso.setText("Tabla " + (idx + 1) + " de " + pasosAsigna.size() + (info != null ? "  —  " + info : ""));
        btnAnterior.setEnabled(idx > 0);
        btnSiguiente.setEnabled(idx < pasosAsigna.size() - 1);

        txtResultado.setText(construirTextoPaso(idx, Asigna));
        TablaTransporte.repaint();
    }

    private String construirCeldaTransporte(int i, int j, double envio, DatosPaso datosPaso) {
        StringBuilder celda = new StringBuilder("<html><center><b>c=")
                .append(fmt(costoReal[i][j])).append("</b><br>x=")
                .append(fmt(envio));
        if (datosPaso != null && datosPaso.basicas != null && datosPaso.basicas[i][j]) {
            celda.append(" (B)");
        }
        if (datosPaso != null && datosPaso.costosReducidos != null
                && !Double.isNaN(datosPaso.costosReducidos[i][j])) {
            celda.append("<br>Δ=").append(fmt(datosPaso.costosReducidos[i][j]));
        }
        return celda.append("</center></html>").toString();
    }

    /**
     * Arma el texto de resultado propio de la asignación que se está
     * mostrando: costo total de ese paso y si ya es la asignación óptima
     * (la última tabla, y solo si se logró completar el método).
     */
    private String construirTextoPaso(int idx, double[][] Asigna) {
        double zPaso = 0;
        for (int i = 0; i < Asigna.length; i++) {
            for (int j = 0; j < Asigna[i].length; j++) {
                zPaso += costoReal[i][j] * Asigna[i][j];
            }
        }

        boolean esUltimaTabla = idx == pasosAsigna.size() - 1;
        boolean esOptimo = esUltimaTabla && factible && convergio;

        StringBuilder sb = new StringBuilder();
        sb.append("Tabla ").append(idx + 1).append(" de ").append(pasosAsigna.size()).append(":\n");
        DatosPaso datosPaso = datosPasos.get(idx);
        for (int i = 0; i < Asigna.length; i++) {
            for (int j = 0; j < Asigna[i].length; j++) {
                if (Asigna[i][j] > EPS) {
                    sb.append(nombresFilas[i]).append(" → ").append(nombresColumnas[j])
                            .append("  (envío ").append(fmt(Asigna[i][j])).append(")\n");
                }
            }
        }
        sb.append("Z = ").append(fmt(zPaso)).append("\n");
        sb.append("Factible: ").append(factible || !esUltimaTabla ? "Sí" : "No").append("\n");
        if (esUltimaTabla && !factible) {
            sb.append("Óptimo: No — no se pudo completar el método (base degenerada sin ciclo válido)");
        } else if (esUltimaTabla && !convergio) {
            sb.append("Óptimo: No — se excedió el máximo de iteraciones");
        } else if (esOptimo) {
            sb.append("Óptimo: Sí");
        } else if (datosPaso == null || datosPaso.costosReducidos == null) {
            sb.append("Óptimo: Pendiente");
        } else {
            sb.append("Óptimo: No");
        }
        return sb.toString();
    }

    private String fmt(double v) {
        return com.mycompany.problema.programacion.lineal.algoritmos.FormatoNumero.fmt(v);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable TablaTransporte;
    private javax.swing.JButton btnAnterior;
    private javax.swing.JButton btnSiguiente;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblPaso;
    private javax.swing.JTextArea txtResultado;
    // End of variables declaration//GEN-END:variables
}
