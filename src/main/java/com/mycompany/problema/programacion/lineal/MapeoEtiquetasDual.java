package com.mycompany.problema.programacion.lineal;

import com.mycompany.problema.programacion.lineal.algoritmos.Dualizador;
import com.mycompany.problema.programacion.lineal.parser.EtiquetasProblema;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Transfiere etiquetas de presentación usando las correspondencias del dualizador. */
final class MapeoEtiquetasDual {

    private MapeoEtiquetasDual() {
    }

    static EtiquetasProblema mapear(EtiquetasProblema origen, Dualizador.Resultado dual,
            String[] restriccionesOrigen, char letraEntrada, char letraSalida) {
        Map<String, String> variablesDual = new LinkedHashMap<>();
        int[] origenesRestriccion = dual.getRestriccionOrigenPorVariable();
        for (int i = 0; i < origenesRestriccion.length; i++) {
            int indiceOrigen = origenesRestriccion[i];
            String expresion = restriccionesOrigen[indiceOrigen];
            String nombre = origen.nombreRestriccion(expresion, "");
            if (!nombre.isEmpty()) {
                String identificador = Character.toLowerCase(letraSalida) + String.valueOf(i + 1);
                variablesDual.put(identificador, nombreDualDerivado(nombre, identificador));
            }
        }

        Map<String, String> restriccionesDual = new LinkedHashMap<>();
        Set<String> ambiguas = new HashSet<>();
        int[] origenesVariable = dual.getVariableOrigenPorRestriccion();
        String[] restriccionesGeneradas = dual.getR();
        for (int i = 0; i < origenesVariable.length; i++) {
            String identificador = Character.toString(Character.toLowerCase(letraEntrada)) + origenesVariable[i];
            if (!origen.tieneNombreVariable(identificador)) {
                continue;
            }
            String nombre = origen.nombreVariable(identificador, identificador);
            String clave = EtiquetasProblema.claveRestriccion(restriccionesGeneradas[i]);
            String anterior = restriccionesDual.putIfAbsent(restriccionesGeneradas[i], nombre);
            if (anterior != null && !anterior.equalsIgnoreCase(nombre)) {
                ambiguas.add(clave);
            }
        }
        restriccionesDual.entrySet().removeIf(
                entrada -> ambiguas.contains(EtiquetasProblema.claveRestriccion(entrada.getKey())));
        return EtiquetasProblema.crear(variablesDual, restriccionesDual);
    }

    private static String nombreDualDerivado(String nombre, String identificador) {
        String prefijo = "Precio sombra de ";
        String sufijo = " " + identificador;
        int limite = 64 - prefijo.length() - sufijo.length();
        String recortado = nombre.length() > limite
                ? nombre.substring(0, Math.max(limite, 1)).trim() : nombre;
        return prefijo + recortado + sufijo;
    }
}
