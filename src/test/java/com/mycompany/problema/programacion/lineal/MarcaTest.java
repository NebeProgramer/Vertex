package com.mycompany.problema.programacion.lineal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.util.Properties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Ediciones institucionales: con y sin marca.properties. */
class MarcaTest {

    @AfterEach
    void sinMarca() {
        Marca.usar(null);
    }

    @Test
    void sinMarcaEsElVertexDeSiempre() {
        Marca.usar(null);
        assertFalse(Marca.hay());
        assertEquals("Vertex", Marca.nombre());
        assertEquals(new Color(68, 56, 208), Marca.color("acento", new Color(68, 56, 208)));
        assertTrue(Marca.buscaActualizaciones(), "sin marca, lo decide el usuario en Ajustes");
        assertEquals("api", Marca.apiActualizaciones("api"));
    }

    @Test
    void conMarcaUsaSusColoresYNoBuscaLasReleasesPublicas() {
        Properties p = new Properties();
        p.setProperty("nombre", "Vertex Prueba");
        p.setProperty("acento", "#007A3D");
        p.setProperty("acentoTexto.claro", "007A3D");
        p.setProperty("fondoVentana.oscuro", "no-es-un-color");
        Marca.usar(p);
        assertTrue(Marca.hay());
        assertEquals("Vertex Prueba", Marca.nombre());
        assertEquals(new Color(0, 0x7A, 0x3D), Marca.color("acento", Color.BLACK));
        assertEquals(new Color(0, 0x7A, 0x3D), Marca.color("acentoTexto.claro", Color.BLACK));
        assertEquals(Color.BLACK, Marca.color("fondoVentana.oscuro", Color.BLACK), "un color mal escrito no rompe nada");
        assertFalse(Marca.buscaActualizaciones(), "una edición no ofrece el instalador público");
        assertNull(Marca.apiActualizaciones("api-publica"));
        assertNull(Marca.recurso("logo"), "sin archivo de logo, se usa el de Vertex");
    }

    @Test
    void unaEdicionPuedeTenerSusPropiasActualizaciones() {
        Properties p = new Properties();
        p.setProperty("actualizaciones", "true");
        p.setProperty("actualizaciones.api", "https://api.github.com/repos/x/y/releases/latest");
        Marca.usar(p);
        assertTrue(Marca.buscaActualizaciones());
        assertEquals("https://api.github.com/repos/x/y/releases/latest", Marca.apiActualizaciones("publica"));
    }
}
