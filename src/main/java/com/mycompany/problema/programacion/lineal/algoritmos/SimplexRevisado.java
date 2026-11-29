package com.mycompany.problema.programacion.lineal.algoritmos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Método Simplex Revisado: en lugar de pivotear toda la tabla, en cada
 * iteración trabaja con tres datos del problema —A (coeficientes, ya en
 * forma estándar con holguras), R (lado derecho) y c (objetivo)— y con la
 * matriz B formada por las columnas de A de las variables básicas:
 *
 *   x_B = B⁻¹·R          valores de las variables básicas
 *   π   = c_B·B⁻¹        multiplicadores (precios duales)
 *   c̄_j = c_j − π·a_j    costos reducidos: entra la de mayor c̄_j > 0
 *   d   = B⁻¹·a_q        columna de la que entra: sale la de razón mínima
 *
 * Mismos requisitos que el Simplex de tabla: restricciones &lt;= con lado
 * derecho &gt;= 0 (la base inicial son las holguras). Internamente siempre
 * maximiza; un problema Min se resuelve maximizando −c y negando Z.
 *
 * Clase sin Swing: la ventana MetodoSimplexRevisado solo muestra lo que
 * calcula aquí, y los tests la prueban directamente.
 */
public final class SimplexRevisado {

    private static final double EPS = 1e-9;
    private static final int ITERACIONES_MAX = 200;

    private SimplexRevisado() {
    }

    /** Una iteración completa, con todas las matrices que se muestran en pantalla. */
    public static final class Iteracion {

        /** Índice (columna de A estándar) de cada variable básica, por fila. */
        public int[] base;
        public double[][] B;
        public double[][] Binv;
        public double[] xB;
        public double[] cB;
        public double[] pi;
        /** c̄_j para todas las columnas (0 en las básicas). */
        public double[] costosReducidos;
        /** Columna que entra, o -1 si esta iteración ya es óptima. */
        public int entra = -1;
        /** d = B⁻¹·a_entra (null si no entra nadie). */
        public double[] d;
        /** x_B[i] / d[i] para d[i] &gt; 0; NaN donde no aplica. */
        public double[] razones;
        /** Fila de la base que sale, o -1 (óptimo o no acotado). */
        public int filaSale = -1;
        /** Z con el signo del usuario (ya negado si es Min). */
        public double z;
        public boolean optima;
        public boolean noAcotado;
        /**
         * 0 = problema sin artificiales (todo &lt;=), resuelto como siempre;
         * 1 = fase I (minimizar W = ΣAᵢ); 2 = fase II (el objetivo del usuario).
         * En la fase I, {@link #z} es el Z interno de maximizar −W: W = −z.
         */
        public int fase;
        /**
         * Solo en el último tablero de la fase I: artificiales que quedaron en
         * la base valiendo 0 y se cambiaron antes de la fase II, como pares
         * {columna que sale, columna que entra}. Vacío si no hubo.
         */
        public int[][] cambiosAlTerminarFaseI = new int[0][];
    }

    /** Qué es cada columna de {@link Resultado#aEstandar}. */
    public enum TipoColumna {
        DECISION,
        /** +1 en su restricción (&lt;=). */
        HOLGURA,
        /** −1 en su restricción (&gt;=). */
        EXCESO,
        ARTIFICIAL
    }

    public static final class Resultado {

        public final List<Iteracion> iteraciones;
        /** Valores de las n variables de decisión. */
        public final double[] solucion;
        public final double z;
        public final int[] baseFinal;
        public final boolean noAcotado;
        public final boolean infactible;
        /** [A | I]: m filas, n + m columnas (decisión y holguras); con fases, [A | s | A] ya con lados derechos ≥ 0. */
        public final double[][] aEstandar;
        /** Costos internos (maximización): c, o −c si el problema es Min; holguras con 0. */
        public final double[] cInterno;
        /** Tipo de cada columna de aEstandar. */
        public final TipoColumna[] tipoColumna;
        /** Restricción (índice base cero) de cada columna auxiliar; −1 en las de decisión. */
        public final int[] restriccionDeColumna;
        /** Columna que forma la identidad inicial en cada fila (holgura o artificial): ahí vive B⁻¹. */
        public final int[] baseInicial;
        /**
         * Filas multiplicadas por −1 al leerlas porque su lado derecho era
         * negativo (una &lt;= pasa a &gt;= y al revés).
         */
        public final boolean[] filaInvertida;

        Resultado(List<Iteracion> iteraciones, double[] solucion, double z, int[] baseFinal,
                boolean noAcotado, boolean infactible, double[][] aEstandar, double[] cInterno,
                TipoColumna[] tipoColumna, int[] restriccionDeColumna, int[] baseInicial, boolean[] filaInvertida) {
            this.iteraciones = Collections.unmodifiableList(iteraciones);
            this.solucion = solucion;
            this.z = z;
            this.baseFinal = baseFinal;
            this.noAcotado = noAcotado;
            this.infactible = infactible;
            this.aEstandar = aEstandar;
            this.cInterno = cInterno;
            this.tipoColumna = tipoColumna;
            this.restriccionDeColumna = restriccionDeColumna;
            this.baseInicial = baseInicial;
            this.filaInvertida = filaInvertida;
        }

        /** true si se resolvió en dos fases (había &gt;= o =). */
        public boolean conFases() {
            for (TipoColumna t : tipoColumna) {
                if (t == TipoColumna.ARTIFICIAL) {
                    return true;
                }
            }
            return false;
        }
    }

    /**
     * @param c     coeficientes de Z de las n variables de decisión, como los escribió el usuario
     * @param A     m × n coeficientes de las restricciones (todas &lt;=)
     * @param b     lados derechos (todos &gt;= 0)
     * @param esMin true si se minimiza
     */
    public static Resultado resolver(double[] c, double[][] A, double[] b, boolean esMin) {
        int m = b.length;
        int n = c.length;
        for (double bi : b) {
            if (bi < -EPS) {
                throw new IllegalArgumentException("El Simplex Revisado parte de las holguras como base:"
                        + " necesita lados derechos >= 0 (para uno negativo usa Simplex Dual).");
            }
        }
        double[][] a = estandar(A, m, n);
        double[] cI = new double[n + m];
        for (int j = 0; j < n; j++) {
            cI[j] = esMin ? -c[j] : c[j];
        }

        int[] base = new int[m];
        for (int i = 0; i < m; i++) {
            base[i] = n + i; // base inicial: holguras (B = I)
        }

        List<Iteracion> iteraciones = new ArrayList<>();
        boolean noAcotado = false;
        for (int k = 0; k < ITERACIONES_MAX; k++) {
            Iteracion it = calcularIteracion(a, b, cI, base, esMin);
            iteraciones.add(it);
            if (it.optima) {
                break;
            }
            if (it.noAcotado) {
                noAcotado = true;
                break;
            }
            base = base.clone();
            base[it.filaSale] = it.entra;
        }

        Iteracion ultima = iteraciones.get(iteraciones.size() - 1);
        double[] solucion = new double[n];
        for (int i = 0; i < m; i++) {
            if (ultima.base[i] < n) {
                solucion[ultima.base[i]] = ultima.xB[i];
            }
        }
        // columnas: n de decisión y una holgura por restricción, en orden; la base inicial son las holguras
        TipoColumna[] tipos = new TipoColumna[n + m];
        int[] restriccion = new int[n + m];
        int[] baseInicial = new int[m];
        for (int j = 0; j < n; j++) {
            tipos[j] = TipoColumna.DECISION;
            restriccion[j] = -1;
        }
        for (int i = 0; i < m; i++) {
            tipos[n + i] = TipoColumna.HOLGURA;
            restriccion[n + i] = i;
            baseInicial[i] = n + i;
        }
        return new Resultado(iteraciones, solucion, ultima.z, ultima.base.clone(), noAcotado, false, a, cI,
                tipos, restriccion, baseInicial, new boolean[m]);
    }

    /**
     * Simplex Revisado para restricciones &lt;=, &gt;= e =, en dos fases.
     *
     * <ol>
     *   <li>Cada fila con lado derecho negativo se multiplica por −1 (una
     *       &lt;= pasa a &gt;= y al revés), para que la base inicial sea factible.</li>
     *   <li>Si así todas quedan &lt;=, no hacen falta artificiales: se resuelve
     *       exactamente como antes, con las holguras como base y sin fase I.</li>
     *   <li>Si no, &lt;= suma una holgura s, &gt;= resta un exceso s y suma una
     *       artificial A, = suma una artificial A (en ese orden de columnas,
     *       restricción por restricción, como Big M). La base inicial son las
     *       holguras de las &lt;= y las artificiales.</li>
     *   <li>Fase I: minimizar W = ΣAᵢ (internamente, maximizar −W). Si al
     *       terminar alguna artificial sigue con valor &gt; 0, no hay solución
     *       factible. Las que siguen en la base valiendo 0 se cambian por una
     *       columna que no sea artificial; si su fila no tiene ninguna, la
     *       restricción es redundante y la artificial se queda en 0.</li>
     *   <li>Fase II: el objetivo del usuario desde esa base. Las artificiales
     *       ya no pueden entrar: si volvieran, darían una solución que no
     *       cumple las restricciones.</li>
     * </ol>
     */
    public static Resultado resolver(double[] c, double[][] A, double[] b, String[] operadores,
            boolean esMin) {
        int m = b.length;
        int n = c.length;
        if (m == 0 || operadores == null || operadores.length != m) {
            throw new IllegalArgumentException("Las restricciones y sus operadores deben tener la misma cantidad.");
        }

        // 1) lados derechos >= 0
        double[][] aa = new double[m][n];
        double[] bb = b.clone();
        String[] op = new String[m];
        boolean[] invertida = new boolean[m];
        for (int i = 0; i < m; i++) {
            System.arraycopy(A[i], 0, aa[i], 0, n);
            op[i] = operadores[i].trim();
            if (!"<=".equals(op[i]) && !">=".equals(op[i]) && !"=".equals(op[i])) {
                throw new IllegalArgumentException("Operador no reconocido: " + op[i]);
            }
            if (bb[i] < -EPS) {
                invertida[i] = true;
                bb[i] = -bb[i];
                for (int j = 0; j < n; j++) {
                    aa[i][j] = -aa[i][j];
                }
                op[i] = "<=".equals(op[i]) ? ">=" : ">=".equals(op[i]) ? "<=" : "=";
            }
        }

        // 2) sin artificiales: el Simplex Revisado de siempre
        boolean hayArtificiales = false;
        for (String o : op) {
            hayArtificiales |= !"<=".equals(o);
        }
        if (!hayArtificiales) {
            Resultado r = resolver(c, aa, bb, esMin);
            return new Resultado(r.iteraciones, r.solucion, r.z, r.baseFinal, r.noAcotado, false, r.aEstandar,
                    r.cInterno, r.tipoColumna, r.restriccionDeColumna, r.baseInicial, invertida);
        }

        // 3) columnas auxiliares, restricción por restricción
        int total = n;
        for (String o : op) {
            total += ">=".equals(o) ? 2 : 1;
        }
        double[][] a = new double[m][total];
        TipoColumna[] tipos = new TipoColumna[total];
        int[] restriccion = new int[total];
        for (int j = 0; j < n; j++) {
            tipos[j] = TipoColumna.DECISION;
            restriccion[j] = -1;
        }
        int[] base = new int[m];
        int libre = n;
        for (int i = 0; i < m; i++) {
            System.arraycopy(aa[i], 0, a[i], 0, n);
            if ("<=".equals(op[i])) {
                agregarColumna(a, tipos, restriccion, libre, i, TipoColumna.HOLGURA, 1.0);
                base[i] = libre++;
            } else {
                if (">=".equals(op[i])) {
                    agregarColumna(a, tipos, restriccion, libre++, i, TipoColumna.EXCESO, -1.0);
                }
                agregarColumna(a, tipos, restriccion, libre, i, TipoColumna.ARTIFICIAL, 1.0);
                base[i] = libre++;
            }
        }
        int[] baseInicial = base.clone();
        boolean[] puedeEntrar = new boolean[total];
        double[] faseI = new double[total];
        for (int j = 0; j < total; j++) {
            puedeEntrar[j] = tipos[j] != TipoColumna.ARTIFICIAL;
            faseI[j] = tipos[j] == TipoColumna.ARTIFICIAL ? -1.0 : 0.0; // maximizar −W
        }

        // 4) fase I
        List<Iteracion> iteraciones = new ArrayList<>();
        Iteracion ultimaFaseI = null;
        for (int k = 0; k < ITERACIONES_MAX; k++) {
            Iteracion it = calcularIteracion(a, bb, faseI, base, false, puedeEntrar);
            it.fase = 1;
            iteraciones.add(it);
            ultimaFaseI = it;
            if (it.optima || it.noAcotado) { // W >= 0: la fase I nunca es no acotada
                break;
            }
            base = base.clone();
            base[it.filaSale] = it.entra;
        }
        for (int i = 0; i < m; i++) {
            if (tipos[base[i]] == TipoColumna.ARTIFICIAL && ultimaFaseI.xB[i] > EPS) {
                return new Resultado(iteraciones, new double[n], 0, base.clone(), false, true, a, faseI,
                        tipos, restriccion, baseInicial, invertida);
            }
        }

        // artificiales que quedaron en la base valiendo 0: se cambian por una columna que no lo sea
        List<int[]> cambios = new ArrayList<>();
        base = base.clone();
        double[][] binv = ultimaFaseI.Binv;
        for (int i = 0; i < m; i++) {
            if (tipos[base[i]] != TipoColumna.ARTIFICIAL) {
                continue;
            }
            for (int j = 0; j < total; j++) {
                if (tipos[j] == TipoColumna.ARTIFICIAL || esBasica(base, j)) {
                    continue;
                }
                if (Math.abs(Matrices.punto(binv[i], Matrices.columna(a, j))) > EPS) {
                    cambios.add(new int[]{base[i], j});
                    base[i] = j;
                    binv = Matrices.inversa(baseComoMatriz(a, base));
                    break;
                }
            }
        }
        ultimaFaseI.cambiosAlTerminarFaseI = cambios.toArray(new int[0][]);

        // 5) fase II: el objetivo del usuario, sin artificiales
        double[] cI = new double[total];
        for (int j = 0; j < n; j++) {
            cI[j] = esMin ? -c[j] : c[j];
        }
        boolean noAcotado = false;
        Iteracion ultima = null;
        for (int k = 0; k < ITERACIONES_MAX; k++) {
            Iteracion it = calcularIteracion(a, bb, cI, base, esMin, puedeEntrar);
            it.fase = 2;
            iteraciones.add(it);
            ultima = it;
            if (it.optima) {
                break;
            }
            if (it.noAcotado) {
                noAcotado = true;
                break;
            }
            base = base.clone();
            base[it.filaSale] = it.entra;
        }

        double[] solucion = new double[n];
        for (int i = 0; i < m; i++) {
            if (ultima.base[i] < n) {
                solucion[ultima.base[i]] = ultima.xB[i];
            }
        }
        return new Resultado(iteraciones, solucion, ultima.z, ultima.base.clone(), noAcotado, false, a, cI,
                tipos, restriccion, baseInicial, invertida);
    }

    private static void agregarColumna(double[][] a, TipoColumna[] tipos, int[] restriccion, int col, int fila,
            TipoColumna tipo, double valor) {
        a[fila][col] = valor;
        tipos[col] = tipo;
        restriccion[col] = fila;
    }

    private static boolean esBasica(int[] base, int columna) {
        for (int b : base) {
            if (b == columna) {
                return true;
            }
        }
        return false;
    }

    private static double[][] baseComoMatriz(double[][] a, int[] base) {
        int m = base.length;
        double[][] B = new double[m][m];
        for (int i = 0; i < m; i++) {
            for (int r = 0; r < m; r++) {
                B[i][r] = a[i][base[r]];
            }
        }
        return B;
    }

    /** Todas las matrices de una iteración a partir de la base actual. */
    static Iteracion calcularIteracion(double[][] a, double[] b, double[] cI, int[] base, boolean esMin) {
        return calcularIteracion(a, b, cI, base, esMin, null);
    }

    static Iteracion calcularIteracion(double[][] a, double[] b, double[] cI, int[] base, boolean esMin,
            boolean[] puedeEntrar) {
        int m = b.length;
        int columnas = cI.length;
        Iteracion it = new Iteracion();
        it.base = base.clone();
        it.B = new double[m][m];
        for (int i = 0; i < m; i++) {
            for (int r = 0; r < m; r++) {
                it.B[i][r] = a[i][base[r]];
            }
        }
        it.Binv = Matrices.inversa(it.B);
        it.xB = Matrices.porVector(it.Binv, b);
        it.cB = new double[m];
        for (int r = 0; r < m; r++) {
            it.cB[r] = cI[base[r]];
        }
        it.pi = Matrices.vectorPor(it.cB, it.Binv);
        double zInterno = Matrices.punto(it.cB, it.xB);
        it.z = esMin ? -zInterno : zInterno;

        boolean[] esBasica = new boolean[columnas];
        for (int r : base) {
            esBasica[r] = true;
        }
        it.costosReducidos = new double[columnas];
        double mejor = EPS;
        for (int j = 0; j < columnas; j++) {
            if (esBasica[j]) {
                continue;
            }
            if (puedeEntrar != null && !puedeEntrar[j]) {
                continue;
            }
            it.costosReducidos[j] = cI[j] - Matrices.punto(it.pi, Matrices.columna(a, j));
            if (it.costosReducidos[j] > mejor) {
                mejor = it.costosReducidos[j];
                it.entra = j;
            }
        }
        if (it.entra == -1) {
            it.optima = true;
            return it;
        }

        it.d = Matrices.porVector(it.Binv, Matrices.columna(a, it.entra));
        it.razones = new double[m];
        double menor = Double.MAX_VALUE;
        for (int i = 0; i < m; i++) {
            it.razones[i] = Double.NaN;
            if (it.d[i] > EPS) {
                it.razones[i] = it.xB[i] / it.d[i];
                if (it.razones[i] < menor - EPS) {
                    menor = it.razones[i];
                    it.filaSale = i;
                }
            }
        }
        it.noAcotado = it.filaSale == -1;
        return it;
    }

    /** [A | I] con m filas y n + m columnas. */
    static double[][] estandar(double[][] A, int m, int n) {
        double[][] a = new double[m][n + m];
        for (int i = 0; i < m; i++) {
            System.arraycopy(A[i], 0, a[i], 0, n);
            a[i][n + i] = 1.0;
        }
        return a;
    }
}
