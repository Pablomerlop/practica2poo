package uva.poo.practica2.test;

import static org.junit.Assert.*;

import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;
import uva.poo.practica2.CintaConvencional;
import uva.poo.practica2.CintaEspecial;
import uva.poo.practica2.CintaRecogida;
import uva.poo.practica2.EquipajeEspecial;
import uva.poo.practica2.Maleta;
import uva.poo.practica2.MaletaCabina;
import uva.poo.practica2.MaletaEstandar;

/**
 * Pruebas unitarias de la clase CintaRecogida.
 * 
 * @author pablmer
 * @author seraran
 */
public class CintaRecogidaTest {
	private static final String DIM_PEQUENA = "20x20x20";
	private static final double ERROR_ADMISIBLE = 0.001;
	
	private CintaRecogida cintaConvencional;
	private CintaRecogida cintaEspecial;
	private Maleta maletaEstandar1;
	private Maleta maletaEstandar2;
	private Maleta maletaCabina;
	private Maleta equipajeEspecial;
	private LocalDateTime horaRecogida;

	@Before
	public void setUp() {
		cintaConvencional = new CintaConvencional("C1", 60.0, 3);
		cintaConvencional.setOperativa(true);
		cintaEspecial = new CintaEspecial("CE1", 100.0, 2);
		cintaEspecial.setOperativa(true);

		maletaEstandar1 = new MaletaEstandar("M1", 20.0, "50x40x20");
		maletaEstandar2 = new MaletaEstandar("M2", 30.0, "60x40x25");
		maletaCabina = new MaletaCabina("MC1", 8.0, "40x30x20");
		equipajeEspecial = new EquipajeEspecial("EE1", 40.0, "150x40x30", "Tabla de surf");
		horaRecogida = LocalDateTime.of(2026, 10, 20, 18, 0);
	}

	@Test
	public void testEstadoInicialIdentificadorEliminaEspacios() {
		CintaRecogida cinta = new CintaConvencional("  C2  ", 100.0, 4);
		assertEquals("C2", cinta.getIdentificador());
	}

	@Test
	public void testEstadoInicialCapacidadMaxima() {
		CintaRecogida cinta = new CintaConvencional("C2", 150.0, 5);
		assertEquals(150.0, cinta.getCapacidadMaxima(), ERROR_ADMISIBLE);
	}

	@Test
	public void testEstadoInicialPesoAcumuladoEsCero() {
		CintaRecogida cinta = new CintaConvencional("C2", 150.0, 5);
		assertEquals(0.0, cinta.getPesoAcumulado(), ERROR_ADMISIBLE);
	}

	@Test
	public void testEstadoInicialCapacidadLibreIgualACapacidadMaxima() {
		CintaRecogida cinta = new CintaConvencional("C2", 150.0, 5);
		assertEquals(150.0, cinta.getCapacidadLibre(), ERROR_ADMISIBLE);
	}

	@Test
	public void testEstadoInicialMaxMaletasYHuecosLibres() {
		CintaRecogida cinta = new CintaConvencional("C2", 150.0, 5);
		assertEquals(5, cinta.getMaxMaletas());
		assertEquals(5, cinta.getHuecosLibres());
	}

	@Test
	public void testEstadoInicialNoOperativa() {
		CintaRecogida cinta = new CintaConvencional("C2", 150.0, 5);
		assertFalse(cinta.isOperativa());
	}

	@Test
	public void testEstadoInicialSinEquipajePendiente() {
		CintaRecogida cinta = new CintaConvencional("C2", 150.0, 5);
		assertFalse(cinta.tieneEquipajePendiente());
		assertEquals(0, cinta.getNumMaletas());
	}

	@Test
	public void testCintaConvencionalNoRequiereInfraestructuraEspecial() {
		assertFalse(cintaConvencional.requiereInfraestructuraEspecial());
	}

	@Test
	public void testCintaEspecialRequiereInfraestructuraEspecial() {
		assertTrue(cintaEspecial.requiereInfraestructuraEspecial());
	}

	@Test
	public void testCintaConvencionalAdmiteMaletaEstandar() {
		assertTrue(cintaConvencional.admiteMaleta(maletaEstandar1));
	}

	@Test
	public void testCintaConvencionalRechazaEquipajeEspecial() {
		assertFalse(cintaConvencional.admiteMaleta(equipajeEspecial));
	}

	@Test
	public void testCintaConvencionalRechazaMaletaCabina() {
		assertFalse(cintaConvencional.admiteMaleta(maletaCabina));
	}

	@Test
	public void testCintaEspecialAdmiteEquipajeEspecial() {
		assertTrue(cintaEspecial.admiteMaleta(equipajeEspecial));
	}

	@Test
	public void testCintaEspecialRechazaMaletaEstandar() {
		assertFalse(cintaEspecial.admiteMaleta(maletaEstandar1));
	}

	@Test
	public void testCintaEspecialRechazaMaletaCabina() {
		assertFalse(cintaEspecial.admiteMaleta(maletaCabina));
	}

	@Test
	public void testDepositarMaletaActualizaContadoresYCapacidad() {
		cintaConvencional.depositarMaleta(maletaEstandar1);
		assertEquals(1, cintaConvencional.getNumMaletas());
		assertEquals(2, cintaConvencional.getHuecosLibres());
		assertEquals(20.0, cintaConvencional.getPesoAcumulado(), ERROR_ADMISIBLE);
		assertEquals(40.0, cintaConvencional.getCapacidadLibre(), ERROR_ADMISIBLE);
	}

	@Test
	public void testDepositarMaletaMarcaEquipajePendienteYContiene() {
		cintaConvencional.depositarMaleta(maletaEstandar1);
		assertTrue(cintaConvencional.tieneEquipajePendiente());
		assertTrue(cintaConvencional.contieneMaleta(maletaEstandar1));
	}

	@Test
	public void testDepositarMaletaHastaLimiteExactoConDecimalesAvlSup() {
		CintaRecogida cintaDecimal = new CintaConvencional("CD", 0.3, 2);
		cintaDecimal.setOperativa(true);
		cintaDecimal.depositarMaleta(new MaletaEstandar("MD1", 0.1, "10x10x10"));
		cintaDecimal.depositarMaleta(new MaletaEstandar("MD2", 0.2, "10x10x10"));
		assertEquals(0.3, cintaDecimal.getPesoAcumulado(), ERROR_ADMISIBLE);
		assertEquals(0.0, cintaDecimal.getCapacidadLibre(), ERROR_ADMISIBLE);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testContieneMaletaNula() {
		cintaConvencional.contieneMaleta(null);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testDepositarMaletaNula() {
		cintaConvencional.depositarMaleta(null);
	}

	@Test(expected = IllegalStateException.class)
	public void testDepositarMaletaEnCintaNoOperativa() {
		cintaConvencional.setOperativa(false);
		cintaConvencional.depositarMaleta(maletaEstandar1);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testDepositarEquipajeEspecialEnCintaConvencional() {
		cintaConvencional.depositarMaleta(equipajeEspecial);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testDepositarMaletaEstandarEnCintaEspecial() {
		cintaEspecial.depositarMaleta(maletaEstandar1);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testDepositarMaletaCabinaEnCintaConvencional() {
		cintaConvencional.depositarMaleta(maletaCabina);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testDepositarMaletaCabinaEnCintaEspecial() {
		cintaEspecial.depositarMaleta(maletaCabina);
	}

	@Test(expected = IllegalStateException.class)
	public void testDepositarMaletaYaRecogida() {
		maletaEstandar1.registrarRecogida(horaRecogida);
		cintaConvencional.depositarMaleta(maletaEstandar1);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testDepositarMaletaDuplicada() {
		cintaConvencional.depositarMaleta(maletaEstandar1);
		cintaConvencional.depositarMaleta(maletaEstandar1);
	}

	@Test(expected = IllegalStateException.class)
	public void testDepositarMaletaSuperandoMaxMaletas() {
		cintaConvencional.depositarMaleta(new MaletaEstandar("A1", 10.0, DIM_PEQUENA));
		cintaConvencional.depositarMaleta(new MaletaEstandar("A2", 10.0, DIM_PEQUENA));
		cintaConvencional.depositarMaleta(new MaletaEstandar("A3", 10.0, DIM_PEQUENA));
		cintaConvencional.depositarMaleta(new MaletaEstandar("A4", 10.0, DIM_PEQUENA));
	}

	@Test(expected = IllegalArgumentException.class)
	public void testDepositarMaletaSuperandoPesoMaximo() {
		cintaConvencional.depositarMaleta(maletaEstandar1);
		cintaConvencional.depositarMaleta(maletaEstandar2);
		cintaConvencional.depositarMaleta(new MaletaEstandar("M3", 10.1, "30x30x20"));
	}

	@Test
	public void testRetirarMaletaLaEliminaYLiberaCapacidad() {
		cintaConvencional.depositarMaleta(maletaEstandar1);
		cintaConvencional.depositarMaleta(maletaEstandar2);
		cintaConvencional.retirarMaleta(maletaEstandar1, horaRecogida);
		assertFalse(cintaConvencional.contieneMaleta(maletaEstandar1));
		assertEquals(1, cintaConvencional.getNumMaletas());
		assertEquals(30.0, cintaConvencional.getPesoAcumulado(), ERROR_ADMISIBLE);
	}

	@Test
	public void testRetirarMaletaRegistraFechaRecogida() {
		cintaConvencional.depositarMaleta(maletaEstandar1);
		cintaConvencional.retirarMaleta(maletaEstandar1, horaRecogida);
		assertTrue(maletaEstandar1.isRecogida());
		assertEquals(horaRecogida, maletaEstandar1.getFechaHoraRecogida());
	}

	@Test
	public void testRetirarMaletaConCopiaMarcaAmbosObjetosComoRecogidos() {
		cintaConvencional.depositarMaleta(maletaEstandar1);
		Maleta copia = maletaEstandar1.clone();
		cintaConvencional.retirarMaleta(copia, horaRecogida);
		assertTrue(maletaEstandar1.isRecogida());
		assertTrue(copia.isRecogida());
	}
	
	@Test
	public void testRetirarMaletaConCopiaYaRecogidaNoFalla() {
		cintaConvencional.depositarMaleta(maletaEstandar1);
		Maleta copia = maletaEstandar1.clone();
		copia.registrarRecogida(horaRecogida);
		cintaConvencional.retirarMaleta(copia, horaRecogida);
		assertTrue(maletaEstandar1.isRecogida());
		assertFalse(cintaConvencional.contieneMaleta(maletaEstandar1));
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRetirarMaletaNula() {
		cintaConvencional.depositarMaleta(maletaEstandar1);
		cintaConvencional.retirarMaleta(null, horaRecogida);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRetirarMaletaFechaNula() {
		cintaConvencional.depositarMaleta(maletaEstandar1);
		cintaConvencional.retirarMaleta(maletaEstandar1, null);
	}

	@Test(expected = IllegalStateException.class)
	public void testRetirarMaletaDeCintaVacia() {
		cintaConvencional.retirarMaleta(maletaEstandar1, horaRecogida);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRetirarMaletaNoPresenteEnCinta() {
		cintaConvencional.depositarMaleta(maletaEstandar1);
		cintaConvencional.retirarMaleta(maletaEstandar2, horaRecogida);
	}

	@Test
	public void testGetMaletasDevuelveCopiaProfunda() {
		cintaConvencional.depositarMaleta(maletaEstandar1);
		Maleta[] devueltas = cintaConvencional.getMaletas();
		assertNotSame(maletaEstandar1, devueltas[0]);
		devueltas[0].registrarRecogida(horaRecogida);
		assertFalse(maletaEstandar1.isRecogida());
	}

	@Test
	public void testCloneRealizaCopiaProfundaDeMaletas() {
		cintaConvencional.depositarMaleta(maletaEstandar1);
		CintaRecogida copia = cintaConvencional.clone();
		copia.retirarMaleta(maletaEstandar1.clone(), horaRecogida);
		assertTrue(cintaConvencional.contieneMaleta(maletaEstandar1));
		assertFalse(maletaEstandar1.isRecogida());
	}

	@Test
	public void testEqualsMismoIdentificadorDistintaSubclaseEsFalse() {
		CintaRecogida especialMismoId = new CintaEspecial("C1", 60.0, 3);
		assertNotEquals(cintaConvencional, especialMismoId);
	}

	@Test
	public void testEqualsConNuloEsFalse() {
		assertNotEquals(cintaConvencional, null);
	}

	@Test
	public void testEqualsConOtroTipoEsFalse() {
		assertNotEquals(cintaConvencional, "C1");
	}
	
	@Test
	public void testEqualsReflexivo() {
		assertEquals(cintaConvencional, cintaConvencional);
	}
}
