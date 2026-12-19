package uva.poo.practica2.test;

import static org.junit.Assert.*;

import es.uva.inf.poo.maps.GPSCoordinate;
import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;
import uva.poo.practica2.AeropuertoRegional;
import uva.poo.practica2.Avion;
import uva.poo.practica2.AvionCarga;
import uva.poo.practica2.AvionLargoRecorrido;
import uva.poo.practica2.AvionRegional;
import uva.poo.practica2.CintaConvencional;
import uva.poo.practica2.CintaEspecial;
import uva.poo.practica2.Vuelo;
import uva.poo.practica2.Aeropuerto;

/**
 * Pruebas unitarias de la clase AeropuertoRegional.
 * 
 * @author pablmer
 * @author seraran
 */
public class AeropuertoRegionalTest {

	private static final double ERROR_ADMISIBLE = 0.001;
	private GPSCoordinate coordVillanubla;
	private GPSCoordinate coordMadrid;
	private AeropuertoRegional aeropuerto;
	private Avion avionRegionalValido;
	private Avion avionRegionalPistaLarga;
	private Avion avionLargo;
	private Avion avionCarga;

	@Before
	public void setUp() {
		coordVillanubla = new GPSCoordinate(41.706111, -4.851944);
		coordMadrid = new GPSCoordinate(40.471926, -3.56264);
		aeropuerto = new AeropuertoRegional("Villanubla", "VLL", "Carretera Adanero",
				coordVillanubla, "España", new double[] { 2000.0, 2500.0 }, 4, 3, 180.0);

		avionRegionalValido = new AvionRegional("EC-R1", "ATR 72", 10, 50, 1500.0, 60, 2500.0);
		avionRegionalPistaLarga = new AvionRegional("EC-R2", "Embraer", 10, 60, 1500.0, 60, 2600.0);
		avionLargo = new AvionLargoRecorrido("EC-L1", "A350", 10, 20, 150, 10000.0, 300, 3200.0);
		avionCarga = new AvionCarga("EC-C1", "B747F", 2, 20000.0, 200, 3200.0);
	}

	@Test
	public void testEstadoInicialTasaFijaYControlFronteras() {
		assertEquals(180.0, aeropuerto.getTasaFija(), ERROR_ADMISIBLE);
		assertFalse(aeropuerto.tieneControlFronteras());
	}

	@Test
	public void testInicializacionValidaPistaLimiteSuperiorAvlSup() {
		AeropuertoRegional a = new AeropuertoRegional("Burgos", "RGS", "Villafría",
				coordVillanubla, "España", new double[] { 2999.9 }, 2,
				AeropuertoRegional.MAX_CINTAS_REGIONAL, 100.0);
		assertEquals(2999.9, a.getLongitudPistaMaxima(), ERROR_ADMISIBLE);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaNombreNulo() {
		@SuppressWarnings("unused")
		AeropuertoRegional a = new AeropuertoRegional(null, "VLL", "Dir",
				coordVillanubla, "España", new double[] { 2000.0 }, 2, 2, 100.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaIataCorto() {
		@SuppressWarnings("unused")
		AeropuertoRegional a = new AeropuertoRegional("Vll", "VL", "Dir",
				coordVillanubla, "España", new double[] { 2000.0 }, 2, 2, 100.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaIataConDigito() {
		@SuppressWarnings("unused")
		AeropuertoRegional a = new AeropuertoRegional("Vll", "V1L", "Dir",
				coordVillanubla, "España", new double[] { 2000.0 }, 2, 2, 100.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaCoordenadasNulas() {
		@SuppressWarnings("unused")
		AeropuertoRegional a = new AeropuertoRegional("Vll", "VLL", "Dir",
				null, "España", new double[] { 2000.0 }, 2, 2, 100.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaPistasNulas() {
		@SuppressWarnings("unused")
		AeropuertoRegional a = new AeropuertoRegional("Vll", "VLL", "Dir",
				coordVillanubla, "España", null, 2, 2, 100.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaSinPistas() {
		@SuppressWarnings("unused")
		AeropuertoRegional a = new AeropuertoRegional("Vll", "VLL", "Dir",
				coordVillanubla, "España", new double[0], 2, 2, 100.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaPistaCeroAvlInf() {
		@SuppressWarnings("unused")
		AeropuertoRegional a = new AeropuertoRegional("Vll", "VLL", "Dir",
				coordVillanubla, "España", new double[] { 0.0 }, 2, 2, 100.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaPistaIgualALimiteAvlSup() {
		@SuppressWarnings("unused")
		AeropuertoRegional a = new AeropuertoRegional("Vll", "VLL", "Dir",
				coordVillanubla, "España", new double[] { AeropuertoRegional.LONGITUD_MAXIMA_PISTA_CORTA },
				2, 2, 100.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaMaxCintasSuperaTresAvlSup() {
		@SuppressWarnings("unused")
		AeropuertoRegional a = new AeropuertoRegional("Vll", "VLL", "Dir",
				coordVillanubla, "España", new double[] { 2000.0 }, 2,
				AeropuertoRegional.MAX_CINTAS_REGIONAL + 1, 100.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaTasaFijaCeroAvlInf() {
		@SuppressWarnings("unused")
		AeropuertoRegional a = new AeropuertoRegional("Vll", "VLL", "Dir",
				coordVillanubla, "España", new double[] { 2000.0 }, 2, 2, 0.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaTasaFijaNegativa() {
		@SuppressWarnings("unused")
		AeropuertoRegional a = new AeropuertoRegional("Vll", "VLL", "Dir",
				coordVillanubla, "España", new double[] { 2000.0 }, 2, 2, -50.0);
	}
	
	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaNombreEspacios() {
		@SuppressWarnings("unused")
		AeropuertoRegional a = new AeropuertoRegional("   ", "VLL", "Dir",
				coordVillanubla, "España", new double[] { 2000.0 }, 2, 2, 100.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaIataNulo() {
		@SuppressWarnings("unused")
		AeropuertoRegional a = new AeropuertoRegional("Vll", null, "Dir",
				coordVillanubla, "España", new double[] { 2000.0 }, 2, 2, 100.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaMaxVuelosCeroAvlInf() {
		@SuppressWarnings("unused")
		AeropuertoRegional a = new AeropuertoRegional("Vll", "VLL", "Dir",
				coordVillanubla, "España", new double[] { 2000.0 }, 0, 2, 100.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaMaxCintasCeroAvlInf() {
		@SuppressWarnings("unused")
		AeropuertoRegional a = new AeropuertoRegional("Vll", "VLL", "Dir",
				coordVillanubla, "España", new double[] { 2000.0 }, 2, 0, 100.0);
	}

	@Test
	public void testAdmiteAvionRegionalConPistaExactaAvlSup() {
		assertTrue(aeropuerto.admiteAvion(avionRegionalValido));
	}

	@Test
	public void testRechazaAvionRegionalConPistaMayorALaDisponible() {
		assertFalse(aeropuerto.admiteAvion(avionRegionalPistaLarga));
	}

	@Test
	public void testRechazaAvionLargoRecorrido() {
		assertFalse(aeropuerto.admiteAvion(avionLargo));
	}

	@Test
	public void testRechazaAvionCarga() {
		assertFalse(aeropuerto.admiteAvion(avionCarga));
	}

	@Test(expected = IllegalArgumentException.class)
	public void testAdmiteAvionNulo() {
		aeropuerto.admiteAvion(null);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testAddVueloRechazaAvionDeCarga() {
		Vuelo vueloCarga = new Vuelo("C01", avionCarga,
				LocalDateTime.of(2026, 10, 20, 10, 0), LocalDateTime.of(2026, 10, 20, 12, 0),
				coordMadrid, coordVillanubla);
		aeropuerto.addVuelo(vueloCarga);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testAddVueloRechazaAvionConPistaInsuficiente() {
		Vuelo vueloPista = new Vuelo("R02", avionRegionalPistaLarga,
				LocalDateTime.of(2026, 10, 20, 10, 0), LocalDateTime.of(2026, 10, 20, 12, 0),
				coordMadrid, coordVillanubla);
		aeropuerto.addVuelo(vueloPista);
	}

	@Test
	public void testAdmiteCintaConvencional() {
		assertTrue(aeropuerto.admiteCinta(new CintaConvencional("C1", 500.0, 20)));
	}
	
	@Test
	public void testReferenciaAeropuertoAplicaReglasDeAdmisionRegional() {
		Aeropuerto aeropuertoGenerico = aeropuerto;
		assertTrue(aeropuertoGenerico.admiteAvion(avionRegionalValido));
		assertFalse(aeropuertoGenerico.admiteAvion(avionCarga));
	}

	@Test
	public void testReferenciaAeropuertoSoloAdmiteCintaConvencional() {
		Aeropuerto aeropuertoGenerico = aeropuerto;
		assertTrue(aeropuertoGenerico.admiteCinta(new CintaConvencional("CC1", 300.0, 10)));
		assertFalse(aeropuertoGenerico.admiteCinta(new CintaEspecial("CE1", 300.0, 10)));
	}

	@Test
	public void testReferenciaAeropuertoCalculaTasaNocturnaRegional() {
		Aeropuerto aeropuertoGenerico = aeropuerto;
		Vuelo vueloNocturno = new Vuelo("VN1", avionRegionalValido,
				LocalDateTime.of(2026, 10, 20, 20, 0), LocalDateTime.of(2026, 10, 20, 22, 0),
				coordMadrid, coordVillanubla);
		assertEquals(180.0 * AeropuertoRegional.MULTIPLICADOR_FUERA_HORARIO,
				aeropuertoGenerico.calcularTasaAterrizaje(vueloNocturno), ERROR_ADMISIBLE);
	}


	@Test
	public void testRechazaCintaEspecial() {
		assertFalse(aeropuerto.admiteCinta(new CintaEspecial("CE1", 500.0, 20)));
	}

	@Test(expected = IllegalArgumentException.class)
	public void testAdmiteCintaNula() {
		aeropuerto.admiteCinta(null);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testAddCintaRechazaCintaEspecial() {
		aeropuerto.addCinta(new CintaEspecial("CE1", 500.0, 20));
	}

	@Test(expected = IllegalStateException.class)
	public void testAddCintaExcediendoLimiteTresCintas() {
		aeropuerto.addCinta(new CintaConvencional("C1", 200.0, 10));
		aeropuerto.addCinta(new CintaConvencional("C2", 200.0, 10));
		aeropuerto.addCinta(new CintaConvencional("C3", 200.0, 10));
		aeropuerto.addCinta(new CintaConvencional("C4", 200.0, 10));
	}

	@Test
	public void testCalcularTasaAterrizajeInicioDiurnoExactoAvlInf() {
		Vuelo vuelo = new Vuelo("V07", avionRegionalValido,
				LocalDateTime.of(2026, 10, 20, 5, 30), LocalDateTime.of(2026, 10, 20, 7, 0),
				coordMadrid, coordVillanubla);
		assertEquals(180.0, aeropuerto.calcularTasaAterrizaje(vuelo), ERROR_ADMISIBLE);
	}

	@Test
	public void testCalcularTasaAterrizajeHorarioDiurnoCentral() {
		Vuelo vuelo = new Vuelo("V14", avionRegionalValido,
				LocalDateTime.of(2026, 10, 20, 12, 30), LocalDateTime.of(2026, 10, 20, 14, 0),
				coordMadrid, coordVillanubla);
		assertEquals(180.0, aeropuerto.calcularTasaAterrizaje(vuelo), ERROR_ADMISIBLE);
	}

	@Test
	public void testCalcularTasaAterrizajeFinDiurnoExactoAvlSup() {
		Vuelo vuelo = new Vuelo("V20", avionRegionalValido,
				LocalDateTime.of(2026, 10, 20, 18, 30), LocalDateTime.of(2026, 10, 20, 20, 0),
				coordMadrid, coordVillanubla);
		assertEquals(180.0, aeropuerto.calcularTasaAterrizaje(vuelo), ERROR_ADMISIBLE);
	}

	@Test
	public void testCalcularTasaAterrizajeAntesDeInicioDiurnoAvlInf() {
		Vuelo vuelo = new Vuelo("V06", avionRegionalValido,
				LocalDateTime.of(2026, 10, 20, 5, 30), LocalDateTime.of(2026, 10, 20, 6, 59),
				coordMadrid, coordVillanubla);
		assertEquals(180.0 * AeropuertoRegional.MULTIPLICADOR_FUERA_HORARIO,
				aeropuerto.calcularTasaAterrizaje(vuelo), ERROR_ADMISIBLE);
	}

	@Test
	public void testCalcularTasaAterrizajeDespuesDeFinDiurnoAvlSup() {
		Vuelo vuelo = new Vuelo("V21", avionRegionalValido,
				LocalDateTime.of(2026, 10, 20, 18, 30), LocalDateTime.of(2026, 10, 20, 20, 1),
				coordMadrid, coordVillanubla);
		assertEquals(180.0 * AeropuertoRegional.MULTIPLICADOR_FUERA_HORARIO,
				aeropuerto.calcularTasaAterrizaje(vuelo), ERROR_ADMISIBLE);
	}

	@Test
	public void testCalcularTasaAterrizajeMedianoche() {
		Vuelo vuelo = new Vuelo("V00", avionRegionalValido,
				LocalDateTime.of(2026, 10, 19, 22, 30), LocalDateTime.of(2026, 10, 20, 0, 0),
				coordMadrid, coordVillanubla);
		assertEquals(180.0 * AeropuertoRegional.MULTIPLICADOR_FUERA_HORARIO,
				aeropuerto.calcularTasaAterrizaje(vuelo), ERROR_ADMISIBLE);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testCalcularTasaAterrizajeVueloNulo() {
		aeropuerto.calcularTasaAterrizaje(null);
	}

	@Test
	public void testConstructorCopiaEsProfundo() {
		aeropuerto.addCinta(new CintaConvencional("C1", 200.0, 10));
		AeropuertoRegional copia = new AeropuertoRegional(aeropuerto);
		copia.eliminarCinta("C1");
		assertEquals(aeropuerto, copia);
		assertNotSame(aeropuerto, copia);
		assertEquals(1, aeropuerto.getCintas().length);
		assertEquals(0, copia.getCintas().length);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testConstructorCopiaNulo() {
		@SuppressWarnings("unused")
		AeropuertoRegional copia = new AeropuertoRegional(null);
	}

	@Test
	public void testCloneEsProfundo() {
		aeropuerto.addCinta(new CintaConvencional("C1", 200.0, 10));
		AeropuertoRegional copia = aeropuerto.clone();
		copia.setCintaOperativa("C1", true);
		assertFalse(aeropuerto.getCinta("C1").isOperativa());
		assertTrue(copia.getCinta("C1").isOperativa());
	}

	@Test
	public void testToStringContieneClaseYIata() {
		assertTrue(aeropuerto.toString().contains("AeropuertoRegional"));
		assertTrue(aeropuerto.toString().contains("VLL"));
	}
}
