import LCG.Controllers.ConfiguracionSimulacion;
import LCG.Controllers.ControladorSimulacion;
import LCG.Models.ComparadorImplementaciones;
import LCG.Models.EjecutorExperimento;
import LCG.Models.EstimadorPi;
import LCG.Models.GeneradorCongruencialLineal;
import LCG.Models.PruebaChiCuadrado;
import LCG.Models.PruebaKolmogorovSmirnov;
import LCG.Models.RepositorioCSV;
import LCG.VIews.VistaConsola;
import LCG.VIews.VistaGraficosJava2D;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Uso:
 *   java -cp out Main                          Práctica completa (N = 1 000 ... 1 000 000)
 *   java -cp out Main --tamanios 1000 10000    Solo algunos tamaños
 *   java -cp out Main --sin-graficos           Más rápido: solo tablas y CSV
 */
public final class Main {

    private static final Path CARPETA_RESULTADOS = Path.of("Resultados");
    private static final Path RESULTADOS_PYTHON = Path.of("..", "Python", "Resultados", "resultados_python.csv");

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true"); // Las gráficas se dibujan sin abrir ventanas
        ConfiguracionSimulacion config = leerArgumentos(args);

        EjecutorExperimento ejecutor = new EjecutorExperimento(
                GeneradorCongruencialLineal::new,
                new PruebaChiCuadrado(config.intervalos(), config.alfa()),
                new PruebaKolmogorovSmirnov(config.alfa()),
                new EstimadorPi());
        ControladorSimulacion controlador = new ControladorSimulacion(
                config,
                GeneradorCongruencialLineal::new,
                ejecutor,
                new RepositorioCSV(CARPETA_RESULTADOS, "java"),
                new ComparadorImplementaciones(),
                new VistaConsola(),
                new VistaGraficosJava2D(CARPETA_RESULTADOS),
                RESULTADOS_PYTHON);
        controlador.ejecutar();
    }

    private static ConfiguracionSimulacion leerArgumentos(String[] args) {
        ConfiguracionSimulacion config = ConfiguracionSimulacion.porDefecto();
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--tamanios" -> {
                    List<Integer> tamanios = new ArrayList<>();
                    while (i + 1 < args.length && !args[i + 1].startsWith("--")) {
                        tamanios.add(Integer.parseInt(args[++i]));
                    }
                    config = config.conTamanios(tamanios);
                }
                case "--alfa" -> config = config.conAlfa(Double.parseDouble(args[++i]));
                case "--intervalos" -> config = config.conIntervalos(Integer.parseInt(args[++i]));
                case "--sin-graficos" -> config = config.sinGraficos();
                default -> {
                    System.err.println("Opción desconocida: " + args[i]);
                    System.err.println("Opciones: --tamanios N1 N2 ... | --alfa A | --intervalos K | --sin-graficos");
                    System.exit(2);
                }
            }
        }
        return config;
    }
}
