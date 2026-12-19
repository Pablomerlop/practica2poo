package uva.poo.practica2.test;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;
import uva.poo.practica2.Avion;
import uva.poo.practica2.AvionCarga;
import uva.poo.practica2.AvionLargoRecorrido;
import uva.poo.practica2.AvionRegional;

/**
 * Pruebas unitarias de la clase abstracta Avion.
 * 
 * @author pablmer
 * @author seraran
 */
public class AvionTest {
	private static final String MATRICULA_REGIONAL = "EC-REG";
	private static final double ERROR_ADMISIBLE = 0.001;
	
	private Avion regional;
	private Avion largoRecorrido;
	private Avion carga;

	@Before
	public void setUp() {
		regional = new AvionRegional(MATRICULA_REGIONAL, "ATR 72", 10, 60, 1500.0, 80, 1800.0);
		largoRecorrido = new AvionLargoRecorrido("EC-LRG", "Airbus A350", 20, 40, 200, 12000.0, 400, 3200.0);
		carga = new AvionCarga("EC-CRG", "Boeing 747F", 4, 50000.0, 1000, 3400.0);
	}

	@Test
	public void testGetIdentificadorCoincideConMatricula() {
		assertEquals(MATRICULA_REGIONAL, regional.getIdentificador());
		assertEquals(MATRICULA_REGIONAL, regional.getMatricula());
	}

	@Test
	public void testGetMatriculaYModeloEliminanEspacios() {
		Avion a = new AvionRegional("  EC-001  ", "  CRJ-900  ", 5, 50, 1000.0, 50, 2000.0);
		assertEquals("EC-001", a.getMatricula());
		assertEquals("CRJ-900", a.getModelo());
	}

	@Test
	public void testGetCapacidadMaximaPasajerosNoCambiaTrasRedistribuir() {
		largoRecorrido.redistribuirPlazas(10, 20, 100);
		assertEquals(130, largoRecorrido.getPlazasTotales());
		assertEquals(260, largoRecorrido.getCapacidadMaximaPasajeros());
	}

	@Test
	public void testAvionRegionalNoPuedeCubrirDistanciaLarga() {
		assertFalse(regional.puedeCubrirDistancia(1000.0));
	}

	@Test
	public void testAvionLargoRecorridoPuedeCubrirDistanciaLarga() {
		assertTrue(largoRecorrido.puedeCubrirDistancia(10000.0));
	}

	@Test
	public void testAvionCargaPuedeCubrirDistanciaLarga() {
		assertTrue(carga.puedeCubrirDistancia(10000.0));
	}

	@Test
	public void testAvionRegionalNoEsDeCarga() {
		assertFalse(regional.esDeCarga());
	}

	@Test
	public void testAvionLargoRecorridoNoEsDeCarga() {
		assertFalse(largoRecorrido.esDeCarga());
	}

	@Test
	public void testAvionCargaEsDeCarga() {
		assertTrue(carga.esDeCarga());
	}

	@Test
	public void testAvionRegionalNecesitaCinta() {
		assertTrue(regional.necesitaCintaRecogida());
	}

	@Test
	public void testAvionLargoRecorridoNecesitaCinta() {
		assertTrue(largoRecorrido.necesitaCintaRecogida());
	}

	@Test
	public void testAvionCargaNoNecesitaCinta() {
		assertFalse(carga.necesitaCintaRecogida());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRedistribuirPlazasRegionalRechazaPrimera() {
		regional.redistribuirPlazas(1, 9, 60);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRedistribuirPlazasCargaRechazaBusiness() {
		carga.redistribuirPlazas(0, 1, 2);
	}

	@Test
	public void testRedistribuirPlazasLargoRecorridoAdmiteTresClases() {
		largoRecorrido.redistribuirPlazas(30, 30, 200);
		assertEquals(30, largoRecorrido.getPlazasPrimera());
		assertEquals(30, largoRecorrido.getPlazasBusiness());
		assertEquals(200, largoRecorrido.getPlazasTurista());
	}

	@Test
	public void testCloneEsIndependienteDelOriginal() {
		Avion copia = largoRecorrido.clone();
		copia.redistribuirPlazas(5, 5, 5);
		assertEquals(260, largoRecorrido.getPlazasTotales());
		assertEquals(15, copia.getPlazasTotales());
		assertNotSame(largoRecorrido, copia);
	}

	@Test
	public void testEqualsReflexivo() {
		assertEquals(regional, regional);
	}

	@Test
	public void testEqualsMismaMatriculaYMismaSubclase() {
		Avion otro = new AvionRegional(MATRICULA_REGIONAL, "Otro modelo", 1, 1, 500.0, 10, 1500.0);
		assertEquals(regional, otro);
	}

	@Test
	public void testEqualsMismaMatriculaDistintaSubclaseEsFalse() {
		Avion otroTipo = new AvionCarga(MATRICULA_REGIONAL, "Boeing 747F", 0, 50000.0, 500, 3200.0);
		assertNotEquals(regional, otroTipo);
	}

	@Test
	public void testEqualsDistintaMatriculaEsFalse() {
		Avion otro = new AvionRegional("EC-ZZZ", "ATR 72", 10, 60, 1500.0, 80, 1800.0);
		assertNotEquals(regional, otro);
	}

	@Test
	public void testEqualsConNuloEsFalse() {
		assertNotEquals(regional, null);
	}

	@Test
	public void testEqualsConOtroTipoEsFalse() {
		assertNotEquals(regional, MATRICULA_REGIONAL);
	}

	@Test
	public void testGetLongitudPistaNecesaria() {
		assertEquals(1800.0, regional.getLongitudPistaNecesaria(), ERROR_ADMISIBLE);
	}
}
