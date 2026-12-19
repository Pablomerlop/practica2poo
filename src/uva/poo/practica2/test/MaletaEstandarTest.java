package uva.poo.practica2.test;

import static org.junit.Assert.*;

import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;
import uva.poo.practica2.MaletaEstandar;

/**
 * Pruebas unitarias de la clase MaletaEstandar.
 * 
 * @author pablmer
 * @author seraran
 */
public class MaletaEstandarTest {
	private static final String DIM_ESTANDAR = "50x40x20";
	private static final double ERROR_ADMISIBLE = 0.001;
	
	private MaletaEstandar maleta;
	private LocalDateTime fechaRecogida;

	@Before
	public void setUp() {
		maleta = new MaletaEstandar("ME01", 23.0, "60x40x25");
		fechaRecogida = LocalDateTime.of(2026, 10, 20, 15, 0);
	}

	@Test
	public void testInicializacionValidaAvlInf() {
		MaletaEstandar m = new MaletaEstandar("ME02", 0.01, "10x10x10");
		assertEquals(0.01, m.getPeso(), ERROR_ADMISIBLE);
	}

	@Test
	public void testInicializacionValidaPesoMaximoAvlSup() {
		MaletaEstandar m = new MaletaEstandar("ME03", MaletaEstandar.PESO_MAXIMO_KG, "70x50x30");
		assertEquals(32.0, m.getPeso(), ERROR_ADMISIBLE);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaIdNulo() {
		@SuppressWarnings("unused")
		MaletaEstandar m = new MaletaEstandar(null, 15.0, DIM_ESTANDAR);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaIdVacio() {
		@SuppressWarnings("unused")
		MaletaEstandar m = new MaletaEstandar("", 15.0, DIM_ESTANDAR);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaIdEspacios() {
		@SuppressWarnings("unused")
		MaletaEstandar m = new MaletaEstandar("   ", 15.0, DIM_ESTANDAR);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaPesoCeroAvlInf() {
		@SuppressWarnings("unused")
		MaletaEstandar m = new MaletaEstandar("ME01", 0.0, DIM_ESTANDAR);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaPesoNegativo() {
		@SuppressWarnings("unused")
		MaletaEstandar m = new MaletaEstandar("ME01", -5.0, DIM_ESTANDAR);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaPesoExcedeMaximoAvlSup() {
		@SuppressWarnings("unused")
		MaletaEstandar m = new MaletaEstandar("ME01", MaletaEstandar.PESO_MAXIMO_KG + 0.01, DIM_ESTANDAR);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaDimensionesNulas() {
		@SuppressWarnings("unused")
		MaletaEstandar m = new MaletaEstandar("ME01", 15.0, null);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaDimensionesVacias() {
		@SuppressWarnings("unused")
		MaletaEstandar m = new MaletaEstandar("ME01", 15.0, "");
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaDimensionesEspacios() {
		@SuppressWarnings("unused")
		MaletaEstandar m = new MaletaEstandar("ME01", 15.0, "   ");
	}

	@Test
	public void testConstructorCopiaConservaEstado() {
		maleta.registrarRecogida(fechaRecogida);
		MaletaEstandar copia = new MaletaEstandar(maleta);
		assertEquals(maleta, copia);
		assertEquals(maleta.getPeso(), copia.getPeso(), ERROR_ADMISIBLE);
		assertEquals(maleta.getDimensiones(), copia.getDimensiones());
		assertEquals(fechaRecogida, copia.getFechaHoraRecogida());
		assertNotSame(maleta, copia);
	}

	@Test
	public void testConstructorCopiaIndependiente() {
		MaletaEstandar copia = new MaletaEstandar(maleta);
		copia.registrarRecogida(fechaRecogida);
		assertFalse(maleta.isRecogida());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testConstructorCopiaNulo() {
		@SuppressWarnings("unused")
		MaletaEstandar copia = new MaletaEstandar(null);
	}

	@Test
	public void testVaABodegaEsTrue() {
		assertTrue(maleta.vaABodega());
	}

	@Test
	public void testRequiereCintaRecogidaEsTrue() {
		assertTrue(maleta.requiereCintaRecogida());
	}

	@Test
	public void testRequiereManipulacionEspecialEsFalse() {
		assertFalse(maleta.requiereManipulacionEspecial());
	}

	@Test
	public void testCloneDevuelveCopiaIndependiente() {
		MaletaEstandar copia = maleta.clone();
		copia.registrarRecogida(fechaRecogida);
		assertEquals(maleta, copia);
		assertNotSame(maleta, copia);
		assertFalse(maleta.isRecogida());
	}

	@Test
	public void testToStringContieneIdentificador() {
		assertTrue(maleta.toString().contains("ME01"));
	}
}
