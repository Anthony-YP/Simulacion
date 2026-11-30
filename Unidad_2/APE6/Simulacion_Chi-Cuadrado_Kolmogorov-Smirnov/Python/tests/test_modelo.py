"""Verificación del modelo: generador, funciones de distribución y pruebas de bondad de ajuste.

Ejecutar desde la carpeta Python:  python3 -m unittest discover -s tests -v
"""
from __future__ import annotations

import math
import unittest

from LCG.Models import funciones_estadisticas as fe
from LCG.Models.comparador import ComparadorImplementaciones
from LCG.Models.estimador_pi import EstimadorPi
from LCG.Models.generador import GeneradorCongruencialLineal
from LCG.Models.parametros_lcg import ParametrosLCG
from LCG.Models.pruebas_bondad_ajuste import PruebaChiCuadrado, PruebaKolmogorovSmirnov
from LCG.Models.resultados import FilaComparacion, RegistroResultado

try:
    from scipy import stats
except ImportError:  # SciPy es opcional: solo se usa como referencia independiente
    stats = None

NR = ParametrosLCG("nr", "Numerical Recipes", 1664525, 1013904223, 2**32, 12345)


class TestParametros(unittest.TestCase):

    def test_rechaza_parametros_invalidos(self):
        for a, c, m, x0 in ((0, 1, 10, 1), (3, 10, 10, 1), (3, 1, 10, 10), (3, 0, 10, 0), (3, 1, 0, 0)):
            with self.subTest(a=a, c=c, m=m, x0=x0), self.assertRaises(ValueError):
                ParametrosLCG("x", "x", a, c, m, x0)


class TestGenerador(unittest.TestCase):

    def test_formula_paso_a_paso(self):
        g = GeneradorCongruencialLineal(NR)
        x1 = (1664525 * 12345 + 1013904223) % 2**32
        obs = g.siguiente()
        self.assertEqual((obs.i, obs.x), (1, x1))
        self.assertEqual(obs.u, x1 / 2**32)

    def test_generar_rapido_equivale_a_siguiente(self):
        rapido = GeneradorCongruencialLineal(NR).generar(1000)
        lento = [o.u for o in GeneradorCongruencialLineal(NR).generar_observaciones(1000)]
        self.assertEqual(rapido, lento)

    def test_reiniciar_reproduce_la_secuencia(self):
        g = GeneradorCongruencialLineal(NR)
        primera = g.generar(50)
        g.reiniciar()
        self.assertEqual(primera, g.generar(50))

    def test_valores_en_intervalo_unitario(self):
        self.assertTrue(all(0.0 <= u < 1.0 for u in GeneradorCongruencialLineal(NR).generar(10_000)))


class TestFuncionesEstadisticas(unittest.TestCase):

    def test_ln_gamma(self):
        for x in (0.5, 1.0, 4.5, 10.0, 100.0):
            self.assertAlmostEqual(fe.ln_gamma(x), math.lgamma(x), places=9)

    def test_valor_critico_chi_cuadrado_tabla(self):
        self.assertAlmostEqual(fe.chi_cuadrado_critico(0.05, 9), 16.919, places=3)

    def test_valor_critico_ks_asintotico(self):
        # Para N grande, D_0.05 ≈ 1.358 / √N
        self.assertAlmostEqual(fe.ks_critico(0.05, 1_000_000) * 1000, 1.358, places=3)

    @unittest.skipIf(stats is None, "SciPy no está instalado")
    def test_valor_p_chi_cuadrado_contra_scipy(self):
        for x, gl in ((4.12, 9), (14.16, 9), (0.3, 9), (40.0, 9), (7.5, 3)):
            self.assertAlmostEqual(fe.chi_cuadrado_valor_p(x, gl), stats.chi2.sf(x, gl), places=9)

    @unittest.skipIf(stats is None, "SciPy no está instalado")
    def test_valor_p_kolmogorov_contra_scipy(self):
        for lam in (0.5, 0.8, 1.0, 1.36, 2.0):
            self.assertAlmostEqual(fe.kolmogorov_valor_p(lam), stats.kstwobign.sf(lam), places=7)


class TestPruebas(unittest.TestCase):

    def setUp(self):
        self.numeros = GeneradorCongruencialLineal(NR).generar(10_000)

    def test_chi_cuadrado_manual(self):
        r = PruebaChiCuadrado(10).aplicar([0.05, 0.15, 0.15, 0.95])
        self.assertEqual([iv.observada for iv in r.intervalos], [1, 2, 0, 0, 0, 0, 0, 0, 0, 1])
        esperado = (0.6**2 + 1.6**2 + 7 * 0.4**2 + 0.6**2) / 0.4
        self.assertAlmostEqual(r.estadistico, esperado)
        self.assertEqual(r.grados_libertad, 9)

    def test_ks_manual(self):
        r = PruebaKolmogorovSmirnov().aplicar([0.1, 0.2, 0.9])
        # D+ = max(1/3-0.1, 2/3-0.2, 1-0.9) ; D- = max(0.1, 0.2-1/3, 0.9-2/3)
        self.assertAlmostEqual(r.d_mas, 2 / 3 - 0.2)
        self.assertAlmostEqual(r.d_menos, 0.9 - 2 / 3)
        self.assertAlmostEqual(r.estadistico, 2 / 3 - 0.2)

    @unittest.skipIf(stats is None, "SciPy no está instalado")
    def test_estadisticos_contra_scipy(self):
        chi = PruebaChiCuadrado(10).aplicar(self.numeros)
        referencia = stats.chisquare([iv.observada for iv in chi.intervalos])
        self.assertAlmostEqual(chi.estadistico, referencia.statistic, places=9)
        self.assertAlmostEqual(chi.valor_p, referencia.pvalue, places=9)
        ks = PruebaKolmogorovSmirnov().aplicar(self.numeros)
        self.assertAlmostEqual(ks.estadistico, stats.kstest(self.numeros, "uniform").statistic, places=12)

    def test_decision_rechaza_secuencia_no_uniforme(self):
        sesgados = [u * u for u in self.numeros]  # Se concentran cerca de 0
        self.assertTrue(PruebaChiCuadrado().aplicar(sesgados).rechaza_h0)
        self.assertTrue(PruebaKolmogorovSmirnov().aplicar(sesgados).rechaza_h0)

    def test_lcg_bueno_no_se_rechaza(self):
        self.assertFalse(PruebaChiCuadrado().aplicar(self.numeros).rechaza_h0)
        self.assertFalse(PruebaKolmogorovSmirnov().aplicar(self.numeros).rechaza_h0)


class TestEstimadorPiYComparador(unittest.TestCase):

    def test_pi_con_puntos_conocidos(self):
        r = EstimadorPi().estimar([0.1, 0.1, 0.9, 0.9, 0.5, 0.5, 0.2])  # último número sin pareja
        self.assertEqual((r.puntos, r.dentro_circulo), (3, 2))
        self.assertAlmostEqual(r.estimado, 8 / 3)

    def test_comparador_empareja_y_detecta_diferencias(self):
        def registro(estado, chi=1.0):
            return RegistroResultado("nr", 10, estado, 5.0, chi, 0.5, "", 0.1, 0.5, "", 3.1, 0.04, 2.0)
        filas = ComparadorImplementaciones().comparar([registro(7)], [registro(7)])
        self.assertTrue(filas[0].coinciden)
        self.assertFalse(FilaComparacion(registro(7), registro(8)).coinciden)
        self.assertFalse(FilaComparacion(registro(7), registro(7, chi=1.1)).coinciden)


if __name__ == "__main__":
    unittest.main()
