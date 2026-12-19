package uva.poo.practica2.test;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import uva.poo.practica2.Avion;
import uva.poo.practica2.AvionRegional;

/**
 * Pruebas unitarias de la clase AvionRegional.
 * 
 * @author pablmer
 * @author seraran
 */
public class AvionRegionalTest {
	private static final String MATRICULA = "EC-REG";
	private static final String MODELO_ATR = "ATR 72";
	private static final double ERROR_ADMISIBLE = 0.001;
	
	private AvionRegional avion;

	@Before
	public void setUp() {
		avion = new AvionRegional(MATRICULA, "CRJ-900", 10, 70, 2000.0, 100, 2100.0);
	}

	@Test
	public void testEstadoInicialPlazasPrimeraEsCero() {
		assertEquals(0, avion.getPlazasPrimera());
	}

	@Test
	public void testEstadoInicialPlazasBusinessYTurista() {
		assertEquals(10, avion.getPlazasBusiness());
		assertEquals(70, avion.getPlazasTurista());
		assertEquals(80, avion.getPlazasTotales());
		assertEquals(80, avion.getCapacidadMaximaPasajeros());
	}

	@Test
	public void testEstadoInicialEquipajeYPista() {
		assertEquals(2000.0, avion.getEquipajeMaxKg(), ERROR_ADMISIBLE);
		assertEquals(100, avion.getMaxMaletas());
		assertEquals(2100.0, avion.getLongitudPistaNecesaria(), ERROR_ADMISIBLE);
	}

	@Test
	public void testInicializacionValidaValoresLimiteInferioresAvlInf() {
		AvionRegional minimo = new AvionRegional("EC-MIN", "Cessna", 0, 1, 0.1, 0, 100.0);
		assertEquals(1, minimo.getPlazasTotales());
		assertEquals(0, minimo.getMaxMaletas());
	}

	@Test
	public void testInicializacionValidaValoresLimiteSuperioresAvlSup() {
		AvionRegional maximo = new AvionRegional("EC-MAX", "Embraer 190", 20, 80,
				AvionRegional.EQUIPAJE_MAXIMO_KG, AvionRegional.MAX_MALETAS_PERMITIDAS, 2999.9);
		assertEquals(100, maximo.getCapacidadMaximaPasajeros());
		assertEquals(3000.0, maximo.getEquipajeMaxKg(), ERROR_ADMISIBLE);
		assertEquals(150, maximo.getMaxMaletas());
		assertEquals(2999.9, maximo.getLongitudPistaNecesaria(), ERROR_ADMISIBLE);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaMatriculaNula() {
		@SuppressWarnings("unused")
		AvionRegional a = new AvionRegional(null, "CRJ", 10, 50, 1000.0, 50, 2000.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaMatriculaVacia() {
		@SuppressWarnings("unused")
		AvionRegional a = new AvionRegional("   ", "CRJ", 10, 50, 1000.0, 50, 2000.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaModeloNulo() {
		@SuppressWarnings("unused")
		AvionRegional a = new AvionRegional(MATRICULA, null, 10, 50, 1000.0, 50, 2000.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaModeloVacio() {
		@SuppressWarnings("unused")
		AvionRegional a = new AvionRegional(MATRICULA, "  ", 10, 50, 1000.0, 50, 2000.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaBusinessNegativa() {
		@SuppressWarnings("unused")
		AvionRegional a = new AvionRegional(MATRICULA, "CRJ", -1, 50, 1000.0, 50, 2000.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaTuristaNegativa() {
		@SuppressWarnings("unused")
		AvionRegional a = new AvionRegional(MATRICULA, "CRJ", 10, -1, 1000.0, 50, 2000.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaCeroPlazasAvlInf() {
		@SuppressWarnings("unused")
		AvionRegional a = new AvionRegional(MATRICULA, "CRJ", 0, 0, 1000.0, 50, 2000.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaExcedeMaxPasajerosAvlSup() {
		@SuppressWarnings("unused")
		AvionRegional a = new AvionRegional(MATRICULA, "CRJ", 20, 81, 1000.0, 50, 2000.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaEquipajeCeroAvlInf() {
		@SuppressWarnings("unused")
		AvionRegional a = new AvionRegional(MATRICULA, "CRJ", 10, 50, 0.0, 50, 2000.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaEquipajeExcedeMaximoAvlSup() {
		@SuppressWarnings("unused")
		AvionRegional a = new AvionRegional(MATRICULA, "CRJ", 10, 50,
				AvionRegional.EQUIPAJE_MAXIMO_KG + 0.1, 50, 2000.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaMaxMaletasNegativo() {
		@SuppressWarnings("unused")
		AvionRegional a = new AvionRegional(MATRICULA, "CRJ", 10, 50, 1000.0, -1, 2000.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaMaxMaletasExcedeLimiteAvlSup() {
		@SuppressWarnings("unused")
		AvionRegional a = new AvionRegional(MATRICULA, "CRJ", 10, 50, 1000.0,
				AvionRegional.MAX_MALETAS_PERMITIDAS + 1, 2000.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaPistaCeroAvlInf() {
		@SuppressWarnings("unused")
		AvionRegional a = new AvionRegional(MATRICULA, "CRJ", 10, 50, 1000.0, 50, 0.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaPistaIgualALimiteAvlSup() {
		@SuppressWarnings("unused")
		AvionRegional a = new AvionRegional(MATRICULA, "CRJ", 10, 50, 1000.0, 50,
				AvionRegional.LONGITUD_PISTA_MAXIMA_M);
	}

	@Test
	public void testRedistribuirPlazasValido() {
		avion.redistribuirPlazas(0, 30, 50);
		assertEquals(0, avion.getPlazasPrimera());
		assertEquals(30, avion.getPlazasBusiness());
		assertEquals(50, avion.getPlazasTurista());
	}

	@Test
	public void testRedistribuirPlazasMinimoUnaPlazaAvlInf() {
		avion.redistribuirPlazas(0, 0, 1);
		assertEquals(1, avion.getPlazasTotales());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRedistribuirPlazasConPrimeraClaseInvalido() {
		avion.redistribuirPlazas(1, 10, 60);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRedistribuirPlazasCeroTotalInvalido() {
		avion.redistribuirPlazas(0, 0, 0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRedistribuirPlazasSuperaCapacidadMaxima() {
		avion.redistribuirPlazas(0, 20, 61);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRedistribuirPlazasNegativas() {
		avion.redistribuirPlazas(0, -1, 50);
	}

	@Test
	public void testPuedeCubrirDistanciaCeroAvlInf() {
		assertTrue(avion.puedeCubrirDistancia(0.0));
	}

	@Test
	public void testPuedeCubrirDistanciaMenorALimiteAvlSup() {
		assertTrue(avion.puedeCubrirDistancia(799.9));
	}

	@Test
	public void testNoPuedeCubrirDistanciaIgualALimiteAvlSup() {
		assertFalse(avion.puedeCubrirDistancia(AvionRegional.DISTANCIA_MAXIMA_KM));
	}

	@Test(expected = IllegalArgumentException.class)
	public void testPuedeCubrirDistanciaNegativa() {
		avion.puedeCubrirDistancia(-0.1);
	}

	@Test
	public void testEsDeCargaEsFalse() {
		assertFalse(avion.esDeCarga());
	}
	
	@Test
	public void testReferenciaAvionCompruebaAlcanceRegional() {
		Avion avionGenerico = new AvionRegional("EC-R10", MODELO_ATR, 10, 60, 1500.0, 80, 2000.0);
		assertTrue(avionGenerico.puedeCubrirDistancia(500.0));
		assertFalse(avionGenerico.puedeCubrirDistancia(900.0));
	}

	@Test(expected = IllegalArgumentException.class)
	public void testReferenciaAvionRechazaPrimeraEnRedistribucion() {
		Avion avionGenerico = new AvionRegional("EC-R11", MODELO_ATR, 10, 60, 1500.0, 80, 2000.0);
		avionGenerico.redistribuirPlazas(1, 9, 60);
	}

	@Test
	public void testReferenciaAvionNoEsDeCargaYNecesitaCinta() {
		Avion avionGenerico = new AvionRegional("EC-R12", MODELO_ATR, 10, 60, 1500.0, 80, 2000.0);
		assertFalse(avionGenerico.esDeCarga());
		assertTrue(avionGenerico.necesitaCintaRecogida());
	}

	@Test
	public void testNecesitaCintaRecogidaEsTrue() {
		assertTrue(avion.necesitaCintaRecogida());
	}

	@Test
	public void testConstructorCopiaEsIndependiente() {
		AvionRegional copia = new AvionRegional(avion);
		copia.redistribuirPlazas(0, 5, 5);
		assertEquals(avion, copia);
		assertNotSame(avion, copia);
		assertEquals(80, avion.getPlazasTotales());
		assertEquals(10, copia.getPlazasTotales());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testConstructorCopiaNulo() {
		@SuppressWarnings("unused")
		AvionRegional copia = new AvionRegional(null);
	}

	@Test
	public void testCloneEsIndependiente() {
		AvionRegional copia = avion.clone();
		copia.redistribuirPlazas(0, 1, 1);
		assertEquals(80, avion.getPlazasTotales());
		assertNotSame(avion, copia);
	}

	@Test
	public void testToStringContieneClaseYMatricula() {
		assertTrue(avion.toString().contains("AvionRegional"));
		assertTrue(avion.toString().contains(MATRICULA));
	}
}
