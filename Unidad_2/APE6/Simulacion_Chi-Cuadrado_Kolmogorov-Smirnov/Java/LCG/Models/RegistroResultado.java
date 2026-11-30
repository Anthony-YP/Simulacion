package LCG.Models;

/** Fila de resultados tal como se guarda en / se lee de un CSV (independiente del lenguaje). */
public record RegistroResultado(String configuracion, int n, long ultimoEstado, double suma, double chiCuadrado,
                                double valorPChi, String decisionChi, double dKs, double valorPKs,
                                String decisionKs, double piEstimado, double errorPi, double tiempoTotalMs) {
}
