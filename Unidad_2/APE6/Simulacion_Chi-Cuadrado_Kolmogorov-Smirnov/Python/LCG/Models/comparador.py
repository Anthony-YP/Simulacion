"""Comparación de los resultados obtenidos por Python y por Java."""
from __future__ import annotations

from collections.abc import Sequence

from .resultados import FilaComparacion, RegistroResultado


class ComparadorImplementaciones:
    """Empareja experimentos por (configuración, N) y construye las filas de comparación."""

    def comparar(
        self, python: Sequence[RegistroResultado], java: Sequence[RegistroResultado]
    ) -> list[FilaComparacion]:
        por_clave = {(r.configuracion, r.n): r for r in java}
        return [
            FilaComparacion(python=r, java=por_clave[(r.configuracion, r.n)])
            for r in python
            if (r.configuracion, r.n) in por_clave
        ]
