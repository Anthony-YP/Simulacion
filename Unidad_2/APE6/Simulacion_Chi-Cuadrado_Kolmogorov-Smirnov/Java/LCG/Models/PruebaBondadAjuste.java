package LCG.Models;

/**
 * Prueba de bondad de ajuste contra U(0, 1).
 * H0: X ~ U(0, 1)      H1: X no sigue U(0, 1)
 *
 * Agregar una prueba nueva solo requiere implementar esta interfaz (principio abierto/cerrado).
 */
public interface PruebaBondadAjuste<R extends ResultadoPrueba> {

    String nombre();

    double alfa();

    /** Aplica la prueba a la secuencia y devuelve estadístico, valor p y decisión. */
    R aplicar(double[] numeros);

    static void validarAlfa(double alfa) {
        if (!(alfa > 0 && alfa < 1)) throw new IllegalArgumentException("El nivel de significancia debe estar entre 0 y 1.");
    }

    static void validarNoVacia(double[] numeros) {
        if (numeros == null || numeros.length == 0) throw new IllegalArgumentException("La secuencia está vacía.");
    }
}
