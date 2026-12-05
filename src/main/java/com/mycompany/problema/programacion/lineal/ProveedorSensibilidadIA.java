package com.mycompany.problema.programacion.lineal;

import com.mycompany.problema.programacion.lineal.algoritmos.AnalisisSensibilidad;

interface ProveedorSensibilidadIA {

    AnalisisSensibilidad analisisSensibilidad();

    String[] nombresVariablesSensibilidadIA();

    String[] nombresRestriccionesSensibilidadIA();

    default String contextoSensibilidadIA() {
        AnalisisSensibilidad analisis = analisisSensibilidad();
        if (analisis == null) {
            return "El análisis de sensibilidad no está disponible para esta solución. No inventes sus valores.";
        }
        return VentanaSensibilidad.contextoParaIA(analisis,
                nombresVariablesSensibilidadIA(), nombresRestriccionesSensibilidadIA());
    }
}
