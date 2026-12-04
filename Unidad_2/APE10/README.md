# Análisis y generación computacional de distribuciones de probabilidad

Práctica 10 de **Simulación** (Universidad Nacional de Loja, FEIRNNR, Computación, 5.º ciclo). Unidad 2: generación de números pseudoaleatorios y de variables aleatorias.

Genera **10 000 muestras de nueve distribuciones** con semilla fija, calcula sus medidas estadísticas, las compara con los valores teóricos y las grafica:

```
Transformada inversa   X = F⁻¹(U)                          Uniforme, Exponencial, Triangular
Generación directa     convolución, Box-Muller, SciPy       Erlang, Normal, Johnson SU
Aceptación-rechazo     aceptar Y ~ g si U ≤ f(Y)/(M·g(Y))   Beta, Gamma, Poisson
```

---

## 1. Descripción

El proyecto sigue las actividades de la guía de la práctica:

| Paso | Qué hace el programa |
|:---:|---|
| 1 | Genera 10 000 muestras de cada distribución (90 000 en total) con la semilla 42, usando un generador `numpy.random.default_rng` propio para cada distribución. |
| 2 | Ejecuta el algoritmo de **aceptación-rechazo** para Beta, Gamma y Poisson. Registra candidatos, aceptados, rechazados, tasa experimental y eficiencia teórica 1/M, y lo compara con el **50 %** que indica la guía mediante un caso de control con M = 2. |
| 3 | Calcula la media x̄ = Σxᵢ/n, la varianza muestral s² (con n − 1) y la desviación estándar, y las compara con E[X] y Var(X) teóricas. |
| 4 | Juzga cada diferencia con el error estándar: si \|z\| ≤ 2, la diferencia se explica por el azar de una muestra finita. |
| 5 | Grafica cada distribución: histograma normalizado (o barras en Poisson), densidad o masa teórica y las líneas de la media experimental y la teórica. |
| 6 | Repite la generación con n = 100, 1 000, 10 000 y 100 000 para mostrar la **ley de los grandes números**. |

## 2. Tecnologías utilizadas

| Tecnología | Versión | Uso |
|---|---|---|
| Python | 3.10 o superior (probado con 3.13.5) | Lenguaje del proyecto |
| NumPy | 1.24 o superior (probado con 2.5.5) | Generador `default_rng`, transformaciones y cálculos vectorizados |
| SciPy | 1.10 o superior (probado con 1.18.1) | Densidades, funciones de masa, curtosis y distribución Johnson SU |
| Matplotlib | 3.6 o superior (probado con 3.11.2) | Histogramas y curvas teóricas |
| pytest | 7.0 o superior (probado con 9.2.0) | Pruebas automatizadas |

## 3. Instalación de dependencias y configuración del entorno

### Obtener el proyecto

```bash
git clone https://github.com/R0yalCode/ape-10-codigo.git
cd ape-10-codigo/Simulacion_DistribucionesDeProbabilidad
```

### Python

1. Verificar la versión (3.10 o superior):

   ```bash
   python3 --version
   ```

2. En Debian/Ubuntu, instalar el módulo de entornos virtuales y Tkinter (Tkinter permite que Matplotlib abra ventanas):

   ```bash
   sudo apt install python3-venv python3-tk
   ```

3. Crear el entorno virtual e instalar las dependencias:

   ```bash
   python3 -m venv .venv
   source .venv/bin/activate
   pip install -r requirements.txt
   ```

## 4. Ejecución

Desde la carpeta `Simulacion_DistribucionesDeProbabilidad`, con el entorno activado:

```bash
python3 main.py
```

| Opción del menú | Qué hace |
|:---:|---|
| 1 | Genera las nueve distribuciones con el n y la semilla actuales |
| 2 | Genera una sola distribución con el tamaño de muestra que se indique |
| 3 | Aceptación-rechazo de Beta, Gamma, Poisson, el caso de control del 50 % o todos; incluye la verificación numérica de f(x) ≤ M·g(x) |
| 4 | Medidas experimentales, o el experimento con 100, 1 000, 10 000 y 100 000 muestras |
| 5 | Comparación teórica vs experimental: error absoluto, error porcentual y z |
| 6 | Guarda los nueve gráficos en `outputs/graphs/` |
| 7 | Abre en una ventana el gráfico de una distribución (y lo guarda) |
| 8 | Simulación completa: muestras, aceptación-rechazo, estadísticas, comparación y gráficos |
| 9 | Cambia el tamaño de muestra o la semilla (descarta las muestras anteriores) |
| 10 | Salir |

Comportamiento del menú:

- **Entradas inválidas:** se rechazan y el menú vuelve a preguntar.
- **Submenús:** `0` vuelve al menú principal.
- **Reutilización de muestras:** las muestras válidas se reutilizan; las opciones 4, 5, 6 y 8 solo generan las que faltan.

### Pruebas

```bash
python3 -m pytest -v
```

Son **97 casos** en cinco archivos:

| Archivo | Casos | Qué comprueba |
|---|:---:|---|
| `test_distribuciones.py` | 31 | Fórmulas contra SciPy, valores teóricos de la práctica, tamaño, soporte, reproducibilidad, ajuste Kolmogorov-Smirnov y parámetros inválidos |
| `test_estadisticas.py` | 21 | Media, varianza (n − 1) y desviación calculadas a mano, errores estándar, error porcentual con valor teórico 0, comparación con semilla 42, convergencia y configuración |
| `test_aceptacion_rechazo.py` | 20 | M analítica, envolvente válida en todo el soporte, contadores y tasa ≈ 1/M, ajuste de las muestras aceptadas, caso de control con eficiencia del 50 % y detección de una M inválida |
| `test_graficos.py` | 20 | Los nueve PNG, histograma normalizado con curva teórica, barras discretas en Poisson, medias dentro del gráfico y ejecución sin entorno gráfico |
| `test_menu.py` | 5 | Recorrido de las diez opciones, entradas inválidas, opción 0, Ctrl+D y rutas relativas |

## 5. Estructura del proyecto

```
ape-10-codigo/
├── README.md
├── Informe/                                   Informe de la práctica
└── Simulacion_DistribucionesDeProbabilidad/
    ├── main.py                                Punto de entrada: crea y ejecuta el menú
    ├── requirements.txt                       numpy, scipy, matplotlib, pytest
    ├── config/
    │   └── settings.py                        Semilla, n, parámetros de las 9 distribuciones y caso de control
    ├── models/                                MODELO: lógica de la simulación
    │   ├── distributions.py                   Las 9 distribuciones: generación, media, varianza y densidad
    │   ├── acceptance_rejection.py            Algoritmo genérico de aceptación-rechazo y verificación de M
    │   └── statistics_model.py                x̄, s², s, errores absolutos, porcentuales y estándar
    ├── views/                                 VISTA: presentación
    │   ├── terminal_view.py                   Menú, lectura validada de números y tablas
    │   └── graph_view.py                      Gráficos con Matplotlib
    ├── controllers/                           CONTROLADOR
    │   ├── menu_controller.py                 Ejecuta cada opción del menú
    │   └── simulation_controller.py           Estado de la simulación: muestras, estadísticas y gráficos
    ├── tests/                                 Pruebas con pytest (97 casos)
    └── outputs/graphs/                        uniforme.png … normal.png
```

## 6. Información adicional

### Arquitectura MVC

- **Modelo:** genera las muestras, aplica aceptación-rechazo y calcula las estadísticas. No imprime ni dibuja nada.
- **Vista:** muestra el menú, las tablas y los gráficos. No hace cálculos de la simulación.
- **Controlador:** ejecuta cada opción del menú, pide los datos al modelo y se los pasa a la vista.

Cada archivo empieza con una cabecera que indica su descripción, entradas, salidas y relación con otros módulos.

### Distribuciones y parámetros

| Distribución | Parámetros | Método | E[X] | Var(X) |
|---|---|---|---|---|
| Uniforme | a = 2, b = 8 | Transformada inversa: X = a + (b − a)U | 5 | 3 |
| Beta | α = 2, β = 5 | Aceptación-rechazo, propuesta U(0, 1) | 2/7 | 10/392 |
| Erlang | k = 4, λ = 2 | Convolución: suma de k exponenciales | 2 | 1 |
| Triangular | a = 1, c = 4, b = 9 | Transformada inversa por tramos | 14/3 | 49/18 |
| Exponencial | λ = 0.5 | Transformada inversa: X = −ln(1 − U)/λ | 2 | 4 |
| Gamma | α = 3.5, θ = 1.2 | Aceptación-rechazo, propuesta Erlang(3; 1.4) | 4.2 | 5.04 |
| Poisson | λ = 4 | Aceptación-rechazo discreto, propuesta geométrica | 4 | 4 |
| Johnson SU | a = −0.5, b = 1.2, loc = 0, scale = 1 | `scipy.stats.johnsonsu` (Z = a + b·asinh(X) ~ N(0, 1)) | 0.606848 | 1.874416 |
| Normal | μ = 50, σ = 8 | Box-Muller: Z = √(−2 ln U₁)·cos(2πU₂) | 50 | 64 |

Por qué estos parámetros:

- **Beta:** α, β ≥ 1 hacen que la densidad sea acotada, requisito para usar una propuesta uniforme.
- **Gamma:** α = 3.5 es no entero a propósito, para diferenciarla de la Erlang, que solo admite k entero y se genera por convolución.
- **Erlang y Exponencial:** comparten la media 2, para comparar su variabilidad.
- **Johnson SU:** se eligió por su cola larga (curtosis en exceso ≈ 16.87), típica de tiempos de respuesta.

### Aceptación-rechazo

| Distribución | Propuesta g(x) | Por qué M es válida | M | 1/M |
|---|---|---|---|---|
| Beta(2, 5) | Uniforme(0, 1) | g = 1, así que M = máx f = f(moda 0.2) | 2.457600 | 40.69 % |
| Gamma(3.5; 1.2) | Erlang(3; 1.4) | f/g tiene un único máximo en x* = 4.2 | 1.084379 | 92.22 % |
| Poisson(4) | Geométrica(p = 0.2) | r(k + 1)/r(k) = 5/(k + 1): el máximo está en k = 5 | 2.384849 | 41.93 % |
| Control: Beta(2, 1) | Uniforme(0, 1) | f(x) = 2x, máx f = 2 | 2 | 50 % |

La guía pide comparar las tasas con una eficiencia teórica del **50 %**, que corresponde a M = 2. Por eso se agregó el caso de control Beta(2, 1): cada tasa se compara con su propio 1/M y con el 50 %.

### Etapas de la simulación

| Etapa | Cómo se cubre en el proyecto |
|---|---|
| 1. Definición del problema | Generar las nueve distribuciones y comprobar si las muestras reproducen E[X] y Var(X) |
| 2. Formulación conceptual | Variables de entrada (semilla, n, parámetros), métodos de generación y medidas de salida; diseño MVC |
| 3. Recolección y análisis de datos | Parámetros establecidos y justificados, valores teóricos contrastados con SciPy y M calculada analíticamente |
| 4. Construcción del modelo | `models/`, `views/` y `controllers/` en Python con NumPy, SciPy y Matplotlib |
| 5. Verificación y validación | 97 pruebas con pytest; criterio \|z\| ≤ 2, Kolmogorov-Smirnov y tasas frente a 1/M |
| 6. Experimentación y análisis | Escenario principal (n = 10 000), experimento con 4 tamaños de muestra y comparación con el 50 % |
| 7. Implementación y documentación | Menú de 10 opciones, código comentado, este README y el informe en `Informe/` |

### Resultados principales (semilla 42, n = 10 000)

| Distribución | Media teórica | Media experimental | Varianza teórica | Varianza experimental |
|---|---|---|---|---|
| Uniforme | 5.000000 | 4.982730 | 3.000000 | 2.990567 |
| Beta | 0.285714 | 0.286796 | 0.025510 | 0.025648 |
| Erlang | 2.000000 | 1.984044 | 1.000000 | 0.972340 |
| Triangular | 4.666667 | 4.696698 | 2.722222 | 2.744036 |
| Exponencial | 2.000000 | 2.019942 | 4.000000 | 4.083851 |
| Gamma | 4.200000 | 4.187326 | 5.040000 | 5.007373 |
| Poisson | 4.000000 | 4.004300 | 4.000000 | 3.891471 |
| Johnson SU | 0.606848 | 0.587500 | 1.874416 | 1.751298 |
| Normal | 50.000000 | 50.071436 | 64.000000 | 64.629838 |

| Aceptación-rechazo | Candidatos | Aceptados | Rechazados | Tasa experimental | Eficiencia 1/M | Diferencia con 50 % |
|---|---|---|---|---|---|---|
| Beta | 24 608 | 10 000 | 14 608 | 40.6372 % | 40.6901 % | −9.36 puntos |
| Gamma | 10 897 | 10 000 | 897 | 91.7684 % | 92.2187 % | +41.77 puntos |
| Poisson | 23 787 | 10 000 | 13 787 | 42.0398 % | 41.9314 % | −7.96 puntos |
| Control Beta(2, 1) | 19 892 | 10 000 | 9 892 | 50.2715 % | 50.0000 % | +0.27 puntos |

| n | Error % promedio de la media | Error % promedio de la varianza |
|---|---|---|
| 100 | 3.0746 | 12.9410 |
| 1 000 | 1.5701 | 5.1307 |
| 10 000 | 0.7670 | 1.9366 |
| 100 000 | 0.1153 | 0.4693 |

Lectura de los resultados:

- **Medias y varianzas:** las 18 medias y varianzas quedan a menos de 2 errores estándar de su valor teórico.
- **Johnson SU:** tiene las mayores diferencias (3.19 % en la media y 6.57 % en la varianza) por su cola pesada.
- **Aceptación-rechazo:** cada tasa experimental queda cerca de su 1/M; solo el caso con M = 2 queda cerca del 50 %.
- **Tamaño de muestra:** al pasar de n = 100 a n = 100 000 el error promedio de la media baja de 3.07 % a 0.12 %, como predice la ley de los grandes números.

### Notas de implementación

- **Reproducibilidad:** cada distribución usa `default_rng([semilla, índice])`. La misma semilla reproduce los mismos valores, y generar una sola distribución da el mismo resultado que generarlas todas.
- **Aceptación-rechazo por lotes:** los candidatos se procesan en lotes de NumPy, pero los contadores son los del algoritmo uno a uno: los candidatos sobrantes después de la n-ésima aceptación no se cuentan.
- **Triangular:** con a = 1, c = 4, b = 9 la fórmula (a² + b² + c² − ab − ac − bc)/18 da **49/18 ≈ 2.722222**, valor que también da `scipy.stats.triang`.
- **Johnson SU:** SciPy recibe los parámetros en el orden `johnsonsu(a, b, loc, scale)`. Es la familia no acotada, distinta de SB (acotada) y SL (lognormal).
- **VS Code instalado como Flatpak:** su terminal integrada usa el Python del sandbox (prompt `sh-5.3$`), sin las dependencias ni Tkinter. Antes de activar el entorno, ejecute `flatpak-spawn --host --env=TERM=xterm-256color bash` o use la terminal del sistema.

### Capturas

| Uniforme | Beta | Erlang |
|---|---|---|
| ![Uniforme](Simulacion_DistribucionesDeProbabilidad/outputs/graphs/uniforme.png) | ![Beta](Simulacion_DistribucionesDeProbabilidad/outputs/graphs/beta.png) | ![Erlang](Simulacion_DistribucionesDeProbabilidad/outputs/graphs/erlang.png) |

| Triangular | Exponencial | Gamma |
|---|---|---|
| ![Triangular](Simulacion_DistribucionesDeProbabilidad/outputs/graphs/triangular.png) | ![Exponencial](Simulacion_DistribucionesDeProbabilidad/outputs/graphs/exponencial.png) | ![Gamma](Simulacion_DistribucionesDeProbabilidad/outputs/graphs/gamma.png) |

| Poisson | Johnson SU | Normal |
|---|---|---|
| ![Poisson](Simulacion_DistribucionesDeProbabilidad/outputs/graphs/poisson.png) | ![Johnson SU](Simulacion_DistribucionesDeProbabilidad/outputs/graphs/johnson_su.png) | ![Normal](Simulacion_DistribucionesDeProbabilidad/outputs/graphs/normal.png) |

El análisis completo está en el informe de la práctica, en la carpeta `Informe/`.

### Autores

- Royel Ivan Jima Pardo
- Anthony José Yaguana Pérez
- Daniel Alejandro Saavedra Jaramillo
- Bryan Gustavo Troya Velez
- Mark Anthony Gonzalez Jaramillo
