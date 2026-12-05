package com.mycompany.problema.programacion.lineal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.prefs.Preferences;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Regresión del cambio de tema sobre texto normal y texto blanco en superficies de acento. */
class RecursosTemaTest {

    private Preferences nodoReal;
    private Preferences nodoPrueba;

    @BeforeEach
    void usarPreferenciasAisladas() {
        nodoReal = Ajustes.nodo;
        nodoPrueba = Preferences.userRoot().node("vertex-pruebas/tema-" + java.util.UUID.randomUUID());
        Ajustes.nodo = nodoPrueba;
        Ajustes.setSeguirAltoContrasteWindows(false);
    }

    @AfterEach
    void restaurarPreferencias() throws Exception {
        Ajustes.nodo = nodoReal;
        Tema.recargar();
        nodoPrueba.removeNode();
    }

    @Test
    void casillaRecuperaElColorDeTextoAlVolverDeAltoContraste() {
        Ajustes.setModoTema(Ajustes.ModoTema.CLARO);
        Tema.recargar();
        Tema.Paleta claro = Tema.paleta();
        JCheckBox casilla = new JCheckBox();
        casilla.setForeground(Tema.tinta());

        Ajustes.setModoTema(Ajustes.ModoTema.ALTO_CONTRASTE);
        Tema.recargar();
        Recursos.recolorear(casilla, claro, Tema.paleta());
        assertEquals(Color.WHITE, casilla.getForeground());

        Tema.Paleta contraste = Tema.paleta();
        Ajustes.setModoTema(Ajustes.ModoTema.CLARO);
        Tema.recargar();
        Recursos.recolorear(casilla, contraste, Tema.paleta());

        assertEquals(Tema.tinta(), casilla.getForeground());
    }

    @Test
    void conservaTextoBlancoEnPanelesDeAcentoAlCambiarDeTema() {
        Ajustes.setModoTema(Ajustes.ModoTema.CLARO);
        Tema.recargar();
        Tema.Paleta claro = Tema.paleta();
        JPanel encabezado = new JPanel();
        encabezado.setBackground(Tema.acento());
        JLabel titulo = new JLabel("Ayuda");
        titulo.setForeground(Color.WHITE);
        encabezado.add(titulo);

        Ajustes.setModoTema(Ajustes.ModoTema.ALTO_CONTRASTE);
        Tema.recargar();
        Recursos.recolorear(encabezado, claro, Tema.paleta());
        Tema.Paleta contraste = Tema.paleta();

        Ajustes.setModoTema(Ajustes.ModoTema.CLARO);
        Tema.recargar();
        Recursos.recolorear(encabezado, contraste, Tema.paleta());

        assertEquals(Color.WHITE, titulo.getForeground());
    }

    @Test
    void identificaPanelesDeAcentoCreadosEnAltoContraste() {
        Ajustes.setModoTema(Ajustes.ModoTema.ALTO_CONTRASTE);
        Tema.recargar();
        Tema.Paleta contraste = Tema.paleta();
        JPanel encabezado = new JPanel();
        encabezado.putClientProperty(Recursos.FONDO_ACENTO, true);
        encabezado.setBackground(Tema.acento());
        JLabel titulo = new JLabel("Ayuda");
        titulo.setForeground(Color.WHITE);
        encabezado.add(titulo);

        Ajustes.setModoTema(Ajustes.ModoTema.CLARO);
        Tema.recargar();
        Recursos.recolorear(encabezado, contraste, Tema.paleta());

        assertEquals(Tema.acento(), encabezado.getBackground());
        assertEquals(Color.WHITE, titulo.getForeground());
    }

    @Test
    void hoverDePDYMaxMinSeDistingueEnTodosLosTemas() {
        for (Ajustes.ModoTema modo : Ajustes.ModoTema.values()) {
            Ajustes.setModoTema(modo);
            Tema.recargar();
            SelectorTipoZ selector = new SelectorTipoZ(new JComboBox<>(new String[]{"Max", "Min"}), () -> { });
            comprobarHover(selector, "P", modo);
            selector.setModoDual(true);
            comprobarHover(selector, "D", modo);
            comprobarHover(selector, "Max", modo);
        }
    }

    @Test
    void hoverDelBotonSeMantieneMientrasLaSubventanaEstaAbierta() throws Exception {
        javax.swing.JButton boton = new javax.swing.JButton("Sensibilidad");
        boton.setRolloverEnabled(false);

        Recursos.registrarHover(boton);
        Recursos.registrarHover(boton);
        assertTrue(boton.getModel().isRollover());
        assertTrue(boton.isRolloverEnabled());

        MouseEvent salida = new MouseEvent(boton, MouseEvent.MOUSE_EXITED,
                System.currentTimeMillis(), 0, 1, 1, 0, false);
        for (MouseListener listener : boton.getMouseListeners()) {
            listener.mouseExited(salida);
        }
        javax.swing.SwingUtilities.invokeAndWait(() -> { });
        assertTrue(boton.getModel().isRollover());

        Recursos.liberarHover(boton);
        assertTrue(boton.getModel().isRollover());

        Recursos.liberarHover(boton);
        assertFalse(boton.getModel().isRollover());
        assertFalse(boton.isRolloverEnabled());
    }

    private static void comprobarHover(SelectorTipoZ selector, String texto, Ajustes.ModoTema modo) {
        JLabel etiqueta = buscarEtiqueta(selector, texto);
        assertNotNull(etiqueta, texto);
        etiqueta.setToolTipText(null);
        MouseEvent entrada = new MouseEvent(etiqueta, MouseEvent.MOUSE_ENTERED,
                System.currentTimeMillis(), 0, 1, 1, 0, false);
        for (MouseListener listener : etiqueta.getMouseListeners()) {
            listener.mouseEntered(entrada);
        }

        assertTrue(etiqueta.isOpaque(), modo + " " + texto);
        assertEquals(Tema.hoverSecundario(), etiqueta.getBackground(), modo + " " + texto);
        assertEquals(Tema.acentoTexto(), etiqueta.getForeground(), modo + " " + texto);

        MouseEvent salida = new MouseEvent(etiqueta, MouseEvent.MOUSE_EXITED,
                System.currentTimeMillis(), 0, 1, 1, 0, false);
        for (MouseListener listener : etiqueta.getMouseListeners()) {
            listener.mouseExited(salida);
        }
        assertFalse(etiqueta.isOpaque(), modo + " " + texto);
        assertEquals(Tema.tarjeta(), etiqueta.getBackground(), modo + " " + texto);
    }

    private static JLabel buscarEtiqueta(java.awt.Container contenedor, String texto) {
        for (java.awt.Component componente : contenedor.getComponents()) {
            if (componente instanceof JLabel && texto.equals(((JLabel) componente).getText())) {
                return (JLabel) componente;
            }
            if (componente instanceof java.awt.Container) {
                JLabel encontrada = buscarEtiqueta((java.awt.Container) componente, texto);
                if (encontrada != null) {
                    return encontrada;
                }
            }
        }
        return null;
    }
}
