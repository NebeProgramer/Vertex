/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.problema.programacion.lineal;

import java.util.Arrays;
import javax.swing.JOptionPane;
import java.util.regex.*;
import java.util.*;
import java.util.prefs.Preferences;
import com.mycompany.problema.programacion.lineal.parser.ParserLP;
import com.mycompany.problema.programacion.lineal.parser.MapeoVariables;
import com.mycompany.problema.programacion.lineal.parser.EtiquetasProblema;
import com.mycompany.problema.programacion.lineal.algoritmos.MetodoPL;

/**
 *
 * @author PC-ANDERSON
 */
public class PrincipalPage extends javax.swing.JFrame {

    private String Fo;
    private String[] R;
    private final com.mycompany.problema.programacion.lineal.algoritmos.Json_History historial
            = new com.mycompany.problema.programacion.lineal.algoritmos.Json_History();
    /** Nombre del algoritmo que efectivamente se resolvió en el último "Calcular" (para el historial). */
    private String ultimoMetodoResuelto;
    private MenuHistorial menuHistorial;
    private SeleccionMultiAlgoritmo seleccionMulti;
    private EtiquetasProblema etiquetas = EtiquetasProblema.vacias();
    private javax.swing.JButton botonPersonalizar;

    // Pestañas Editor / Texto libre (2.0.0)
    private static final String CARTA_EDITOR = "editor";
    private static final String CARTA_TEXTO = "texto";
    private final java.awt.CardLayout cartas = new java.awt.CardLayout();
    private javax.swing.JPanel areaCartas;
    private PantallaTextoLibre pantallaTextoLibre;
    private javax.swing.JToggleButton tabEditor;
    private javax.swing.JToggleButton tabTexto;
    /** Aviso sobre la tarjeta de Z con lo que dejó la IA (se cierra con ×). */
    private javax.swing.JPanel avisoIA;
    private javax.swing.JLabel textoAvisoIA;

    // Dualidad (2.2.0.1): Z con superíndice P/D y subíndice Max/Min
    private SelectorTipoZ selectorZ;
    /** (?) de la barra de título, para abrirlo con F1. */
    private javax.swing.JButton botonAyuda;
    /** El primal que se dualizó, para volver a él tal cual (null si no hay o el dual se editó y se recalculó). */
    private InstantaneaPrimal instantanea;

    private static final String PREF_X = "ventanaX";
    private static final String PREF_Y = "ventanaY";
    private static final String PREF_W = "ventanaAncho";
    private static final String PREF_H = "ventanaAlto";

    /**
     * Creates new form PrincipalPage
     */
    public PrincipalPage() {
        initComponents();
        if (Marca.hay()) {
            setTitle(Marca.nombre() + " — Programación Lineal"); // edición institucional
        }
        // La lista del .form no conoce los métodos nuevos (Simplex Revisado): se arma
        // desde SeleccionMultiAlgoritmo.NOMBRES para que combo y selector coincidan siempre.
        String[] metodos = new String[SeleccionMultiAlgoritmo.NOMBRES.length + 1];
        metodos[0] = "Decide por mi";
        System.arraycopy(SeleccionMultiAlgoritmo.NOMBRES, 0, metodos, 1, SeleccionMultiAlgoritmo.NOMBRES.length);
        AlgoritmoBox.setModel(new javax.swing.DefaultComboBoxModel<>(metodos));
        Recursos.aplicarIcono(this);
        Dualidad.setDual(false); // cada ventana principal nueva arranca en el primal (recrearVentana restaura el modo)
        ObjetiveFunction.setSoloUnaLinea(true);
        ObjetiveFunction.setBackground(Tema.campo());
        jScrollPane3.getViewport().setBackground(Tema.campo());
        aplicarEstiloPrincipal();
        reorganizarPrincipal();
        instalarFondoTematico();
        instalarMenuHistorial();
        instalarPersonalizacion();
        instalarEscrituraFluida();
        instalarAtajos();
        restaurarPosicionVentana();
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent evt) {
                guardarPosicionVentana();
            }
        });
    }

    private void aplicarEstiloPrincipal() {
        java.awt.Color tinta = Tema.tinta();
        java.awt.Color acento = Tema.acento();

        jPanel1.setBackground(Tema.tarjeta());
        jPanel1.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(Tema.borde()),
                javax.swing.BorderFactory.createEmptyBorder(18, 22, 20, 22)));
        jLabel1.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 20));
        jLabel2.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 20));
        jLabel3.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
        jLabel1.setForeground(tinta);
        jLabel2.setForeground(tinta);
        jLabel3.setForeground(tinta);
        jLabel4.setForeground(Tema.acentoTexto());
        ObjetiveFunction.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 22));
        Restrictions.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 16));
        ZType.putClientProperty("JComponent.roundRect", true);
        CalcButton.setBackground(acento);
        CalcButton.setForeground(java.awt.Color.WHITE);
        CalcButton.setPreferredSize(new java.awt.Dimension(140, 40));
        jScrollPane1.setBorder(javax.swing.BorderFactory.createLineBorder(Tema.borde()));
        jScrollPane3.setBorder(javax.swing.BorderFactory.createLineBorder(Tema.borde()));
    }

    private void reorganizarPrincipal() {
        jPanel1.removeAll();
        jPanel1.setLayout(new java.awt.GridBagLayout());
        jPanel1.setOpaque(false);
        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));

        javax.swing.JPanel objetivo = crearTarjeta();
        javax.swing.JPanel objetivoFila = new javax.swing.JPanel(new java.awt.GridBagLayout());
        objetivoFila.setOpaque(false);
        // "Z" + P/D + Max/Min en vez de la etiqueta y el combo: ZType queda como modelo oculto
        selectorZ = new SelectorTipoZ(ZType, this::alternarPrimalDual);
        agregar(objetivoFila, selectorZ, 0, 0, 0, 0);
        agregar(objetivoFila, jLabel4, 2, 0, 0, 0);
        // Ancho preferido fijo: el campo de Z es de una sola línea y pedía el ancho de todo su texto.
        // Con una Z larga (p. ej. 36 términos) eso no cabía en la ventana y el GridBag pasaba a los
        // tamaños MÍNIMOS de toda la tarjeta: quedaba angosta y los botones se achicaban. El campo
        // igual se estira al ancho de la tarjeta (peso 1) y el texto largo se desplaza dentro de él.
        int altoZ = jScrollPane3.getPreferredSize().height;
        jScrollPane3.setPreferredSize(new java.awt.Dimension(440, altoZ));
        jScrollPane3.setMinimumSize(new java.awt.Dimension(200, altoZ));
        agregar(objetivoFila, jScrollPane3, 3, 0, 1, 1);
        objetivo.add(objetivoFila, java.awt.BorderLayout.CENTER);

        javax.swing.JPanel restricciones = crearTarjeta();
        restricciones.add(jLabel2, java.awt.BorderLayout.NORTH);
        restricciones.add(jScrollPane1, java.awt.BorderLayout.CENTER);
        jScrollPane1.setPreferredSize(new java.awt.Dimension(770, 250));
        jScrollPane1.setMinimumSize(new java.awt.Dimension(400, 180));

        javax.swing.JPanel selector = crearTarjeta();
        selector.add(jLabel3, java.awt.BorderLayout.WEST);
        selector.add(seleccionMulti.getPanel(), java.awt.BorderLayout.CENTER);

        javax.swing.JButton botonLimpiar = PantallaTextoLibre.crearBotonSecundario("Limpiar");
        botonLimpiar.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 15));
        botonLimpiar.setPreferredSize(new java.awt.Dimension(120, 40));
        botonLimpiar.setToolTipText("Borra Z, las restricciones y el algoritmo elegido");
        botonLimpiar.addActionListener(e -> limpiarEditor());
        botonPersonalizar = PantallaTextoLibre.crearBotonSecundario("Personalizar");
        botonPersonalizar.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 15));
        botonPersonalizar.setPreferredSize(new java.awt.Dimension(140, 40));
        botonPersonalizar.addActionListener(e -> abrirPersonalizacion());
        // Una sola fila que nunca se parte: con FlowLayout, al sumar Personalizar los tres botones no
        // cabían en el ancho de la tarjeta y Calcular caía a una segunda fila sin espacio (quedaba cortado).
        // Con GridBag la fila pide su ancho completo y la tarjeta se ensancha lo necesario.
        javax.swing.JPanel botones = new javax.swing.JPanel(new java.awt.GridBagLayout());
        botones.setOpaque(false);
        java.awt.GridBagConstraints gbcBoton = new java.awt.GridBagConstraints();
        gbcBoton.insets = new java.awt.Insets(0, 6, 0, 6);
        for (javax.swing.JButton b : new javax.swing.JButton[]{botonLimpiar, botonPersonalizar, CalcButton}) {
            b.setMinimumSize(b.getPreferredSize()); // que no se achiquen si la ventana es angosta
        }
        botones.add(botonLimpiar, gbcBoton);
        botones.add(botonPersonalizar, gbcBoton);
        botones.add(CalcButton, gbcBoton);
        // mnemónicos (Alt + letra subrayada) y nombres para lectores de pantalla
        botonLimpiar.setMnemonic(java.awt.event.KeyEvent.VK_L);
        botonPersonalizar.setMnemonic(java.awt.event.KeyEvent.VK_P);
        CalcButton.setMnemonic(java.awt.event.KeyEvent.VK_C);
        botonLimpiar.setToolTipText("Borra Z, las restricciones y el algoritmo elegido");
        CalcButton.setToolTipText("Resolver el problema con el método elegido");
        CalcButton.getAccessibleContext().setAccessibleDescription("Resolver el problema con el método elegido");

        java.awt.GridBagConstraints gbc = new java.awt.GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gbc.insets = new java.awt.Insets(0, 0, 14, 0);
        gbc.gridy = 0;
        jPanel1.add(crearAvisoIA(), gbc);
        gbc.gridy = 1;
        jPanel1.add(objetivo, gbc);
        gbc.gridy = 2;
        jPanel1.add(restricciones, gbc);
        gbc.gridy = 3;
        jPanel1.add(selector, gbc);
        gbc.gridy = 4;
        gbc.insets = new java.awt.Insets(2, 0, 0, 0);
        gbc.anchor = java.awt.GridBagConstraints.CENTER;
        gbc.fill = java.awt.GridBagConstraints.NONE;
        jPanel1.add(botones, gbc);
    }

    private javax.swing.JPanel crearAvisoIA() {
        avisoIA = new javax.swing.JPanel(new java.awt.BorderLayout(10, 0));
        textoAvisoIA = new javax.swing.JLabel();
        textoAvisoIA.setForeground(Tema.tinta());
        javax.swing.JButton cerrar = new javax.swing.JButton("×");
        cerrar.putClientProperty("JButton.buttonType", "toolBarButton");
        cerrar.setForeground(Tema.tinta());
        cerrar.setFocusable(false);
        cerrar.setToolTipText("Cerrar aviso");
        cerrar.addActionListener(e -> ocultarAvisoIA());
        avisoIA.add(textoAvisoIA, java.awt.BorderLayout.CENTER);
        avisoIA.add(cerrar, java.awt.BorderLayout.EAST);
        avisoIA.setVisible(false);
        return avisoIA;
    }

    private void mostrarAvisoIA(String html, boolean esError) {
        java.awt.Color fondo = Tema.avisoFondo(esError);
        java.awt.Color borde = Tema.avisoBorde(esError);
        avisoIA.setBackground(fondo);
        avisoIA.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(borde),
                javax.swing.BorderFactory.createEmptyBorder(8, 14, 8, 6)));
        // ancho fijo para que el HTML haga salto de línea en vez de ensanchar la ventana
        textoAvisoIA.setText("<html><div style='width:640px'>" + html + "</div></html>");
        avisoIA.setVisible(true);
        jPanel1.revalidate();
        jPanel1.repaint();
    }

    private void ocultarAvisoIA() {
        if (avisoIA.isVisible()) {
            avisoIA.setVisible(false);
            jPanel1.revalidate();
            jPanel1.repaint();
        }
    }

    // ======================================================================
    // DUALIDAD: superíndice P ⇄ D de Z
    // ======================================================================

    /** Lo que había en el Editor antes de pasar al dual, y el dual que se escribió en su lugar. */
    private static final class InstantaneaPrimal {

        final String fo;
        final String r;
        final String tipo;
        final String foDual;
        final String rDual;
        final String tipoDual;
        final EtiquetasProblema etiquetas;

        InstantaneaPrimal(String fo, String r, String tipo, String foDual, String rDual, String tipoDual,
                EtiquetasProblema etiquetas) {
            this.fo = fo;
            this.r = r;
            this.tipo = tipo;
            this.foDual = foDual;
            this.rDual = rDual;
            this.tipoDual = tipoDual;
            this.etiquetas = etiquetas;
        }

        /** true si el dual sigue tal cual se generó (ni el texto ni Max/Min se tocaron). */
        boolean sigueIgual(String fo, String r, String tipo) {
            return foDual.equals(fo.trim()) && rDual.equals(r.trim()) && tipoDual.equals(tipo);
        }
    }

    /**
     * Clic en el superíndice de Z. Con los campos vacíos solo cambia el modo
     * (la letra con que se escribe). Con un problema escrito:
     * <ul>
     *   <li>P → D: arma el dual (ver {@link com.mycompany.problema.programacion.lineal.algoritmos.Dualizador})
     *       y lo escribe en los campos, en y y con el tipo opuesto
     *       (Z<sub>p</sub>Max → Z<sub>d</sub>Min, Z<sub>p</sub>Min → Z<sub>d</sub>Max).</li>
     *   <li>D → P: si el dual no se editó, vuelve el primal tal como estaba;
     *       si se editó (o se cambió Max/Min), calcula el dual del dual.</li>
     * </ul>
     */
    private void alternarPrimalDual() {
        boolean aDual = !Dualidad.esDual();
        String fo = ObjetiveFunction.getText().trim();
        String rTexto = Restrictions.getText().trim();
        String tipo = String.valueOf(ZType.getSelectedItem());

        // el aviso de un cambio anterior ya no corresponde: cada cambio deja solo el suyo (si tiene)
        ocultarAvisoIA();

        if (fo.isEmpty() && rTexto.isEmpty()) {
            instantanea = null;
            etiquetas = EtiquetasProblema.vacias();
            aplicarModo(aDual);
            return;
        }

        if (!aDual && instantanea != null && instantanea.sigueIgual(fo, rTexto, tipo)) {
            // vuelve lo que escribió el usuario, tal cual: no hace falta avisar nada
            InstantaneaPrimal p = instantanea;
            instantanea = null;
            aplicarModo(false);
            ObjetiveFunction.setText(p.fo);
            Restrictions.setText(p.r);
            ZType.setSelectedItem(p.tipo);
            etiquetas = p.etiquetas;
            seleccionMulti.recalcularCompatibilidad();
            return;
        }

        String[] r = lineasNoVacias(rTexto);
        try {
            verificarLetra(fo, r);
            // mismas validaciones que Calcular, sobre copias (validateAndBuild modifica R)
            String[] rx = new String[r.length];
            for (int i = 0; i < r.length; i++) {
                rx[i] = aX(r[i]);
            }
            validateAndBuild(aX(fo), rx);

            com.mycompany.problema.programacion.lineal.algoritmos.Dualizador.Resultado d
                    = com.mycompany.problema.programacion.lineal.algoritmos.Dualizador.dualizar(
                            fo, r, tipo, Dualidad.letra(), aDual ? 'y' : 'x');
            String rNuevo = String.join("\n", d.getR());
            instantanea = aDual ? new InstantaneaPrimal(fo, rTexto, tipo, d.getFO(), rNuevo, d.getTipo(),
                    etiquetas) : null;
            EtiquetasProblema etiquetasNuevas = MapeoEtiquetasDual.mapear(
                    etiquetas, d, r, Dualidad.letra(), aDual ? 'y' : 'x');

            aplicarModo(aDual);
            ObjetiveFunction.setText(d.getFO());
            Restrictions.setText(rNuevo);
            ZType.setSelectedItem(d.getTipo());
            etiquetas = etiquetasNuevas;

            // corto: la explicación del dual está en la ayuda (?) y el tooltip de la D dice cómo volver;
            // las viñetas de abajo (qué se partió o se multiplicó por −1) son lo que vale la pena leer
            StringBuilder html = new StringBuilder();
            if (aDual) {
                html.append("<b>Problema dual:</b> Z<sub>p</sub> ").append(tipo).append(" &rarr; Z<sub>d</sub> ")
                        .append(d.getTipo());
            } else {
                // sin motivo: pasa tanto si se editó el dual como si se escribió directamente en D
                html.append("<b>Dual del dual</b>");
            }
            for (String paso : d.getPasos()) {
                html.append("<br>• ").append(escaparHtml(paso));
            }
            mostrarAvisoIA(html.toString(), false);
            seleccionMulti.recalcularCompatibilidad();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    (aDual ? "No se pudo pasar al problema dual:\n" : "No se pudo volver al problema primal:\n")
                    + mensajeConLetra(ex.getMessage()),
                    "Dualidad", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Cambia el modo P/D en toda la ventana: estado global, superíndice, letra de los campos y selector. */
    private void aplicarModo(boolean dual) {
        Dualidad.setDual(dual);
        selectorZ.setModoDual(dual);
        ObjetiveFunction.setLetraVariable(Dualidad.letra());
        Restrictions.setLetraVariable(Dualidad.letra());
        seleccionMulti.recalcularCompatibilidad();
    }

    /** Las líneas con texto de las restricciones. */
    private static String[] lineasNoVacias(String texto) {
        List<String> lineas = new ArrayList<>();
        for (String linea : texto.split("\\r?\\n")) {
            if (!linea.trim().isEmpty()) {
                lineas.add(linea);
            }
        }
        return lineas.toArray(new String[0]);
    }

    /**
     * Los algoritmos y los parsers leen x1, x2...: en el dual, el texto
     * del usuario (y1, y2...) se traduce antes de usarlo. En el primal
     * devuelve el mismo texto.
     */
    private static String aX(String texto) {
        return com.mycompany.problema.programacion.lineal.algoritmos.Dualizador.aLetraX(texto, Dualidad.letra());
    }

    /** Lo contrario de {@link #aX}: vuelve a escribir en y lo que se tradujo (para el historial). */
    private static String deX(String texto) {
        if (texto == null || !Dualidad.esDual()) {
            return texto;
        }
        return texto.replaceAll("[xX](\\d+)", "y$1");
    }

    private static String[] deX(String[] textos) {
        if (textos == null || !Dualidad.esDual()) {
            return textos;
        }
        String[] r = new String[textos.length];
        for (int i = 0; i < textos.length; i++) {
            r[i] = deX(textos[i]);
        }
        return r;
    }

    /** La letra que se puede escribir en Z y en las restricciones: x en el primal, y en el dual. */
    private static boolean esLetraVariable(char c) {
        return Character.toLowerCase(c) == Dualidad.letra();
    }

    /** Los mensajes de error de los parsers hablan de x: en el dual se muestran con y. */
    private static String mensajeConLetra(String mensaje) {
        if (mensaje == null || !Dualidad.esDual()) {
            return mensaje;
        }
        return mensaje.replaceAll("(?<![A-Za-z])x(\\d+)", "y$1").replace("(x1, x2, ...)", "(y1, y2, ...)")
                .replace("xij", "yij");
    }

    /** Texto pegado con la otra letra (x en el dual, y en el primal): se avisa en vez de leerlo mal. */
    private static void verificarLetra(String fo, String[] r) {
        char otra = Dualidad.esDual() ? 'x' : 'y';
        Pattern p = Pattern.compile("[" + otra + Character.toUpperCase(otra) + "]\\d");
        boolean hay = p.matcher(fo).find();
        for (String linea : r) {
            hay |= p.matcher(linea).find();
        }
        if (hay) {
            throw new IllegalArgumentException(Dualidad.esDual()
                    ? "En el problema dual las variables se escriben con y (y1, y2, ...)."
                    : "En el problema primal las variables se escriben con x (x1, x2, ...).");
        }
    }

    /** Botón "Limpiar" del Editor: deja Z, restricciones, tipo y algoritmo como al abrir la app. */
    private void limpiarEditor() {
        boolean hayTexto = !ObjetiveFunction.getText().trim().isEmpty()
                || !Restrictions.getText().trim().isEmpty();
        if (hayTexto && !DialogoConfirmacion.mostrar(this, "Limpiar",
                "¿Borrar la función objetivo, las restricciones y el algoritmo elegido?",
                "Sí, limpiar", "Cancelar")) {
            return;
        }
        ObjetiveFunction.setText("");
        Restrictions.setText("");
        etiquetas = EtiquetasProblema.vacias();
        ZType.setSelectedIndex(0);
        instantanea = null;
        enunciadoDelProblema = null;
        aplicarModo(false);
        seleccionMulti.seleccionarUno(null); // vuelve a "Decide por mi"
        ocultarAvisoIA();
        ObjetiveFunction.requestFocusInWindow();
    }

    /**
     * Recibe el modelo que armó la IA, lo inyecta en el Editor con el mismo
     * código del historial y deja un aviso con lo que haya que revisar
     * (errores del parser, algoritmos omitidos por incompatibles...).
     */
    private void cargarDesdeIA(com.mycompany.problema.programacion.lineal.ia.ResultadoAnalisis resultado) {
        org.json.JSONObject problema = resultado.getProblema();
        String enunciadoAnalizado = enunciadoDelProblema;
        menuHistorial.inyectar(problema);
        // inyectar() vacía el enunciado si el modelo aún no está guardado en el historial.
        enunciadoDelProblema = enunciadoAnalizado;

        List<String> avisos = new ArrayList<>(resultado.getAdvertencias());
        if (problema.has("Etiquetas")) {
            avisos.add("La IA nombró las variables y restricciones: cámbialos en Personalizar (Ctrl + P).");
        }
        List<String> marcados = seleccionMulti.getSeleccionados();
        org.json.JSONArray pedidos = problema.optJSONArray("Metodos");
        if (pedidos != null) {
            for (int i = 0; i < pedidos.length(); i++) {
                String nombre = pedidos.optString(i, "");
                if (!marcados.contains(nombre)) {
                    String motivo = motivoIncompatible(nombre, marcados);
                    avisos.add("Se omitió " + nombre + (motivo != null ? ": " + motivo.toLowerCase() : "") + ".");
                }
            }
        }

        StringBuilder html = new StringBuilder();
        if (resultado.isValido()) {
            html.append("<b>Modelo generado por la IA.</b> Revisa Z y las restricciones antes de calcular.");
        } else {
            html.append("<b>La IA no logró un modelo válido:</b> ")
                    .append(escaparHtml(resultado.getError()))
                    .append("<br>Corrígelo aquí antes de calcular.");
        }
        for (String aviso : avisos) {
            html.append("<br>• ").append(escaparHtml(aviso));
        }
        mostrarAvisoIA(html.toString(), !resultado.isValido());
    }

    private void iniciarAnalisisIA(String enunciado) {
        funcionAntesDeAnalisis = ObjetiveFunction.getText();
        restriccionesAntesDeAnalisis = Restrictions.getText();
        tipoAntesDeAnalisis = String.valueOf(ZType.getSelectedItem());
        enunciadoAntesDeAnalisis = enunciadoDelProblema;
        enunciadoDelProblema = enunciado;
        calcularHabilitadoAntesDeAnalisis = CalcButton.isEnabled();
        funcionParcialRecibida = false;
        restriccionesParcialesRecibidas = false;
        ocultarAvisoIA();
        mostrarPantalla(CARTA_EDITOR);
        ObjetiveFunction.setEditable(false);
        Restrictions.setEditable(false);
        CalcButton.setEnabled(false);
        ObjetiveFunction.setText(".");
        Restrictions.setText(".");
        int[] fase = {1};
        animacionAnalisisIA = new javax.swing.Timer(350, e -> {
            fase[0] = fase[0] % 3 + 1;
            String puntos = ".".repeat(fase[0]);
            if (!funcionParcialRecibida) {
                ObjetiveFunction.setText(puntos);
            }
            if (!restriccionesParcialesRecibidas) {
                Restrictions.setText(puntos);
            }
        });
        animacionAnalisisIA.start();
    }

    private void actualizarAnalisisIA(String respuestaParcial) {
        if (respuestaParcial.isEmpty()) {
            funcionParcialRecibida = false;
            restriccionesParcialesRecibidas = false;
            ObjetiveFunction.setText(".");
            Restrictions.setText(".");
            return;
        }
        String z = com.mycompany.problema.programacion.lineal.ia.AnalizadorProblema
                .valorParcial(respuestaParcial, "z", 0);
        if (z != null && !z.isEmpty()) {
            funcionParcialRecibida = true;
            ObjetiveFunction.setText(z);
        }
        List<String> restricciones = new ArrayList<>();
        for (int i = 0; ; i++) {
            String restriccion = com.mycompany.problema.programacion.lineal.ia.AnalizadorProblema
                    .valorParcial(respuestaParcial, "restriccion", i);
            if (restriccion == null) {
                break;
            }
            if (!restriccion.isEmpty()) {
                restricciones.add(restriccion);
            }
        }
        if (!restricciones.isEmpty()) {
            restriccionesParcialesRecibidas = true;
            Restrictions.setText(String.join("\n", restricciones));
        }
    }

    private void terminarAnalisisIA(String error) {
        if (animacionAnalisisIA != null) {
            animacionAnalisisIA.stop();
            animacionAnalisisIA = null;
        }
        ObjetiveFunction.setEditable(true);
        Restrictions.setEditable(true);
        CalcButton.setEnabled(calcularHabilitadoAntesDeAnalisis);
        if (error != null) {
            ObjetiveFunction.setText(funcionAntesDeAnalisis == null ? "" : funcionAntesDeAnalisis);
            Restrictions.setText(restriccionesAntesDeAnalisis == null ? "" : restriccionesAntesDeAnalisis);
            if (tipoAntesDeAnalisis != null) {
                ZType.setSelectedItem(tipoAntesDeAnalisis);
            }
            enunciadoDelProblema = enunciadoAntesDeAnalisis;
            mostrarAvisoIA("<b>No se pudo analizar el enunciado.</b> " + escaparHtml(error), true);
        }
        funcionAntesDeAnalisis = null;
        restriccionesAntesDeAnalisis = null;
        tipoAntesDeAnalisis = null;
        enunciadoAntesDeAnalisis = null;
        funcionParcialRecibida = false;
        restriccionesParcialesRecibidas = false;
    }

    private static String escaparHtml(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void mostrarPantalla(String carta) {
        cartas.show(areaCartas, carta);
        tabEditor.setSelected(CARTA_EDITOR.equals(carta));
        tabTexto.setSelected(CARTA_TEXTO.equals(carta));
        if (CARTA_TEXTO.equals(carta)) {
            pantallaTextoLibre.alMostrar();
        } else {
            ObjetiveFunction.requestFocusInWindow();
        }
    }

    /** Firma discreta "Un producto ND" bajo el logo de Vertex (ND Studios). */
    private javax.swing.JPanel crearFirmaMarca() {
        javax.swing.JPanel firma = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 4, 0));
        firma.setOpaque(false);
        firma.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        javax.swing.JLabel texto = new javax.swing.JLabel("Un producto");
        texto.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 11));
        texto.setForeground(new java.awt.Color(110, 122, 136)); // va sobre la tarjeta blanca del logo
        firma.add(texto);
        javax.swing.ImageIcon marca = Recursos.obtenerMarcaND(12);
        javax.swing.JLabel logo = marca != null ? new javax.swing.JLabel(marca) : new javax.swing.JLabel("ND Studios");
        if (marca == null) {
            logo.setFont(texto.getFont().deriveFont(java.awt.Font.BOLD));
            logo.setForeground(texto.getForeground());
        }
        firma.add(logo);
        firma.setToolTipText("ND Studios");
        texto.setToolTipText("ND Studios");
        logo.setToolTipText("ND Studios");
        return firma;
    }

    /**
     * Engranaje de Ajustes en la barra de título, justo después del título (hasta la 2.3 aquí iba el
     * interruptor ☀ | 🌙; el tema ahora está en Ajustes › Apariencia, para que la barra no se llene).
     * FlatLaf dibuja la barra de título y deja embeber una JMenuBar; para que el botón quede pegado al
     * título (y no antes), el título se dibuja como etiqueta de la propia barra y se oculta el de FlatLaf.
     */
    private void instalarBotonTemaEnBarraTitulo() {
        getRootPane().putClientProperty("JRootPane.titleBarShowTitle", false);

        javax.swing.JLabel titulo = new javax.swing.JLabel(getTitle());
        titulo.putClientProperty("JComponent.titleBarCaption", true); // arrastrar desde el título sigue moviendo la ventana
        titulo.setForeground(Tema.tinta());
        titulo.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 0, 10));

        javax.swing.JButton boton = new javax.swing.JButton(new IconoEngranaje());
        boton.putClientProperty("JButton.buttonType", "toolBarButton");
        boton.setFocusable(false);
        boton.setToolTipText("Ajustes");
        boton.getAccessibleContext().setAccessibleName("Ajustes");
        boton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        boton.addActionListener(e -> abrirAjustes(null));

        // (?) a la derecha, como en las ventanas de resultados: cómo formular un problema
        javax.swing.JButton ayuda = new javax.swing.JButton("(?)");
        ayuda.putClientProperty("JButton.buttonType", "toolBarButton");
        ayuda.setFocusable(false);
        ayuda.setForeground(Tema.tinta());
        ayuda.setToolTipText("Cómo formular un problema y escribirlo en Vertex");
        ayuda.getAccessibleContext().setAccessibleName("Ayuda: cómo formular un problema");
        botonAyuda = ayuda;
        ayuda.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        // se lee el modo al hacer clic: con D muestra cómo se formula y se lee el problema dual
        ayuda.addActionListener(e -> {
            boolean dual = Dualidad.esDual();
            Recursos.mostrarVentanaUnica(this, "ayudaFormulacion", ayuda,
                    () -> new VentanaAyudaAlgoritmo(this,
                            dual ? "Formulación del problema dual" : "Formulación de un problema", null,
                            Dualidad.teoria(VentanaAyudaAlgoritmo.TEORIA_FORMULACION,
                                    VentanaAyudaAlgoritmo.TEORIA_FORMULACION_DUAL)));
        });

        javax.swing.JMenuBar barra = new javax.swing.JMenuBar();
        barra.add(titulo);
        barra.add(boton);
        barra.add(javax.swing.Box.createHorizontalGlue());
        barra.add(ayuda);
        setJMenuBar(barra);
    }

    /**
     * Ícono de Ajustes: un engranaje de 8 dientes con un agujero al centro.
     * Se dibuja a mano para que tome el color del tema (un emoji ⚙ sale sin
     * color o como un cuadro en Swing).
     */
    private static final class IconoEngranaje implements javax.swing.Icon {

        private static final int LADO = 20;

        @Override
        public int getIconWidth() {
            return LADO;
        }

        @Override
        public int getIconHeight() {
            return LADO;
        }

        @Override
        public void paintIcon(java.awt.Component c, java.awt.Graphics g0, int x, int y) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) g0.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.translate(x + LADO / 2.0, y + LADO / 2.0);
            java.awt.geom.Area engranaje = new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Double(-6.5, -6.5, 13, 13));
            for (int k = 0; k < 8; k++) {
                java.awt.geom.Area diente = new java.awt.geom.Area(
                        new java.awt.geom.RoundRectangle2D.Double(-1.8, -9.5, 3.6, 5, 1.2, 1.2));
                diente.transform(java.awt.geom.AffineTransform.getRotateInstance(Math.PI / 4 * k));
                engranaje.add(diente);
            }
            engranaje.subtract(new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Double(-2.8, -2.8, 5.6, 5.6)));
            g.setColor(Tema.tinta());
            g.fill(engranaje);
            g.dispose();
        }
    }

    /** Abre Ajustes en una categoría (null = la primera). */
    void abrirAjustes(String categoria) {
        Recursos.mostrarVentanaUnica(this, "ajustes", Recursos.buscarBotonBarraTitulo(this, "Ajustes"),
                () -> new VentanaAjustes(this, categoria, this::abrirAjustes));
    }

    /** Selector de pantalla tipo segmentado, al lado del logo. */
    private javax.swing.JPanel crearPestanas() {
        tabEditor = crearPestana("Editor", "Escribe Z y las restricciones a mano");
        tabTexto = crearPestana("Texto libre (IA)", "Describe el problema en palabras y deja que la IA lo modele");
        javax.swing.ButtonGroup grupo = new javax.swing.ButtonGroup();
        grupo.add(tabEditor);
        grupo.add(tabTexto);
        tabEditor.setSelected(true);
        tabEditor.addActionListener(e -> mostrarPantalla(CARTA_EDITOR));
        tabTexto.addActionListener(e -> mostrarPantalla(CARTA_TEXTO));

        javax.swing.JPanel tarjeta = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 4, 0));
        tarjeta.setBackground(Tema.tarjeta());
        tarjeta.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(Tema.borde()),
                javax.swing.BorderFactory.createEmptyBorder(6, 6, 6, 6)));
        tarjeta.add(tabEditor);
        tarjeta.add(tabTexto);
        return tarjeta;
    }

    private javax.swing.JToggleButton crearPestana(String texto, String tooltip) {
        javax.swing.JToggleButton b = new javax.swing.JToggleButton(texto);
        b.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setToolTipText(tooltip);
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        Runnable estilo = () -> b.putClientProperty("FlatLaf.style", "background: " + Tema.hex(Tema.tarjeta())
                + "; foreground: " + Tema.hex(Tema.tinta())
                + "; selectedBackground: " + Tema.hex(Tema.seleccionFondo()) + "; selectedForeground: " + Tema.hex(Tema.seleccionTexto()) + ";"
                + " hoverBackground: " + Tema.hex(Tema.hoverSecundario()) + "; borderWidth: 0; focusWidth: 0; arc: 8");
        estilo.run();
        b.putClientProperty(Recursos.REESTILO, estilo); // se vuelve a aplicar al cambiar de tema en vivo
        return b;
    }

    /** Envuelve una pantalla para que quede centrada dentro de su carta. */
    private static javax.swing.JPanel centrada(java.awt.Component contenido) {
        javax.swing.JPanel carta = new javax.swing.JPanel(new java.awt.GridBagLayout());
        carta.setOpaque(false);
        java.awt.GridBagConstraints gbc = new java.awt.GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = java.awt.GridBagConstraints.CENTER;
        gbc.insets = new java.awt.Insets(0, 20, 20, 20);
        carta.add(contenido, gbc);
        return carta;
    }

    private javax.swing.JPanel crearTarjeta() {
        javax.swing.JPanel tarjeta = new javax.swing.JPanel(new java.awt.BorderLayout(12, 10));
        tarjeta.setBackground(Tema.tarjeta());
        tarjeta.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(Tema.borde()),
                javax.swing.BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        return tarjeta;
    }

    private void agregar(javax.swing.JPanel panel, java.awt.Component componente,
            int x, int y, double pesoX, double pesoY) {
        java.awt.GridBagConstraints gbc = new java.awt.GridBagConstraints();
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.weightx = pesoX;
        gbc.weighty = pesoY;
        gbc.fill = pesoX > 0 || pesoY > 0
                ? java.awt.GridBagConstraints.BOTH : java.awt.GridBagConstraints.NONE;
        gbc.insets = new java.awt.Insets(0, 0, 0, 10);
        panel.add(componente, gbc);
    }

    /** Arma el botón hamburguesa y el panel de historial. */
    private void instalarMenuHistorial() {
        menuHistorial = new MenuHistorial(historial, ObjetiveFunction, ZType, Restrictions, seleccionMulti);
        menuHistorial.instalarEn(this, getLayeredPane(), getWidth(), getHeight());
        // un problema del historial (o de la IA) trae su propio modo: no se dualiza, ya viene escrito
        menuHistorial.setAlCambiarModo(dual -> {
            instantanea = null;
            aplicarModo(dual);
        });
        menuHistorial.setAlCargarEtiquetas(cargadas -> {
            etiquetas = cargadas;
        });
        // un problema del historial con su enunciado lo devuelve a Texto libre (para volver a analizarlo)
        menuHistorial.setAlCargarEnunciado(enunciado -> {
            enunciadoDelProblema = enunciado;
            if (enunciado != null && pantallaTextoLibre != null) {
                pantallaTextoLibre.setEnunciado(enunciado);
            }
        });
        menuHistorial.setAlInyectar(() -> {
            if (!tabEditor.isSelected()) {
                mostrarPantalla(CARTA_EDITOR);
            }
        });
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent evt) {
                menuHistorial.reposicionar(getWidth(), getHeight());
            }

            @Override
            public void componentShown(java.awt.event.ComponentEvent evt) {
                menuHistorial.reposicionar(getWidth(), getHeight());
            }
        });
    }

    private void instalarPersonalizacion() {
        javax.swing.event.DocumentListener listener = new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                actualizarEstadoPersonalizacion();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                actualizarEstadoPersonalizacion();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                actualizarEstadoPersonalizacion();
            }
        };
        ObjetiveFunction.getDocument().addDocumentListener(listener);
        Restrictions.getDocument().addDocumentListener(listener);
        seleccionMulti.setAlCambiarSeleccion(this::actualizarEstadoPersonalizacion);
        AlgoritmoBox.addActionListener(e -> actualizarEstadoPersonalizacion());
        actualizarEstadoPersonalizacion();
    }

    // ------------------------------------------------------------------ escritura fluida (2.4.0)

    /** Revisa Z y las restricciones medio segundo después de la última tecla (validación en vivo). */
    private javax.swing.Timer timerValidacion;

    /**
     * Tab que autocompleta, validación en vivo y nombres accesibles de los campos del Editor.
     * Las dos primeras se pueden apagar en Ajustes › Editor; se leen en cada tecla, así que el
     * cambio se nota sin reabrir la ventana.
     */
    private void instalarEscrituraFluida() {
        for (SubIndiceTextPane campo : new SubIndiceTextPane[]{ObjetiveFunction, Restrictions}) {
            boolean esZ = campo == ObjetiveFunction;
            // Tab queda para autocompletar: moverse entre controles es Ctrl + Tab (y Shift + Tab hacia atrás)
            campo.setFocusTraversalKeys(java.awt.KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS,
                    java.util.Collections.singleton(javax.swing.KeyStroke.getKeyStroke(
                            java.awt.event.KeyEvent.VK_TAB, java.awt.event.InputEvent.CTRL_DOWN_MASK)));
            campo.setFocusTraversalKeys(java.awt.KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, new java.util.HashSet<>(
                    java.util.Arrays.asList(
                            javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_TAB, java.awt.event.InputEvent.SHIFT_DOWN_MASK),
                            javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_TAB,
                                    java.awt.event.InputEvent.CTRL_DOWN_MASK | java.awt.event.InputEvent.SHIFT_DOWN_MASK))));
            campo.getInputMap(javax.swing.JComponent.WHEN_FOCUSED)
                    .put(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_TAB, 0), "vertex.autocompletar");
            campo.getActionMap().put("vertex.autocompletar", new javax.swing.AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    autocompletar(campo, esZ);
                }
            });
            instalarAtajoHistorial(campo);
            campo.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(javax.swing.event.DocumentEvent e) {
                    programarValidacion();
                }

                @Override
                public void removeUpdate(javax.swing.event.DocumentEvent e) {
                    programarValidacion();
                }

                @Override
                public void changedUpdate(javax.swing.event.DocumentEvent e) {
                    // cambios de formato (subíndices): no es texto nuevo
                }
            });
        }
        // al salir de una línea se revisa enseguida (la línea en la que se escribe no se marca)
        Restrictions.addCaretListener(new javax.swing.event.CaretListener() {
            private int lineaAnterior = -1;

            @Override
            public void caretUpdate(javax.swing.event.CaretEvent e) {
                int linea = Restrictions.lineaDelCursor();
                if (linea != lineaAnterior) {
                    lineaAnterior = linea;
                    programarValidacion();
                }
            }
        });
        ObjetiveFunction.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                programarValidacion();
            }
        });
        Restrictions.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                programarValidacion();
            }
        });
        timerValidacion = new javax.swing.Timer(500, e -> validarEnVivo());
        timerValidacion.setRepeats(false);

        ObjetiveFunction.getAccessibleContext().setAccessibleName("Función objetivo Z");
        Restrictions.getAccessibleContext().setAccessibleName("Restricciones, una por línea");
        // Calcular solo escuchaba el clic del mouse: con Espacio, Enter, Alt + C o Ctrl + Enter no hacía nada
        CalcButton.addActionListener(e -> {
            if (!(java.awt.EventQueue.getCurrentEvent() instanceof java.awt.event.MouseEvent)) {
                CalcButtonMouseClicked(null);
            }
        });
    }

    private void instalarAtajoHistorial(SubIndiceTextPane campo) {
        javax.swing.KeyStroke tecla = javax.swing.KeyStroke.getKeyStroke(
                java.awt.event.KeyEvent.VK_H, java.awt.event.InputEvent.CTRL_DOWN_MASK);
        javax.swing.AbstractAction accion = new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (menuHistorial != null) {
                    menuHistorial.alternar();
                }
            }
        };
        campo.getInputMap(javax.swing.JComponent.WHEN_FOCUSED).put(tecla, "vertex.historial");
        campo.getInputMap(javax.swing.JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(tecla, "vertex.historial");
        campo.getActionMap().put("vertex.historial", accion);

        // JTextComponent también consulta su Keymap, donde Ctrl + H suele borrar el carácter anterior.
        javax.swing.text.Keymap propio = javax.swing.text.JTextComponent.addKeymap(
                "vertex.historial." + System.identityHashCode(campo), campo.getKeymap());
        propio.addActionForKeyStroke(tecla, accion);
        campo.setKeymap(propio);
    }

    /** Escribe lo que corresponde según lo que hay antes del cursor (ver AutocompletadoTab). */
    private void autocompletar(SubIndiceTextPane campo, boolean esZ) {
        if (!Ajustes.autocompletarTab()) {
            campo.transferFocus(); // apagado: Tab vuelve a moverse al siguiente control
            return;
        }
        try {
            int posicion = campo.getCaretPosition();
            javax.swing.text.Element linea = campo.getDocument().getDefaultRootElement()
                    .getElement(campo.getDocument().getDefaultRootElement().getElementIndex(posicion));
            String antes = campo.getDocument().getText(linea.getStartOffset(), posicion - linea.getStartOffset());
            String texto = com.mycompany.problema.programacion.lineal.parser.AutocompletadoTab.completar(
                    antes, ObjetiveFunction.getText(), Dualidad.letra(), esZ);
            if (!texto.isEmpty()) {
                campo.replaceSelection(texto);
            }
        } catch (javax.swing.text.BadLocationException ex) {
            // posición inválida: no se completa nada
        }
    }

    private void programarValidacion() {
        if (timerValidacion != null) {
            timerValidacion.restart();
        }
    }

    /**
     * Subraya en rojo Z o las restricciones con error (Ajustes › Editor › Validación en vivo). No marca
     * la línea en la que está el cursor mientras se escribe: se marca al salir de ella o del campo.
     */
    private void validarEnVivo() {
        if (!Ajustes.validacionEnVivo()) {
            ObjetiveFunction.setErroresPorLinea(Collections.emptyMap());
            Restrictions.setErroresPorLinea(Collections.emptyMap());
            return;
        }
        java.util.Map<Integer, String> erroresZ = new java.util.HashMap<>();
        java.util.Map<Integer, String> erroresR = new java.util.HashMap<>();
        erroresEditor(erroresZ, erroresR);
        if (ObjetiveFunction.isFocusOwner()) {
            erroresZ.clear();
        }
        if (Restrictions.isFocusOwner()) {
            erroresR.remove(Restrictions.lineaDelCursor());
        }
        ObjetiveFunction.setErroresPorLinea(erroresZ);
        Restrictions.setErroresPorLinea(erroresR);
    }

    /** Errores de cada línea del Editor, por número de línea (Z siempre es la línea 0 de su campo). */
    private void erroresEditor(java.util.Map<Integer, String> erroresZ, java.util.Map<Integer, String> erroresR) {
        char letra = Dualidad.letra();
        String fo = ObjetiveFunction.getText();
        String errorZ = com.mycompany.problema.programacion.lineal.parser.ValidadorLinea.errorFuncionObjetivo(fo, letra);
        if (errorZ != null) {
            erroresZ.put(0, errorZ);
        }
        java.util.Set<Integer> variablesZ = errorZ == null
                ? com.mycompany.problema.programacion.lineal.parser.ValidadorLinea.variablesDe(fo, letra) : null;
        String[] lineas = Restrictions.getText().split("\\r?\\n", -1);
        for (int i = 0; i < lineas.length; i++) {
            String error = com.mycompany.problema.programacion.lineal.parser.ValidadorLinea
                    .errorRestriccion(lineas[i], letra, variablesZ);
            if (error != null) {
                erroresR.put(i, error);
            }
        }
    }

    /**
     * Después de un error al calcular: marca las líneas con error (aunque la validación en vivo esté
     * apagada) y lleva el cursor a la primera, para que se vea dónde está.
     */
    private void senalarError() {
        java.util.Map<Integer, String> erroresZ = new java.util.TreeMap<>();
        java.util.Map<Integer, String> erroresR = new java.util.TreeMap<>();
        erroresEditor(erroresZ, erroresR);
        ObjetiveFunction.setErroresPorLinea(erroresZ);
        Restrictions.setErroresPorLinea(erroresR);
        if (!erroresZ.isEmpty()) {
            ObjetiveFunction.irALinea(0);
        } else if (!erroresR.isEmpty()) {
            Restrictions.irALinea(((java.util.TreeMap<Integer, String>) erroresR).firstKey());
        }
    }

    // ------------------------------------------------------------------ atajos de teclado (2.4.0)

    /** Atajos de la ventana principal (la lista completa está en Atajos y en la ayuda de Ajustes). */
    private void instalarAtajos() {
        javax.swing.JRootPane raiz = getRootPane();
        int ventana = javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW;
        int ctrl = java.awt.event.InputEvent.CTRL_DOWN_MASK;
        int alt = java.awt.event.InputEvent.ALT_DOWN_MASK;
        atajo(raiz, java.awt.event.KeyEvent.VK_ENTER, ctrl, ventana, () -> {
            if (tabEditor == null || tabEditor.isSelected()) {
                CalcButtonMouseClicked(null);
            }
        });
        atajo(raiz, java.awt.event.KeyEvent.VK_L, ctrl, ventana, () -> {
            if (tabEditor == null || tabEditor.isSelected()) {
                limpiarEditor();
            }
        });
        atajo(raiz, java.awt.event.KeyEvent.VK_P, ctrl, ventana, () -> {
            if (botonPersonalizar != null && botonPersonalizar.isEnabled()) {
                abrirPersonalizacion();
            }
        });
        atajo(raiz, java.awt.event.KeyEvent.VK_COMMA, ctrl, ventana, () -> abrirAjustes(null));
        atajo(raiz, java.awt.event.KeyEvent.VK_H, ctrl, ventana, () -> {
            if (menuHistorial != null) {
                menuHistorial.alternar();
            }
        });
        atajo(raiz, java.awt.event.KeyEvent.VK_F1, 0, ventana, () -> {
            if (botonAyuda != null) {
                botonAyuda.doClick();
            }
        });
        atajo(raiz, java.awt.event.KeyEvent.VK_D, alt, ventana, this::alternarPrimalDual);
        atajo(raiz, java.awt.event.KeyEvent.VK_M, alt, ventana, () -> {
            if (selectorZ != null) {
                selectorZ.alternarTipo();
            }
        });
    }

    private static void atajo(javax.swing.JComponent componente, int tecla, int modificadores, int condicion, Runnable accion) {
        String nombre = "vertex.atajo." + tecla + "." + modificadores;
        componente.getInputMap(condicion).put(javax.swing.KeyStroke.getKeyStroke(tecla, modificadores), nombre);
        componente.getActionMap().put(nombre, new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                accion.run();
            }
        });
    }

    private void actualizarEstadoPersonalizacion() {
        if (botonPersonalizar == null) {
            return;
        }
        String fo = ObjetiveFunction.getText();
        String textoRestricciones = Restrictions.getText();
        List<String> variables = variablesActuales(fo, textoRestricciones);
        List<String> restricciones = restriccionesEditor(textoRestricciones);
        String motivo = motivoPersonalizacion(fo, textoRestricciones, variables, restricciones);
        botonPersonalizar.setEnabled(motivo == null);
        botonPersonalizar.setToolTipText(motivo == null
                ? "Personalizar nombres visibles de variables y restricciones"
                : motivo);
    }

    private String motivoPersonalizacion(String fo, String textoRestricciones,
            List<String> variables, List<String> restricciones) {
        if (fo.trim().isEmpty() && textoRestricciones.trim().isEmpty()) {
            return "Inserte un problema de programación lineal.";
        }
        if (fo.trim().isEmpty()) {
            return "Ingrese la función objetivo para continuar.";
        }
        if (!funcionObjetivoCompleta(fo)) {
            return "Complete la función objetivo antes de personalizar.";
        }
        if (restricciones.isEmpty()) {
            return "Agregue al menos una restricción completa.";
        }
        if (!restriccionesCompletas(restricciones)) {
            return "Complete todas las restricciones antes de personalizar.";
        }
        if (variables.isEmpty()) {
            return "Escriba variables de decisión en el problema.";
        }

        // desde la 2.4.0 Húngaro y Costos Duales también se personalizan (filas y columnas): ver esProblemaXij
        return null;
    }

    /**
     * true si el problema se resuelve como matriz de transporte o asignación (Húngaro o Costos
     * Duales, elegidos a mano o por "Decide por mí"): Personalizar nombra filas y columnas.
     */
    private boolean esProblemaXij(String fo, List<String> restricciones) {
        if (Dualidad.esDual()) {
            return false;
        }
        List<String> seleccionados = seleccionMulti.isModoMultiActivo()
                ? seleccionMulti.getSeleccionados()
                : Collections.singletonList(String.valueOf(AlgoritmoBox.getSelectedItem()));
        for (String nombre : seleccionados) {
            if (usaMatrizXij(nombre)) {
                return true;
            }
        }
        if (seleccionados.contains("Decide por mi")) {
            String[] r = restricciones.toArray(new String[0]);
            return checkHungaro(r, fo, 0) || checkCostosDuales(r, fo, 0);
        }
        return false;
    }

    static boolean funcionObjetivoCompleta(String fo) {
        try {
            return !com.mycompany.problema.programacion.lineal.parser.ParserLP
                    .parsearTerminos(aX(fo)).isEmpty();
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    static boolean restriccionesCompletas(List<String> restricciones) {
        if (restricciones.isEmpty()) {
            return false;
        }
        for (String restriccion : restricciones) {
            try {
                String[] partes = com.mycompany.problema.programacion.lineal.parser.ParserLP
                        .partirRestriccion(aX(restriccion));
                if (com.mycompany.problema.programacion.lineal.parser.ParserLP
                        .parsearTerminos(partes[0]).isEmpty()
                        || !Double.isFinite(Double.parseDouble(partes[2]))) {
                    return false;
                }
            } catch (IllegalArgumentException ex) {
                return false;
            }
        }
        return true;
    }

    private void abrirPersonalizacion() {
        actualizarEstadoPersonalizacion();
        if (!botonPersonalizar.isEnabled()) {
            return;
        }
        List<String> variables = variablesActuales(ObjetiveFunction.getText(), Restrictions.getText());
        List<String> restricciones = restriccionesEditor(Restrictions.getText());
        if (variables.isEmpty() || restricciones.isEmpty()) {
            actualizarEstadoPersonalizacion();
            return;
        }
        if (esProblemaXij(ObjetiveFunction.getText(), restricciones)) {
            int[] dim = DialogoPersonalizarMatriz.dimensiones(ObjetiveFunction.getText());
            if (dim[0] > 0 && dim[1] > 0) {
                DialogoPersonalizarMatriz matriz = new DialogoPersonalizarMatriz(this, dim[0], dim[1], etiquetas);
                matriz.setVisible(true);
                if (matriz.aceptado()) {
                    etiquetas = matriz.resultado();
                }
                return;
            }
        }
        DialogoPersonalizar dialogo = new DialogoPersonalizar(this, variables, restricciones, etiquetas);
        dialogo.setVisible(true);
        if (dialogo.aceptado()) {
            EtiquetasProblema resultado = dialogo.resultado();
            etiquetas = etiquetas.actualizarParaModelo(resultado, variables, restricciones);
        }
    }

    private static List<String> variablesActuales(String fo, String textoRestricciones) {
        LinkedHashSet<String> variables = new LinkedHashSet<>();
        Pattern patron = Pattern.compile("(?<![A-Za-z])([xy]\\d+)", Pattern.CASE_INSENSITIVE);
        Matcher m = patron.matcher((fo == null ? "" : fo) + "\n" + (textoRestricciones == null ? "" : textoRestricciones));
        while (m.find()) {
            variables.add(m.group(1).toLowerCase(Locale.ROOT));
        }
        return new ArrayList<>(variables);
    }

    private static List<String> restriccionesEditor(String texto) {
        List<String> restricciones = new ArrayList<>();
        restricciones.addAll(java.util.Arrays.asList(lineasNoVacias(texto)));
        return restricciones;
    }

    private void instalarSeleccionMultiple() {
        java.awt.event.KeyAdapter recalculador = new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                seleccionMulti.recalcularCompatibilidad();
            }
        };
        ObjetiveFunction.addKeyListener(recalculador);
        Restrictions.addKeyListener(recalculador);
    }

    /**
     * Reglas del selector: cada casilla se habilita según la ESTRUCTURA del
     * problema escrito (cantidad de variables, operadores, lados derechos,
     * asignación/transporte), no según cómo se llaman las variables: para
     * los métodos de PL general los nombres son etiquetas (ver planoPara).
     * Solo Húngaro y Costos Duales exigen xij, porque leen origen y destino.
     * Sin pair(), que modifica FO/R. Devuelve null si es compatible, o el
     * motivo para el tooltip. Los algoritmos ya marcados no restringen a los
     * demás: si dos aplican al problema, se pueden combinar.
     */
    private String motivoIncompatible(String nombreAlgoritmo, List<String> seleccionados) {
        PerfilProblema p = perfilProblema();
        if (p.variables == 0) {
            return null; // todavía no hay nada escrito que evaluar
        }
        if (Dualidad.esDual() && usaMatrizXij(nombreAlgoritmo)) {
            // el dual de una asignación/transporte no es otra: sus y son los uᵢ, vⱼ (ver la teoría dual)
            return "En el problema dual las y no son rutas origen-destino: usa Simplex, Big M o Simplex Dual";
        }
        switch (nombreAlgoritmo) {
            case "Grafico":
                return p.variables == 2 ? null : "Requiere exactamente 2 variables (hay " + p.variables + ")";
            case "Simplex Revisado":
                // con >=, = o lados derechos negativos usa dos fases (fase I con artificiales)
                return null;
            case "Simplex":
                if (p.hayMayorIgual || p.hayIgual) {
                    return "Solo restricciones <= (para >= o = usa Big M)";
                }
                return p.hayRhsNegativo ? "Lado derecho negativo (usa Simplex Dual)" : null;
            case "Big M":
                return (p.hayMayorIgual || p.hayIgual)
                        ? null : "Requiere alguna restricción >= o = (si no, usa Simplex)";
            case "Simplex Dual":
                // las dos condiciones de la teoría sobre el tablero inicial: ∃ VR < 0 y Pj óptimos
                return p.motivoSimplexDual;
            case "Numerico":
                if (p.variablesNumerico > MAX_VARS_NUMERICO) {
                    return "Demasiado grande para el Numérico: " + p.variablesNumerico
                            + " variables contando holguras y excesos (máximo " + MAX_VARS_NUMERICO + ")";
                }
                return p.variablesNumerico < p.restricciones
                        ? "Hay más restricciones que variables: el Numérico no puede formar bases" : null;
            case "Hungaro":
                if (p.motivoXij != null) {
                    return p.motivoXij;
                }
                return p.asignacion ? null : "Requiere estructura de asignación (Σxij = 1 por fila y columna)";
            case "Costos Dual":
                if (p.motivoXij != null) {
                    return p.motivoXij;
                }
                return p.transporte ? null
                        : "Requiere estructura de transporte (cada restricción suma una fila o una columna de xij)";
            default:
                return null;
        }
    }

    /** Mismo tope que MetodoNumerico: C(n, m) bases crece demasiado rápido. */
    private static final int MAX_VARS_NUMERICO = 18;

    /** Lo que el selector necesita saber del problema escrito, calculado una vez por consulta. */
    private static final class PerfilProblema {

        int variables;          // distintas, entre Z y restricciones
        int restricciones;
        int variablesNumerico;  // decisión + holguras + excesos (lo que enumera el Numérico)
        boolean hayMayorIgual, hayIgual, hayRhsNegativo;
        String motivoXij;       // null si los nombres sirven como xij (origen, destino)
        boolean asignacion, transporte;
        String motivoSimplexDual; // null si cumple las dos condiciones del Simplex Dual (∃ VR < 0 y Pj óptimos)
    }

    private PerfilProblema perfilProblema() {
        PerfilProblema p = new PerfilProblema();
        String fo = aX(ObjetiveFunction.getText()).replaceAll("\\s+", ""); // en el dual, y → x
        String[] restricciones = restriccionesValidas();

        Set<String> variables = new HashSet<>();
        Matcher m = Pattern.compile("x(\\d+)", Pattern.CASE_INSENSITIVE).matcher(fo + " " + String.join(" ", restricciones));
        while (m.find()) {
            variables.add(m.group(1));
        }
        p.variables = variables.size();
        try {
            p.motivoSimplexDual = com.mycompany.problema.programacion.lineal.algoritmos.CondicionesSimplexDual
                    .motivoNoAplica(fo, restricciones, ZType.getSelectedIndex() == 1);
        } catch (IllegalArgumentException ex) {
            p.motivoSimplexDual = null; // a medio escribir: lo dirá Calcular
        }
        p.restricciones = restricciones.length;
        p.variablesNumerico = p.variables;
        for (String r : restricciones) {
            String[] partes = parseRestriction(r);
            p.hayMayorIgual |= partes[1].equals(">=");
            p.hayIgual |= partes[1].equals("=");
            if (!partes[1].equals("=")) {
                p.variablesNumerico++; // holgura o exceso
            }
            try {
                p.hayRhsNegativo |= Double.parseDouble(partes[2]) < 0;
            } catch (NumberFormatException ex) {
                // lado derecho incompleto mientras se escribe
            }
        }

        try {
            MapeoVariables.traducirDobleIndice(fo, restricciones);
        } catch (IllegalArgumentException ex) {
            // el caso común (x1, x2...) no necesita más explicación; los raros (x10, x11 y x123) sí
            boolean simples = variables.stream().allMatch(v -> v.length() % 2 != 0);
            p.motivoXij = "Requiere variables xij (x11, x12, ...)" + (simples ? "" : ": " + ex.getMessage());
        }
        if (p.motivoXij == null) {
            p.asignacion = checkHungaro(restricciones, fo, 0);
            p.transporte = estructuraTransporte(restricciones, variables.iterator().next().length() / 2);
        }
        return p;
    }

    /**
     * Transporte: cada restricción suma, con coeficiente 1, una fila (mismo
     * origen i) o una columna (mismo destino j) de xij. Es lo que leen
     * ParserTransporte (oferta y demanda) y AlgoritmoCostosDuales.
     */
    private static boolean estructuraTransporte(String[] restricciones, int mitad) {
        if (restricciones.length == 0) {
            return false;
        }
        Pattern termino = Pattern.compile("([+-]?\\d*\\.?\\d*)x(\\d+)", Pattern.CASE_INSENSITIVE);
        for (String r : restricciones) {
            Matcher t = termino.matcher(parseRestriction(r)[0]);
            Set<String> filas = new HashSet<>();
            Set<String> columnas = new HashSet<>();
            while (t.find()) {
                String coef = t.group(1);
                if (!(coef.isEmpty() || coef.equals("+") || coef.equals("1") || coef.equals("+1"))) {
                    return false;
                }
                filas.add(t.group(2).substring(0, mitad));
                columnas.add(t.group(2).substring(mitad));
            }
            if (filas.isEmpty() || (filas.size() != 1 && columnas.size() != 1)) {
                return false;
            }
        }
        return true;
    }

    /** Restricciones escritas que ya se pueden parsear (ignora líneas a medio escribir). */
    private String[] restriccionesValidas() {
        List<String> validas = new ArrayList<>();
        for (String linea : Restrictions.getText().split("\\r?\\n")) {
            if (linea.trim().isEmpty()) {
                continue;
            }
            try {
                parseRestriction(linea);
                validas.add(aX(linea));
            } catch (IllegalArgumentException ex) {
                // incompleta: no cuenta todavía
            }
        }
        return validas.toArray(new String[0]);
    }

    /**
     * Número de cada método en el switch de Calcular (el histórico 0-7, y 8
     * para Simplex Revisado), a partir de su nombre en el combo. -1 si no existe.
     */
    private static int numeroDeMetodo(String nombre) {
        switch (nombre) {
            case "Decide por mi":
                return 0;
            case "Grafico":
                return 1;
            case "Numerico":
                return 2;
            case "Simplex":
                return 3;
            case "Simplex Revisado":
                return 8;
            case "Big M":
                return 4;
            case "Simplex Dual":
                return 5;
            case "Costos Dual":
                return 6;
            case "Hungaro":
                return 7;
            default:
                return -1;
        }
    }

    /** Crea una instancia nueva del algoritmo por nombre, para MultiCalculos. */
    private com.mycompany.problema.programacion.lineal.algoritmos.MetodoPL crearInstancia(String nombreAlgoritmo) {
        switch (nombreAlgoritmo) {
            case "Grafico":
                return new MetodoGrafico();
            case "Numerico":
                return new MetodoNumerico();
            case "Simplex":
                return new MetodoSimplex();
            case "Simplex Revisado":
                return new MetodoSimplexRevisado();
            case "Big M":
                return new MetodoBigM();
            case "Simplex Dual":
                return new AlgoritmoDual();
            case "Costos Dual":
                return new AlgoritmoCostosDuales();
            case "Hungaro":
                return new AlgoritmoHungaro();
            default:
                throw new IllegalArgumentException("Algoritmo desconocido: " + nombreAlgoritmo);
        }
    }

    /**
     * Cambia el contentPane blanco (armado en initComponents) por
     * FondoMatematico, reubicando jPanel1 (la tarjeta blanca con todo el
     * formulario) con exactamente el mismo GridBagConstraints/margen que ya
     * tenía. Se hace acá y no en initComponents para no arriesgar que el
     * editor de NetBeans regenere/pierda este cambio.
     */
    private void instalarFondoTematico() {
        java.awt.GridBagConstraints gbc = new java.awt.GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gbc.insets = new java.awt.Insets(20, 20, 20, 20);

        getContentPane().remove(jPanel1);

        FondoMatematico fondo = new FondoMatematico();
        fondo.setLayout(new java.awt.BorderLayout(0, 10));
        javax.swing.JPanel tarjetaLogo = new javax.swing.JPanel(new java.awt.BorderLayout());
        // siempre blanca, también en modo oscuro: los logos de Vertex y ND tienen texto oscuro sobre transparente
        tarjetaLogo.setBackground(java.awt.Color.WHITE);
        tarjetaLogo.putClientProperty(Recursos.COLOR_FIJO, true); // blanca en todos los temas
        tarjetaLogo.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(Tema.borde()),
            javax.swing.BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        tarjetaLogo.add(lblLogo, java.awt.BorderLayout.CENTER);
        String version = Recursos.versionApp();
        lblLogo.setToolTipText("Acerca de Vertex" + (version != null ? " — " + version : ""));
        // clic (o Enter / Espacio con el foco) en la tarjeta del logo: ficha "Acerca de Vertex" (2.4.0)
        tarjetaLogo.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        tarjetaLogo.setToolTipText(lblLogo.getToolTipText());
        tarjetaLogo.setFocusable(true);
        tarjetaLogo.getAccessibleContext().setAccessibleName("Acerca de Vertex");
        java.awt.event.MouseAdapter abrirFicha = new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (javax.swing.SwingUtilities.isLeftMouseButton(e)) {
                    Recursos.mostrarVentanaUnica(PrincipalPage.this, "acercaDe",
                            () -> new VentanaAcercaDe(PrincipalPage.this));
                }
            }
        };
        tarjetaLogo.addMouseListener(abrirFicha);
        lblLogo.addMouseListener(abrirFicha);
        for (int tecla : new int[]{java.awt.event.KeyEvent.VK_ENTER, java.awt.event.KeyEvent.VK_SPACE}) {
            tarjetaLogo.getInputMap(javax.swing.JComponent.WHEN_FOCUSED)
                    .put(javax.swing.KeyStroke.getKeyStroke(tecla, 0), "vertex.acercaDe");
        }
        tarjetaLogo.getActionMap().put("vertex.acercaDe", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                Recursos.mostrarVentanaUnica(PrincipalPage.this, "acercaDe",
                        () -> new VentanaAcercaDe(PrincipalPage.this));
            }
        });
        tarjetaLogo.add(crearFirmaMarca(), java.awt.BorderLayout.SOUTH);
        javax.swing.JPanel barraSuperior = new javax.swing.JPanel(new java.awt.FlowLayout(
            java.awt.FlowLayout.LEFT, 16, 16));
        barraSuperior.setOpaque(false);
        barraSuperior.add(tarjetaLogo);
        barraSuperior.add(crearPestanas());
        instalarBotonTemaEnBarraTitulo();
        fondo.add(barraSuperior, java.awt.BorderLayout.NORTH);

        // Dos pantallas en la misma ventana: el Editor de siempre (jPanel1,
        // intacto) y la de texto libre con IA.
        pantallaTextoLibre = new PantallaTextoLibre(this::cargarDesdeIA,
                new PantallaTextoLibre.SeguimientoAnalisis() {
                    @Override
                    public void iniciar(String enunciado) {
                        iniciarAnalisisIA(enunciado);
                    }

                    @Override
                    public void recibirParcial(String respuesta) {
                        actualizarAnalisisIA(respuesta);
                    }

                    @Override
                    public void terminar(String error) {
                        terminarAnalisisIA(error);
                    }
                });
        // "Revisar mi modelo" del tutor: lo que el estudiante escribió en el Editor
        pantallaTextoLibre.setModeloDelEditor(() -> {
            String z = ObjetiveFunction.getText().trim();
            String r = Restrictions.getText().trim();
            return z.isEmpty() && r.isEmpty() ? null : ZType.getSelectedItem() + " Z = " + z + "\n" + r;
        });
        areaCartas = new javax.swing.JPanel(cartas);
        areaCartas.setOpaque(false);
        areaCartas.add(centrada(jPanel1), CARTA_EDITOR);
        areaCartas.add(centrada(pantallaTextoLibre), CARTA_TEXTO);
        fondo.add(areaCartas, java.awt.BorderLayout.CENTER);
        setContentPane(fondo);

        revalidate();
        repaint();
        pack(); // el pack() de initComponents ya corrió con el contentPane viejo
    }

    /**
     * Si hay una posición/tamaño guardados de una sesión anterior, los
     * restaura. Si no (primera vez que se abre la app), centra la ventana
     * en la pantalla en vez de dejarla en la esquina superior izquierda
     * (comportamiento por defecto de Swing/Maven al no indicar ubicación).
     */
    private void restaurarPosicionVentana() {
        Preferences prefs = Preferences.userNodeForPackage(PrincipalPage.class);
        int x = prefs.getInt(PREF_X, Integer.MIN_VALUE);
        int y = prefs.getInt(PREF_Y, Integer.MIN_VALUE);
        int w = prefs.getInt(PREF_W, -1);
        int h = prefs.getInt(PREF_H, -1);

        if (x != Integer.MIN_VALUE && y != Integer.MIN_VALUE && w > 0 && h > 0) {
            setBounds(x, y, w, h);
        } else {
            setLocationRelativeTo(null); // centrado en pantalla
        }
    }

    private void guardarPosicionVentana() {
        Preferences prefs = Preferences.userNodeForPackage(PrincipalPage.class);
        prefs.putInt(PREF_X, getX());
        prefs.putInt(PREF_Y, getY());
        prefs.putInt(PREF_W, getWidth());
        prefs.putInt(PREF_H, getHeight());
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        lblLogo = new javax.swing.JLabel(Recursos.obtenerLogoEscalado(150));
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        ZType = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        Restrictions = new SubIndiceTextPane();
        jLabel3 = new javax.swing.JLabel();
        AlgoritmoBox = new javax.swing.JComboBox<>();
        CalcButton = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        ObjetiveFunction = new SubIndiceTextPane();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Vertex — Programación Lineal");
        getContentPane().setLayout(new java.awt.GridBagLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(40, 60, 110));
        jLabel1.setText("Z");

        ZType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Max", "Min" }));
        ZType.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ZTypeActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(40, 60, 110));
        jLabel2.setText("Sujeto a:");

        Restrictions.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                RestrictionsKeyTyped(evt);
            }
        });
        jScrollPane1.setViewportView(Restrictions);

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(40, 60, 110));
        jLabel3.setText("Algoritmo:");

        AlgoritmoBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Decide por mi", "Grafico", "Numerico", "Simplex", "Big M", "Simplex Dual", "Costos Dual", "Hungaro" }));
        seleccionMulti = new SeleccionMultiAlgoritmo(this, AlgoritmoBox, this::motivoIncompatible);
        instalarSeleccionMultiple();

        CalcButton.setBackground(new java.awt.Color(51, 102, 204));
        CalcButton.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 16));
        CalcButton.setForeground(java.awt.Color.WHITE);
        CalcButton.setFocusPainted(false);
        CalcButton.setText("Calcular");
        CalcButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                CalcButtonMouseClicked(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(40, 60, 110));
        jLabel4.setText("=");

        ObjetiveFunction.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        ObjetiveFunction.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                ObjetiveFunctionKeyTyped(evt);
            }
        });
        jScrollPane3.setViewportView(ObjetiveFunction);
        jScrollPane3.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane3.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel1Layout.createSequentialGroup()
                    .addContainerGap()
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 770, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addComponent(lblLogo)
                            .addGap(18, 18, 18)
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(ZType, javax.swing.GroupLayout.PREFERRED_SIZE, 83, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 440, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addComponent(jLabel3)
                            .addGap(18, 18, 18)
                            .addComponent(seleccionMulti.getPanel(), javax.swing.GroupLayout.PREFERRED_SIZE, 492, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(CalcButton, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel1Layout.createSequentialGroup()
                    .addContainerGap()
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(lblLogo)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(ZType, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jScrollPane3, 38, 38, 38))
                    .addGap(33, 33, 33)
                    .addComponent(jLabel2)
                    .addGap(18, 18, 18)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 337, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(18, 18, 18)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(seleccionMulti.getPanel())
                        .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(CalcButton, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(20, 20, 20, 20);
        getContentPane().add(jPanel1, gridBagConstraints);
        getContentPane().setBackground(java.awt.Color.WHITE);
        jPanel1.setBackground(java.awt.Color.WHITE);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void ZTypeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ZTypeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ZTypeActionPerformed

    private void CalcButtonMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_CalcButtonMouseClicked

        if ("".equals(ObjetiveFunction.getText()) || "".equals(Restrictions.getText())) {
            JOptionPane.showMessageDialog(null, "Llena todos los campos.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String tipo = ZType.getSelectedItem().toString();

        try {
            // En el dual el usuario escribe y1, y2...: los algoritmos reciben x1, x2... y
            // las ventanas vuelven a mostrar y (planoPara). El historial guarda lo escrito.
            String[] lineas = Restrictions.getText().split("\\r?\\n");
            java.util.List<String> restriccionesReales = new java.util.ArrayList<>();
            for (String linea : lineas) {
                if (!linea.trim().isEmpty()) { // una línea en blanco no es una restricción
                    restriccionesReales.add(linea);
                }
            }
            lineas = restriccionesReales.toArray(new String[0]);
            String[] restriccionesDeUsuario = lineas.clone();
            verificarLetra(ObjetiveFunction.getText(), lineas);
            for (int i = 0; i < lineas.length; i++) {
                lineas[i] = aX(lineas[i]);
            }
            setFO(aX(ObjetiveFunction.getText()));
            setR(lineas);
            String FO = getFO();
            String[] R = getR();
            String modo = Dualidad.esDual()
                    ? com.mycompany.problema.programacion.lineal.algoritmos.Json_History.MODO_DUAL
                    : com.mycompany.problema.programacion.lineal.algoritmos.Json_History.MODO_PRIMAL;

            String[][] RMat = PrincipalPage.validateAndBuild(FO, R);
            if (Dualidad.esDual()) {
                List<String> pedidos = seleccionMulti.isModoMultiActivo() ? seleccionMulti.getSeleccionados()
                        : Collections.singletonList(String.valueOf(AlgoritmoBox.getSelectedItem()));
                for (String nombre : pedidos) {
                    if (usaMatrizXij(nombre)) {
                        throw new IllegalArgumentException(nombre + " no aplica al problema dual: "
                                + motivoIncompatible(nombre, pedidos).toLowerCase() + ".");
                    }
                }
            }

            System.out.println("Matriz de restricciones:");
            for (String[] fila : RMat) {
                System.out.println(Arrays.toString(fila));
            }
            //selección de metodo a usar
            ultimoMetodoResuelto = null;

            if (seleccionMulti.isModoMultiActivo()) {
                java.util.List<String> elegidos = seleccionMulti.getSeleccionados();
                java.util.List<com.mycompany.problema.programacion.lineal.algoritmos.MetodoPL> resueltos = new java.util.ArrayList<>();
                ProblemaPlano plano = null;
                for (String nombre : elegidos) {
                    com.mycompany.problema.programacion.lineal.algoritmos.MetodoPL instancia = crearInstancia(nombre);
                    prepararVentana(instancia, nombre, tipo);
                    if (usaMatrizXij(nombre)) {
                        instancia.resolver(FO, R, tipo);
                    } else {
                        if (plano == null) {
                            plano = planoPara(FO, R);
                        }
                        instancia.setNombresVariables(plano.mapeo);
                        instancia.setPresentacionProblema(plano.presentacion);
                        instancia.resolver(plano.fo, plano.r, tipo);
                    }
                    resueltos.add(instancia);
                }
                new MultiCalculos(resueltos, elegidos).setVisible(true);
                guardarExito(FO, R, tipo, elegidos.toArray(new String[0]), modo);
                return;
            }

            int metodo;
            // Se decide por NOMBRE: la posición en el combo cambia al agregar métodos
            // (Simplex Revisado va entre Simplex y Big M). Los números son los de siempre.
            int indiceAlgoritmo = numeroDeMetodo(String.valueOf(AlgoritmoBox.getSelectedItem()));
            // Para los algoritmos de PL general (1-5 y 8): el problema en x1..xn
            // (traducido si venía en xij). FO y R quedan intactos para el historial.
            ProblemaPlano p = ((indiceAlgoritmo >= 1 && indiceAlgoritmo <= 5) || indiceAlgoritmo == 8)
                    ? planoPara(FO, R, restriccionesDeUsuario) : null;
            switch (indiceAlgoritmo) {
                case 0:
                    // interpretar el algoritmo a usar según las características del problema
                    metodo = 0;
                    // 1. Algoritmo Húngaro → problema de asignación
                    // Condición: todas las restricciones del tipo ∑ xij = 1 (filas/columnas balanceadas, valores binarios)
                    // (en el dual no: sus y no son rutas origen-destino)
                    if (!Dualidad.esDual() && checkHungaro(R, FO, metodo)) {
                        resolverYMostrar(new AlgoritmoHungaro(), FO, R, tipo, "Hungaro");

                        // 2. Algoritmo de Costos Duales → transporte/distribución
                        // Condición: problema de transporte con oferta = demanda total
                    } else if (!Dualidad.esDual() && checkCostosDuales(R, FO, metodo)) {
                        resolverYMostrar(new AlgoritmoCostosDuales(), FO, R, tipo, "Costos Dual");

                    } else {
                        // el resto de la cadena es PL general: con xij, se traduce una vez
                        p = planoPara(FO, R, restriccionesDeUsuario);

                        // 3. Método Dual Simplex
                        // Condición: solución inicial primal no factible pero dual sí factible
                        if (checkDualSimplex(p.r, p.fo, metodo)) {
                            resolverYMostrar(new AlgoritmoDual(), p, tipo, "Simplex Dual");

                            // 4. Método Gráfico
                            // Condición: 2 variables en FO y restricciones lineales
                        } else if (checkGrafico(p.r, p.fo, metodo)) {
                            resolverYMostrar(new MetodoGrafico(), p, tipo, "Grafico");

                            // 5. Método Big-M
                            // Condición: existen restricciones con ≥ o = y término independiente ≠ 0
                        } else if (checkBigM(p.r, p.fo, metodo)) {
                            resolverYMostrar(new MetodoBigM(), p, tipo, "Big M");

                            // 6. Método Simplex
                            // Condición: siempre aplica, caso general
                        } else if (checkSimplex(p.r, p.fo, metodo)) {
                            resolverYMostrar(new MetodoSimplex(), p, tipo, "Simplex");

                            // 7. Método Numérico (fallback)
                            // Condición: casos especiales o pruebas numéricas
                        } else {
                            resolverYMostrar(new MetodoNumerico(), p, tipo, "Numerico");
                        }
                    }
                    //Decide por mi, Grafico, Numerico, Simplex, Big M, Simplex Dual, Costos Dual, Hungaro
                    break;
                case 1:
                    metodo = 1;
                    if (checkGrafico(p.r, p.fo, metodo)) {
                        resolverYMostrar(new MetodoGrafico(), p, tipo, "Grafico");
                    } else {
                        ofrecerFallbackSimplex("El problema no cumple condiciones para un método especializado.", p, tipo);
                    }
                    break;
                case 2:
                    metodo = 2;
                    resolverYMostrar(new MetodoNumerico(), p, tipo, "Numerico");
                    break;
                case 3:
                    metodo = 3;
                    resolverYMostrar(new MetodoSimplex(), p, tipo, "Simplex");
                    break;
                case 8: // Simplex Revisado: número nuevo (3, 4 y 5 los usan pair() y los check*()), mismo lugar que en el combo
                    metodo = 8;
                    resolverYMostrar(new MetodoSimplexRevisado(), p, tipo, "Simplex Revisado");
                    break;
                case 4:
                    metodo = 4;
                    if (checkBigM(p.r, p.fo, metodo)) {
                        resolverYMostrar(new MetodoBigM(), p, tipo, "Big M");
                    } else {
                        ofrecerFallbackSimplex("El problema no cumple condiciones para Big M.", p, tipo);
                    }
                    break;
                case 5:
                    metodo = 5;
                    if (checkDualSimplex(p.r, p.fo, metodo)) {
                        resolverYMostrar(new AlgoritmoDual(), p, tipo, "Simplex Dual");
                    } else {
                        ofrecerFallbackSimplex("El problema no cumple condiciones para el Simplex Dual.", p, tipo);
                    }
                    break;
                case 6:
                    metodo = 6;
                    resolverYMostrar(new AlgoritmoCostosDuales(), FO, R, tipo, "Costos Dual");
                    break;
                case 7:
                    metodo = 7;
                    resolverYMostrar(new AlgoritmoHungaro(), FO, R, tipo, "Hungaro");
                    break;
                default:
                    break;
            }

            // Se resolvió algo de verdad (no se canceló un fallback) -> guardar/actualizar historial
            if (ultimoMetodoResuelto != null) {
                guardarExito(FO, R, tipo, new String[]{ultimoMetodoResuelto}, modo);
            }

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(null, mensajeConLetra(ex.getMessage()), "Error", JOptionPane.ERROR_MESSAGE);
            senalarError(); // lleva el cursor a la línea que causó el error y la marca
        }

    }//GEN-LAST:event_CalcButtonMouseClicked

    /**
     * Corre el algoritmo elegido y muestra su ventana. Al recibir un
     * {@link MetodoPL} en vez del tipo concreto, este método sirve para
     * cualquiera de las 7 ventanas sin necesidad de repetir
     * "new X(); x.calculos(...); x.show();" en cada rama del switch.
     */
    private void resolverYMostrar(MetodoPL metodo, String FO, String[] R, String tipo, String nombreMetodo) {
        prepararVentana(metodo, nombreMetodo, tipo);
        metodo.resolver(FO, R, tipo);
        metodo.mostrar();
        ultimoMetodoResuelto = nombreMetodo;
    }

    /**
     * Antes de resolver: le pasa a la ventana el contexto del problema para "Explicar (IA)" (el
     * modelo tal como se escribió, los nombres y el enunciado) y, en Húngaro y Costos Duales, los
     * nombres de filas y columnas de Personalizar.
     */
    private void prepararVentana(MetodoPL metodo, String nombreMetodo, String tipo) {
        if (usaMatrizXij(nombreMetodo)) {
            metodo.setEtiquetas(etiquetas);
        }
        if (!(metodo instanceof javax.swing.JFrame)) {
            return;
        }
        StringBuilder contexto = new StringBuilder("Problema (").append(Dualidad.esDual() ? "dual, " : "")
                .append(tipo).append("): Z = ").append(ObjetiveFunction.getText().trim()).append("\nRestricciones:\n");
        for (String linea : Restrictions.getText().split("\\r?\\n")) {
            if (!linea.isBlank()) {
                String nombre = etiquetas.nombreRestriccion(linea, null);
                contexto.append("  ").append(linea.trim()).append(nombre != null ? "   (" + nombre + ")" : "").append('\n');
            }
        }
        if (!etiquetas.variables().isEmpty()) {
            contexto.append("Nombres de las variables: ");
            etiquetas.variables().forEach((v, n) -> contexto.append(v).append(" = ").append(n).append("; "));
            contexto.append('\n');
        }
        if (etiquetas.tieneFilasOColumnas()) {
            contexto.append("Filas: ").append(etiquetas.filas().values()).append("; columnas: ")
                    .append(etiquetas.columnas().values()).append('\n');
        }
        contexto.append("Método: ").append(nombreMetodo);
        if (enunciadoDelProblema != null && !enunciadoDelProblema.isBlank()) {
            contexto.append("\nEnunciado: ").append(enunciadoDelProblema.trim());
        }
        ((javax.swing.JFrame) metodo).getRootPane().putClientProperty("vertex.contextoIA", contexto.toString());
    }

    /** Igual que el anterior, pero mostrando las variables con sus nombres originales (xij). */
    private void resolverYMostrar(MetodoPL metodo, ProblemaPlano plano, String tipo, String nombreMetodo) {
        metodo.setNombresVariables(plano.mapeo);
        metodo.setPresentacionProblema(plano.presentacion);
        resolverYMostrar(metodo, plano.fo, plano.r, tipo, nombreMetodo);
    }

    /** Pregunta si se quiere resolver con Simplex cuando el método elegido no aplica, y lo corre si acepta. */
    private void ofrecerFallbackSimplex(String motivo, String FO, String[] R, String tipo) {
        ofrecerFallbackSimplex(motivo, planoPara(FO, R), tipo);
    }

    private void ofrecerFallbackSimplex(String motivo, ProblemaPlano plano, String tipo) {
        int opcion = JOptionPane.showConfirmDialog(
                this,
                motivo + "\n¿Desea resolverlo con Simplex?",
                "Sugerencia",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (opcion == JOptionPane.YES_OPTION) {
            resolverYMostrar(new MetodoSimplex(), plano, tipo, "Simplex");
        }
    }

    /** Problema listo para un algoritmo de PL general: en x1..xn y con los nombres a mostrar. */
    private static final class ProblemaPlano {

        final String fo;
        final String[] r;
        final MapeoVariables mapeo;
        final PresentacionProblema presentacion;

        ProblemaPlano(String fo, String[] r, MapeoVariables mapeo, PresentacionProblema presentacion) {
            this.fo = fo;
            this.r = r;
            this.mapeo = mapeo;
            this.presentacion = presentacion;
        }
    }

    /**
     * Para Simplex, Big M, Dual, Gráfico y Numérico los nombres son
     * etiquetas: si no son x1..xn seguidas (xij, x10 y x20, x5 y x7...), se
     * numeran x1..xn y cada ventana muestra el nombre original. Si ya lo
     * son, devuelve los mismos FO y R, así que esos problemas no cambian.
     */
    private ProblemaPlano planoPara(String FO, String[] R) {
        return planoPara(FO, R, R);
    }

    private ProblemaPlano planoPara(String FO, String[] R, String[] restriccionesOriginales) {
        MapeoVariables.Traduccion t = MapeoVariables.compactar(FO, R);
        MapeoVariables mapeo;
        String foPlano;
        String[] rPlano;
        // en el dual los algoritmos reciben x, pero cada ventana muestra y1, y2...
        if (t.getMapeo().esIdentidad()) {
            mapeo = MapeoVariables.identidad().conLetra(Dualidad.letra());
            foPlano = FO;
            rPlano = R;
        } else {
            mapeo = t.getMapeo().conLetra(Dualidad.letra());
            foPlano = t.getFOPlano();
            rPlano = t.getRPlano();
        }
        PresentacionProblema presentacion = new PresentacionProblema(
                etiquetas, mapeo, restriccionesOriginales);
        return new ProblemaPlano(foPlano, rPlano, mapeo, presentacion);
    }

    private void guardarExito(String fo, String[] restricciones, String tipo, String[] metodos, String modo) {
        String foUsuario = deX(fo);
        String[] restriccionesUsuario = deX(restricciones);
        List<String> variables = variablesActuales(foUsuario, String.join("\n", restriccionesUsuario));
        etiquetas = etiquetas.conservarSolo(variables, Arrays.asList(restriccionesUsuario));
        // desde la 2.4.0 también se guardan los nombres de filas y columnas de Húngaro y Costos Duales,
        // y el enunciado si el problema vino de Texto libre
        historial.guardarCalculo(foUsuario, restriccionesUsuario, tipo, metodos, modo, etiquetas, enunciadoDelProblema);
    }

    /** Enunciado en palabras del problema que está en el Editor (si vino de Texto libre o del historial). */
    private String enunciadoDelProblema;
    private javax.swing.Timer animacionAnalisisIA;
    private String funcionAntesDeAnalisis;
    private String restriccionesAntesDeAnalisis;
    private String tipoAntesDeAnalisis;
    private String enunciadoAntesDeAnalisis;
    private boolean calcularHabilitadoAntesDeAnalisis;
    private boolean funcionParcialRecibida;
    private boolean restriccionesParcialesRecibidas;

    /** Húngaro y Costos Duales leen xij como matriz origen/destino: reciben el problema sin traducir. */
    private static boolean usaMatrizXij(String nombreAlgoritmo) {
        return "Hungaro".equals(nombreAlgoritmo) || "Costos Dual".equals(nombreAlgoritmo);
    }

    private void RestrictionsKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_RestrictionsKeyTyped
        //Validar que el key sea valido
        char c = evt.getKeyChar();
        String cc = String.valueOf(c);
        if (c == '\b' || c == '\n') {
            return;
        }
        // Los atajos no son texto; AltGr sí escribe caracteres y se valida como entrada.
        if (((evt.isControlDown() || evt.isAltDown() || evt.isMetaDown()) && !evt.isAltGraphDown())
                || (Character.isISOControl(c) && c != '\t')) {
            return;
        }
        if (c == '\t') { // Tab lo maneja el autocompletado (instalarEscrituraFluida): sin tabulación ni pitido
            evt.consume();
            return;
        }

        if (!(esLetraVariable(c) || Character.isDigit(c) || cc.equals("+") || cc.equals("-") || cc.equals("<") || cc.equals(">") || cc.equals("=") || cc.equals(".") || cc.equals("/"))) {
            rechazarEntradaInvalida(evt);
        }
    }//GEN-LAST:event_RestrictionsKeyTyped

    @SuppressWarnings("empty-statement")
    private void ObjetiveFunctionKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ObjetiveFunctionKeyTyped
        //validar que el key sea valido
        char c = evt.getKeyChar();
        String cc = String.valueOf(c);
        if (c == '\b' || c == '\n') {
            return;
        }
        // Los atajos no son texto; AltGr sí escribe caracteres y se valida como entrada.
        if (((evt.isControlDown() || evt.isAltDown() || evt.isMetaDown()) && !evt.isAltGraphDown())
                || (Character.isISOControl(c) && c != '\t')) {
            return;
        }
        if (c == '\t') { // Tab lo maneja el autocompletado (instalarEscrituraFluida): sin tabulación ni pitido
            evt.consume();
            return;
        }

        if (!(esLetraVariable(c) || Character.isDigit(c) || cc.equals("+") || cc.equals("-") || cc.equals(".") || cc.equals("/"))) {
            rechazarEntradaInvalida(evt);
        }
    }//GEN-LAST:event_ObjetiveFunctionKeyTyped

    private static void rechazarEntradaInvalida(java.awt.event.KeyEvent evt) {
        evt.consume();
        java.awt.Toolkit.getDefaultToolkit().beep();
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(PrincipalPage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> {
            new PrincipalPage().setVisible(true);
        });

    }

    public static String[][] validateAndBuild(String FO, String[] R) {
        if (FO == null || FO.trim().isEmpty() || R == null || R.length == 0) {
            throw new IllegalArgumentException("La función objetivo y las restricciones no pueden estar vacías.");
        }

        FO = FO.replaceAll("\\s+", "");
        for (int i = 0; i < R.length; i++) {
            R[i] = R[i].replaceAll("\\s+", "");
        }

        // Detectar variables en FO
        Pattern varPattern = Pattern.compile("x(\\d+)", Pattern.CASE_INSENSITIVE);
        Set<Integer> foVars = new HashSet<>();
        Set<Integer> restrVars = new HashSet<>();

        Matcher mFO = varPattern.matcher(FO);
        while (mFO.find()) {
            foVars.add(Integer.valueOf(mFO.group(1)));
        }

        for (String restr : R) {
            Matcher mR = varPattern.matcher(restr);
            while (mR.find()) {
                restrVars.add(Integer.valueOf(mR.group(1)));
            }
        }

        // Índices de distinta longitud (x3 y x15, x1..x12) ya no son un error:
        // para la PL general los nombres son etiquetas (ver planoPara), y
        // Húngaro/Costos Duales validan su formato xij por su cuenta.

        // Variables definidas por FO (todas deben aparecer en FO)
        List<Integer> orderedVars = new ArrayList<>(foVars);
        Collections.sort(orderedVars);

        // Validar que ninguna restricción use variables fuera de FO
        for (int var : restrVars) {
            if (!foVars.contains(var)) {
                throw new IllegalArgumentException("Variable x" + var + " aparece en restricciones pero no en FO.");
            }
        }

        int Xn = orderedVars.size();
        String[][] RMat = new String[R.length][Xn + 2];

        // Procesar restricciones
        for (int i = 0; i < R.length; i++) {
            String restr = R[i];

            // Validar un operador
            Pattern opPattern = Pattern.compile("(<=|>=|=|<|>)");
            Matcher mOp = opPattern.matcher(restr);
            int count = 0;
            while (mOp.find()) {
                count++;
            }
            if (count != 1) {
                throw new IllegalArgumentException("La restricción " + (i + 1) + " no tiene exactamente un operador.");
            }

            // Dividir restricción
            String[] partes = parseRestriction(restr);
            String lhs = partes[0];
            String op = partes[1];
            String rhs = partes[2];

            // Validar RHS
            if (!rhs.matches("-?\\d+(\\.\\d+)?")) {
                throw new IllegalArgumentException("La restricción " + (i + 1) + " tiene un término independiente no numérico: " + rhs);
            }

            // Parsear coeficientes → mapa
            Map<Integer, String> coeffs = parseCoefficientsMap(lhs);

            // Rellenar fila
            for (int j = 0; j < Xn; j++) {
                int varIndex = orderedVars.get(j);
                RMat[i][j] = coeffs.getOrDefault(varIndex, "0");
            }
            RMat[i][Xn] = op;
            RMat[i][Xn + 1] = rhs;
        }

        return RMat;
    }

// Divide restricción en LHS, operador, RHS
    public static String[] parseRestriction(String restr) {
        return ParserLP.partirRestriccion(restr);
    }

// Convierte LHS en vector de coeficientes
    public static String[] parseCoefficients(String lhs, int Xn) {
        String[] coeffs = new String[Xn];
        Arrays.fill(coeffs, "0");
        Map<Integer, Double> parsed = ParserLP.parsearTerminos(lhs);
        for (Map.Entry<Integer, Double> e : parsed.entrySet()) {
            int index = e.getKey() - 1; // x1 → columna 0
            if (index >= 0 && index < Xn) {
                coeffs[index] = fmtCoef(e.getValue());
            }
        }
        return coeffs;
    }

    private static String fmtCoef(double v) {
        if (Math.abs(v - Math.round(v)) < 1e-9) {
            return String.valueOf(Math.round(v));
        }
        return String.valueOf(v);
    }

    public static Map<Integer, String> parseCoefficientsMap(String lhs) {
        Map<Integer, Double> parsed = ParserLP.parsearTerminos(lhs);
        Map<Integer, String> coeffs = new HashMap<>();
        for (Map.Entry<Integer, Double> e : parsed.entrySet()) {
            coeffs.put(e.getKey(), fmtCoef(e.getValue()));
        }
        return coeffs;
    }

// ---------------------------
// Checks avanzados de selección
// ---------------------------
    /**
     * Comprueba si el problema tiene estructura de asignación (húngaro).
     * Requisitos: - Las variables deben tener subíndice de longitud par (ej:
     * "ij" => length%2==0), se divide en 2 partes iguales (i, j). - Deben
     * existir restricciones igualdad (=) con RHS = 1 que correspondan a cada i
     * (fila) y cada j (columna), es decir: sum_j x_ij = 1 y sum_i x_ij = 1.
     */
    private boolean checkHungaro(String[] restricciones, String FO, int metodo) {
        Pattern varPattern = Pattern.compile("x(\\d+)", Pattern.CASE_INSENSITIVE);

        Matcher mFO = varPattern.matcher(FO);
        if (!mFO.find()) {
            return metodo != 0 ? pair(metodo, FO, restricciones) : false;
        }

        int idxLen = mFO.group(1).length();
        if (idxLen % 2 != 0) {
            return metodo != 0 ? pair(metodo, FO, restricciones) : false;
        }

        int subLen = idxLen / 2;
        Set<String> firstSet = new HashSet<>();
        Set<String> secondSet = new HashSet<>();
        mFO = varPattern.matcher(FO);
        while (mFO.find()) {
            String digits = mFO.group(1);
            if (digits.length() != idxLen) {
                return metodo != 0 ? pair(metodo, FO, restricciones) : false;
            }
            firstSet.add(digits.substring(0, subLen));
            secondSet.add(digits.substring(subLen));
        }

        // buscar restricciones tipo "xij + ... = 1"
        Set<String> foundRows = new HashSet<>();
        Set<String> foundCols = new HashSet<>();
        Pattern termPattern = Pattern.compile("([+-]?\\d*\\.?\\d*)x(\\d+)", Pattern.CASE_INSENSITIVE);

        for (String r : restricciones) {
            String[] partes = parseRestriction(r);
            String lhs = partes[0], op = partes[1], rhs = partes[2];

            if (!op.equals("=") || !rhs.equals("1")) {
                continue;
            }

            Matcher tm = termPattern.matcher(lhs);
            Set<String> rowIdxs = new HashSet<>();
            Set<String> colIdxs = new HashSet<>();
            boolean allCoeffsOne = true;

            while (tm.find()) {
                String coefStr = tm.group(1);
                String digits = tm.group(2);
                if (digits.length() != idxLen) {
                    allCoeffsOne = false;
                    break;
                }

                if (!(coefStr == null || coefStr.isEmpty() || coefStr.equals("+"))) {
                    try {
                        if (Math.abs(Double.parseDouble(coefStr) - 1.0) > 1e-9) {
                            allCoeffsOne = false;
                            break;
                        }
                    } catch (NumberFormatException ex) {
                        allCoeffsOne = false;
                        break;
                    }
                }

                rowIdxs.add(digits.substring(0, subLen));
                colIdxs.add(digits.substring(subLen));
            }

            if (!allCoeffsOne) {
                continue;
            }
            if (rowIdxs.size() == 1) {
                foundRows.addAll(rowIdxs);
            }
            if (colIdxs.size() == 1) {
                foundCols.addAll(colIdxs);
            }
        }

        boolean ok = foundRows.containsAll(firstSet) && foundCols.containsAll(secondSet);
        if (!ok && metodo != 0) {
            return pair(metodo, FO, restricciones);
        }

        return ok;
    }

    /**
     * Comprueba estructura de transporte / costos duales. Requisitos básicos
     * (heurísticos): - Variables xij con índice divisible en i,j (igual que
     * Hungaro). - Deben existir restricciones por cada origen (i) con RHS=num
     * (oferta) y por cada destino (j) con RHS=num (demanda). - suma(oferta) ==
     * suma(demanda).
     */
    private boolean checkCostosDuales(String[] restricciones, String FO, int metodo) {
        Pattern varPattern = Pattern.compile("x(\\d+)", Pattern.CASE_INSENSITIVE);

        Matcher mFO = varPattern.matcher(FO);
        if (!mFO.find()) {
            return false;
        }
        int idxLen = mFO.group(1).length();
        if (idxLen % 2 != 0) {
            return false; // debe dividirse en i y j
        }
        int subLen = idxLen / 2;

        // obtener sets de i y j desde FO
        Set<String> firstSet = new HashSet<>();
        Set<String> secondSet = new HashSet<>();
        mFO.reset();
        while (mFO.find()) {
            String digits = mFO.group(1);
            if (digits.length() != idxLen) {
                return false;
            }
            String a = digits.substring(0, subLen);
            String b = digits.substring(subLen);
            firstSet.add(a);
            secondSet.add(b);
        }

        // recorrer restricciones y clasificar como oferta (por i) o demanda (por j)
        Map<String, Double> oferta = new HashMap<>();
        Map<String, Double> demanda = new HashMap<>();
        Pattern termPattern = Pattern.compile("([+-]?\\d*\\.?\\d*)x(\\d+)", Pattern.CASE_INSENSITIVE);

        for (String r : restricciones) {
            String[] partes = parseRestriction(r);
            String lhs = partes[0];
            String op = partes[1];
            String rhs = partes[2];

            double rhsVal;
            try {
                rhsVal = Double.parseDouble(rhs);
            } catch (NumberFormatException ex) {
                continue;
            }

            Matcher tm = termPattern.matcher(lhs);
            Set<String> rowIdxs = new HashSet<>();
            Set<String> colIdxs = new HashSet<>();
            while (tm.find()) {
                String digits = tm.group(2);
                if (digits.length() != idxLen) {
                    rowIdxs.clear();
                    colIdxs.clear();
                    break;
                }
                String a = digits.substring(0, subLen);
                String b = digits.substring(subLen);
                rowIdxs.add(a);
                colIdxs.add(b);
            }

            if (rowIdxs.size() == 1 && colIdxs.size() >= 1 && (op.equals("<=") || op.equals("="))) {
                oferta.put(rowIdxs.iterator().next(), rhsVal);
            } else if (colIdxs.size() == 1 && rowIdxs.size() >= 1 && op.equals("=")) {
                demanda.put(colIdxs.iterator().next(), rhsVal);
            }
        }

        if (!oferta.keySet().containsAll(firstSet)) {
            return false;
        }
        if (!demanda.keySet().containsAll(secondSet)) {
            return false;
        }

        double sumOferta = oferta.values().stream().mapToDouble(Double::doubleValue).sum();
        double sumDemanda = demanda.values().stream().mapToDouble(Double::doubleValue).sum();

        // balancear si está en modo "seleccionado"
        if (metodo != 0 && Math.abs(sumOferta - sumDemanda) > 1e-9) {
            List<String> RArreglado = new ArrayList<>(Arrays.asList(restricciones));
            String nuevaFO = FO;

            if (sumOferta > sumDemanda) {
                double faltante = sumOferta - sumDemanda;
                String nuevaCol = "DF"; // demanda ficticia
                for (String fila : firstSet) {
                    String var = "x" + fila + nuevaCol;
                    nuevaFO = nuevaFO + " + 0" + var;
                }
                RArreglado.add("Σx_" + nuevaCol + " = " + faltante);
            } else {
                double faltante = sumDemanda - sumOferta;
                String nuevaFila = "OF"; // oferta ficticia
                for (String col : secondSet) {
                    String var = "x" + nuevaFila + col;
                    nuevaFO = nuevaFO + " + 0" + var;
                }
                RArreglado.add("Σx_" + nuevaFila + " = " + faltante);
            }

            setFO(nuevaFO);
            setR(RArreglado.toArray(new String[0]));
            return pair(metodo, nuevaFO, getR());
        }

        return Math.abs(sumOferta - sumDemanda) < 1e-9;
    }

    /**
     * Heurístico para detectar caso candidato a Dual Simplex. Actualmente: si
     * existe alguna restricción con RHS < 0 -> sugerir Dual Simplex. (Es un
     * heurístico simple; podemos mejorar con análisis de tabla inicial,
     * factibilidad, etc.)
     */
    private boolean checkDualSimplex(String[] restricciones, String FO, int metodo) {
    if (metodo != 0) {
        return pair(metodo, FO, restricciones);
    }
    // Decide por mí lo elige, como siempre, cuando hay un lado derecho escrito en negativo
    // (así un Min con >= sigue yendo al Gráfico o a Big M), pero ahora además exige las dos
    // condiciones de la teoría (∃ VR < 0 y Pj óptimos): antes podía elegirlo y fallar al calcular
    boolean hayNegativo = false;
    for (String r : restricciones) {
        try {
            hayNegativo |= Double.parseDouble(parseRestriction(r)[2]) < 0;
        } catch (NumberFormatException ex) {
            // ignorar no numéricos
        }
    }
    try {
        return hayNegativo && com.mycompany.problema.programacion.lineal.algoritmos.CondicionesSimplexDual
                .motivoNoAplica(FO, restricciones, ZType.getSelectedIndex() == 1) == null;
    } catch (IllegalArgumentException ex) {
        return false;
    }
}


// 4. Método Gráfico
    private boolean checkGrafico(String[] restricciones, String FO, int metodo) {
        // El método gráfico solo exige 2 variables de decisión. A diferencia
        // de Simplex/Big-M/Dual/etc, NO necesita transformar la FO ni las
        // restricciones (no usa holguras, excesos ni artificiales) porque
        // evalúa cada restricción tal cual (<=, >= o =) al validar los
        // vértices — por eso NO debe llamar a pair(), que no tiene un caso
        // para este método y por eso siempre devolvía false al elegirlo
        // manualmente. Tampoco debe descartar >= ni =, porque el gráfico
        // los soporta perfectamente (a diferencia de Big-M, que sí los
        // necesita para decidir si aplica).
        Pattern varPattern = Pattern.compile("x(\\d+)", Pattern.CASE_INSENSITIVE);
        Matcher m = varPattern.matcher(FO);
        Set<Integer> vars = new HashSet<>();
        while (m.find()) {
            vars.add(Integer.valueOf(m.group(1)));
        }
        return vars.size() == 2;
    }

    private boolean isZero(String s) {
        try {
            return Math.abs(Double.parseDouble(s.trim())) < 1e-9;
        } catch (NumberFormatException e) {
            return false;
        }
    }

// 5. Método Big-M
private boolean checkBigM(String[] restricciones, String FO, int metodo) {
    // Condición: restricciones con ≥ o = y RHS ≠ 0 → necesita artificiales
    for (String r : restricciones) {
        if (r.contains(">=") || (r.contains("=") && !r.trim().endsWith("0"))) {
            if (metodo == 0) {
                return true; // heurístico
            } else {
                return pair(metodo, FO, restricciones);
            }
        }
    }
    if (metodo != 0) {
        return pair(metodo, FO, restricciones);
    }
    return false;
}


// 6. Método Simplex Estándar
    private boolean checkSimplex(String[] restricciones, String FO, int metodo) {
        // Siempre válido, es el "catch-all"
        if (metodo != 0) {
            return pair(metodo, FO, restricciones);
        }
        return true;
    }

private boolean pair(int metodo, String FO, String[] R) {
    List<String> RArreglado;
    String nuevaFO;
    Pattern varPattern;
    Matcher mFO;
    int subLen;

    switch (metodo) {
        case 3: // Simplex: agregar holguras/excesos (y añadirlas a FO con coef 0)
            List<String> nuevasRestricciones = new ArrayList<>();
            String nuevaFOSB1 = FO == null ? "" : FO.trim();
            // como en los apuntes: holgura (+s) o exceso (−s) con el número de su restricción
            int numRestriccion = 0;

            for (String r : R) {
                numRestriccion++;
                String[] partes = parseRestriction(r);
                String lhs = partes[0].trim();
                String op  = partes[1].trim();
                String rhs = partes[2].trim();

                if (op.equals("<=")) {
                    String sVar = "s" + numRestriccion;
                    nuevasRestricciones.add(lhs + " + " + sVar + " = " + rhs);
                    nuevaFOSB1 = addZeroVarToFO(nuevaFOSB1, sVar);
                } else if (op.equals(">=")) {
                    String eVar = "s" + numRestriccion;
                    nuevasRestricciones.add(lhs + " - " + eVar + " = " + rhs);
                    nuevaFOSB1 = addZeroVarToFO(nuevaFOSB1, eVar);
                } else { // '='
                    nuevasRestricciones.add(lhs + " = " + rhs);
                }
            }

            setR(nuevasRestricciones.toArray(new String[0]));
            setFO(nuevaFOSB1);
            return true;

        case 4: // Big-M: agregar artificiales y penalizarlas en FO con M*(A#)
            nuevasRestricciones = new ArrayList<>();
            StringBuilder nuevaFOSB = new StringBuilder(FO == null ? "" : FO.trim());
            int numRestriccionA = 0;

            for (String r : R) {
                numRestriccionA++;
                String[] partes = parseRestriction(r);
                String lhs = partes[0].trim();
                String op  = partes[1].trim();
                String rhs = partes[2].trim();

                if (op.equals(">=") || (op.equals("=") && !isZero(rhs))) {
                    String artVar = "A" + numRestriccionA;   // A_i con el número de su restricción
                    // Para >=: normalmente harías "- e + a = rhs", pero para simplificar
                    // convertimos a igualdad con artificial y (opcional) exceso
                    // Aquí agregamos la artificial directamente:
                    nuevasRestricciones.add(lhs + " + " + artVar + " = " + rhs);
                    // penalizar en FO: usar M*ArtVar (agrega como + M*A# ; si usas max/min, ajusta signo)
                    nuevaFOSB.append(" + M*").append(artVar);
                } else {
                    nuevasRestricciones.add(lhs + " " + op + " " + rhs);
                }
            }

            setR(nuevasRestricciones.toArray(new String[0]));
            setFO(nuevaFOSB.toString());
            return true;

        case 5: // Dual Simplex: invertir restricciones con RHS < 0 (negar LHS y RHS, invertir op)
            nuevasRestricciones = new ArrayList<>();
            for (String r : R) {
                String[] partes = parseRestriction(r);
                String lhs = partes[0].trim();
                String op  = partes[1].trim();
                String rhs = partes[2].trim();

                double val;
                try {
                    val = Double.parseDouble(rhs);
                } catch (NumberFormatException ex) {
                    nuevasRestricciones.add(lhs + " " + op + " " + rhs);
                    continue;
                }

                if (val < 0) {
                    String nuevoOp;
                    if (op.equals("<=")) nuevoOp = ">=";
                    else if (op.equals(">=")) nuevoOp = "<=";
                    else nuevoOp = op;

                    String nuevoLHS = negateLHS(lhs);
                    String nuevoRHS = String.valueOf(-val);
                    nuevasRestricciones.add(nuevoLHS + " " + nuevoOp + " " + nuevoRHS);
                } else {
                    nuevasRestricciones.add(lhs + " " + op + " " + rhs);
                }
            }
            setR(nuevasRestricciones.toArray(new String[0]));
            setFO(FO);
            return true;

        case 6: // Costos Dual: balancear oferta/demanda creando INDICES NUMÉRICOS nuevos
            // reconstruimos oferta/demanda igual que en check y, si hay diferencia, agregamos columnas/filas numericas
            varPattern = Pattern.compile("x(\\d+)", Pattern.CASE_INSENSITIVE);
            mFO = varPattern.matcher(FO);
            if (!mFO.find()) return false;
            int idxLen = mFO.group(1).length();
            if (idxLen % 2 != 0) return false;
            subLen = idxLen / 2;

            // obtener sets de i y j desde FO
            Set<String> firstSet = new LinkedHashSet<>();
            Set<String> secondSet = new LinkedHashSet<>();
            mFO.reset();
            while (mFO.find()) {
                String digits = mFO.group(1);
                if (digits.length() != idxLen) return false;
                String a = digits.substring(0, subLen);
                String b = digits.substring(subLen);
                firstSet.add(a); secondSet.add(b);
            }

            // armar mapas oferta/demanda
            Map<String, Double> oferta = new LinkedHashMap<>();
            Map<String, Double> demanda = new LinkedHashMap<>();
            Pattern termPattern = Pattern.compile("([+-]?\\d*\\.?\\d*)x(\\d+)", Pattern.CASE_INSENSITIVE);
            for (String r : R) {
                String[] partes = parseRestriction(r);
                String lhs = partes[0]; String op = partes[1]; String rhs = partes[2];
                double rhsVal;
                try { rhsVal = Double.parseDouble(rhs); } catch (NumberFormatException ex) { continue; }

                Matcher tm = termPattern.matcher(lhs);
                Set<String> rowIdxs = new HashSet<>(), colIdxs = new HashSet<>();
                while (tm.find()) {
                    String digits = tm.group(2);
                    if (digits.length() != idxLen) { rowIdxs.clear(); colIdxs.clear(); break; }
                    String a = digits.substring(0, subLen), b = digits.substring(subLen);
                    rowIdxs.add(a); colIdxs.add(b);
                }
                if (rowIdxs.size() == 1 && colIdxs.size() >= 1 && (op.equals("<=") || op.equals("="))) {
                    oferta.put(rowIdxs.iterator().next(), rhsVal);
                } else if (colIdxs.size() == 1 && rowIdxs.size() >= 1 && op.equals("=")) {
                    demanda.put(colIdxs.iterator().next(), rhsVal);
                }
            }

            if (!oferta.keySet().containsAll(firstSet) || !demanda.keySet().containsAll(secondSet)) {
                return false;
            }

            double sumOferta = oferta.values().stream().mapToDouble(Double::doubleValue).sum();
            double sumDemanda = demanda.values().stream().mapToDouble(Double::doubleValue).sum();
            if (Math.abs(sumOferta - sumDemanda) < 1e-9) return true;

            // decidir índices nuevos: usamos la mayor fila/col existente + k
            int[] maxRC = getMaxRowCol(FO);
            int maxRow = maxRC[0], maxCol = maxRC[1];

            RArreglado = new ArrayList<>(Arrays.asList(R));
            nuevaFO = FO;

            if (sumOferta > sumDemanda) {
                double faltante = sumOferta - sumDemanda;
                // crear 1 nueva columna con index = maxCol+1
                int newCol = maxCol + 1;
                String newColStr = String.format("%0" + (idxLen/2) + "d", newCol);
                for (String fila : firstSet) {
                    String varDigits = fila + newColStr;
                    String var = "x" + varDigits;
                    nuevaFO = addZeroVarToFO(nuevaFO, var);
                }
                // crear restriccion de la nueva columna: suma_i x(i,newCol)=faltante
                StringBuilder sb = new StringBuilder();
                boolean first = true;
                for (String fila : firstSet) {
                    if (!first) sb.append(" + ");
                    sb.append("x").append(fila).append(newColStr);
                    first = false;
                }
                sb.append(" = ").append(String.valueOf((long)faltante));
                RArreglado.add(sb.toString());
            } else {
                double faltante = sumDemanda - sumOferta;
                // crear 1 nueva fila con index = maxRow+1
                int newRow = maxRow + 1;
                String newRowStr = String.format("%0" + (idxLen/2) + "d", newRow);
                for (String col : secondSet) {
                    String varDigits = newRowStr + col;
                    String var = "x" + varDigits;
                    nuevaFO = addZeroVarToFO(nuevaFO, var);
                }
                // restricción de la nueva fila: suma_j x(newRow,j) = faltante
                StringBuilder sb = new StringBuilder();
                boolean first = true;
                for (String col : secondSet) {
                    if (!first) sb.append(" + ");
                    sb.append("x").append(newRowStr).append(col);
                    first = false;
                }
                sb.append(" = ").append(String.valueOf((long)faltante));
                RArreglado.add(sb.toString());
            }

            setFO(nuevaFO);
            setR(RArreglado.toArray(new String[0]));
            return true;

        case 7: // Hungaro: asegurar indices numéricos y crear columnas/filas numéricas
            varPattern = Pattern.compile("x(\\d+)", Pattern.CASE_INSENSITIVE);
            mFO = varPattern.matcher(FO);
            if (!mFO.find()) return false;
            int idx = mFO.group(1).length();
            if (idx % 2 != 0) return false; // no se puede dividir

            // recolectar sets
            Set<String> filas = new LinkedHashSet<>();
            Set<String> cols = new LinkedHashSet<>();
            mFO.reset();
            while (mFO.find()) {
                String subIndice = mFO.group(1);
                int subL = subIndice.length()/2;
                filas.add(subIndice.substring(0, subL));
                cols.add(subIndice.substring(subL));
            }

            int difer = filas.size() - cols.size();
            if (difer == 0) return true;

            // decidir max indices
            int[] maxRC2 = getMaxRowCol(FO);
            int maxR = maxRC2[0], maxC = maxRC2[1];
            RArreglado = new ArrayList<>(Arrays.asList(R));
            nuevaFO = FO;

            if (difer > 0) {
                // agregar columnas numéricas: maxC+1 ... maxC+difer
                for (int k = 1; k <= difer; k++) {
                    int newCol = maxC + k;
                    String newColStr = String.format("%0" + (idx/2) + "d", newCol);
                    for (String fila : filas) {
                        String var = "x" + fila + newColStr;
                        nuevaFO = addZeroVarToFO(nuevaFO, var);
                    }
                    // agregar restricción columna (sum_i x(i,newCol)=1)
                    StringBuilder sb = new StringBuilder();
                    boolean first = true;
                    for (String fila : filas) {
                        if (!first) sb.append(" + ");
                        sb.append("x").append(fila).append(newColStr);
                        first = false;
                    }
                    sb.append(" = 1");
                    RArreglado.add(sb.toString());
                }
            } else {
                // agregar filas numéricas
                int need = -difer;
                for (int k = 1; k <= need; k++) {
                    int newRow = maxR + k;
                    String newRowStr = String.format("%0" + (idx/2) + "d", newRow);
                    for (String col : cols) {
                        String var = "x" + newRowStr + col;
                        nuevaFO = addZeroVarToFO(nuevaFO, var);
                    }
                    // agregar restricción fila (sum_j x(newRow,j)=1)
                    StringBuilder sb = new StringBuilder();
                    boolean first = true;
                    for (String col : cols) {
                        if (!first) sb.append(" + ");
                        sb.append("x").append(newRowStr).append(col);
                        first = false;
                    }
                    sb.append(" = 1");
                    RArreglado.add(sb.toString());
                }
            }

            setFO(nuevaFO);
            setR(RArreglado.toArray(new String[0]));
            return true;

        default:
            return false;
    }
}

    
    // Devuelve el par (maxFilaIndex, maxColIndex) leyendo subíndices numéricos x(ij)
private int[] getMaxRowCol(String FO) {
    Pattern varPattern = Pattern.compile("x(\\d+)");
    Matcher m = varPattern.matcher(FO);
    int idxLen = -1;
    Set<String> filas = new HashSet<>(), cols = new HashSet<>();
    while (m.find()) {
        String digits = m.group(1);
        if (idxLen == -1) idxLen = digits.length();
        if (digits.length() != idxLen) continue;
        int subLen = idxLen/2;
        String a = digits.substring(0, subLen);
        String b = digits.substring(subLen);
        filas.add(a); cols.add(b);
    }
    int maxRow = filas.stream().mapToInt(s -> Integer.parseInt(s)).max().orElse(0);
    int maxCol = cols.stream().mapToInt(s -> Integer.parseInt(s)).max().orElse(0);
    return new int[]{maxRow, maxCol, (idxLen==-1?0:idxLen)};
}

// Convierte un LHS en su negado: cambia signos de términos de forma segura.
// Ej: "3x11 - x12 + 5x13" -> "-3x11 + x12 - 5x13"
private String negateLHS(String lhs) {
    // añadir + delante si no tiene signo para facilitar reemplazos
    lhs = lhs.trim();
    if (lhs.length()==0) return lhs;
    if (!(lhs.charAt(0)=='+' || lhs.charAt(0)=='-')) lhs = "+" + lhs;
    // swap '+' and '-' safely
    lhs = lhs.replace("+", "##PLUS##");
    lhs = lhs.replace("-", "+");
    lhs = lhs.replace("##PLUS##", "-");
    // cleanup spaces
    return lhs.replaceAll("\\s+", " ").trim();
}

// Añade variable a FO con coef 0 (evita problemas de parseo)
private String addZeroVarToFO(String FO, String varName) {
    FO = (FO == null) ? "" : FO.trim();
    if (!FO.endsWith(" ") && FO.length()>0) FO += " ";
    // ejemplo: "+ 0x123"
    return FO + "+ 0" + varName;
}


    public String getFO() {
        return this.Fo;
    }

    public void setFO(String FO) {
        this.Fo = FO;
    }

    public String[] getR() {
        return this.R;
    }

    public void setR(String[] R) {
        this.R = R;
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> AlgoritmoBox;
    private javax.swing.JButton CalcButton;
    private SubIndiceTextPane ObjetiveFunction;
    private SubIndiceTextPane Restrictions;
    private javax.swing.JComboBox<String> ZType;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane3;
    // End of variables declaration//GEN-END:variables
}
