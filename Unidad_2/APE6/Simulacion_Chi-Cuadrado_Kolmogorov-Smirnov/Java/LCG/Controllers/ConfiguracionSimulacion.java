package LCG.Controllers;

import LCG.Models.ParametrosLCG;

import java.util.List;

/**
 * Valores de la práctica: tamaños de muestra, nivel de significancia y configuraciones del LCG.
 * Son los mismos que en {@code Python/LCG/Controllers/configuracion.py}.
 *
 * @param calentarJvm ejecuta una pasada previa sin medir, para que el compilador JIT no distorsione los tiempos
 */
public record ConfiguracionSimulacion(List<Integer> tamanios, double alfa, int intervalos, int tamanioMuestra,
                                      boolean generarGraficos, boolean calentarJvm,
                                      List<ParametrosLCG> configuraciones) {

    public static final long SEMILLA_PRACTICA = 12345;

    public static final List<ParametrosLCG> CONFIGURACIONES_LCG = List.of(
            // Periodo completo m = 2^32 (cumple Hull-Dobell). Parámetros de Numerical Recipes.
            new ParametrosLCG("nr", "LCG mixto (Numerical Recipes)", 1664525, 1013904223, 1L << 32, SEMILLA_PRACTICA),
            // Generador multiplicativo "estándar mínimo" de Park y Miller, m primo = 2^31 - 1.
            new ParametrosLCG("minstd", "LCG multiplicativo (MINSTD)", 16807, 0, (1L << 31) - 1, SEMILLA_PRACTICA),
            // Período de solo 30 valores: está bien repartido entre los 10 intervalos, pero es muy discreto.
            new ParametrosLCG("periodo_corto", "LCG período corto (m = 31)", 3, 0, 31, SEMILLA_PRACTICA % 31),
            // No cumple Hull-Dobell (a - 1 = 6 no es múltiplo de 4): período 32 de 128 posibles valores.
            new ParametrosLCG("deficiente", "LCG deficiente (m = 128)", 7, 1, 128, SEMILLA_PRACTICA % 128));

    public ConfiguracionSimulacion {
        tamanios = List.copyOf(tamanios);
        configuraciones = List.copyOf(configuraciones);
        if (tamanios.isEmpty() || tamanios.stream().anyMatch(n -> n < 2))
            throw new IllegalArgumentException("Cada N debe ser al menos 2.");
    }

    public static ConfiguracionSimulacion porDefecto() {
        return new ConfiguracionSimulacion(List.of(1_000, 10_000, 100_000, 1_000_000), 0.05, 10, 10,
                true, true, CONFIGURACIONES_LCG);
    }

    public ConfiguracionSimulacion conTamanios(List<Integer> nuevos) {
        return new ConfiguracionSimulacion(nuevos, alfa, intervalos, tamanioMuestra, generarGraficos, calentarJvm, configuraciones);
    }

    public ConfiguracionSimulacion conAlfa(double nuevo) {
        return new ConfiguracionSimulacion(tamanios, nuevo, intervalos, tamanioMuestra, generarGraficos, calentarJvm, configuraciones);
    }

    public ConfiguracionSimulacion conIntervalos(int nuevo) {
        return new ConfiguracionSimulacion(tamanios, alfa, nuevo, tamanioMuestra, generarGraficos, calentarJvm, configuraciones);
    }

    public ConfiguracionSimulacion sinGraficos() {
        return new ConfiguracionSimulacion(tamanios, alfa, intervalos, tamanioMuestra, false, calentarJvm, configuraciones);
    }
}
