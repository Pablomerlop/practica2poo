package uva.poo.practica2.test;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;
import uva.poo.practica2.AvionLargoRecorrido;

/**
 * Pruebas unitarias de la clase AvionLargoRecorrido.
 * 
 * @author pablmer
 * @author seraran
 */
public class AvionLargoRecorridoTest {
	private static final String MATRICULA = "EC-LRG";
	private static final double ERROR_ADMISIBLE = 0.001;
	
	private AvionLargoRecorrido avion;

	@Before
	public void setUp() {
		avion = new AvionLargoRecorrido(MATRICULA, "Boeing 777", 20, 50, 230, 15000.0, 500, 3200.0);
	}

	@Test
	public void testEstadoInicialPlazasTresClases() {
		assertEquals(20, avion.getPlazasPrimera());
		assertEquals(50, avion.getPlazasBusiness());
		assertEquals(230, avion.getPlazasTurista());
		assertEquals(300, avion.getCapacidadMaximaPasajeros());
	}

	@Test
	public void testInicializacionValidaPistaMinimaExactaAvlInf() {
		AvionLargoRecorrido a = new AvionLargoRecorrido("EC-MIN", "A330", 1, 0, 0, 5000.0, 0,
				AvionLargoRecorrido.LONGITUD_PISTA_MINIMA_M);
		assertEquals(3000.0, a.getLongitudPistaNecesaria(), ERROR_ADMISIBLE);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaCeroPlazasAvlInf() {
		@SuppressWarnings("unused")
		AvionLargoRecorrido a = new AvionLargoRecorrido(MATRICULA, "B777", 0, 0, 0, 10000.0, 200, 3200.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaPrimeraNegativa() {
		@SuppressWarnings("unused")
		AvionLargoRecorrido a = new AvionLargoRecorrido(MATRICULA, "B777", -1, 10, 100, 10000.0, 200, 3200.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaPistaMenorALimiteAvlInf() {
		@SuppressWarnings("unused")
		AvionLargoRecorrido a = new AvionLargoRecorrido(MATRICULA, "B777", 10, 20, 100, 10000.0, 200, 2999.9);
	}

	@Test
	public void testRedistribuirPlazasValido() {
		avion.redistribuirPlazas(50, 50, 200);
		assertEquals(50, avion.getPlazasPrimera());
		assertEquals(50, avion.getPlazasBusiness());
		assertEquals(200, avion.getPlazasTurista());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRedistribuirPlazasCeroTotalInvalido() {
		avion.redistribuirPlazas(0, 0, 0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRedistribuirPlazasSuperaMaximo() {
		avion.redistribuirPlazas(50, 50, 201);
	}
	
	@Test(expected = IllegalArgumentException.class)
	public void testRedistribuirPlazasPrimeraNegativa() {
		avion.redistribuirPlazas(-1, 50, 100);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRedistribuirPlazasTuristaNegativa() {
		avion.redistribuirPlazas(10, 50, -1);
	}


	@Test
	public void testPuedeCubrirCualquierDistanciaNoNegativa() {
		assertTrue(avion.puedeCubrirDistancia(0.0));
		assertTrue(avion.puedeCubrirDistancia(15000.0));
	}

	@Test(expected = IllegalArgumentException.class)
	public void testPuedeCubrirDistanciaNegativa() {
		avion.puedeCubrirDistancia(-1.0);
	}

	@Test
	public void testEsDeCargaEsFalse() {
		assertFalse(avion.esDeCarga());
	}

	@Test
	public void testNecesitaCintaRecogidaEsTrue() {
		assertTrue(avion.necesitaCintaRecogida());
	}

	@Test
	public void testConstructorCopiaEsIndependiente() {
		AvionLargoRecorrido copia = new AvionLargoRecorrido(avion);
		copia.redistribuirPlazas(1, 0, 0);
		assertEquals(300, avion.getPlazasTotales());
		assertEquals(1, copia.getPlazasTotales());
		assertNotSame(avion, copia);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testConstructorCopiaNulo() {
		@SuppressWarnings("unused")
		AvionLargoRecorrido copia = new AvionLargoRecorrido(null);
	}

	@Test
	public void testCloneEsIndependiente() {
		AvionLargoRecorrido copia = avion.clone();
		copia.redistribuirPlazas(10, 10, 10);
		assertEquals(300, avion.getPlazasTotales());
		assertNotSame(avion, copia);
	}

	@Test
	public void testToStringContieneClaseYMatricula() {
		assertTrue(avion.toString().contains("AvionLargoRecorrido"));
		assertTrue(avion.toString().contains(MATRICULA));
	}
}
