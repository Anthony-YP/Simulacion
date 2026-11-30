package LCG.Models;

/** Datos comunes a cualquier prueba de bondad de ajuste. */
public interface ResultadoPrueba {

    String nombre();

    int n();

    double estadistico();

    double valorCritico();

    double valorP();

    double alfa();

    /** Criterio de decisión de la guía: se rechaza H0 si p < alfa. */
    default boolean rechazaH0() {
        return valorP() < alfa();
    }

    default String decision() {
        return rechazaH0() ? "Se rechaza H0" : "No se rechaza H0";
    }
}
