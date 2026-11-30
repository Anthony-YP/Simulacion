from __future__ import annotations

from collections.abc import Sequence
from pathlib import Path

from ..Models.generador import Observacion
from ..Models.parametros_lcg import ParametrosLCG
from ..Models.resultados import FilaComparacion, ResultadoExperimento
from .contratos import VistaResultados

ANCHO = 112


def _miles(n: int) -> str:
    return f"{n:,}".replace(",", " ")


def _p(valor: float) -> str:
    return f"{valor:.6f}" if valor >= 1e-6 else f"{valor:.2e}"


class VistaConsola(VistaResultados):

    def _titulo(self, texto: str) -> None:
        print()
        print("=" * ANCHO)
        print(texto)
        print("=" * ANCHO)

    @staticmethod
    def _tabla(encabezados: Sequence[str], filas: Sequence[Sequence[str]]) -> None:
        anchos = [max(len(str(x)) for x in columna) for columna in zip(encabezados, *filas)]
        linea = "+".join("-" * (w + 2) for w in anchos)
        print(f"+{linea}+")
        print("| " + " | ".join(h.center(w) for h, w in zip(encabezados, anchos)) + " |")
        print(f"+{linea}+")
        for fila in filas:
            print("| " + " | ".join(str(c).rjust(w) for c, w in zip(fila, anchos)) + " |")
        print(f"+{linea}+")

    def mostrar_encabezado(self, alfa: float, intervalos: int, tamanios: Sequence[int]) -> None:
        self._titulo("VALIDACIÓN ESTADÍSTICA DE NÚMEROS PSEUDOALEATORIOS: CHI-CUADRADO Y KOLMOGOROV-SMIRNOV (Python)")
        print("H0: X ~ U(0,1)   (los números generados siguen una distribución uniforme)")
        print("H1: X no ~ U(0,1)")
        print(f"Nivel de significancia α = {alfa}   |   Intervalos Chi-cuadrado k = {intervalos} "
              f"(gl = {intervalos - 1})   |   N = {', '.join(_miles(n) for n in tamanios)}")
        print("Criterio: si p >= α no se rechaza H0; si p < α se rechaza H0.")

    def mostrar_configuracion(self, parametros: ParametrosLCG, muestra: Sequence[Observacion]) -> None:
        p = parametros
        self._titulo(f"CONFIGURACIÓN: {p.nombre}  [{p.clave}]")
        print(f"X(n+1) = ({p.a} · X(n) + {p.c}) mod {p.m}     X0 = {p.semilla}")
        print(f"\nPrimeros {len(muestra)} números generados:")
        self._tabla(("i", "X(i)", "U(i)"), [(o.i, o.x, f"{o.u:.10f}") for o in muestra])

    def mostrar_frecuencias(self, resultados: Sequence[ResultadoExperimento]) -> None:
        if not resultados:
            return
        print("\nPrueba Chi-cuadrado: frecuencias observadas (O) y esperadas (E) por intervalo")
        intervalos = resultados[0].chi_cuadrado.intervalos
        encabezados = ["Intervalo"] + [f"O (N={_miles(r.n)})" for r in resultados]
        filas = []
        for k, iv in enumerate(intervalos):
            filas.append([f"[{iv.inferior:.1f}, {iv.superior:.1f})"]
                         + [str(r.chi_cuadrado.intervalos[k].observada) for r in resultados])
        filas.append(["E (cada intervalo)"] + [f"{r.chi_cuadrado.intervalos[0].esperada:g}" for r in resultados])
        filas.append(["χ² = Σ (O-E)²/E"] + [f"{r.chi_cuadrado.estadistico:.4f}" for r in resultados])
        self._tabla(encabezados, filas)

    def mostrar_resumen(self, resultados: Sequence[ResultadoExperimento]) -> None:
        if not resultados:
            return
        chi0 = resultados[0].chi_cuadrado
        print(f"\nResumen de pruebas (χ² crítico gl={chi0.grados_libertad}: {chi0.valor_critico:.4f};"
              f"  D crítico con corrección de Stephens)")
        encabezados = ("N", "χ²", "p (χ²)", "Decisión χ²", "D (KS)", "D crítico", "p (KS)", "Decisión KS",
                       "π estimado", "Error π", "Tiempo (ms)")
        filas = [
            (_miles(r.n),
             f"{r.chi_cuadrado.estadistico:.4f}", _p(r.chi_cuadrado.valor_p), r.chi_cuadrado.decision,
             f"{r.kolmogorov_smirnov.estadistico:.6f}", f"{r.kolmogorov_smirnov.valor_critico:.6f}",
             _p(r.kolmogorov_smirnov.valor_p), r.kolmogorov_smirnov.decision,
             f"{r.pi.estimado:.6f}", f"{r.pi.error_absoluto:.6f}", f"{r.tiempos.total_ms:.2f}")
            for r in resultados
        ]
        self._tabla(encabezados, filas)

    def mostrar_comparacion(self, filas: Sequence[FilaComparacion]) -> None:
        self._titulo("COMPARACIÓN PYTHON vs JAVA (mismos parámetros)")
        if not filas:
            print("No hay resultados de Java para comparar. Ejecute primero la versión Java.")
            return
        encabezados = ("Configuración", "N", "¿Misma secuencia?", "π estimado", "Error",
                       "p χ² (Py | Java)", "p KS (Py | Java)", "Tiempo Python (ms)", "Tiempo Java (ms)", "Py/Java")
        datos = [
            (f.python.configuracion, _miles(f.python.n), "Sí" if f.coinciden else "NO",
             f"{f.python.pi_estimado:.6f}", f"{f.python.error_pi:.6f}",
             f"{_p(f.python.valor_p_chi)} | {_p(f.java.valor_p_chi)}",
             f"{_p(f.python.valor_p_ks)} | {_p(f.java.valor_p_ks)}",
             f"{f.python.tiempo_total_ms:.2f}", f"{f.java.tiempo_total_ms:.2f}", f"{f.razon_tiempos:.1f}x")
            for f in filas
        ]
        self._tabla(encabezados, datos)
        iguales = sum(f.coinciden for f in filas)
        print(f"Experimentos con resultados idénticos: {iguales} de {len(filas)}")

    def mostrar_mensaje(self, mensaje: str) -> None:
        print(mensaje)

    def mostrar_archivos(self, archivos: Sequence[Path]) -> None:
        self._titulo("ARCHIVOS GENERADOS")
        for ruta in archivos:
            print(f"  - {ruta}")
