import LCG.Models.ComparadorImplementaciones;
import LCG.Models.EstimadorPi;
import LCG.Models.FilaComparacion;
import LCG.Models.FuncionesEstadisticas;
import LCG.Models.GeneradorCongruencialLineal;
import LCG.Models.Intervalo;
import LCG.Models.Observacion;
import LCG.Models.ParametrosLCG;
import LCG.Models.PruebaChiCuadrado;
import LCG.Models.PruebaKolmogorovSmirnov;
import LCG.Models.RegistroResultado;
import LCG.Models.ResultadoChiCuadrado;
import LCG.Models.ResultadoKolmogorovSmirnov;
import LCG.Models.ResultadoPi;

import java.util.Arrays;
import java.util.List;

/**
 * Verificación del modelo sin dependencias externas (equivalente a tests/test_modelo.py).
 * Compilar y ejecutar desde la carpeta Java:
 *   javac -encoding UTF-8 -d out Main.java $(find LCG test -name "*.java") && java -cp out PruebasModelo
 */
public final class PruebasModelo {

    private static final ParametrosLCG NR =
            new ParametrosLCG("nr", "Numerical Recipes", 1664525, 1013904223, 1L << 32, 12345);
    private static int aprobadas = 0, fallidas = 0;

    public static void main(String[] args) {
        prueba("Rechaza parámetros inválidos", PruebasModelo::parametrosInvalidos);
        prueba("Fórmula X(n+1) = (aX(n) + c) mod m", PruebasModelo::formula);
        prueba("generar() rápido equivale a siguiente()", PruebasModelo::generarEquivalente);
        prueba("reiniciar() reproduce la secuencia", PruebasModelo::reiniciar);
        prueba("Valores en [0, 1)", PruebasModelo::valoresEnIntervalo);
        prueba("Valor crítico Chi-cuadrado gl=9 = 16.919", () ->
                cerca(FuncionesEstadisticas.chiCuadradoCritico(0.05, 9), 16.919, 1e-3));
        prueba("Valor crítico KS asintótico ≈ 1.358/√N", () ->
                cerca(FuncionesEstadisticas.ksCritico(0.05, 1_000_000) * 1000, 1.358, 1e-3));
        prueba("Valores p de referencia (SciPy)", () -> {
            cerca(FuncionesEstadisticas.chiCuadradoValorP(4.12, 9), 0.9033382401, 1e-9);
            cerca(FuncionesEstadisticas.chiCuadradoValorP(40.0, 9), 7.598525229e-6, 1e-12);
            cerca(FuncionesEstadisticas.kolmogorovValorP(1.36), 0.0494858768, 1e-9);
        });
        prueba("Chi-cuadrado calculado a mano", PruebasModelo::chiManual);
        prueba("KS calculado a mano", PruebasModelo::ksManual);
        prueba("Secuencia sesgada U² se rechaza", PruebasModelo::rechazaSesgada);
        prueba("LCG Numerical Recipes no se rechaza (N=10 000)", PruebasModelo::aceptaBuena);
        prueba("Estimador de π con puntos conocidos", () -> {
            ResultadoPi r = new EstimadorPi().estimar(new double[]{0.1, 0.1, 0.9, 0.9, 0.5, 0.5, 0.2});
            verdadero(r.puntos() == 3 && r.dentroCirculo() == 2, "puntos/dentro");
            cerca(r.estimado(), 8.0 / 3, 1e-12);
        });
        prueba("Comparador detecta coincidencias y diferencias", PruebasModelo::comparador);

        System.out.printf("%n%d pruebas aprobadas, %d fallidas%n", aprobadas, fallidas);
        if (fallidas > 0) System.exit(1);
    }

    private static void parametrosInvalidos() {
        long[][] casos = {{0, 1, 10, 1}, {3, 10, 10, 1}, {3, 1, 10, 10}, {3, 0, 10, 0}, {3, 1, 0, 0},
                {Long.MAX_VALUE / 2, 1, Long.MAX_VALUE, 1}};
        for (long[] c : casos) {
            try {
                new ParametrosLCG("x", "x", c[0], c[1], c[2], c[3]);
                throw new AssertionError("Se aceptó " + Arrays.toString(c));
            } catch (IllegalArgumentException esperado) {
                // correcto
            }
        }
    }

    private static void formula() {
        Observacion o = new GeneradorCongruencialLineal(NR).siguiente();
        long x1 = (1664525L * 12345 + 1013904223L) % (1L << 32);
        verdadero(o.i() == 1 && o.x() == x1 && o.u() == (double) x1 / (1L << 32), "primer valor");
    }

    private static void generarEquivalente() {
        double[] rapido = new GeneradorCongruencialLineal(NR).generar(1000);
        List<Observacion> lento = new GeneradorCongruencialLineal(NR).generarObservaciones(1000);
        for (int i = 0; i < rapido.length; i++) verdadero(rapido[i] == lento.get(i).u(), "posición " + i);
    }

    private static void reiniciar() {
        GeneradorCongruencialLineal g = new GeneradorCongruencialLineal(NR);
        double[] primera = g.generar(50);
        g.reiniciar();
        verdadero(Arrays.equals(primera, g.generar(50)), "secuencias distintas");
    }

    private static void valoresEnIntervalo() {
        for (double u : new GeneradorCongruencialLineal(NR).generar(10_000)) verdadero(u >= 0 && u < 1, "u = " + u);
    }

    private static void chiManual() {
        ResultadoChiCuadrado r = new PruebaChiCuadrado(10, 0.05).aplicar(new double[]{0.05, 0.15, 0.15, 0.95});
        int[] observadas = r.intervalos().stream().mapToInt(Intervalo::observada).toArray();
        verdadero(Arrays.equals(observadas, new int[]{1, 2, 0, 0, 0, 0, 0, 0, 0, 1}), "frecuencias");
        cerca(r.estadistico(), (0.36 + 2.56 + 7 * 0.16 + 0.36) / 0.4, 1e-12);
        verdadero(r.gradosLibertad() == 9, "gl");
    }

    private static void ksManual() {
        ResultadoKolmogorovSmirnov r = new PruebaKolmogorovSmirnov(0.05).aplicar(new double[]{0.9, 0.1, 0.2});
        cerca(r.dMas(), 2.0 / 3 - 0.2, 1e-12);
        cerca(r.dMenos(), 0.9 - 2.0 / 3, 1e-12);
        cerca(r.estadistico(), 2.0 / 3 - 0.2, 1e-12);
    }

    private static void rechazaSesgada() {
        double[] u = new GeneradorCongruencialLineal(NR).generar(10_000);
        for (int i = 0; i < u.length; i++) u[i] = u[i] * u[i];
        verdadero(new PruebaChiCuadrado(10, 0.05).aplicar(u).rechazaH0(), "Chi-cuadrado no rechazó");
        verdadero(new PruebaKolmogorovSmirnov(0.05).aplicar(u).rechazaH0(), "KS no rechazó");
    }

    private static void aceptaBuena() {
        double[] u = new GeneradorCongruencialLineal(NR).generar(10_000);
        verdadero(!new PruebaChiCuadrado(10, 0.05).aplicar(u).rechazaH0(), "Chi-cuadrado rechazó");
        verdadero(!new PruebaKolmogorovSmirnov(0.05).aplicar(u).rechazaH0(), "KS rechazó");
    }

    private static void comparador() {
        RegistroResultado a = registro(7, 1.0), b = registro(8, 1.0), c = registro(7, 1.1);
        List<FilaComparacion> filas = new ComparadorImplementaciones().comparar(List.of(a), List.of(a));
        verdadero(filas.size() == 1 && filas.get(0).coinciden(), "deberían coincidir");
        verdadero(!new FilaComparacion(a, b).coinciden(), "estado distinto no detectado");
        verdadero(!new FilaComparacion(a, c).coinciden(), "chi distinto no detectado");
    }

    private static RegistroResultado registro(long estado, double chi) {
        return new RegistroResultado("nr", 10, estado, 5.0, chi, 0.5, "", 0.1, 0.5, "", 3.1, 0.04, 2.0);
    }

    // --- Mini marco de pruebas -------------------------------------------------------------

    private static void prueba(String nombre, Runnable cuerpo) {
        try {
            cuerpo.run();
            aprobadas++;
            System.out.println("[OK]    " + nombre);
        } catch (AssertionError | RuntimeException e) {
            fallidas++;
            System.out.println("[FALLA] " + nombre + ": " + e.getMessage());
        }
    }

    private static void verdadero(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }

    private static void cerca(double obtenido, double esperado, double tolerancia) {
        if (Math.abs(obtenido - esperado) > tolerancia)
            throw new AssertionError("obtenido " + obtenido + ", esperado " + esperado);
    }
}
