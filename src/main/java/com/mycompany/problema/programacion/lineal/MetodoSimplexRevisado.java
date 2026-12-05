package com.mycompany.problema.programacion.lineal;

import com.mycompany.problema.programacion.lineal.algoritmos.AnalisisSensibilidad;
import com.mycompany.problema.programacion.lineal.algoritmos.FormatoNumero;
import com.mycompany.problema.programacion.lineal.algoritmos.Matrices;
import com.mycompany.problema.programacion.lineal.algoritmos.MetodoPL;
import com.mycompany.problema.programacion.lineal.algoritmos.SimplexRevisado;
import com.mycompany.problema.programacion.lineal.parser.MapeoVariables;
import com.mycompany.problema.programacion.lineal.parser.ParserLP;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Ventana del Simplex Revisado, con el formato de los apuntes: cada
 * iteración es un tablero que no se pivotea, sino que se arma con
 * matrices, Tablero = B⁻¹·[A | I | R]. Los bloques del tablero se
 * colorean según el producto del que salen (B⁻¹A, B⁻¹, B⁻¹R y sus filas
 * Zj = Cbᵀ·B⁻¹·…) y debajo se muestran B, B⁻¹ y Cbᵀ de esa iteración.
 * El cálculo vive en {@link SimplexRevisado}. Mismos requisitos que el
 * Simplex: restricciones &lt;= con lado derecho &gt;= 0.
 */
public class MetodoSimplexRevisado extends javax.swing.JFrame implements MetodoPL, ProveedorSensibilidadIA {

    private final JButton btnAnterior = new JButton("< Anterior");
    private final JButton btnSiguiente = new JButton("Siguiente >");
    private final JLabel lblPaso = new JLabel("Tablero 1", SwingConstants.CENTER);
    private final JTable tablaTablero = new JTable();
    private final JTable tablaB = new JTable();
    private final JTable tablaBinv = new JTable();
    private final JTable tablaCb = new JTable();
    private final JTextArea txtResultado = new JTextArea(4, 20);

    private SimplexRevisado.Resultado resultado;
    /** B⁻¹·[A | I | R] de cada iteración (la última columna es Sol = B⁻¹R). */
    private final List<double[][]> cuerpos = new ArrayList<>();
    private String[] nombres;      // decisión + holguras (y, con fases, excesos y artificiales)
    private int numVars;
    private boolean esMin;
    private int pasoActual;
    private String resultadoTexto;
    private double[] c;
    private double[][] A;
    private double[] b;
    /** Operador de cada restricción tal como la escribió el usuario (para la sensibilidad). */
    private String[] operadores;
    // dependen de si el problema necesitó fase I (ver actualizarTextosFases)
    private final JLabel lblTituloTablero = titulo("Tablero = B⁻¹ · [ A | I | R ]");
    private final JLabel lblLeyendaA = chipLeyenda(TableroVista.Bloque.B_INV_A, "B⁻¹·A  (columnas de las x)");
    private final JLabel lblLeyendaInv = chipLeyenda(TableroVista.Bloque.B_INV, "B⁻¹  (columnas de las s)");
    private final JLabel lblLeyendaZjInv = chipLeyenda(TableroVista.Bloque.ZJ_S, "Zj de las s = Cbᵀ·B⁻¹");
    private final JLabel lblLeyendaZ = chipLeyenda(TableroVista.Bloque.ZJ_R, "Z = Cbᵀ·B⁻¹·R");
    private final JLabel lblMatrizB = titulo("B  (columnas de [A | I] de la base)");

    private MapeoVariables mapeo = MapeoVariables.identidad();
    private PresentacionProblema presentacion = new PresentacionProblema(
            com.mycompany.problema.programacion.lineal.parser.EtiquetasProblema.vacias(),
            MapeoVariables.identidad(), new String[0]);

    public MetodoSimplexRevisado() {
        armarVentana();
        Recursos.aplicarIcono(this);
        VentanaPrefs.aplicar(this);
        Recursos.instalarAyudaEnBarraTitulo(this, "Simplex Revisado",
                "<html><b>Colorimetría — Simplex Revisado</b><br>Naranja: pivote<br>"
                + "Amarillo: fila que sale y columna que entra<br>"
                + "B<sup>-1</sup>A: azul; B<sup>-1</sup>: naranja; B<sup>-1</sup>R: amarillo; "
                + "Cb<sup>T</sup>B<sup>-1</sup>A: rojo; Cb<sup>T</sup>B<sup>-1</sup>: morado; "
                + "Cb<sup>T</sup>B<sup>-1</sup>R: rosado; Pj: beige.</html>",
                Dualidad.teoria(VentanaAyudaAlgoritmo.TEORIA_REVISADO, VentanaAyudaAlgoritmo.TEORIA_REVISADO_DUAL));
        Recursos.agregarBotonBarraTitulo(this, "Sensibilidad",
                "Precios sombra, holguras y rangos de la solución óptima", this::mostrarSensibilidad);
        Recursos.envolverEnFondoAzul(this);
        Recursos.modernizarVentana(this);
    }

    private void armarVentana() {
        setTitle("Simplex Revisado");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setPreferredSize(new Dimension(960, 680));
        setMinimumSize(new Dimension(712, 460));

        lblPaso.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnAnterior.addActionListener(e -> mostrarPaso(pasoActual - 1));
        btnSiguiente.addActionListener(e -> mostrarPaso(pasoActual + 1));
        JPanel nav = new JPanel(new BorderLayout(8, 0));
        nav.setOpaque(false);
        nav.add(btnAnterior, BorderLayout.WEST);
        nav.add(lblPaso, BorderLayout.CENTER);
        nav.add(btnSiguiente, BorderLayout.EAST);

        for (JTable t : new JTable[]{tablaTablero, tablaB, tablaBinv, tablaCb}) {
            t.setEnabled(false);
            t.setFont(new Font("Consolas", Font.PLAIN, 13));
            t.setRowHeight(26);
            t.getTableHeader().setReorderingAllowed(false);
        }

        // todo en una sola columna con scroll: tablero, leyenda de bloques y matrices B, B⁻¹, Cbᵀ
        PanelAncho cuerpo = new PanelAncho();
        cuerpo.setLayout(new BoxLayout(cuerpo, BoxLayout.Y_AXIS));
        cuerpo.setOpaque(false);
        cuerpo.add(lblTituloTablero);
        cuerpo.add(conEncabezado(tablaTablero));
        cuerpo.add(Box.createVerticalStrut(8));
        cuerpo.add(leyenda());
        cuerpo.add(Box.createVerticalStrut(12));

        JPanel matrices = new JPanel();
        matrices.setLayout(new BoxLayout(matrices, BoxLayout.X_AXIS));
        matrices.setOpaque(false);
        matrices.setAlignmentX(Component.LEFT_ALIGNMENT);
        matrices.add(bloqueMatriz(lblMatrizB, tablaB));
        matrices.add(Box.createHorizontalStrut(24));
        matrices.add(bloqueMatriz("B⁻¹", tablaBinv));
        matrices.add(Box.createHorizontalStrut(24));
        matrices.add(bloqueMatriz("Cbᵀ", tablaCb));
        matrices.add(Box.createHorizontalGlue());
        cuerpo.add(matrices);

        JScrollPane scroll = new JScrollPane(cuerpo);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        txtResultado.setEditable(false);
        txtResultado.setLineWrap(true);
        txtResultado.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JScrollPane scrollResultado = new JScrollPane(txtResultado);
        scrollResultado.setPreferredSize(new Dimension(100, 130));

        JPanel contenido = new JPanel(new BorderLayout(0, 8));
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contenido.add(nav, BorderLayout.NORTH);
        contenido.add(scroll, BorderLayout.CENTER);
        contenido.add(scrollResultado, BorderLayout.SOUTH);
        setContentPane(contenido);
        pack();
    }

    private static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l.setForeground(Tema.acentoTexto());
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    /** Tabla con su encabezado, sin scroll propio (el scroll es el de toda la ventana). */
    private static JPanel conEncabezado(JTable t) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createLineBorder(Tema.borde()));
        p.add(t.getTableHeader(), BorderLayout.NORTH);
        p.add(t, BorderLayout.CENTER);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    private static JPanel bloqueMatriz(String nombre, JTable t) {
        return bloqueMatriz(titulo(nombre), t);
    }

    private static JPanel bloqueMatriz(JLabel l, JTable t) {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getMaximumSize() {
                return getPreferredSize();   // cada matriz con su tamaño, alineadas arriba
            }
        };
        p.setOpaque(false);

        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        p.add(l, BorderLayout.NORTH);
        p.add(conEncabezado(t), BorderLayout.CENTER);
        p.setAlignmentY(Component.TOP_ALIGNMENT);
        return p;
    }

    /** Qué producto de matrices llena cada bloque del tablero (los colores de los apuntes). */
    private JPanel leyenda() {
        JLabel[] items = {
            lblLeyendaA,
            lblLeyendaInv,
            chipLeyenda(TableroVista.Bloque.B_INV_R, "B⁻¹·R = Sol"),
            chipLeyenda(TableroVista.Bloque.ZJ_A, "Zj de las x = Cbᵀ·B⁻¹·A"),
            lblLeyendaZjInv,
            lblLeyendaZ,
            chipLeyenda(TableroVista.Bloque.PJ, "Pj = Cj − Zj"),
        };
        JPanel p = new JPanel(new GridLayout(0, 4, 6, 6));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (JLabel l : items) {
            p.add(l);
        }
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    private static JLabel chipLeyenda(TableroVista.Bloque bloque, String texto) {
        // modernizarVentana pinta todos los JLabel con la tinta del tema: el chip es pastel, va siempre oscuro
        JLabel l = new JLabel(texto, SwingConstants.CENTER) {
            @Override
            public Color getForeground() {
                return Tema.textoSobreResaltado();
            }
        };
        l.setOpaque(true);
        l.setBackground(bloque.color);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        return l;
    }

    /**
     * Con fases, B⁻¹ vive en las columnas de la base inicial (las holguras
     * de las &lt;= y las artificiales), y los excesos de las &gt;= quedan del
     * lado de B⁻¹·A: son columnas originales (−1) multiplicadas por B⁻¹.
     */
    private void actualizarTextosFases(boolean conFases) {
        lblTituloTablero.setText(conFases
                ? "Tablero = B⁻¹ · [ A | s | A | R ]  —  dos fases"
                : "Tablero = B⁻¹ · [ A | I | R ]");
        lblLeyendaA.setText(conFases ? "B⁻¹·A  (columnas de las x y los excesos)" : "B⁻¹·A  (columnas de las x)");
        lblLeyendaInv.setText(conFases ? "B⁻¹  (holguras s de las <= y artificiales A)" : "B⁻¹  (columnas de las s)");
        lblLeyendaZjInv.setText(conFases ? "Zj de la base inicial = Cbᵀ·B⁻¹" : "Zj de las s = Cbᵀ·B⁻¹");
        lblLeyendaZ.setText(conFases ? "Z (W en la fase I) = Cbᵀ·B⁻¹·R" : "Z = Cbᵀ·B⁻¹·R");
        lblMatrizB.setText(conFases ? "B  (columnas de [A | s | A] de la base)" : "B  (columnas de [A | I] de la base)");
    }

    @Override
    public void setNombresVariables(MapeoVariables mapeo) {
        this.mapeo = mapeo;
    }

    @Override
    public void setPresentacionProblema(PresentacionProblema presentacion) {
        this.presentacion = presentacion;
        this.presentacion.instalarTooltip(txtResultado);
        this.presentacion.instalarTooltip(lblPaso);
    }

    @Override
    public void resolver(String FO, String[] R, String tipo) {
        calculos(FO, R, tipo);
    }

    @Override
    public void mostrar() {
        setVisible(true);
    }

    /** Lee el problema (mismas reglas que el Simplex) y lo resuelve con matrices. */
    public void calculos(String FO, String[] R, String tipo) {
        ParserLP.validarVariablesCompletas(FO, R);
        esMin = tipo != null && tipo.trim().equalsIgnoreCase("Min");
        String foLimpia = FO.replaceAll("\\s+", "");

        Matcher mfo = Pattern.compile("x(\\d+)", Pattern.CASE_INSENSITIVE).matcher(foLimpia);
        TreeSet<Integer> idxs = new TreeSet<>();
        while (mfo.find()) {
            idxs.add(Integer.parseInt(mfo.group(1)));
        }
        if (idxs.isEmpty()) {
            throw new IllegalArgumentException("No se encontraron variables (x1, x2, ...) en la función objetivo.");
        }
        List<Integer> ordered = new ArrayList<>(idxs);
        numVars = ordered.size();

        Map<Integer, String> foCoefs = PrincipalPage.parseCoefficientsMap(foLimpia);
        c = new double[numVars];
        for (int k = 0; k < numVars; k++) {
            c[k] = parseNum(foCoefs.getOrDefault(ordered.get(k), "0"));
        }

        int m = R.length;
        A = new double[m][numVars];
        b = new double[m];
        String[] operadores = new String[m];
        for (int i = 0; i < m; i++) {
            String[] partes = PrincipalPage.parseRestriction(R[i]);
            operadores[i] = partes[1];
            b[i] = parseNum(partes[2]);
            Map<Integer, String> coefs = PrincipalPage.parseCoefficientsMap(partes[0]);
            for (int k = 0; k < numVars; k++) {
                A[i][k] = parseNum(coefs.getOrDefault(ordered.get(k), "0"));
            }
        }

        this.operadores = operadores;
        resultado = SimplexRevisado.resolver(c, A, b, operadores, esMin);

        // Los nombres salen de las columnas que armó el motor: con un lado derecho negativo
        // una <= se invierte a >= y lleva exceso y artificial (no se puede deducir del operador escrito).
        nombres = new String[resultado.tipoColumna.length];
        for (int k = 0; k < numVars; k++) {
            nombres[k] = presentacion.nombreVariable(mapeo.nombreDe(ordered.get(k)));
        }
        for (int j = numVars; j < nombres.length; j++) {
            int r = resultado.restriccionDeColumna[j];
            String prefijo = resultado.tipoColumna[j] == SimplexRevisado.TipoColumna.ARTIFICIAL ? "A" : "s";
            nombres[j] = presentacion.nombreAuxiliar(prefijo, r + 1, r);
        }
        actualizarTextosFases(resultado.conFases());

        // B⁻¹·[A | I | R] de cada iteración
        cuerpos.clear();
        for (SimplexRevisado.Iteracion it : resultado.iteraciones) {
            double[][] t = new double[m][nombres.length + 1];
            for (int j = 0; j < nombres.length; j++) {
                double[] col = Matrices.porVector(it.Binv, Matrices.columna(resultado.aEstandar, j));
                for (int i = 0; i < m; i++) {
                    t[i][j] = col[i];
                }
            }
            for (int i = 0; i < m; i++) {
                t[i][nombres.length] = it.xB[i];
            }
            cuerpos.add(t);
        }

        StringBuilder sb = new StringBuilder();
        if (resultado.infactible) {
            sb.append("El problema no tiene solución factible: una variable artificial quedó positiva al terminar la fase I.");
        } else if (resultado.noAcotado) {
            sb.append("El problema no tiene solución acotada (unbounded): la variable que entra puede crecer sin límite.");
        } else {
            sb.append("Solución óptima: \n");
            for (int k = 0; k < numVars; k++) {
                sb.append(nombres[k]).append(" = ").append(fmt(resultado.solucion[k])).append("\n");
            }
            sb.append("Z = ").append(fmt(resultado.z));
        }
        resultadoTexto = sb.toString();
        mostrarPaso(0);
    }

    private void mostrarPaso(int idx) {
        if (resultado == null || idx < 0 || idx >= resultado.iteraciones.size()) {
            return;
        }
        pasoActual = idx;
        SimplexRevisado.Iteracion it = resultado.iteraciones.get(idx);
        int total = resultado.iteraciones.size();
        int m = b.length;
        int cols = nombres.length;
        double[][] t = cuerpos.get(idx);

        // Cj de la fase: en la fase I, Min W = ΣAᵢ (1 en las artificiales, 0 en el resto);
        // en la fase II (o sin fases), los coeficientes del usuario. En la fase II las
        // artificiales ya no participan: su Cj, Zj y Pj se muestran como "—".
        boolean faseI = it.fase == 1;
        double[] cj = new double[cols];
        boolean[] fuera = new boolean[cols];
        boolean[] enBaseInicial = new boolean[cols];
        for (int col : resultado.baseInicial) {
            enBaseInicial[col] = true;
        }
        for (int j = 0; j < cols; j++) {
            boolean artificial = resultado.tipoColumna[j] == SimplexRevisado.TipoColumna.ARTIFICIAL;
            if (faseI) {
                cj[j] = artificial ? 1 : 0;
            } else {
                cj[j] = j < numVars ? c[j] : 0;
                fuera[j] = artificial;
            }
        }

        TableroVista.Datos d = new TableroVista.Datos();
        d.variables = nombres.clone();
        d.tooltips = presentacion.tooltipsTablero();
        d.cj = new String[cols];
        d.bloqueColumna = new TableroVista.Bloque[cols];
        for (int j = 0; j < cols; j++) {
            d.cj[j] = fuera[j] ? "—" : fmt(cj[j]);
            // B⁻¹ está en las columnas de la base inicial; lo demás es B⁻¹ por una columna original
            d.bloqueColumna[j] = enBaseInicial[j] ? TableroVista.Bloque.B_INV : TableroVista.Bloque.B_INV_A;
        }
        d.cb = new String[m];
        d.xb = new String[m];
        d.cuerpo = new String[m][cols];
        d.sol = new String[m];
        double[] zj = new double[cols];
        double z = 0;
        for (int i = 0; i < m; i++) {
            double cb = cj[it.base[i]];
            d.cb[i] = fmt(cb);
            d.xb[i] = nombres[it.base[i]];
            for (int j = 0; j < cols; j++) {
                d.cuerpo[i][j] = fmt(t[i][j]);
                zj[j] += cb * t[i][j];
            }
            d.sol[i] = fmt(t[i][cols]);
            z += cb * t[i][cols];
        }
        d.zj = new String[cols];
        d.pj = new String[cols];
        for (int j = 0; j < cols; j++) {
            d.zj[j] = fuera[j] ? "—" : fmt(zj[j]);
            d.pj[j] = fuera[j] ? "—" : fmt(cj[j] - zj[j]);
        }
        d.z = fmt(z);

        String info;
        if (it.optima && faseI) {
            info = resultado.infactible
                    ? "Fin de la fase I: W > 0, alguna Ai sigue positiva — no hay solución factible"
                    : "Fin de la fase I: W = 0" + textoCambiosFaseI(it) + "; sigue la fase II";
        } else if (it.optima) {
            info = esMin ? "Óptimo: todos los Pj ≥ 0" : "Óptimo: todos los Pj ≤ 0";
        } else {
            d.colPivote = it.entra;
            d.theta = new String[m];
            for (int i = 0; i < m; i++) {
                d.theta[i] = Double.isNaN(it.razones[i]) ? "—" : fmt(it.razones[i]);
            }
            if (it.noAcotado) {
                info = "Entra " + nombres[it.entra] + ": ningún θ válido, no acotado";
            } else {
                d.filaPivote = it.filaSale;
                info = "Entra " + nombres[it.entra] + ", sale " + nombres[it.base[it.filaSale]];
            }
        }
        if (idx > 0) {
            double[][] anterior = cuerpos.get(idx - 1);
            d.cambio = new boolean[m][cols + 1];
            for (int i = 0; i < m; i++) {
                for (int j = 0; j <= cols; j++) {
                    d.cambio[i][j] = Math.abs(t[i][j] - anterior[i][j]) > 1e-6;
                }
            }
        }
        TableroVista.mostrar(tablaTablero, d);

        if (it.fase > 0 && !(faseI && it.optima)) { // el fin de la fase I ya lo dice
            info = (faseI ? "Fase I — " : "Fase II — ") + info;
        }

        // B, B⁻¹ y Cbᵀ de esta iteración
        String[] nombresBase = new String[m];
        String[] holguras = new String[m]; // columnas de la base inicial: donde se lee B⁻¹
        for (int i = 0; i < m; i++) {
            nombresBase[i] = nombres[it.base[i]];
            holguras[i] = nombres[resultado.baseInicial[i]];
        }
        llenarMatriz(tablaB, nombresBase, it.B, null);
        llenarMatriz(tablaBinv, holguras, it.Binv, TableroVista.Bloque.B_INV.color);
        double[][] cbFila = {new double[m]};
        for (int i = 0; i < m; i++) {
            cbFila[0][i] = cj[it.base[i]];
        }
        llenarMatriz(tablaCb, nombresBase, cbFila, null);

        lblPaso.setText("Tablero " + (idx + 1) + " de " + total + "  —  " + info);
        btnAnterior.setEnabled(idx > 0);
        btnSiguiente.setEnabled(idx < total - 1);
        txtResultado.setText(textoPaso(it, idx, total));
        getContentPane().revalidate();
        getContentPane().repaint();
    }

    private static void llenarMatriz(JTable t, String[] encabezado, double[][] M, Color fondo) {
        Object[][] celdas = new Object[M.length][encabezado.length];
        for (int i = 0; i < M.length; i++) {
            for (int j = 0; j < encabezado.length; j++) {
                celdas[i][j] = fmt(M[i][j]);
            }
        }
        t.setModel(new DefaultTableModel(celdas, encabezado) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component comp = super.getTableCellRendererComponent(table, value, false, false, row, column);
                setHorizontalAlignment(CENTER);
                comp.setBackground(fondo != null ? fondo : Tema.campo());
                comp.setForeground(fondo != null ? Tema.textoSobreResaltado() : Tema.tinta());
                return comp;
            }
        });
        // matriz chica: cada columna con el ancho de su encabezado (antes 64 fijos cortaban
        // "A1 · Artificial" o los nombres personalizados), al menos 64 para los números
        int ancho = AjusteColumnas.ajustar(t);
        for (int j = 0; j < encabezado.length; j++) {
            javax.swing.table.TableColumn columna = t.getColumnModel().getColumn(j);
            if (columna.getPreferredWidth() < 64) {
                ancho += 64 - columna.getPreferredWidth();
                columna.setMinWidth(64);
                columna.setPreferredWidth(64);
            }
        }
        t.setPreferredScrollableViewportSize(new Dimension(ancho, t.getRowHeight() * M.length));
        t.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        t.getTableHeader().setPreferredSize(new Dimension(ancho, 26));
    }

    /** ", sale A2 (en 0) y entra x1" por cada artificial que se cambió al terminar la fase I. */
    private String textoCambiosFaseI(SimplexRevisado.Iteracion it) {
        StringBuilder sb = new StringBuilder();
        for (int[] cambio : it.cambiosAlTerminarFaseI) {
            sb.append(", sale ").append(nombres[cambio[0]]).append(" (en 0) y entra ").append(nombres[cambio[1]]);
        }
        return sb.toString();
    }

    private String textoPaso(SimplexRevisado.Iteracion it, int idx, int total) {
        double[] sol = new double[numVars];
        boolean artificialPositiva = false;
        for (int r = 0; r < it.base.length; r++) {
            if (it.base[r] < numVars) {
                sol[it.base[r]] = it.xB[r];
            }
            artificialPositiva |= resultado.tipoColumna[it.base[r]] == SimplexRevisado.TipoColumna.ARTIFICIAL
                    && it.xB[r] > 1e-9;
        }
        StringBuilder sb = new StringBuilder("Tablero ").append(idx + 1).append(" de ").append(total);
        if (it.fase > 0) {
            sb.append(it.fase == 1 ? " (fase I)" : " (fase II)");
        }
        sb.append(":\n");
        for (int k = 0; k < numVars; k++) {
            sb.append(nombres[k]).append(" = ").append(fmt(sol[k])).append("\n");
        }
        if (it.fase == 1) {
            // la fase I minimiza W = ΣAᵢ; el Z interno es el de maximizar −W
            sb.append("W = ΣAi = ").append(fmt(-it.z)).append("\n");
            sb.append("Factible: ").append(artificialPositiva ? "No — ∃ Ai > 0" : "Sí").append("\n");
            sb.append("Óptimo: No — ").append(resultado.infactible && it.optima
                    ? "el problema no tiene solución factible" : "falta la fase II");
            return sb.toString();
        }
        sb.append("Z = ").append(fmt(it.z)).append("\n");
        if (it.noAcotado) {
            sb.append("No acotado: Z puede mejorar sin límite");
        } else {
            sb.append("Óptimo: ").append(it.optima ? "Sí" : Recursos.motivoNoOptimo(esMin));
        }
        return sb.toString();
    }

    /**
     * Sensibilidad de la solución óptima, o null si no se puede analizar.
     * Se analiza en forma &lt;= como la escribió el usuario (las &gt;=
     * multiplicadas por −1, ver AnalisisSensibilidad con filas negadas). En
     * esa forma, la s de la restricción j (holgura o exceso) es su holgura,
     * columna numVars + j, esté en la fila de la base que esté. No hay
     * equivalente para una = ni para una artificial que terminó en la base.
     */
    @Override
    public AnalisisSensibilidad analisisSensibilidad() {
        if (resultado == null || resultado.noAcotado || resultado.infactible) {
            return null;
        }
        int m = b.length;
        double[][] sensA = new double[m][numVars];
        double[] sensB = new double[m];
        boolean[] negada = new boolean[m];
        for (int i = 0; i < m; i++) {
            String op = operadores[i].trim();
            if ("=".equals(op)) {
                return null;
            }
            negada[i] = ">=".equals(op);
            for (int k = 0; k < numVars; k++) {
                sensA[i][k] = negada[i] ? -A[i][k] : A[i][k];
            }
            sensB[i] = negada[i] ? -b[i] : b[i];
        }
        int[] base = new int[m];
        for (int r = 0; r < m; r++) {
            int col = resultado.baseFinal[r];
            if (col < numVars) {
                base[r] = col;
            } else if (resultado.tipoColumna[col] != SimplexRevisado.TipoColumna.ARTIFICIAL) {
                base[r] = numVars + resultado.restriccionDeColumna[col];
            } else {
                return null;
            }
        }
        return AnalisisSensibilidad.calcular(c, sensA, sensB, esMin, base, negada);
    }

    @Override
    public String[] nombresVariablesSensibilidadIA() {
        return java.util.Arrays.copyOf(nombres, numVars);
    }

    @Override
    public String[] nombresRestriccionesSensibilidadIA() {
        String[] restricciones = new String[b.length];
        for (int i = 0; i < restricciones.length; i++) {
            restricciones[i] = presentacion.nombreRestriccion(i);
        }
        return restricciones;
    }

    private void mostrarSensibilidad(javax.swing.JButton boton) {
        AnalisisSensibilidad s = analisisSensibilidad();
        if (s == null) {
            boolean optimo = resultado != null && !resultado.noAcotado && !resultado.infactible;
            javax.swing.JOptionPane.showMessageDialog(this, optimo
                    ? "La sensibilidad no está disponible con restricciones = ni cuando una variable artificial termina en la base (en 0)."
                    : "No hay una solución óptima que analizar.",
                    "Sensibilidad", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Recursos.mostrarVentanaUnica(this, "sensibilidad", boton,
                () -> new VentanaSensibilidad(this, "Simplex Revisado", s,
                nombresVariablesSensibilidadIA(), nombresRestriccionesSensibilidadIA(),
                presentacion.tooltipsVariables()));
    }

    private static double parseNum(String s) {
        if (s == null || s.isEmpty()) {
            return 0;
        }
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static String fmt(double v) {
        return FormatoNumero.fmt(v);
    }

    /** Ocupa el ancho de la ventana, salvo que el tablero sea más ancho (ahí aparece el scroll horizontal). */
    private static final class PanelAncho extends JPanel implements Scrollable {

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle r, int orientacion, int direccion) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle r, int orientacion, int direccion) {
            return 160;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return getParent() != null && getParent().getWidth() > getPreferredSize().width;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
