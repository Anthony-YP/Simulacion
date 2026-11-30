"""Valores de la práctica: tamaños de muestra, nivel de significancia y configuraciones del LCG.

Estos mismos valores están en `Java/LCG/Controllers/ConfiguracionSimulacion.java`.
"""
from __future__ import annotations

from dataclasses import dataclass, field

from ..Models.parametros_lcg import ParametrosLCG

SEMILLA_PRACTICA = 12345

CONFIGURACIONES_LCG: tuple[ParametrosLCG, ...] = (
    # Periodo completo m = 2^32 (cumple Hull-Dobell). Parámetros de Numerical Recipes.
    ParametrosLCG("nr", "LCG mixto (Numerical Recipes)", 1664525, 1013904223, 2**32, SEMILLA_PRACTICA),
    # Generador multiplicativo "estándar mínimo" de Park y Miller, m primo = 2^31 - 1.
    ParametrosLCG("minstd", "LCG multiplicativo (MINSTD)", 16807, 0, 2**31 - 1, SEMILLA_PRACTICA),
    # Período de solo 30 valores: está bien repartido entre los 10 intervalos, pero es muy discreto.
    ParametrosLCG("periodo_corto", "LCG período corto (m = 31)", 3, 0, 31, SEMILLA_PRACTICA % 31),
    # No cumple Hull-Dobell (a - 1 = 6 no es múltiplo de 4): período 32 de 128 posibles valores.
    ParametrosLCG("deficiente", "LCG deficiente (m = 128)", 7, 1, 128, SEMILLA_PRACTICA % 128),
)


@dataclass(frozen=True)
class ConfiguracionSimulacion:
    tamanios: tuple[int, ...] = (1_000, 10_000, 100_000, 1_000_000)
    alfa: float = 0.05
    intervalos: int = 10
    tamanio_muestra: int = 10  # Números que se muestran / guardan para comparar a simple vista
    generar_graficos: bool = True
    configuraciones: tuple[ParametrosLCG, ...] = field(default=CONFIGURACIONES_LCG)
