package uva.poo.practica2.test;

import static org.junit.Assert.*;

import es.uva.inf.poo.maps.GPSCoordinate;
import fabricante.externo.tarjeta.TarjetaEmbarque;
import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;
import uva.poo.practica2.Aeropuerto;
import uva.poo.practica2.AeropuertoInternacional;
import uva.poo.practica2.AeropuertoRegional;
import uva.poo.practica2.Avion;
import uva.poo.practica2.AvionCarga;
import uva.poo.practica2.AvionRegional;
import uva.poo.practica2.CintaConvencional;
import uva.poo.practica2.CintaEspecial;
import uva.poo.practica2.CintaRecogida;
import uva.poo.practica2.MaletaEstandar;
import uva.poo.practica2.Viajero;
import uva.poo.practica2.Vuelo;

/**
 * Pruebas unitarias de la clase abstracta Aeropuerto.
 * 
 * @author pablmer
 * @author seraran
 */
public class AeropuertoTest {

	private static final double ERROR_ADMISIBLE = 0.001;
	private GPSCoordinate coordVillanubla;
	private GPSCoordinate coordMadrid;
	private Aeropuerto regional;
	private Aeropuerto internacional;
	private Avion avionRegional;
	private Avion avionCarga;
	private LocalDateTime salida;
	private LocalDateTime llegada;
	private Vuelo vueloSalidaVll;
	private Vuelo vueloLlegadaVll;
	private CintaRecogida cintaConv1;
	private CintaRecogida cintaConv2;
	private CintaRecogida cintaEsp;

	@Before
	public void setUp() {
		coordVillanubla = new GPSCoordinate(41.706111, -4.851944);
		coordMadrid = new GPSCoordinate(40.471926, -3.56264);
		regional = new AeropuertoRegional("Villanubla", "vll", "Carretera Adanero",
				coordVillanubla, "España", new double[] { 2000.0, 2600.0 }, 2, 2, 150.0);
		internacional = new AeropuertoInternacional("Barajas", "mad", "Av. Hispanidad",
				coordMadrid, "España", new double[] { 3800.0, 4200.0 }, 3, 3, 400.0, 2.0);

		avionRegional = new AvionRegional("EC-REG", "CRJ-900", 10, 50, 1500.0, 80, 2100.0);
		avionCarga = new AvionCarga("EC-CRG", "B747F", 2, 20000.0, 200, 3400.0);
		salida = LocalDateTime.of(2026, 10, 20, 10, 0);
		llegada = LocalDateTime.of(2026, 10, 20, 11, 30);

		vueloSalidaVll = new Vuelo("VLL01", avionRegional, salida, llegada, coordVillanubla, coordMadrid);
		vueloLlegadaVll = new Vuelo("VLL02", avionRegional, salida, llegada, coordMadrid, coordVillanubla);

		cintaConv1 = new CintaConvencional("C1", 500.0, 50);
		cintaConv1.setOperativa(true);
		cintaConv2 = new CintaConvencional("C2", 500.0, 50);
		cintaEsp = new CintaEspecial("CE1", 500.0, 20);
		cintaEsp.setOperativa(true);
	}

	@Test
	public void testCodigoIataSeNormalizaAMayusculas() {
		assertEquals("VLL", regional.getCodigoIATA());
		assertEquals("VLL", regional.getIdentificador());
	}

	@Test
	public void testGetNumPistasYLongitudMaxima() {
		assertEquals(2, regional.getNumPistas());
		assertEquals(2600.0, regional.getLongitudPistaMaxima(), ERROR_ADMISIBLE);
	}

	@Test
	public void testGetLongitudesPistasDevuelveCopiaDefensiva() {
		double[] pistas = regional.getLongitudesPistas();
		pistas[0] = 9999.0;
		assertEquals(2000.0, regional.getLongitudesPistas()[0], ERROR_ADMISIBLE);
	}

	@Test
	public void testSoloInternacionalTieneControlFronteras() {
		assertFalse(regional.tieneControlFronteras());
		assertTrue(internacional.tieneControlFronteras());
	}

	@Test
	public void testSoloInternacionalAdmiteAvionCarga() {
		assertFalse(regional.admiteAvion(avionCarga));
		assertTrue(internacional.admiteAvion(avionCarga));
	}

	@Test
	public void testSoloInternacionalAdmiteCintaEspecial() {
		assertFalse(regional.admiteCinta(cintaEsp));
		assertTrue(internacional.admiteCinta(cintaEsp));
	}

	@Test
	public void testAddVueloDeLlegadaAsignaAeropuertoDestino() {
		regional.addVuelo(vueloLlegadaVll);
		assertTrue(vueloLlegadaVll.tieneAeropuertoDestino());
		assertEquals(150.0, vueloLlegadaVll.getTasaAterrizaje(), ERROR_ADMISIBLE);
	}

	@Test
	public void testAddVueloDeSalidaNoAsignaAeropuertoDestino() {
		regional.addVuelo(vueloSalidaVll);
		assertFalse(vueloSalidaVll.tieneAeropuertoDestino());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testAddVueloNulo() {
		regional.addVuelo(null);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testAddVueloCoordenadasAjenas() {
		GPSCoordinate otra = new GPSCoordinate(41.623071, -4.749593);
		Vuelo ajeno = new Vuelo("AJ01", avionRegional, salida, llegada, coordMadrid, otra);
		regional.addVuelo(ajeno);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testAddVueloDuplicado() {
		regional.addVuelo(vueloSalidaVll);
		regional.addVuelo(vueloSalidaVll);
	}

	@Test(expected = IllegalStateException.class)
	public void testAddVueloExcediendoMaxVuelos() {
		regional.addVuelo(vueloSalidaVll);
		regional.addVuelo(vueloLlegadaVll);
		Vuelo tercero = new Vuelo("VLL03", avionRegional, salida, llegada, coordVillanubla, coordMadrid);
		regional.addVuelo(tercero);
	}

	@Test
	public void testGetVueloDevuelveCopiaProfunda() {
		regional.addVuelo(vueloSalidaVll);
		Vuelo copia = regional.getVuelo("VLL01");
		assertNotSame(vueloSalidaVll, copia);
		copia.cancelar();
		assertTrue(regional.getVuelo("VLL01").isOperativo());
	}

	@Test
	public void testCancelarYRegistrarDespegueVueloDesdeAeropuerto() {
		regional.addVuelo(vueloSalidaVll);
		regional.addVuelo(vueloLlegadaVll);
		regional.cancelarVuelo("VLL01");
		regional.registrarDespegueVuelo("VLL02", salida);
		assertEquals(1, regional.obtenerVuelosCancelados().length);
		assertEquals(1, regional.obtenerVuelosOperativos().length);
		assertTrue(regional.getVuelo("VLL02").isDespegado());
	}

	@Test
	public void testEliminarVuelo() {
		regional.addVuelo(vueloSalidaVll);
		regional.eliminarVuelo("VLL01");
		assertEquals(0, regional.getVuelos().length);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testEliminarVueloInexistente() {
		regional.eliminarVuelo("NO_EXISTE");
	}

	@Test
	public void testAsignarPasajeroYRealizarEmbarqueAutomatico() {
		regional.addVuelo(vueloSalidaVll);
		Viajero viajero = new Viajero("1234567Z", "Antonio", "Gil", 1);
		regional.asignarPasajeroAVuelo("VLL01", viajero);
		assertTrue(viajero.tieneTarjetaEmbarque());
		regional.realizarEmbarque("VLL01");
		assertTrue(viajero.isEmbarcado());
	}

	@Test
	public void testRealizarEmbarqueConTarjetasExternas() {
		regional.addVuelo(vueloSalidaVll);
		Viajero viajero = new Viajero("1234567Z", "Antonio", "Gil", 1);
		regional.asignarPasajeroAVuelo("VLL01", viajero);
		TarjetaEmbarque[] tarjetas = new TarjetaEmbarque[] { regional.emitirNuevaTarjetaEmbarque() };
		regional.realizarEmbarque("VLL01", tarjetas);
		assertTrue(viajero.isEmbarcado());
		assertTrue(tarjetas[0].isEmbarcado());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRealizarEmbarqueTarjetasCantidadDistinta() {
		regional.addVuelo(vueloSalidaVll);
		regional.asignarPasajeroAVuelo("VLL01", new Viajero("1234567Z", "Antonio", "Gil", 1));
		regional.realizarEmbarque("VLL01", new TarjetaEmbarque[0]);
	}

	@Test(expected = IllegalStateException.class)
	public void testRealizarEmbarqueEnVueloCancelado() {
		regional.addVuelo(vueloSalidaVll);
		regional.cancelarVuelo("VLL01");
		regional.realizarEmbarque("VLL01");
	}

	@Test
	public void testObtenerVuelosRetrasados() {
		regional.addVuelo(vueloSalidaVll);
		assertEquals(0, regional.obtenerVuelosRetrasados(salida).length);
		assertEquals(1, regional.obtenerVuelosRetrasados(salida.plusMinutes(10)).length);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testObtenerVuelosRetrasadosHoraNula() {
		regional.obtenerVuelosRetrasados(null);
	}

	@Test
	public void testGetCintaDevuelveCopiaProfunda() {
		regional.addCinta(cintaConv1);
		CintaRecogida copia = regional.getCinta("C1");
		assertNotSame(cintaConv1, copia);
		copia.setOperativa(false);
		assertTrue(regional.getCinta("C1").isOperativa());
	}

	@Test
	public void testSetCintaOperativaModificaCintaInterna() {
		regional.addCinta(cintaConv2);
		regional.setCintaOperativa("C2", true);
		assertEquals(1, regional.consultarCintasOperativas().length);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testAsignarCintaQueNoPerteneceAlAeropuerto() {
		regional.addVuelo(vueloLlegadaVll);
		regional.asignarCintaAVuelo("VLL02", cintaConv1);
	}

	@Test(expected = IllegalStateException.class)
	public void testAsignarMismaCintaADosVuelosOperativos() {
		Vuelo otraLlegada = new Vuelo("VLL03", avionRegional, salida, llegada, coordMadrid, coordVillanubla);
		regional.addVuelo(vueloLlegadaVll);
		regional.addVuelo(otraLlegada);
		regional.addCinta(cintaConv1);
		regional.asignarCintaAVuelo("VLL02", cintaConv1);
		regional.asignarCintaAVuelo("VLL03", cintaConv1);
	}

	@Test(expected = IllegalStateException.class)
	public void testAsignarCintaAVueloDeSalidaRechazado() {
		regional.addVuelo(vueloSalidaVll);
		regional.addCinta(cintaConv1);
		regional.asignarCintaAVuelo("VLL01", cintaConv1);
	}

	@Test(expected = IllegalStateException.class)
	public void testDescargarEquipajeDeVueloDeSalidaRechazado() {
		regional.addVuelo(vueloSalidaVll);
		regional.descargarEquipajeDeVuelo("VLL01");
	}

	@Test(expected = IllegalStateException.class)
	public void testReutilizarCintaConEquipajePendienteTrasDescargaRechazado() {
		Vuelo otraLlegada = new Vuelo("VLL03", avionRegional, salida, llegada, coordMadrid, coordVillanubla);
		regional.addVuelo(vueloLlegadaVll);
		regional.addVuelo(otraLlegada);
		regional.addCinta(cintaConv1);

		Viajero viajero = new Viajero("111A", "Ana", "Gil", 1);
		viajero.facturarMaleta(new MaletaEstandar("M1", 15.0, "50x40x20"));
		regional.asignarPasajeroAVuelo("VLL02", viajero);
		regional.asignarCintaAVuelo("VLL02", cintaConv1);
		regional.descargarEquipajeDeVuelo("VLL02");

		regional.asignarCintaAVuelo("VLL03", cintaConv1);
	}

	@Test
	public void testReutilizarCintaTrasRecogerTodoElEquipaje() {
		Vuelo otraLlegada = new Vuelo("VLL03", avionRegional, salida, llegada, coordMadrid, coordVillanubla);
		regional.addVuelo(vueloLlegadaVll);
		regional.addVuelo(otraLlegada);
		regional.addCinta(cintaConv1);

		Viajero viajero = new Viajero("111A", "Ana", "Gil", 1);
		MaletaEstandar maleta = new MaletaEstandar("M1", 15.0, "50x40x20");
		viajero.facturarMaleta(maleta);
		regional.asignarPasajeroAVuelo("VLL02", viajero);
		regional.asignarCintaAVuelo("VLL02", cintaConv1);
		regional.descargarEquipajeDeVuelo("VLL02");
		viajero.recogerMaleta(cintaConv1, maleta, llegada.plusMinutes(20));

		regional.asignarCintaAVuelo("VLL03", cintaConv1);
		assertTrue(regional.getVuelo("VLL03").tieneCintaAsignada(cintaConv1));
	}

	@Test
	public void testDescargarEquipajeDeVueloYConsultarCintasPendientes() {
		regional.addVuelo(vueloLlegadaVll);
		regional.addCinta(cintaConv1);
		Viajero v = new Viajero("111A", "Ana", "Gil", 1);
		v.facturarMaleta(new MaletaEstandar("M1", 15.0, "50x40x20"));
		regional.asignarPasajeroAVuelo("VLL02", v);
		regional.asignarCintaAVuelo("VLL02", cintaConv1);
		regional.descargarEquipajeDeVuelo("VLL02");
		assertEquals(1, regional.consultarCintasConEquipajePendiente().length);
	}

	@Test(expected = IllegalStateException.class)
	public void testEliminarCintaAsignadaAVueloOperativo() {
		regional.addVuelo(vueloLlegadaVll);
		regional.addCinta(cintaConv1);
		regional.asignarCintaAVuelo("VLL02", cintaConv1);
		regional.eliminarCinta("C1");
	}

	@Test(expected = IllegalStateException.class)
	public void testEliminarCintaConEquipajePendiente() {
		regional.addCinta(cintaConv1);
		cintaConv1.depositarMaleta(new MaletaEstandar("M1", 10.0, "40x30x20"));
		regional.eliminarCinta("C1");
	}
	
	

	@Test
	public void testCloneRealizaCopiaProfundaIndependiente() {
		regional.addVuelo(vueloLlegadaVll);
		regional.addCinta(cintaConv1);
		regional.asignarCintaAVuelo("VLL02", cintaConv1);

		Aeropuerto copia = regional.clone();
		copia.cancelarVuelo("VLL02");
		copia.eliminarCinta("C1");

		assertNotSame(regional, copia);
		assertTrue(regional.getVuelo("VLL02").isOperativo());
		assertEquals(1, regional.getCintas().length);
		assertEquals(0, copia.getCintas().length);
	}

	@Test
	public void testEqualsMismoIataDistintaSubclaseEsFalse() {
		Aeropuerto intMismoIata = new AeropuertoInternacional("Otro", "VLL", "Dir",
				coordMadrid, "España", new double[] { 3800.0, 4000.0 }, 2, 2, 400.0, 2.0);
		assertNotEquals(regional, intMismoIata);
	}
	
	@Test
	public void testGetDireccionInicial() {
		assertEquals("Carretera Adanero", regional.getDireccion());
	}

	@Test
	public void testGetLongitudPistaMaximaConPrimeraPistaMasLarga() {
		Aeropuerto a = new AeropuertoRegional("Villanubla", "VLL", "Carretera",
				coordVillanubla, "España", new double[] { 2600.0, 2000.0 }, 2, 2, 150.0);
		assertEquals(2600.0, a.getLongitudPistaMaxima(), ERROR_ADMISIBLE);
	}

	@Test
	public void testGetVuelosConVuelosRegistradosDevuelveCopiaProfunda() {
		regional.addVuelo(vueloSalidaVll);
		Vuelo[] vuelos = regional.getVuelos();
		assertEquals(1, vuelos.length);
		assertNotSame(vueloSalidaVll, vuelos[0]);
		vuelos[0].cancelar();
		assertTrue(regional.getVuelo("VLL01").isOperativo());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testAsignarPasajeroNuloAVuelo() {
		regional.addVuelo(vueloSalidaVll);
		regional.asignarPasajeroAVuelo("VLL01", null);
	}

	@Test
	public void testAsignarPasajeroConTarjetaPreviaLaMantiene() {
		regional.addVuelo(vueloSalidaVll);
		Viajero viajero = new Viajero("1234567Z", "Antonio", "Gil", 1);
		viajero.asignarTarjetaEmbarque(regional.emitirNuevaTarjetaEmbarque());
		regional.asignarPasajeroAVuelo("VLL01", viajero);
		assertTrue(viajero.tieneTarjetaEmbarque());
		assertFalse(viajero.isEmbarcado());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRealizarEmbarqueConArrayTarjetasNulo() {
		regional.addVuelo(vueloSalidaVll);
		regional.realizarEmbarque("VLL01", null);
	}

	@Test(expected = IllegalStateException.class)
	public void testRealizarEmbarqueConTarjetasEnVueloCancelado() {
		regional.addVuelo(vueloSalidaVll);
		regional.cancelarVuelo("VLL01");
		regional.realizarEmbarque("VLL01", new TarjetaEmbarque[0]);
	}

	@Test(expected = IllegalStateException.class)
	public void testRealizarEmbarqueConTarjetasEnVueloDespegado() {
		regional.addVuelo(vueloSalidaVll);
		regional.registrarDespegueVuelo("VLL01", salida);
		regional.realizarEmbarque("VLL01", new TarjetaEmbarque[0]);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testRealizarEmbarqueConTarjetaNulaEnArray() {
		regional.addVuelo(vueloSalidaVll);
		regional.asignarPasajeroAVuelo("VLL01", new Viajero("1234567Z", "Antonio", "Gil", 1));
		regional.realizarEmbarque("VLL01", new TarjetaEmbarque[] { null });
	}

	@Test(expected = IllegalStateException.class)
	public void testRealizarEmbarqueAutomaticoEnVueloDespegado() {
		regional.addVuelo(vueloSalidaVll);
		regional.registrarDespegueVuelo("VLL01", salida);
		regional.realizarEmbarque("VLL01");
	}

	@Test
	public void testRealizarEmbarqueAutomaticoEmiteTarjetaSiNoTiene() {
		Viajero viajero = new Viajero("1234567Z", "Antonio", "Gil", 1);
		vueloSalidaVll.addViajero(viajero);
		regional.addVuelo(vueloSalidaVll);
		regional.realizarEmbarque("VLL01");
		assertTrue(viajero.isEmbarcado());
	}

	@Test(expected = IllegalArgumentException.class)
	public void testAddCintaNula() {
		regional.addCinta(null);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testAddCintaDuplicada() {
		regional.addCinta(cintaConv1);
		regional.addCinta(cintaConv1);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testAsignarCintaNulaAVuelo() {
		regional.addVuelo(vueloSalidaVll);
		regional.asignarCintaAVuelo("VLL01", null);
	}

	@Test
	public void testConsultarCintasOperativasExcluyeNoOperativas() {
		regional.addCinta(cintaConv1);
		regional.addCinta(cintaConv2);
		assertEquals(1, regional.consultarCintasOperativas().length);
	}

	@Test
	public void testConsultarCintasConEquipajePendienteExcluyeVacias() {
		regional.addCinta(cintaConv1);
		assertEquals(0, regional.consultarCintasConEquipajePendiente().length);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testGetVueloIdNulo() {
		regional.getVuelo(null);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testEliminarVueloIdNulo() {
		regional.eliminarVuelo(null);
	}

	@Test
	public void testEliminarSegundoVueloRegistrado() {
		regional.addVuelo(vueloSalidaVll);
		regional.addVuelo(vueloLlegadaVll);
		regional.eliminarVuelo("VLL02");
		assertEquals(1, regional.getVuelos().length);
		assertEquals(vueloSalidaVll, regional.getVuelos()[0]);
	}

	@Test
	public void testEqualsReflexivo() {
		assertEquals(regional, regional);
	}

	@Test
	public void testEqualsConNuloEsFalse() {
		assertNotEquals(regional, null);
	}

	@Test
	public void testCloneConVueloSinAeropuertoDestino() {
		regional.addVuelo(vueloSalidaVll);
		Aeropuerto copia = regional.clone();
		assertFalse(copia.getVuelo("VLL01").tieneAeropuertoDestino());
	}

	@Test
	public void testCloneOrigenConVueloRegistradoEnDestinoExterno() {
		internacional.addVuelo(vueloSalidaVll);
		regional.addVuelo(vueloSalidaVll);
		Aeropuerto copia = regional.clone();
		assertTrue(copia.getVuelo("VLL01").tieneAeropuertoDestino());
		assertEquals(400.0, copia.getVuelo("VLL01").getTasaAterrizaje(), ERROR_ADMISIBLE);
	}

	@Test
	public void testCloneConVueloConCintaNoRegistradaEnAeropuerto() {
		regional.addCinta(cintaConv2);
		CintaRecogida cintaExterna = new CintaConvencional("CEXT", 100.0, 5);
		cintaExterna.setOperativa(true);
		vueloSalidaVll.asignarCinta(cintaExterna);
		regional.addVuelo(vueloSalidaVll);
		Aeropuerto copia = regional.clone();
		assertTrue(copia.getVuelo("VLL01").tieneCintaAsignada(cintaExterna));
	}
	
	
}
