"""Pruebas de bondad de ajuste contra la distribución U(0, 1).

H0: X ~ U(0, 1)      H1: X no sigue U(0, 1)
"""
from __future__ import annotations

from abc import ABC, abstractmethod
from collections.abc import Sequence

from . import funciones_estadisticas as fe
from .resultados import Intervalo, ResultadoChiCuadrado, ResultadoKolmogorovSmirnov, ResultadoPrueba


class PruebaBondadAjuste(ABC):
    """Contrato común de las pruebas de uniformidad."""

    def __init__(self, alfa: float = 0.05) -> None:
        if not 0 < alfa < 1:
            raise ValueError("El nivel de significancia debe estar entre 0 y 1.")
        self._alfa = alfa

    @property
    def alfa(self) -> float:
        return self._alfa

    @property
    @abstractmethod
    def nombre(self) -> str:
        """Nombre de la prueba para mostrar al usuario."""

    @abstractmethod
    def aplicar(self, numeros: Sequence[float]) -> ResultadoPrueba:
        """Aplica la prueba a la secuencia y devuelve estadístico, valor p y decisión."""


class PruebaChiCuadrado(PruebaBondadAjuste):
    """Prueba Chi-cuadrado con k subintervalos de igual amplitud (Algoritmo 2)."""

    def __init__(self, intervalos: int = 10, alfa: float = 0.05) -> None:
        super().__init__(alfa)
        if intervalos < 2:
            raise ValueError("Se necesitan al menos 2 intervalos.")
        self._k = intervalos

    @property
    def nombre(self) -> str:
        return "Chi-cuadrado"

    def aplicar(self, numeros: Sequence[float]) -> ResultadoChiCuadrado:
        n = len(numeros)
        if n == 0:
            raise ValueError("La secuencia está vacía.")
        k = self._k
        esperada = n / k                      # Paso 4: E_i = N / k
        observadas = [0] * k
        for u in numeros:                     # Pasos 5 y 6: contar cada número en su intervalo
            observadas[min(int(u * k), k - 1)] += 1

        intervalos = tuple(
            Intervalo(i + 1, i / k, (i + 1) / k, observadas[i], esperada) for i in range(k)
        )
        chi2 = 0.0                            # Pasos 7 y 8: Σ (O - E)² / E
        for intervalo in intervalos:
            chi2 += intervalo.contribucion

        gl = k - 1                            # Paso 9
        return ResultadoChiCuadrado(          # Pasos 10 a 13
            nombre=self.nombre,
            n=n,
            estadistico=chi2,
            valor_critico=fe.chi_cuadrado_critico(self.alfa, gl),
            valor_p=fe.chi_cuadrado_valor_p(chi2, gl),
            alfa=self.alfa,
            grados_libertad=gl,
            intervalos=intervalos,
        )


class PruebaKolmogorovSmirnov(PruebaBondadAjuste):
    """Prueba Kolmogorov-Smirnov de una muestra contra F(x) = x en [0, 1]."""

    @property
    def nombre(self) -> str:
        return "Kolmogorov-Smirnov"

    def aplicar(self, numeros: Sequence[float]) -> ResultadoKolmogorovSmirnov:
        n = len(numeros)
        if n == 0:
            raise ValueError("La secuencia está vacía.")
        ordenados = sorted(numeros)           # Paso 2

        d_mas = d_menos = 0.0                 # Paso 4
        x_d_mas = x_d_menos = ordenados[0]
        for i, u in enumerate(ordenados, start=1):   # Pasos 5 y 6
            f_teorica = u                     # F(x) = x para U(0, 1)
            positiva = i / n - f_teorica      # Fn(x) - F(x) justo en el salto
            negativa = f_teorica - (i - 1) / n  # F(x) - Fn(x) justo antes del salto
            if positiva > d_mas:
                d_mas, x_d_mas = positiva, u
            if negativa > d_menos:
                d_menos, x_d_menos = negativa, u

        d = max(d_mas, d_menos)               # Pasos 7 y 8
        return ResultadoKolmogorovSmirnov(    # Pasos 9 a 12
            nombre=self.nombre,
            n=n,
            estadistico=d,
            valor_critico=fe.ks_critico(self.alfa, n),
            valor_p=fe.ks_valor_p(d, n),
            alfa=self.alfa,
            d_mas=d_mas,
            d_menos=d_menos,
            x_maxima_diferencia=x_d_mas if d_mas >= d_menos else x_d_menos,
        )
