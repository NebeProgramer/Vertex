package com.mycompany.problema.programacion.lineal;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Ficha "Acerca de Vertex" (2.4.0): se abre con un clic (o Enter) en la
 * tarjeta del logo. Compacta, sin detalles técnicos de dependencias: la
 * licencia completa y los créditos de terceros están en el repositorio.
 */
final class VentanaAcercaDe extends JDialog {

    static final String REPOSITORIO = "https://github.com/NebeProgramer/Vertex";
    static final String RELEASES = REPOSITORIO + "/releases";
    static final String LICENCIA = REPOSITORIO + "/blob/main/LICENSE";
    static final String SITIO = "https://repositorio-aeop.onrender.com";
    /** Correo público de contacto y soporte, indicado por el autor. */
    static final String CORREO = "anderson_osorio23192@elpoli.edu.co";

    VentanaAcercaDe(java.awt.Window owner) {
        super(owner, "Acerca de Vertex", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        Recursos.aplicarIcono(this);
        construir();
        pack();
        setMinimumSize(new Dimension(440, getHeight()));
        setLocationRelativeTo(owner);
        getRootPane().registerKeyboardAction(e -> dispose(),
                javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void construir() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Tema.tarjeta());

        // logo sobre blanco, como en la ventana principal (tiene texto oscuro)
        JPanel cabecera = new JPanel(new FlowLayout(FlowLayout.CENTER));
        cabecera.setBackground(java.awt.Color.WHITE);
        cabecera.setBorder(BorderFactory.createEmptyBorder(14, 14, 10, 14));
        javax.swing.ImageIcon logo = Recursos.obtenerLogoEscalado(200);
        cabecera.add(logo != null ? new JLabel(logo) : new JLabel("VERTEX"));
        raiz.add(cabecera, BorderLayout.NORTH);

        JPanel datos = new JPanel(new GridBagLayout());
        datos.setOpaque(false);
        datos.setBorder(BorderFactory.createEmptyBorder(16, 24, 8, 24));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(2, 0, 2, 0);

        String version = Recursos.versionApp();
        JLabel nombre = new JLabel("Vertex " + (version != null ? version : ""));
        nombre.setFont(new Font("Segoe UI", Font.BOLD, 20));
        nombre.setForeground(Tema.tinta());
        agregar(datos, g, nombre);
        agregar(datos, g, texto("Solucionador de Programación Lineal, paso a paso.", false));
        agregar(datos, g, texto("Requiere Java 17 o superior.", true));
        agregar(datos, g, espacio());
        agregar(datos, g, texto("© 2026 Anderson Ernesto Osorio Patiño", false));
        agregar(datos, g, texto("Un producto ND Studios", false));
        agregar(datos, g, enlace("Licencia Apache 2.0", LICENCIA));
        agregar(datos, g, espacio());
        agregar(datos, g, enlace("Repositorio en GitHub", REPOSITORIO));
        agregar(datos, g, enlace("Versiones y descargas", RELEASES));
        agregar(datos, g, enlace("Sitio del autor", SITIO));
        if (!CORREO.isBlank()) {
            agregar(datos, g, enlace("Contacto: " + CORREO, "mailto:" + CORREO));
        }
        raiz.add(datos, BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.setOpaque(false);
        pie.setBorder(BorderFactory.createEmptyBorder(4, 16, 12, 16));
        JButton cerrar = new JButton("Cerrar");
        cerrar.setBackground(Tema.acento());
        cerrar.setForeground(java.awt.Color.WHITE);
        cerrar.addActionListener(e -> dispose());
        pie.add(cerrar);
        raiz.add(pie, BorderLayout.SOUTH);
        setContentPane(raiz);
    }

    private static void agregar(JPanel panel, GridBagConstraints g, java.awt.Component c) {
        g.gridy = panel.getComponentCount();
        panel.add(c, g);
    }

    private static JLabel texto(String t, boolean suave) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        l.setForeground(suave ? Tema.textoSuave() : Tema.tinta());
        return l;
    }

    private static JLabel espacio() {
        JLabel l = new JLabel(" ");
        l.setFont(new Font("Segoe UI", Font.PLAIN, 6));
        return l;
    }

    /** Enlace que se abre en el navegador (o el correo); también con Enter cuando tiene el foco. */
    private static JButton enlace(String texto, String url) {
        JButton b = new JButton("<html><u>" + texto + "</u></html>");
        b.putClientProperty("JButton.buttonType", "borderless");
        b.setForeground(Tema.acentoTexto());
        b.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setBorder(BorderFactory.createEmptyBorder(1, 0, 1, 0));
        b.setContentAreaFilled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setToolTipText(url);
        b.getAccessibleContext().setAccessibleName(texto + ", enlace");
        b.addActionListener(e -> abrir(url));
        // hover: el enlace cambia de color, como los botones del resto de Vertex
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setForeground(Tema.tinta());
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setForeground(Tema.acentoTexto());
            }
        });
        return b;
    }

    private static void abrir(String url) {
        try {
            java.awt.Desktop d = java.awt.Desktop.getDesktop();
            if (url.startsWith("mailto:")) {
                d.mail(new java.net.URI(url));
            } else {
                d.browse(new java.net.URI(url));
            }
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(null, "No se pudo abrir el enlace:\n" + url,
                    "Acerca de Vertex", javax.swing.JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
