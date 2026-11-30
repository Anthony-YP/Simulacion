package LCG.Models;

import java.util.Arrays;

/** Prueba Kolmogorov-Smirnov de una muestra contra F(x) = x en [0, 1]. */
public final class PruebaKolmogorovSmirnov implements PruebaBondadAjuste<ResultadoKolmogorovSmirnov> {

    private final double alfa;

    public PruebaKolmogorovSmirnov(double alfa) {
        PruebaBondadAjuste.validarAlfa(alfa);
        this.alfa = alfa;
    }

    @Override
    public String nombre() {
        return "Kolmogorov-Smirnov";
    }

    @Override
    public double alfa() {
        return alfa;
    }

    @Override
    public ResultadoKolmogorovSmirnov aplicar(double[] numeros) {
        PruebaBondadAjuste.validarNoVacia(numeros);
        int n = numeros.length;
        double[] ordenados = numeros.clone();          // No se modifica la secuencia original
        Arrays.sort(ordenados);                        // Paso 2

        double dMas = 0.0, dMenos = 0.0;               // Paso 4
        double xDMas = ordenados[0], xDMenos = ordenados[0];
        for (int i = 1; i <= n; i++) {                 // Pasos 5 y 6
            double u = ordenados[i - 1];
            double fTeorica = u;                       // F(x) = x para U(0, 1)
            double positiva = (double) i / n - fTeorica;       // Fn(x) - F(x) justo en el salto
            double negativa = fTeorica - (double) (i - 1) / n; // F(x) - Fn(x) justo antes del salto
            if (positiva > dMas) {
                dMas = positiva;
                xDMas = u;
            }
            if (negativa > dMenos) {
                dMenos = negativa;
                xDMenos = u;
            }
        }

        double d = Math.max(dMas, dMenos);             // Pasos 7 y 8
        return new ResultadoKolmogorovSmirnov(nombre(), n, d,  // Pasos 9 a 12
                FuncionesEstadisticas.ksCritico(alfa, n), FuncionesEstadisticas.ksValorP(d, n), alfa,
                dMas, dMenos, dMas >= dMenos ? xDMas : xDMenos);
    }
}
