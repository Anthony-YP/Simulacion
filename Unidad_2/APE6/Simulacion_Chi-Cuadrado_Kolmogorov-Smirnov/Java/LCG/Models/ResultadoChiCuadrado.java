package LCG.Models;

import java.util.List;

public record ResultadoChiCuadrado(String nombre, int n, double estadistico, double valorCritico, double valorP,
                                   double alfa, int gradosLibertad, List<Intervalo> intervalos)
        implements ResultadoPrueba {

    public ResultadoChiCuadrado {
        intervalos = List.copyOf(intervalos);
    }
}
