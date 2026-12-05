# Vertex — Solucionador de Programación Lineal

Aplicación de escritorio en Java para modelar y resolver problemas de optimización lineal. Vertex permite escribir una función objetivo y sus restricciones, seleccionar un método de solución o dejar que la aplicación recomiende uno de acuerdo con la estructura del problema — y entender, paso a paso, por qué llegó a esa respuesta.

![Logo de Vertex](/src/main/resources/vertex-logo.png)

Un producto **[ND Studios](#nd-studios)**.

## Descarga

No hace falta compilar nada para usar Vertex: solo necesitas tener **Java 17 o superior** instalado (JRE es suficiente). Elige la forma que prefieras:

| | Instalador (recomendado) | Portátil |
| --- | --- | --- |
| Descarga | **[⬇ VertexSetup.msi](https://github.com/NebeProgramer/Vertex/releases/latest/download/VertexSetup.msi)** | **[⬇ Vertex.zip](https://github.com/NebeProgramer/Vertex/releases/latest/download/Vertex.zip)** |
| Cómo se usa | Ejecuta el `.msi`, elige dónde instalarlo y listo: queda con acceso directo en el menú de inicio. | Descomprime el `.zip` y ejecuta `Vertex.jar` (doble clic o `java -jar Vertex.jar`). |
| Ventaja | Se desinstala desde el Panel de Control como cualquier programa de Windows. | No requiere permisos de administrador ni instalación. |

También puedes buscar el instalador o el `.zip` de cualquier versión anterior en la sección [Releases](https://github.com/NebeProgramer/Vertex/releases) de este repositorio.

> ⚠️ **¿Windows muestra una pantalla azul que dice "Windows protegió su PC"?** Es el filtro SmartScreen de Microsoft Defender. Aparece porque Vertex todavía **no tiene firma digital** (un certificado de pago que identifica al editor) y es un programa con pocas descargas, no porque se haya encontrado un virus. Para abrirlo, haz clic en **Más información** y luego en **Ejecutar de todas formas**. Si prefieres no hacerlo, usa la versión **portátil** (`Vertex.zip`). Vertex es de código abierto: todo lo que hace está en este repositorio. Estamos trabajando para firmarlo en una próxima versión.

> 🆕 Vertex revisa automáticamente si hay una versión más nueva cada vez que abres la aplicación, y te avisa con un enlace de descarga si la hay.

## Novedades

La versión actual es la **2.4.0**. La **2.4** trae **Ajustes** (el engranaje ⚙ de la barra de título, por categorías y con su ayuda (?)) y **accesibilidad**: tema de **alto contraste**, **paleta para daltonismo** y **símbolos** en los tableros, escala de toda la interfaz, el selector P/D y Max/Min con teclado, **atajos** (Ctrl + Enter calcula, F1 abre la ayuda, ← / → recorren los pasos…), nombres para lectores de pantalla, **copiar un tablero** como texto y la gráfica descrita en palabras. Para escribir más rápido, **Tab autocompleta** las variables siguiendo el orden de Z y la **validación en vivo** subraya en rojo la línea con error. La IA ahora **nombra las variables y restricciones**, **explica** el paso que estás viendo, tiene un **modo tutor** que te guía sin darte el modelo y responde en **streaming**; el historial guarda el enunciado. **Personalizar** llega al **Húngaro** y a **Costos Duales** (nombres de filas y columnas), y el logo abre la ficha **Acerca de Vertex**.

La **2.3** trajo la **personalización de nombres** de variables y restricciones (se guardan en el historial y pasan al dual), **Costos Duales** y **Húngaro** paso a paso (Vogel, MODI con Δ y θ, y la cobertura de ceros), variables auxiliares más fáciles de leer (*Sobrante*, *Exceso*, *Artificial*) y el **Simplex Revisado en dos fases**, que ahora resuelve `>=`, `=` y lados derechos negativos. Sus arreglos (2.3.1 a 2.3.4) corrigieron Costos Duales con bases degeneradas y con ofertas o demandas en 0, mostraron la conversión θ − cᵢⱼ del Húngaro al maximizar, ajustaron todas las tablas para que los nombres largos no se corten, devolvieron los colores al Numérico, marcan en naranja el número que se resta en la reducción del Húngaro y agregaron el **zoom del resumen** (Ctrl + rueda).

La **2.2** trajo la **dualidad**: la Z tiene un superíndice **P / D** y un subíndice **Max / Min** que se cambian con un clic, y el problema escrito se convierte en su dual (con variables `y`) con su propia teoría en cada ayuda (?). Ver [Problema dual](#problema-dual). Además, el **Simplex Dual** se ofrece solo cuando cumple sus dos condiciones (∃ VR < 0 y tablero óptimo) y tiene análisis de sensibilidad, el Húngaro y Costos Duales aceptan costos decimales, y los resultados explican los casos especiales (no acotado, infactible, degenerado, óptimos múltiples).

El historial completo de cambios, versión por versión, está en las [Releases](https://github.com/NebeProgramer/Vertex/releases) del repositorio.

## Funcionalidades

- Optimización de problemas de **maximización** y **minimización**.
- **Problema dual:** un clic en el superíndice de Z (Z<sup>P</sup> ⇄ Z<sup>D</sup>) arma el dual del problema escrito y lo resuelve con cualquier método cuyas condiciones cumpla.
- **Texto libre con IA local (opcional):** escribe el enunciado en palabras y Vertex arma el modelo por ti, con nombres para las variables y restricciones. El enunciado se guarda con el cálculo en el historial.
- **Modo tutor (IA):** en Texto libre, *Aprender con tutor* te hace preguntas guía para que armes tú el modelo; *Revisar mi modelo* compara lo que escribiste en el Editor y te dice qué falta, sin darte la respuesta.
- **Explicar (IA):** en cada ventana de método, la IA explica en palabras el paso que estás viendo, y puedes seguir preguntando.
- Botón **Limpiar** en el Editor y en Texto libre.
- **Personalizar** nombres visibles de variables y restricciones en problemas de PL general, y de **filas y columnas** (orígenes y destinos, trabajadores y tareas) en **Húngaro** y **Costos Duales**. Son etiquetas de presentación: no cambian las ecuaciones; al pasar el mouse sobre un nombre personalizado se muestra su identificador técnico. Se guardan con el historial y se relacionan al generar el dual. La etiqueta de una restricción sigue su expresión al reordenar o cortar y pegar filas; expresiones idénticas comparten identidad y no se pueden nombrar por separado.
- Validación de la sintaxis de las expresiones y de las restricciones; con la **validación en vivo** (Ajustes › Editor), la línea con error se subraya en rojo mientras escribes, y al fallar Calcular el cursor va a esa línea.
- **Tab autocompleta** (Ajustes › Editor): después de un número escribe la variable que sigue (en las restricciones, la siguiente de Z que falta en esa línea), después de la x su número, y después de un término completo el signo +.
- Visualización de los tableros y pasos intermedios de cada algoritmo en un formato amigable, en el que se ve de dónde sale cada resultado (Cj, Cb, Xb, Sol, θ, Zj y Pj = Cj − Zj). Las columnas auxiliares se identifican como **Sobrante** (`<=`, holgura de disponibilidad), **Exceso** (`>=`, cantidad sobre el mínimo) o **Artificial**; pasa el mouse sobre ellas para consultar el nombre de la restricción asociada.
- Ayuda teórica por algoritmo: cada ventana de resultados tiene un botón **(?)** que explica cómo funciona el método (fundamento, pasos y un ejemplo resuelto), además de recordar el significado de los colores usados en esa ventana.
- Ayuda de formulación: el botón **(?)** de la barra de título de la ventana principal explica cómo plantear un problema (variables, función objetivo, restricciones y no negatividad), su modelo matemático y matricial, y cómo escribirlo en Vertex.
- Análisis de sensibilidad (Simplex, Simplex Revisado, Big M y Simplex Dual): precios sombra, holguras, costos reducidos y rangos de los coeficientes y de los lados derechos.
- **Ajustes** (el engranaje ⚙ de la barra de título, o Ctrl + ,): todo lo que se puede ajustar, por categorías (Apariencia, Accesibilidad, Editor, IA y General), con una ayuda (?) que explica cada ajuste y a quién va dirigido. Vertex recuerda tus elecciones.
- Temas **claro**, **oscuro** y de **alto contraste** (Ajustes › Apariencia); si Windows está en alto contraste, Vertex lo sigue.
- Accesibilidad:
    - **Ctrl + rueda del mouse** (o Ctrl + `+` / `−`, y Ctrl + 0 para volver) amplía o reduce la letra del resumen de cada paso, y la **escala de la interfaz** agranda toda la ventana.
    - **Paleta para daltonismo** y **símbolos** en las celdas resaltadas (● pivote, ▲ entra, ▼ sale, + / − en el circuito, ✓ óptimo, ✗ no factible), para no depender solo del color.
    - Todo se puede usar con el teclado, incluido el selector P/D y Max/Min, y tiene nombres para lectores de pantalla. **Atajos**: Ctrl + Enter calcula, Ctrl + L limpia, Ctrl + P personaliza, Alt + D y Alt + M cambian P/D y Max/Min, F1 abre la ayuda, y en las ventanas de métodos ← / → (o RePág / AvPág) recorren los pasos y Esc cierra. En MultiCálculos, ← / → cambia de método y Ctrl + ← / → cambia el paso interno. La lista completa está en Ajustes › General.
    - **Copiar tablero** (Ctrl + Shift + C) copia la tabla del paso como texto para Excel, Word o un lector de pantalla, y la gráfica del Método Gráfico se describe también en palabras.
    - Los tooltips pueden quedarse más tiempo, y Ctrl + F1 muestra el del control enfocado.
- Ficha **Acerca de Vertex**: un clic en el logo muestra la versión, la licencia y los enlaces del proyecto.
- Gráfica de las restricciones, región factible y solución óptima cuando el problema tiene dos variables, con todos los puntos de intersección factibles marcados y un cuadro flotante con sus valores al pasar el mouse sobre ellos.
- Formato visual de subíndices para variables como `x1`, `x2` o `x11`.
- Interfaz moderna con tema personalizado (FlatLaf), incluyendo un menú de historial deslizante.
- Menú de historial para guardar, editar y eliminar tus cálculos más recientes — se conserva entre instalaciones y actualizaciones.
- Multicálculo: ventana unificadora de todos los cálculos, para que puedas ver la solución de un problema de todas las maneras que elijas.
- Compatibilidad: evita la selección de métodos incompatibles con la estructura del problema actual.
    Ejemplo: si el problema no tiene exactamente dos variables, el método Gráfico queda deshabilitado automáticamente.
- Revisión automática de nuevas versiones al abrir la aplicación, con un enlace de descarga si hay una disponible (se puede apagar en Ajustes › General).
- Recordatorio de donación opcional: con el botón "Tal vez más tarde" se oculta por 15 días.

## Métodos implementados

| Método | Uso principal |
| --- | --- |
| Gráfico | Problemas con exactamente dos variables de decisión. |
| Simplex | Problemas lineales en forma estándar; es el método general. |
| Simplex Revisado | Cualquier problema de PL general: el tablero se arma con matrices (B⁻¹A, B⁻¹, B⁻¹R y Cbᵀ·B⁻¹) en vez de pivotearlo. Con `<=` y lados derechos ≥ 0 sigue los mismos tableros que el Simplex; con `>=`, `=` o lados derechos negativos usa dos fases (fase I con artificiales, fase II con el objetivo). |
| Big M | Restricciones `>=` o `=` que requieren variables artificiales. |
| Simplex Dual | Problemas cuyo tablero inicial ya es óptimo (Zmax: todos los Pj ≤ 0; Zmin: todos ≥ 0) pero no factible (∃ VR < 0: algún lado derecho negativo, o `>=` multiplicadas por −1). Típico: minimizar con costos positivos y restricciones `>=`. |
| Numérico | Enumeración de soluciones básicas o puntos extremos. |
| Húngaro | Problemas de asignación con matriz de costos cuadrada. |
| Costos Duales (MODI) | Problemas de transporte; usa Vogel para la solución inicial y MODI para optimizarla. |

La opción **“Decide por mí”** analiza la estructura de entrada y elige entre los métodos disponibles. Para transporte desbalanceado, el método de Costos Duales agrega una fila o columna ficticia de costo cero. En cualquiera de las 8 ventanas de resultados, el botón **(?)** de la barra de título explica el método correspondiente con el mismo nivel de detalle que una clase de investigación de operaciones.

## Colorimetría

A continuación se especifica una tabla con los colores usados y su significado en cada uno de los algoritmos

| Color | Muestra | Método / Uso Unificado | RGB | HEX |
| :--- | :---: | :--- | :--- | :--- |
| **Naranja** | `🟧` | **Pivote o elemento causante**. Celda pivote exacta (Simplex, Simplex Revisado, Big M y Simplex Dual), número que se resta (Húngaro: el mínimo de cada fila o columna en la reducción, θ en el ajuste y en la conversión a minimización) y celda que entra a la base (Costos Duales). | `255, 176, 120` | `#FFB078` |
| **Verde Bosque** | `🟩` | **Resultado o asignación óptima**. Punto óptimo (Gráfico), celda factible y óptima (Numérico) y asignación final (Húngaro). | `40, 150, 70` | `#289646` |
| **Verde Lima** | `🟢` | **Factible pero no óptimo**. Puntos intermedios (Gráfico) y celdas válidas que no alcanzan el óptimo (Numérico). | `200, 230, 110` | `#C8E66E` |
| **Verde Claro** | `💚` | **Cambio de estado o celda clave**. Celdas que cambiaron de valor respecto al tablero anterior (Simplex, Simplex Revisado, Big M, Simplex Dual), celdas que suman θ (Costos Duales) y ceros candidatos a asignación (Húngaro). | `200, 255, 200` | `#C8FFC8` |
| **Amarillo** | `🟨` | **Área de influencia del pivote**. Fila que sale y columna que entra (Simplex, Simplex Revisado, Big M y Simplex Dual) o cubierta por líneas de asignación (Húngaro). | `255, 255, 170` | `#FFFFAA` |
| **Rojo** | `🟥` | **Restricción o inviabilidad**. Celdas no factibles (Numérico) y celdas que restan θ (Costos Duales). | `255, 190, 190` | `#FFBEBE` |
| **Azul** | `🟦` | **Región factible**. Polígono de soluciones válidas en el método Gráfico (con opacidad). | `120, 180, 255` | `#78B4FF` |

En el **Simplex Revisado**, además, cada bloque del tablero lleva un tono suave según el producto de matrices del que sale, para saber de dónde viene cada número con solo mirarlo:

| Color | Muestra | Bloque / Fórmula | RGB | HEX |
| :--- | :---: | :--- | :--- | :--- |
| **Azul Suave** | `🟦` | **B⁻¹A**. Columnas de las variables x. | `214, 230, 250` | `#D6E6FA` |
| **Naranja Suave** | `🟧` | **B⁻¹**. Columnas de las holguras s. | `252, 233, 206` | `#FCE9CE` |
| **Amarillo Suave** | `🟨` | **B⁻¹R**. Columna Sol. | `250, 244, 196` | `#FAF4C4` |
| **Rojo Suave** | `🟥` | **Cbᵀ·B⁻¹A**. Fila Zj en las columnas de las x. | `244, 216, 210` | `#F4D8D2` |
| **Morado Suave** | `🟪` | **Cbᵀ·B⁻¹**. Fila Zj en las columnas de las s. | `220, 218, 244` | `#DCDAF4` |
| **Rosado** | `🩷` | **Cbᵀ·B⁻¹R**. Valor de Z (fila Zj, columna Sol). | `248, 214, 232` | `#F8D6E8` |
| **Beige** | `🟫` | **Pj = Cj − Zj**. Fila Pj. | `252, 241, 226` | `#FCF1E2` |

### Paleta para daltonismo

En **Ajustes › Accesibilidad** se puede cambiar la colorimetría por una paleta basada en la de Okabe-Ito, que se distingue con los tipos de daltonismo más comunes (por defecto viene la paleta normal). El **significado** de cada color no cambia; solo el tono:

| Color | Muestra | Reemplaza a / Uso | RGB | HEX |
| :--- | :---: | :--- | :--- | :--- |
| **Naranja** | `🟧` | **Naranja**. Pivote o elemento causante, celda que entra (Costos Duales). | `240, 182, 90` | `#F0B65A` |
| **Amarillo** | `🟨` | **Amarillo**. Fila que sale y columna que entra; celdas cubiertas por líneas (Húngaro). | `248, 238, 150` | `#F8EE96` |
| **Azul Cielo** | `🟦` | **Verde Claro**. Celdas que cambiaron, ceros candidatos (Húngaro) y celdas que suman θ (Costos Duales). | `170, 215, 245` | `#AAD7F5` |
| **Verde Azulado** | `🟩` | **Verde Lima**. Factible pero no óptimo (Gráfico y Numérico). | `160, 225, 205` | `#A0E1CD` |
| **Azul** | `🔵` | **Verde Bosque**. Resultado o asignación óptima. | `0, 114, 178` | `#0072B2` |
| **Morado** | `🟪` | **Rojo**. Celdas no factibles (Numérico) y celdas que restan θ (Costos Duales). | `232, 186, 214` | `#E8BAD6` |

### Símbolos en los tableros

Con **Símbolos en los tableros** (Ajustes › Accesibilidad, apagado por defecto), cada celda resaltada lleva además un símbolo, para no depender del color:

| Símbolo | Significado |
| :---: | :--- |
| ● | Pivote o elemento causante |
| ▲ / ▼ | Columna o celda que entra / fila que sale |
| * | Cambió respecto al tablero anterior |
| ○ | Cero candidato (Húngaro) o factible no óptimo |
| + / − | Suma θ / resta θ en el circuito (Costos Duales) |
| ✓ | Óptimo |
| ✗ | No factible (Numérico) |

Esta misma tabla, junto con el resto de la teoría de cada algoritmo, está disponible dentro de la aplicación desde el botón **(?)** de cada ventana de resultados. La ventana de sensibilidad tiene su propio **(?)** en la barra de título, con la explicación de cada columna.

## Requisitos

- JDK 17 o superior.
- Apache Maven 3.9 o superior para compilar desde la línea de comandos.
- NetBeans (opcional, recomendado para editar los formularios `.form`).
- WiX Toolset v3.14 (opcional, solo para generar el instalador `.msi` localmente — ver [Generar el instalador](#generar-el-instalador)).

Dependencias declaradas en el `pom.xml`:

- `org.netbeans.external:AbsoluteLayout:RELEASE220`
- `org.json:json:20240303` — persistencia del historial de cálculos.
- `com.formdev:flatlaf:3.7.2` — interfaz visual moderna.
- `org.junit.jupiter:junit-jupiter:5.10.2` (solo para tests).

La conexión con la IA usa el `HttpClient` incluido en Java 17, así que no agrega dependencias.

Estas se descargan automáticamente al compilar con Maven, siempre que tengas conexión a internet en ese momento (si ves un error de resolución de dependencias, revisa tu conexión antes que nada).

## Ejecutar el proyecto

### Con NetBeans

1. Abra la carpeta del proyecto como un proyecto Maven.
2. Ejecute el proyecto con **Run Project**.

### Con Maven

```bash
mvn clean package
java -jar target/Vertex.jar
```

El comando `mvn clean package` genera un único JAR ejecutable en `target/Vertex.jar`, con todas las dependencias incluidas, y además deja listo el archivo portátil de la release en `release/Vertex.zip` (con `Vertex.jar`, `LICENSE` y `NOTICE`). La clase de inicio es `com.mycompany.problema.programacion.lineal.ProblemaProgramacionLineal`.

> La carpeta `target/` no está incluida en este repositorio (se genera al compilar). Si solo quieres usar la aplicación sin compilarla, ve a la sección [Descarga](#descarga).

### Generar el instalador

El `.msi` de las releases se genera con [jpackage](https://openjdk.org/jeps/392), en un profile de Maven aparte para no exigirle WiX Toolset a quien solo quiere compilar el jar:

```bash
mvn clean package -P instalador
```

Requiere tener [WiX Toolset v3.14](https://wixtoolset.org/) instalado y en el `PATH` de Windows.

Al terminar, la carpeta `release/` tiene los dos archivos de la release con los nombres que enlaza la sección [Descarga](#descarga), listos para subir a GitHub:

```text
release/
├── VertexSetup.msi   (instalador)
└── Vertex.zip        (portátil: Vertex.jar + LICENSE + NOTICE)
```

`mvn clean` vacía también `release/`, y la carpeta no se sube al repositorio (está en `.gitignore`).

## Formato de entrada

### Problemas lineales generales

Use variables numeradas como `x1`, `x2`, `x3`, etc. Los espacios son opcionales.

```text
Tipo: Max
Función objetivo: 3x1 + 5x2

Restricciones:
2x1 + x2 <= 8
x1 + 2x2 <= 8
```

Los coeficientes pueden ser enteros, decimales, positivos o negativos. El coeficiente `1` puede omitirse: `x1` equivale a `1x1`. Se aceptan los operadores `<=`, `>=` y `=`.

Puedes usar tantas variables como necesites y llamarlas como quieras, siempre con `x` + número: `x1` a `x12`, `x10` y `x20`, `x5` y `x7`... Vertex las usa tal cual y muestra los resultados con esos nombres.

### Problema dual

La **Z** de la función objetivo tiene dos índices que se cambian con un clic: el subíndice (**Max** ⇄ **Min**) y el superíndice (**P** ⇄ **D**, primal o dual).

Al pasar de **P** a **D** con un problema escrito, Vertex arma su dual:

1. Normaliza: en un Max todas las restricciones deben ser `<=` y en un Min todas `>=`; la que no cumple se multiplica por −1. Cada `=` se rompe en una `<=` y una `>=`.
2. Cada restricción da una variable dual `y1, y2...` (su precio sombra) y cada variable `x` da una restricción del dual; la matriz se transpone y los lados derechos pasan a ser los coeficientes de Z.
3. Equivalencia: Z<sub>p</sub>Max → Z<sub>d</sub>Min y Z<sub>p</sub>Min → Z<sub>d</sub>Max.

```text
Primal (P):  Max  3x1 + 5x2          Dual (D):  Min  4y1 + 12y2 + 18y3
             x1 <= 4                            y1 + 3y3 >= 3
             2x2 <= 12                          2y2 + 2y3 >= 5
             3x1 + 2x2 <= 18
```

En modo **D** las variables se escriben con `y`. Al volver a **P**, si el dual salió de tu primal y no lo editaste, regresa tu primal tal cual; si lo editaste o lo escribiste directamente en D, se calcula el dual del dual. Húngaro y Costos Duales no se ofrecen en modo D: el dual de una asignación o un transporte ya no es otro problema de ese tipo.

### Problemas generales con doble índice

Si el problema tiene dos dimensiones naturales (producto *i* en planta *j*, crudo *i* en gasolina *j*...), también puedes escribirlo con variables `xij`: `x11`, `x12`, `x23`... Simplex, Big M, Simplex Dual, Gráfico y Numérico lo resuelven igual que con `x1, x2...`, y los resultados se muestran con tus nombres originales (`x23 = 10`). No hace falta usar todas las combinaciones: si no existe `x13`, simplemente no la escribas.

```text
Tipo: Max
Función objetivo: 7x11 + 6x12 + 9.4x22 + 4.8x23

Restricciones:
4x11 <= 2000
5x12 + 2x22 <= 10000
x11 + x12 + x22 <= 3000
```

El doble índice como fila y columna solo importa en Húngaro y Costos Duales (ver abajo). Para el resto de los métodos, `x23` es simplemente el nombre de una variable.

### Asignación y transporte

Los métodos Húngaro y Costos Duales usan variables de doble índice, por ejemplo `x11`, `x12`, `x21`. Estas representan la relación origen–destino (o trabajador–tarea): Vertex parte el número por la mitad (`x23` = origen 2, destino 3), así que todas deben tener la misma cantidad de dígitos y ningún índice puede ser 0 (`x10` no sirve aquí).

Ejemplo de asignación:

```text
Tipo: Min
Función objetivo: 7x11 + 9x12 + 3x13 + 6x21 + 4x22 + 8x23 + 5x31 + 2x32 + x33

Restricciones:
x11 + x12 + x13 = 1
x21 + x22 + x23 = 1
x31 + x32 + x33 = 1
x11 + x21 + x31 = 1
x12 + x22 + x32 = 1
x13 + x23 + x33 = 1
```

Para estos métodos, incluya todas las combinaciones de origen y destino en la función objetivo. El método Húngaro requiere una matriz cuadrada y restricciones de asignación balanceadas.

## Texto libre con IA (opcional)

En la pestaña **Texto libre (IA)** puedes pegar un enunciado como este:

> Una carpintería fabrica mesas y sillas. Cada mesa deja una ganancia de 3 dólares y cada silla de 5. Se pueden fabricar como mucho 4 mesas por día. Cada silla requiere 2 horas de pintura y hay 12 horas disponibles. Cada mesa usa 3 tablas y cada silla 2, y hay 18 tablas.

Al presionar **Analizar** (o `Ctrl+Enter`), Vertex vuelve al Editor con `Max Z = 3x1 + 5x2`, las tres restricciones y los algoritmos recomendados (Gráfico y Simplex) ya marcados. Luego tú revisas y presionas **Calcular** como siempre.

Cómo funciona:

- El análisis lo hace [Ollama](https://ollama.com/download), un motor de IA **gratuito que corre en tu equipo**: no necesita internet ni cuenta, y el enunciado no sale de tu computador.
- La primera vez, Vertex ofrece descargar el modelo `qwen2.5:3b` (≈2 GB). No requiere tarjeta gráfica; se recomiendan unos 4 GB de RAM libres. En CPU, cada análisis tarda entre unos segundos y medio minuto.
- La IA solo modela (variables, Z y restricciones). Los algoritmos recomendados los elige Vertex según la estructura del problema, con las mismas reglas que habilitan el selector.
- Vertex corrige solo los detalles de formato más comunes: pasa al lado izquierdo las variables que quedaron a la derecha (`x1 <= 2x3` → `x1-2x3<=0`) y simplifica montos con muchos ceros (`300000x1 + ... <= 12000000` → `3x1 + ... <= 120`). En ambos casos deja un aviso para que revises el sentido de la restricción. También avisa cuando un recurso compartido parece haberse partido en varias restricciones.
- Lo que propone la IA pasa por el mismo validador del Editor. Si no cumple el formato de Vertex, se le pide que se corrija. Si aun así queda algo mal, se carga igual y aparece un aviso con el error para que lo arregles a mano.
- Sin Ollama, Vertex funciona exactamente igual; la pestaña solo muestra cómo instalarlo.

Para usar otro modelo o servidor, cambia las preferencias `iaModelo` e `iaUrl` (nodo de Java Preferences `com/mycompany/problema/programacion/lineal/ia`).

## Límites y consideraciones

- El método gráfico trabaja únicamente con dos variables.
- El método numérico enumera combinaciones de variables básicas y limita el sistema estándar a 18 variables para evitar un crecimiento combinatorio excesivo.
- El método Simplex Dual admite restricciones `<=` y `>=` (las `>=` se multiplican por −1) y está pensado para minimizar con costos positivos; para restricciones `=`, use Big M. Es el método dual de Lemke (1954): pivotea el mismo problema, no arma su dual.
- Los archivos `SimplexExamples.txt` contienen casos de entrada de referencia.

## Estructura del proyecto

```text
src/
├── main/
│   ├── java/
│   │   ├── com/mycompany/problema/programacion/lineal/
│   │   │   ├── algoritmos/
│   │   │   │   ├── AnalisisSensibilidad.java
│   │   │   │   ├── Dualizador.java
│   │   │   │   ├── FormatoNumero.java
│   │   │   │   ├── Matrices.java
│   │   │   │   ├── Json_History.java
│   │   │   │   ├── MetodoPL.java
│   │   │   │   └── SimplexRevisado.java
│   │   │   │
│   │   │   ├── ia/
│   │   │   │   ├── AnalizadorProblema.java
│   │   │   │   ├── ClienteOllama.java
│   │   │   │   ├── MotorIA.java
│   │   │   │   └── ResultadoAnalisis.java
│   │   │   │
│   │   │   ├── modelo/
│   │   │   │   ├── ProblemaPL.java
│   │   │   │   ├── Restriccion.java
│   │   │   │   └── TipoRestriccion.java
│   │   │   │
│   │   │   ├── parser/
│   │   │   │   ├── MapeoVariables.java
│   │   │   │   ├── ParserLP.java
│   │   │   │   └── ParserTransporte.java
│   │   │   │
│   │   │   ├── AlgoritmoCostosDuales.java
│   │   │   ├── AlgoritmoDual.java
│   │   │   ├── AlgoritmoHungaro.java
│   │   │   ├── MetodoBigM.java
│   │   │   ├── MetodoGrafico.java
│   │   │   ├── MetodoNumerico.java
│   │   │   ├── MetodoSimplex.java
│   │   │   ├── MetodoSimplexRevisado.java
│   │   │   ├── TableroVista.java
│   │   │   ├── AjusteColumnas.java
│   │   │   ├── VentanaSensibilidad.java
│   │   │   ├── VentanaAyudaAlgoritmo.java
│   │   │   ├── GraficoPanel.java
│   │   │   ├── SubIndiceTextPane.java
│   │   │   ├── MultiCalculos.java
│   │   │   ├── SeleccionMultiAlgoritmo.java
│   │   │   ├── PrincipalPage.java
│   │   │   ├── SelectorTipoZ.java
│   │   │   ├── Dualidad.java
│   │   │   ├── PantallaTextoLibre.java
│   │   │   ├── ProblemaProgramacionLineal.java
│   │   │   ├── MenuHistorial.java
│   │   │   ├── VentanaPrefs.java
│   │   │   ├── VentanaDonacion.java
│   │   │   ├── ActualizacionChecker.java
│   │   │   ├── FondoMatematico.java
│   │   │   ├── FondoAzulPlano.java
│   │   │   ├── Tema.java
│   │   │   └── Recursos.java
│   │   │
│   │   └── SimplexExamples.txt
│   │
│   └── resources/
│       ├── ND-Studios-logos/   (logos de la marca, en PNG y SVG)
│       ├── ia/prompt-sistema.txt
│       ├── vertex-logo.png
│       ├── vertex-icon.png
│       ├── vertex-icon-256.png
│       └── vertex-icon.ico
└──
```

Las notas de cada versión, con el detalle de qué cambió y por qué, están en las [Releases](https://github.com/NebeProgramer/Vertex/releases) del repositorio.

## Estado del proyecto

Hay pruebas automatizadas (`src/test`, se ejecutan con `mvn test`) para la conversión de texto libre a modelo, la traducción de nombres de variables, el formato numérico, el Simplex Revisado y el análisis de sensibilidad (con valores de referencia de libro). Los demás algoritmos todavía no tienen tests propios. Si vas a reutilizar el código, verifica los resultados con casos de prueba conocidos.

## ND Studios

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="src/main/resources/ND-Studios-logos/png/nd-studios-dark.png">
  <img src="src/main/resources/ND-Studios-logos/png/nd-studios-light.png" alt="Logo de ND Studios" width="140">
</picture>

Vertex es un producto de **ND Studios**. Dentro de la aplicación, la firma *Un producto ND* aparece bajo el logo de Vertex, en la pantalla principal.

## Licencia

Vertex se distribuye bajo la licencia [Apache 2.0](LICENSE). Puedes usarlo, modificarlo y distribuirlo, conservando el aviso de autoría (© 2026 Anderson Ernesto Osorio Patiño, ver [`NOTICE`](NOTICE)) y el texto de la licencia.

## 💖 Ayúdame a avanzar

Vertex es un proyecto **totalmente gratuito** y cualquier apoyo me ayuda a seguir mejorándolo.

Si te ha resultado útil, puedes ayudarme de dos maneras:

* 💬 **Déjame un comentario** sobre Vertex a través de mi [portafolio personal](https://repositorio-aeop.onrender.com/).
* ☕ **Invítame a un café** mediante una donación para apoyar el desarrollo del proyecto.

Toda ayuda, comentario o sugerencia es bienvenida y me motiva a seguir trabajando en Vertex.

**¡Muchas gracias por el apoyo! 💖**
