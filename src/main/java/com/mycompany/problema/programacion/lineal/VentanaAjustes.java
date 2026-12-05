package com.mycompany.problema.programacion.lineal;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingWorker;

/**
 * Ventana de Ajustes (engranaje de la barra de título de la ventana
 * principal). Reúne todo lo que se puede ajustar en Vertex, separado por
 * categorías; el (?) de la barra de título explica cada ajuste y a quién va
 * dirigido (VentanaAyudaAlgoritmo.TEORIA_AJUSTES).
 *
 * Cada cambio se guarda y se aplica al momento en {@link Ajustes}; el tema
 * cambia en vivo en todas las ventanas (Recursos.cambiarTemaEnVivo).
 */
final class VentanaAjustes extends JDialog {

    static final String APARIENCIA = "Apariencia";
    static final String ACCESIBILIDAD = "Accesibilidad";
    static final String EDITOR = "Editor";
    static final String IA = "IA";
    static final String GENERAL = "General";
    private static final String[] CATEGORIAS = {APARIENCIA, ACCESIBILIDAD, EDITOR, IA, GENERAL};

    /** Vuelve a abrir Ajustes en una categoría (tras restablecer, para que los controles muestren los valores nuevos). */
    private final java.util.function.Consumer<String> alReabrir;
    private final JList<String> lista = new JList<>(CATEGORIAS);
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenido = new JPanel(tarjetas);

    VentanaAjustes(java.awt.Window owner, String categoriaInicial,
            java.util.function.Consumer<String> alReabrir) {
        super(owner, "Ajustes", ModalityType.APPLICATION_MODAL);
        this.alReabrir = alReabrir;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        Recursos.aplicarIcono(this);
        Recursos.instalarAyudaEnBarraTitulo(this, "Ajustes",
                "<html><b>Ajustes</b><br>Qué hace cada ajuste y a quién va dirigido.</html>",
                VentanaAyudaAlgoritmo.TEORIA_AJUSTES);
        construir();
        lista.setSelectedValue(categoriaInicial == null ? APARIENCIA : categoriaInicial, true);
        setMinimumSize(new Dimension(760, 560));
        setSize(920, 660);
        setLocationRelativeTo(owner);
        // Esc cierra, como las demás ventanas secundarias
        getRootPane().registerKeyboardAction(e -> dispose(),
                javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void construir() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Tema.tarjeta());

        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lista.setFixedCellHeight(38);
        lista.setBackground(Tema.fondoPanel());
        lista.setForeground(Tema.tinta());
        lista.setSelectionBackground(Tema.seleccionFondo());
        lista.setSelectionForeground(Tema.seleccionTexto());
        lista.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));
        lista.getAccessibleContext().setAccessibleName("Categorías de ajustes");
        // hover, como los botones del resto de Vertex: la categoría bajo el mouse se resalta
        int[] filaHover = {-1};
        lista.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        lista.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                int fila = lista.locationToIndex(e.getPoint());
                if (fila != filaHover[0]) {
                    filaHover[0] = fila;
                    lista.repaint();
                }
            }
        });
        lista.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                filaHover[0] = -1;
                lista.repaint();
            }
        });
        lista.setCellRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> l, Object valor, int indice,
                    boolean seleccionada, boolean foco) {
                java.awt.Component c = super.getListCellRendererComponent(l, valor, indice, seleccionada, foco);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                if (!seleccionada && indice == filaHover[0]) {
                    c.setBackground(Tema.hoverSecundario());
                }
                return c;
            }
        });
        lista.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && lista.getSelectedValue() != null) {
                tarjetas.show(contenido, lista.getSelectedValue());
            }
        });
        JScrollPane scrollLista = new JScrollPane(lista);
        scrollLista.setPreferredSize(new Dimension(180, 0));
        scrollLista.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.borde()));
        raiz.add(scrollLista, BorderLayout.WEST);

        contenido.setBackground(Tema.tarjeta());
        contenido.add(envolver(panelApariencia()), APARIENCIA);
        contenido.add(envolver(panelAccesibilidad()), ACCESIBILIDAD);
        contenido.add(envolver(panelEditor()), EDITOR);
        contenido.add(envolver(panelIA()), IA);
        contenido.add(envolver(panelGeneral()), GENERAL);
        raiz.add(contenido, BorderLayout.CENTER);

        JPanel pie = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 0));
        pie.setBackground(Tema.tarjeta());
        pie.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.borde()),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));
        JButton cerrar = new JButton("Cerrar");
        cerrar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        estilizarBoton(cerrar, true);
        cerrar.addActionListener(e -> dispose());
        pie.add(cerrar);
        raiz.add(pie, BorderLayout.SOUTH);

        setContentPane(raiz);
    }

    // ---------------------------------------------------------------- paneles

    private JPanel panelApariencia() {
        Seccion s = new Seccion(APARIENCIA);

        JComboBox<Ajustes.ModoTema> tema = new JComboBox<>(Ajustes.ModoTema.values());
        tema.setSelectedItem(Ajustes.modoTema());
        tema.addActionListener(e -> {
            Ajustes.ModoTema elegido = (Ajustes.ModoTema) tema.getSelectedItem();
            if (elegido != null && elegido != Ajustes.modoTema()) {
                cambiarTema(elegido);
            }
        });
        String nota = Tema.altoContrasteDeWindows() && Ajustes.seguirAltoContrasteWindows()
                ? " Ahora Windows está en alto contraste y Vertex lo sigue."
                : "";
        s.control("Tema", tema, "Claro, oscuro o alto contraste." + nota);

        JSpinner letra = new JSpinner(new SpinnerNumberModel(Ajustes.tamanoResumen(),
                Recursos.TAMANO_RESUMEN_MIN, Recursos.TAMANO_RESUMEN_MAX, 1));
        letra.addChangeListener(e -> {
            Ajustes.setTamanoResumen((Integer) letra.getValue());
            Ajustes.guardar();
        });
        s.control("Letra del resumen de cada paso", letra,
                "Tamaño en puntos. También se cambia con "
                + "Ctrl + rueda sobre el resumen. Se aplica a las ventanas que abras después.");

        JComboBox<String> escala = new JComboBox<>();
        for (int e : Ajustes.ESCALAS) {
            escala.addItem(e + " %");
        }
        escala.setSelectedItem(Ajustes.escalaInterfaz() + " %");
        escala.addActionListener(e -> {
            String valor = String.valueOf(escala.getSelectedItem()).replace(" %", "");
            Ajustes.setEscalaInterfaz(Integer.parseInt(valor));
            Ajustes.guardar();
        });
        s.control("Escala de la interfaz", escala,
                "Agranda toda la ventana por encima de la escala de Windows. Se aplica la próxima vez que abras Vertex.");
        return s.panel;
    }

    private JPanel panelAccesibilidad() {
        Seccion s = new Seccion(ACCESIBILIDAD);
        s.casilla("Paleta apta para daltonismo", Ajustes.paletaDaltonismo(), Ajustes::setPaletaDaltonismo,
                "Colores de los tableros que se distinguen con los tipos de daltonismo más comunes. "
                + "Se aplica a las ventanas que abras después.");
        s.casilla("Símbolos en los tableros", Ajustes.simbolosColorimetria(), Ajustes::setSimbolosColorimetria,
                "Cada celda resaltada lleva también un símbolo (● pivote, ▲ entra, ▼ sale, + / − en el circuito, "
                + "✓ óptimo, ✗ no factible), para no depender solo del color.");
        s.casilla("Tooltips que duran más", Ajustes.tooltipsLargos(), valor -> {
            Ajustes.setTooltipsLargos(valor);
            javax.swing.ToolTipManager.sharedInstance().setDismissDelay(valor ? 60_000 : 4_000);
        }, "Los mensajes al pasar el mouse se quedan un minuto. Ctrl + F1 muestra el del control enfocado.");
        s.casilla("Seguir el alto contraste de Windows", Ajustes.seguirAltoContrasteWindows(), valor -> {
            Ajustes.setSeguirAltoContrasteWindows(valor);
            Ajustes.guardar();
            Recursos.cambiarTemaEnVivo(Tema::recargar); // si con esto cambia el tema, se ve al momento
        }, "Si Windows está en alto contraste, Vertex usa su tema de alto contraste.");
        return s.panel;
    }

    private JPanel panelEditor() {
        Seccion s = new Seccion(EDITOR);
        s.casilla("Validación en vivo", Ajustes.validacionEnVivo(), Ajustes::setValidacionEnVivo,
                "Subraya en rojo la línea con un error mientras escribes; al pasar el mouse dice cuál es.");
        s.casilla("Autocompletar con Tab", Ajustes.autocompletarTab(), Ajustes::setAutocompletarTab,
                "Tab escribe lo siguiente: 3 → 3x2, x → x2, 3x2 → 3x2+. La variable sigue el orden de Z. "
                + "Para moverte entre controles usa Ctrl + Tab.");
        return s.panel;
    }

    private JPanel panelIA() {
        Seccion s = new Seccion(IA);
        JTextField url = new JTextField(Ajustes.iaUrl(), 28);
        alEditar(url, () -> Ajustes.setIaUrl(url.getText()));
        s.control("URL de Ollama", url, "Por defecto, Ollama en tu propio equipo: "
                + com.mycompany.problema.programacion.lineal.ia.ClienteOllama.URL_POR_DEFECTO);

        JTextField modelo = new JTextField(Ajustes.iaModelo(), 28);
        alEditar(modelo, () -> Ajustes.setIaModelo(modelo.getText()));
        s.control("Modelo", modelo, "Por defecto "
                + com.mycompany.problema.programacion.lineal.ia.ClienteOllama.MODELO_POR_DEFECTO
                + ". Uno más grande es más preciso, pero más lento.");

        s.casilla("Respuesta en streaming", Ajustes.iaStreaming(), Ajustes::setIaStreaming,
                "Muestra la respuesta mientras la IA la escribe.");

        JButton probar = new JButton("Probar conexión");
        estilizarBoton(probar, false);
        JLabel estado = new JLabel(" ");
        estado.setForeground(Tema.textoSuave());
        probar.addActionListener(e -> {
            Ajustes.guardar();
            probar.setEnabled(false);
            estado.setText("Probando…");
            new SwingWorker<String, Void>() {
                @Override
                protected String doInBackground() {
                    com.mycompany.problema.programacion.lineal.ia.ClienteOllama cliente
                            = new com.mycompany.problema.programacion.lineal.ia.ClienteOllama();
                    if (!cliente.disponible()) {
                        return "No hay respuesta de Ollama en " + Ajustes.iaUrl() + ".";
                    }
                    return cliente.modeloInstalado()
                            ? "Conectado: Ollama responde y el modelo " + cliente.getModelo() + " está instalado."
                            : "Ollama responde, pero el modelo " + cliente.getModelo() + " no está instalado"
                            + "; puedes descargarlo desde Texto libre.";
                }

                @Override
                protected void done() {
                    try {
                        estado.setText(get());
                    } catch (Exception ex) {
                        estado.setText("No se pudo probar la conexión: " + ex.getMessage());
                    }
                    probar.setEnabled(true);
                }
            }.execute();
        });
        JPanel fila = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        fila.setOpaque(false);
        fila.add(probar);
        fila.add(javax.swing.Box.createHorizontalStrut(12));
        fila.add(estado);
        s.agregar(fila);
        return s.panel;
    }

    private JPanel panelGeneral() {
        Seccion s = new Seccion(GENERAL);
        s.casilla("Buscar actualizaciones al abrir", Ajustes.buscarActualizaciones(),
                Ajustes::setBuscarActualizaciones, "Revisa en GitHub si hay una versión nueva y te avisa.");

        s.titulo("Atajos de teclado");
        String[] columnas = {"Dónde", "Teclas", "Qué hace"};
        JTable tabla = new JTable(Atajos.LISTA, columnas) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }

            @Override
            public String getToolTipText(java.awt.event.MouseEvent e) {
                // el texto completo de la celda, por si no cabe
                int fila = rowAtPoint(e.getPoint());
                int columna = columnAtPoint(e.getPoint());
                return fila >= 0 && columna >= 0 ? String.valueOf(getValueAt(fila, columna)) : null;
            }
        };
        tabla.setFocusable(true);
        tabla.getAccessibleContext().setAccessibleName("Atajos de teclado");
        tabla.setBackground(Tema.campo());
        tabla.setForeground(Tema.tinta());
        tabla.setGridColor(Tema.borde());
        tabla.setSelectionBackground(Tema.seleccionFondo());
        tabla.setSelectionForeground(Tema.seleccionTexto());
        tabla.getTableHeader().setBackground(Tema.encabezadoTabla());
        tabla.getTableHeader().setForeground(Tema.tinta());
        tabla.getTableHeader().setReorderingAllowed(false);
        // anchos fijos para "Dónde" y "Teclas"; "Qué hace" toma el resto (con tooltip si no cabe)
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        tabla.getColumnModel().getColumn(0).setMinWidth(150);
        tabla.getColumnModel().getColumn(1).setMinWidth(200);
        tabla.getColumnModel().getColumn(2).setMinWidth(260);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setPreferredSize(new Dimension(660, 230));
        scroll.getViewport().setBackground(Tema.campo());
        scroll.setBorder(BorderFactory.createLineBorder(Tema.borde()));
        s.agregar(scroll);

        JButton restablecer = new JButton("Restablecer todos los ajustes");
        estilizarBoton(restablecer, false);
        restablecer.addActionListener(e -> {
            int r = javax.swing.JOptionPane.showConfirmDialog(this,
                    "Todos los ajustes vuelven a como venían.\n"
                    + "Tu historial y la posición de las ventanas no se tocan.",
                    "Restablecer ajustes", javax.swing.JOptionPane.OK_CANCEL_OPTION);
            if (r == javax.swing.JOptionPane.OK_OPTION) {
                Ajustes.restablecer();
                Recursos.cambiarTemaEnVivo(Tema::recargar);
                javax.swing.ToolTipManager.sharedInstance().setDismissDelay(4_000);
                // Ajustes se vuelve a abrir para que sus controles muestren los valores restablecidos
                dispose();
                if (alReabrir != null) {
                    alReabrir.accept(GENERAL);
                }
            }
        });
        s.agregar(restablecer);
        return s.panel;
    }

    // ---------------------------------------------------------------- tema

    /** El tema cambia en vivo en todas las ventanas abiertas, esta incluida (sin cerrar ni reabrir nada). */
    private void cambiarTema(Ajustes.ModoTema modo) {
        Recursos.cambiarTemaEnVivo(modo);
    }

    private static void estilizarBoton(JButton boton, boolean principal) {
        Runnable estilo = () -> {
            boton.setBackground(principal ? Tema.acento() : Tema.tarjeta());
            boton.setForeground(principal
                    ? (Tema.esAltoContraste() ? Tema.acentoTexto() : java.awt.Color.WHITE)
                    : Tema.tinta());
            String hover = principal ? Tema.hex(Tema.hoverAcento()) : Tema.hex(Tema.hoverSecundario());
            String presionado = principal ? Tema.hex(Tema.presionadoAcento())
                    : Tema.hex(Tema.hoverSecundario().darker());
            boton.putClientProperty("FlatLaf.style",
                    "hoverBackground: " + hover + "; pressedBackground: " + presionado);
        };
        estilo.run();
        boton.putClientProperty(Recursos.REESTILO, estilo);
        if (!principal) {
            boton.putClientProperty(Recursos.SECUNDARIO, true);
        }
        boton.setFocusPainted(false);
        boton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        boton.getAccessibleContext().setAccessibleName(boton.getText());
    }

    // ---------------------------------------------------------------- ayudas de armado

    private static JScrollPane envolver(JPanel panel) {
        JPanel arriba = new JPanel(new BorderLayout());
        arriba.setBackground(Tema.tarjeta());
        arriba.add(panel, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(arriba);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    private static void alEditar(JTextField campo, Runnable guardar) {
        campo.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                guardar.run();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                guardar.run();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                guardar.run();
            }
        });
    }

    /** Una categoría: título grande y una lista vertical de ajustes, cada uno con su descripción debajo. */
    private static final class Seccion {

        final JPanel panel = new JPanel(new GridBagLayout());
        private int fila = 0;

        Seccion(String titulo) {
            panel.setBackground(Tema.tarjeta());
            panel.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
            JLabel t = new JLabel(titulo);
            t.setFont(new Font("Segoe UI", Font.BOLD, 20));
            t.setForeground(Tema.tinta());
            agregar(t);
        }

        void titulo(String texto) {
            JLabel t = new JLabel(texto);
            t.setFont(new Font("Segoe UI", Font.BOLD, 15));
            t.setForeground(Tema.acentoTexto());
            t.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
            agregar(t);
        }

        void casilla(String nombre, boolean valor, Consumer<Boolean> alCambiar, String descripcion) {
            JCheckBox c = new JCheckBox(nombre, valor);
            c.setOpaque(false);
            c.setForeground(Tema.tinta());
            c.setFont(new Font("Segoe UI", Font.BOLD, 14));
            c.addActionListener(e -> {
                alCambiar.accept(c.isSelected());
                Ajustes.guardar();
            });
            c.getAccessibleContext().setAccessibleDescription(descripcion);
            c.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            c.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 10));
            conHover(c);
            agregar(c);
            agregar(descripcion(descripcion, 26));
        }

        void control(String nombre, JComponent control, String descripcion) {
            JLabel etiqueta = new JLabel(nombre);
            etiqueta.setFont(new Font("Segoe UI", Font.BOLD, 14));
            etiqueta.setForeground(Tema.tinta());
            etiqueta.setLabelFor(control);
            control.getAccessibleContext().setAccessibleName(nombre);
            control.getAccessibleContext().setAccessibleDescription(descripcion);
            JPanel filaControl = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
            filaControl.setOpaque(false);
            filaControl.add(etiqueta);
            filaControl.add(javax.swing.Box.createHorizontalStrut(12));
            filaControl.add(control);
            agregar(filaControl);
            agregar(descripcion(descripcion, 0));
        }

        /** Fondo suave al pasar el mouse (el mismo de los botones secundarios). */
        private static void conHover(JComponent c) {
            c.setBackground(Tema.hoverSecundario());
            c.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    c.setOpaque(true);
                    c.repaint();
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    c.setOpaque(false);
                    c.repaint();
                }
            });
        }

        private static JLabel descripcion(String texto, int sangria) {
            JLabel d = new JLabel("<html><div style='width:520px'>" + texto + "</div></html>");
            d.setForeground(Tema.textoSuave());
            d.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            d.setBorder(BorderFactory.createEmptyBorder(0, sangria, 6, 0));
            return d;
        }

        void agregar(JComponent c) {
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = fila++;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.weightx = 1;
            gbc.insets = new Insets(fila == 1 ? 0 : 6, 0, 0, 0);
            panel.add(c, gbc);
        }
    }
}
