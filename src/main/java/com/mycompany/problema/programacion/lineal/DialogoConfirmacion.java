package com.mycompany.problema.programacion.lineal;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

final class DialogoConfirmacion extends JDialog {

    private boolean confirmado;

    static boolean mostrar(Window propietario, String titulo, String mensaje,
            String textoConfirmar, String textoCancelar) {
        DialogoConfirmacion dialogo = new DialogoConfirmacion(
                propietario, titulo, mensaje, textoConfirmar, textoCancelar);
        dialogo.setVisible(true);
        return dialogo.confirmado;
    }

    private DialogoConfirmacion(Window propietario, String titulo, String mensaje,
            String textoConfirmar, String textoCancelar) {
        super(propietario, titulo, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        Recursos.aplicarIcono(this);

        JPanel contenido = new JPanel(new BorderLayout(0, 18));
        contenido.setBackground(Tema.tarjeta());
        contenido.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.borde()),
                BorderFactory.createEmptyBorder(22, 24, 18, 24)));

        JLabel pregunta = new JLabel("<html><div style='width: 350px'>" + mensaje + "</div></html>");
        pregunta.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        pregunta.setForeground(Tema.tinta());
        pregunta.setIcon(new IconoPregunta());
        pregunta.setIconTextGap(18);
        pregunta.getAccessibleContext().setAccessibleName(mensaje);
        contenido.add(pregunta, BorderLayout.CENTER);

        JButton confirmar = new JButton(textoConfirmar);
        estilizarConfirmar(confirmar);
        confirmar.addActionListener(e -> {
            confirmado = true;
            dispose();
        });

        JButton cancelar = PantallaTextoLibre.crearBotonSecundario(textoCancelar);
        cancelar.addActionListener(e -> dispose());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setBackground(Tema.tarjeta());
        botones.add(confirmar);
        botones.add(cancelar);
        contenido.add(botones, BorderLayout.SOUTH);

        setContentPane(contenido);
        getRootPane().setDefaultButton(cancelar);
        getRootPane().registerKeyboardAction(e -> dispose(),
                javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        setResizable(false);
        setMinimumSize(new Dimension(430, 150));
        pack();
        setLocationRelativeTo(propietario);
    }

    private static void estilizarConfirmar(JButton boton) {
        Runnable estilo = () -> {
            boton.setBackground(Tema.acento());
            boton.setForeground(Tema.esAltoContraste() ? Tema.acentoTexto() : Color.WHITE);
            boton.putClientProperty("FlatLaf.style", "hoverBackground: " + Tema.hex(Tema.hoverAcento())
                    + "; pressedBackground: " + Tema.hex(Tema.presionadoAcento()));
        };
        estilo.run();
        boton.putClientProperty(Recursos.REESTILO, estilo);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        boton.setFocusPainted(false);
        boton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    }

    private static final class IconoPregunta implements javax.swing.Icon {

        private static final int TAMANO = 38;

        @Override
        public int getIconWidth() {
            return TAMANO;
        }

        @Override
        public int getIconHeight() {
            return TAMANO;
        }

        @Override
        public void paintIcon(java.awt.Component componente, Graphics graficos, int x, int y) {
            Graphics2D g = (Graphics2D) graficos.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Tema.acento());
            g.fillOval(x, y, TAMANO, TAMANO);
            g.setColor(Tema.esAltoContraste() ? Tema.acentoTexto() : Color.WHITE);
            g.setFont(new Font("Segoe UI", Font.BOLD, 23));
            FontMetrics metricas = g.getFontMetrics();
            String signo = "?";
            g.drawString(signo, x + (TAMANO - metricas.stringWidth(signo)) / 2,
                    y + (TAMANO - metricas.getHeight()) / 2 + metricas.getAscent());
            g.dispose();
        }
    }
}
