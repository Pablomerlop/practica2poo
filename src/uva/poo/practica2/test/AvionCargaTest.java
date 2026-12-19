package uva.poo.practica2.test;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;
import uva.poo.practica2.AvionCarga;

/**
 * Pruebas unitarias de la clase AvionCarga.
 * 
 * @author pablmer
 * @author seraran
 */
public class AvionCargaTest {
	private static final String MATRICULA = "EC-CRG";
	private static final String MODELO_CORTO = "B747F";
	private static final double ERROR_ADMISIBLE = 0.001;
	
	private AvionCarga avion;

	@Before
	public void setUp() {
		avion = new AvionCarga(MATRICULA, "Boeing 747F", 4, 40000.0, 500, 3300.0);
	}

	@Test
	public void testInicializacionValidaCeroPasajerosAvlInf() {
		AvionCarga soloCarga = new AvionCarga("EC-C0", "Antonov", 0,
				AvionCarga.EQUIPAJE_MINIMO_KG, 0, AvionCarga.LONGITUD_PISTA_MINIMA_M);
		assertEquals(0, soloCarga.getCapacidadMaximaPasajeros());
		assertEquals(5000.0, soloCarga.getEquipajeMaxKg(), ERROR_ADMISIBLE);
		assertEquals(3000.0, soloCarga.getLongitudPistaNecesaria(), ERROR_ADMISIBLE);
	}

	@Test
	public void testInicializacionValidaMaximoPasajerosAvlSup() {
		AvionCarga maxPasajeros = new AvionCarga("EC-C10", MODELO_CORTO,
				AvionCarga.CAPACIDAD_MAXIMA_PASAJEROS, 10000.0, 100, 3200.0);
		assertEquals(10, maxPasajeros.getCapacidadMaximaPasajeros());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaPasajerosNegativos() {
		@SuppressWarnings("unused")
		AvionCarga a = new AvionCarga(MATRICULA, MODELO_CORTO, -1, 10000.0, 100, 3200.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaExcedeMaxPasajerosAvlSup() {
		@SuppressWarnings("unused")
		AvionCarga a = new AvionCarga(MATRICULA, MODELO_CORTO,
				AvionCarga.CAPACIDAD_MAXIMA_PASAJEROS + 1, 10000.0, 100, 3200.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaEquipajeMenorAlMinimoAvlInf() {
		@SuppressWarnings("unused")
		AvionCarga a = new AvionCarga(MATRICULA, MODELO_CORTO, 2,
				AvionCarga.EQUIPAJE_MINIMO_KG - 0.1, 100, 3200.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaPistaMenorAlMinimoAvlInf() {
		@SuppressWarnings("unused")
		AvionCarga a = new AvionCarga(MATRICULA, MODELO_CORTO, 2, 10000.0, 100, 2999.9);
	}

	@Test
	public void testRedistribuirPlazasACeroValido() {
		avion.redistribuirPlazas(0, 0, 0);
		assertEquals(0, avion.getPlazasTotales());
	}

	@Test
	public void testRedistribuirPlazasTuristaValido() {
		avion.redistribuirPlazas(0, 0, 2);
		assertEquals(2, avion.getPlazasTurista());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRedistribuirPlazasConPrimeraInvalido() {
		avion.redistribuirPlazas(1, 0, 2);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRedistribuirPlazasConBusinessInvalido() {
		avion.redistribuirPlazas(0, 1, 2);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRedistribuirPlazasSuperaCapacidadDelAvion() {
		avion.redistribuirPlazas(0, 0, 5);
	}

	@Test
	public void testPuedeCubrirCualquierDistanciaNoNegativa() {
		assertTrue(avion.puedeCubrirDistancia(0.0));
		assertTrue(avion.puedeCubrirDistancia(12000.0));
	}

	@Test(expected = IllegalArgumentException.class)
	public void testPuedeCubrirDistanciaNegativa() {
		avion.puedeCubrirDistancia(-5.0);
	}

	@Test
	public void testEsDeCargaEsTrue() {
		assertTrue(avion.esDeCarga());
	}

	@Test
	public void testNecesitaCintaRecogidaEsFalse() {
		assertFalse(avion.necesitaCintaRecogida());
	}

	@Test
	public void testConstructorCopiaEsIndependiente() {
		AvionCarga copia = new AvionCarga(avion);
		copia.redistribuirPlazas(0, 0, 0);
		assertEquals(4, avion.getPlazasTotales());
		assertEquals(0, copia.getPlazasTotales());
		assertNotSame(avion, copia);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testConstructorCopiaNulo() {
		@SuppressWarnings("unused")
		AvionCarga copia = new AvionCarga(null);
	}

	@Test
	public void testCloneEsIndependiente() {
		AvionCarga copia = avion.clone();
		copia.redistribuirPlazas(0, 0, 1);
		assertEquals(4, avion.getPlazasTotales());
		assertNotSame(avion, copia);
	}

	@Test
	public void testToStringContieneClaseYMatricula() {
		assertTrue(avion.toString().contains("AvionCarga"));
		assertTrue(avion.toString().contains(MATRICULA));
	}
}
