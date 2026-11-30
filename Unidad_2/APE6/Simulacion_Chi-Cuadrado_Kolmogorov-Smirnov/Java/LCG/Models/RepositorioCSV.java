package LCG.Models;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Escribe los archivos {@code *_<lenguaje>.csv} con el mismo formato que la versión Python. */
public final class RepositorioCSV implements RepositorioResultados {

    private static final String COLUMNAS_RESULTADOS = String.join(",",
            "configuracion", "a", "c", "m", "semilla", "n", "ultimo_estado", "suma",
            "chi_cuadrado", "gl", "chi_critico", "valor_p_chi", "decision_chi",
            "d_ks", "d_mas", "d_menos", "ks_critico", "valor_p_ks", "decision_ks",
            "pi_estimado", "error_pi",
            "tiempo_generacion_ms", "tiempo_chi_ms", "tiempo_ks_ms", "tiempo_pi_ms", "tiempo_total_ms");

    private final Path carpeta;
    private final String lenguaje;

    public RepositorioCSV(Path carpeta, String lenguaje) throws IOException {
        this.carpeta = carpeta;
        this.lenguaje = lenguaje;
        Files.createDirectories(carpeta);
    }

    private static String fila(Object... valores) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < valores.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(valores[i]);
        }
        return sb.toString();
    }

    private static String ms(double valor) {
        return String.format(Locale.ROOT, "%.3f", valor);
    }

    private Path escribir(String nombre, String encabezado, List<String> filas) throws IOException {
        List<String> lineas = new ArrayList<>(filas.size() + 1);
        lineas.add(encabezado);
        lineas.addAll(filas);
        return Files.write(carpeta.resolve(nombre), lineas, StandardCharsets.UTF_8);
    }

    @Override
    public Path guardarResultados(List<ResultadoExperimento> resultados) throws IOException {
        List<String> filas = new ArrayList<>();
        for (ResultadoExperimento r : resultados) {
            ParametrosLCG p = r.parametros();
            ResultadoChiCuadrado chi = r.chiCuadrado();
            ResultadoKolmogorovSmirnov ks = r.kolmogorovSmirnov();
            TiemposEjecucion t = r.tiempos();
            filas.add(fila(p.clave(), p.a(), p.c(), p.m(), p.semilla(), r.n(), r.ultimoEstado(), r.suma(),
                    chi.estadistico(), chi.gradosLibertad(), chi.valorCritico(), chi.valorP(), chi.decision(),
                    ks.estadistico(), ks.dMas(), ks.dMenos(), ks.valorCritico(), ks.valorP(), ks.decision(),
                    r.pi().estimado(), r.pi().errorAbsoluto(),
                    ms(t.generacionMs()), ms(t.chiCuadradoMs()), ms(t.kolmogorovSmirnovMs()), ms(t.piMs()),
                    ms(t.totalMs())));
        }
        return escribir("resultados_" + lenguaje + ".csv", COLUMNAS_RESULTADOS, filas);
    }

    @Override
    public Path guardarFrecuencias(List<ResultadoExperimento> resultados) throws IOException {
        List<String> filas = new ArrayList<>();
        for (ResultadoExperimento r : resultados) {
            for (Intervalo iv : r.chiCuadrado().intervalos()) {
                filas.add(fila(r.parametros().clave(), r.n(), iv.indice(), iv.inferior(), iv.superior(),
                        iv.observada(), iv.esperada(), iv.contribucion()));
            }
        }
        return escribir("frecuencias_" + lenguaje + ".csv",
                "configuracion,n,intervalo,limite_inferior,limite_superior,frecuencia_observada,"
                        + "frecuencia_esperada,contribucion_chi", filas);
    }

    @Override
    public Path guardarMuestra(Map<ParametrosLCG, List<Observacion>> muestras) throws IOException {
        List<String> filas = new ArrayList<>();
        muestras.forEach((p, observaciones) -> observaciones.forEach(
                o -> filas.add(fila(p.clave(), o.i(), o.x(), o.u()))));
        return escribir("muestra_" + lenguaje + ".csv", "configuracion,i,x,u", filas);
    }

    @Override
    public Path guardarComparacion(List<FilaComparacion> filas) throws IOException {
        List<String> datos = new ArrayList<>();
        for (FilaComparacion f : filas) {
            RegistroResultado j = f.java(), p = f.python();
            datos.add(fila(j.configuracion(), j.n(), f.coinciden() ? "si" : "no",
                    j.chiCuadrado(), p.chiCuadrado(), j.valorPChi(), p.valorPChi(),
                    j.dKs(), p.dKs(), j.valorPKs(), p.valorPKs(),
                    j.piEstimado(), p.piEstimado(), j.errorPi(),
                    ms(j.tiempoTotalMs()), ms(p.tiempoTotalMs()),
                    String.format(Locale.ROOT, "%.2f", f.razonTiempos())));
        }
        return escribir("comparacion_java_python.csv",
                "configuracion,n,misma_secuencia,chi_java,chi_python,p_chi_java,p_chi_python,d_java,d_python,"
                        + "p_ks_java,p_ks_python,pi_java,pi_python,error_pi,tiempo_java_ms,tiempo_python_ms,"
                        + "razon_python_java", datos);
    }

    @Override
    public List<RegistroResultado> leerResultados(Path archivo) throws IOException {
        List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        if (lineas.isEmpty()) return List.of();
        String[] encabezado = lineas.get(0).split(",");
        Map<String, Integer> indice = new HashMap<>();
        for (int i = 0; i < encabezado.length; i++) {
            indice.put(encabezado[i].trim(), i);
        }
        List<RegistroResultado> registros = new ArrayList<>();
        for (String linea : lineas.subList(1, lineas.size())) {
            if (linea.isBlank()) continue;
            String[] v = linea.split(",");
            registros.add(new RegistroResultado(
                    v[indice.get("configuracion")],
                    Integer.parseInt(v[indice.get("n")]),
                    Long.parseLong(v[indice.get("ultimo_estado")]),
                    Double.parseDouble(v[indice.get("suma")]),
                    Double.parseDouble(v[indice.get("chi_cuadrado")]),
                    Double.parseDouble(v[indice.get("valor_p_chi")]),
                    v[indice.get("decision_chi")],
                    Double.parseDouble(v[indice.get("d_ks")]),
                    Double.parseDouble(v[indice.get("valor_p_ks")]),
                    v[indice.get("decision_ks")],
                    Double.parseDouble(v[indice.get("pi_estimado")]),
                    Double.parseDouble(v[indice.get("error_pi")]),
                    Double.parseDouble(v[indice.get("tiempo_total_ms")])));
        }
        return registros;
    }
}
