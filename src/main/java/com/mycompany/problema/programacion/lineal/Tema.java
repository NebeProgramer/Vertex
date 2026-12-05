package com.mycompany.problema.programacion.lineal;

import java.awt.Color;

/**
 * Colores de Vertex según su significado (tarjeta, texto, borde...), en
 * versión clara, oscura y de alto contraste. Las ventanas piden el color aquí
 * en vez de usar Color.WHITE o un RGB fijo, así el modo oscuro no deja texto
 * negro sobre fondo negro. Los colores se actualizan en las ventanas abiertas
 * cuando cambia el tema.
 *
 * Los colores de la colorimetría (pivote naranja, amarillo, verdes...) NO
 * cambian con el tema, para que la tabla del README siga siendo válida;
 * encima de ellos se usa siempre {@link #textoSobreResaltado()}. La paleta
 * apta para daltonismo es un ajuste aparte (ver Colorimetria).
 */
public final class Tema {

    private static Ajustes.ModoTema modo = modoEfectivo();

    private Tema() {
    }

    /**
     * El tema guardado, salvo que Windows tenga activo el alto contraste y el
     * usuario haya dejado "Seguir el alto contraste de Windows" (por defecto sí).
     */
    private static Ajustes.ModoTema modoEfectivo() {
        if (Ajustes.seguirAltoContrasteWindows() && altoContrasteDeWindows()) {
            return Ajustes.ModoTema.ALTO_CONTRASTE;
        }
        return Ajustes.modoTema();
    }

    /** true si Windows está en modo de alto contraste (propiedad de escritorio de AWT). */
    static boolean altoContrasteDeWindows() {
        try {
            Object valor = java.awt.Toolkit.getDefaultToolkit().getDesktopProperty("win.highContrast.on");
            return Boolean.TRUE.equals(valor);
        } catch (RuntimeException | java.awt.AWTError ex) {
            return false; // sin escritorio (headless) o fuera de Windows
        }
    }

    /** Tema en uso ahora mismo. */
    public static Ajustes.ModoTema modo() {
        return modo;
    }

    /** true en oscuro y en alto contraste (los dos tienen fondo oscuro). */
    public static boolean esOscuro() {
        return modo != Ajustes.ModoTema.CLARO;
    }

    public static boolean esAltoContraste() {
        return modo == Ajustes.ModoTema.ALTO_CONTRASTE;
    }

    /** Cambia el tema y lo recuerda para la próxima vez que se abra Vertex. */
    public static void setModo(Ajustes.ModoTema nuevo) {
        Ajustes.setModoTema(nuevo);
        Ajustes.guardar();
        modo = modoEfectivo();
    }

    /** Equivale a {@link #setModo} con claro u oscuro (se conserva para el código anterior). */
    public static void setOscuro(boolean valor) {
        setModo(valor ? Ajustes.ModoTema.OSCURO : Ajustes.ModoTema.CLARO);
    }

    /** Vuelve a leer el tema de las preferencias (después de restablecer los ajustes). */
    static void recargar() {
        modo = modoEfectivo();
    }

    /** Activa el look and feel de FlatLaf del tema actual y la paleta de Vertex. */
    public static void aplicarLookAndFeel() {
        if (esOscuro()) {
            com.formdev.flatlaf.FlatDarkLaf.setup();
        } else {
            com.formdev.flatlaf.FlatLightLaf.setup();
        }
        Recursos.instalarEstilo();
    }

    /** Claro / oscuro / alto contraste. */
    private static Color elegir(Color claro, Color osc, Color contraste) {
        switch (modo) {
            case OSCURO:
                return osc;
            case ALTO_CONTRASTE:
                return contraste;
            default:
                return claro;
        }
    }

    private static final Color NEGRO = Color.BLACK;
    private static final Color BLANCO = Color.WHITE;
    /** Amarillo del alto contraste: el color de los enlaces y del foco en el alto contraste de Windows. */
    private static final Color AMARILLO_CONTRASTE = new Color(255, 255, 0);

    /** Fondo de las tarjetas y del contenido de las ventanas. */
    public static Color tarjeta() {
        return elegir(Color.WHITE, new Color(43, 45, 50), NEGRO);
    }

    /** Fondo general de los paneles (detrás de las tarjetas). */
    public static Color fondoPanel() {
        return elegir(new Color(246, 248, 251), new Color(32, 33, 37), NEGRO);
    }

    /** Fondo de los campos de texto y de las celdas normales de las tablas. */
    public static Color campo() {
        return elegir(Color.WHITE, new Color(36, 38, 43), NEGRO);
    }

    /** Texto principal. */
    public static Color tinta() {
        return elegir(new Color(23, 45, 66), new Color(226, 232, 240), BLANCO);
    }

    /** Texto secundario (ayudas, firma, placeholders). */
    public static Color textoSuave() {
        return elegir(new Color(110, 122, 136), new Color(150, 160, 175), BLANCO);
    }

    public static Color borde() {
        return elegir(new Color(220, 226, 234), new Color(64, 68, 76), BLANCO);
    }

    /**
     * Fondo de los botones principales (el texto encima va en blanco). En alto
     * contraste es negro con borde amarillo, como los botones de Windows.
     */
    public static Color acento() {
        // edición institucional (Marca): su color de acento; en alto contraste manda la accesibilidad
        return modo == Ajustes.ModoTema.ALTO_CONTRASTE ? NEGRO : Marca.color("acento", new Color(68, 56, 208));
    }

    /** Morado para TEXTO: en oscuro se aclara, porque el original no se lee sobre fondo oscuro. */
    public static Color acentoTexto() {
        return modo == Ajustes.ModoTema.ALTO_CONTRASTE ? AMARILLO_CONTRASTE
                : Marca.colorTema("acentoTexto", new Color(68, 56, 208), new Color(160, 150, 255));
    }

    /** Fondo de la ventana principal y del marco de las ventanas de resultados. */
    public static Color fondoVentana() {
        return modo == Ajustes.ModoTema.ALTO_CONTRASTE ? NEGRO
                : Marca.colorTema("fondoVentana", new Color(68, 56, 208), new Color(26, 23, 60));
    }

    public static Color encabezadoTabla() {
        return modo == Ajustes.ModoTema.ALTO_CONTRASTE ? new Color(40, 40, 40)
                : Marca.colorTema("encabezado", new Color(245, 246, 250), new Color(52, 54, 61));
    }

    /** Botones secundarios (Limpiar, Cancelar...): al pasar el mouse y al presionarlos. */
    public static Color hoverSecundario() {
        return elegir(new Color(238, 240, 251), new Color(58, 56, 90), new Color(70, 70, 0));
    }

    /** Fondo de hover para los botones principales. */
    public static Color hoverAcento() {
        return modo == Ajustes.ModoTema.ALTO_CONTRASTE
                ? new Color(60, 60, 0) : mezclar(acento(), Color.WHITE, 0.12);
    }

    /** Fondo presionado para los botones principales. */
    public static Color presionadoAcento() {
        return modo == Ajustes.ModoTema.ALTO_CONTRASTE
                ? new Color(90, 90, 0) : mezclar(acento(), Color.BLACK, 0.18);
    }

    private static Color mezclar(Color base, Color destino, double proporcion) {
        return new Color(
                (int) (base.getRed() * (1 - proporcion) + destino.getRed() * proporcion),
                (int) (base.getGreen() * (1 - proporcion) + destino.getGreen() * proporcion),
                (int) (base.getBlue() * (1 - proporcion) + destino.getBlue() * proporcion));
    }

    /** Fondo de lo seleccionado en listas y tablas (en alto contraste, amarillo: el acento es negro). */
    public static Color seleccionFondo() {
        return modo == Ajustes.ModoTema.ALTO_CONTRASTE ? AMARILLO_CONTRASTE : acento();
    }

    /** Texto sobre {@link #seleccionFondo()}. */
    public static Color seleccionTexto() {
        return modo == Ajustes.ModoTema.ALTO_CONTRASTE ? NEGRO : Color.WHITE;
    }

    /** Borde de los controles enfocados y de los botones en alto contraste. */
    public static Color foco() {
        return acentoTexto();
    }

    public static Color avisoFondo(boolean esError) {
        if (esError) {
            return elegir(new Color(255, 241, 241), new Color(70, 36, 40), NEGRO);
        }
        return elegir(new Color(238, 240, 251), new Color(44, 42, 78), NEGRO);
    }

    public static Color avisoBorde(boolean esError) {
        if (esError) {
            return elegir(new Color(242, 196, 196), new Color(140, 70, 78), new Color(255, 80, 80));
        }
        return elegir(new Color(201, 204, 242), new Color(90, 86, 160), AMARILLO_CONTRASTE);
    }

    /** Subrayado ondulado de la validación en vivo. */
    public static Color errorSubrayado() {
        return elegir(new Color(214, 40, 40), new Color(255, 110, 110), new Color(255, 80, 80));
    }

    /** Texto encima de un resaltado de la colorimetría (fondos pastel): siempre oscuro. */
    public static Color textoSobreResaltado() {
        return new Color(23, 45, 66);
    }

    // ------------------------------------------------------------------ cambio de tema en vivo (2.4.0)

    /** Papel de un color en un componente: decide a qué color del tema nuevo se traduce. */
    enum Rol {
        FONDO, FONDO_CAMPO, FONDO_BOTON, TEXTO, BORDE
    }

    /**
     * Los colores de un tema, tomados en un momento: al cambiar de tema se compara la foto de
     * antes con la de después para traducir cada color sin volver a crear la ventana. Como varios
     * colores pueden coincidir (en alto contraste casi todo es negro), se busca según el papel.
     */
    static final class Paleta {

        private final java.util.Map<String, Color> colores = new java.util.LinkedHashMap<>();

        private Paleta() {
            colores.put("tarjeta", tarjeta());
            colores.put("fondoPanel", fondoPanel());
            colores.put("campo", campo());
            colores.put("tinta", tinta());
            colores.put("textoSuave", textoSuave());
            colores.put("borde", borde());
            colores.put("acento", acento());
            colores.put("acentoTexto", acentoTexto());
            colores.put("fondoVentana", fondoVentana());
            colores.put("encabezadoTabla", encabezadoTabla());
            colores.put("hoverSecundario", hoverSecundario());
            colores.put("seleccionFondo", seleccionFondo());
            colores.put("avisoFondo", avisoFondo(false));
            colores.put("avisoFondoError", avisoFondo(true));
            colores.put("avisoBorde", avisoBorde(false));
            colores.put("avisoBordeError", avisoBorde(true));
        }

        /** Orden en que se prueban los colores según el papel (el primero que coincide gana). */
        private static final java.util.Map<Rol, String[]> ORDEN = java.util.Map.of(
                Rol.FONDO, new String[]{"tarjeta", "fondoPanel", "encabezadoTabla", "campo", "hoverSecundario",
                    "avisoFondo", "avisoFondoError", "acento", "fondoVentana", "seleccionFondo"},
                Rol.FONDO_CAMPO, new String[]{"campo", "tarjeta", "encabezadoTabla", "fondoPanel"},
                Rol.FONDO_BOTON, new String[]{"acento", "tarjeta", "hoverSecundario"},
                Rol.TEXTO, new String[]{"tinta", "textoSuave", "acentoTexto"},
                Rol.BORDE, new String[]{"borde", "avisoBorde", "avisoBordeError", "acentoTexto"});

        /** El color equivalente en {@code nueva}, o null si {@code c} no es un color del tema. */
        Color traducir(Color c, Rol rol, Paleta nueva) {
            String nombre = nombreDe(c, rol);
            return nombre == null ? null : nueva.color(nombre);
        }

        /** Qué color del tema es {@code c} según su papel ("tarjeta", "campo"...), o null. */
        String nombreDe(Color c, Rol rol) {
            if (c == null) {
                return null;
            }
            for (String nombre : ORDEN.get(rol)) {
                if (c.getRGB() == colores.get(nombre).getRGB()) {
                    return nombre;
                }
            }
            return null;
        }

        Color color(String nombre) {
            return colores.get(nombre);
        }
    }

    /** Foto de los colores del tema actual. */
    static Paleta paleta() {
        return new Paleta();
    }

    /** "#RRGGBB" para usar el color en HTML. */
    public static String hex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }
}
