package LCG.Models;

import java.util.ArrayList;
import java.util.List;

/** Prueba Chi-cuadrado con k subintervalos de igual amplitud (Algoritmo 2). */
public final class PruebaChiCuadrado implements PruebaBondadAjuste<ResultadoChiCuadrado> {

    private final int k;
    private final double alfa;

    public PruebaChiCuadrado(int intervalos, double alfa) {
        if (intervalos < 2) throw new IllegalArgumentException("Se necesitan al menos 2 intervalos.");
        PruebaBondadAjuste.validarAlfa(alfa);
        this.k = intervalos;
        this.alfa = alfa;
    }

    @Override
    public String nombre() {
        return "Chi-cuadrado";
    }

    @Override
    public double alfa() {
        return alfa;
    }

    @Override
    public ResultadoChiCuadrado aplicar(double[] numeros) {
        PruebaBondadAjuste.validarNoVacia(numeros);
        int n = numeros.length;
        double esperada = (double) n / k;              // Paso 4: E_i = N / k
        int[] observadas = new int[k];
        for (double u : numeros) {                     // Pasos 5 y 6: contar cada número en su intervalo
            observadas[Math.min((int) (u * k), k - 1)]++;
        }

        List<Intervalo> intervalos = new ArrayList<>(k);
        for (int i = 0; i < k; i++) {
            intervalos.add(new Intervalo(i + 1, (double) i / k, (double) (i + 1) / k, observadas[i], esperada));
        }
        double chi2 = 0.0;                             // Pasos 7 y 8: Σ (O - E)² / E
        for (Intervalo intervalo : intervalos) {
            chi2 += intervalo.contribucion();
        }

        int gl = k - 1;                                // Paso 9
        return new ResultadoChiCuadrado(nombre(), n, chi2,   // Pasos 10 a 13
                FuncionesEstadisticas.chiCuadradoCritico(alfa, gl),
                FuncionesEstadisticas.chiCuadradoValorP(chi2, gl), alfa, gl, intervalos);
    }
}
