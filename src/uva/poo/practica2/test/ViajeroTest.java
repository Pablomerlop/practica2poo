package uva.poo.practica2.test;

import static org.junit.Assert.*;

import es.uva.inf.poo.maps.GPSCoordinate;
import fabricante.externo.tarjeta.TarjetaEmbarque;
import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;
import uva.poo.practica2.AvionRegional;
import uva.poo.practica2.CintaConvencional;
import uva.poo.practica2.CintaRecogida;
import uva.poo.practica2.EquipajeEspecial;
import uva.poo.practica2.Maleta;
import uva.poo.practica2.MaletaCabina;
import uva.poo.practica2.MaletaEstandar;
import uva.poo.practica2.Viajero;
import uva.poo.practica2.Vuelo;

/**
 * Pruebas unitarias de la clase Viajero.
 * 
 * @author pablmer
 * @author seraran
 */
public class ViajeroTest {
	private static final String DNI_ANTONIO = "1234567Z";
	private static final String NOMBRE_ANTONIO = "Antonio";
	private static final String APELLIDOS_ANTONIO = "Gil Perez";
	private static final double ERROR_ADMISIBLE = 0.001;
	private static final String CLAVE_CREAR = "J1M6Nv65_B1R8T3X";
	private static final String CLAVE_AUTORIZAR = "G1bR13l1_A7k2M9P";

	private Viajero viajero;
	private Maleta maletaEstandar;
	private Maleta maletaCabina;
	private Maleta equipajeEspecial;
	private TarjetaEmbarque tarjeta;
	private LocalDateTime horaRecogida;

	@Before
	public void setUp() {
		viajero = new Viajero(DNI_ANTONIO, NOMBRE_ANTONIO, APELLIDOS_ANTONIO, 3);
		maletaEstandar = new MaletaEstandar("M1", 15.0, "50x40x20");
		maletaCabina = new MaletaCabina("M2", 8.0, "40x30x20");
		equipajeEspecial = new EquipajeEspecial("M3", 25.0, "140x30x30", "Esquís");
		tarjeta = new TarjetaEmbarque(CLAVE_CREAR);
		horaRecogida = LocalDateTime.of(2026, 10, 20, 19, 0);
	}

	@Test
	public void testEstadoInicialDatosPersonales() {
		assertEquals(DNI_ANTONIO, viajero.getIdentificador());
		assertEquals(NOMBRE_ANTONIO, viajero.getNombre());
		assertEquals(APELLIDOS_ANTONIO, viajero.getApellidos());
	}

	@Test
	public void testEstadoInicialSinTarjetaNiEmbarque() {
		assertFalse(viajero.tieneTarjetaEmbarque());
		assertFalse(viajero.isEmbarcado());
	}

	@Test
	public void testEstadoInicialSinMaletas() {
		assertEquals(0, viajero.getNumMaletas());
		assertEquals(0, viajero.getNumMaletasBodega());
		assertEquals(0.0, viajero.getPesoTotalEquipaje(), ERROR_ADMISIBLE);
		assertEquals(0.0, viajero.getPesoEquipajeBodega(), ERROR_ADMISIBLE);
		assertEquals(0, viajero.getMaletas().length);
	}

	@Test
	public void testInicializacionValidaCeroMaletasAvlInf() {
		Viajero v = new Viajero("71122334A", "Paco", "Sur", 0);
		assertEquals(0, v.getNumMaletas());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaDniNulo() {
		@SuppressWarnings("unused")
		Viajero v = new Viajero(null, NOMBRE_ANTONIO, APELLIDOS_ANTONIO, 1);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaDniVacio() {
		@SuppressWarnings("unused")
		Viajero v = new Viajero("  ", NOMBRE_ANTONIO, APELLIDOS_ANTONIO, 1);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaNombreNulo() {
		@SuppressWarnings("unused")
		Viajero v = new Viajero(DNI_ANTONIO, null, APELLIDOS_ANTONIO, 1);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaNombreVacio() {
		@SuppressWarnings("unused")
		Viajero v = new Viajero(DNI_ANTONIO, "   ", APELLIDOS_ANTONIO, 1);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaApellidosNulos() {
		@SuppressWarnings("unused")
		Viajero v = new Viajero(DNI_ANTONIO, NOMBRE_ANTONIO, null, 1);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaApellidosVacios() {
		@SuppressWarnings("unused")
		Viajero v = new Viajero(DNI_ANTONIO, NOMBRE_ANTONIO, "   ", 1);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaMaxMaletasNegativo() {
		@SuppressWarnings("unused")
		Viajero v = new Viajero(DNI_ANTONIO, NOMBRE_ANTONIO, APELLIDOS_ANTONIO, -1);
	}

	@Test(expected = IllegalStateException.class)
	public void testGetTarjetaSinAsignar() {
		viajero.getTarjetaEmbarque();
	}

	@Test
	public void testAsignarTarjetaRealizaCopiaDefensiva() {
		viajero.asignarTarjetaEmbarque(tarjeta);
		tarjeta.autorizaEmbarque(CLAVE_AUTORIZAR);
		assertFalse(viajero.isEmbarcado());
	}

	@Test
	public void testGetTarjetaDevuelveCopiaDefensiva() {
		viajero.asignarTarjetaEmbarque(tarjeta);
		TarjetaEmbarque copia = viajero.getTarjetaEmbarque();
		assertNotSame(tarjeta, copia);
		copia.autorizaEmbarque(CLAVE_AUTORIZAR);
		assertFalse(viajero.isEmbarcado());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testAsignarTarjetaNula() {
		viajero.asignarTarjetaEmbarque(null);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testAsignarTarjetaYaUsada() {
		tarjeta.autorizaEmbarque(CLAVE_AUTORIZAR);
		viajero.asignarTarjetaEmbarque(tarjeta);
	}

	@Test(expected = IllegalStateException.class)
	public void testAsignarTarjetaCuandoYaEmbarco() {
		viajero.embarcar(tarjeta, CLAVE_AUTORIZAR);
		viajero.asignarTarjetaEmbarque(new TarjetaEmbarque(CLAVE_CREAR));
	}

	@Test
	public void testFacturarMaletasDeDistintosTiposCalculaTotalesYBodega() {
		viajero.facturarMaleta(maletaEstandar);
		viajero.facturarMaleta(maletaCabina);
		viajero.facturarMaleta(equipajeEspecial);
		assertEquals(3, viajero.getNumMaletas());
		assertEquals(2, viajero.getNumMaletasBodega());
		assertEquals(48.0, viajero.getPesoTotalEquipaje(), ERROR_ADMISIBLE);
		assertEquals(40.0, viajero.getPesoEquipajeBodega(), ERROR_ADMISIBLE);
	}

	@Test
	public void testTieneMaletaFacturadaTrueYFalse() {
		viajero.facturarMaleta(maletaEstandar);
		assertTrue(viajero.tieneMaletaFacturada(maletaEstandar));
		assertFalse(viajero.tieneMaletaFacturada(maletaCabina));
	}

	@Test
	public void testGetMaletasDevuelveCopiaProfunda() {
		viajero.facturarMaleta(maletaEstandar);
		Maleta[] devueltas = viajero.getMaletas();
		assertNotSame(maletaEstandar, devueltas[0]);
		devueltas[0].registrarRecogida(horaRecogida);
		assertFalse(maletaEstandar.isRecogida());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testFacturarMaletaNula() {
		viajero.facturarMaleta(null);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testFacturarMaletaIdentificadorDuplicado() {
		viajero.facturarMaleta(maletaEstandar);
		viajero.facturarMaleta(new MaletaEstandar("M1", 10.0, "30x30x20"));
	}

	@Test(expected = IllegalStateException.class)
	public void testFacturarMaletaYaFacturadaPorOtroViajero() {
		viajero.facturarMaleta(maletaEstandar);
		Viajero otro = new Viajero("9999999X", "Ana", "Ruiz", 2);
		otro.facturarMaleta(maletaEstandar);
	}

	@Test(expected = IllegalStateException.class)
	public void testFacturarMaletaYaRecogida() {
		maletaEstandar.registrarRecogida(horaRecogida);
		viajero.facturarMaleta(maletaEstandar);
	}

	@Test(expected = IllegalStateException.class)
	public void testFacturarExcediendoMaxMaletas() {
		Viajero v = new Viajero("1111111A", "Luis", "Sanz", 1);
		v.facturarMaleta(maletaEstandar);
		v.facturarMaleta(maletaCabina);
	}

	@Test(expected = IllegalStateException.class)
	public void testFacturarDespuesDeEmbarcar() {
		viajero.embarcar(tarjeta, CLAVE_AUTORIZAR);
		viajero.facturarMaleta(maletaEstandar);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testTieneMaletaFacturadaNula() {
		viajero.tieneMaletaFacturada(null);
	}

	@Test
	public void testRecogerMaletaPropiaDeCinta() {
		viajero.facturarMaleta(maletaEstandar);
		CintaRecogida cinta = new CintaConvencional("C1", 100.0, 5);
		cinta.setOperativa(true);
		cinta.depositarMaleta(maletaEstandar);
		viajero.recogerMaleta(cinta, maletaEstandar, horaRecogida);
		assertTrue(maletaEstandar.isRecogida());
		assertFalse(cinta.contieneMaleta(maletaEstandar));
	}

	@Test
	public void testRecogerMaletaPasandoCopiaMarcaOriginalYCopia() {
		viajero.facturarMaleta(maletaEstandar);
		CintaRecogida cinta = new CintaConvencional("C1", 100.0, 5);
		cinta.setOperativa(true);
		cinta.depositarMaleta(maletaEstandar);
		Maleta copia = maletaEstandar.clone();
		viajero.recogerMaleta(cinta, copia, horaRecogida);
		assertTrue(maletaEstandar.isRecogida());
		assertTrue(copia.isRecogida());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRecogerMaletaCintaNula() {
		viajero.facturarMaleta(maletaEstandar);
		viajero.recogerMaleta(null, maletaEstandar, horaRecogida);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRecogerMaletaNula() {
		CintaRecogida cinta = new CintaConvencional("C1", 100.0, 5);
		viajero.recogerMaleta(cinta, null, horaRecogida);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRecogerMaletaFechaNula() {
		CintaRecogida cinta = new CintaConvencional("C1", 100.0, 5);
		viajero.facturarMaleta(maletaEstandar);
		viajero.recogerMaleta(cinta, maletaEstandar, null);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRecogerMaletaAjena() {
		CintaRecogida cinta = new CintaConvencional("C1", 100.0, 5);
		cinta.setOperativa(true);
		cinta.depositarMaleta(maletaEstandar);
		viajero.recogerMaleta(cinta, maletaEstandar, horaRecogida);
	}

	@Test
	public void testEmbarcarConTarjetaPrevia() {
		viajero.asignarTarjetaEmbarque(tarjeta);
		viajero.embarcar(CLAVE_AUTORIZAR);
		assertTrue(viajero.isEmbarcado());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testEmbarcarCredencialNula() {
		viajero.asignarTarjetaEmbarque(tarjeta);
		viajero.embarcar(null);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testEmbarcarCredencialVacia() {
		viajero.asignarTarjetaEmbarque(tarjeta);
		viajero.embarcar("   ");
	}

	@Test(expected = IllegalStateException.class)
	public void testEmbarcarSinTarjetaAsignada() {
		viajero.embarcar(CLAVE_AUTORIZAR);
	}

	@Test(expected = IllegalStateException.class)
	public void testEmbarcarDosVecesConTarjetaPrevia() {
		viajero.asignarTarjetaEmbarque(tarjeta);
		viajero.embarcar(CLAVE_AUTORIZAR);
		viajero.embarcar(CLAVE_AUTORIZAR);
	}

	@Test
	public void testEmbarcarProporcionandoTarjeta() {
		viajero.embarcar(tarjeta, CLAVE_AUTORIZAR);
		assertTrue(viajero.isEmbarcado());
		assertTrue(tarjeta.isEmbarcado());
		assertNotSame(tarjeta, viajero.getTarjetaEmbarque());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testEmbarcarConTarjetaNula() {
		viajero.embarcar(null, CLAVE_AUTORIZAR);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testEmbarcarConTarjetaYCredencialNula() {
		viajero.embarcar(tarjeta, null);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testEmbarcarConTarjetaYCredencialIncorrecta() {
		viajero.embarcar(tarjeta, "CLAVE_INCORRECTA");
	}

	@Test(expected = IllegalStateException.class)
	public void testEmbarcarConTarjetaYaUsada() {
		tarjeta.autorizaEmbarque(CLAVE_AUTORIZAR);
		viajero.embarcar(tarjeta, CLAVE_AUTORIZAR);
	}

	@Test
	public void testConstructorCopiaEsProfundoYDesvinculaVuelo() {
		viajero.facturarMaleta(maletaEstandar);
		viajero.embarcar(tarjeta, CLAVE_AUTORIZAR);
		Vuelo vuelo = new Vuelo("V1", new AvionRegional("EC-R", "ATR", 5, 20, 500.0, 20, 1500.0),
				LocalDateTime.of(2026, 10, 20, 10, 0), LocalDateTime.of(2026, 10, 20, 11, 0),
				new GPSCoordinate(41.706111, -4.851944), new GPSCoordinate(40.471926, -3.56264));
		vuelo.addViajero(viajero);

		Viajero copia = new Viajero(viajero);
		assertEquals(viajero, copia);
		assertNotSame(viajero, copia);
		assertTrue(copia.isEmbarcado());
		assertEquals(1, copia.getNumMaletas());

		Vuelo otroVuelo = new Vuelo("V2", new AvionRegional("EC-R2", "ATR", 5, 20, 500.0, 20, 1500.0),
				LocalDateTime.of(2026, 10, 21, 10, 0), LocalDateTime.of(2026, 10, 21, 11, 0),
				new GPSCoordinate(41.706111, -4.851944), new GPSCoordinate(40.471926, -3.56264));
		otroVuelo.addViajero(copia);
		assertEquals(1, otroVuelo.getNumViajeros());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testConstructorCopiaNulo() {
		@SuppressWarnings("unused")
		Viajero copia = new Viajero(null);
	}

	@Test
	public void testCloneRealizaCopiaProfundaDeMaletasYTarjeta() {
		viajero.facturarMaleta(maletaEstandar);
		viajero.asignarTarjetaEmbarque(tarjeta);
		Viajero copia = viajero.clone();
		copia.embarcar(CLAVE_AUTORIZAR);
		assertFalse(viajero.isEmbarcado());
		assertNotSame(viajero, copia);
	}

	@Test
	public void testEqualsPorIdentificador() {
		Viajero igual = new Viajero(DNI_ANTONIO, "Otro", "Nombre", 0);
		Viajero distinto = new Viajero("9999999X", NOMBRE_ANTONIO, APELLIDOS_ANTONIO, 3);
		assertEquals(viajero, igual);
		assertNotEquals(viajero, distinto);
		assertNotEquals(viajero, null);
		assertNotEquals(viajero, DNI_ANTONIO);
	}
	
	@Test
	public void testFacturarMaletaBodegaConVueloAsignado() {
		Vuelo vuelo = new Vuelo("V1", new AvionRegional("EC-R", "ATR", 5, 20, 500.0, 20, 1500.0),
				LocalDateTime.of(2026, 10, 20, 10, 0), LocalDateTime.of(2026, 10, 20, 11, 0),
				new GPSCoordinate(41.706111, -4.851944), new GPSCoordinate(40.471926, -3.56264));
		vuelo.addViajero(viajero);
		viajero.facturarMaleta(maletaEstandar);
		assertEquals(1, vuelo.getNumeroMaletasBodega());
	}

	@Test
	public void testFacturarMaletaCabinaConVueloAsignado() {
		Vuelo vuelo = new Vuelo("V1", new AvionRegional("EC-R", "ATR", 5, 20, 500.0, 20, 1500.0),
				LocalDateTime.of(2026, 10, 20, 10, 0), LocalDateTime.of(2026, 10, 20, 11, 0),
				new GPSCoordinate(41.706111, -4.851944), new GPSCoordinate(40.471926, -3.56264));
		vuelo.addViajero(viajero);
		viajero.facturarMaleta(maletaCabina);
		assertEquals(0, vuelo.getNumeroMaletasBodega());
		assertEquals(1, vuelo.getNumeroMaletasTotales());
	}

	@Test
	public void testRecogerMaletaConCopiaYaRecogidaNoFalla() {
		viajero.facturarMaleta(maletaEstandar);
		CintaRecogida cinta = new CintaConvencional("C1", 100.0, 5);
		cinta.setOperativa(true);
		cinta.depositarMaleta(maletaEstandar);
		Maleta copia = maletaEstandar.clone();
		copia.registrarRecogida(horaRecogida);
		viajero.recogerMaleta(cinta, copia, horaRecogida);
		assertTrue(maletaEstandar.isRecogida());
		assertFalse(cinta.contieneMaleta(maletaEstandar));
	}

	@Test(expected = IllegalArgumentException.class)
	public void testEmbarcarConTarjetaYCredencialVacia() {
		viajero.embarcar(tarjeta, "   ");
	}

	@Test(expected = IllegalStateException.class)
	public void testEmbarcarConTarjetaCuandoYaEmbarco() {
		viajero.embarcar(tarjeta, CLAVE_AUTORIZAR);
		viajero.embarcar(new TarjetaEmbarque(CLAVE_CREAR), CLAVE_AUTORIZAR);
	}

	@Test
	public void testEqualsReflexivo() {
		assertEquals(viajero, viajero);
	}

	@Test
	public void testToStringContieneIdentificador() {
		assertTrue(viajero.toString().contains(DNI_ANTONIO));
	}

}
