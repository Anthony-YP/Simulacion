from __future__ import annotations

from collections.abc import Sequence
from pathlib import Path

import matplotlib

matplotlib.use("Agg")  # Sin ventana: solo se generan archivos
import matplotlib.pyplot as plt  # noqa: E402

from ..Models.resultados import FilaComparacion, ResultadoExperimento  # noqa: E402
from .contratos import VistaGraficos  # noqa: E402

PUNTOS_MAXIMOS_ECDF = 4000
COLOR_OBSERVADO = "#2b6cb0"
COLOR_TEORICO = "#c53030"
COLOR_JAVA = "#dd6b20"


class VistaGraficosMatplotlib(VistaGraficos):

    def __init__(self, carpeta: Path) -> None:
        self._carpeta = carpeta
        self._carpeta.mkdir(parents=True, exist_ok=True)

    def _guardar(self, figura, nombre: str, ajustar: bool = True) -> Path:
        ruta = self._carpeta / nombre
        if ajustar:
            figura.tight_layout()
        figura.savefig(ruta, dpi=120)
        plt.close(figura)
        return ruta

    def graficar_experimento(self, resultado: ResultadoExperimento) -> list[Path]:
        if not resultado.numeros:
            raise ValueError("El experimento no conservó los números generados.")
        return [self._histograma(resultado), self._distribucion_acumulada(resultado)]

    def _histograma(self, r: ResultadoExperimento) -> Path:
        chi = r.chi_cuadrado
        centros = [(iv.inferior + iv.superior) / 2 for iv in chi.intervalos]
        ancho = chi.intervalos[0].superior - chi.intervalos[0].inferior
        figura, eje = plt.subplots(figsize=(8, 4.5))
        eje.bar(centros, [iv.observada for iv in chi.intervalos], width=ancho * 0.9,
                color=COLOR_OBSERVADO, alpha=0.8, label="Frecuencia observada $O_i$")
        eje.axhline(chi.intervalos[0].esperada, color=COLOR_TEORICO, linestyle="--", linewidth=2,
                    label=f"Frecuencia esperada $E_i$ = {chi.intervalos[0].esperada:g}")
        eje.set_xticks([iv.inferior for iv in chi.intervalos] + [1.0])
        eje.set_xlabel("Intervalo de U")
        eje.set_ylabel("Frecuencia")
        eje.set_title(f"Chi-cuadrado — {r.parametros.nombre}, N = {r.n:,}\n"
                      f"χ² = {chi.estadistico:.4f}, gl = {chi.grados_libertad}, p = {chi.valor_p:.4f} → {chi.decision}")
        maximo = max(max(iv.observada for iv in chi.intervalos), chi.intervalos[0].esperada)
        eje.set_ylim(0, maximo * 1.25)  # Espacio libre para la leyenda sobre las barras
        eje.legend(loc="upper center", ncol=2)
        return self._guardar(figura, f"chi_cuadrado_{r.parametros.clave}_n{r.n}.png")

    def _distribucion_acumulada(self, r: ResultadoExperimento) -> Path:
        ks = r.kolmogorov_smirnov
        ordenados = sorted(r.numeros)
        n = len(ordenados)
        paso = max(1, n // PUNTOS_MAXIMOS_ECDF)  # Se submuestrea solo para dibujar
        xs = ordenados[::paso] + [ordenados[-1]]
        ys = [(i + 1) / n for i in range(0, n, paso)] + [1.0]

        figura, eje = plt.subplots(figsize=(8, 4.5))
        eje.step([0.0] + xs, [0.0] + ys, where="post", color=COLOR_OBSERVADO, linewidth=1.6,
                 label="$F_n(x)$ empírica")
        eje.plot([0, 1], [0, 1], color=COLOR_TEORICO, linestyle="--", linewidth=1.6, label="$F(x) = x$ teórica U(0,1)")
        x_d = ks.x_maxima_diferencia
        y_teorica = x_d
        y_empirica = y_teorica + ks.d_mas if ks.d_mas >= ks.d_menos else y_teorica - ks.d_menos
        eje.vlines(x_d, min(y_teorica, y_empirica), max(y_teorica, y_empirica), color="black", linewidth=2.5,
                   label=f"D = {ks.estadistico:.6f} en x = {x_d:.4f}")
        eje.set_xlim(0, 1)
        eje.set_ylim(0, 1.02)
        eje.set_xlabel("x")
        eje.set_ylabel("Probabilidad acumulada")
        eje.set_title(f"Kolmogorov-Smirnov — {r.parametros.nombre}, N = {r.n:,}\n"
                      f"D = {ks.estadistico:.6f}, D crítico = {ks.valor_critico:.6f}, p = {ks.valor_p:.4f} → {ks.decision}")
        eje.legend(loc="upper left")
        return self._guardar(figura, f"kolmogorov_smirnov_{r.parametros.clave}_n{r.n}.png")

    def graficar_resumen(self, resultados: Sequence[ResultadoExperimento]) -> list[Path]:
        figura, (eje_chi, eje_ks) = plt.subplots(1, 2, figsize=(12, 5), sharey=True)
        por_configuracion: dict[str, list[ResultadoExperimento]] = {}
        for r in resultados:
            por_configuracion.setdefault(r.parametros.nombre, []).append(r)
        for nombre, grupo in por_configuracion.items():
            ns = [r.n for r in grupo]
            eje_chi.plot(ns, [r.chi_cuadrado.valor_p for r in grupo], marker="o", label=nombre)
            eje_ks.plot(ns, [r.kolmogorov_smirnov.valor_p for r in grupo], marker="o", label=nombre)
        alfa = resultados[0].chi_cuadrado.alfa
        for eje, titulo in ((eje_chi, "Valor p — Chi-cuadrado"), (eje_ks, "Valor p — Kolmogorov-Smirnov")):
            eje.axhline(alfa, color=COLOR_TEORICO, linestyle="--", label=f"α = {alfa}")
            eje.set_xscale("log")
            eje.set_xlabel("N (cantidad de números)")
            eje.set_title(titulo)
            eje.grid(alpha=0.3)
        eje_chi.set_ylabel("Valor p")
        manejadores, etiquetas = eje_chi.get_legend_handles_labels()
        figura.legend(manejadores, etiquetas, loc="lower center", ncol=len(etiquetas), fontsize=9)
        figura.tight_layout(rect=(0, 0.08, 1, 1))
        return [self._guardar(figura, "resumen_valores_p.png", ajustar=False)]

    def graficar_comparacion(self, filas: Sequence[FilaComparacion]) -> list[Path]:
        if not filas:
            return []
        primera = filas[0].python.configuracion
        grupo = [f for f in filas if f.python.configuracion == primera]
        etiquetas = [f"{f.python.n:,}".replace(",", " ") for f in grupo]
        posiciones = range(len(grupo))
        figura, eje = plt.subplots(figsize=(8, 4.5))
        eje.bar([p - 0.2 for p in posiciones], [f.python.tiempo_total_ms for f in grupo], width=0.4,
                color=COLOR_OBSERVADO, label="Python")
        eje.bar([p + 0.2 for p in posiciones], [f.java.tiempo_total_ms for f in grupo], width=0.4,
                color=COLOR_JAVA, label="Java")
        for p, f in zip(posiciones, grupo):
            eje.annotate(f"{f.razon_tiempos:.1f}x", (p, max(f.python.tiempo_total_ms, f.java.tiempo_total_ms)),
                         ha="center", va="bottom", fontsize=9)
        eje.set_xticks(list(posiciones), etiquetas)
        eje.set_yscale("log")
        eje.set_xlabel("N")
        eje.set_ylabel("Tiempo total (ms, escala log)")
        eje.set_title(f"Tiempo de generación + pruebas — Python vs Java ({primera})")
        eje.legend()
        return [self._guardar(figura, "comparacion_tiempos_python_java.png")]
