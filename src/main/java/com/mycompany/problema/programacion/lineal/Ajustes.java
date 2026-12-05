package com.mycompany.problema.programacion.lineal;

import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

/**
 * Punto único de las preferencias que el usuario puede cambiar desde la
 * ventana de Ajustes (ver {@link VentanaAjustes}). Las claves que ya existían
 * antes de la 2.4.0 ("modoOscuro", "tamanoResumen", "iaUrl", "iaModelo")
 * conservan su nombre y su nodo, para que nadie pierda lo que tenía guardado.
 *
 * Toda preferencia nueva de Vertex va aquí y en la ayuda (?) de Ajustes
 * (VentanaAyudaAlgoritmo.TEORIA_AJUSTES).
 */
public final class Ajustes {

    /** Nodo de las preferencias generales (el mismo que ya usaban Tema y Recursos). */
    static Preferences nodo = Preferences.userNodeForPackage(Ajustes.class);
    /** Nodo de la IA: ClienteOllama siempre leyó sus claves del nodo de su propio paquete. */
    static Preferences nodoIA = Preferences.userNodeForPackage(
            com.mycompany.problema.programacion.lineal.ia.ClienteOllama.class);

    // claves existentes (no cambiar su nombre)
    static final String TEMA_OSCURO = "modoOscuro";
    static final String TAMANO_RESUMEN = "tamanoResumen";
    static final String IA_URL = "iaUrl";       // misma clave que ClienteOllama.PREF_URL
    static final String IA_MODELO = "iaModelo"; // misma clave que ClienteOllama.PREF_MODELO
    // claves nuevas (2.4.0)
    static final String ALTO_CONTRASTE = "altoContraste";
    static final String SEGUIR_CONTRASTE_WINDOWS = "seguirAltoContrasteWindows";
    static final String ESCALA_INTERFAZ = "escalaInterfaz";
    static final String VALIDACION_EN_VIVO = "validacionEnVivo";
    static final String AUTOCOMPLETAR_TAB = "autocompletarTab";
    static final String PALETA_DALTONISMO = "paletaDaltonismo";
    static final String SIMBOLOS_COLORIMETRIA = "simbolosColorimetria";
    static final String TOOLTIPS_LARGOS = "tooltipsLargos";
    static final String BUSCAR_ACTUALIZACIONES = "buscarActualizaciones";
    static final String IA_STREAMING = "iaStreaming";

    /** Escalas de la interfaz que se ofrecen, en porcentaje. */
    static final int[] ESCALAS = {100, 125, 150, 175};

    /** Tema de la interfaz. Alto contraste es un tema oscuro con colores al máximo contraste. */
    public enum ModoTema {
        CLARO("Claro"), OSCURO("Oscuro"), ALTO_CONTRASTE("Alto contraste");

        private final String nombre;

        ModoTema(String nombre) {
            this.nombre = nombre;
        }

        @Override
        public String toString() {
            return nombre;
        }
    }

    private Ajustes() {
    }

    // ---- Apariencia ----

    /** Tema guardado (sin tener en cuenta el alto contraste de Windows). */
    public static ModoTema modoTema() {
        if (nodo.getBoolean(ALTO_CONTRASTE, false)) {
            return ModoTema.ALTO_CONTRASTE;
        }
        return nodo.getBoolean(TEMA_OSCURO, false) ? ModoTema.OSCURO : ModoTema.CLARO;
    }

    public static void setModoTema(ModoTema modo) {
        nodo.putBoolean(ALTO_CONTRASTE, modo == ModoTema.ALTO_CONTRASTE);
        // alto contraste es oscuro: así una versión vieja de Vertex lo abriría en oscuro
        nodo.putBoolean(TEMA_OSCURO, modo != ModoTema.CLARO);
    }

    public static boolean seguirAltoContrasteWindows() {
        return nodo.getBoolean(SEGUIR_CONTRASTE_WINDOWS, true);
    }

    public static void setSeguirAltoContrasteWindows(boolean valor) {
        nodo.putBoolean(SEGUIR_CONTRASTE_WINDOWS, valor);
    }

    /** Tamaño de letra del resumen de cada paso (el zoom de Ctrl + rueda). */
    public static int tamanoResumen() {
        int guardado = nodo.getInt(TAMANO_RESUMEN, Recursos.TAMANO_RESUMEN_NORMAL);
        return Math.max(Recursos.TAMANO_RESUMEN_MIN, Math.min(Recursos.TAMANO_RESUMEN_MAX, guardado));
    }

    public static void setTamanoResumen(int tamano) {
        nodo.putInt(TAMANO_RESUMEN, Math.max(Recursos.TAMANO_RESUMEN_MIN, Math.min(Recursos.TAMANO_RESUMEN_MAX, tamano)));
    }

    /** Escala de toda la interfaz en porcentaje (100, 125, 150 o 175). Se aplica al abrir Vertex. */
    public static int escalaInterfaz() {
        int guardada = nodo.getInt(ESCALA_INTERFAZ, 100);
        for (int e : ESCALAS) {
            if (e == guardada) {
                return e;
            }
        }
        return 100;
    }

    public static void setEscalaInterfaz(int porcentaje) {
        nodo.putInt(ESCALA_INTERFAZ, porcentaje);
    }

    // ---- Accesibilidad ----

    public static boolean paletaDaltonismo() {
        return nodo.getBoolean(PALETA_DALTONISMO, false);
    }

    public static void setPaletaDaltonismo(boolean valor) {
        nodo.putBoolean(PALETA_DALTONISMO, valor);
    }

    public static boolean simbolosColorimetria() {
        return nodo.getBoolean(SIMBOLOS_COLORIMETRIA, false);
    }

    public static void setSimbolosColorimetria(boolean valor) {
        nodo.putBoolean(SIMBOLOS_COLORIMETRIA, valor);
    }

    public static boolean tooltipsLargos() {
        return nodo.getBoolean(TOOLTIPS_LARGOS, false);
    }

    public static void setTooltipsLargos(boolean valor) {
        nodo.putBoolean(TOOLTIPS_LARGOS, valor);
    }

    // ---- Editor ----

    public static boolean validacionEnVivo() {
        return nodo.getBoolean(VALIDACION_EN_VIVO, true);
    }

    public static void setValidacionEnVivo(boolean valor) {
        nodo.putBoolean(VALIDACION_EN_VIVO, valor);
    }

    public static boolean autocompletarTab() {
        return nodo.getBoolean(AUTOCOMPLETAR_TAB, true);
    }

    public static void setAutocompletarTab(boolean valor) {
        nodo.putBoolean(AUTOCOMPLETAR_TAB, valor);
    }

    // ---- IA ----

    public static String iaUrl() {
        return nodoIA.get(IA_URL, com.mycompany.problema.programacion.lineal.ia.ClienteOllama.URL_POR_DEFECTO);
    }

    public static void setIaUrl(String url) {
        String limpia = url == null ? "" : url.trim();
        if (limpia.isEmpty()) {
            nodoIA.remove(IA_URL);
        } else {
            nodoIA.put(IA_URL, limpia);
        }
    }

    public static String iaModelo() {
        return nodoIA.get(IA_MODELO, com.mycompany.problema.programacion.lineal.ia.ClienteOllama.MODELO_POR_DEFECTO);
    }

    public static void setIaModelo(String modelo) {
        String limpio = modelo == null ? "" : modelo.trim();
        if (limpio.isEmpty()) {
            nodoIA.remove(IA_MODELO);
        } else {
            nodoIA.put(IA_MODELO, limpio);
        }
    }

    public static boolean iaStreaming() {
        return nodo.getBoolean(IA_STREAMING, true);
    }

    public static void setIaStreaming(boolean valor) {
        nodo.putBoolean(IA_STREAMING, valor);
    }

    // ---- General ----

    public static boolean buscarActualizaciones() {
        return nodo.getBoolean(BUSCAR_ACTUALIZACIONES, true);
    }

    public static void setBuscarActualizaciones(boolean valor) {
        nodo.putBoolean(BUSCAR_ACTUALIZACIONES, valor);
    }

    /**
     * Vuelve todos los ajustes a sus valores por defecto. No toca el historial, la
     * posición de las ventanas ni el recordatorio de donación: no son ajustes.
     */
    public static void restablecer() {
        for (String clave : new String[]{TEMA_OSCURO, TAMANO_RESUMEN, ALTO_CONTRASTE, SEGUIR_CONTRASTE_WINDOWS,
            ESCALA_INTERFAZ, VALIDACION_EN_VIVO, AUTOCOMPLETAR_TAB, PALETA_DALTONISMO, SIMBOLOS_COLORIMETRIA,
            TOOLTIPS_LARGOS, BUSCAR_ACTUALIZACIONES, IA_STREAMING}) {
            nodo.remove(clave);
        }
        nodoIA.remove(IA_URL);
        nodoIA.remove(IA_MODELO);
        guardar();
    }

    /** Escribe los cambios al registro de inmediato (por si Vertex se cierra de golpe). */
    public static void guardar() {
        try {
            nodo.flush();
            nodoIA.flush();
        } catch (BackingStoreException ignorada) {
            // las preferencias se escriben solas al salir; no vale la pena interrumpir al usuario
        }
    }
}
