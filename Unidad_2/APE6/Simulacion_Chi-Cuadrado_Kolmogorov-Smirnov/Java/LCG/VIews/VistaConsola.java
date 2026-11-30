package LCG.VIews;

import LCG.Models.FilaComparacion;
import LCG.Models.Intervalo;
import LCG.Models.Observacion;
import LCG.Models.ParametrosLCG;
import LCG.Models.ResultadoChiCuadrado;
import LCG.Models.ResultadoExperimento;
import LCG.Models.ResultadoKolmogorovSmirnov;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** Vista de consola: imprime tablas de texto con el mismo formato que la versión Python. */
public final class VistaConsola implements VistaResultados {

    private static final int ANCHO = 112;

    private static String f(String formato, Object... valores) {
        return String.format(Locale.ROOT, formato, valores);
    }

    private static String miles(long n) {
        return f("%,d", n).replace(',', ' ');
    }

    private static String p(double valor) {
        return valor >= 1e-6 ? f("%.6f", valor) : f("%.2e", valor);
    }

    private void titulo(String texto) {
        System.out.println();
        System.out.println("=".repeat(ANCHO));
        System.out.println(texto);
        System.out.println("=".repeat(ANCHO));
    }

    private static void tabla(List<String> encabezados, List<List<String>> filas) {
        int[] anchos = new int[encabezados.size()];
        for (int c = 0; c < anchos.length; c++) {
            anchos[c] = encabezados.get(c).length();
            for (List<String> fila : filas) anchos[c] = Math.max(anchos[c], fila.get(c).length());
        }
        StringBuilder linea = new StringBuilder("+");
        for (int ancho : anchos) linea.append("-".repeat(ancho + 2)).append('+');
        System.out.println(linea);
        StringBuilder cabecera = new StringBuilder("|");
        for (int c = 0; c < anchos.length; c++) cabecera.append(' ').append(centrar(encabezados.get(c), anchos[c])).append(" |");
        System.out.println(cabecera);
        System.out.println(linea);
        for (List<String> fila : filas) {
            StringBuilder sb = new StringBuilder("|");
            for (int c = 0; c < anchos.length; c++) sb.append(' ').append(" ".repeat(anchos[c] - fila.get(c).length())).append(fila.get(c)).append(" |");
            System.out.println(sb);
        }
        System.out.println(linea);
    }

    private static String centrar(String texto, int ancho) {
        int total = ancho - texto.length();
        int izquierda = total / 2;
        return " ".repeat(izquierda) + texto + " ".repeat(total - izquierda);
    }

    @Override
    public void mostrarEncabezado(double alfa, int intervalos, List<Integer> tamanios) {
        titulo("VALIDACIÓN ESTADÍSTICA DE NÚMEROS PSEUDOALEATORIOS: CHI-CUADRADO Y KOLMOGOROV-SMIRNOV (Java)");
        System.out.println("H0: X ~ U(0,1)   (los números generados siguen una distribución uniforme)");
        System.out.println("H1: X no ~ U(0,1)");
        System.out.println(f("Nivel de significancia α = %s   |   Intervalos Chi-cuadrado k = %d (gl = %d)   |   N = %s",
                alfa, intervalos, intervalos - 1,
                tamanios.stream().map(n -> miles(n)).collect(Collectors.joining(", "))));
        System.out.println("Criterio: si p >= α no se rechaza H0; si p < α se rechaza H0.");
    }

    @Override
    public void mostrarConfiguracion(ParametrosLCG p, List<Observacion> muestra) {
        titulo(f("CONFIGURACIÓN: %s  [%s]", p.nombre(), p.clave()));
        System.out.println(f("X(n+1) = (%d · X(n) + %d) mod %d     X0 = %d", p.a(), p.c(), p.m(), p.semilla()));
        System.out.println(f("%nPrimeros %d números generados:", muestra.size()));
        List<List<String>> filas = new ArrayList<>();
        for (Observacion o : muestra) filas.add(List.of(String.valueOf(o.i()), String.valueOf(o.x()), f("%.10f", o.u())));
        tabla(List.of("i", "X(i)", "U(i)"), filas);
    }

    @Override
    public void mostrarFrecuencias(List<ResultadoExperimento> resultados) {
        if (resultados.isEmpty()) return;
        System.out.println();
        System.out.println("Prueba Chi-cuadrado: frecuencias observadas (O) y esperadas (E) por intervalo");
        List<String> encabezados = new ArrayList<>(List.of("Intervalo"));
        resultados.forEach(r -> encabezados.add("O (N=" + miles(r.n()) + ")"));
        List<List<String>> filas = new ArrayList<>();
        List<Intervalo> intervalos = resultados.get(0).chiCuadrado().intervalos();
        for (int k = 0; k < intervalos.size(); k++) {
            List<String> fila = new ArrayList<>();
            fila.add(f("[%.1f, %.1f)", intervalos.get(k).inferior(), intervalos.get(k).superior()));
            for (ResultadoExperimento r : resultados) fila.add(String.valueOf(r.chiCuadrado().intervalos().get(k).observada()));
            filas.add(fila);
        }
        List<String> esperadas = new ArrayList<>(List.of("E (cada intervalo)"));
        List<String> estadisticos = new ArrayList<>(List.of("χ² = Σ (O-E)²/E"));
        for (ResultadoExperimento r : resultados) {
            esperadas.add(f("%.0f", r.chiCuadrado().intervalos().get(0).esperada()));
            estadisticos.add(f("%.4f", r.chiCuadrado().estadistico()));
        }
        filas.add(esperadas);
        filas.add(estadisticos);
        tabla(encabezados, filas);
    }

    @Override
    public void mostrarResumen(List<ResultadoExperimento> resultados) {
        if (resultados.isEmpty()) return;
        ResultadoChiCuadrado chi0 = resultados.get(0).chiCuadrado();
        System.out.println(f("%nResumen de pruebas (χ² crítico gl=%d: %.4f;  D crítico con corrección de Stephens)",
                chi0.gradosLibertad(), chi0.valorCritico()));
        List<List<String>> filas = new ArrayList<>();
        for (ResultadoExperimento r : resultados) {
            ResultadoChiCuadrado chi = r.chiCuadrado();
            ResultadoKolmogorovSmirnov ks = r.kolmogorovSmirnov();
            filas.add(List.of(miles(r.n()), f("%.4f", chi.estadistico()), p(chi.valorP()), chi.decision(),
                    f("%.6f", ks.estadistico()), f("%.6f", ks.valorCritico()), p(ks.valorP()), ks.decision(),
                    f("%.6f", r.pi().estimado()), f("%.6f", r.pi().errorAbsoluto()), f("%.2f", r.tiempos().totalMs())));
        }
        tabla(List.of("N", "χ²", "p (χ²)", "Decisión χ²", "D (KS)", "D crítico", "p (KS)", "Decisión KS",
                "π estimado", "Error π", "Tiempo (ms)"), filas);
    }

    @Override
    public void mostrarComparacion(List<FilaComparacion> filas) {
        titulo("COMPARACIÓN JAVA vs PYTHON (mismos parámetros)");
        if (filas.isEmpty()) {
            System.out.println("No hay resultados de Python para comparar. Ejecute primero la versión Python.");
            return;
        }
        List<List<String>> datos = new ArrayList<>();
        for (FilaComparacion fc : filas) {
            datos.add(List.of(fc.java().configuracion(), miles(fc.java().n()), fc.coinciden() ? "Sí" : "NO",
                    f("%.6f", fc.java().piEstimado()), f("%.6f", fc.java().errorPi()),
                    p(fc.java().valorPChi()) + " | " + p(fc.python().valorPChi()),
                    p(fc.java().valorPKs()) + " | " + p(fc.python().valorPKs()),
                    f("%.2f", fc.python().tiempoTotalMs()), f("%.2f", fc.java().tiempoTotalMs()),
                    f("%.1fx", fc.razonTiempos())));
        }
        tabla(List.of("Configuración", "N", "¿Misma secuencia?", "π estimado", "Error", "p χ² (Java | Py)",
                "p KS (Java | Py)", "Tiempo Python (ms)", "Tiempo Java (ms)", "Py/Java"), datos);
        long iguales = filas.stream().filter(FilaComparacion::coinciden).count();
        System.out.println(f("Experimentos con resultados idénticos: %d de %d", iguales, filas.size()));
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    @Override
    public void mostrarArchivos(List<Path> archivos) {
        titulo("ARCHIVOS GENERADOS");
        archivos.forEach(ruta -> System.out.println("  - " + ruta));
    }
}
