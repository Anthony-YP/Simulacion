package LCG.Models;

import java.util.Objects;
import java.util.function.Function;

/**
 * Coordina generador, pruebas y estimador de π, midiendo el tiempo de cada etapa.
 * Recibe sus dependencias por el constructor (inyección de dependencias).
 */
public final class EjecutorExperimento {

    private final Function<ParametrosLCG, ? extends GeneradorPseudoaleatorio> fabricaGenerador;
    private final PruebaBondadAjuste<ResultadoChiCuadrado> pruebaChi;
    private final PruebaBondadAjuste<ResultadoKolmogorovSmirnov> pruebaKs;
    private final EstimadorPi estimadorPi;

    public EjecutorExperimento(Function<ParametrosLCG, ? extends GeneradorPseudoaleatorio> fabricaGenerador,
                               PruebaBondadAjuste<ResultadoChiCuadrado> pruebaChi,
                               PruebaBondadAjuste<ResultadoKolmogorovSmirnov> pruebaKs,
                               EstimadorPi estimadorPi) {
        this.fabricaGenerador = Objects.requireNonNull(fabricaGenerador);
        this.pruebaChi = Objects.requireNonNull(pruebaChi);
        this.pruebaKs = Objects.requireNonNull(pruebaKs);
        this.estimadorPi = Objects.requireNonNull(estimadorPi);
    }

    private static double milisegundosDesde(long inicio) {
        return (System.nanoTime() - inicio) / 1_000_000.0;
    }

    public ResultadoExperimento ejecutar(ParametrosLCG parametros, int n, boolean conservarNumeros) {
        GeneradorPseudoaleatorio generador = fabricaGenerador.apply(parametros);

        long inicio = System.nanoTime();
        double[] numeros = generador.generar(n);
        double tGeneracion = milisegundosDesde(inicio);

        inicio = System.nanoTime();
        ResultadoChiCuadrado chi = pruebaChi.aplicar(numeros);
        double tChi = milisegundosDesde(inicio);

        inicio = System.nanoTime();
        ResultadoKolmogorovSmirnov ks = pruebaKs.aplicar(numeros);
        double tKs = milisegundosDesde(inicio);

        inicio = System.nanoTime();
        ResultadoPi pi = estimadorPi.estimar(numeros);
        double tPi = milisegundosDesde(inicio);

        double suma = 0.0;
        for (double u : numeros) { // Suma secuencial (mismo orden que en Python) para comparar secuencias
            suma += u;
        }

        return new ResultadoExperimento(parametros, n, generador.estado(), suma, chi, ks, pi,
                new TiemposEjecucion(tGeneracion, tChi, tKs, tPi), conservarNumeros ? numeros : null);
    }
}
