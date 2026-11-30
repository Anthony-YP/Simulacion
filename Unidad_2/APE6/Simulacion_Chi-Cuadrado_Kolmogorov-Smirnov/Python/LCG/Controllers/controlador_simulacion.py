"""Controlador: ejecuta las etapas de la práctica pidiendo datos al modelo y entregándolos a las vistas."""
from __future__ import annotations

from dataclasses import replace
from pathlib import Path

from ..Models.comparador import ComparadorImplementaciones
from ..Models.experimento import EjecutorExperimento, FabricaGenerador
from ..Models.generador import Observacion
from ..Models.parametros_lcg import ParametrosLCG
from ..Models.repositorio_csv import RepositorioResultados
from ..Models.resultados import ResultadoExperimento
from ..VIews.contratos import VistaGraficos, VistaResultados
from .configuracion import ConfiguracionSimulacion


class ControladorSimulacion:

    def __init__(
        self,
        configuracion: ConfiguracionSimulacion,
        fabrica_generador: FabricaGenerador,
        ejecutor: EjecutorExperimento,
        repositorio: RepositorioResultados,
        comparador: ComparadorImplementaciones,
        vista: VistaResultados,
        graficos: VistaGraficos,
        resultados_otro_lenguaje: Path,
    ) -> None:
        self._config = configuracion
        self._fabrica = fabrica_generador
        self._ejecutor = ejecutor
        self._repositorio = repositorio
        self._comparador = comparador
        self._vista = vista
        self._graficos = graficos
        self._ruta_otro_lenguaje = resultados_otro_lenguaje
        self._archivos: list[Path] = []

    def ejecutar(self) -> list[ResultadoExperimento]:
        cfg = self._config
        self._vista.mostrar_encabezado(cfg.alfa, cfg.intervalos, cfg.tamanios)

        resultados: list[ResultadoExperimento] = []
        muestras: dict[ParametrosLCG, list[Observacion]] = {}
        for parametros in cfg.configuraciones:
            muestras[parametros] = self._fabrica(parametros).generar_observaciones(cfg.tamanio_muestra)
            self._vista.mostrar_configuracion(parametros, muestras[parametros])
            resultados.extend(self._experimentar_configuracion(parametros))

        ruta_resultados = self._repositorio.guardar_resultados(resultados)
        self._archivos += [
            ruta_resultados,
            self._repositorio.guardar_frecuencias(resultados),
            self._repositorio.guardar_muestra(muestras),
        ]
        if cfg.generar_graficos:
            self._archivos += self._graficos.graficar_resumen(resultados)

        self._comparar_con_otro_lenguaje(ruta_resultados)
        self._vista.mostrar_archivos(self._archivos)
        return resultados

    def _experimentar_configuracion(self, parametros: ParametrosLCG) -> list[ResultadoExperimento]:
        grupo = []
        for n in self._config.tamanios:
            resultado = self._ejecutor.ejecutar(parametros, n, conservar_numeros=self._config.generar_graficos)
            if self._config.generar_graficos:
                self._archivos += self._graficos.graficar_experimento(resultado)
            grupo.append(replace(resultado, numeros=()))  # Libera la secuencia de memoria
        self._vista.mostrar_frecuencias(grupo)
        self._vista.mostrar_resumen(grupo)
        return grupo

    def _comparar_con_otro_lenguaje(self, ruta_propios: Path) -> None:
        if not self._ruta_otro_lenguaje.exists():
            self._vista.mostrar_comparacion([])
            return
        propios = self._repositorio.leer_resultados(ruta_propios)
        ajenos = self._repositorio.leer_resultados(self._ruta_otro_lenguaje)
        filas = self._comparador.comparar(propios, ajenos)
        self._vista.mostrar_comparacion(filas)
        self._archivos.append(self._repositorio.guardar_comparacion(filas))
        if self._config.generar_graficos:
            self._archivos += self._graficos.graficar_comparacion(filas)
