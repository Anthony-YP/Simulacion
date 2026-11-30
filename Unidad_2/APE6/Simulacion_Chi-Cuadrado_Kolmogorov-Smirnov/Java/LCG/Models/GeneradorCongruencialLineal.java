package LCG.Models;

import java.util.Objects;

/** LCG mixto o multiplicativo: X(n+1) = (a * X(n) + c) mod m,  U(n) = X(n) / m. */
public final class GeneradorCongruencialLineal implements GeneradorPseudoaleatorio {

    private final ParametrosLCG p;
    private long estado;
    private int i;

    public GeneradorCongruencialLineal(ParametrosLCG parametros) {
        this.p = Objects.requireNonNull(parametros, "parametros");
        reiniciar();
    }

    public ParametrosLCG parametros() {
        return p;
    }

    @Override
    public long estado() {
        return estado;
    }

    @Override
    public Observacion siguiente() {
        // Pasos 5 a 10 del algoritmo: multiplicar, sumar, residuo, normalizar y actualizar.
        // ParametrosLCG garantiza que a*x + c no desborda, así que el resultado es exacto.
        estado = (p.a() * estado + p.c()) % p.m();
        i++;
        return new Observacion(i, estado, (double) estado / p.m());
    }

    /** Versión optimizada que evita crear un objeto Observacion por cada número. */
    @Override
    public double[] generar(int cantidad) {
        if (cantidad < 0) throw new IllegalArgumentException("La cantidad de números a generar no puede ser negativa.");
        final long a = p.a(), c = p.c(), m = p.m();
        long x = estado;
        double[] numeros = new double[cantidad];
        for (int k = 0; k < cantidad; k++) {
            x = (a * x + c) % m;
            numeros[k] = (double) x / m;
        }
        estado = x;
        i += cantidad;
        return numeros;
    }

    @Override
    public void reiniciar() {
        estado = p.semilla();
        i = 0;
    }
}
