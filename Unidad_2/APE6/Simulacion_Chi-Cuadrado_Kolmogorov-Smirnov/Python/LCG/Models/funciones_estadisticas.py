"""Funciones de distribución necesarias para obtener valores p y valores críticos.

Se implementan a mano (sin SciPy) con los mismos algoritmos que la versión Java,
para que ambas implementaciones produzcan los mismos resultados.
"""
from __future__ import annotations

import math

_COEFICIENTES_LANCZOS = (
    76.18009172947146, -86.50532032941677, 24.01409824083091,
    -1.231739572450155, 0.1208650973866179e-2, -0.5395239384953e-5,
)
_MAX_ITERACIONES = 500
_EPSILON = 3.0e-14
_MINIMO = 1.0e-300


def ln_gamma(x: float) -> float:
    """Logaritmo natural de la función Gamma (aproximación de Lanczos), x > 0."""
    if x <= 0:
        raise ValueError("ln_gamma está definida solo para x > 0.")
    y = x
    tmp = x + 5.5
    tmp -= (x + 0.5) * math.log(tmp)
    serie = 1.000000000190015
    for coeficiente in _COEFICIENTES_LANCZOS:
        y += 1.0
        serie += coeficiente / y
    return -tmp + math.log(2.5066282746310005 * serie / x)


def _gamma_p_serie(a: float, x: float) -> float:
    """P(a, x) mediante su desarrollo en serie (converge rápido si x < a + 1)."""
    suma = termino = 1.0 / a
    ap = a
    for _ in range(_MAX_ITERACIONES):
        ap += 1.0
        termino *= x / ap
        suma += termino
        if abs(termino) < abs(suma) * _EPSILON:
            break
    return suma * math.exp(-x + a * math.log(x) - ln_gamma(a))


def _gamma_q_fraccion_continua(a: float, x: float) -> float:
    """Q(a, x) mediante fracción continua de Lentz (converge rápido si x >= a + 1)."""
    b = x + 1.0 - a
    c = 1.0 / _MINIMO
    d = 1.0 / b
    h = d
    for i in range(1, _MAX_ITERACIONES + 1):
        an = -i * (i - a)
        b += 2.0
        d = an * d + b
        if abs(d) < _MINIMO:
            d = _MINIMO
        c = b + an / c
        if abs(c) < _MINIMO:
            c = _MINIMO
        d = 1.0 / d
        delta = d * c
        h *= delta
        if abs(delta - 1.0) < _EPSILON:
            break
    return math.exp(-x + a * math.log(x) - ln_gamma(a)) * h


def gamma_q(a: float, x: float) -> float:
    """Función Gamma incompleta regularizada superior Q(a, x) = 1 - P(a, x)."""
    if x < 0 or a <= 0:
        raise ValueError("gamma_q requiere x >= 0 y a > 0.")
    if x == 0:
        return 1.0
    if x < a + 1.0:
        return 1.0 - _gamma_p_serie(a, x)
    return _gamma_q_fraccion_continua(a, x)


def chi_cuadrado_valor_p(estadistico: float, grados_libertad: int) -> float:
    """P(X² >= estadistico) para una Chi-cuadrado con `grados_libertad` g.l."""
    return gamma_q(grados_libertad / 2.0, estadistico / 2.0)


def kolmogorov_valor_p(lam: float) -> float:
    """Q_KS(λ) = 2 Σ (-1)^(j-1) e^(-2 j² λ²): cola de la distribución de Kolmogorov."""
    a2 = -2.0 * lam * lam
    signo = 2.0
    suma = 0.0
    termino_anterior = 0.0
    for j in range(1, 101):
        termino = signo * math.exp(a2 * j * j)
        suma += termino
        if abs(termino) <= 0.001 * termino_anterior or abs(termino) <= 1.0e-8 * suma:
            return min(max(suma, 0.0), 1.0)
        signo = -signo
        termino_anterior = abs(termino)
    return 1.0  # La serie no converge para λ muy pequeño: el valor p tiende a 1.


def lambda_ks(estadistico_d: float, n: int) -> float:
    """Convierte D en λ con la corrección de Stephens: λ = (√n + 0.12 + 0.11/√n)·D."""
    raiz = math.sqrt(n)
    return (raiz + 0.12 + 0.11 / raiz) * estadistico_d


def ks_valor_p(estadistico_d: float, n: int) -> float:
    """Valor p aproximado de la prueba KS de una muestra con tamaño n."""
    return kolmogorov_valor_p(lambda_ks(estadistico_d, n))


def _invertir_decreciente(funcion, objetivo: float, bajo: float, alto: float) -> float:
    """Busca por bisección el x tal que funcion(x) = objetivo, con funcion decreciente."""
    for _ in range(200):
        medio = (bajo + alto) / 2.0
        if funcion(medio) > objetivo:
            bajo = medio
        else:
            alto = medio
    return (bajo + alto) / 2.0


def chi_cuadrado_critico(alfa: float, grados_libertad: int) -> float:
    """Valor x tal que P(X² >= x) = alfa (cuantil 1 - alfa)."""
    return _invertir_decreciente(
        lambda x: chi_cuadrado_valor_p(x, grados_libertad), alfa, 0.0, 1000.0 + 100.0 * grados_libertad
    )


def ks_critico(alfa: float, n: int) -> float:
    """Valor D_alfa tal que P(D >= D_alfa) = alfa para una muestra de tamaño n."""
    lam = _invertir_decreciente(kolmogorov_valor_p, alfa, 0.0, 10.0)
    raiz = math.sqrt(n)
    return lam / (raiz + 0.12 + 0.11 / raiz)
