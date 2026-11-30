"""Actividad 1"""
from __future__ import annotations

from abc import ABC, abstractmethod
from dataclasses import dataclass

from .parametros_lcg import ParametrosLCG


@dataclass(frozen=True)
class Observacion:
    """Un valor de la secuencia: posición i, estado entero X(i) y número U(i) en [0, 1)."""

    i: int
    x: int
    u: float


class GeneradorPseudoaleatorio(ABC):
    """Contrato de cualquier generador de números en [0, 1).

    Las pruebas estadísticas dependen de esta abstracción y no del LCG concreto
    (principio de inversión de dependencias).
    """

    @property
    @abstractmethod
    def estado(self) -> int:
        """Último estado entero generado (X(n))."""

    @abstractmethod
    def siguiente(self) -> Observacion:
        """Avanza un paso y devuelve la nueva observación."""

    @abstractmethod
    def reiniciar(self) -> None:
        """Vuelve a la semilla para reproducir la misma secuencia."""

    def generar(self, cantidad: int) -> list[float]:
        """Genera `cantidad` números U(i) consecutivos."""
        return [obs.u for obs in self.generar_observaciones(cantidad)]

    def generar_observaciones(self, cantidad: int) -> list[Observacion]:
        """Genera `cantidad` observaciones completas (i, X(i), U(i))."""
        if cantidad < 0:
            raise ValueError("La cantidad de números a generar no puede ser negativa.")
        return [self.siguiente() for _ in range(cantidad)]


class GeneradorCongruencialLineal(GeneradorPseudoaleatorio):
    """LCG mixto o multiplicativo: X(n+1) = (a * X(n) + c) mod m,  U(n) = X(n) / m."""

    def __init__(self, parametros: ParametrosLCG) -> None:
        self._p = parametros
        self._estado = parametros.semilla
        self._i = 0

    @property
    def parametros(self) -> ParametrosLCG:
        return self._p

    @property
    def estado(self) -> int:
        return self._estado

    def siguiente(self) -> Observacion:
        # Pasos 5 a 10 del algoritmo: multiplicar, sumar, residuo, normalizar y actualizar.
        self._estado = (self._p.a * self._estado + self._p.c) % self._p.m
        self._i += 1
        return Observacion(self._i, self._estado, self._estado / self._p.m)

    def generar(self, cantidad: int) -> list[float]:
        """Versión optimizada de `generar` para secuencias grandes (hasta 10^6 valores).

        Produce exactamente los mismos valores que llamar `siguiente()` repetidamente,
        pero evita crear un objeto Observacion por cada número.
        """
        if cantidad < 0:
            raise ValueError("La cantidad de números a generar no puede ser negativa.")
        a, c, m = self._p.a, self._p.c, self._p.m
        x = self._estado
        numeros = [0.0] * cantidad
        for k in range(cantidad):
            x = (a * x + c) % m
            numeros[k] = x / m
        self._estado = x
        self._i += cantidad
        return numeros

    def reiniciar(self) -> None:
        self._estado = self._p.semilla
        self._i = 0
