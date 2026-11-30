package LCG.Models;

import java.util.Objects;

/**
 * Configuración inmutable de un LCG: X(n+1) = (a * X(n) + c) mod m.
 *
 * @param clave   identificador usado en archivos y gráficas
 * @param nombre  descripción que se muestra al usuario
 */
public record ParametrosLCG(String clave, String nombre, long a, long c, long m, long semilla) {

    public ParametrosLCG {
        Objects.requireNonNull(clave, "clave");
        Objects.requireNonNull(nombre, "nombre");
        if (m <= 0) throw new IllegalArgumentException("El módulo m debe ser mayor que 0.");
        if (a <= 0 || a >= m) throw new IllegalArgumentException("El multiplicador a debe cumplir 0 < a < m.");
        if (c < 0 || c >= m) throw new IllegalArgumentException("El incremento c debe cumplir 0 <= c < m.");
        if (semilla < 0 || semilla >= m) throw new IllegalArgumentException("La semilla debe cumplir 0 <= X0 < m.");
        if (c == 0 && semilla == 0)
            throw new IllegalArgumentException("Con c = 0 la semilla no puede ser 0 (la secuencia sería siempre 0).");
        // Java no tiene enteros de precisión arbitraria en long: se exige que a*(m-1) + c quepa en 64 bits
        // para que el cálculo sea exacto y produzca la misma secuencia que Python.
        if ((m - 1) > (Long.MAX_VALUE - c) / a)
            throw new IllegalArgumentException("a * (m - 1) + c desborda un long de 64 bits.");
    }
}
