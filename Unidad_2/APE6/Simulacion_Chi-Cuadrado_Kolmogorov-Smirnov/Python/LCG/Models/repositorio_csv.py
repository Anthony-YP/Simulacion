from __future__ import annotations

import csv
from abc import ABC, abstractmethod
from collections.abc import Iterable, Sequence
from pathlib import Path

from .generador import Observacion
from .parametros_lcg import ParametrosLCG
from .resultados import FilaComparacion, RegistroResultado, ResultadoExperimento

COLUMNAS_RESULTADOS = (
    "configuracion", "a", "c", "m", "semilla", "n", "ultimo_estado", "suma",
    "chi_cuadrado", "gl", "chi_critico", "valor_p_chi", "decision_chi",
    "d_ks", "d_mas", "d_menos", "ks_critico", "valor_p_ks", "decision_ks",
    "pi_estimado", "error_pi",
    "tiempo_generacion_ms", "tiempo_chi_ms", "tiempo_ks_ms", "tiempo_pi_ms", "tiempo_total_ms",
)


class RepositorioResultados(ABC):
    """Contrato para guardar y recuperar resultados (permite cambiar CSV por otra fuente)."""

    @abstractmethod
    def guardar_resultados(self, resultados: Sequence[ResultadoExperimento]) -> Path: ...

    @abstractmethod
    def guardar_frecuencias(self, resultados: Sequence[ResultadoExperimento]) -> Path: ...

    @abstractmethod
    def guardar_muestra(self, muestras: dict[ParametrosLCG, list[Observacion]]) -> Path: ...

    @abstractmethod
    def guardar_comparacion(self, filas: Sequence[FilaComparacion]) -> Path: ...

    @abstractmethod
    def leer_resultados(self, archivo: Path) -> list[RegistroResultado]: ...


class RepositorioCSV(RepositorioResultados):
    """Escribe los archivos `*_<lenguaje>.csv` en la carpeta de resultados."""

    def __init__(self, carpeta: Path, lenguaje: str) -> None:
        self._carpeta = carpeta
        self._lenguaje = lenguaje
        self._carpeta.mkdir(parents=True, exist_ok=True)

    def ruta(self, nombre: str) -> Path:
        return self._carpeta / nombre

    @staticmethod
    def _escribir(ruta: Path, encabezado: Iterable[str], filas: Iterable[Iterable[object]]) -> Path:
        with ruta.open("w", newline="", encoding="utf-8") as archivo:
            escritor = csv.writer(archivo)
            escritor.writerow(encabezado)
            escritor.writerows(filas)
        return ruta

    def guardar_resultados(self, resultados: Sequence[ResultadoExperimento]) -> Path:
        filas = []
        for r in resultados:
            p, chi, ks, t = r.parametros, r.chi_cuadrado, r.kolmogorov_smirnov, r.tiempos
            filas.append((
                p.clave, p.a, p.c, p.m, p.semilla, r.n, r.ultimo_estado, repr(r.suma),
                repr(chi.estadistico), chi.grados_libertad, repr(chi.valor_critico), repr(chi.valor_p), chi.decision,
                repr(ks.estadistico), repr(ks.d_mas), repr(ks.d_menos), repr(ks.valor_critico), repr(ks.valor_p),
                ks.decision, repr(r.pi.estimado), repr(r.pi.error_absoluto),
                f"{t.generacion_ms:.3f}", f"{t.chi_cuadrado_ms:.3f}", f"{t.kolmogorov_smirnov_ms:.3f}",
                f"{t.pi_ms:.3f}", f"{t.total_ms:.3f}",
            ))
        return self._escribir(self.ruta(f"resultados_{self._lenguaje}.csv"), COLUMNAS_RESULTADOS, filas)

    def guardar_frecuencias(self, resultados: Sequence[ResultadoExperimento]) -> Path:
        filas = [
            (r.parametros.clave, r.n, iv.indice, repr(iv.inferior), repr(iv.superior),
             iv.observada, repr(iv.esperada), repr(iv.contribucion))
            for r in resultados
            for iv in r.chi_cuadrado.intervalos
        ]
        encabezado = ("configuracion", "n", "intervalo", "limite_inferior", "limite_superior",
                      "frecuencia_observada", "frecuencia_esperada", "contribucion_chi")
        return self._escribir(self.ruta(f"frecuencias_{self._lenguaje}.csv"), encabezado, filas)

    def guardar_muestra(self, muestras: dict[ParametrosLCG, list[Observacion]]) -> Path:
        filas = [(p.clave, o.i, o.x, repr(o.u)) for p, observaciones in muestras.items() for o in observaciones]
        return self._escribir(self.ruta(f"muestra_{self._lenguaje}.csv"), ("configuracion", "i", "x", "u"), filas)

    def guardar_comparacion(self, filas: Sequence[FilaComparacion]) -> Path:
        encabezado = (
            "configuracion", "n", "misma_secuencia",
            "chi_python", "chi_java", "p_chi_python", "p_chi_java",
            "d_python", "d_java", "p_ks_python", "p_ks_java",
            "pi_python", "pi_java", "error_pi",
            "tiempo_python_ms", "tiempo_java_ms", "razon_python_java",
        )
        datos = [
            (f.python.configuracion, f.python.n, "si" if f.coinciden else "no",
             repr(f.python.chi_cuadrado), repr(f.java.chi_cuadrado),
             repr(f.python.valor_p_chi), repr(f.java.valor_p_chi),
             repr(f.python.d_ks), repr(f.java.d_ks),
             repr(f.python.valor_p_ks), repr(f.java.valor_p_ks),
             repr(f.python.pi_estimado), repr(f.java.pi_estimado), repr(f.python.error_pi),
             f"{f.python.tiempo_total_ms:.3f}", f"{f.java.tiempo_total_ms:.3f}", f"{f.razon_tiempos:.2f}")
            for f in filas
        ]
        return self._escribir(self.ruta("comparacion_python_java.csv"), encabezado, datos)

    def leer_resultados(self, archivo: Path) -> list[RegistroResultado]:
        with archivo.open(newline="", encoding="utf-8") as entrada:
            return [
                RegistroResultado(
                    configuracion=fila["configuracion"],
                    n=int(fila["n"]),
                    ultimo_estado=int(fila["ultimo_estado"]),
                    suma=float(fila["suma"]),
                    chi_cuadrado=float(fila["chi_cuadrado"]),
                    valor_p_chi=float(fila["valor_p_chi"]),
                    decision_chi=fila["decision_chi"],
                    d_ks=float(fila["d_ks"]),
                    valor_p_ks=float(fila["valor_p_ks"]),
                    decision_ks=fila["decision_ks"],
                    pi_estimado=float(fila["pi_estimado"]),
                    error_pi=float(fila["error_pi"]),
                    tiempo_total_ms=float(fila["tiempo_total_ms"]),
                )
                for fila in csv.DictReader(entrada)
            ]
