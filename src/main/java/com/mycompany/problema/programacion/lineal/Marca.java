package com.mycompany.problema.programacion.lineal;

import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Edición institucional de Vertex (2.4.0): logo, colores de la interfaz y
 * nombre de una universidad u organización, sin tocar el código.
 *
 * Si el classpath trae {@code /marca/marca.properties}, Tema y Recursos lo
 * usan; si no, es el Vertex de siempre. Maven lo agrega solo al compilar una
 * edición: {@code mvn clean package -P instalador,edicion -Dmarca=poli} toma
 * la carpeta {@code marcas/poli/} (fuera del repositorio, ver .gitignore).
 * Así, una institución nueva es una carpeta nueva y un comando.
 *
 * La colorimetría de los tableros NO cambia con la marca: el significado de
 * cada color es el mismo en todas las ediciones. La firma "Un producto ND
 * Studios" también se mantiene.
 *
 * Claves de marca.properties (todas opcionales; colores en #RRGGBB):
 * <pre>
 * nombre=Vertex Poli                 nombre de la edición (barra de título)
 * institucion=Politécnico Colombiano Jaime Isaza Cadavid
 * logo=logo.png                      logo horizontal (va sobre fondo blanco)
 * icono=icono.png                    ícono cuadrado (256 x 256)
 * acento=#007A3D                     botones principales (texto blanco encima)
 * acentoTexto.claro=#007A3D          texto de acento en tema claro
 * acentoTexto.oscuro=#5FD38D         texto de acento en tema oscuro
 * fondoVentana.claro=#007A3D         fondo de la ventana principal
 * fondoVentana.oscuro=#0B2A1A
 * encabezado.claro=#EEF6F1           encabezados de tablas
 * encabezado.oscuro=#2A3A31
 * actualizaciones=false              true: busca en actualizaciones.api (no en las Releases públicas)
 * actualizaciones.api=https://api.github.com/repos/USUARIO/REPO/releases/latest
 * actualizaciones.descarga=https://...  página de descarga de la edición
 * </pre>
 */
public final class Marca {

    private static final String RECURSO = "/marca/marca.properties";
    private static Properties propiedades = cargar(RECURSO);

    private Marca() {
    }

    static Properties cargar(String recurso) {
        try (InputStream in = Marca.class.getResourceAsStream(recurso)) {
            if (in == null) {
                return null;
            }
            Properties p = new Properties();
            p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return p;
        } catch (IOException | IllegalArgumentException ex) {
            return null; // marca ilegible: Vertex normal
        }
    }

    /** Solo para pruebas: usa otra marca (null = sin marca). */
    static void usar(Properties p) {
        propiedades = p;
    }

    /** true si este Vertex es una edición institucional. */
    public static boolean hay() {
        return propiedades != null;
    }

    public static String nombre() {
        return texto("nombre", "Vertex");
    }

    public static String institucion() {
        return texto("institucion", null);
    }

    static String texto(String clave, String predeterminado) {
        if (propiedades == null) {
            return predeterminado;
        }
        String v = propiedades.getProperty(clave);
        return v == null || v.isBlank() ? predeterminado : v.trim();
    }

    /** Color de la marca, o {@code predeterminado} si no hay marca, falta la clave o no es un #RRGGBB válido. */
    static Color color(String clave, Color predeterminado) {
        String v = texto(clave, null);
        if (v == null) {
            return predeterminado;
        }
        try {
            return Color.decode(v.startsWith("#") ? v : "#" + v);
        } catch (NumberFormatException ex) {
            return predeterminado;
        }
    }

    /** Color según el tema: clave.claro o clave.oscuro (en alto contraste no se usa la marca). */
    static Color colorTema(String clave, Color claro, Color oscuro) {
        return Tema.esOscuro() ? color(clave + ".oscuro", oscuro) : color(clave + ".claro", claro);
    }

    /** URL de un archivo de la marca (logo, ícono), o null. */
    static java.net.URL recurso(String clave) {
        String archivo = texto(clave, null);
        return archivo == null ? null : Marca.class.getResource("/marca/" + archivo);
    }

    /** Si la edición busca actualizaciones. Sin marca, siempre (lo decide el usuario en Ajustes). */
    public static boolean buscaActualizaciones() {
        return !hay() || Boolean.parseBoolean(texto("actualizaciones", "false"));
    }

    static String apiActualizaciones(String predeterminada) {
        return hay() ? texto("actualizaciones.api", null) : predeterminada;
    }

    static String descargaActualizaciones(String predeterminada) {
        return hay() ? texto("actualizaciones.descarga", predeterminada) : predeterminada;
    }
}
