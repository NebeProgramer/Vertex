package com.mycompany.problema.programacion.lineal;

import com.mycompany.problema.programacion.lineal.ia.ClienteOllama;
import com.mycompany.problema.programacion.lineal.ia.ConversacionIA;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 * Conversación con la IA en una ventana aparte (2.4.0). La usan:
 * - "Explicar (IA)" de las ventanas de métodos: explica el paso que se está viendo;
 * - el modo tutor de Texto libre: guía con preguntas para modelar el enunciado,
 *   con el botón "Revisar mi modelo".
 * Se puede seguir preguntando en el campo de abajo. La respuesta llega por
 * trozos si "Respuesta en streaming" está activo en Ajustes › IA.
 */
final class VentanaConversacionIA extends JDialog {

    private final ClienteOllama motor = new ClienteOllama();
    private final ConversacionIA conversacion;
    private final JTextArea transcripcion = new JTextArea();
    private final JTextArea pregunta = new JTextArea(3, 40);
    private final JButton enviar = new JButton("Enviar");
    private final JButton cancelar = PantallaTextoLibre.crearBotonSecundario("Cancelar");
    private JButton extra;
    private SwingWorker<String, String> trabajo;
    private boolean explicacionIniciada;

    /**
     * @param titulo        título de la ventana
     * @param recursoPrompt ConversacionIA.EXPLICAR o ConversacionIA.TUTOR
     * @param ayudaInicial  texto que se muestra antes de la primera respuesta
     */
    VentanaConversacionIA(java.awt.Window owner, String titulo, String recursoPrompt, String ayudaInicial) {
        super(owner, titulo, ModalityType.MODELESS);
        this.conversacion = new ConversacionIA(motor, recursoPrompt);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        Recursos.aplicarIcono(this);
        construir(ayudaInicial);
        boolean esTutor = ConversacionIA.TUTOR.equals(recursoPrompt);
        Recursos.instalarAyudaEnBarraTitulo(this, titulo,
                "<html><b>" + (esTutor ? "Tutor (IA)" : "Explicar (IA)") + "</b><br>Qué puede hacer y cómo usarlo.</html>",
                esTutor ? VentanaAyudaAlgoritmo.TEORIA_TUTOR_IA : VentanaAyudaAlgoritmo.TEORIA_EXPLICAR_IA);
        setMinimumSize(new Dimension(520, 420));
        setSize(680, 560);
        setLocationRelativeTo(owner);
        getRootPane().registerKeyboardAction(e -> dispose(),
                javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                if (trabajo != null) {
                    trabajo.cancel(true);
                }
            }
        });
    }

    private void construir(String ayudaInicial) {
        JPanel raiz = new JPanel(new BorderLayout(0, 10));
        raiz.setBackground(Tema.tarjeta());
        raiz.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        transcripcion.setEditable(false);
        transcripcion.setLineWrap(true);
        transcripcion.setWrapStyleWord(true);
        transcripcion.setFont(Recursos.fuenteConSimbolos(new Font("Segoe UI", Font.PLAIN, Math.max(14, Ajustes.tamanoResumen()))));
        transcripcion.setBackground(Tema.campo());
        transcripcion.setForeground(Tema.tinta());
        transcripcion.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        transcripcion.setText(ayudaInicial == null ? "" : ayudaInicial + "\n\n");
        transcripcion.getAccessibleContext().setAccessibleName("Conversación con la IA");
        Recursos.instalarZoomResumen(transcripcion); // Ctrl + rueda también aquí
        JScrollPane scroll = new JScrollPane(transcripcion);
        scroll.setBorder(BorderFactory.createLineBorder(Tema.borde()));
        raiz.add(scroll, BorderLayout.CENTER);

        JPanel abajo = new JPanel(new BorderLayout(8, 0));
        abajo.setOpaque(false);
        pregunta.setLineWrap(true);
        pregunta.setWrapStyleWord(true);
        pregunta.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pregunta.setBackground(Tema.campo());
        pregunta.setForeground(Tema.tinta());
        pregunta.getAccessibleContext().setAccessibleName("Tu pregunta");
        pregunta.putClientProperty("JTextArea.placeholderText", "Escribe una pregunta. Ctrl + Enter envía");
        JScrollPane entrada = new JScrollPane(pregunta);
        entrada.setPreferredSize(new Dimension(420, 76));
        entrada.setBorder(BorderFactory.createLineBorder(Tema.borde()));
        pregunta.getInputMap().put(javax.swing.KeyStroke.getKeyStroke(
                java.awt.event.KeyEvent.VK_ENTER, java.awt.event.InputEvent.CTRL_DOWN_MASK), "enviarPregunta");
        pregunta.getActionMap().put("enviarPregunta", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                enviarPregunta();
            }
        });
        abajo.add(entrada, BorderLayout.CENTER);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        Runnable estiloEnviar = () -> {
            enviar.setBackground(Tema.acento());
            enviar.setForeground(Tema.esAltoContraste() ? Tema.acentoTexto() : java.awt.Color.WHITE);
        };
        estiloEnviar.run();
        enviar.putClientProperty(Recursos.REESTILO, estiloEnviar);
        enviar.getAccessibleContext().setAccessibleName("Enviar pregunta a la IA");
        enviar.addActionListener(e -> enviarPregunta());
        cancelar.getAccessibleContext().setAccessibleName("Cancelar respuesta de la IA");
        cancelar.addActionListener(e -> {
            if (trabajo != null) {
                trabajo.cancel(true);
            }
        });
        cancelar.setVisible(false);
        botones.add(cancelar);
        botones.add(enviar);
        abajo.add(botones, BorderLayout.EAST);
        raiz.add(abajo, BorderLayout.SOUTH);
        setContentPane(raiz);
    }

    /** Agrega un botón junto a Enviar que manda un mensaje armado en el momento (p. ej. "Revisar mi modelo"). */
    void agregarAccion(String texto, String visible, Supplier<String> mensajeReal) {
        extra = PantallaTextoLibre.crearBotonSecundario(texto);
        extra.addActionListener(e -> {
            String real = mensajeReal.get();
            if (real != null) {
                enviar(visible, real);
            }
        });
        ((JPanel) enviar.getParent()).add(extra, 0);
        revalidate();
    }

    /** Contexto que la IA tiene en cuenta sin mostrarlo ni responderlo (el modelo de referencia del tutor). */
    void agregarContexto(String texto) {
        conversacion.agregarContexto(texto);
    }

    private void iniciarExplicacion(String real) {
        if (explicacionIniciada) {
            return;
        }
        explicacionIniciada = true;
        SwingUtilities.invokeLater(() -> enviar("Explícame este paso.", real));
    }

    private void enviarPregunta() {
        String texto = pregunta.getText().trim();
        if (!texto.isEmpty()) {
            pregunta.setText("");
            enviar(texto, texto);
        }
    }

    /**
     * Envía un mensaje: en la transcripción se ve {@code visible}; a la IA le llega {@code real}
     * (por ejemplo, "Explícame este paso" se ve, pero a la IA le llega también el tablero).
     */
    void enviar(String visible, String real) {
        if (trabajo != null && !trabajo.isDone()) {
            return;
        }
        agregar("Tú: " + visible + "\n\nVertex IA: ");
        ocupado(true);
        empezarEspera();
        boolean streaming = Ajustes.iaStreaming();
        trabajo = new SwingWorker<String, String>() {
            @Override
            protected String doInBackground() throws Exception {
                if (!motor.disponible()) {
                    throw new IllegalStateException("Ollama no está abierto. Ábrelo (o instálalo desde Texto libre) y vuelve a intentar.");
                }
                if (!motor.modeloInstalado()) {
                    throw new IllegalStateException("Falta descargar el modelo " + motor.getModelo()
                            + ". Puedes hacerlo desde la pestaña Texto libre.");
                }
                return conversacion.preguntar(real, streaming ? this::publish : null);
            }

            @Override
            protected void process(java.util.List<String> trozos) {
                terminarEspera(); // llegó el primer trozo: fuera los puntos
                for (String t : trozos) {
                    agregar(t);
                }
            }

            @Override
            protected void done() {
                terminarEspera();
                ocupado(false);
                try {
                    String respuesta = get();
                    if (!streaming) {
                        agregar(respuesta);
                    }
                    agregar("\n\n");
                } catch (CancellationException ex) {
                    agregar("Respuesta cancelada.\n\n");
                } catch (InterruptedException | ExecutionException ex) {
                    // el fallo queda escrito en la respuesta, para que se vea que no es una espera más larga
                    agregar("⚠ No pude responder: " + PantallaTextoLibre.causa(ex) + "\n\n");
                }
                pregunta.requestFocusInWindow();
            }
        };
        trabajo.execute();
    }

    // ---- animación ". .. ..." mientras la IA piensa (la primera respuesta puede tardar) ----

    private javax.swing.Timer animacion;
    private int inicioPuntos = -1;

    private void empezarEspera() {
        inicioPuntos = transcripcion.getDocument().getLength();
        int[] fase = {0};
        animacion = new javax.swing.Timer(400, e -> {
            fase[0] = fase[0] % 3 + 1;
            reemplazarPuntos(".".repeat(fase[0]));
        });
        reemplazarPuntos(".");
        animacion.start();
    }

    private void terminarEspera() {
        if (animacion != null) {
            animacion.stop();
            animacion = null;
            reemplazarPuntos("");
            inicioPuntos = -1;
        }
    }

    private void reemplazarPuntos(String puntos) {
        if (inicioPuntos < 0) {
            return;
        }
        javax.swing.text.Document doc = transcripcion.getDocument();
        try {
            doc.remove(inicioPuntos, doc.getLength() - inicioPuntos);
            doc.insertString(inicioPuntos, puntos, null);
            transcripcion.setCaretPosition(doc.getLength());
        } catch (javax.swing.text.BadLocationException ignorada) {
            // el texto cambió mientras tanto: la próxima vuelta lo corrige
        }
    }

    private void agregar(String texto) {
        transcripcion.append(texto);
        transcripcion.setCaretPosition(transcripcion.getDocument().getLength());
    }

    private void ocupado(boolean si) {
        enviar.setEnabled(!si);
        if (extra != null) {
            extra.setEnabled(!si);
        }
        cancelar.setVisible(si);
        revalidate();
    }

    /** Abre la explicación del paso que muestra una ventana de método (botón "Explicar (IA)"). */
    static void explicarPaso(javax.swing.JFrame ventana, javax.swing.JButton boton) {
        String contexto = (String) ventana.getRootPane().getClientProperty("vertex.contextoIA");
        javax.swing.JTable tabla = Recursos.buscarTablaEn(ventana.getContentPane());
        JTextArea resumen = Recursos.buscarResumenEn(ventana.getContentPane());
        String tablero = tabla == null ? "" : Recursos.tableroComoTexto(tabla);
        String textoResumen = resumen == null ? "" : resumen.getText();
        String titulo = Recursos.tituloDelPaso(ventana.getContentPane());
        StringBuilder real = new StringBuilder();
        if (contexto != null) {
            real.append(contexto).append("\n\n");
        }
        real.append("Ventana: ").append(ventana.getTitle()).append('\n');
        if (titulo != null) {
            real.append("Paso: ").append(titulo).append('\n');
        }
        if (tabla != null) {
            real.append("\nTablero de este paso:\n").append(tablero);
        }
        if (resumen != null) {
            real.append("\nResumen que muestra Vertex:\n").append(textoResumen);
        }
        if (ventana instanceof ProveedorSensibilidadIA) {
            real.append("\n\n").append(((ProveedorSensibilidadIA) ventana).contextoSensibilidadIA());
        }
        real.append("\n\nExplícame este paso.");
        java.util.List<String> clave = java.util.Arrays.asList(
                contexto == null ? "" : contexto,
                ventana.getTitle(),
                titulo == null ? "" : titulo,
                tablero,
                textoResumen);
        VentanaConversacionIA v = (VentanaConversacionIA) Recursos.mostrarVentanaUnica(ventana, clave, boton,
                () -> new VentanaConversacionIA(ventana, "Explicación (IA) — " + ventana.getTitle(),
                        ConversacionIA.EXPLICAR,
                        "La IA explica en palabras el paso que estás viendo. Puedes seguir preguntando abajo."
                        + " Revisa siempre los números contra el tablero: la IA puede equivocarse."));
        v.iniciarExplicacion(real.toString());
    }
}
