package LCG.Models;

/** Comparación de un mismo experimento ejecutado en Java y en Python. */
public record FilaComparacion(RegistroResultado java, RegistroResultado python) {

    private static final double TOLERANCIA = 1e-9;

    private static boolean iguales(double x, double y) {
        return Math.abs(x - y) <= TOLERANCIA * Math.max(1.0, Math.max(Math.abs(x), Math.abs(y)));
    }

    public boolean mismaSecuencia() {
        return java.ultimoEstado() == python.ultimoEstado() && iguales(java.suma(), python.suma());
    }

    public boolean mismosEstadisticos() {
        return iguales(java.chiCuadrado(), python.chiCuadrado())
                && iguales(java.valorPChi(), python.valorPChi())
                && iguales(java.dKs(), python.dKs())
                && iguales(java.valorPKs(), python.valorPKs())
                && iguales(java.piEstimado(), python.piEstimado());
    }

    public boolean coinciden() {
        return mismaSecuencia() && mismosEstadisticos();
    }

    /** Cuántas veces más tarda Python que Java. */
    public double razonTiempos() {
        return java.tiempoTotalMs() == 0 ? Double.POSITIVE_INFINITY : python.tiempoTotalMs() / java.tiempoTotalMs();
    }
}
