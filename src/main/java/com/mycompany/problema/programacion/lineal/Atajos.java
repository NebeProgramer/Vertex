package com.mycompany.problema.programacion.lineal;

/**
 * Lista única de los atajos de teclado de Vertex. La usan la pestaña General
 * de Ajustes y la ayuda (?) de Ajustes, para que la lista que ve el usuario
 * sea siempre la misma que está instalada. Si agregas un atajo, agrégalo aquí.
 */
final class Atajos {

    /** {dónde, teclas, qué hace} */
    static final String[][] LISTA = {
        {"Editor", "Ctrl + Enter", "Calcular"},
        {"Editor", "Ctrl + L", "Limpiar el Editor"},
        {"Editor", "Ctrl + P", "Personalizar nombres"},
        {"Editor", "Alt + D", "Pasar al problema dual / volver al primal (P ↔ D)"},
        {"Editor", "Alt + M", "Cambiar entre Max y Min"},
        {"Editor", "Tab", "Autocompletar la variable o el signo + (si está activo en Ajustes)"},
        {"Editor", "Ctrl + Tab / Shift + Tab", "Pasar al siguiente / anterior control"},
        {"Ventana principal", "Ctrl + ,", "Abrir Ajustes"},
        {"Ventana principal", "Ctrl + H", "Abrir o cerrar el historial"},
        {"Ventana principal", "F1", "Ayuda (?) de la ventana"},
        {"Texto libre", "Ctrl + Enter", "Analizar el enunciado con la IA"},
        {"Ventanas de métodos", "← / →  o  RePág / AvPág", "Paso anterior / siguiente"},
        {"Ventanas de métodos", "Inicio / Fin", "Primer / último paso"},
        {"Ventanas de métodos", "Ctrl + Shift + C", "Copiar el tablero como texto"},
        {"Ventanas de métodos", "F1", "Ayuda (?) del método"},
        {"Ventanas de métodos", "Esc", "Cerrar la ventana"},
        {"MultiCálculos", "← / →", "Método anterior / siguiente"},
        {"MultiCálculos", "Ctrl + ← / →", "Paso anterior / siguiente del método actual (si tiene varios)"},
        {"Resumen de cada paso", "Ctrl + rueda  o  Ctrl + + / −", "Agrandar o achicar la letra (Ctrl + 0 la devuelve)"},
        {"Cualquier control", "Ctrl + F1", "Mostrar el tooltip del control enfocado"},};

    private Atajos() {
    }

    /** La lista como tabla HTML, con el estilo de las ayudas (?). */
    static String tablaHtml(String atributosTabla) {
        StringBuilder sb = new StringBuilder("<table ").append(atributosTabla).append(">")
                .append("<tr><th>Dónde</th><th>Teclas</th><th>Qué hace</th></tr>");
        for (String[] a : LISTA) {
            sb.append("<tr><td>").append(a[0]).append("</td><td><b>").append(a[1].replace("<", "&lt;"))
                    .append("</b></td><td>").append(a[2]).append("</td></tr>");
        }
        return sb.append("</table>").toString();
    }
}
