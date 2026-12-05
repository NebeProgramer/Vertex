package com.mycompany.problema.programacion.lineal;

import com.mycompany.problema.programacion.lineal.algoritmos.MetodoPL;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuBar;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

/**
 * Ventana única para "MultiCalculos": en vez de abrir una ventana por cada
 * algoritmo elegido, reutiliza el contentPane YA RESUELTO de cada una
 * (tabla/texto ya poblados por resolver(), con su fondo azul + tarjeta
 * blanca del paso 5 incluidos) como una carta de un CardLayout, con
 * Anterior/Siguiente arriba para pasar de un algoritmo a otro.
 *
 * Importante: las instancias de MetodoPL que se le pasan NUNCA deben
 * llamar a mostrar() (que las mostraría como ventana aparte) — solo
 * resolver(). Su contentPane se "muda" acá adentro.
 */
public class MultiCalculos extends JFrame {

    private final List<MetodoPL> metodos;
    private final List<String> nombres;
    private final CardLayout cards = new CardLayout();
    private final JPanel panelCards = new JPanel(cards);
    private final JLabel lblNombre = new JLabel("", SwingConstants.CENTER);
    private int indice = 0;

    public MultiCalculos(List<MetodoPL> metodosResueltos, List<String> nombresAlgoritmos) {
        this.metodos = metodosResueltos;
        this.nombres = nombresAlgoritmos;

        java.awt.Color tinta = Tema.tinta();
        java.awt.Color acento = Tema.acento();
        java.awt.Color bordeSuave = Tema.borde();

        setTitle("Vertex — Resultados (Multi-algoritmo)");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(760, 520));
        setMinimumSize(new Dimension(760, 520));
        setResizable(true);
        Recursos.aplicarIcono(this);
        VentanaPrefs.aplicar(this);
        instalarAyuda();

        for (int i = 0; i < metodos.size(); i++) {
            JFrame ventana = (JFrame) metodos.get(i);
            panelCards.add(ventana.getContentPane(), String.valueOf(i));
        }

        JButton btnAnterior = new JButton("\u2039 Anterior");
        JButton btnSiguiente = new JButton("Siguiente \u203A");
        btnAnterior.setToolTipText("Método anterior (←)");
        btnSiguiente.setToolTipText("Método siguiente (→)");
        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblNombre.setForeground(tinta);

        btnAnterior.addActionListener(e -> mostrarIndice((indice - 1 + metodos.size()) % metodos.size()));
        btnSiguiente.addActionListener(e -> mostrarIndice((indice + 1) % metodos.size()));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Tema.tarjeta());
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, bordeSuave),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        top.add(btnAnterior, BorderLayout.WEST);
        top.add(lblNombre, BorderLayout.CENTER);
        top.add(btnSiguiente, BorderLayout.EAST);
        // con un solo algoritmo, Anterior/Siguiente no tienen nada que navegar
        btnAnterior.setEnabled(metodos.size() > 1);
        btnSiguiente.setEnabled(metodos.size() > 1);

        getContentPane().setBackground(Tema.fondoVentana());
        add(top, BorderLayout.NORTH);
        add(panelCards, BorderLayout.CENTER);

        mostrarIndice(0);
        pack();
        instalarNavegacionTeclado();
    }

    private void instalarAyuda() {
        JButton ayuda = new JButton("(?)");
        ayuda.putClientProperty("JButton.buttonType", "toolBarButton");
        ayuda.setFocusable(false);
        ayuda.setForeground(Tema.tinta());
        ayuda.setToolTipText("Qué puedes consultar en esta ventana");
        ayuda.getAccessibleContext().setAccessibleName("Ayuda de resultados de varios métodos");
        ayuda.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        ayuda.addActionListener(e -> Recursos.mostrarVentanaUnica(this, "ayudaAlgoritmo", ayuda,
                () -> new VentanaAyudaAlgoritmo(this, "Resultados de varios métodos", null,
                        VentanaAyudaAlgoritmo.TEORIA_MULTICALCULOS)));
        JMenuBar barra = new JMenuBar();
        barra.add(javax.swing.Box.createHorizontalGlue());
        barra.add(ayuda);
        setJMenuBar(barra);
        getRootPane().registerKeyboardAction(e -> ayuda.doClick(),
                javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_F1, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void mostrarIndice(int i) {
        indice = i;
        cards.show(panelCards, String.valueOf(i));
        lblNombre.setText((i + 1) + "/" + metodos.size() + "  \u2014  " + nombres.get(i));
    }

    private void instalarNavegacionTeclado() {
        java.awt.KeyEventDispatcher navegador = evento -> {
            if (evento.getID() != java.awt.event.KeyEvent.KEY_PRESSED || evento.isConsumed()
                    || !isActive() || evento.isAltDown() || evento.isMetaDown() || evento.isShiftDown()) {
                return false;
            }
            int tecla = evento.getKeyCode();
            if (tecla != java.awt.event.KeyEvent.VK_LEFT && tecla != java.awt.event.KeyEvent.VK_RIGHT) {
                return false;
            }
            boolean siguiente = tecla == java.awt.event.KeyEvent.VK_RIGHT;
            if (evento.isControlDown()) {
                JFrame ventanaActual = (JFrame) metodos.get(indice);
                JButton paso = Recursos.buscarBoton(ventanaActual.getContentPane(),
                        siguiente ? "Siguiente" : "Anterior");
                Recursos.pulsarSiActivo(paso);
            } else {
                mostrarIndice((indice + (siguiente ? 1 : metodos.size() - 1)) % metodos.size());
            }
            evento.consume();
            return true;
        };
        java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(navegador);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(navegador);
            }
        });
    }
}
