package uva.poo.practica2.test;

import static org.junit.Assert.*;

import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;
import uva.poo.practica2.EquipajeEspecial;

/**
 * Pruebas unitarias de la clase EquipajeEspecial.
 * 
 * @author pablmer
 * @author seraran
 */
public class EquipajeEspecialTest {

	private static final double ERROR_ADMISIBLE = 0.001;
	private EquipajeEspecial equipaje;
	private LocalDateTime fechaRecogida;

	@Before
	public void setUp() {
		equipaje = new EquipajeEspecial("EE01", 40.0, "150x40x30", "Equipo deportivo");
		fechaRecogida = LocalDateTime.of(2026, 10, 20, 16, 0);
	}

	@Test
	public void testInicializacionValidaPermitePesoElevado() {
		EquipajeEspecial pesado = new EquipajeEspecial("EE02", 85.0, "200x60x50", "Mascota");
		assertEquals(85.0, pesado.getPeso(), ERROR_ADMISIBLE);
	}

	@Test
	public void testGetTipoEquipajeEliminaEspacios() {
		EquipajeEspecial e = new EquipajeEspecial("EE03", 15.0, "100x30x30", "  Instrumento musical  ");
		assertEquals("Instrumento musical", e.getTipoEquipaje());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaIdNulo() {
		@SuppressWarnings("unused")
		EquipajeEspecial e = new EquipajeEspecial(null, 20.0, "100x30x30", "Esquís");
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaIdVacio() {
		@SuppressWarnings("unused")
		EquipajeEspecial e = new EquipajeEspecial("   ", 20.0, "100x30x30", "Esquís");
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaPesoCeroAvlInf() {
		@SuppressWarnings("unused")
		EquipajeEspecial e = new EquipajeEspecial("EE01", 0.0, "100x30x30", "Esquís");
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaPesoNegativo() {
		@SuppressWarnings("unused")
		EquipajeEspecial e = new EquipajeEspecial("EE01", -10.0, "100x30x30", "Esquís");
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaDimensionesNulas() {
		@SuppressWarnings("unused")
		EquipajeEspecial e = new EquipajeEspecial("EE01", 20.0, null, "Esquís");
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaDimensionesVacias() {
		@SuppressWarnings("unused")
		EquipajeEspecial e = new EquipajeEspecial("EE01", 20.0, "   ", "Esquís");
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaTipoNulo() {
		@SuppressWarnings("unused")
		EquipajeEspecial e = new EquipajeEspecial("EE01", 20.0, "100x30x30", null);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaTipoVacio() {
		@SuppressWarnings("unused")
		EquipajeEspecial e = new EquipajeEspecial("EE01", 20.0, "100x30x30", "");
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaTipoEspacios() {
		@SuppressWarnings("unused")
		EquipajeEspecial e = new EquipajeEspecial("EE01", 20.0, "100x30x30", "   ");
	}

	@Test
	public void testConstructorCopiaConservaTipoYEstado() {
		EquipajeEspecial copia = new EquipajeEspecial(equipaje);
		assertEquals(equipaje, copia);
		assertEquals("Equipo deportivo", copia.getTipoEquipaje());
		assertEquals(40.0, copia.getPeso(), ERROR_ADMISIBLE);
		assertNotSame(equipaje, copia);
	}

	@Test
	public void testConstructorCopiaIndependiente() {
		EquipajeEspecial copia = new EquipajeEspecial(equipaje);
		copia.registrarRecogida(fechaRecogida);
		assertFalse(equipaje.isRecogida());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testConstructorCopiaNulo() {
		@SuppressWarnings("unused")
		EquipajeEspecial copia = new EquipajeEspecial(null);
	}

	@Test
	public void testVaABodegaEsTrue() {
		assertTrue(equipaje.vaABodega());
	}

	@Test
	public void testRequiereCintaRecogidaEsTrue() {
		assertTrue(equipaje.requiereCintaRecogida());
	}

	@Test
	public void testrequiereManipulacionEspecialEsTrue() {
		assertTrue(equipaje.requiereManipulacionEspecial());
	}

	@Test
	public void testCloneDevuelveCopiaIndependiente() {
		EquipajeEspecial copia = equipaje.clone();
		copia.registrarRecogida(fechaRecogida);
		assertEquals(equipaje, copia);
		assertEquals(equipaje.getTipoEquipaje(), copia.getTipoEquipaje());
		assertNotSame(equipaje, copia);
		assertFalse(equipaje.isRecogida());
	}

	@Test
	public void testToStringContieneTipoEquipaje() {
		assertTrue(equipaje.toString().contains("Equipo deportivo"));
	}
}
