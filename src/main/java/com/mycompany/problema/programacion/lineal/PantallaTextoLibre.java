package com.mycompany.problema.programacion.lineal;

import com.mycompany.problema.programacion.lineal.ia.AnalizadorProblema;
import com.mycompany.problema.programacion.lineal.ia.ClienteOllama;
import com.mycompany.problema.programacion.lineal.ia.ResultadoAnalisis;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.net.URI;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 * Segunda pantalla de la ventana principal: el usuario escribe el problema
 * en texto libre y la IA local (Ollama) lo convierte al formato de Vertex.
 * El resultado se entrega por {@code alAnalizar}, que lo inyecta en el
 * Editor igual que un elemento del historial.
 */
public class PantallaTextoLibre extends JPanel {

    interface SeguimientoAnalisis {

        void iniciar(String enunciado);

        void recibirParcial(String respuesta);

        void terminar(String error);
    }

    private static final Color VERDE = new Color(40, 150, 70);
    private static final Color ROJO = new Color(200, 60, 60);
    private static final Color AMBAR = new Color(200, 130, 20);

    /** Se vuelve a crear al comprobar o analizar: así toma la URL y el modelo que se cambien en Ajustes › IA. */
    private ClienteOllama motor = new ClienteOllama();
    private final Consumer<ResultadoAnalisis> alAnalizar;
    private final SeguimientoAnalisis seguimiento;

    private static final String PLACEHOLDER = "Ej: Una carpintería fabrica mesas y sillas. Cada mesa deja 3 dólares"
            + " de ganancia y cada silla 5. Se pueden fabricar como mucho 4 mesas por día...";

    /** JTextArea con texto de ejemplo en gris mientras está vacía (FlatLaf solo lo hace en campos de una línea). */
    private final JTextArea enunciado = new JTextArea(12, 60) {
        @Override
        protected void paintComponent(java.awt.Graphics g) {
            super.paintComponent(g);
            if (getDocument().getLength() > 0) {
                return;
            }
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Tema.textoSuave());
            g2.setFont(getFont());
            java.awt.FontMetrics fm = g2.getFontMetrics();
            Insets in = getInsets();
            int ancho = getWidth() - in.left - in.right;
            int y = in.top + fm.getAscent();
            StringBuilder linea = new StringBuilder();
            for (String palabra : PLACEHOLDER.split(" ")) {
                String prueba = linea.length() == 0 ? palabra : linea + " " + palabra;
                if (fm.stringWidth(prueba) > ancho && linea.length() > 0) {
                    g2.drawString(linea.toString(), in.left, y);
                    y += fm.getHeight();
                    linea = new StringBuilder(palabra);
                } else {
                    linea = new StringBuilder(prueba);
                }
            }
            g2.drawString(linea.toString(), in.left, y);
            g2.dispose();
        }
    };
    private final JLabel estado = new JLabel();
    private final JButton botonInstalar = crearBotonSecundario("Cómo instalar Ollama");
    private final JButton botonDescargar = crearBotonSecundario("Descargar modelo (≈2 GB)");
    private final JButton botonReintentar = crearBotonSecundario("Volver a comprobar");
    private final JProgressBar progreso = new JProgressBar();
    private final JLabel mensaje = new JLabel(" ");
    private final JButton botonLimpiar = crearBotonSecundario("Limpiar");
    private final JButton botonAnalizar = new JButton("Analizar");
    private final JButton botonCancelar = crearBotonSecundario("Cancelar");

    private SwingWorker<?, ?> trabajoActual;

    public PantallaTextoLibre(Consumer<ResultadoAnalisis> alAnalizar) {
        this(alAnalizar, new SeguimientoAnalisis() {
            @Override
            public void iniciar(String enunciado) {
            }

            @Override
            public void recibirParcial(String respuesta) {
            }

            @Override
            public void terminar(String error) {
            }
        });
    }

    PantallaTextoLibre(Consumer<ResultadoAnalisis> alAnalizar, SeguimientoAnalisis seguimiento) {
        this.alAnalizar = alAnalizar;
        this.seguimiento = seguimiento;
        setOpaque(false);
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 14, 0);
        gbc.gridy = 0;
        add(crearTarjetaEnunciado(), gbc);
        gbc.gridy = 1;
        add(crearTarjetaEstado(), gbc);
        gbc.gridy = 2;
        gbc.insets = new Insets(2, 0, 0, 0);
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        add(crearFilaBotones(), gbc);
    }

    /** Enunciado escrito, para conservarlo al cambiar de tema (la ventana se vuelve a crear). */
    public String getEnunciado() {
        return enunciado.getText();
    }

    public void setEnunciado(String texto) {
        enunciado.setText(texto);
    }

    /** Se llama cada vez que el usuario abre esta pestaña. */
    public void alMostrar() {
        comprobarMotor();
        enunciado.requestFocusInWindow();
    }

    // ---------------------------------------------------------------
    // Construcción
    // ---------------------------------------------------------------
    private JPanel crearTarjetaEnunciado() {
        JPanel tarjeta = crearTarjeta();

        JLabel titulo = new JLabel("Describe tu problema");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titulo.setForeground(Tema.tinta());
        // ancho fijo: sin él, el HTML pide todo el texto en una línea y GridBag
        // cae a los tamaños mínimos en ventanas medianas
        JLabel ayuda = new JLabel("<html><div style='width:700px'>Escríbelo como en un enunciado de clase: qué se"
                + " quiere maximizar o minimizar, con qué datos y qué límites hay. La IA lo traduce a Z y"
                + " restricciones, y luego puedes revisarlo en el Editor antes de calcular.</div></html>");
        ayuda.setForeground(Tema.textoSuave());
        JPanel encabezado = new JPanel(new BorderLayout(0, 4));
        encabezado.setOpaque(false);
        encabezado.add(titulo, BorderLayout.NORTH);
        encabezado.add(ayuda, BorderLayout.CENTER);
        tarjeta.add(encabezado, BorderLayout.NORTH);

        enunciado.setLineWrap(true);
        enunciado.setWrapStyleWord(true);
        enunciado.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        enunciado.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, InputEvent.CTRL_DOWN_MASK), "analizar");
        enunciado.getActionMap().put("analizar", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (botonAnalizar.isEnabled()) {
                    analizar();
                }
            }
        });
        JScrollPane scroll = new JScrollPane(enunciado);
        scroll.setBorder(BorderFactory.createLineBorder(Tema.borde()));
        scroll.setPreferredSize(new Dimension(770, 280));
        scroll.setMinimumSize(new Dimension(400, 180));
        tarjeta.add(scroll, BorderLayout.CENTER);

        mensaje.setForeground(ROJO);
        tarjeta.add(mensaje, BorderLayout.SOUTH);
        return tarjeta;
    }

    private JPanel crearTarjetaEstado() {
        JPanel tarjeta = crearTarjeta();
        estado.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tarjeta.add(estado, BorderLayout.WEST);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        progreso.setPreferredSize(new Dimension(100, 6));
        progreso.setVisible(false);
        tarjeta.add(progreso, BorderLayout.SOUTH);
        acciones.add(botonInstalar);
        acciones.add(botonDescargar);
        acciones.add(botonReintentar);
        tarjeta.add(acciones, BorderLayout.EAST);

        botonInstalar.addActionListener(e -> abrirDescargaOllama());
        botonDescargar.addActionListener(e -> descargarModelo());
        botonReintentar.addActionListener(e -> comprobarMotor());
        mostrarEstado("Comprobando motor de IA…", Tema.textoSuave());
        botonInstalar.setVisible(false);
        botonDescargar.setVisible(false);
        return tarjeta;
    }

    private JPanel crearFilaBotones() {
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        fila.setOpaque(false);

        botonAnalizar.setBackground(Tema.acento());
        botonAnalizar.setForeground(Color.WHITE);
        botonAnalizar.setFont(new Font("Segoe UI", Font.BOLD, 16));
        botonAnalizar.setFocusPainted(false);
        botonAnalizar.setPreferredSize(new Dimension(140, 40));
        botonAnalizar.setToolTipText("Analizar el enunciado");
        botonAnalizar.addActionListener(e -> analizar());

        botonLimpiar.setPreferredSize(new Dimension(120, 40));
        botonLimpiar.addActionListener(e -> limpiar());

        botonCancelar.setPreferredSize(new Dimension(120, 40));
        botonCancelar.setVisible(false);
        botonCancelar.addActionListener(e -> {
            if (trabajoActual != null) {
                trabajoActual.cancel(true);
            }
        });

        botonTutor.setPreferredSize(new Dimension(190, 40));
        botonTutor.setToolTipText("Te guía para formular el modelo");
        botonTutor.addActionListener(e -> abrirTutor());

        fila.add(botonLimpiar);
        fila.add(botonTutor);
        fila.add(botonAnalizar);
        fila.add(botonCancelar);
        return fila;
    }

    // ------------------------------------------------------------------ modo tutor (2.4.0)

    private final JButton botonTutor = crearBotonSecundario("Aprender con tutor");
    /** El modelo que el estudiante escribió en el Editor (lo da PrincipalPage), para "Revisar mi modelo". */
    private java.util.function.Supplier<String> modeloDelEditor = () -> null;

    public void setModeloDelEditor(java.util.function.Supplier<String> modeloDelEditor) {
        this.modeloDelEditor = modeloDelEditor;
    }

    /**
     * Modo tutor: la IA guía con preguntas (prompt-tutor.txt) y el estudiante escribe su modelo en
     * el Editor. Mientras tanto, Vertex arma en segundo plano su propio modelo del enunciado (sin
     * mostrarlo): "Revisar mi modelo" se lo pasa al tutor junto con el del estudiante para que diga,
     * en palabras, qué está bien y qué falta.
     */
    private void abrirTutor() {
        String texto = enunciado.getText().trim();
        if (texto.isEmpty()) {
            mostrarError("Escribe primero el enunciado del problema.");
            return;
        }
        VentanaConversacionIA tutor = new VentanaConversacionIA(SwingUtilities.getWindowAncestor(this),
                "Tutor (IA)", com.mycompany.problema.programacion.lineal.ia.ConversacionIA.TUTOR,
                "El tutor te hace preguntas para que armes tú el modelo. Escribe tus respuestas abajo; cuando "
                + "tengas el modelo en el Editor, usa \"Revisar mi modelo\".");
        String[] referencia = {null};
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                ResultadoAnalisis r = new AnalizadorProblema(new ClienteOllama()).analizar(texto);
                if (r.getProblema() == null || !r.isValido()) {
                    return null;
                }
                org.json.JSONObject p = r.getProblema();
                StringBuilder sb = new StringBuilder(p.optString("Tipo")).append(" Z = ").append(p.optString("z"));
                org.json.JSONArray R = p.optJSONArray("R");
                for (int i = 0; R != null && i < R.length(); i++) {
                    sb.append('\n').append(R.optString(i));
                }
                return sb.toString();
            }

            @Override
            protected void done() {
                try {
                    referencia[0] = get();
                } catch (Exception ex) {
                    referencia[0] = null; // sin referencia, el tutor revisa solo contra el enunciado
                }
            }
        }.execute();
        tutor.agregarAccion("Revisar mi modelo", "Revisa el modelo que escribí en el Editor.", () -> {
            String mio = modeloDelEditor.get();
            if (mio == null || mio.isBlank()) {
                JOptionPane.showMessageDialog(tutor, "Escribe primero tu modelo en el Editor (Z y las restricciones).",
                        "Revisar mi modelo", JOptionPane.INFORMATION_MESSAGE);
                return null;
            }
            return "[REVISIÓN]\nEnunciado:\n" + texto + "\n\nModelo del estudiante:\n" + mio
                    + "\n\nModelo de referencia (solo para ti, no lo muestres):\n"
                    + (referencia[0] != null ? referencia[0] : "(todavía no está listo: revisa solo contra el enunciado)");
        });
        tutor.setVisible(true);
        SwingUtilities.invokeLater(() -> tutor.enviar("Quiero aprender a modelar este problema.",
                "Enunciado:\n" + texto + "\n\nGuíame paso a paso para modelarlo. Empieza con la primera pregunta."));
    }

    private static JPanel crearTarjeta() {
        JPanel tarjeta = new JPanel(new BorderLayout(12, 10));
        tarjeta.setBackground(Tema.tarjeta());
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.borde()),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        return tarjeta;
    }

    /** Botón blanco con borde (el botón por defecto de Vertex es el morado de acción principal). */
    static JButton crearBotonSecundario(String texto) {
        JButton b = new JButton(texto);
        b.setFocusPainted(false);
        // se vuelve a aplicar al cambiar de tema en vivo (Recursos.cambiarTemaEnVivo)
        Runnable estilo = () -> {
            b.setBackground(Tema.tarjeta());
            b.setForeground(Tema.tinta());
            b.putClientProperty("FlatLaf.style", "hoverBackground: " + Tema.hex(Tema.hoverSecundario()) + "; pressedBackground: "
                    + Tema.hex(Tema.hoverSecundario().darker()) + "; borderColor: " + Tema.hex(Tema.borde()));
        };
        estilo.run();
        b.putClientProperty(Recursos.REESTILO, estilo);
        b.putClientProperty(Recursos.SECUNDARIO, true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ---------------------------------------------------------------
    // Acciones
    // ---------------------------------------------------------------
    private void limpiar() {
        enunciado.setText("");
        mensaje.setText(" ");
        enunciado.requestFocusInWindow();
    }

    private void comprobarMotor() {
        motor = new ClienteOllama(); // URL y modelo actuales de Ajustes › IA
        botonReintentar.setEnabled(false);
        mostrarEstado("Comprobando motor de IA…", Tema.textoSuave());
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() {
                if (!motor.disponible()) {
                    return 0;
                }
                return motor.modeloInstalado() ? 2 : 1;
            }

            @Override
            protected void done() {
                botonReintentar.setEnabled(true);
                int resultado;
                try {
                    resultado = get();
                } catch (InterruptedException | ExecutionException ex) {
                    resultado = 0;
                }
                botonInstalar.setVisible(resultado == 0);
                botonDescargar.setVisible(resultado == 1);
                if (resultado == 0) {
                    mostrarEstado("Ollama no encontrado: instálalo y ábrelo para usar la IA", ROJO);
                } else if (resultado == 1) {
                    mostrarEstado("Ollama listo, falta descargar el modelo " + motor.getModelo(), AMBAR);
                } else {
                    mostrarEstado("IA lista · " + motor.getModelo(), VERDE);
                }
            }
        }.execute();
    }

    private void mostrarError(String texto) {
        String seguro = texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        mensaje.setText("<html><div style='width:700px'>" + seguro + "</div></html>");
    }

    private void mostrarEstado(String texto, Color color) {
        String hex = String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
        estado.setText("<html><span style='color:" + hex + "'>●</span>&nbsp; " + texto + "</html>");
        estado.setForeground(Tema.tinta());
    }

    private void abrirDescargaOllama() {
        try {
            Desktop.getDesktop().browse(new URI(ClienteOllama.LINK_DESCARGA));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Descarga Ollama desde " + ClienteOllama.LINK_DESCARGA,
                    "Ollama", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void descargarModelo() {
        ocupado(true);
        botonDescargar.setEnabled(false);
        progreso.setVisible(true);
        progreso.setIndeterminate(true);
        mostrarEstado("Descargando " + motor.getModelo() + "…", AMBAR);
        SwingWorker<Void, Double> trabajo = new SwingWorker<Void, Double>() {
            @Override
            protected Void doInBackground() throws Exception {
                motor.descargarModelo(this::publish);
                return null;
            }

            @Override
            protected void process(List<Double> avances) {
                double ultimo = avances.get(avances.size() - 1);
                progreso.setIndeterminate(ultimo < 0);
                if (ultimo >= 0) {
                    progreso.setValue((int) Math.round(ultimo * 100));
                    mostrarEstado("Descargando " + motor.getModelo() + "… " + progreso.getValue() + "%", AMBAR);
                }
            }

            @Override
            protected void done() {
                ocupado(false);
                botonDescargar.setEnabled(true);
                progreso.setVisible(false);
                try {
                    get();
                } catch (CancellationException ex) {
                    // el usuario canceló: se vuelve a comprobar abajo
                } catch (InterruptedException | ExecutionException ex) {
                    mostrarError("No se pudo descargar el modelo: " + causa(ex));
                }
                comprobarMotor();
            }
        };
        trabajoActual = trabajo;
        trabajo.execute();
    }

    private void analizar() {
        motor = new ClienteOllama(); // URL y modelo actuales de Ajustes › IA
        String texto = enunciado.getText().trim();
        if (texto.isEmpty()) {
            mostrarError("Escribe primero el enunciado del problema.");
            return;
        }
        mensaje.setText(" ");
        ocupado(true);
        progreso.setVisible(true);
        progreso.setIndeterminate(true);
        mostrarEstado("Analizando con " + motor.getModelo() + "…", Tema.acento());
        seguimiento.iniciar(texto);
        SwingWorker<ResultadoAnalisis, String> trabajo = new SwingWorker<ResultadoAnalisis, String>() {
            @Override
            protected ResultadoAnalisis doInBackground() throws Exception {
                if (!motor.disponible()) {
                    throw new IllegalStateException("Ollama no está abierto. Instálalo o ábrelo y vuelve a intentarlo.");
                }
                if (!motor.modeloInstalado()) {
                    throw new IllegalStateException("Falta descargar el modelo " + motor.getModelo() + ".");
                }
                if (!Ajustes.iaStreaming()) {
                    return new AnalizadorProblema(motor).analizar(texto);
                }
                return new AnalizadorProblema(motor).analizarConStreaming(texto, trozo -> publish(trozo));
            }

            @Override
            protected void process(List<String> trozos) {
                for (String trozo : trozos) {
                    seguimiento.recibirParcial(trozo);
                }
            }

            @Override
            protected void done() {
                ocupado(false);
                progreso.setVisible(false);
                try {
                    ResultadoAnalisis resultado = get();
                    if (resultado.getProblema() == null) {
                        String error = "La IA no devolvió un modelo legible: " + resultado.getError();
                        seguimiento.terminar(error);
                        mostrarError(error);
                        comprobarMotor();
                        return;
                    }
                    enunciado.setText("");
                    seguimiento.terminar(null);
                    alAnalizar.accept(resultado);
                    mostrarEstado("IA lista · " + motor.getModelo(), VERDE);
                } catch (CancellationException ex) {
                    String error = "Análisis cancelado.";
                    seguimiento.terminar(error);
                    mostrarError(error);
                    comprobarMotor();
                } catch (InterruptedException | ExecutionException ex) {
                    String error = causa(ex);
                    seguimiento.terminar(error);
                    mostrarError(error);
                    comprobarMotor();
                }
            }
        };
        trabajoActual = trabajo;
        trabajo.execute();
    }

    private void ocupado(boolean si) {
        botonAnalizar.setEnabled(!si);
        botonLimpiar.setEnabled(!si);
        botonReintentar.setEnabled(!si);
        enunciado.setEditable(!si);
        botonCancelar.setVisible(si);
        revalidate();
    }

    /** El motivo de un fallo de la IA en palabras (lo usa también la ventana de conversación). */
    static String causa(Exception ex) {
        Throwable t = ex instanceof ExecutionException && ex.getCause() != null ? ex.getCause() : ex;
        if (t instanceof java.net.http.HttpTimeoutException) {
            return "La IA tardó demasiado en responder. Prueba con un enunciado más corto o un modelo más liviano.";
        }
        if (t instanceof java.net.ConnectException) {
            return "No se pudo conectar con Ollama. ¿Está abierto?";
        }
        return t.getMessage() != null ? t.getMessage() : t.toString();
    }
}
