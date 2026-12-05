package com.mycompany.problema.programacion.lineal;

import java.awt.Color;
import java.awt.Image;
import java.awt.Toolkit;
import java.net.URL;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.UIManager;

/**
 * Carga centralizada del ícono y el logo de la app (Vertex) desde los
 * recursos del jar (src/main/resources), para no repetir la ruta en cada
 * ventana.
 */
public final class Recursos {

    private static Image iconoApp;
    private static ImageIcon logoApp;

    private static final String VENTANAS_UNICAS = "vertex.ventanasUnicas";
    private static final String HOVER_PERSISTENTE = "vertex.hoverPersistente";

    private static final class RegistroVentanas {
        private final java.util.Map<Object, java.awt.Window> abiertas = new java.util.HashMap<>();
    }

    private static final class HoverPersistente {
        private final javax.swing.AbstractButton boton;
        private final boolean rolloverOriginal;
        private final java.awt.event.MouseAdapter listener;
        private boolean activo = true;
        private int ventanasAbiertas;

        private HoverPersistente(javax.swing.AbstractButton boton) {
            this.boton = boton;
            rolloverOriginal = boton.isRolloverEnabled();
            listener = new java.awt.event.MouseAdapter() {
                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    javax.swing.SwingUtilities.invokeLater(() -> actualizar());
                }

                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    actualizar();
                }
            };
            boton.setRolloverEnabled(true);
            boton.addMouseListener(listener);
            actualizar();
        }

        private void actualizar() {
            if (activo) {
                boton.getModel().setRollover(true);
                boton.repaint();
            }
        }

        private void agregarVentana() {
            ventanasAbiertas++;
            actualizar();
        }

        private boolean quitarVentana() {
            ventanasAbiertas--;
            return ventanasAbiertas == 0;
        }

        private void cerrar() {
            activo = false;
            boton.removeMouseListener(listener);
            boton.getModel().setRollover(false);
            boton.setRolloverEnabled(rolloverOriginal);
            boton.repaint();
        }
    }

    private Recursos() {
    }

    static java.awt.Window mostrarVentanaUnica(java.awt.Window propietario, Object clave,
            java.util.function.Supplier<? extends java.awt.Window> crear) {
        return mostrarVentanaUnica(propietario, clave, null, crear);
    }

    static java.awt.Window mostrarVentanaUnica(java.awt.Window propietario, Object clave,
            javax.swing.AbstractButton boton, java.util.function.Supplier<? extends java.awt.Window> crear) {
        if (!(propietario instanceof javax.swing.RootPaneContainer)) {
            java.awt.Window nueva = crear.get();
            nueva.setVisible(true);
            return nueva;
        }
        javax.swing.JRootPane raiz = ((javax.swing.RootPaneContainer) propietario).getRootPane();
        Object dato = raiz.getClientProperty(VENTANAS_UNICAS);
        RegistroVentanas registro;
        if (dato instanceof RegistroVentanas) {
            registro = (RegistroVentanas) dato;
        } else {
            registro = new RegistroVentanas();
            raiz.putClientProperty(VENTANAS_UNICAS, registro);
        }
        java.awt.Window existente = registro.abiertas.get(clave);
        if (existente != null && existente.isDisplayable()) {
            mantenerHover(boton);
            existente.setVisible(true);
            existente.toFront();
            existente.requestFocus();
            return existente;
        }
        java.awt.Window nueva = crear.get();
        registro.abiertas.put(clave, nueva);
        registrarHover(boton);
        nueva.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                if (registro.abiertas.get(clave) == nueva) {
                    registro.abiertas.remove(clave);
                }
                liberarHover(boton);
            }
        });
        nueva.setVisible(true);
        return nueva;
    }

    static void mantenerHover(javax.swing.AbstractButton boton) {
        if (boton == null) {
            return;
        }
        Object dato = boton.getClientProperty(HOVER_PERSISTENTE);
        if (dato instanceof HoverPersistente) {
            ((HoverPersistente) dato).actualizar();
        } else {
            boton.putClientProperty(HOVER_PERSISTENTE, new HoverPersistente(boton));
        }
    }

    static void registrarHover(javax.swing.AbstractButton boton) {
        if (boton == null) {
            return;
        }
        Object dato = boton.getClientProperty(HOVER_PERSISTENTE);
        if (dato instanceof HoverPersistente) {
            ((HoverPersistente) dato).agregarVentana();
        } else {
            HoverPersistente hover = new HoverPersistente(boton);
            hover.agregarVentana();
            boton.putClientProperty(HOVER_PERSISTENTE, hover);
        }
    }

    static void liberarHover(javax.swing.AbstractButton boton) {
        if (boton == null) {
            return;
        }
        Object dato = boton.getClientProperty(HOVER_PERSISTENTE);
        if (dato instanceof HoverPersistente && ((HoverPersistente) dato).quitarVentana()) {
            ((HoverPersistente) dato).cerrar();
            boton.putClientProperty(HOVER_PERSISTENTE, null);
        }
    }

    static javax.swing.AbstractButton buscarBotonBarraTitulo(javax.swing.JFrame ventana, String texto) {
        javax.swing.JMenuBar barra = ventana.getJMenuBar();
        if (barra == null) {
            return null;
        }
        for (java.awt.Component componente : barra.getComponents()) {
            if (componente instanceof javax.swing.AbstractButton) {
                javax.swing.AbstractButton boton = (javax.swing.AbstractButton) componente;
                String etiqueta = boton.getText() == null ? "" : boton.getText();
                String tooltip = boton.getToolTipText() == null ? "" : boton.getToolTipText();
                if (etiqueta.contains(texto) || tooltip.contains(texto)) {
                    return boton;
                }
            }
        }
        return null;
    }

    /** Paleta y métricas comunes para todas las ventanas de Vertex. */
    public static void instalarEstilo() {
        UIManager.put("defaultFont", new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("Component.arc", 8);
        UIManager.put("Button.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("TextComponent.margin", new java.awt.Insets(8, 10, 8, 10));
        UIManager.put("ComboBox.padding", new java.awt.Insets(5, 9, 5, 9));
        UIManager.put("Button.margin", new java.awt.Insets(8, 16, 8, 16));
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("Table.rowHeight", 28);
        // como ColorUIResource: son colores "del look and feel", así FlatLaf los cambia solo al cambiar de
        // tema en vivo (los que Vertex pone a mano los traduce Recursos.recolorear)
        UIManager.put("Panel.background", new javax.swing.plaf.ColorUIResource(Tema.fondoPanel()));
        UIManager.put("TextField.background", new javax.swing.plaf.ColorUIResource(Tema.campo()));
        UIManager.put("TextArea.background", new javax.swing.plaf.ColorUIResource(Tema.campo()));
        UIManager.put("TextPane.background", new javax.swing.plaf.ColorUIResource(Tema.campo()));
        UIManager.put("EditorPane.background", new javax.swing.plaf.ColorUIResource(Tema.campo()));
        UIManager.put("Table.background", new javax.swing.plaf.ColorUIResource(Tema.campo()));
        UIManager.put("Button.background", new javax.swing.plaf.ColorUIResource(Tema.acento()));
        UIManager.put("Button.foreground", new javax.swing.plaf.ColorUIResource(java.awt.Color.WHITE));
        UIManager.put("Component.focusColor", Tema.foco());
        // el tema claro de FlatLaf tiene un fondo claro para el botón enfocado: con la navegación por
        // teclado (2.4.0) el foco ya se ve por el borde, así que cada botón conserva su propio color.
        UIManager.put("Button.focusedBackground", null);
        if (Tema.esAltoContraste()) {
            // alto contraste: botones negros con borde amarillo, foco grueso y bordes blancos
            UIManager.put("Button.hoverBackground", new java.awt.Color(60, 60, 0));
            UIManager.put("Button.pressedBackground", new java.awt.Color(90, 90, 0));
            UIManager.put("Button.borderColor", new javax.swing.plaf.ColorUIResource(Tema.foco()));
            UIManager.put("Button.borderWidth", 2);
            UIManager.put("Component.focusWidth", 2);
            UIManager.put("Component.borderColor", new javax.swing.plaf.ColorUIResource(Tema.borde()));
            UIManager.put("Table.gridColor", new javax.swing.plaf.ColorUIResource(Tema.borde()));
        } else {
            // Poner un borde explícito evita que FlatLaf conserve el amarillo del tema anterior.
            UIManager.put("Button.borderColor", new javax.swing.plaf.ColorUIResource(Tema.borde()));
            UIManager.put("Button.borderWidth", null);
            UIManager.put("Table.gridColor", new javax.swing.plaf.ColorUIResource(Tema.borde()));
            // un poco más claro / más oscuro que el acento (el morado de Vertex o el de la marca)
            UIManager.put("Button.hoverBackground", new javax.swing.plaf.ColorUIResource(Tema.hoverAcento()));
            UIManager.put("Button.pressedBackground", new javax.swing.plaf.ColorUIResource(Tema.presionadoAcento()));
            UIManager.put("Component.borderColor", new javax.swing.plaf.ColorUIResource(Tema.borde()));
        }
        // tooltips: con "Tooltips que duran más" se quedan un minuto en vez de 4 segundos
        javax.swing.ToolTipManager.sharedInstance().setDismissDelay(Ajustes.tooltipsLargos() ? 60_000 : 4_000);
    }

    // ------------------------------------------------------------------ cambio de tema en vivo (2.4.0)

    /** Componente cuyo color no depende del tema (p. ej. la tarjeta blanca del logo). */
    static final String COLOR_FIJO = "vertex.colorFijo";
    /** Panel cuyo fondo sigue el acento (negro en alto contraste, ambiguo con las tarjetas). */
    static final String FONDO_ACENTO = "vertex.fondoAcento";
    /** Runnable que vuelve a aplicar un estilo armado con colores del tema (FlatLaf.style, etc.). */
    static final String REESTILO = "vertex.reestilo";
    /** Botón secundario (fondo de tarjeta, texto de tinta), para no confundirlo con uno principal. */
    static final String SECUNDARIO = "vertex.secundario";

    /**
     * Cambia el tema de todas las ventanas abiertas sin cerrarlas (2.4.0): FlatLaf actualiza sus
     * propios colores, y los que Vertex puso a mano se traducen de la paleta de antes a la de
     * después, según el papel de cada uno (fondo, texto, borde...). Lo que se pinta leyendo Tema en
     * el momento (tableros, fondos con cuadrícula) se actualiza solo al repintar.
     */
    static void cambiarTemaEnVivo(Ajustes.ModoTema modo) {
        cambiarTemaEnVivo(() -> Tema.setModo(modo));
    }

    /** Igual, con cualquier cambio que afecte el tema (p. ej. Tema.recargar() tras restablecer los ajustes). */
    static void cambiarTemaEnVivo(Runnable cambio) {
        Tema.Paleta antes = Tema.paleta();
        cambio.run();
        Tema.aplicarLookAndFeel();
        Tema.Paleta despues = Tema.paleta();
        com.formdev.flatlaf.FlatLaf.updateUI();
        for (java.awt.Window w : java.awt.Window.getWindows()) {
            if (w.isDisplayable()) {
                recolorear(w, antes, despues);
                w.repaint();
            }
        }
    }

    static void recolorear(java.awt.Component c, Tema.Paleta antes, Tema.Paleta despues) {
        if (c instanceof javax.swing.JComponent
                && Boolean.TRUE.equals(((javax.swing.JComponent) c).getClientProperty(COLOR_FIJO))) {
            return;
        }
        if (c instanceof FondoAzulPlano) {
            c.setBackground(Tema.fondoVentana());
        } else if (c instanceof javax.swing.JComponent
                && Boolean.TRUE.equals(((javax.swing.JComponent) c).getClientProperty(FONDO_ACENTO))) {
            c.setBackground(Tema.acento());
        } else if (c.isBackgroundSet() && !(c.getBackground() instanceof javax.swing.plaf.UIResource)) {
            // los colores UIResource los pone FlatLaf y los actualiza él mismo: no se tocan
            Color nuevo = traducirRecordando(c, "fondo", c.getBackground(), rolDeFondo(c), antes, despues);
            if (nuevo != null) {
                c.setBackground(nuevo);
            }
        }
        if (c.isForegroundSet() && !(c.getForeground() instanceof javax.swing.plaf.UIResource)
                && !esTextoSobreAcento(c, despues)) {
            Color nuevo = traducirRecordando(c, "texto", c.getForeground(), Tema.Rol.TEXTO, antes, despues);
            if (nuevo != null) {
                c.setForeground(nuevo);
            }
        }
        if (c instanceof javax.swing.JComponent) {
            javax.swing.JComponent j = (javax.swing.JComponent) c;
            j.setBorder(recolorearBorde(j, j.getBorder(), antes, despues));
            Object reestilo = j.getClientProperty(REESTILO);
            if (reestilo instanceof Runnable) {
                ((Runnable) reestilo).run();
            }
        }
        if (c instanceof javax.swing.JTable) {
            javax.swing.JTable t = (javax.swing.JTable) c;
            t.setGridColor(Tema.borde());
            t.setSelectionBackground(Tema.seleccionFondo());
            t.setSelectionForeground(Tema.seleccionTexto());
            if (t.getTableHeader() != null) {
                t.getTableHeader().setBackground(Tema.encabezadoTabla());
                t.getTableHeader().setForeground(Tema.tinta());
            }
        }
        if (c instanceof javax.swing.JList) {
            ((javax.swing.JList<?>) c).setSelectionBackground(Tema.seleccionFondo());
            ((javax.swing.JList<?>) c).setSelectionForeground(Tema.seleccionTexto());
        }
        if (c instanceof javax.swing.RootPaneContainer) {
            javax.swing.JMenuBar barra = ((javax.swing.RootPaneContainer) c).getRootPane().getJMenuBar();
            if (barra != null) {
                recolorear(barra, antes, despues);
            }
        }
        if (c instanceof java.awt.Container) {
            for (java.awt.Component hijo : ((java.awt.Container) c).getComponents()) {
                recolorear(hijo, antes, despues);
            }
        }
    }

    private static Tema.Rol rolDeFondo(java.awt.Component c) {
        if (c instanceof javax.swing.text.JTextComponent || c instanceof javax.swing.JTable
                || c instanceof javax.swing.JViewport || c instanceof javax.swing.JList) {
            return Tema.Rol.FONDO_CAMPO;
        }
        if (c instanceof javax.swing.JButton && !esSecundario(c)
                && !"toolBarButton".equals(((javax.swing.JComponent) c).getClientProperty("JButton.buttonType"))) {
            return Tema.Rol.FONDO_BOTON;
        }
        return Tema.Rol.FONDO;
    }

    /** Texto blanco sobre un botón o panel de acento; no debe convertirse en la tinta del tema. */
    private static boolean esTextoSobreAcento(java.awt.Component c, Tema.Paleta despues) {
        if (c.getForeground() == null || c.getForeground().getRGB() != Color.WHITE.getRGB()) {
            return false;
        }
        if (c instanceof javax.swing.JButton && !esSecundario(c)
                && !"toolBarButton".equals(((javax.swing.JComponent) c).getClientProperty("JButton.buttonType"))) {
            return true;
        }
        Color acento = despues.color("acento");
        for (java.awt.Container padre = c.getParent(); padre != null; padre = padre.getParent()) {
            if (padre instanceof javax.swing.JComponent && ((javax.swing.JComponent) padre).isOpaque()
                    && padre.getBackground() != null && padre.getBackground().getRGB() == acento.getRGB()) {
                return true;
            }
        }
        return false;
    }

    private static boolean esSecundario(java.awt.Component c) {
        return Boolean.TRUE.equals(((javax.swing.JComponent) c).getClientProperty(SECUNDARIO));
    }

    /**
     * Traduce un color del tema y recuerda en el componente qué color era ("tarjeta", "campo"...).
     * En alto contraste varios colores son iguales (casi todo es negro): sin recordarlo, al volver a
     * claro u oscuro no se sabría si un fondo negro era una tarjeta, un campo o un botón.
     */
    private static Color traducirRecordando(java.awt.Component c, String clave, Color actual, Tema.Rol rol,
            Tema.Paleta antes, Tema.Paleta despues) {
        if (!(c instanceof javax.swing.JComponent)) {
            return antes.traducir(actual, rol, despues);
        }
        javax.swing.JComponent j = (javax.swing.JComponent) c;
        @SuppressWarnings("unchecked")
        java.util.Map<String, String> recordados = (java.util.Map<String, String>) j.getClientProperty(COLORES_DEL_TEMA);
        if (recordados == null) {
            recordados = new java.util.HashMap<>();
            j.putClientProperty(COLORES_DEL_TEMA, recordados);
        }
        String nombre = recordados.get(clave);
        // lo recordado vale mientras el componente siga con ese color (si el código lo cambió, se vuelve a reconocer)
        if (nombre == null || antes.color(nombre) == null || antes.color(nombre).getRGB() != actual.getRGB()) {
            nombre = antes.nombreDe(actual, rol);
            if (nombre == null) {
                return null;
            }
            recordados.put(clave, nombre);
        }
        return despues.color(nombre);
    }

    private static final String COLORES_DEL_TEMA = "vertex.coloresDelTema";

    private static javax.swing.border.Border recolorearBorde(java.awt.Component c, javax.swing.border.Border b,
            Tema.Paleta antes, Tema.Paleta despues) {
        if (b instanceof javax.swing.border.CompoundBorder) {
            javax.swing.border.CompoundBorder cb = (javax.swing.border.CompoundBorder) b;
            javax.swing.border.Border fuera = recolorearBorde(c, cb.getOutsideBorder(), antes, despues);
            javax.swing.border.Border dentro = recolorearBorde(c, cb.getInsideBorder(), antes, despues);
            return fuera == cb.getOutsideBorder() && dentro == cb.getInsideBorder()
                    ? b : BorderFactory.createCompoundBorder(fuera, dentro);
        }
        if (b instanceof javax.swing.plaf.UIResource) {
            return b; // borde de FlatLaf: lo actualiza él
        }
        if (b instanceof javax.swing.border.MatteBorder) {
            javax.swing.border.MatteBorder mb = (javax.swing.border.MatteBorder) b;
            Color nuevo = traducirRecordando(c, "borde", mb.getMatteColor(), Tema.Rol.BORDE, antes, despues);
            if (nuevo != null) {
                java.awt.Insets in = mb.getBorderInsets();
                return BorderFactory.createMatteBorder(in.top, in.left, in.bottom, in.right, nuevo);
            }
        } else if (b instanceof javax.swing.border.LineBorder) {
            javax.swing.border.LineBorder lb = (javax.swing.border.LineBorder) b;
            Color nuevo = traducirRecordando(c, "borde", lb.getLineColor(), Tema.Rol.BORDE, antes, despues);
            if (nuevo != null) {
                return new javax.swing.border.LineBorder(nuevo, lb.getThickness(), lb.getRoundedCorners());
            }
        }
        return b;
    }

    /** Mezcla dos colores: {@code t} = 0 da {@code a}, 1 da {@code b}. */
    static java.awt.Color mezclar(java.awt.Color a, java.awt.Color b, double t) {
        return new java.awt.Color(
                (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /** Ícono cuadrado para la barra de título / taskbar de cada ventana (el de la marca, si hay edición). */
    public static Image obtenerIcono() {
        if (iconoApp == null) {
            URL url = Marca.recurso("icono");
            if (url == null) {
                url = Recursos.class.getResource("/vertex-icon-256.png");
            }
            if (url != null) {
                iconoApp = Toolkit.getDefaultToolkit().getImage(url);
            }
        }
        return iconoApp;
    }

    /**
     * Versión del programa: la del manifest del jar (Implementation-Version) o, si se corre desde
     * NetBeans/clases sueltas, la de version.properties, que Maven llena desde el pom.xml. Devuelve
     * null si ninguna está disponible (p. ej. compilado sin Maven).
     */
    public static String versionApp() {
        Package pkg = Recursos.class.getPackage();
        String v = pkg != null ? pkg.getImplementationVersion() : null;
        if (v != null && !v.isBlank()) {
            return v;
        }
        try (java.io.InputStream in = Recursos.class.getResourceAsStream("/version.properties")) {
            if (in != null) {
                java.util.Properties p = new java.util.Properties();
                p.load(in);
                v = p.getProperty("version");
                if (v != null && !v.isBlank() && !v.contains("${")) {
                    return v.trim();
                }
            }
        } catch (java.io.IOException ignorada) {
            // sin versión: el logo queda sin número
        }
        return null;
    }

    /** Logo horizontal (ícono + "VERTEX" + subtítulo) para el encabezado de la ventana principal. */
    public static ImageIcon obtenerLogo() {
        if (logoApp == null) {
            URL url = Marca.recurso("logo"); // edición institucional: su logo
            if (url == null) {
                url = Recursos.class.getResource("/vertex-logo.png");
            }
            if (url != null) {
                logoApp = new ImageIcon(url);
            }
        }
        return logoApp;
    }

    /**
     * Logo escalado a un ancho fijo (alto proporcional), listo para usar
     * directamente como ícono de un JLabel. Se separó de obtenerLogo() para
     * poder usarlo como "custom creation code" en el editor de NetBeans sin
     * que el código de escalado quede enterrado dentro de initComponents()
     * (que NetBeans reescribe por completo cada vez que se guarda el form).
     */
    public static ImageIcon obtenerLogoEscalado(int anchoPx) {
        ImageIcon original = obtenerLogo();
        if (original == null) {
            return null;
        }
        Image escalado = original.getImage().getScaledInstance(anchoPx, -1, Image.SCALE_SMOOTH);
        return new ImageIcon(escalado);
    }

    /**
     * Logo "ND" de ND Studios a una altura fija, para la firma "Un producto"
     * de la pantalla principal. Se escala a 1x y 2x para que se vea nítido
     * también con el escalado de pantalla de Windows (125 %, 150 %...).
     * Devuelve null si el recurso no se pudo cargar.
     */
    public static ImageIcon obtenerMarcaND(int altoPx) {
        URL url = Recursos.class.getResource("/ND-Studios-logos/png/nd-icon-light.png");
        if (url == null) {
            return null;
        }
        try {
            java.awt.image.BufferedImage original = javax.imageio.ImageIO.read(url);
            int ancho = Math.round(altoPx * original.getWidth() / (float) original.getHeight());
            Image x1 = escalarSuave(original, ancho, altoPx);
            Image x2 = escalarSuave(original, ancho * 2, altoPx * 2);
            return new ImageIcon(new java.awt.image.BaseMultiResolutionImage(x1, x2));
        } catch (java.io.IOException ex) {
            return null;
        }
    }

    private static Image escalarSuave(Image original, int ancho, int alto) {
        java.awt.image.BufferedImage destino = new java.awt.image.BufferedImage(ancho, alto,
                java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = destino.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(java.awt.RenderingHints.KEY_RENDERING, java.awt.RenderingHints.VALUE_RENDER_QUALITY);
        // getScaledInstance(SMOOTH) promedia bien al reducir mucho (1200 px → 14 px)
        g.drawImage(original.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH), 0, 0, null);
        g.dispose();
        return destino;
    }

    /** Aplica el ícono de la app a una ventana; no hace nada si el recurso no se pudo cargar. */
    public static void aplicarIcono(java.awt.Window ventana) {
        Image icono = obtenerIcono();
        if (icono != null) {
            ventana.setIconImage(icono);
        }
    }

    // ---- accesibilidad: tamaño de la letra del resumen de cada paso ----
    static final int TAMANO_RESUMEN_NORMAL = 13;
    static final int TAMANO_RESUMEN_MIN = 10;
    static final int TAMANO_RESUMEN_MAX = 32;

    /** Tamaño de letra del resumen elegido por el usuario (13 si nunca lo cambió). */
    static int tamanoResumen() {
        return Ajustes.tamanoResumen();
    }

    /**
     * Zoom del cuadro de resumen (solución, Z, factible, óptimo), para leerlo
     * mejor: Ctrl + rueda del mouse, o Ctrl + "+", Ctrl + "−" y Ctrl + 0 para
     * volver al tamaño normal. El tamaño se recuerda para las próximas
     * ventanas y sesiones. Sin Ctrl, la rueda sigue desplazando el texto.
     */
    static void instalarZoomResumen(javax.swing.JTextArea area) {
        if (Boolean.TRUE.equals(area.getClientProperty("vertex.zoomResumen"))) {
            return;
        }
        area.putClientProperty("vertex.zoomResumen", true);
        area.addMouseWheelListener(e -> {
            if (e.isControlDown()) {
                cambiarTamanoResumen(area, tamanoActual(area) + (e.getWheelRotation() < 0 ? 1 : -1));
                e.consume();
                return;
            }
            // un listener propio de la rueda corta el desplazamiento del JScrollPane: se lo devuelve
            java.awt.Container scroll = javax.swing.SwingUtilities.getAncestorOfClass(javax.swing.JScrollPane.class, area);
            if (scroll != null) {
                scroll.dispatchEvent(javax.swing.SwingUtilities.convertMouseEvent(area, e, scroll));
            }
        });
        javax.swing.InputMap teclas = area.getInputMap(javax.swing.JComponent.WHEN_FOCUSED);
        javax.swing.ActionMap acciones = area.getActionMap();
        int ctrl = java.awt.event.InputEvent.CTRL_DOWN_MASK;
        for (int tecla : new int[]{java.awt.event.KeyEvent.VK_PLUS, java.awt.event.KeyEvent.VK_EQUALS, java.awt.event.KeyEvent.VK_ADD}) {
            teclas.put(javax.swing.KeyStroke.getKeyStroke(tecla, ctrl), "vertex.agrandarResumen");
        }
        for (int tecla : new int[]{java.awt.event.KeyEvent.VK_MINUS, java.awt.event.KeyEvent.VK_SUBTRACT}) {
            teclas.put(javax.swing.KeyStroke.getKeyStroke(tecla, ctrl), "vertex.achicarResumen");
        }
        for (int tecla : new int[]{java.awt.event.KeyEvent.VK_0, java.awt.event.KeyEvent.VK_NUMPAD0}) {
            teclas.put(javax.swing.KeyStroke.getKeyStroke(tecla, ctrl), "vertex.resumenNormal");
        }
        acciones.put("vertex.agrandarResumen", accion(() -> cambiarTamanoResumen(area, tamanoActual(area) + 1)));
        acciones.put("vertex.achicarResumen", accion(() -> cambiarTamanoResumen(area, tamanoActual(area) - 1)));
        acciones.put("vertex.resumenNormal", accion(() -> cambiarTamanoResumen(area, TAMANO_RESUMEN_NORMAL)));
    }

    private static int tamanoActual(javax.swing.JTextArea area) {
        return area.getFont().getSize();
    }

    /** Cambia el tamaño (entre 10 y 32) y lo guarda para las próximas ventanas. */
    static void cambiarTamanoResumen(javax.swing.JTextArea area, int tamano) {
        int nuevo = Math.max(TAMANO_RESUMEN_MIN, Math.min(TAMANO_RESUMEN_MAX, tamano));
        if (nuevo == tamanoActual(area)) {
            return;
        }
        area.setFont(area.getFont().deriveFont((float) nuevo)); // deriveFont conserva el respaldo del ∃
        Ajustes.setTamanoResumen(nuevo);
    }

    private static javax.swing.Action accion(Runnable r) {
        return new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                r.run();
            }
        };
    }

    /** Símbolos que usan los textos "Factible / Óptimo" de los tableros. */
    private static final String SIMBOLOS = "∃≤≥";

    /**
     * La misma fuente (misma familia, estilo y tamaño), pero con respaldo
     * para los caracteres que no trae: Consolas y Segoe UI no tienen el ∃
     * de {@link #motivoNoOptimo} y Swing lo dibujaría como un cuadro.
     * StyleContext arma una fuente compuesta que sigue siendo Consolas (o
     * Segoe UI) y toma solo los glifos que faltan de otra fuente del sistema.
     * deriveFont le quita el UIResource, para que FlatLaf no la reemplace al
     * cambiar entre tema claro y oscuro.
     */
    public static java.awt.Font fuenteConSimbolos(java.awt.Font base) {
        if (base.canDisplayUpTo(SIMBOLOS) == -1) {
            return base;
        }
        java.awt.Font compuesta = javax.swing.text.StyleContext.getDefaultStyleContext()
                .getFont(base.getFamily(), base.getStyle(), base.getSize());
        return compuesta.canDisplayUpTo(SIMBOLOS) == -1
                ? compuesta.deriveFont(base.getStyle(), base.getSize2D()) : base;
    }

    /**
     * Por qué un tablero todavía no es óptimo, con el criterio de los
     * P<sub>j</sub> = C<sub>j</sub> − Z<sub>j</sub>: en Zmax queda alguno
     * &gt; 0, en Zmin alguno &lt; 0.
     */
    public static String motivoNoOptimo(boolean esMin) {
        return "No — ∃ Pj " + (esMin ? "< 0" : "> 0");
    }

    /**
     * Instala en la ventana una JMenuBar vacía con un único botón "(?)"
     * pegado a la derecha (junto a minimizar/cerrar, gracias a las
     * decoraciones de ventana de FlatLaf). Al pasar el mouse por encima
     * muestra {@code contenidoAyudaHtml} como tooltip — igual que el patrón
     * ya usado en SubIndiceTextPane para los inputs de Z/restricciones, así
     * que el usuario que ya sabe qué significa cada color nunca lo ve. Al
     * hacer clic, abre una subventana (ver {@link VentanaAyudaAlgoritmo})
     * con esa misma colorimetría y una explicación teórica básica de cómo
     * funciona el algoritmo de esa ventana.
     *
     * @param ventana            la JFrame donde se instala la barra
     * @param tituloAlgoritmo    nombre corto del algoritmo (p. ej. "Simplex"),
     *                           usado como título de la subventana de ayuda
     * @param contenidoAyudaHtml colorimetría, ya envuelta en {@code <html>...</html>}
     * @param teoriaHtml         explicación teórica del algoritmo, como fragmento HTML
     *                           (sin las etiquetas {@code <html>}/{@code <body>})
     */
    public static void instalarAyudaEnBarraTitulo(javax.swing.JFrame ventana, String tituloAlgoritmo,
            String contenidoAyudaHtml, String teoriaHtml) {
        ventana.setJMenuBar(barraAyuda(tituloAlgoritmo, contenidoAyudaHtml, teoriaHtml, ventana));
    }

    /** Instala el mismo control de ayuda en una ventana de diálogo modal. */
    public static void instalarAyudaEnBarraTitulo(javax.swing.JDialog ventana, String tituloAlgoritmo,
            String contenidoAyudaHtml, String teoriaHtml) {
        ventana.setJMenuBar(barraAyuda(tituloAlgoritmo, contenidoAyudaHtml, teoriaHtml, ventana));
    }

    private static javax.swing.JMenuBar barraAyuda(String tituloAlgoritmo, String contenidoAyudaHtml,
            String teoriaHtml, java.awt.Window ventana) {
        // la colorimetría se cuenta con los nombres de la paleta elegida (y sus símbolos, si están activos)
        if (contenidoAyudaHtml != null && contenidoAyudaHtml.contains("Colorimetría")) {
            contenidoAyudaHtml = Colorimetria.ayuda(contenidoAyudaHtml);
        }
        final String ayudaHtml = contenidoAyudaHtml;
        javax.swing.JButton boton = new javax.swing.JButton("(?)");
        boton.putClientProperty("JButton.buttonType", "toolBarButton");
        boton.setFocusable(false);
        boton.setToolTipText(ayudaHtml);
        boton.getAccessibleContext().setAccessibleName("Ayuda de " + tituloAlgoritmo + " (F1)");
        boton.setForeground(Tema.tinta());
        boton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        boton.addActionListener(evt -> mostrarVentanaUnica(ventana, "ayudaAlgoritmo", boton,
                () -> new VentanaAyudaAlgoritmo(ventana, tituloAlgoritmo, ayudaHtml, teoriaHtml)));
        // F1 abre la ayuda y Esc cierra la ventana (como si se cerrara con la X: así se guarda su posición)
        javax.swing.JRootPane raiz = ventana instanceof javax.swing.RootPaneContainer
                ? ((javax.swing.RootPaneContainer) ventana).getRootPane() : null;
        if (raiz != null) {
            raiz.registerKeyboardAction(e -> boton.doClick(),
                    javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_F1, 0),
                    javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
            raiz.registerKeyboardAction(e -> ventana.dispatchEvent(
                    new java.awt.event.WindowEvent(ventana, java.awt.event.WindowEvent.WINDOW_CLOSING)),
                    javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                    javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        }
        javax.swing.JMenuBar barra = new javax.swing.JMenuBar();
        barra.add(javax.swing.Box.createHorizontalGlue());
        barra.add(boton);
        // ventanas de métodos: teclado para los pasos y "Copiar tablero". Se instala al abrirse, cuando
        // ya están todos sus componentes (algunas agregan los botones después de instalar la ayuda).
        if (ventana instanceof javax.swing.JFrame) {
            javax.swing.JFrame frame = (javax.swing.JFrame) ventana;
            frame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowOpened(java.awt.event.WindowEvent e) {
                    instalarTecladoMetodo(frame);
                }
            });
        }
        return barra;
    }

    /**
     * Atajos de las ventanas de métodos (ver Atajos): ← / → y RePág / AvPág para el paso anterior y
     * el siguiente, Inicio y Fin para el primero y el último, y Ctrl + Shift + C (o el botón "Copiar
     * tablero" de la barra de título) para copiar la tabla como texto. Busca los botones por su
     * texto, así no hay que tocar el .form de cada ventana.
     */
    static void instalarTecladoMetodo(javax.swing.JFrame ventana) {
        if (Boolean.TRUE.equals(ventana.getRootPane().getClientProperty("vertex.tecladoMetodo"))) {
            return;
        }
        ventana.getRootPane().putClientProperty("vertex.tecladoMetodo", true);
        javax.swing.JButton anterior = buscarBoton(ventana.getContentPane(), "Anterior");
        javax.swing.JButton siguiente = buscarBoton(ventana.getContentPane(), "Siguiente");
        javax.swing.JTable tabla = buscarTabla(ventana.getContentPane());
        javax.swing.JRootPane raiz = ventana.getRootPane();
        int enVentana = javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW;
        if (anterior != null && siguiente != null) {
            anterior.getAccessibleContext().setAccessibleName("Paso anterior");
            siguiente.getAccessibleContext().setAccessibleName("Paso siguiente");
            Runnable atras = () -> pulsarSiActivo(anterior);
            Runnable adelante = () -> pulsarSiActivo(siguiente);
            for (int tecla : new int[]{java.awt.event.KeyEvent.VK_PAGE_UP}) {
                raiz.registerKeyboardAction(e -> atras.run(), javax.swing.KeyStroke.getKeyStroke(tecla, 0), enVentana);
            }
            for (int tecla : new int[]{java.awt.event.KeyEvent.VK_PAGE_DOWN}) {
                raiz.registerKeyboardAction(e -> adelante.run(), javax.swing.KeyStroke.getKeyStroke(tecla, 0), enVentana);
            }
            java.awt.KeyEventDispatcher navegador = evento -> {
                if (evento.getID() != java.awt.event.KeyEvent.KEY_PRESSED || evento.isConsumed()
                        || !ventana.isActive() || evento.getModifiersEx() != 0) {
                    return false;
                }
                if (evento.getKeyCode() == java.awt.event.KeyEvent.VK_LEFT) {
                    atras.run();
                    evento.consume();
                    return true;
                }
                if (evento.getKeyCode() == java.awt.event.KeyEvent.VK_RIGHT) {
                    adelante.run();
                    evento.consume();
                    return true;
                }
                return false;
            };
            java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(navegador);
            ventana.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent e) {
                    java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(navegador);
                }
            });
            raiz.registerKeyboardAction(e -> repetirMientrasActivo(anterior),
                    javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_HOME, 0), enVentana);
            raiz.registerKeyboardAction(e -> repetirMientrasActivo(siguiente),
                    javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_END, 0), enVentana);
            // RePág y AvPág también navegan pasos cuando la tabla tiene el foco.
            javax.swing.InputMap mapaTabla = tabla == null ? null
                    : tabla.getInputMap(javax.swing.JComponent.WHEN_FOCUSED);
            if (mapaTabla != null) {
                for (int tecla : new int[]{java.awt.event.KeyEvent.VK_PAGE_UP}) {
                    mapaTabla.put(javax.swing.KeyStroke.getKeyStroke(tecla, 0), "vertex.pasoAnterior");
                }
                for (int tecla : new int[]{java.awt.event.KeyEvent.VK_PAGE_DOWN}) {
                    mapaTabla.put(javax.swing.KeyStroke.getKeyStroke(tecla, 0), "vertex.pasoSiguiente");
                }
                tabla.getActionMap().put("vertex.pasoAnterior", new javax.swing.AbstractAction() {
                    @Override
                    public void actionPerformed(java.awt.event.ActionEvent e) {
                        atras.run();
                    }
                });
                tabla.getActionMap().put("vertex.pasoSiguiente", new javax.swing.AbstractAction() {
                    @Override
                    public void actionPerformed(java.awt.event.ActionEvent e) {
                        adelante.run();
                    }
                });
            }
        }
        if (tabla != null && ventana.getJMenuBar() != null) {
            Runnable copiar = () -> {
                String texto = tableroComoTexto(tabla);
                java.awt.Toolkit.getDefaultToolkit().getSystemClipboard()
                        .setContents(new java.awt.datatransfer.StringSelection(texto), null);
            };
            agregarBotonBarraTitulo(ventana, "Copiar tablero",
                    "Copia la tabla de este paso para pegarla en Excel o Word", copiar);
            raiz.registerKeyboardAction(e -> copiar.run(), javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_C,
                    java.awt.event.InputEvent.CTRL_DOWN_MASK | java.awt.event.InputEvent.SHIFT_DOWN_MASK), enVentana);
            tabla.getAccessibleContext().setAccessibleName("Tablero del paso actual");
        }
        // la IA explica en palabras el paso que se está viendo (2.4.0)
        if ((tabla != null || buscarResumenEn(ventana.getContentPane()) != null) && ventana.getJMenuBar() != null) {
            agregarBotonBarraTitulo(ventana, "Explicar (IA)",
                    "Explica el paso actual",
                    boton -> VentanaConversacionIA.explicarPaso(ventana, boton));
        }
    }

    static javax.swing.JTable buscarTablaEn(java.awt.Container contenedor) {
        return buscarTabla(contenedor);
    }

    /** El cuadro de resumen de una ventana de método (el primer JTextArea), o null. */
    static javax.swing.JTextArea buscarResumenEn(java.awt.Container contenedor) {
        for (java.awt.Component c : contenedor.getComponents()) {
            if (c instanceof javax.swing.JTextArea) {
                return (javax.swing.JTextArea) c;
            }
            if (c instanceof java.awt.Container) {
                javax.swing.JTextArea t = buscarResumenEn((java.awt.Container) c);
                if (t != null) {
                    return t;
                }
            }
        }
        return null;
    }

    /** Texto de la etiqueta "Tablero 2 de 4 — …" / "Tabla 3 de 5 — …" de una ventana de método, o null. */
    static String tituloDelPaso(java.awt.Container contenedor) {
        for (java.awt.Component c : contenedor.getComponents()) {
            if (c instanceof javax.swing.JLabel) {
                String t = textoPlano(((javax.swing.JLabel) c).getText());
                if (t.matches("(?is)^(tablero|tabla|paso|iteraci).*")) {
                    return t;
                }
            }
            if (c instanceof java.awt.Container) {
                String t = tituloDelPaso((java.awt.Container) c);
                if (t != null) {
                    return t;
                }
            }
        }
        return null;
    }

    static void pulsarSiActivo(javax.swing.JButton boton) {
        if (boton != null && boton.isEnabled() && boton.isShowing()) {
            boton.doClick(0);
        }
    }

    private static void repetirMientrasActivo(javax.swing.JButton boton) {
        for (int i = 0; i < 10_000 && boton.isEnabled() && boton.isShowing(); i++) {
            boton.doClick(0);
        }
    }

    static javax.swing.JButton buscarBoton(java.awt.Container contenedor, String texto) {
        for (java.awt.Component c : contenedor.getComponents()) {
            if (c instanceof javax.swing.JButton && ((javax.swing.JButton) c).getText() != null
                    && ((javax.swing.JButton) c).getText().contains(texto)) {
                return (javax.swing.JButton) c;
            }
            if (c instanceof java.awt.Container) {
                javax.swing.JButton b = buscarBoton((java.awt.Container) c, texto);
                if (b != null) {
                    return b;
                }
            }
        }
        return null;
    }

    private static javax.swing.JTable buscarTabla(java.awt.Container contenedor) {
        for (java.awt.Component c : contenedor.getComponents()) {
            if (c instanceof javax.swing.JTable) {
                return (javax.swing.JTable) c;
            }
            if (c instanceof java.awt.Container) {
                javax.swing.JTable t = buscarTabla((java.awt.Container) c);
                if (t != null) {
                    return t;
                }
            }
        }
        return null;
    }

    /**
     * La tabla visible como texto: encabezados y filas separados por tabulaciones, para pegar en
     * Excel, Word o leerla con un lector de pantalla. Las celdas de varias líneas (HTML) se unen con " / ".
     */
    static String tableroComoTexto(javax.swing.JTable tabla) {
        StringBuilder sb = new StringBuilder();
        int columnas = tabla.getColumnCount();
        for (int j = 0; j < columnas; j++) {
            sb.append(j > 0 ? "\t" : "").append(textoPlano(tabla.getColumnName(j)));
        }
        sb.append(System.lineSeparator());
        for (int i = 0; i < tabla.getRowCount(); i++) {
            for (int j = 0; j < columnas; j++) {
                Object v = tabla.getValueAt(i, j);
                sb.append(j > 0 ? "\t" : "").append(v == null ? "" : textoPlano(v.toString()));
            }
            sb.append(System.lineSeparator());
        }
        return sb.toString();
    }

    static String textoPlano(String s) {
        if (s == null) {
            return "";
        }
        return s.replaceAll("(?i)<br\\s*/?>", " / ").replaceAll("<[^>]*>", "")
                .replace("&nbsp;", " ").replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&")
                .replace("\t", " ").replace("\n", " / ").trim();
    }

    /**
     * Agrega un botón de texto a la barra de título, a la izquierda del
     * "(?)" (por ejemplo "Sensibilidad"). Llamar después de
     * {@link #instalarAyudaEnBarraTitulo}.
     */
    public static javax.swing.JButton agregarBotonBarraTitulo(javax.swing.JFrame ventana, String texto,
            String tooltip, Runnable accion) {
        return agregarBotonBarraTitulo(ventana, texto, tooltip, boton -> accion.run());
    }

    public static javax.swing.JButton agregarBotonBarraTitulo(javax.swing.JFrame ventana, String texto,
            String tooltip, java.util.function.Consumer<javax.swing.JButton> accion) {
        javax.swing.JButton boton = new javax.swing.JButton(texto);
        boton.putClientProperty("JButton.buttonType", "toolBarButton");
        boton.setFocusable(false);
        boton.setToolTipText(tooltip);
        boton.setForeground(Tema.acentoTexto());
        boton.setFont(boton.getFont().deriveFont(java.awt.Font.BOLD));
        boton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        boton.addActionListener(evt -> accion.accept(boton));
        javax.swing.JMenuBar barra = ventana.getJMenuBar();
        // justo antes del "(?)", que es el último componente de la barra
        barra.add(boton, Math.max(0, barra.getComponentCount() - 1));
        barra.revalidate();
        return boton;
    }

    /**
     * Envuelve todo el contentPane ya armado por initComponents() (con su
     * GroupLayout intacto) dentro de un fondo azul plano, tratándolo como
     * una sola "tarjeta blanca" con margen — igual que se hizo con
     * jPanel1 en PrincipalPage, pero acá no hay un sub-panel separado que
     * extraer, así que se envuelve el contentPane completo.
     *
     * Debe llamarse DESPUÉS de initComponents() en el constructor de cada
     * ventana, nunca dentro de initComponents (que NetBeans regenera).
     */
    public static void envolverEnFondoAzul(javax.swing.JFrame ventana) {
        javax.swing.JPanel contenidoOriginal = (javax.swing.JPanel) ventana.getContentPane();
        contenidoOriginal.setBackground(Tema.tarjeta());
        contenidoOriginal.setOpaque(true);

        FondoAzulPlano fondo = new FondoAzulPlano();
        fondo.setLayout(new java.awt.GridBagLayout());
        java.awt.GridBagConstraints gbc = new java.awt.GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = java.awt.GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.insets = new java.awt.Insets(16, 16, 16, 16);
        fondo.add(contenidoOriginal, gbc);

        ventana.setContentPane(fondo);
        ventana.revalidate();
        ventana.repaint();
    }

    /**
     * Recorre recursivamente el árbol de componentes de una ventana ya
     * armada y le aplica la misma paleta moderna que ya se usa en
     * PrincipalPage (tinta/acento/tarjeta con borde suave), sin necesidad
     * de conocer los nombres de campo específicos de cada una de las 7
     * ventanas — solo mira el TIPO de cada componente, así que es seguro
     * de llamar sobre cualquier ventana sin arriesgar el layout.
     *
     * Llamar DESPUÉS de envolverEnFondoAzul(), para que alcance a estilizar
     * el contenido real (que a esa altura ya quedó reparentado adentro).
     */
    public static void modernizarVentana(java.awt.Container contenedor) {
        for (java.awt.Component c : contenedor.getComponents()) {
            if (c instanceof javax.swing.JPanel && !(c instanceof FondoAzulPlano) && ((javax.swing.JPanel) c).isOpaque()) {
                c.setBackground(Tema.tarjeta());
            }
            if (c instanceof javax.swing.JLabel) {
                javax.swing.JLabel l = (javax.swing.JLabel) c;
                l.setForeground(Tema.tinta());
            } else if (c instanceof javax.swing.JButton) {
                javax.swing.JButton b = (javax.swing.JButton) c;
                if (!"toolBarButton".equals(b.getClientProperty("JButton.buttonType"))) {
                    b.setFocusPainted(false);
                }
            } else if (c instanceof javax.swing.JTable) {
                javax.swing.JTable t = (javax.swing.JTable) c;
                t.setSelectionBackground(Tema.seleccionFondo());
                t.setSelectionForeground(Tema.seleccionTexto());
                t.setGridColor(Tema.borde());
                t.setBackground(Tema.campo());
                t.setForeground(Tema.tinta());
                if (t.getTableHeader() != null) {
                    t.getTableHeader().setBackground(Tema.encabezadoTabla());
                    t.getTableHeader().setForeground(Tema.tinta());
                    t.getTableHeader().setFont(t.getTableHeader().getFont().deriveFont(java.awt.Font.BOLD));
                }
            } else if (c instanceof javax.swing.JScrollPane) {
                ((javax.swing.JScrollPane) c).setBorder(javax.swing.BorderFactory.createLineBorder(Tema.borde()));
                ((javax.swing.JScrollPane) c).getViewport().setBackground(Tema.campo());
            } else if (c instanceof javax.swing.JTextArea) {
                javax.swing.JTextArea ta = (javax.swing.JTextArea) c;
                // con respaldo para el ∃ de los textos "Factible / Óptimo", en el tamaño que eligió el usuario
                ta.setFont(fuenteConSimbolos(new java.awt.Font("Consolas", java.awt.Font.PLAIN, tamanoResumen())));
                ta.setBackground(Tema.campo());
                ta.setForeground(Tema.tinta());
                instalarZoomResumen(ta);
            }
            if (c instanceof java.awt.Container) {
                modernizarVentana((java.awt.Container) c);
            }
        }
    }
}
