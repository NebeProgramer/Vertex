package com.mycompany.problema.programacion.lineal;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import javax.swing.Icon;
import javax.swing.JLabel;

/**
 * Colorimetría de Vertex en un solo lugar: cada resaltado de los tableros
 * tiene un SIGNIFICADO (pivote, cambio, óptimo...), un color normal, un color
 * apto para daltonismo y un símbolo.
 *
 * - La paleta normal es exactamente la de siempre (la tabla del README).
 * - La paleta para daltonismo (Ajustes › Accesibilidad) se basa en la paleta
 *   de Okabe-Ito, aclarada para fondo de celda: sus colores se distinguen con
 *   deuteranopia, protanopia y tritanopia. El significado no cambia.
 * - Con "Símbolos en los tableros", la celda lleva además un símbolo dibujado
 *   a mano (no depende de que la fuente tenga ✓ o ▲).
 *
 * El color de la colorimetría no cambia con el tema ni con la marca de una
 * edición institucional: el texto encima va con Tema.textoSobreResaltado().
 */
public final class Colorimetria {

    /** Forma del símbolo que acompaña al color. */
    enum Simbolo {
        NINGUNO, CIRCULO, CIRCULO_VACIO, TRIANGULO_ARRIBA, TRIANGULO_ABAJO, MAS, MENOS, CHULO, EQUIS, ASTERISCO
    }

    public enum Significado {
        /** Pivote o elemento causante (Simplex, Big M, Revisado, Dual; θ del Húngaro). */
        PIVOTE("Naranja", new Color(255, 176, 120), "Naranja", new Color(240, 182, 90), Simbolo.CIRCULO),
        /** Celda que entra a la base (Costos Duales). */
        ENTRA("Naranja", new Color(255, 176, 120), "Naranja", new Color(240, 182, 90), Simbolo.TRIANGULO_ARRIBA),
        /** Fila que sale / columna que entra, o celdas cubiertas por líneas (Húngaro). */
        INFLUENCIA("Amarillo", new Color(255, 255, 170), "Amarillo", new Color(248, 238, 150), Simbolo.NINGUNO),
        /** Cambió respecto al tablero anterior. */
        CAMBIO("Verde claro", new Color(200, 255, 200), "Azul cielo", new Color(170, 215, 245), Simbolo.ASTERISCO),
        /** Ceros candidatos a asignación (Húngaro). */
        CANDIDATO("Verde claro", new Color(200, 255, 200), "Azul cielo", new Color(170, 215, 245), Simbolo.CIRCULO_VACIO),
        /** Suma θ en el circuito (Costos Duales). */
        SUMA_THETA("Verde claro", new Color(200, 255, 200), "Azul cielo", new Color(170, 215, 245), Simbolo.MAS),
        /** Resta θ en el circuito (Costos Duales). */
        RESTA_THETA("Rojo", new Color(255, 190, 190), "Morado", new Color(232, 186, 214), Simbolo.MENOS),
        /** Resultado óptimo (asignación final, punto o base óptima). Texto blanco encima. */
        OPTIMO("Verde bosque", new Color(40, 150, 70), "Azul", new Color(0, 114, 178), Simbolo.CHULO),
        /** Factible pero no óptimo (Numérico, Gráfico). */
        FACTIBLE("Verde lima", new Color(200, 230, 110), "Verde azulado", new Color(160, 225, 205), Simbolo.CIRCULO_VACIO),
        /** No factible (Numérico). */
        NO_FACTIBLE("Rojo", new Color(255, 190, 190), "Morado", new Color(232, 186, 214), Simbolo.EQUIS);

        private final String nombreNormal;
        private final Color normal;
        private final String nombreDaltonismo;
        private final Color daltonismo;
        final Simbolo simbolo;

        Significado(String nombreNormal, Color normal, String nombreDaltonismo, Color daltonismo, Simbolo simbolo) {
            this.nombreNormal = nombreNormal;
            this.normal = normal;
            this.nombreDaltonismo = nombreDaltonismo;
            this.daltonismo = daltonismo;
            this.simbolo = simbolo;
        }

        /** Color de la paleta elegida en Ajustes. */
        public Color color() {
            return Ajustes.paletaDaltonismo() ? daltonismo : normal;
        }

        Color color(boolean paletaDaltonismo) {
            return paletaDaltonismo ? daltonismo : normal;
        }

        /** Nombre del color en la paleta elegida ("Verde claro" o "Azul cielo"). */
        public String nombre() {
            return Ajustes.paletaDaltonismo() ? nombreDaltonismo : nombreNormal;
        }

        /** Texto encima: blanco sobre el color oscuro del óptimo, oscuro sobre los pastel. */
        public Color texto() {
            return this == OPTIMO ? Color.WHITE : Tema.textoSobreResaltado();
        }
    }

    private Colorimetria() {
    }

    /**
     * Pinta una celda (o etiqueta) con el significado: fondo, color del texto y,
     * si el usuario lo pidió, el símbolo a la izquierda del texto. Con
     * {@code null} deja la celda sin resaltado y quita el símbolo.
     */
    public static void aplicar(JLabel celda, Significado s) {
        if (s == null) {
            celda.setIcon(null);
            return;
        }
        celda.setBackground(s.color());
        celda.setForeground(s.texto());
        celda.setIcon(Ajustes.simbolosColorimetria() ? icono(s.simbolo, s.texto()) : null);
    }

    /** Pone (o quita) solo el símbolo, sin tocar el color: p. ej. ▼ en la fila que sale. */
    static void simbolo(JLabel celda, Simbolo simbolo, Color color) {
        celda.setIcon(Ajustes.simbolosColorimetria() && simbolo != Simbolo.NINGUNO ? icono(simbolo, color) : null);
    }

    /** Icono de 10 px con la forma del símbolo, en el color dado. */
    static Icon icono(Simbolo simbolo, Color color) {
        return simbolo == Simbolo.NINGUNO ? null : new IconoSimbolo(simbolo, color);
    }

    /**
     * Ajusta el texto de un tooltip/ayuda de colorimetría a la paleta y los
     * símbolos elegidos: cambia los nombres de los colores (y sus emoji) por
     * los de la paleta para daltonismo y agrega la leyenda de símbolos.
     */
    public static String ayuda(String html) {
        if (html == null) {
            return null;
        }
        String r = html;
        if (Ajustes.paletaDaltonismo()) {
            // orden: primero los nombres compuestos
            r = r.replace("&#128994; Verde:", "&#128309; Azul cielo:") // "Verde" a secas = verde claro
                    .replace("&#127811;", "&#128311;")   // hoja (verde lima) → rombo azul
                    .replace("Verde claro", "Azul cielo").replace("Verde bosque", "Azul")
                    .replace("Verde lima", "Verde azulado").replace("Rojo", "Morado")
                    .replace("&#128994;", "&#128309;")   // círculo verde → azul
                    .replace("&#127795;", "&#128998;")   // árbol (verde bosque) → cuadro azul
                    .replace("&#128992;&#65039;", "&#128995;") // rojo → morado
                    .replace("&#128308;", "&#128995;");
        }
        if (Ajustes.simbolosColorimetria()) {
            String leyenda = "<br><b>Símbolos:</b> &#9679; pivote o causante · &#9650; entra · &#9660; sale · "
                    + "* cambió · &#9675; candidato o factible · + suma &theta; · &minus; resta &theta; · "
                    + "&#10003; óptimo · &#10007; no factible";
            r = r.contains("</html>") ? r.replace("</html>", leyenda + "</html>") : r + leyenda;
        }
        return r;
    }

    /** Símbolo dibujado con formas (no con caracteres): se ve igual con cualquier fuente. */
    private static final class IconoSimbolo implements Icon {

        private static final int LADO = 10;
        private final Simbolo simbolo;
        private final Color color;

        IconoSimbolo(Simbolo simbolo, Color color) {
            this.simbolo = simbolo;
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return LADO + 2;
        }

        @Override
        public int getIconHeight() {
            return LADO;
        }

        @Override
        public void paintIcon(Component c, Graphics g0, int x, int y) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.translate(x, y);
            g.setColor(color);
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            double m = LADO / 2.0;
            switch (simbolo) {
                case CIRCULO:
                    g.fill(new Ellipse2D.Double(1, 1, LADO - 2, LADO - 2));
                    break;
                case CIRCULO_VACIO:
                    g.draw(new Ellipse2D.Double(1.5, 1.5, LADO - 3, LADO - 3));
                    break;
                case TRIANGULO_ARRIBA:
                    g.fill(triangulo(true));
                    break;
                case TRIANGULO_ABAJO:
                    g.fill(triangulo(false));
                    break;
                case MAS:
                    g.draw(new Line2D.Double(1, m, LADO - 1, m));
                    g.draw(new Line2D.Double(m, 1, m, LADO - 1));
                    break;
                case MENOS:
                    g.draw(new Line2D.Double(1, m, LADO - 1, m));
                    break;
                case CHULO:
                    Path2D chulo = new Path2D.Double();
                    chulo.moveTo(1, m);
                    chulo.lineTo(m - 1, LADO - 2);
                    chulo.lineTo(LADO - 1, 1.5);
                    g.draw(chulo);
                    break;
                case EQUIS:
                    g.draw(new Line2D.Double(1.5, 1.5, LADO - 1.5, LADO - 1.5));
                    g.draw(new Line2D.Double(1.5, LADO - 1.5, LADO - 1.5, 1.5));
                    break;
                case ASTERISCO:
                    for (int k = 0; k < 3; k++) {
                        double a = Math.PI / 3 * k + Math.PI / 2;
                        g.draw(new Line2D.Double(m - Math.cos(a) * 4, m - Math.sin(a) * 4,
                                m + Math.cos(a) * 4, m + Math.sin(a) * 4));
                    }
                    break;
                default:
                    break;
            }
            g.dispose();
        }

        private static Path2D triangulo(boolean arriba) {
            Path2D t = new Path2D.Double();
            if (arriba) {
                t.moveTo(LADO / 2.0, 1);
                t.lineTo(LADO - 1, LADO - 1);
                t.lineTo(1, LADO - 1);
            } else {
                t.moveTo(1, 1);
                t.lineTo(LADO - 1, 1);
                t.lineTo(LADO / 2.0, LADO - 1);
            }
            t.closePath();
            return t;
        }
    }
}
