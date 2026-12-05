package com.mycompany.problema.programacion.lineal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.prefs.Preferences;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Los ajustes se prueban en un nodo propio: nunca tocan las preferencias reales del usuario. */
class AjustesTest {

    private Preferences nodoReal;
    private Preferences nodoIAReal;
    private Preferences prueba;
    private Preferences pruebaIA;

    @BeforeEach
    void usarNodoDePrueba() {
        nodoReal = Ajustes.nodo;
        nodoIAReal = Ajustes.nodoIA;
        prueba = Preferences.userRoot().node("vertex-pruebas/ajustes");
        pruebaIA = Preferences.userRoot().node("vertex-pruebas/ajustes-ia");
        Ajustes.nodo = prueba;
        Ajustes.nodoIA = pruebaIA;
    }

    @AfterEach
    void restaurar() throws Exception {
        Ajustes.nodo = nodoReal;
        Ajustes.nodoIA = nodoIAReal;
        Preferences.userRoot().node("vertex-pruebas").removeNode();
    }

    @Test
    void valoresPorDefecto() {
        assertEquals(Ajustes.ModoTema.CLARO, Ajustes.modoTema());
        assertTrue(Ajustes.validacionEnVivo());
        assertTrue(Ajustes.autocompletarTab());
        assertTrue(Ajustes.buscarActualizaciones());
        assertTrue(Ajustes.iaStreaming());
        assertFalse(Ajustes.paletaDaltonismo());
        assertFalse(Ajustes.simbolosColorimetria());
        assertEquals(100, Ajustes.escalaInterfaz());
        assertEquals(Recursos.TAMANO_RESUMEN_NORMAL, Ajustes.tamanoResumen());
        assertEquals("http://localhost:11434", Ajustes.iaUrl());
    }

    @Test
    void elTemaSeGuardaEnLaClaveDeSiempre() {
        prueba.putBoolean("modoOscuro", true); // como lo dejaba la 2.3
        assertEquals(Ajustes.ModoTema.OSCURO, Ajustes.modoTema());

        Ajustes.setModoTema(Ajustes.ModoTema.ALTO_CONTRASTE);
        assertEquals(Ajustes.ModoTema.ALTO_CONTRASTE, Ajustes.modoTema());
        assertTrue(prueba.getBoolean("modoOscuro", false), "una versión vieja lo abriría en oscuro");

        Ajustes.setModoTema(Ajustes.ModoTema.CLARO);
        assertEquals(Ajustes.ModoTema.CLARO, Ajustes.modoTema());
    }

    @Test
    void valoresFueraDeRangoSeCorrigen() {
        prueba.putInt("escalaInterfaz", 130);
        assertEquals(100, Ajustes.escalaInterfaz());
        Ajustes.setTamanoResumen(99);
        assertEquals(Recursos.TAMANO_RESUMEN_MAX, Ajustes.tamanoResumen());
    }

    @Test
    void restablecerVuelveALoDeFabricaSinTocarOtrasClaves() {
        prueba.put("ventanaX", "120"); // posición de ventana: no es un ajuste
        Ajustes.setValidacionEnVivo(false);
        Ajustes.setIaModelo("qwen2.5:7b");
        Ajustes.setModoTema(Ajustes.ModoTema.OSCURO);

        Ajustes.restablecer();

        assertTrue(Ajustes.validacionEnVivo());
        assertEquals("qwen2.5:3b", Ajustes.iaModelo());
        assertEquals(Ajustes.ModoTema.CLARO, Ajustes.modoTema());
        assertEquals("120", prueba.get("ventanaX", null));
    }
}
