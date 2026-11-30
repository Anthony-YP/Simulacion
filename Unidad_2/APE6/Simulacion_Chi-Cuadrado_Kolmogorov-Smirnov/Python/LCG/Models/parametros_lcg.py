"""Parámetros del LCG"""
from __future__ import annotations

from dataclasses import dataclass


@dataclass(frozen=True)
class ParametrosLCG:
    """
    `clave` identifica la configuración en archivos y gráficas;
    `nombre` es la descripción que se muestra al usuario.
    """

    clave: str
    nombre: str
    a: int
    c: int
    m: int
    semilla: int

    def __post_init__(self) -> None:
        if self.m <= 0:
            raise ValueError("El módulo m debe ser mayor que 0.")
        if not 0 < self.a < self.m:
            raise ValueError("El multiplicador a debe cumplir 0 < a < m.")
        if not 0 <= self.c < self.m:
            raise ValueError("El incremento c debe cumplir 0 <= c < m.")
        if not 0 <= self.semilla < self.m:
            raise ValueError("La semilla debe cumplir 0 <= X0 < m.")
        if self.c == 0 and self.semilla == 0:
            raise ValueError("Con c = 0 la semilla no puede ser 0 (la secuencia sería siempre 0).")
