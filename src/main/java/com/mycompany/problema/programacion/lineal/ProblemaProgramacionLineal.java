/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.problema.programacion.lineal;

/**
 *
 * @author PC-ANDERSON
 */
public class ProblemaProgramacionLineal {

    public static void main(String[] args) {
        // La escala de la interfaz (Ajustes › Apariencia) tiene que fijarse antes de que AWT
        // arranque: después Java ya no la vuelve a leer.
        aplicarEscalaInterfaz();
        // FlatLaf debe activarse ANTES de crear cualquier componente Swing,
        // por eso va de primero en main().
        // tema claro, oscuro o alto contraste, según lo que el usuario dejó la última vez
        Tema.aplicarLookAndFeel();
        // Decoraciones de ventana propias de FlatLaf: permite embeber una
        // JMenuBar en la barra de título (ahí van los "(?)" de ayuda de
        // cada ventana de resultados). Ya viene activado por defecto en
        // Windows 10/11; en Linux hay que pedirlo explícitamente.
        javax.swing.JFrame.setDefaultLookAndFeelDecorated(true);
        javax.swing.JDialog.setDefaultLookAndFeelDecorated(true);

        PrincipalPage pp = new PrincipalPage();
        pp.setVisible(true);

        if (VentanaDonacion.debeMostrarse()) {
            new VentanaDonacion(pp).setVisible(true);
        }

        if (Ajustes.buscarActualizaciones() && Marca.buscaActualizaciones()) {
            ActualizacionChecker.verificar(pp);
        }
    }

    /**
     * Escala toda la interfaz (letras fijas en el código incluidas) con
     * sun.java2d.uiScale. Ese valor reemplaza la escala de Windows en vez de
     * sumarse, así que se multiplica por la escala que Windows ya aplica
     * (leída del registro, porque preguntársela a AWT lo arrancaría antes de
     * tiempo). Al 100 % no se toca nada: Java usa la escala de Windows como siempre.
     */
    static void aplicarEscalaInterfaz() {
        int porcentaje = Ajustes.escalaInterfaz();
        if (porcentaje == 100 || System.getProperty("sun.java2d.uiScale") != null) {
            return;
        }
        double escala = escalaDeWindows() * porcentaje / 100.0;
        System.setProperty("sun.java2d.uiScale.enabled", "true");
        System.setProperty("sun.java2d.uiScale", String.valueOf(escala));
    }

    /** Escala de Windows (1.0 = 100 %), leída de AppliedDPI del registro; 1.0 si no se puede leer. */
    private static double escalaDeWindows() {
        if (!System.getProperty("os.name", "").toLowerCase().contains("win")) {
            return 1.0;
        }
        try {
            Process p = new ProcessBuilder("reg", "query", "HKCU\\Control Panel\\Desktop\\WindowMetrics",
                    "/v", "AppliedDPI").redirectErrorStream(true).start();
            String salida = new String(p.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            p.waitFor(3, java.util.concurrent.TimeUnit.SECONDS);
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("0x([0-9a-fA-F]+)").matcher(salida);
            if (m.find()) {
                int dpi = Integer.parseInt(m.group(1), 16);
                if (dpi >= 96 && dpi <= 480) {
                    return dpi / 96.0;
                }
            }
        } catch (java.io.IOException | NumberFormatException ex) {
            // sin registro: se usa 100 %
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
        return 1.0;
    }
}
