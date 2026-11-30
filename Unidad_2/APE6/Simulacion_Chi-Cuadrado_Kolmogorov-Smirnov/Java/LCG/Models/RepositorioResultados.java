package LCG.Models;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/** Contrato para guardar y recuperar resultados (permite cambiar CSV por otra fuente). */
public interface RepositorioResultados {

    Path guardarResultados(List<ResultadoExperimento> resultados) throws IOException;

    Path guardarFrecuencias(List<ResultadoExperimento> resultados) throws IOException;

    Path guardarMuestra(Map<ParametrosLCG, List<Observacion>> muestras) throws IOException;

    Path guardarComparacion(List<FilaComparacion> filas) throws IOException;

    List<RegistroResultado> leerResultados(Path archivo) throws IOException;
}
