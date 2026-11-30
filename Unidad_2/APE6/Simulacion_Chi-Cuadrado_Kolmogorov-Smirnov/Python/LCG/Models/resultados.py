from __future__ import annotations

import math
from dataclasses import dataclass

from .parametros_lcg import ParametrosLCG


@dataclass(frozen=True)
class ResultadoPrueba:
    """Datos comunes a cualquier prueba de bondad de ajuste."""

    nombre: str
    n: int
    estadistico: float
    valor_critico: float
    valor_p: float
    alfa: float

    @property
    def rechaza_h0(self) -> bool:
        """Criterio de decisión de la guía: se rechaza H0 si p < alfa."""
        return self.valor_p < self.alfa

    @property
    def decision(self) -> str:
        return "Se rechaza H0" if self.rechaza_h0 else "No se rechaza H0"


@dataclass(frozen=True)
class Intervalo:
    """Subintervalo [inferior, superior) con sus frecuencias observada y esperada."""

    indice: int
    inferior: float
    superior: float
    observada: int
    esperada: float

    @property
    def contribucion(self) -> float:
        """Aporte (O - E)² / E del intervalo al estadístico Chi-cuadrado."""
        diferencia = self.observada - self.esperada
        return diferencia * diferencia / self.esperada


@dataclass(frozen=True)
class ResultadoChiCuadrado(ResultadoPrueba):
    grados_libertad: int
    intervalos: tuple[Intervalo, ...]


@dataclass(frozen=True)
class ResultadoKolmogorovSmirnov(ResultadoPrueba):
    d_mas: float
    d_menos: float
    x_maxima_diferencia: float  # Valor de x donde |Fn(x) - F(x)| es máxima


@dataclass(frozen=True)
class ResultadoPi:
    """Estimación de π por Monte Carlo usando pares consecutivos de la secuencia."""

    puntos: int
    dentro_circulo: int
    estimado: float

    @property
    def error_absoluto(self) -> float:
        return abs(self.estimado - math.pi)


@dataclass(frozen=True)
class TiemposEjecucion:
    """Tiempos en milisegundos de cada etapa de un experimento."""

    generacion_ms: float
    chi_cuadrado_ms: float
    kolmogorov_smirnov_ms: float
    pi_ms: float

    @property
    def total_ms(self) -> float:
        return self.generacion_ms + self.chi_cuadrado_ms + self.kolmogorov_smirnov_ms + self.pi_ms


@dataclass(frozen=True)
class ResultadoExperimento:
    """Resultado completo de generar N números con una configuración y validarlos."""

    parametros: ParametrosLCG
    n: int
    ultimo_estado: int    # X(N): permite verificar que Java y Python generan la misma secuencia
    suma: float           # Σ U(i): segunda verificación de igualdad de secuencias
    chi_cuadrado: ResultadoChiCuadrado
    kolmogorov_smirnov: ResultadoKolmogorovSmirnov
    pi: ResultadoPi
    tiempos: TiemposEjecucion
    numeros: tuple[float, ...] = ()  # Secuencia completa (solo en memoria, para las gráficas)


@dataclass(frozen=True)
class RegistroResultado:
    """Fila de resultados tal como se guarda en / se lee de un CSV (independiente del lenguaje)."""

    configuracion: str
    n: int
    ultimo_estado: int
    suma: float
    chi_cuadrado: float
    valor_p_chi: float
    decision_chi: str
    d_ks: float
    valor_p_ks: float
    decision_ks: str
    pi_estimado: float
    error_pi: float
    tiempo_total_ms: float


@dataclass(frozen=True)
class FilaComparacion:
    """Comparación de un mismo experimento ejecutado en Python y en Java."""

    python: RegistroResultado
    java: RegistroResultado
    tolerancia: float = 1e-9

    def _iguales(self, x: float, y: float) -> bool:
        return abs(x - y) <= self.tolerancia * max(1.0, abs(x), abs(y))

    @property
    def misma_secuencia(self) -> bool:
        return self.python.ultimo_estado == self.java.ultimo_estado and self._iguales(
            self.python.suma, self.java.suma
        )

    @property
    def mismos_estadisticos(self) -> bool:
        p, j = self.python, self.java
        return (
            self._iguales(p.chi_cuadrado, j.chi_cuadrado)
            and self._iguales(p.valor_p_chi, j.valor_p_chi)
            and self._iguales(p.d_ks, j.d_ks)
            and self._iguales(p.valor_p_ks, j.valor_p_ks)
            and self._iguales(p.pi_estimado, j.pi_estimado)
        )

    @property
    def coinciden(self) -> bool:
        return self.misma_secuencia and self.mismos_estadisticos

    @property
    def razon_tiempos(self) -> float:
        """Cuántas veces más tarda Python que Java."""
        return self.python.tiempo_total_ms / self.java.tiempo_total_ms if self.java.tiempo_total_ms else float("inf")
