package LCG.VIews;

import LCG.Models.ResultadoExperimento;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Representación gráfica de los resultados. */
public interface VistaGraficos {

    /** Histograma (Chi-cuadrado) y distribución acumulada empírica vs teórica (KS). */
    List<Path> graficarExperimento(ResultadoExperimento resultado) throws IOException;

    /** Valores p frente a N para todas las configuraciones. */
    List<Path> graficarResumen(List<ResultadoExperimento> resultados) throws IOException;
}
