package uva.poo.practica2.test;

import static org.junit.Assert.*;

import es.uva.inf.poo.maps.GPSCoordinate;
import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;
import uva.poo.practica2.AeropuertoInternacional;
import uva.poo.practica2.Avion;
import uva.poo.practica2.AvionCarga;
import uva.poo.practica2.AvionLargoRecorrido;
import uva.poo.practica2.AvionRegional;
import uva.poo.practica2.CintaConvencional;
import uva.poo.practica2.CintaEspecial;
import uva.poo.practica2.EquipajeEspecial;
import uva.poo.practica2.MaletaEstandar;
import uva.poo.practica2.Viajero;
import uva.poo.practica2.Vuelo;

/**
 * Pruebas unitarias de la clase AeropuertoInternacional.
 * 
 * @author pablmer
 * @author seraran
 */
public class AeropuertoInternacionalTest {
	private static final String NOMBRE_BARAJAS = "Barajas";
	private static final String PAIS = "España";
	private static final double ERROR_ADMISIBLE = 0.001;
	
	private GPSCoordinate coordMadrid;
	private GPSCoordinate coordNuevaYork;
	private AeropuertoInternacional aeropuerto;
	private Avion avionRegional;
	private Avion avionLargo;
	private Avion avionCarga;
	private Avion avionPistaExcesiva;

	@Before
	public void setUp() {
		coordMadrid = new GPSCoordinate(40.471926, -3.56264);
		coordNuevaYork = new GPSCoordinate(40.641311, -73.778139);
		aeropuerto = new AeropuertoInternacional(NOMBRE_BARAJAS, "MAD", "Av. Hispanidad",
				coordMadrid, PAIS, new double[] { 3600.0, 4000.0 }, 5, 6, 500.0, 3.0);

		avionRegional = new AvionRegional("EC-REG", "CRJ-900", 10, 50, 1500.0, 80, 2100.0);
		avionLargo = new AvionLargoRecorrido("EC-LRG", "A350", 20, 40, 200, 12000.0, 300, 4000.0);
		avionCarga = new AvionCarga("EC-CRG", "B747F", 2, 40000.0, 500, 3800.0);
		avionPistaExcesiva = new AvionLargoRecorrido("EC-XL", "A380", 20, 60, 400, 20000.0, 500, 4100.0);
	}

	@Test
	public void testEstadoInicialTarifasYControlFronteras() {
		assertEquals(500.0, aeropuerto.getTasaFija(), ERROR_ADMISIBLE);
		assertEquals(3.0, aeropuerto.getImportePorKg(), ERROR_ADMISIBLE);
		assertTrue(aeropuerto.tieneControlFronteras());
	}

	@Test
	public void testInicializacionValidaPistasLimiteInferiorAvlInf() {
		AeropuertoInternacional a = new AeropuertoInternacional("El Prat", "BCN", "Prat",
				coordMadrid, PAIS, new double[] { 3500.1, 3500.1 }, 2, 2, 100.0, 0.5);
		assertEquals(2, a.getNumPistas());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaMenosDeDosPistasAvlInf() {
		@SuppressWarnings("unused")
		AeropuertoInternacional a = new AeropuertoInternacional(NOMBRE_BARAJAS, "MAD", "Av",
				coordMadrid, PAIS, new double[] { 3800.0 }, 2, 2, 500.0, 3.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaPistaIgualALimiteAvlInf() {
		@SuppressWarnings("unused")
		AeropuertoInternacional a = new AeropuertoInternacional(NOMBRE_BARAJAS, "MAD", "Av",
				coordMadrid, PAIS,
				new double[] { AeropuertoInternacional.LONGITUD_MINIMA_PISTA_LARGA, 4000.0 },
				2, 2, 500.0, 3.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaTasaFijaCeroAvlInf() {
		@SuppressWarnings("unused")
		AeropuertoInternacional a = new AeropuertoInternacional(NOMBRE_BARAJAS, "MAD", "Av",
				coordMadrid, PAIS, new double[] { 3600.0, 4000.0 }, 2, 2, 0.0, 3.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaImportePorKgCeroAvlInf() {
		@SuppressWarnings("unused")
		AeropuertoInternacional a = new AeropuertoInternacional(NOMBRE_BARAJAS, "MAD", "Av",
				coordMadrid, PAIS, new double[] { 3600.0, 4000.0 }, 2, 2, 500.0, 0.0);
	}

	@Test
	public void testAdmiteAvionRegional() {
		assertTrue(aeropuerto.admiteAvion(avionRegional));
	}

	@Test
	public void testAdmiteAvionLargoRecorridoEnLimiteExactoAvlSup() {
		assertTrue(aeropuerto.admiteAvion(avionLargo));
	}

	@Test
	public void testAdmiteAvionCarga() {
		assertTrue(aeropuerto.admiteAvion(avionCarga));
	}

	@Test
	public void testRechazaAvionQueExcedePistaMaxima() {
		assertFalse(aeropuerto.admiteAvion(avionPistaExcesiva));
	}

	@Test(expected = IllegalArgumentException.class)
	public void testAdmiteAvionNulo() {
		aeropuerto.admiteAvion(null);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testAddVueloRechazaAvionConPistaInsuficiente() {
		Vuelo vuelo = new Vuelo("XL01", avionPistaExcesiva,
				LocalDateTime.of(2026, 10, 20, 10, 0), LocalDateTime.of(2026, 10, 20, 18, 0),
				coordNuevaYork, coordMadrid);
		aeropuerto.addVuelo(vuelo);
	}

	@Test
	public void testAdmiteCintaConvencionalYEspecial() {
		assertTrue(aeropuerto.admiteCinta(new CintaConvencional("CC1", 500.0, 20)));
		assertTrue(aeropuerto.admiteCinta(new CintaEspecial("CE1", 500.0, 20)));
	}

	@Test(expected = IllegalArgumentException.class)
	public void testAdmiteCintaNula() {
		aeropuerto.admiteCinta(null);
	}

	@Test
	public void testPermiteRegistrarYAsignarCintaConvencionalYEspecialAlMismoVuelo() {
		Vuelo vuelo = new Vuelo("IB01", avionLargo,
				LocalDateTime.of(2026, 10, 20, 10, 0), LocalDateTime.of(2026, 10, 20, 18, 0),
				coordNuevaYork, coordMadrid);
		aeropuerto.addVuelo(vuelo);

		CintaConvencional cc = new CintaConvencional("CC1", 500.0, 20);
		CintaEspecial ce = new CintaEspecial("CE1", 500.0, 20);
		cc.setOperativa(true);
		ce.setOperativa(true);
		aeropuerto.addCinta(cc);
		aeropuerto.addCinta(ce);

		aeropuerto.asignarCintaAVuelo("IB01", cc);
		aeropuerto.asignarCintaAVuelo("IB01", ce);
		assertEquals(2, aeropuerto.getVuelo("IB01").getCintasAsignadas().length);
	}

	@Test
	public void testCalcularTasaAterrizajeSinEquipaje() {
		Vuelo vuelo = new Vuelo("IB01", avionLargo,
				LocalDateTime.of(2026, 10, 20, 10, 0), LocalDateTime.of(2026, 10, 20, 18, 0),
				coordNuevaYork, coordMadrid);
		assertEquals(500.0, aeropuerto.calcularTasaAterrizaje(vuelo), ERROR_ADMISIBLE);
	}

	@Test
	public void testCalcularTasaAterrizajeConEquipaje() {
		Vuelo vuelo = new Vuelo("IB02", avionLargo,
				LocalDateTime.of(2026, 10, 20, 10, 0), LocalDateTime.of(2026, 10, 20, 18, 0),
				coordNuevaYork, coordMadrid);
		Viajero viajero = new Viajero("111A", "Ana", "Gil", 2);
		viajero.facturarMaleta(new MaletaEstandar("M1", 20.0, "50x40x20"));
		viajero.facturarMaleta(new EquipajeEspecial("EE1", 30.0, "140x30x30", "Esquís"));
		vuelo.addViajero(viajero);
		assertEquals(650.0, aeropuerto.calcularTasaAterrizaje(vuelo), ERROR_ADMISIBLE);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testCalcularTasaAterrizajeVueloNulo() {
		aeropuerto.calcularTasaAterrizaje(null);
	}

	@Test
	public void testConstructorCopiaEsProfundo() {
		aeropuerto.addCinta(new CintaEspecial("CE1", 500.0, 10));
		AeropuertoInternacional copia = new AeropuertoInternacional(aeropuerto);
		copia.eliminarCinta("CE1");
		assertEquals(aeropuerto, copia);
		assertNotSame(aeropuerto, copia);
		assertEquals(1, aeropuerto.getCintas().length);
		assertEquals(0, copia.getCintas().length);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testConstructorCopiaNulo() {
		@SuppressWarnings("unused")
		AeropuertoInternacional copia = new AeropuertoInternacional(null);
	}

	@Test
	public void testCloneEsProfundo() {
		aeropuerto.addCinta(new CintaEspecial("CE1", 500.0, 10));
		AeropuertoInternacional copia = aeropuerto.clone();
		copia.setCintaOperativa("CE1", true);
		assertFalse(aeropuerto.getCinta("CE1").isOperativa());
		assertTrue(copia.getCinta("CE1").isOperativa());
	}

	@Test
	public void testToStringContieneClaseYIata() {
		assertTrue(aeropuerto.toString().contains("AeropuertoInternacional"));
		assertTrue(aeropuerto.toString().contains("MAD"));
	}
}
