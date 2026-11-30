# Validación estadística de números pseudoaleatorios: Chi-cuadrado y Kolmogorov-Smirnov

Práctica 06 de Simulación (Unidad 2). Se generan secuencias de números pseudoaleatorios con un
**Generador Congruencial Lineal (LCG)** propio y se evalúa si siguen una distribución uniforme en [0, 1)
con dos pruebas de bondad de ajuste: **Chi-cuadrado** y **Kolmogorov-Smirnov (KS)**.

```
LCG:                 X(n+1) = (a · X(n) + c) mod m          U(n) = X(n) / m

Hipótesis:           H0: X ~ U(0,1)      H1: X no ~ U(0,1)      α = 0.05

Chi-cuadrado:        χ² = Σ (Oi − Ei)² / Ei        k = 10 intervalos, gl = 9, χ² crítico = 16.92
Kolmogorov-Smirnov:  D  = máx(D⁺, D⁻)              F(x) = x, D crítico ≈ 1.36 / √N
Decisión:            p ≥ 0.05 → no se rechaza H0;  p < 0.05 → se rechaza H0
```

Se comparan **cuatro configuraciones del LCG** (dos adecuadas y dos con defectos conocidos) con
N = 1 000, 10 000, 100 000 y 1 000 000 números. La práctica está implementada en **Python y en Java**,
con patrón MVC y los mismos algoritmos: con los mismos parámetros ambos programas producen la misma
secuencia y los mismos estadísticos; lo que cambia es el **tiempo de ejecución**, que se compara.

| Clave | Configuración | a | c | m | X0 | Por qué se incluye |
|---|---|---|---|---|---|---|
| `nr` | LCG mixto (Numerical Recipes) | 1664525 | 1013904223 | 2³² | 12345 | Período completo (cumple Hull-Dobell). |
| `minstd` | LCG multiplicativo (MINSTD, Park-Miller) | 16807 | 0 | 2³¹ − 1 | 12345 | Generador multiplicativo clásico con m primo. |
| `periodo_corto` | LCG período corto | 3 | 0 | 31 | 7 | Solo 30 valores distintos. |
| `deficiente` | LCG deficiente | 7 | 1 | 128 | 57 | No cumple Hull-Dobell (a − 1 = 6 no es múltiplo de 4): período 32. |

En las dos configuraciones pequeñas la semilla es 12345 mod m.

---

## Tecnologías utilizadas

| Tecnología | Versión | Uso |
|---|---|---|
| Python | 3.10 o superior (probado con 3.13 y 3.14) | Primera implementación |
| Matplotlib (instala NumPy) | 3.6 o superior | Gráficas de la versión Python |
| unittest | Biblioteca estándar de Python | Pruebas de la versión Python |
| SciPy (opcional) | 1.10 o superior | Solo en las pruebas, como referencia independiente |
| Java (JDK) | 17 o superior (probado con OpenJDK 21.0.13) | Segunda implementación (usa `record`) |
| Java2D + ImageIO | Incluidos en el JDK | Gráficas PNG de la versión Java |
| Visual Studio Code | — | Entorno de desarrollo |

Los valores p (distribución Chi-cuadrado y distribución de Kolmogorov) se calculan con funciones propias
(Gamma incompleta y serie de Kolmogorov), las mismas en ambos lenguajes. Así los resultados de Python y
Java son idénticos y no se depende de librerías estadísticas externas.

## Instalación de dependencias y configuración del entorno

### Obtener el proyecto

```bash
git clone https://github.com/Anthony-YP/Simulacion.git
```

```bash
cd Simulacion/Unidad_2/APE6
```

### Python

1. Verificar la versión (3.10 o superior):

   ```bash
   python3 --version
   ```

2. Instalar las dependencias. Elija una opción:

   - **Entorno virtual con pip:**

     ```bash
     cd Simulacion_Chi-Cuadrado_Kolmogorov-Smirnov/Python
     python3 -m venv .venv
     source .venv/bin/activate
     pip install -r requirements.txt
     ```

   - **Debian / Ubuntu (paquetes del sistema):**

     ```bash
     sudo apt install python3-matplotlib python3-scipy
     ```

### Java

1. Instalar un JDK 17 o superior (hace falta `javac`, no solo `java`):

   ```bash
   sudo apt install default-jdk
   ```

2. Verificar la instalación:

   ```bash
   javac -version
   ```

No hay que configurar nada más: el proyecto Java se compila directamente con `javac`.

## Ejecución

Cada programa compara sus resultados con los del otro lenguaje si ya existen. Orden recomendado:
**Java → Python** (Python arma la tabla comparativa y la gráfica de tiempos). Si después se vuelve a
ejecutar Java, también muestra la comparación desde su lado.

> **Importante:** Java debe ejecutarse **desde la carpeta `Java`**, porque usa rutas relativas a la
> carpeta actual (`Resultados/` y `../Python/Resultados/`). Si se ejecuta desde otra carpeta, los
> resultados se guardan en otro lugar y la comparación con Python no los encuentra. Python puede
> ejecutarse desde cualquier carpeta.

### Versión Java (desde la carpeta `Java`)

```bash
cd Simulacion_Chi-Cuadrado_Kolmogorov-Smirnov/Java
```

```bash
javac -encoding UTF-8 -d out Main.java $(find LCG -name "*.java")
```

```bash
java -cp out Main
```

### Versión Python (desde la carpeta `Python`)

```bash
cd Simulacion_Chi-Cuadrado_Kolmogorov-Smirnov/Python
```

```bash
python3 main.py
```

### Opciones (iguales en ambos lenguajes)

| Opción | Efecto | Ejemplo |
|---|---|---|
| `--tamanios N1 N2 ...` | Valores de N a evaluar (por defecto 1000 10000 100000 1000000) | `python3 main.py --tamanios 1000 10000` |
| `--alfa A` | Nivel de significancia (por defecto 0.05) | `java -cp out Main --alfa 0.01` |
| `--intervalos K` | Intervalos de Chi-cuadrado (por defecto 10) | `python3 main.py --intervalos 20` |
| `--sin-graficos` | Solo tablas y CSV (más rápido) | `java -cp out Main --sin-graficos` |

Para que la tabla comparativa empareje todos los experimentos, ambos lenguajes deben ejecutarse con las
mismas opciones.

### Pruebas unitarias (verificación del modelo)

Python (17 pruebas, desde la carpeta `Python`):

```bash
python3 -m unittest discover -s tests -v
```

Java (14 pruebas, desde la carpeta `Java`):

```bash
javac -encoding UTF-8 -d out Main.java $(find LCG test -name "*.java") && java -cp out PruebasModelo
```

## Estructura del proyecto

```
APE6/
├── README.md
├── Informe/
│   └── APE6.pdf                                 Informe de la práctica
└── Simulacion_Chi-Cuadrado_Kolmogorov-Smirnov/
    ├── Python/
    │   ├── main.py                              Punto de entrada: lee opciones y conecta las capas
    │   ├── requirements.txt
    │   ├── LCG/
    │   │   ├── Models/                          MODELO: lógica de la simulación
    │   │   │   ├── parametros_lcg.py            ParametrosLCG (a, c, m, X0 validados)
    │   │   │   ├── generador.py                 GeneradorPseudoaleatorio (abstracto) y GeneradorCongruencialLineal
    │   │   │   ├── funciones_estadisticas.py    ln Γ, Gamma incompleta, valores p y valores críticos
    │   │   │   ├── pruebas_bondad_ajuste.py     PruebaChiCuadrado y PruebaKolmogorovSmirnov
    │   │   │   ├── estimador_pi.py              Estimación de π con pares consecutivos
    │   │   │   ├── experimento.py               EjecutorExperimento: genera, aplica pruebas y mide tiempos
    │   │   │   ├── resultados.py                Estructuras inmutables de resultados
    │   │   │   ├── repositorio_csv.py           Lectura y escritura de CSV
    │   │   │   └── comparador.py                Empareja resultados Python vs Java
    │   │   ├── VIews/                           VISTA: presentación
    │   │   │   ├── contratos.py                 Interfaces VistaResultados y VistaGraficos
    │   │   │   ├── vista_consola.py             Tablas de texto
    │   │   │   └── vista_graficos.py            Gráficas con Matplotlib
    │   │   └── Controllers/                     CONTROLADOR
    │   │       ├── configuracion.py             Tamaños, α, k y configuraciones del LCG
    │   │       └── controlador_simulacion.py    Orquesta las etapas de la simulación
    │   ├── tests/test_modelo.py                 Pruebas unitarias
    │   └── Resultados/                          CSV y PNG generados por Python
    └── Java/
        ├── Main.java                            Punto de entrada: lee opciones y conecta las capas
        ├── LCG/
        │   ├── Models/                          MODELO (mismas clases que en Python)
        │   │   ├── ParametrosLCG, Observacion
        │   │   ├── GeneradorPseudoaleatorio, GeneradorCongruencialLineal
        │   │   ├── FuncionesEstadisticas
        │   │   ├── PruebaBondadAjuste, PruebaChiCuadrado, PruebaKolmogorovSmirnov
        │   │   ├── ResultadoPrueba, ResultadoChiCuadrado, ResultadoKolmogorovSmirnov, Intervalo
        │   │   ├── EstimadorPi, ResultadoPi, EjecutorExperimento, ResultadoExperimento, TiemposEjecucion
        │   │   ├── RepositorioResultados, RepositorioCSV, RegistroResultado
        │   │   └── ComparadorImplementaciones, FilaComparacion
        │   ├── VIews/                           VISTA
        │   │   ├── VistaResultados, VistaGraficos   Interfaces
        │   │   ├── VistaConsola                 Tablas de texto (mismo formato que Python)
        │   │   ├── VistaGraficosJava2D          Gráficas PNG con Java2D
        │   │   └── Lienzo                       Ayudante de dibujo (ejes, leyenda, PNG)
        │   └── Controllers/                     CONTROLADOR
        │       ├── ConfiguracionSimulacion
        │       └── ControladorSimulacion
        ├── test/PruebasModelo.java              Pruebas sin dependencias externas
        ├── out/                                 Clases compiladas (se crea al compilar)
        └── Resultados/                          CSV y PNG generados por Java
```

### Archivos generados en `Resultados/`

| Archivo | Contenido |
|---|---|
| `resultados_<lenguaje>.csv` | Una fila por experimento: χ², gl, valor crítico, p y decisión; D, D⁺, D⁻, p y decisión; π, error y tiempos. |
| `frecuencias_<lenguaje>.csv` | Frecuencias observadas y esperadas de cada intervalo y su aporte a χ². |
| `muestra_<lenguaje>.csv` | Primeros 10 valores (i, X, U) de cada configuración. |
| `comparacion_python_java.csv` / `comparacion_java_python.csv` | Tabla comparativa entre lenguajes. |
| `chi_cuadrado_<config>_n<N>.png` | Histograma de frecuencias observadas vs esperadas. |
| `kolmogorov_smirnov_<config>_n<N>.png` | Distribución acumulada empírica vs teórica, con D marcado. |
| `resumen_valores_p*.png` | Valor p de cada prueba frente a N para las cuatro configuraciones. |
| `comparacion_tiempos_python_java.png` | Tiempos de Python vs Java (solo versión Python). |

## Información adicional

### Funcionalidades

1. Muestra los primeros 10 números de cada configuración del LCG.
2. Para cada N genera la secuencia y aplica:
   - **Chi-cuadrado:** frecuencias observadas y esperadas, χ², gl, valor crítico, valor p y decisión.
   - **Kolmogorov-Smirnov:** D⁺, D⁻, D, valor crítico, valor p y decisión.
   - **Estimación de π** con los mismos números (tabla de resultados de la guía).
3. Mide el tiempo de generación, de cada prueba y el total.
4. Guarda CSV y gráficas en `Resultados/`.
5. Si ya existen los resultados del otro lenguaje, arma la **tabla comparativa Python vs Java**
   (misma secuencia, estadísticos, π, error y tiempos).

### Etapas de la simulación

| Etapa | Cómo se cubre en el proyecto |
|---|---|
| 1. Definición del problema | Determinar si las secuencias del LCG son compatibles con U(0,1) (H0 / H1, α = 0.05). |
| 2. Formulación conceptual | Variables: a, c, m, X0; tamaño N; frecuencias Oi y Ei; Fn(x) y F(x); estadísticos χ² y D; valor p. |
| 3. Recolección de datos | El LCG genera N = 1 000 a 1 000 000 números para las 4 configuraciones; todo se guarda en CSV. |
| 4. Construcción del modelo | LCG, Chi-cuadrado y KS implementados paso a paso en `Models/`, con arquitectura MVC. |
| 5. Verificación y validación | Pruebas unitarias (cálculos a mano, valores de tabla, comparación con SciPy) y comparación Python vs Java. |
| 6. Experimentación y análisis | 4 configuraciones × 4 tamaños = 16 experimentos por lenguaje: tablas, CSV y gráficas. |
| 7. Implementación y documentación | Este README, el código comentado y el informe (`Informe/APE6.pdf`). |

### Resultados principales

| Configuración | Chi-cuadrado | Kolmogorov-Smirnov | Conclusión |
|---|---|---|---|
| `nr` | No rechaza H0 en los 4 tamaños | No rechaza H0 en los 4 tamaños | Compatible con U(0,1) |
| `minstd` | No rechaza H0 en los 4 tamaños | No rechaza H0 en los 4 tamaños | Compatible con U(0,1) |
| `periodo_corto` | No rechaza H0 (p ≈ 1: frecuencias demasiado perfectas) | Rechaza H0 desde N = 10 000 (D = 1/31 constante) | No es uniforme: solo 30 valores |
| `deficiente` | Rechaza H0 en los 4 tamaños | Rechaza H0 en los 4 tamaños | No es uniforme: período 32 |

Configuración `nr` (ejecución guardada en `Resultados/`):

| N | π estimado | Error | χ² (p) | D (p) | Tiempo Python | Tiempo Java |
|---|---|---|---|---|---|---|
| 1 000 | 3.096000 | 0.045593 | 4.1200 (0.9033) | 0.028642 (0.3800) | 1.77 ms | 0.19 ms |
| 10 000 | 3.165600 | 0.024007 | 14.1600 (0.1167) | 0.005960 (0.8686) | 6.63 ms | 0.93 ms |
| 100 000 | 3.143120 | 0.001527 | 9.1600 (0.4226) | 0.002073 (0.7829) | 68.60 ms | 9.77 ms |
| 1 000 000 | 3.141384 | 0.000209 | 16.0227 (0.0664) | 0.000944 (0.3346) | 763.78 ms | 75.08 ms |

Los 16 experimentos dan exactamente la misma secuencia y los mismos estadísticos en Python y Java. En esa
ejecución Java fue entre 7 y 17 veces más rápido. Los tiempos cambian en cada ejecución y dependen del equipo.

### Notas de implementación

- **Arquitectura MVC:** el modelo genera, prueba, estima π, mide tiempos y guarda datos; la vista muestra
  tablas y gráficas; el controlador ejecuta las etapas en orden y conecta ambas capas.
- **Mismos resultados en ambos lenguajes:** en Java se valida que a·(m − 1) + c quepa en un `long`, de modo
  que la aritmética entera es exacta, igual que en Python. La comparación usa X(N) y Σ U(i) para verificar la
  secuencia completa.
- **Valor p de KS:** se usa la distribución asintótica de Kolmogorov con la corrección de Stephens
  λ = (√N + 0.12 + 0.11/√N)·D. Difiere como máximo en 0.003 del valor exacto de SciPy, sin cambiar ninguna decisión.
- **Tiempos:** la versión Java hace una pasada previa sin medir para calentar el compilador JIT.
- **Estimación de π:** se forman N/2 puntos con pares consecutivos (U(2i−1), U(2i)).

### Capturas

| Chi-cuadrado, `nr`, N = 10 000 (Python) | Kolmogorov-Smirnov, `nr`, N = 10 000 (Java) |
|---|---|
| ![Chi-cuadrado](Simulacion_Chi-Cuadrado_Kolmogorov-Smirnov/Python/Resultados/chi_cuadrado_nr_n10000.png) | ![KS](Simulacion_Chi-Cuadrado_Kolmogorov-Smirnov/Java/Resultados/kolmogorov_smirnov_nr_n10000.png) |

| Período corto: Chi-cuadrado no rechaza | Período corto: KS sí rechaza |
|---|---|
| ![Chi-cuadrado período corto](Simulacion_Chi-Cuadrado_Kolmogorov-Smirnov/Python/Resultados/chi_cuadrado_periodo_corto_n10000.png) | ![KS período corto](Simulacion_Chi-Cuadrado_Kolmogorov-Smirnov/Python/Resultados/kolmogorov_smirnov_periodo_corto_n10000.png) |

| Valores p frente a N |
|---|
| ![Resumen](Simulacion_Chi-Cuadrado_Kolmogorov-Smirnov/Python/Resultados/resumen_valores_p.png) |

| Python vs Java |
|---|
| ![Tiempos](Simulacion_Chi-Cuadrado_Kolmogorov-Smirnov/Python/Resultados/comparacion_tiempos_python_java.png) |

El análisis completo está en el [informe de la práctica](Informe/APE6.pdf).

### Autor

**Anthony Yaguana**
