/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.problema.programacion.lineal;

import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

/**
 * JTextPane que detecta variables tipo "x11", "x2" (o "y1", "y2" en el
 * problema dual, ver {@link #setLetraVariable}), etc. y dibuja el
 * subíndice (los dígitos después de la x) en una fuente más pequeña y
 * desplazada hacia abajo, como notación matemática (x subíndice). En
 * cuanto aparece un caracter que no es dígito (+, -, *, <, =, espacio...)
 * vuelve al tamaño normal.
 *
 * Se usa igual que un JTextArea: getText(), addKeyListener(), etc.
 * siguen funcionando porque JTextPane también es un JTextComponent.
 */
public class SubIndiceTextPane extends JTextPane {

    private final SimpleAttributeSet normal = new SimpleAttributeSet();
    private final SimpleAttributeSet subindice = new SimpleAttributeSet();
    private boolean actualizando = false;

    public SubIndiceTextPane() {
        String familia = "Segoe UI";
        int tamNormal = 22;
        int tamSub = 12;

        setComponentOrientation(java.awt.ComponentOrientation.LEFT_TO_RIGHT);
        StyleConstants.setFontFamily(normal, familia);
        StyleConstants.setFontSize(normal, tamNormal);
        StyleConstants.setSubscript(normal, false);

        StyleConstants.setFontFamily(subindice, familia);
        StyleConstants.setFontSize(subindice, tamSub);
        StyleConstants.setSubscript(subindice, true);

        // la selección pinta toda la altura de la línea también en los subíndices (ver ResaltadoFilaCompleta)
        setHighlighter(new HighlighterFilaCompleta());

        // El tooltip genérico de este campo se quitó: ObjetiveFunction y
        // Restrictions (los dos únicos usos de esta clase) ya tienen su
        // propio tooltip específico en el "(?)" de su label — tenerlo acá
        // también hacía que apareciera al pasar el mouse por el input, que
        // es justo la interrupción que el "(?)" buscaba evitar.

        getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                programarFormato();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                programarFormato();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                // cambios de estilo, no de texto: no hacer nada (evita bucles)
            }
        });
    }

    private void programarFormato() {
        if (actualizando) {
            return;
        }
        actualizando = true;
        SwingUtilities.invokeLater(() -> {
            try {
                aplicarFormatoSubindices();
            } finally {
                actualizando = false;
            }
        });
    }

    private void aplicarFormatoSubindices() {
        StyledDocument doc = getStyledDocument();
        String texto;
        try {
            texto = doc.getText(0, doc.getLength());
        } catch (BadLocationException ex) {
            return;
        }
        javax.swing.text.Caret caret = getCaret();
        int dot = Math.min(caret.getDot(), texto.length());
        int mark = Math.min(caret.getMark(), texto.length());

        boolean enSubindice = false;
        int inicioSub = -1;

        for (int i = 0; i < texto.length(); i++) {
            char ch = texto.charAt(i);

            if (!enSubindice && Character.toLowerCase(ch) == letraVariable
                    && i + 1 < texto.length() && Character.isDigit(texto.charAt(i + 1))) {
                doc.setCharacterAttributes(i, 1, normal, true);
                enSubindice = true;
                inicioSub = i + 1;
                continue;
            }

            if (enSubindice) {
                if (Character.isDigit(ch)) {
                    continue; // se formatea de una vez al cerrar el tramo
                }
                doc.setCharacterAttributes(inicioSub, i - inicioSub, subindice, true);
                doc.setCharacterAttributes(i, 1, normal, true);
                enSubindice = false;
                continue;
            }

            doc.setCharacterAttributes(i, 1, normal, true);
        }

        if (enSubindice) {
            doc.setCharacterAttributes(inicioSub, texto.length() - inicioSub, subindice, true);
        }

        caret.setDot(dot);
        setCharacterAttributes(normal, false);
        caret.setDot(mark);
        caret.moveDot(dot);
        // lo que lee un lector de pantalla: "3 x sub 1 más 5 x sub 2", no "3x1+5x2"
        getAccessibleContext().setAccessibleDescription(descripcionHablada(texto, letraVariable));
        revalidate();
        repaint();
    }

    /** El texto como se lee en voz alta: x sub 1 1, más, menos, menor o igual... */
    static String descripcionHablada(String texto, char letra) {
        if (texto == null || texto.isBlank()) {
            return "vacío";
        }
        return texto.replaceAll("(?i)(" + letra + ")(\\d+)", "$1 sub $2 ")
                .replace("<=", " menor o igual que ").replace(">=", " mayor o igual que ")
                .replace("=", " igual a ").replace("+", " más ").replace("-", " menos ")
                .replace("\n", ". ").replaceAll("\\s+", " ").trim();
    }

    // ---- validación en vivo: subrayado ondulado en las líneas con error ----

    private final java.util.List<Object> marcasError = new java.util.ArrayList<>();
    private java.util.Map<Integer, String> erroresPorLinea = java.util.Collections.emptyMap();

    /**
     * Marca con un subrayado ondulado rojo las líneas con error (clave: número de línea desde 0)
     * y guarda el motivo para mostrarlo al pasar el mouse. Un mapa vacío quita todas las marcas.
     */
    public void setErroresPorLinea(java.util.Map<Integer, String> errores) {
        for (Object marca : marcasError) {
            getHighlighter().removeHighlight(marca);
        }
        marcasError.clear();
        erroresPorLinea = errores == null ? java.util.Collections.emptyMap() : new java.util.HashMap<>(errores);
        javax.swing.text.Element raiz = getDocument().getDefaultRootElement();
        for (java.util.Map.Entry<Integer, String> e : erroresPorLinea.entrySet()) {
            if (e.getKey() < 0 || e.getKey() >= raiz.getElementCount()) {
                continue;
            }
            javax.swing.text.Element linea = raiz.getElement(e.getKey());
            int fin = Math.max(linea.getStartOffset(), Math.min(linea.getEndOffset() - 1, getDocument().getLength()));
            try {
                marcasError.add(getHighlighter().addHighlight(linea.getStartOffset(), fin, SUBRAYADO_ERROR));
            } catch (BadLocationException ignorada) {
                // la línea cambió mientras tanto: se marca en la próxima revisión
            }
        }
        if (!erroresPorLinea.isEmpty()) {
            javax.swing.ToolTipManager.sharedInstance().registerComponent(this);
        }
        repaint();
    }

    /** Lleva el cursor al inicio de una línea (0 = la primera) y le da el foco al campo. */
    public void irALinea(int numeroLinea) {
        javax.swing.text.Element raiz = getDocument().getDefaultRootElement();
        if (numeroLinea >= 0 && numeroLinea < raiz.getElementCount()) {
            javax.swing.text.Element linea = raiz.getElement(numeroLinea);
            setCaretPosition(Math.min(linea.getEndOffset() - 1, getDocument().getLength()));
            moveCaretPosition(linea.getStartOffset());
        }
        requestFocusInWindow();
    }

    /** Número de línea (desde 0) en que está el cursor. */
    public int lineaDelCursor() {
        return getDocument().getDefaultRootElement().getElementIndex(getCaretPosition());
    }

    @Override
    public String getToolTipText(java.awt.event.MouseEvent evento) {
        if (!erroresPorLinea.isEmpty()) {
            int posicion = viewToModel2D(evento.getPoint());
            if (posicion >= 0) {
                String error = erroresPorLinea.get(getDocument().getDefaultRootElement().getElementIndex(posicion));
                if (error != null) {
                    return error;
                }
            }
        }
        return super.getToolTipText(evento);
    }

    private static final SubrayadoOndulado SUBRAYADO_ERROR = new SubrayadoOndulado();

    /** Línea en zigzag bajo el texto, como el corrector de un procesador de texto. */
    private static final class SubrayadoOndulado implements javax.swing.text.Highlighter.HighlightPainter {

        @Override
        public void paint(java.awt.Graphics g0, int p0, int p1, java.awt.Shape bounds, javax.swing.text.JTextComponent c) {
            try {
                java.awt.geom.Rectangle2D a = c.modelToView2D(p0);
                java.awt.geom.Rectangle2D b = c.modelToView2D(Math.max(p0, p1));
                if (a == null || b == null) {
                    return;
                }
                int x0 = (int) a.getX();
                int x1 = Math.max(x0 + 14, (int) b.getMaxX()); // una línea vacía igual se ve marcada
                // debajo de los subíndices (que bajan más que la letra normal)
                int y = (int) Math.max(a.getMaxY(), b.getMaxY()) + 1;
                java.awt.Graphics2D g = (java.awt.Graphics2D) g0.create();
                g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(Tema.errorSubrayado());
                g.setStroke(new java.awt.BasicStroke(1.4f));
                java.awt.geom.Path2D zigzag = new java.awt.geom.Path2D.Double();
                zigzag.moveTo(x0, y);
                boolean arriba = true;
                for (int x = x0 + 3; x <= x1; x += 3) {
                    zigzag.lineTo(x, arriba ? y - 2 : y);
                    arriba = !arriba;
                }
                g.draw(zigzag);
                g.dispose();
            } catch (BadLocationException ignorada) {
                // posición vieja: se vuelve a pintar en la próxima revisión
            }
        }
    }

    /** Letra después de la cual los dígitos van como subíndice: 'x' (primal) o 'y' (dual). */
    private char letraVariable = 'x';

    /**
     * Cambia la letra de las variables (x en el problema primal, y en el
     * dual) y vuelve a dar formato al texto que ya está escrito.
     */
    public void setLetraVariable(char letra) {
        this.letraVariable = Character.toLowerCase(letra);
        programarFormato();
    }

    private boolean soloUnaLinea = false;

    /**
     * Activa el modo "una sola línea": el texto nunca hace wrap vertical,
     * crece horizontalmente y el scroll (sin barra visible) sigue al
     * cursor. Se usa en la función objetivo (que siempre es una sola
     * fórmula) para que no estire los componentes vecinos. Las
     * restricciones (que sí necesitan varias líneas) no deben activar esto.
     */
    public void setSoloUnaLinea(boolean soloUnaLinea) {
        this.soloUnaLinea = soloUnaLinea;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return soloUnaLinea ? false : super.getScrollableTracksViewportWidth();
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return soloUnaLinea ? true : super.getScrollableTracksViewportHeight();
    }

    /**
     * En modo "una sola línea", si el texto es corto (o está vacío) el
     * ancho preferido natural del componente es diminuto — sin esto, el
     * resto del recuadro visible sería fondo del JViewport (gris, no
     * clickeable ni editable) en vez del propio componente. Forzamos que
     * nunca sea más angosto que el viewport visible; si el texto crece
     * más que eso, se respeta el ancho real para habilitar el scroll
     * horizontal.
     */
    @Override
    public java.awt.Dimension getPreferredSize() {
        java.awt.Dimension pref = super.getPreferredSize();
        if (soloUnaLinea && getParent() instanceof javax.swing.JViewport) {
            int anchoViewport = getParent().getWidth();
            if (pref.width < anchoViewport) {
                pref = new java.awt.Dimension(anchoViewport, pref.height);
            }
        }
        return pref;
    }

    /**
     * Highlighter que cambia el pintor de la selección por {@link ResaltadoFilaCompleta}. El caret de
     * FlatLaf agrega la selección con su propio pintor; reemplazarlo aquí evita cambiar de caret (y
     * perder su comportamiento). No es UIResource, así que se conserva al cambiar de tema.
     */
    private static final class HighlighterFilaCompleta extends javax.swing.text.DefaultHighlighter {

        @Override
        public Object addHighlight(int p0, int p1, javax.swing.text.Highlighter.HighlightPainter p)
                throws BadLocationException {
            return super.addHighlight(p0, p1, envolver(p));
        }

        private static javax.swing.text.Highlighter.HighlightPainter envolver(
                javax.swing.text.Highlighter.HighlightPainter p) {
            if (p instanceof javax.swing.text.DefaultHighlighter.DefaultHighlightPainter
                    && !(p instanceof ResaltadoFilaCompleta)) {
                return new ResaltadoFilaCompleta(((javax.swing.text.DefaultHighlighter.DefaultHighlightPainter) p).getColor());
            }
            return p;
        }
    }

    /**
     * Pinta la selección con la altura completa de la línea. Swing resalta cada tramo de texto con
     * su propia altura: los subíndices (letra más chica y desplazada hacia abajo) quedaban con un
     * resaltado más bajo y recuadros sin pintar entre las x seleccionadas.
     */
    private static final class ResaltadoFilaCompleta extends javax.swing.text.DefaultHighlighter.DefaultHighlightPainter {

        ResaltadoFilaCompleta(java.awt.Color color) {
            super(color); // null = color de selección del componente
        }

        @Override
        public java.awt.Shape paintLayer(java.awt.Graphics g, int offs0, int offs1, java.awt.Shape bounds,
                javax.swing.text.JTextComponent c, javax.swing.text.View view) {
            java.awt.Rectangle r;
            try {
                if (offs0 == view.getStartOffset() && offs1 == view.getEndOffset()) {
                    r = bounds instanceof java.awt.Rectangle ? (java.awt.Rectangle) bounds : bounds.getBounds();
                } else {
                    java.awt.Shape tramo = view.modelToView(offs0, javax.swing.text.Position.Bias.Forward,
                            offs1, javax.swing.text.Position.Bias.Backward, bounds);
                    r = tramo instanceof java.awt.Rectangle ? (java.awt.Rectangle) tramo : tramo.getBounds();
                }
                // alto de la línea: el del primer carácter de la fila (una letra normal) unido al del tramo
                int inicioFila = javax.swing.text.Utilities.getRowStart(c, offs0);
                java.awt.geom.Rectangle2D fila = inicioFila >= 0 ? c.modelToView2D(inicioFila) : null;
                if (fila != null) {
                    int arriba = Math.min(r.y, (int) Math.floor(fila.getY()));
                    int abajo = Math.max(r.y + r.height, (int) Math.ceil(fila.getY() + fila.getHeight()));
                    r = new java.awt.Rectangle(r.x, arriba, r.width, abajo - arriba);
                }
            } catch (BadLocationException ex) {
                return null;
            }
            java.awt.Color color = getColor();
            g.setColor(color == null ? c.getSelectionColor() : color);
            g.fillRect(r.x, r.y, r.width, r.height);
            return r;
        }
    }
}
