package LCG.Models;

/** Subintervalo [inferior, superior) con sus frecuencias observada y esperada. */
public record Intervalo(int indice, double inferior, double superior, int observada, double esperada) {

    /** Aporte (O - E)² / E del intervalo al estadístico Chi-cuadrado. */
    public double contribucion() {
        double diferencia = observada - esperada;
        return diferencia * diferencia / esperada;
    }
}
