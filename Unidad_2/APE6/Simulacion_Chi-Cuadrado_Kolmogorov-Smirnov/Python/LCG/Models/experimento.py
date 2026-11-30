from __future__ import annotations

import time
from collections.abc import Callable

from .estimador_pi import EstimadorPi
from .generador import GeneradorPseudoaleatorio
from .parametros_lcg import ParametrosLCG
from .pruebas_bondad_ajuste import PruebaChiCuadrado, PruebaKolmogorovSmirnov
from .resultados import ResultadoExperimento, TiemposEjecucion

FabricaGenerador = Callable[[ParametrosLCG], GeneradorPseudoaleatorio]


def _milisegundos_desde(inicio: float) -> float:
    return (time.perf_counter() - inicio) * 1000.0


class EjecutorExperimento:
    """Coordina generador, pruebas y estimador de π, midiendo el tiempo de cada etapa.

    Recibe sus dependencias por el constructor (inyección de dependencias), por lo que
    puede usarse con otro generador o con otras instancias de las pruebas.
    """

    def __init__(
        self,
        fabrica_generador: FabricaGenerador,
        prueba_chi: PruebaChiCuadrado,
        prueba_ks: PruebaKolmogorovSmirnov,
        estimador_pi: EstimadorPi,
    ) -> None:
        self._fabrica = fabrica_generador
        self._chi = prueba_chi
        self._ks = prueba_ks
        self._pi = estimador_pi

    def ejecutar(self, parametros: ParametrosLCG, n: int, conservar_numeros: bool = False) -> ResultadoExperimento:
        generador = self._fabrica(parametros)

        inicio = time.perf_counter()
        numeros = generador.generar(n)
        t_generacion = _milisegundos_desde(inicio)

        inicio = time.perf_counter()
        chi = self._chi.aplicar(numeros)
        t_chi = _milisegundos_desde(inicio)

        inicio = time.perf_counter()
        ks = self._ks.aplicar(numeros)
        t_ks = _milisegundos_desde(inicio)

        inicio = time.perf_counter()
        pi = self._pi.estimar(numeros)
        t_pi = _milisegundos_desde(inicio)

        suma = 0.0
        for u in numeros:  # Suma secuencial (mismo orden que en Java) para comparar secuencias
            suma += u

        return ResultadoExperimento(
            parametros=parametros,
            n=n,
            ultimo_estado=generador.estado,
            suma=suma,
            chi_cuadrado=chi,
            kolmogorov_smirnov=ks,
            pi=pi,
            tiempos=TiemposEjecucion(t_generacion, t_chi, t_ks, t_pi),
            numeros=tuple(numeros) if conservar_numeros else (),
        )
