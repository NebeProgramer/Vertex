package com.mycompany.problema.programacion.lineal;

import com.mycompany.problema.programacion.lineal.parser.EtiquetasProblema;
import com.mycompany.problema.programacion.lineal.parser.MapeoVariables;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JTable;
import javax.swing.JLabel;
import javax.swing.JTextArea;

/** Vista inmutable de las etiquetas para una resolución concreta. */
public final class PresentacionProblema {

    private final EtiquetasProblema etiquetas;
    private final MapeoVariables mapeo;
    private final String[] restricciones;
    private final Map<String, String> tooltipsVariables;
    private final Map<String, String> tooltipsTablero;

    public PresentacionProblema(EtiquetasProblema etiquetas, MapeoVariables mapeo, String[] restricciones) {
        this.etiquetas = etiquetas == null ? EtiquetasProblema.vacias() : etiquetas;
        this.mapeo = mapeo == null ? MapeoVariables.identidad() : mapeo;
        this.restricciones = restricciones == null ? new String[0] : restricciones.clone();
        Map<String, String> tooltips = new LinkedHashMap<>();
        Map<String, String> tooltipsTabla = new LinkedHashMap<>();
        this.etiquetas.variables().forEach((identificador, nombre) -> {
            tooltips.put(nombre, identificador);
            tooltipsTabla.put(nombre, "Identificador interno: " + identificador);
        });
        for (int i = 0; i < this.restricciones.length; i++) {
            String operador = operadorRestriccion(i);
            if ("<=".equals(operador)) {
                tooltipsTabla.put(nombreAuxiliar("s", i + 1, i), tooltipAuxiliar("Sobrante", i));
            } else if (">=".equals(operador)) {
                tooltipsTabla.put(nombreAuxiliar("s", i + 1, i), tooltipAuxiliar("Exceso", i));
                tooltipsTabla.put(nombreAuxiliar("A", i + 1, i), tooltipAuxiliar("Artificial", i));
            } else if ("=".equals(operador)) {
                tooltipsTabla.put(nombreAuxiliar("A", i + 1, i), tooltipAuxiliar("Artificial", i));
            }
        }
        tooltipsVariables = Collections.unmodifiableMap(tooltips);
        tooltipsTablero = Collections.unmodifiableMap(tooltipsTabla);
    }

    public String nombreVariable(int indice) {
        String interno = mapeo.nombreDe(indice);
        return etiquetas.nombreVariable(interno, interno);
    }

    public String nombreVariable(String identificador) {
        return etiquetas.nombreVariable(identificador, identificador);
    }

    public String nombreRestriccion(int indice) {
        String predeterminado = "R" + (indice + 1);
        if (indice < 0 || indice >= restricciones.length) {
            return predeterminado;
        }
        return etiquetas.nombreRestriccion(restricciones[indice], predeterminado);
    }

    public String nombreAuxiliar(String prefijo, int numero, int indiceRestriccion) {
        String tipo = "A".equalsIgnoreCase(prefijo) ? "Artificial" : null;
        String operador = operadorRestriccion(indiceRestriccion);
        if (tipo == null && "<=".equals(operador)) {
            tipo = "Sobrante";
        } else if (tipo == null && ">=".equals(operador)) {
            tipo = "Exceso";
        }
        return tipo == null ? prefijo + numero : prefijo + numero + " · " + tipo;
    }

    private String operadorRestriccion(int indiceRestriccion) {
        if (indiceRestriccion < 0 || indiceRestriccion >= restricciones.length) {
            return "";
        }
        String restriccion = restricciones[indiceRestriccion];
        if (restriccion.contains("<=")) {
            return "<=";
        }
        if (restriccion.contains(">=")) {
            return ">=";
        }
        return restriccion.contains("=") ? "=" : "";
    }

    private String tooltipAuxiliar(String tipo, int indiceRestriccion) {
        String nombre = nombreRestriccion(indiceRestriccion);
        if ("Sobrante".equals(tipo)) {
            return "Holgura de «" + nombre + "»";
        }
        if ("Exceso".equals(tipo)) {
            return "Exceso de «" + nombre + "»";
        }
        return "Variable artificial asociada a «" + nombre + "»";
    }

    public Map<String, String> tooltipsVariables() {
        return tooltipsVariables;
    }

    public Map<String, String> tooltipsTablero() {
        return tooltipsTablero;
    }

    public EtiquetasProblema etiquetas() {
        return etiquetas;
    }

    public void instalarTooltip(JTextArea area) {
        area.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                int offset = area.viewToModel2D(event.getPoint());
                if (offset < 0) {
                    area.setToolTipText(null);
                    return;
                }
                try {
                    int inicio = area.getLineStartOffset(area.getLineOfOffset(offset));
                    int fin = area.getLineEndOffset(area.getLineOfOffset(offset));
                    String linea = area.getText().substring(inicio, Math.min(fin, area.getText().length()));
                    String tooltip = null;
                    for (Map.Entry<String, String> entrada : tooltipsVariables.entrySet()) {
                        int posicion = linea.indexOf(entrada.getKey());
                        if (posicion >= 0 && offset - inicio >= posicion
                                && offset - inicio < posicion + entrada.getKey().length()) {
                            tooltip = "Identificador interno: " + entrada.getValue();
                            break;
                        }
                    }
                    area.setToolTipText(tooltip);
                } catch (javax.swing.text.BadLocationException ex) {
                    area.setToolTipText(null);
                }
            }
        });
    }

    public void instalarTooltip(JLabel etiqueta) {
        etiqueta.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                String texto = etiqueta.getText();
                String tooltip = null;
                for (Map.Entry<String, String> entrada : tooltipsVariables.entrySet()) {
                    if (texto != null && texto.contains(entrada.getKey())) {
                        tooltip = "Identificador interno: " + entrada.getValue();
                        break;
                    }
                }
                etiqueta.setToolTipText(tooltip);
            }
        });
    }

    /**
     * Tooltips con el identificador interno en las celdas que muestran un
     * nombre personalizado. Envuelve el renderer que ya tiene la tabla (no lo
     * reemplaza): si no, se perdían los colores del Numérico (n_000034).
     */
    public void instalarTooltips(JTable tabla) {
        javax.swing.table.TableCellRenderer actual = tabla.getDefaultRenderer(Object.class);
        if (actual instanceof RendererTooltips) {
            actual = ((RendererTooltips) actual).base; // sin apilar envoltorios si se llama otra vez
        }
        tabla.setDefaultRenderer(Object.class, new RendererTooltips(actual, tooltipsTablero));
        instalarTooltipsEncabezados(tabla);
    }

    public void instalarTooltipsEncabezados(JTable tabla) {
        tabla.getTableHeader().addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                int columna = tabla.getTableHeader().columnAtPoint(event.getPoint());
                if (columna < 0) {
                    tabla.getTableHeader().setToolTipText(null);
                    return;
                }
                String valor = String.valueOf(tabla.getColumnModel().getColumn(columna).getHeaderValue());
                tabla.getTableHeader().setToolTipText(tooltipsTablero.get(valor));
            }
        });
    }

    /** Agrega el tooltip al componente que arma el renderer original (colores, alineación, etc.). */
    private static final class RendererTooltips implements javax.swing.table.TableCellRenderer {

        private final javax.swing.table.TableCellRenderer base;
        private final Map<String, String> tooltips;

        RendererTooltips(javax.swing.table.TableCellRenderer base, Map<String, String> tooltips) {
            this.base = base;
            this.tooltips = tooltips;
        }

        @Override
        public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean focus, int row, int column) {
            java.awt.Component component = base.getTableCellRendererComponent(
                    table, value, selected, focus, row, column);
            if (component instanceof javax.swing.JComponent) {
                ((javax.swing.JComponent) component).setToolTipText(
                        value == null ? null : tooltips.get(value.toString()));
            }
            return component;
        }
    }
}
