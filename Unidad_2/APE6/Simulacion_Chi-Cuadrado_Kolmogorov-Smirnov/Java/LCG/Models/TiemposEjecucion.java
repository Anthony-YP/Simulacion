package LCG.Models;

/** Tiempos en milisegundos de cada etapa de un experimento. */
public record TiemposEjecucion(double generacionMs, double chiCuadradoMs, double kolmogorovSmirnovMs, double piMs) {

    public double totalMs() {
        return generacionMs + chiCuadradoMs + kolmogorovSmirnovMs + piMs;
    }
}
