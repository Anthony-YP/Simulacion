"""Estimación de π por Monte Carlo con la secuencia generada (columna de la tabla de la guía)."""
from __future__ import annotations

from collections.abc import Sequence

from .resultados import ResultadoPi


class EstimadorPi:
    """Usa pares consecutivos (U(2i-1), U(2i)) como puntos del cuadrado unitario.

    La proporción de puntos dentro del cuarto de círculo x² + y² <= 1 aproxima π/4.
    Con N números se forman N/2 puntos.
    """

    def estimar(self, numeros: Sequence[float]) -> ResultadoPi:
        puntos = len(numeros) // 2
        if puntos == 0:
            raise ValueError("Se necesitan al menos 2 números para estimar π.")
        dentro = 0
        for j in range(puntos):
            x = numeros[2 * j]
            y = numeros[2 * j + 1]
            if x * x + y * y <= 1.0:
                dentro += 1
        return ResultadoPi(puntos, dentro, 4.0 * dentro / puntos)
