package LCG.Models;

/**
 * Resultado completo de generar N números con una configuración y validarlos.
 *
 * @param ultimoEstado X(N): permite verificar que Java y Python generan la misma secuencia
 * @param suma         Σ U(i): segunda verificación de igualdad de secuencias
 * @param numeros      secuencia completa (solo en memoria, para las gráficas); puede ser {@code null}
 */
public record ResultadoExperimento(ParametrosLCG parametros, int n, long ultimoEstado, double suma,
                                   ResultadoChiCuadrado chiCuadrado, ResultadoKolmogorovSmirnov kolmogorovSmirnov,
                                   ResultadoPi pi, TiemposEjecucion tiempos, double[] numeros) {

    /** Copia del resultado sin la secuencia, para liberar memoria. */
    public ResultadoExperimento sinNumeros() {
        return new ResultadoExperimento(parametros, n, ultimoEstado, suma, chiCuadrado, kolmogorovSmirnov, pi,
                tiempos, null);
    }
}
