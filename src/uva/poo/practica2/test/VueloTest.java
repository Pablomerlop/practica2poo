package uva.poo.practica2.test;

import static org.junit.Assert.*;

import es.uva.inf.poo.maps.GPSCoordinate;
import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;
import uva.poo.practica2.Aeropuerto;
import uva.poo.practica2.AeropuertoInternacional;
import uva.poo.practica2.AeropuertoRegional;
import uva.poo.practica2.Avion;
import uva.poo.practica2.AvionCarga;
import uva.poo.practica2.AvionLargoRecorrido;
import uva.poo.practica2.AvionRegional;
import uva.poo.practica2.CintaConvencional;
import uva.poo.practica2.CintaEspecial;
import uva.poo.practica2.CintaRecogida;
import uva.poo.practica2.EquipajeEspecial;
import uva.poo.practica2.Maleta;
import uva.poo.practica2.MaletaCabina;
import uva.poo.practica2.MaletaEstandar;
import uva.poo.practica2.Viajero;
import uva.poo.practica2.Vuelo;

/**
 * Pruebas unitarias de la clase Vuelo.
 * 
 * @author pablmer
 * @author seraran
 */
public class VueloTest {

	private static final double ERROR_ADMISIBLE = 0.001;
	private GPSCoordinate coordValladolid;
	private GPSCoordinate coordMadrid;
	private GPSCoordinate coordNuevaYork;
	private LocalDateTime salida;
	private LocalDateTime llegadaDiurna;
	private LocalDateTime llegadaNocturna;
	private Avion avionRegional;
	private Avion avionLargo;
	private Avion avionCarga;
	private Vuelo vueloCorto;
	private Vuelo vueloLargo;
	private Vuelo vueloCarga;

	@Before
	public void setUp() {
		coordValladolid = new GPSCoordinate(41.706111, -4.851944);
		coordMadrid = new GPSCoordinate(40.471926, -3.56264);
		coordNuevaYork = new GPSCoordinate(40.641311, -73.778139);
		salida = LocalDateTime.of(2026, 10, 20, 10, 0);
		llegadaDiurna = LocalDateTime.of(2026, 10, 20, 12, 0);
		llegadaNocturna = LocalDateTime.of(2026, 10, 20, 22, 0);

		avionRegional = new AvionRegional("EC-REG", "CRJ-900", 1, 2, 100.0, 2, 2200.0);
		avionLargo = new AvionLargoRecorrido("EC-LRG", "A350", 2, 2, 4, 500.0, 10, 3200.0);
		avionCarga = new AvionCarga("EC-CRG", "B747F", 2, 20000.0, 500, 3300.0);

		vueloCorto = new Vuelo("REG01", avionRegional, salida, llegadaDiurna, coordValladolid, coordMadrid);
		vueloLargo = new Vuelo("LRG01", avionLargo, salida, llegadaDiurna, coordMadrid, coordNuevaYork);
		vueloCarga = new Vuelo("CRG01", avionCarga, salida, llegadaDiurna, coordMadrid, coordNuevaYork);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testConstructorRechazaAvionRegionalEnDistanciaLarga() {
		@SuppressWarnings("unused")
		Vuelo v = new Vuelo("ERR01", avionRegional, salida, llegadaDiurna, coordMadrid, coordNuevaYork);
	}

	@Test
	public void testConstructorAdmiteAvionLargoEnDistanciaLarga() {
		assertTrue(vueloLargo.getDistancia() > AvionRegional.DISTANCIA_MAXIMA_KM);
		assertEquals("LRG01", vueloLargo.getCodigo());
	}

	@Test
	public void testConstructorAdmiteAvionCargaEnDistanciaLarga() {
		assertEquals("CRG01", vueloCarga.getCodigo());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testSetPosicionLlegadaRechazaDestinoLejanoEnRegional() {
		vueloCorto.setPosicionLlegada(coordNuevaYork);
	}

	@Test
	public void testSetPosicionLlegadaPermiteDestinoLejanoEnLargoRecorrido() {
		vueloLargo.setPosicionLlegada(coordValladolid);
		assertEquals(coordValladolid, vueloLargo.getPosicionLlegada());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRedistribuirPlazasRegionalRechazaPrimera() {
		vueloCorto.redistribuirPlazasAvion(1, 1, 1);
	}

	@Test
	public void testRedistribuirPlazasLargoRecorridoAdmitePrimera() {
		vueloLargo.redistribuirPlazasAvion(4, 2, 2);
		assertEquals(4, vueloLargo.getAvion().getPlazasPrimera());
	}

	@Test
	public void testRedistribuirPlazasCargaAdmiteCeroPlazas() {
		vueloCarga.redistribuirPlazasAvion(0, 0, 0);
		assertEquals(0, vueloCarga.getAvion().getPlazasTotales());
	}

	@Test(expected = IllegalStateException.class)
	public void testAsignarCintaRechazadaEnAvionCarga() {
		CintaRecogida cinta = new CintaConvencional("C1", 200.0, 10);
		cinta.setOperativa(true);
		vueloCarga.asignarCinta(cinta);
	}

	@Test(expected = IllegalStateException.class)
	public void testDescargarEquipajeRechazadoEnAvionCarga() {
		vueloCarga.descargarEquipajeEnCinta();
	}

	@Test
	public void testMaletaCabinaNoConsumeBultosDeBodega() {
		Viajero viajero = new Viajero("111A", "Ana", "Gil", 3);
		viajero.facturarMaleta(new MaletaEstandar("M1", 10.0, "50x40x20"));
		viajero.facturarMaleta(new MaletaEstandar("M2", 10.0, "50x40x20"));
		viajero.facturarMaleta(new MaletaCabina("MC1", 5.0, "40x30x20"));
		vueloCorto.addViajero(viajero);
		assertEquals(3, vueloCorto.getNumeroMaletasTotales());
		assertEquals(2, vueloCorto.getNumeroMaletasBodega());
	}

	@Test
	public void testDescargaEnCintasDistribuyePorTipoYOmiteCabina() {
		Viajero viajero = new Viajero("111A", "Ana", "Gil", 3);
		Maleta estandar = new MaletaEstandar("M1", 20.0, "50x40x20");
		Maleta cabina = new MaletaCabina("MC1", 8.0, "40x30x20");
		Maleta especial = new EquipajeEspecial("EE1", 35.0, "150x40x30", "Bicicleta");
		viajero.facturarMaleta(estandar);
		viajero.facturarMaleta(cabina);
		viajero.facturarMaleta(especial);
		vueloLargo.addViajero(viajero);

		CintaRecogida convencional = new CintaConvencional("CC1", 100.0, 5);
		CintaRecogida cintaEspecial = new CintaEspecial("CE1", 100.0, 5);
		convencional.setOperativa(true);
		cintaEspecial.setOperativa(true);
		vueloLargo.asignarCinta(convencional);
		vueloLargo.asignarCinta(cintaEspecial);

		vueloLargo.descargarEquipajeEnCinta();

		assertTrue(convencional.contieneMaleta(estandar));
		assertEquals(1, convencional.getNumMaletas());
		assertTrue(cintaEspecial.contieneMaleta(especial));
		assertEquals(1, cintaEspecial.getNumMaletas());
		assertFalse(convencional.contieneMaleta(cabina));
		assertFalse(cintaEspecial.contieneMaleta(cabina));
	}

	@Test(expected = IllegalStateException.class)
	public void testDescargaFallaSinCintaCompatibleParaEspecial() {
		Viajero viajero = new Viajero("111A", "Ana", "Gil", 2);
		viajero.facturarMaleta(new MaletaEstandar("M1", 15.0, "50x40x20"));
		viajero.facturarMaleta(new EquipajeEspecial("EE1", 30.0, "140x30x30", "Esquís"));
		vueloLargo.addViajero(viajero);

		CintaRecogida convencional = new CintaConvencional("CC1", 100.0, 5);
		convencional.setOperativa(true);
		vueloLargo.asignarCinta(convencional);

		vueloLargo.descargarEquipajeEnCinta();
	}

	@Test
	public void testDescargaFallidaEsAtomica() {
		Viajero viajero = new Viajero("111A", "Ana", "Gil", 2);
		viajero.facturarMaleta(new MaletaEstandar("M1", 15.0, "50x40x20"));
		viajero.facturarMaleta(new EquipajeEspecial("EE1", 30.0, "140x30x30", "Esquís"));
		vueloLargo.addViajero(viajero);

		CintaRecogida convencional = new CintaConvencional("CC1", 100.0, 5);
		convencional.setOperativa(true);
		vueloLargo.asignarCinta(convencional);

		boolean excepcionLanzada = false;
		try {
			vueloLargo.descargarEquipajeEnCinta();
		} catch (IllegalStateException e) {
			excepcionLanzada = true;
		}
		assertTrue(excepcionLanzada);
		assertEquals(0, convencional.getNumMaletas());
		assertFalse(vueloLargo.isEquipajeDescargado());
	}

	@Test
	public void testTasaAterrizajeEnAeropuertoInternacional() {
		Aeropuerto destino = new AeropuertoInternacional("Barajas", "MAD", "Av. Hispanidad",
				coordMadrid, "España", new double[] { 3800.0, 4100.0 }, 5, 5, 500.0, 2.5);
		Viajero viajero = new Viajero("111A", "Ana", "Gil", 1);
		viajero.facturarMaleta(new MaletaEstandar("M1", 20.0, "50x40x20"));
		vueloCorto.addViajero(viajero);
		destino.addVuelo(vueloCorto);
		assertEquals(550.0, vueloCorto.getTasaAterrizaje(), ERROR_ADMISIBLE);
	}

	@Test
	public void testTasaAterrizajeEnAeropuertoRegionalDiurno() {
		Aeropuerto destino = new AeropuertoRegional("Villanubla", "VLL", "Carretera",
				coordValladolid, "España", new double[] { 2500.0 }, 5, 3, 200.0);
		Vuelo llegadaVll = new Vuelo("REG02", avionRegional, salida, llegadaDiurna, coordMadrid, coordValladolid);
		destino.addVuelo(llegadaVll);
		assertEquals(200.0, llegadaVll.getTasaAterrizaje(), ERROR_ADMISIBLE);
	}

	@Test
	public void testTasaAterrizajeEnAeropuertoRegionalFueraHorario() {
		Aeropuerto destino = new AeropuertoRegional("Villanubla", "VLL", "Carretera",
				coordValladolid, "España", new double[] { 2500.0 }, 5, 3, 200.0);
		Vuelo llegadaNoche = new Vuelo("REG03", avionRegional, salida, llegadaNocturna, coordMadrid, coordValladolid);
		destino.addVuelo(llegadaNoche);
		assertEquals(1600.0, llegadaNoche.getTasaAterrizaje(), ERROR_ADMISIBLE);
	}

	@Test(expected = IllegalStateException.class)
	public void testGetTasaAterrizajeSinAeropuertoDestino() {
		vueloCorto.getTasaAterrizaje();
	}

	@Test
	public void testSetPosicionLlegadaDesvinculaAeropuertoDestinoSiCambiaCoordenada() {
		Aeropuerto destino = new AeropuertoInternacional("Barajas", "MAD", "Av. Hispanidad",
				coordMadrid, "España", new double[] { 3800.0, 4100.0 }, 5, 5, 500.0, 2.0);
		destino.addVuelo(vueloCorto);
		assertTrue(vueloCorto.tieneAeropuertoDestino());
		vueloCorto.setPosicionLlegada(new GPSCoordinate(41.623071, -4.749593));
		assertFalse(vueloCorto.tieneAeropuertoDestino());
	}

	@Test
	public void testConstructorClonaAvionDefensivamente() {
		avionRegional.redistribuirPlazas(0, 0, 1);
		assertEquals(3, vueloCorto.getAvion().getPlazasTotales());
	}

	@Test
	public void testGetAvionDevuelveCopiaIndependiente() {
		Avion copia = vueloCorto.getAvion();
		assertNotSame(avionRegional, copia);
		copia.redistribuirPlazas(0, 0, 1);
		assertEquals(3, vueloCorto.getAvion().getPlazasTotales());
	}

	@Test
	public void testGetViajerosDevuelveCopiaProfunda() {
		Viajero viajero = new Viajero("111A", "Ana", "Gil", 2);
		vueloCorto.addViajero(viajero);
		Viajero[] devueltos = vueloCorto.getViajeros();
		assertNotSame(viajero, devueltos[0]);
		devueltos[0].facturarMaleta(new MaletaEstandar("M9", 10.0, "30x30x20"));
		assertEquals(0, vueloCorto.getNumeroMaletasTotales());
	}

	@Test
	public void testGetCintaAsignadaDevuelveCopiaProfunda() {
		CintaRecogida cinta = new CintaConvencional("C1", 100.0, 5);
		cinta.setOperativa(true);
		vueloCorto.asignarCinta(cinta);
		CintaRecogida copia = vueloCorto.getCintaAsignada();
		assertNotSame(cinta, copia);
		copia.setOperativa(false);
		assertTrue(cinta.isOperativa());
	}

	@Test
	public void testConstructorCopiaEsProfundo() {
		Viajero viajero = new Viajero("111A", "Ana", "Gil", 2);
		vueloCorto.addViajero(viajero);
		Aeropuerto destino = new AeropuertoInternacional("Barajas", "MAD", "Av. Hispanidad",
				coordMadrid, "España", new double[] { 3800.0, 4100.0 }, 5, 5, 500.0, 2.0);
		destino.addVuelo(vueloCorto);

		Vuelo copia = new Vuelo(vueloCorto);
		copia.cancelar();
		assertEquals(vueloCorto, copia);
		assertNotSame(vueloCorto, copia);
		assertTrue(vueloCorto.isOperativo());
		assertEquals(500.0, copia.getTasaAterrizaje(), ERROR_ADMISIBLE);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testConstructorCopiaNulo() {
		@SuppressWarnings("unused")
		Vuelo copia = new Vuelo(null);
	}

	@Test
	public void testCloneEsProfundo() {
		Viajero viajero = new Viajero("111A", "Ana", "Gil", 2);
		vueloCorto.addViajero(viajero);
		Vuelo copia = vueloCorto.clone();
		copia.addViajero(new Viajero("222B", "Luis", "Paz", 1));
		assertEquals(1, vueloCorto.getNumViajeros());
		assertEquals(2, copia.getNumViajeros());
		assertNotSame(vueloCorto, copia);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaCodigoNulo() {
		@SuppressWarnings("unused")
		Vuelo v = new Vuelo(null, avionRegional, salida, llegadaDiurna, coordValladolid, coordMadrid);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaAvionNulo() {
		@SuppressWarnings("unused")
		Vuelo v = new Vuelo("V1", null, salida, llegadaDiurna, coordValladolid, coordMadrid);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testInicializacionInvalidaLlegadaNoPosteriorASalida() {
		@SuppressWarnings("unused")
		Vuelo v = new Vuelo("V1", avionRegional, salida, salida, coordValladolid, coordMadrid);
	}

	@Test(expected = IllegalStateException.class)
	public void testRedistribuirPlazasPorDebajoDeViajerosActuales() {
		vueloCorto.addViajero(new Viajero("111A", "Ana", "Gil", 1));
		vueloCorto.addViajero(new Viajero("222B", "Luis", "Paz", 1));
		vueloCorto.redistribuirPlazasAvion(0, 0, 1);
	}

	@Test
	public void testIsRetrasadoAntesYDespuesDeDespegar() {
		assertFalse(vueloCorto.isRetrasado(salida));
		assertTrue(vueloCorto.isRetrasado(salida.plusMinutes(1)));
		vueloCorto.registrarDespegue(salida);
		assertFalse(vueloCorto.isRetrasado(salida.plusHours(2)));
	}

	@Test
	public void testEqualsPorCodigo() {
		Vuelo igual = new Vuelo("REG01", avionLargo, salida, llegadaNocturna, coordMadrid, coordNuevaYork);
		assertEquals(vueloCorto, igual);
		assertNotEquals(vueloCorto, vueloLargo);
		assertNotEquals(vueloCorto, null);
		assertNotEquals(vueloCorto, "REG01");
	}
}
