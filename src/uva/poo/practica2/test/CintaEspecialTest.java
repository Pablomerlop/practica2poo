package uva.poo.practica2.test;

import static org.junit.Assert.*;

import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;
import uva.poo.practica2.CintaEspecial;
import uva.poo.practica2.EquipajeEspecial;
import uva.poo.practica2.MaletaCabina;
import uva.poo.practica2.MaletaEstandar;

/**
 * Pruebas unitarias de la clase CintaEspecial.
 * 
 * @author pablmer
 * @author seraran
 */
public class CintaEspecialTest {

	private static final double ERROR_ADMISIBLE = 0.001;
	private CintaEspecial cinta;
	private EquipajeEspecial equipaje;

	@Before
	public void setUp() {
		cinta = new CintaEspecial("CE1", 200.0, 4);
		cinta.setOperativa(true);
		equipaje = new EquipajeEspecial("EE1", 35.0, "150x40x30", "Bicicleta");
	}

	@Test
	public void testInicializacionValidaAvlInf() {
		CintaEspecial c = new CintaEspecial("CE2", 0.5, 1);
		assertEquals(0.5, c.getCapacidadMaxima(), ERROR_ADMISIBLE);
		assertEquals(1, c.getMaxMaletas());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaIdNulo() {
		@SuppressWarnings("unused")
		CintaEspecial c = new CintaEspecial(null, 200.0, 4);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaCapacidadCeroAvlInf() {
		@SuppressWarnings("unused")
		CintaEspecial c = new CintaEspecial("CE1", 0.0, 4);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaMaxMaletasCeroAvlInf() {
		@SuppressWarnings("unused")
		CintaEspecial c = new CintaEspecial("CE1", 200.0, 0);
	}

	@Test
	public void testRequiereInfraestructuraEspecialEsTrue() {
		assertTrue(cinta.requiereInfraestructuraEspecial());
	}

	@Test
	public void testAdmiteEquipajeEspecial() {
		assertTrue(cinta.admiteMaleta(equipaje));
	}

	@Test
	public void testNoAdmiteMaletaEstandar() {
		assertFalse(cinta.admiteMaleta(new MaletaEstandar("M1", 15.0, "50x40x20")));
	}

	@Test
	public void testNoAdmiteMaletaCabina() {
		assertFalse(cinta.admiteMaleta(new MaletaCabina("MC1", 7.0, "40x30x20")));
	}

	@Test(expected = IllegalArgumentException.class)
	public void testAdmiteMaletaNula() {
		cinta.admiteMaleta(null);
	}

	@Test
	public void testDepositarYRetirarEquipajeEspecial() {
		cinta.depositarMaleta(equipaje);
		assertEquals(1, cinta.getNumMaletas());
		cinta.retirarMaleta(equipaje, LocalDateTime.of(2026, 10, 20, 17, 0));
		assertEquals(0, cinta.getNumMaletas());
		assertTrue(equipaje.isRecogida());
	}

	@Test
	public void testConstructorCopiaEsProfundo() {
		cinta.depositarMaleta(equipaje);
		CintaEspecial copia = new CintaEspecial(cinta);
		copia.retirarMaleta(equipaje.clone(), LocalDateTime.of(2026, 10, 20, 17, 0));
		assertEquals(cinta, copia);
		assertNotSame(cinta, copia);
		assertEquals(1, cinta.getNumMaletas());
		assertEquals(0, copia.getNumMaletas());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testConstructorCopiaNulo() {
		@SuppressWarnings("unused")
		CintaEspecial copia = new CintaEspecial(null);
	}

	@Test
	public void testCloneEsProfundo() {
		cinta.depositarMaleta(equipaje);
		CintaEspecial copia = cinta.clone();
		copia.setOperativa(false);
		assertTrue(cinta.isOperativa());
		assertEquals(1, copia.getNumMaletas());
		assertNotSame(cinta, copia);
	}

	@Test
	public void testEqualsMismoIdentificador() {
		CintaEspecial otra = new CintaEspecial("CE1", 300.0, 10);
		assertEquals(cinta, otra);
	}

	@Test
	public void testEqualsDistintoIdentificador() {
		CintaEspecial distinta = new CintaEspecial("CE9", 200.0, 4);
		assertNotEquals(cinta, distinta);
	}

	@Test
	public void testToStringContieneTipoEIdentificador() {
		assertTrue(cinta.toString().contains("CintaEspecial"));
		assertTrue(cinta.toString().contains("CE1"));
	}
}
