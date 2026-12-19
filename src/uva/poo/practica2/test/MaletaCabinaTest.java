package uva.poo.practica2.test;

import static org.junit.Assert.*;

import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;
import uva.poo.practica2.MaletaCabina;

/**
 * Pruebas unitarias de la clase MaletaCabina.
 * 
 * @author pablmer
 * @author seraran
 */
public class MaletaCabinaTest {
	private static final String DIM_CABINA = "40x30x20";
	private static final double ERROR_ADMISIBLE = 0.001;
	
	private MaletaCabina maleta;
	private LocalDateTime fechaRecogida;

	@Before
	public void setUp() {
		maleta = new MaletaCabina("MC01", 8.0, DIM_CABINA);
		fechaRecogida = LocalDateTime.of(2026, 10, 20, 15, 0);
	}

	@Test
	public void testInicializacionValidaAvlInf() {
		MaletaCabina m = new MaletaCabina("MC02", 0.01, "20x20x10");
		assertEquals(0.01, m.getPeso(), ERROR_ADMISIBLE);
	}

	@Test
	public void testInicializacionValidaPesoMaximoAvlSup() {
		MaletaCabina m = new MaletaCabina("MC03", MaletaCabina.PESO_MAXIMO_KG, "55x40x20");
		assertEquals(10.0, m.getPeso(), ERROR_ADMISIBLE);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaIdNulo() {
		@SuppressWarnings("unused")
		MaletaCabina m = new MaletaCabina(null, 5.0, DIM_CABINA);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaIdVacio() {
		@SuppressWarnings("unused")
		MaletaCabina m = new MaletaCabina("   ", 5.0, DIM_CABINA);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaPesoCeroAvlInf() {
		@SuppressWarnings("unused")
		MaletaCabina m = new MaletaCabina("MC01", 0.0, DIM_CABINA);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaPesoNegativo() {
		@SuppressWarnings("unused")
		MaletaCabina m = new MaletaCabina("MC01", -2.0, DIM_CABINA);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaPesoExcedeMaximoAvlSup() {
		@SuppressWarnings("unused")
		MaletaCabina m = new MaletaCabina("MC01", MaletaCabina.PESO_MAXIMO_KG + 0.01, DIM_CABINA);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaDimensionesNulas() {
		@SuppressWarnings("unused")
		MaletaCabina m = new MaletaCabina("MC01", 5.0, null);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaDimensionesVacias() {
		@SuppressWarnings("unused")
		MaletaCabina m = new MaletaCabina("MC01", 5.0, "  ");
	}

	@Test
	public void testConstructorCopiaConservaEstado() {
		MaletaCabina copia = new MaletaCabina(maleta);
		assertEquals(maleta, copia);
		assertEquals(maleta.getPeso(), copia.getPeso(), ERROR_ADMISIBLE);
		assertEquals(maleta.getDimensiones(), copia.getDimensiones());
		assertNotSame(maleta, copia);
	}

	@Test
	public void testConstructorCopiaIndependiente() {
		MaletaCabina copia = new MaletaCabina(maleta);
		copia.registrarRecogida(fechaRecogida);
		assertFalse(maleta.isRecogida());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testConstructorCopiaNulo() {
		@SuppressWarnings("unused")
		MaletaCabina copia = new MaletaCabina(null);
	}

	@Test
	public void testVaABodegaEsFalse() {
		assertFalse(maleta.vaABodega());
	}

	@Test
	public void testRequiereCintaRecogidaEsFalse() {
		assertFalse(maleta.requiereCintaRecogida());
	}

	@Test
	public void testRequiereManipulacionEspecialEsFalse() {
		assertFalse(maleta.requiereManipulacionEspecial());
	}

	@Test
	public void testCloneDevuelveCopiaIndependiente() {
		MaletaCabina copia = maleta.clone();
		copia.registrarRecogida(fechaRecogida);
		assertEquals(maleta, copia);
		assertNotSame(maleta, copia);
		assertFalse(maleta.isRecogida());
	}

	@Test
	public void testToStringContieneIdentificador() {
		assertTrue(maleta.toString().contains("MC01"));
	}
}
