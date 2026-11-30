package LCG.Models;

/** Estimación de π por Monte Carlo usando pares consecutivos de la secuencia. */
public record ResultadoPi(int puntos, int dentroCirculo, double estimado) {

    public double errorAbsoluto() {
        return Math.abs(estimado - Math.PI);
    }
}
