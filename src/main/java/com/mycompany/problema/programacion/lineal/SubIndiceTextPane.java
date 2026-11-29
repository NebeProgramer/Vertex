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
        revalidate();
        repaint();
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
}
