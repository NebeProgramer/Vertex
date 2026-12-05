package com.mycompany.problema.programacion.lineal.algoritmos;

/**
 * Contrato común para las ventanas que resuelven un Problema de
 * Programación Lineal (Simplex, Big M, Gráfico, Húngaro, Costos Duales,
 * Simplex Dual, Numérico). Permite que quien las despacha (PrincipalPage)
 * las use de forma polimórfica: "resuelve esto y muéstrate", sin
 * importarle cuál algoritmo es realmente.
 *
 * Cada ventana sigue teniendo su propio método interno (históricamente
 * llamado {@code calculos}) con la lógica matemática real — resolver()
 * solo delega ahí, así que implementar esta interfaz no cambia ningún
 * cálculo existente.
 */
public interface MetodoPL {

    /**
     * Resuelve el problema.
     *
     * @param FO   función objetivo, ej: "3x1+5x2"
     * @param R    restricciones
     * @param tipo "Max" o "Min"
     */
    void resolver(String FO, String[] R, String tipo);

    /** Muestra la ventana con el resultado ya calculado. */
    void mostrar();

    /**
     * Nombres con que mostrar las variables cuando el problema se tradujo de
     * xij a x1..xn (ver MapeoVariables). Llamar antes de {@link #resolver}.
     * Por defecto no hace nada: Húngaro y Costos Duales ya trabajan con xij.
     */
    default void setNombresVariables(com.mycompany.problema.programacion.lineal.parser.MapeoVariables mapeo) {
    }

    /** Contexto de nombres personalizados para una única resolución de PL general. */
    default void setPresentacionProblema(
            com.mycompany.problema.programacion.lineal.PresentacionProblema presentacion) {
    }

    /**
     * Nombres de filas (orígenes / trabajadores) y columnas (destinos / tareas) de Personalizar
     * (2.4.0). Llamar antes de {@link #resolver}. Solo lo usan Húngaro y Costos Duales.
     */
    default void setEtiquetas(com.mycompany.problema.programacion.lineal.parser.EtiquetasProblema etiquetas) {
    }
}
