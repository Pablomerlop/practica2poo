package uva.poo.practica2.test;

import static org.junit.Assert.*;

import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;
import uva.poo.practica2.CintaConvencional;
import uva.poo.practica2.EquipajeEspecial;
import uva.poo.practica2.MaletaCabina;
import uva.poo.practica2.MaletaEstandar;

/**
 * Pruebas unitarias de la clase CintaConvencional.
 * 
 * @author pablmer
 * @author seraran
 */
public class CintaConvencionalTest {

	private static final double ERROR_ADMISIBLE = 0.001;
	private CintaConvencional cinta;
	private MaletaEstandar maletaEstandar;

	@Before
	public void setUp() {
		cinta = new CintaConvencional("CC1", 100.0, 3);
		cinta.setOperativa(true);
		maletaEstandar = new MaletaEstandar("M1", 20.0, "50x40x20");
	}

	@Test
	public void testInicializacionValidaAvlInf() {
		CintaConvencional c = new CintaConvencional("CC2", 0.1, 1);
		assertEquals(0.1, c.getCapacidadMaxima(), ERROR_ADMISIBLE);
		assertEquals(1, c.getMaxMaletas());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaIdNulo() {
		@SuppressWarnings("unused")
		CintaConvencional c = new CintaConvencional(null, 100.0, 3);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaIdVacio() {
		@SuppressWarnings("unused")
		CintaConvencional c = new CintaConvencional("   ", 100.0, 3);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaCapacidadCeroAvlInf() {
		@SuppressWarnings("unused")
		CintaConvencional c = new CintaConvencional("CC1", 0.0, 3);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaCapacidadNegativa() {
		@SuppressWarnings("unused")
		CintaConvencional c = new CintaConvencional("CC1", -5.0, 3);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaMaxMaletasCeroAvlInf() {
		@SuppressWarnings("unused")
		CintaConvencional c = new CintaConvencional("CC1", 100.0, 0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaMaxMaletasNegativo() {
		@SuppressWarnings("unused")
		CintaConvencional c = new CintaConvencional("CC1", 100.0, -1);
	}

	@Test
	public void testRequiereInfraestructuraEspecialEsFalse() {
		assertFalse(cinta.requiereInfraestructuraEspecial());
	}

	@Test
	public void testAdmiteMaletaEstandar() {
		assertTrue(cinta.admiteMaleta(maletaEstandar));
	}

	@Test
	public void testNoAdmiteMaletaCabina() {
		assertFalse(cinta.admiteMaleta(new MaletaCabina("MC1", 8.0, "40x30x20")));
	}

	@Test
	public void testNoAdmiteEquipajeEspecial() {
		assertFalse(cinta.admiteMaleta(new EquipajeEspecial("EE1", 25.0, "140x30x30", "Esquís")));
	}

	@Test(expected = IllegalArgumentException.class)
	public void testAdmiteMaletaNula() {
		cinta.admiteMaleta(null);
	}

	@Test
	public void testConstructorCopiaEsProfundo() {
		cinta.depositarMaleta(maletaEstandar);
		CintaConvencional copia = new CintaConvencional(cinta);
		copia.retirarMaleta(maletaEstandar.clone(), LocalDateTime.of(2026, 10, 20, 12, 0));
		assertEquals(cinta, copia);
		assertNotSame(cinta, copia);
		assertEquals(1, cinta.getNumMaletas());
		assertEquals(0, copia.getNumMaletas());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testConstructorCopiaNulo() {
		@SuppressWarnings("unused")
		CintaConvencional copia = new CintaConvencional(null);
	}

	@Test
	public void testCloneEsProfundo() {
		cinta.depositarMaleta(maletaEstandar);
		CintaConvencional copia = cinta.clone();
		copia.setOperativa(false);
		assertTrue(cinta.isOperativa());
		assertEquals(1, copia.getNumMaletas());
		assertNotSame(cinta, copia);
	}

	@Test
	public void testEqualsMismoIdentificador() {
		CintaConvencional otra = new CintaConvencional("CC1", 200.0, 5);
		assertEquals(cinta, otra);
	}

	@Test
	public void testEqualsDistintoIdentificador() {
		CintaConvencional distinta = new CintaConvencional("CC9", 100.0, 3);
		assertNotEquals(cinta, distinta);
	}

	@Test
	public void testToStringContieneTipoEIdentificador() {
		assertTrue(cinta.toString().contains("CintaConvencional"));
		assertTrue(cinta.toString().contains("CC1"));
	}
}
