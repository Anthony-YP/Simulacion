package LCG.Models;

import java.util.ArrayList;
import java.util.List;

/**
 * Contrato de cualquier generador de números en [0, 1).
 * Las pruebas estadísticas dependen de esta abstracción y no del LCG concreto.
 */
public interface GeneradorPseudoaleatorio {

    /** Último estado entero generado (X(n)). */
    long estado();

    /** Avanza un paso y devuelve la nueva observación. */
    Observacion siguiente();

    /** Vuelve a la semilla para reproducir la misma secuencia. */
    void reiniciar();

    /** Genera {@code cantidad} números U(i) consecutivos. */
    default double[] generar(int cantidad) {
        validarCantidad(cantidad);
        double[] numeros = new double[cantidad];
        for (int k = 0; k < cantidad; k++) {
            numeros[k] = siguiente().u();
        }
        return numeros;
    }

    /** Genera {@code cantidad} observaciones completas (i, X(i), U(i)). */
    default List<Observacion> generarObservaciones(int cantidad) {
        validarCantidad(cantidad);
        List<Observacion> lista = new ArrayList<>(cantidad);
        for (int k = 0; k < cantidad; k++) {
            lista.add(siguiente());
        }
        return lista;
    }

    private static void validarCantidad(int cantidad) {
        if (cantidad < 0) throw new IllegalArgumentException("La cantidad de números a generar no puede ser negativa.");
    }
}
