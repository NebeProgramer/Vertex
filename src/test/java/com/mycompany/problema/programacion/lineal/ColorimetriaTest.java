package com.mycompany.problema.programacion.lineal;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Color;
import org.junit.jupiter.api.Test;

class ColorimetriaTest {

    @Test
    void losColoresNormalesCoincidenConLaTablaDelReadme() {
        assertEquals(new Color(255, 176, 120), Colorimetria.Significado.PIVOTE.color(false));
        assertEquals(new Color(255, 255, 170), Colorimetria.Significado.INFLUENCIA.color(false));
        assertEquals(new Color(200, 255, 200), Colorimetria.Significado.CAMBIO.color(false));
        assertEquals(new Color(40, 150, 70), Colorimetria.Significado.OPTIMO.color(false));
        assertEquals(new Color(200, 230, 110), Colorimetria.Significado.FACTIBLE.color(false));
        assertEquals(new Color(255, 190, 190), Colorimetria.Significado.NO_FACTIBLE.color(false));
    }
}
