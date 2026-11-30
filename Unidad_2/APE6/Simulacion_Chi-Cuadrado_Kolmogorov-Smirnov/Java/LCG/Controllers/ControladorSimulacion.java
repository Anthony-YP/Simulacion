package LCG.Controllers;

import LCG.Models.ComparadorImplementaciones;
import LCG.Models.EjecutorExperimento;
import LCG.Models.FilaComparacion;
import LCG.Models.GeneradorPseudoaleatorio;
import LCG.Models.Observacion;
import LCG.Models.ParametrosLCG;
import LCG.Models.RegistroResultado;
import LCG.Models.RepositorioResultados;
import LCG.Models.ResultadoExperimento;
import LCG.VIews.VistaGraficos;
import LCG.VIews.VistaResultados;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Controlador: ejecuta las etapas de la práctica pidiendo datos al modelo y entregándolos a las vistas. */
public final class ControladorSimulacion {

    private static final int N_CALENTAMIENTO = 100_000;

    private final ConfiguracionSimulacion config;
    private final Function<ParametrosLCG, ? extends GeneradorPseudoaleatorio> fabricaGenerador;
    private final EjecutorExperimento ejecutor;
    private final RepositorioResultados repositorio;
    private final ComparadorImplementaciones comparador;
    private final VistaResultados vista;
    private final VistaGraficos graficos;
    private final Path rutaOtroLenguaje;
    private final List<Path> archivos = new ArrayList<>();

    public ControladorSimulacion(ConfiguracionSimulacion config,
                                 Function<ParametrosLCG, ? extends GeneradorPseudoaleatorio> fabricaGenerador,
                                 EjecutorExperimento ejecutor, RepositorioResultados repositorio,
                                 ComparadorImplementaciones comparador, VistaResultados vista,
                                 VistaGraficos graficos, Path rutaOtroLenguaje) {
        this.config = config;
        this.fabricaGenerador = fabricaGenerador;
        this.ejecutor = ejecutor;
        this.repositorio = repositorio;
        this.comparador = comparador;
        this.vista = vista;
        this.graficos = graficos;
        this.rutaOtroLenguaje = rutaOtroLenguaje;
    }

    public List<ResultadoExperimento> ejecutar() throws IOException {
        vista.mostrarEncabezado(config.alfa(), config.intervalos(), config.tamanios());
        if (config.calentarJvm()) calentarJvm();

        List<ResultadoExperimento> resultados = new ArrayList<>();
        Map<ParametrosLCG, List<Observacion>> muestras = new LinkedHashMap<>();
        for (ParametrosLCG parametros : config.configuraciones()) {
            muestras.put(parametros, fabricaGenerador.apply(parametros).generarObservaciones(config.tamanioMuestra()));
            vista.mostrarConfiguracion(parametros, muestras.get(parametros));
            resultados.addAll(experimentarConfiguracion(parametros));
        }

        Path rutaResultados = repositorio.guardarResultados(resultados);
        archivos.add(rutaResultados);
        archivos.add(repositorio.guardarFrecuencias(resultados));
        archivos.add(repositorio.guardarMuestra(muestras));
        if (config.generarGraficos()) archivos.addAll(graficos.graficarResumen(resultados));

        compararConOtroLenguaje(rutaResultados);
        vista.mostrarArchivos(archivos);
        return resultados;
    }

    /** Ejecuta cada experimento una vez sin registrar tiempos, para que la JVM compile el código caliente. */
    private void calentarJvm() {
        vista.mostrarMensaje("\n(Calentando la JVM: una pasada previa sin medir tiempos...)");
        for (ParametrosLCG parametros : config.configuraciones()) {
            ejecutor.ejecutar(parametros, N_CALENTAMIENTO, false);
        }
    }

    private List<ResultadoExperimento> experimentarConfiguracion(ParametrosLCG parametros) throws IOException {
        List<ResultadoExperimento> grupo = new ArrayList<>();
        for (int n : config.tamanios()) {
            ResultadoExperimento resultado = ejecutor.ejecutar(parametros, n, config.generarGraficos());
            if (config.generarGraficos()) archivos.addAll(graficos.graficarExperimento(resultado));
            grupo.add(resultado.sinNumeros()); // Libera la secuencia de memoria
        }
        vista.mostrarFrecuencias(grupo);
        vista.mostrarResumen(grupo);
        return grupo;
    }

    private void compararConOtroLenguaje(Path rutaPropios) throws IOException {
        if (!Files.exists(rutaOtroLenguaje)) {
            vista.mostrarComparacion(List.of());
            return;
        }
        List<RegistroResultado> propios = repositorio.leerResultados(rutaPropios);
        List<RegistroResultado> ajenos = repositorio.leerResultados(rutaOtroLenguaje);
        List<FilaComparacion> filas = comparador.comparar(propios, ajenos);
        vista.mostrarComparacion(filas);
        archivos.add(repositorio.guardarComparacion(filas));
    }
}
