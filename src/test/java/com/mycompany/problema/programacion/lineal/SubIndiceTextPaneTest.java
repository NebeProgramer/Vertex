package com.mycompany.problema.programacion.lineal;

import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;
import javax.swing.text.StyleConstants;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SubIndiceTextPaneTest {

    @Test
    void mantieneOrientacionMatematicaYTextoAlFormatearSubindices() throws Exception {
        AtomicReference<SubIndiceTextPane> campo = new AtomicReference<>();
        AtomicReference<String> textoFinal = new AtomicReference<>();
        AtomicReference<Integer> cursorFinal = new AtomicReference<>();

        SwingUtilities.invokeAndWait(() -> {
            SubIndiceTextPane pane = new SubIndiceTextPane();
            pane.setText("x111111");
            pane.setCaretPosition(2);
            campo.set(pane);
        });
        SwingUtilities.invokeAndWait(() -> {
            textoFinal.set(campo.get().getText());
            cursorFinal.set(campo.get().getCaretPosition());
        });

        assertTrue(campo.get().getComponentOrientation().isLeftToRight());
        assertEquals("x111111", textoFinal.get());
        assertEquals(2, cursorFinal.get());
    }

    @Test
    void reformateaDigitosCompletosSinCambiarTextoSeleccionNiDireccionDeEscritura() throws Exception {
        AtomicReference<SubIndiceTextPane> campo = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            SubIndiceTextPane pane = new SubIndiceTextPane();
            pane.setText("2x123 + x45");
            pane.setCaretPosition(4);
            pane.moveCaretPosition(1);
            campo.set(pane);
        });
        SwingUtilities.invokeAndWait(() -> {
        });

        SubIndiceTextPane pane = campo.get();
        assertEquals("2x123 + x45", pane.getText());
        assertEquals(1, pane.getCaret().getDot());
        assertEquals(4, pane.getCaret().getMark());
        assertTrue(pane.getComponentOrientation().isLeftToRight());
        assertTrue(StyleConstants.isSubscript(pane.getStyledDocument().getCharacterElement(2)
                .getAttributes()));
        assertTrue(StyleConstants.isSubscript(pane.getStyledDocument().getCharacterElement(4)
                .getAttributes()));
        assertFalse(StyleConstants.isSubscript(pane.getStyledDocument().getCharacterElement(5)
                .getAttributes()));
        assertTrue(StyleConstants.isSubscript(pane.getStyledDocument().getCharacterElement(9)
                .getAttributes()));
        assertTrue(StyleConstants.isSubscript(pane.getStyledDocument().getCharacterElement(10)
                .getAttributes()));
    }
}
