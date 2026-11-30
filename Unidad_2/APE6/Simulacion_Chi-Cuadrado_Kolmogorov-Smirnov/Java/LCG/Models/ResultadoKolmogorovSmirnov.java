package LCG.Models;

/** @param xMaximaDiferencia valor de x donde |Fn(x) - F(x)| es máxima */
public record ResultadoKolmogorovSmirnov(String nombre, int n, double estadistico, double valorCritico,
                                         double valorP, double alfa, double dMas, double dMenos,
                                         double xMaximaDiferencia) implements ResultadoPrueba {
}
