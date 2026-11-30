package LCG.Models;

import java.util.function.DoubleUnaryOperator;

/**
 * Funciones de distribución necesarias para obtener valores p y valores críticos.
 * Son los mismos algoritmos que en {@code funciones_estadisticas.py} (Numerical Recipes, cap. 6 y 14),
 * para que Python y Java produzcan los mismos resultados sin depender de librerías externas.
 */
public final class FuncionesEstadisticas {

    private static final double[] COEFICIENTES_LANCZOS = {
        76.18009172947146, -86.50532032941677, 24.01409824083091,
        -1.231739572450155, 0.1208650973866179e-2, -0.5395239384953e-5,
    };
    private static final int MAX_ITERACIONES = 500;
    private static final double EPSILON = 3.0e-14;
    private static final double MINIMO = 1.0e-300;

    private FuncionesEstadisticas() {
    }

    /** Logaritmo natural de la función Gamma (aproximación de Lanczos), x > 0. */
    public static double lnGamma(double x) {
        if (x <= 0) throw new IllegalArgumentException("lnGamma está definida solo para x > 0.");
        double y = x;
        double tmp = x + 5.5;
        tmp -= (x + 0.5) * Math.log(tmp);
        double serie = 1.000000000190015;
        for (double coeficiente : COEFICIENTES_LANCZOS) {
            y += 1.0;
            serie += coeficiente / y;
        }
        return -tmp + Math.log(2.5066282746310005 * serie / x);
    }

    /** P(a, x) mediante su desarrollo en serie (converge rápido si x < a + 1). */
    private static double gammaPSerie(double a, double x) {
        double termino = 1.0 / a;
        double suma = termino;
        double ap = a;
        for (int k = 0; k < MAX_ITERACIONES; k++) {
            ap += 1.0;
            termino *= x / ap;
            suma += termino;
            if (Math.abs(termino) < Math.abs(suma) * EPSILON) break;
        }
        return suma * Math.exp(-x + a * Math.log(x) - lnGamma(a));
    }

    /** Q(a, x) mediante fracción continua de Lentz (converge rápido si x >= a + 1). */
    private static double gammaQFraccionContinua(double a, double x) {
        double b = x + 1.0 - a;
        double c = 1.0 / MINIMO;
        double d = 1.0 / b;
        double h = d;
        for (int i = 1; i <= MAX_ITERACIONES; i++) {
            double an = -i * (i - a);
            b += 2.0;
            d = an * d + b;
            if (Math.abs(d) < MINIMO) d = MINIMO;
            c = b + an / c;
            if (Math.abs(c) < MINIMO) c = MINIMO;
            d = 1.0 / d;
            double delta = d * c;
            h *= delta;
            if (Math.abs(delta - 1.0) < EPSILON) break;
        }
        return Math.exp(-x + a * Math.log(x) - lnGamma(a)) * h;
    }

    /** Función Gamma incompleta regularizada superior Q(a, x) = 1 - P(a, x). */
    public static double gammaQ(double a, double x) {
        if (x < 0 || a <= 0) throw new IllegalArgumentException("gammaQ requiere x >= 0 y a > 0.");
        if (x == 0) return 1.0;
        if (x < a + 1.0) return 1.0 - gammaPSerie(a, x);
        return gammaQFraccionContinua(a, x);
    }

    /** P(X² >= estadistico) para una Chi-cuadrado con {@code gradosLibertad} g.l. */
    public static double chiCuadradoValorP(double estadistico, int gradosLibertad) {
        return gammaQ(gradosLibertad / 2.0, estadistico / 2.0);
    }

    /** Q_KS(λ) = 2 Σ (-1)^(j-1) e^(-2 j² λ²): cola de la distribución de Kolmogorov. */
    public static double kolmogorovValorP(double lambda) {
        double a2 = -2.0 * lambda * lambda;
        double signo = 2.0;
        double suma = 0.0;
        double terminoAnterior = 0.0;
        for (int j = 1; j <= 100; j++) {
            double termino = signo * Math.exp(a2 * j * j);
            suma += termino;
            if (Math.abs(termino) <= 0.001 * terminoAnterior || Math.abs(termino) <= 1.0e-8 * suma) {
                return Math.min(Math.max(suma, 0.0), 1.0);
            }
            signo = -signo;
            terminoAnterior = Math.abs(termino);
        }
        return 1.0; // La serie no converge para λ muy pequeño: el valor p tiende a 1.
    }

    /** λ = (√n + 0.12 + 0.11/√n)·D (corrección de Stephens). */
    public static double lambdaKs(double estadisticoD, int n) {
        double raiz = Math.sqrt(n);
        return (raiz + 0.12 + 0.11 / raiz) * estadisticoD;
    }

    /** Valor p aproximado de la prueba KS de una muestra de tamaño n. */
    public static double ksValorP(double estadisticoD, int n) {
        return kolmogorovValorP(lambdaKs(estadisticoD, n));
    }

    /** Busca por bisección el x tal que funcion(x) = objetivo, con funcion decreciente. */
    private static double invertirDecreciente(DoubleUnaryOperator funcion, double objetivo, double bajo, double alto) {
        for (int k = 0; k < 200; k++) {
            double medio = (bajo + alto) / 2.0;
            if (funcion.applyAsDouble(medio) > objetivo) bajo = medio;
            else alto = medio;
        }
        return (bajo + alto) / 2.0;
    }

    /** Valor x tal que P(X² >= x) = alfa. */
    public static double chiCuadradoCritico(double alfa, int gradosLibertad) {
        return invertirDecreciente(x -> chiCuadradoValorP(x, gradosLibertad), alfa, 0.0,
                1000.0 + 100.0 * gradosLibertad);
    }

    /** Valor D_alfa tal que P(D >= D_alfa) = alfa para una muestra de tamaño n. */
    public static double ksCritico(double alfa, int n) {
        double lambda = invertirDecreciente(FuncionesEstadisticas::kolmogorovValorP, alfa, 0.0, 10.0);
        double raiz = Math.sqrt(n);
        return lambda / (raiz + 0.12 + 0.11 / raiz);
    }
}
