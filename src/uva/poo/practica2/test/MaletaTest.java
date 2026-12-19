package uva.poo.practica2.test;

import static org.junit.Assert.*;

import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;
import uva.poo.practica2.EquipajeEspecial;
import uva.poo.practica2.Maleta;
import uva.poo.practica2.MaletaCabina;
import uva.poo.practica2.MaletaEstandar;
import uva.poo.practica2.Viajero;

/**
 * Pruebas unitarias de la clase abstracta Maleta.
 * 
 * @author pablmer
 * @author seraran
 */
public class MaletaTest {
	private static final String DIM_ESTANDAR = "50x40x20";
	private static final double ERROR_ADMISIBLE = 0.001;
	
	private Maleta maletaEstandar;
	private Maleta maletaCabina;
	private Maleta equipajeEspecial;
	private LocalDateTime fechaRecogida;

	@Before
	public void setUp() {
		maletaEstandar = new MaletaEstandar("M001", 20.5, DIM_ESTANDAR);
		maletaCabina = new MaletaCabina("M002", 8.0, "40x30x20");
		equipajeEspecial = new EquipajeEspecial("M003", 35.0, "120x40x30", "Bicicleta");
		fechaRecogida = LocalDateTime.of(2026, 10, 20, 14, 30);
	}

	@Test
	public void testGetIdentificadorEliminaEspacios() {
		Maleta m = new MaletaEstandar("  M100  ", 10.0, "30x30x20");
		assertEquals("M100", m.getIdentificador());
	}

	@Test
	public void testGetDimensionesEliminaEspacios() {
		Maleta m = new MaletaEstandar("M100", 10.0, "  50x40x20  ");
		assertEquals(DIM_ESTANDAR, m.getDimensiones());
	}

	@Test
	public void testGetPesoInicial() {
		assertEquals(20.5, maletaEstandar.getPeso(), ERROR_ADMISIBLE);
	}

	@Test
	public void testEstadoInicialNoFacturada() {
		assertFalse(maletaEstandar.isFacturada());
	}

	@Test
	public void testEstadoInicialNoRecogida() {
		assertFalse(maletaEstandar.isRecogida());
	}

	@Test
	public void testIsFacturadaTrasFacturarPorViajero() {
		Viajero viajero = new Viajero("12345678A", "Ana", "Lopez", 2);
		viajero.facturarMaleta(maletaEstandar);
		assertTrue(maletaEstandar.isFacturada());
	}

	@Test
	public void testRegistrarRecogidaMarcaComoRecogida() {
		maletaEstandar.registrarRecogida(fechaRecogida);
		assertTrue(maletaEstandar.isRecogida());
	}

	@Test
	public void testRegistrarRecogidaGuardaFecha() {
		maletaEstandar.registrarRecogida(fechaRecogida);
		assertEquals(fechaRecogida, maletaEstandar.getFechaHoraRecogida());
	}

	@Test(expected = IllegalStateException.class)
	public void testGetFechaHoraRecogidaSinRecoger() {
		maletaEstandar.getFechaHoraRecogida();
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRegistrarRecogidaFechaNula() {
		maletaEstandar.registrarRecogida(null);
	}

	@Test(expected = IllegalStateException.class)
	public void testRegistrarRecogidaDosVeces() {
		maletaEstandar.registrarRecogida(fechaRecogida);
		maletaEstandar.registrarRecogida(fechaRecogida.plusMinutes(5));
	}

	@Test
	public void testMaletaEstandarVaABodega() {
		assertTrue(maletaEstandar.vaABodega());
	}

	@Test
	public void testMaletaCabinaNoVaABodega() {
		assertFalse(maletaCabina.vaABodega());
	}

	@Test
	public void testEquipajeEspecialVaABodega() {
		assertTrue(equipajeEspecial.vaABodega());
	}

	@Test
	public void testMaletaEstandarRequiereCinta() {
		assertTrue(maletaEstandar.requiereCintaRecogida());
	}

	@Test
	public void testMaletaCabinaNoRequiereCinta() {
		assertFalse(maletaCabina.requiereCintaRecogida());
	}

	@Test
	public void testEquipajeEspecialRequiereCinta() {
		assertTrue(equipajeEspecial.requiereCintaRecogida());
	}

	@Test
	public void testMaletaEstandarNoRequiereManipulacionEspecial() {
		assertFalse(maletaEstandar.requiereManipulacionEspecial());
	}

	@Test
	public void testMaletaCabinaNoRequiereManipulacionEspecial() {
		assertFalse(maletaCabina.requiereManipulacionEspecial());
	}

	@Test
	public void testEquipajeEspecialRequiereManipulacionEspecial() {
		assertTrue(equipajeEspecial.requiereManipulacionEspecial());
	}

	@Test
	public void testCloneCreaObjetoDistintoPeroIgual() {
		Maleta copia = maletaEstandar.clone();
		assertEquals(maletaEstandar, copia);
		assertNotSame(maletaEstandar, copia);
	}

	@Test
	public void testCloneEsIndependienteDelOriginal() {
		Maleta copia = maletaEstandar.clone();
		copia.registrarRecogida(fechaRecogida);
		assertFalse(maletaEstandar.isRecogida());
	}

	@Test
	public void testEqualsReflexivo() {
		assertEquals(maletaEstandar, maletaEstandar);
	}

	@Test
	public void testEqualsMismoIdentificadorYMismaClase() {
		Maleta otra = new MaletaEstandar("M001", 10.0, "20x20x20");
		assertEquals(maletaEstandar, otra);
	}

	@Test
	public void testEqualsDistintoIdentificador() {
		Maleta distinta = new MaletaEstandar("M999", 20.5, DIM_ESTANDAR);
		assertNotEquals(maletaEstandar, distinta);
	}

	@Test
	public void testEqualsMismoIdentificadorDistintaSubclase() {
		Maleta cabinaMismoId = new MaletaCabina("M001", 8.0, "40x30x20");
		assertNotEquals(maletaEstandar, cabinaMismoId);
	}

	@Test
	public void testEqualsConNulo() {
		assertNotEquals(maletaEstandar, null);
	}

	@Test
	public void testEqualsConOtroTipo() {
		assertNotEquals(maletaEstandar, "M001");
	}
}
