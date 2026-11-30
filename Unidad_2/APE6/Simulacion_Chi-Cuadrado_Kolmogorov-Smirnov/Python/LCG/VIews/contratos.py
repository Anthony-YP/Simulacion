from __future__ import annotations

from abc import ABC, abstractmethod
from collections.abc import Sequence
from pathlib import Path

from ..Models.generador import Observacion
from ..Models.parametros_lcg import ParametrosLCG
from ..Models.resultados import FilaComparacion, ResultadoExperimento


class VistaResultados(ABC):
    """Presentación textual de la simulación."""

    @abstractmethod
    def mostrar_encabezado(self, alfa: float, intervalos: int, tamanios: Sequence[int]) -> None: ...

    @abstractmethod
    def mostrar_configuracion(self, parametros: ParametrosLCG, muestra: Sequence[Observacion]) -> None: ...

    @abstractmethod
    def mostrar_frecuencias(self, resultados: Sequence[ResultadoExperimento]) -> None: ...

    @abstractmethod
    def mostrar_resumen(self, resultados: Sequence[ResultadoExperimento]) -> None: ...

    @abstractmethod
    def mostrar_comparacion(self, filas: Sequence[FilaComparacion]) -> None: ...

    @abstractmethod
    def mostrar_mensaje(self, mensaje: str) -> None: ...

    @abstractmethod
    def mostrar_archivos(self, archivos: Sequence[Path]) -> None: ...


class VistaGraficos(ABC):
    """Representación gráfica de los resultados."""

    @abstractmethod
    def graficar_experimento(self, resultado: ResultadoExperimento) -> list[Path]:
        """Histograma (Chi-cuadrado) y distribución acumulada empírica vs teórica (KS)."""

    @abstractmethod
    def graficar_resumen(self, resultados: Sequence[ResultadoExperimento]) -> list[Path]:
        """Valores p frente a N para todas las configuraciones."""

    @abstractmethod
    def graficar_comparacion(self, filas: Sequence[FilaComparacion]) -> list[Path]:
        """Tiempos de ejecución de Python frente a Java."""
