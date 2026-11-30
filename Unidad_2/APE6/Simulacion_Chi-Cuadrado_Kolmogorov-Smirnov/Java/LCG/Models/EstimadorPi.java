package LCG.Models;

/**
 * Estima π con pares consecutivos (U(2i-1), U(2i)) como puntos del cuadrado unitario:
 * la proporción de puntos con x² + y² <= 1 aproxima π/4. Con N números se forman N/2 puntos.
 */
public final class EstimadorPi {

    public ResultadoPi estimar(double[] numeros) {
        int puntos = numeros.length / 2;
        if (puntos == 0) throw new IllegalArgumentException("Se necesitan al menos 2 números para estimar π.");
        int dentro = 0;
        for (int j = 0; j < puntos; j++) {
            double x = numeros[2 * j];
            double y = numeros[2 * j + 1];
            if (x * x + y * y <= 1.0) dentro++;
        }
        return new ResultadoPi(puntos, dentro, 4.0 * dentro / puntos);
    }
}
