package LCG.VIews;

import LCG.Models.FilaComparacion;
import LCG.Models.Observacion;
import LCG.Models.ParametrosLCG;
import LCG.Models.ResultadoExperimento;

import java.nio.file.Path;
import java.util.List;

/** Presentación textual de la simulación. El controlador depende de esta interfaz. */
public interface VistaResultados {

    void mostrarEncabezado(double alfa, int intervalos, List<Integer> tamanios);

    void mostrarConfiguracion(ParametrosLCG parametros, List<Observacion> muestra);

    void mostrarFrecuencias(List<ResultadoExperimento> resultados);

    void mostrarResumen(List<ResultadoExperimento> resultados);

    void mostrarComparacion(List<FilaComparacion> filas);

    void mostrarMensaje(String mensaje);

    void mostrarArchivos(List<Path> archivos);
}
