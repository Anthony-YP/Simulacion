"""
Uso:
    python3 main.py                        # Práctica completa (N = 1 000 ... 1 000 000)
    python3 main.py --tamanios 1000 10000  # Solo algunos tamaños
    python3 main.py --sin-graficos         # Más rápido: solo tablas y CSV
"""
from __future__ import annotations

import argparse
from dataclasses import replace
from pathlib import Path

from LCG.Controllers.configuracion import ConfiguracionSimulacion
from LCG.Controllers.controlador_simulacion import ControladorSimulacion
from LCG.Models.comparador import ComparadorImplementaciones
from LCG.Models.estimador_pi import EstimadorPi
from LCG.Models.experimento import EjecutorExperimento
from LCG.Models.generador import GeneradorCongruencialLineal
from LCG.Models.pruebas_bondad_ajuste import PruebaChiCuadrado, PruebaKolmogorovSmirnov
from LCG.Models.repositorio_csv import RepositorioCSV
from LCG.VIews.vista_consola import VistaConsola
from LCG.VIews.vista_graficos import VistaGraficosMatplotlib

DIRECTORIO = Path(__file__).resolve().parent
CARPETA_RESULTADOS = DIRECTORIO / "Resultados"
RESULTADOS_JAVA = DIRECTORIO.parent / "Java" / "Resultados" / "resultados_java.csv"


def leer_argumentos() -> argparse.Namespace:
    lector = argparse.ArgumentParser(description="Validación de números pseudoaleatorios con Chi-cuadrado y KS.")
    lector.add_argument("--tamanios", type=int, nargs="+", help="Valores de N a evaluar.")
    lector.add_argument("--alfa", type=float, help="Nivel de significancia (por defecto 0.05).")
    lector.add_argument("--intervalos", type=int, help="Intervalos k de la prueba Chi-cuadrado (por defecto 10).")
    lector.add_argument("--sin-graficos", action="store_true", help="No genera las imágenes PNG.")
    return lector.parse_args()


def crear_configuracion(args: argparse.Namespace) -> ConfiguracionSimulacion:
    config = ConfiguracionSimulacion()
    cambios = {}
    if args.tamanios:
        if any(n < 2 for n in args.tamanios):
            raise SystemExit("Error: cada N debe ser al menos 2.")
        cambios["tamanios"] = tuple(args.tamanios)
    if args.alfa is not None:
        cambios["alfa"] = args.alfa
    if args.intervalos is not None:
        cambios["intervalos"] = args.intervalos
    if args.sin_graficos:
        cambios["generar_graficos"] = False
    return replace(config, **cambios)


def main() -> None:
    config = crear_configuracion(leer_argumentos())
    ejecutor = EjecutorExperimento(
        fabrica_generador=GeneradorCongruencialLineal,
        prueba_chi=PruebaChiCuadrado(config.intervalos, config.alfa),
        prueba_ks=PruebaKolmogorovSmirnov(config.alfa),
        estimador_pi=EstimadorPi(),
    )
    controlador = ControladorSimulacion(
        configuracion=config,
        fabrica_generador=GeneradorCongruencialLineal,
        ejecutor=ejecutor,
        repositorio=RepositorioCSV(CARPETA_RESULTADOS, "python"),
        comparador=ComparadorImplementaciones(),
        vista=VistaConsola(),
        graficos=VistaGraficosMatplotlib(CARPETA_RESULTADOS),
        resultados_otro_lenguaje=RESULTADOS_JAVA,
    )
    controlador.ejecutar()


if __name__ == "__main__":
    main()
