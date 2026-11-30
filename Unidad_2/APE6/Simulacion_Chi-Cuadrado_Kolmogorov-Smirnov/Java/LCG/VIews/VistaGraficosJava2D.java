package LCG.VIews;

import LCG.Models.Intervalo;
import LCG.Models.ResultadoChiCuadrado;
import LCG.Models.ResultadoExperimento;
import LCG.Models.ResultadoKolmogorovSmirnov;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Vista gráfica con Java2D: genera los mismos PNG que la versión Python, sin librerías externas. */
public final class VistaGraficosJava2D implements VistaGraficos {

    private static final int PUNTOS_MAXIMOS_ECDF = 4000;
    private static final Color AZUL = new Color(43, 108, 176);
    private static final Color ROJO = new Color(197, 48, 48);
    private static final Color[] PALETA = {AZUL, new Color(221, 107, 32), new Color(56, 161, 105), new Color(128, 90, 213)};

    private final Path carpeta;

    public VistaGraficosJava2D(Path carpeta) throws IOException {
        this.carpeta = carpeta;
        Files.createDirectories(carpeta);
    }

    private static String f(String formato, Object... valores) {
        return String.format(Locale.ROOT, formato, valores);
    }

    @Override
    public List<Path> graficarExperimento(ResultadoExperimento r) throws IOException {
        if (r.numeros() == null) throw new IllegalArgumentException("El experimento no conservó los números generados.");
        return List.of(histograma(r), distribucionAcumulada(r));
    }

    private Path histograma(ResultadoExperimento r) throws IOException {
        ResultadoChiCuadrado chi = r.chiCuadrado();
        List<Intervalo> intervalos = chi.intervalos();
        double esperada = intervalos.get(0).esperada();
        int maximo = intervalos.stream().mapToInt(Intervalo::observada).max().orElse(1);
        Lienzo lienzo = new Lienzo(0, 1, 0, Math.max(maximo, esperada) * 1.15, false);
        double[] marcas = new double[intervalos.size() + 1];
        for (int i = 0; i <= intervalos.size(); i++) marcas[i] = (double) i / intervalos.size();
        lienzo.ejes("Intervalo de U", "Frecuencia", marcas, "%.1f", "%.0f");

        Graphics2D g = lienzo.graficos();
        g.setColor(new Color(AZUL.getRed(), AZUL.getGreen(), AZUL.getBlue(), 205));
        for (Intervalo iv : intervalos) {
            double margen = (iv.superior() - iv.inferior()) * 0.05;
            int x1 = lienzo.px(iv.inferior() + margen), x2 = lienzo.px(iv.superior() - margen);
            int y = lienzo.py(iv.observada());
            g.fillRect(x1, y, x2 - x1, lienzo.py(0) - y);
        }
        lienzo.linea(0, esperada, 1, esperada, ROJO, 2.5f, true);
        lienzo.titulo(f("Chi-cuadrado — %s, N = %,d", r.parametros().nombre(), r.n()),
                f("χ² = %.4f, gl = %d, p = %.4f → %s", chi.estadistico(), chi.gradosLibertad(), chi.valorP(), chi.decision()));
        lienzo.agregarLeyenda("Frecuencia observada Oi", AZUL);
        lienzo.agregarLeyenda(f("Frecuencia esperada Ei = %.0f", esperada), ROJO);
        lienzo.dibujarLeyenda(false);
        return lienzo.guardar(carpeta.resolve(f("chi_cuadrado_%s_n%d.png", r.parametros().clave(), r.n())));
    }

    private Path distribucionAcumulada(ResultadoExperimento r) throws IOException {
        ResultadoKolmogorovSmirnov ks = r.kolmogorovSmirnov();
        double[] ordenados = r.numeros().clone();
        Arrays.sort(ordenados);
        int n = ordenados.length;
        int paso = Math.max(1, n / PUNTOS_MAXIMOS_ECDF); // Se submuestrea solo para dibujar

        Lienzo lienzo = new Lienzo(0, 1, 0, 1.02, false);
        lienzo.ejes("x", "Probabilidad acumulada", new double[]{0, 0.2, 0.4, 0.6, 0.8, 1.0}, "%.1f", "%.1f");
        double xAnterior = 0, yAnterior = 0;
        for (int i = 0; i < n; i += paso) {               // Función escalonada Fn(x)
            double x = ordenados[i], y = (double) (i + 1) / n;
            lienzo.linea(xAnterior, yAnterior, x, yAnterior, AZUL, 1.8f, false);
            lienzo.linea(x, yAnterior, x, y, AZUL, 1.8f, false);
            xAnterior = x;
            yAnterior = y;
        }
        lienzo.linea(xAnterior, yAnterior, ordenados[n - 1], 1.0, AZUL, 1.8f, false);
        lienzo.linea(0, 0, 1, 1, ROJO, 1.8f, true);       // F(x) = x

        double xD = ks.xMaximaDiferencia();
        double yEmpirica = ks.dMas() >= ks.dMenos() ? xD + ks.dMas() : xD - ks.dMenos();
        Graphics2D g = lienzo.graficos();
        g.setStroke(new BasicStroke(3f));
        g.setColor(Color.BLACK);
        g.drawLine(lienzo.px(xD), lienzo.py(xD), lienzo.px(xD), lienzo.py(yEmpirica));

        lienzo.titulo(f("Kolmogorov-Smirnov — %s, N = %,d", r.parametros().nombre(), r.n()),
                f("D = %.6f, D crítico = %.6f, p = %.4f → %s", ks.estadistico(), ks.valorCritico(), ks.valorP(), ks.decision()));
        lienzo.agregarLeyenda("Fn(x) empírica", AZUL);
        lienzo.agregarLeyenda("F(x) = x teórica U(0,1)", ROJO);
        lienzo.agregarLeyenda(f("D = %.6f en x = %.4f", ks.estadistico(), xD), Color.BLACK);
        lienzo.dibujarLeyenda(true);
        return lienzo.guardar(carpeta.resolve(f("kolmogorov_smirnov_%s_n%d.png", r.parametros().clave(), r.n())));
    }

    @Override
    public List<Path> graficarResumen(List<ResultadoExperimento> resultados) throws IOException {
        Map<String, List<ResultadoExperimento>> porConfiguracion = new LinkedHashMap<>();
        for (ResultadoExperimento r : resultados) {
            porConfiguracion.computeIfAbsent(r.parametros().nombre(), k -> new ArrayList<>()).add(r);
        }
        int nMin = resultados.stream().mapToInt(ResultadoExperimento::n).min().orElse(1);
        int nMax = resultados.stream().mapToInt(ResultadoExperimento::n).max().orElse(10);
        double[] marcas = resultados.stream().mapToDouble(ResultadoExperimento::n).distinct().sorted().toArray();
        List<Path> archivos = new ArrayList<>();
        String[][] pruebas = {{"chi", "Valor p — Chi-cuadrado"}, {"ks", "Valor p — Kolmogorov-Smirnov"}};
        for (String[] prueba : pruebas) {
            boolean esChi = prueba[0].equals("chi");
            Lienzo lienzo = new Lienzo(nMin / 1.5, nMax * 1.5, 0, 1.04, true);
            lienzo.ejes("N (cantidad de números, escala log)", "Valor p", marcas, "%.0f", "%.1f");
            double alfa = resultados.get(0).chiCuadrado().alfa();
            lienzo.linea(nMin / 1.5, alfa, nMax * 1.5, alfa, ROJO, 1.5f, true);
            int c = 0;
            for (Map.Entry<String, List<ResultadoExperimento>> grupo : porConfiguracion.entrySet()) {
                Color color = PALETA[c++ % PALETA.length];
                List<ResultadoExperimento> lista = grupo.getValue();
                for (int i = 0; i < lista.size(); i++) {
                    double pActual = esChi ? lista.get(i).chiCuadrado().valorP() : lista.get(i).kolmogorovSmirnov().valorP();
                    if (i > 0) {
                        double pPrevio = esChi ? lista.get(i - 1).chiCuadrado().valorP() : lista.get(i - 1).kolmogorovSmirnov().valorP();
                        lienzo.linea(lista.get(i - 1).n(), pPrevio, lista.get(i).n(), pActual, color, 2f, false);
                    }
                    lienzo.graficos().setColor(color);
                    lienzo.graficos().fillOval(lienzo.px(lista.get(i).n()) - 4, lienzo.py(pActual) - 4, 8, 8);
                }
                lienzo.agregarLeyenda(grupo.getKey(), color);
            }
            lienzo.agregarLeyenda(f("α = %s", alfa), ROJO);
            lienzo.titulo(prueba[1], "Si p < α se rechaza H0 (los puntos bajo la línea roja)");
            lienzo.dibujarLeyenda(true);
            archivos.add(lienzo.guardar(carpeta.resolve("resumen_valores_p_" + prueba[0] + ".png")));
        }
        return archivos;
    }
}
