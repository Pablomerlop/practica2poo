package uva.poo.practica2;

import es.uva.inf.poo.maps.GPSCoordinate;
import fabricante.externo.tarjeta.TarjetaEmbarque;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Clase abstracta que representa un aeropuerto, sus pistas y la gestión de sus vuelos y cintas de recogida.
 * 
 * @author pablmer
 * @author seraran
 */
public abstract class Aeropuerto implements Identificable, Cloneable {
	private static final String ERROR_VUELO_NO_ENCONTRADO = "Vuelo no encontrado.";
	private static final String ERROR_CINTA_NO_ENCONTRADA = "Cinta no encontrada.";
	private static final String ERROR_ID_NULO = "El identificador buscado no puede ser null.";
	private static final int LONGITUD_IATA = 3;
	static final String CREDENCIAL_CREAR_TARJETA = "J1M6Nv65_B1R8T3X";
	static final String CREDENCIAL_AUTORIZAR_EMBARQUE = "G1bR13l1_A7k2M9P";

	private String nombre;
	private String codigoIATA;
	private String direccion;
	private String pais;
	private GPSCoordinate coordenadas;
	private double[] longitudesPistas;
	private int maxVuelos;
	private ArrayList<Vuelo> vuelos;
	private int maxCintas;
	private ArrayList<CintaRecogida> cintas;

	/**
	 * Inicialización de un aeropuerto indicando sus datos de registro, pistas y capacidades máximas operativas.
	 * 
	 * @param nombre nombre oficial del aeropuerto
	 * @param codigoIATA código IATA de tres letras del aeropuerto
	 * @param direccion dirección postal del aeropuerto
	 * @param coordenadas posición GPS del aeropuerto
	 * @param pais país donde se ubica el aeropuerto
	 * @param longitudesPistas array con las longitudes en metros de las pistas de aterrizaje
	 * @param maxVuelos número máximo de vuelos gestionables
	 * @param maxCintas número máximo de cintas de recogida instalables
	 * @throws IllegalArgumentException cuando algún texto es null o vacío, coordenadas == null,
	 * el código IATA no tiene tres letras, longitudesPistas es null, está vacío o contiene longitudes
	 * menores o iguales que cero, o las capacidades máximas son menores o iguales a cero
	 */
	protected Aeropuerto(String nombre, String codigoIATA, String direccion, GPSCoordinate coordenadas,
			String pais, double[] longitudesPistas, int maxVuelos, int maxCintas) {
		validarCadenaNoVacia(nombre, "El nombre del aeropuerto no puede ser nulo ni vacío.");
		validarCodigoIATA(codigoIATA);
		validarCadenaNoVacia(direccion, "La dirección no puede ser nula ni vacía.");
		if (coordenadas == null) {
			throw new IllegalArgumentException("Las coordenadas GPS no pueden ser null.");
		}
		validarCadenaNoVacia(pais, "El país de origen no puede ser nulo ni vacío.");
		validarPistasBasicas(longitudesPistas);
		if (maxVuelos <= 0 || maxCintas <= 0) {
			throw new IllegalArgumentException("Las capacidades máximas deben ser mayores que cero.");
		}
		this.nombre = nombre.trim();
		this.codigoIATA = codigoIATA.toUpperCase();
		this.direccion = direccion.trim();
		this.coordenadas = coordenadas;
		this.pais = pais.trim();
		this.longitudesPistas = copiarArrayDoubles(longitudesPistas);
		this.maxVuelos = maxVuelos;
		this.vuelos = new ArrayList<>();
		this.maxCintas = maxCintas;
		this.cintas = new ArrayList<>();
	}

	/**
	 * Constructor copia que crea un aeropuerto con copia profunda de sus pistas, cintas y vuelos.
	 * 
	 * @param otro aeropuerto a copiar
	 * @throws IllegalArgumentException cuando otro == null
	 */
	protected Aeropuerto(Aeropuerto otro) {
		if (otro == null) {
			throw new IllegalArgumentException("El aeropuerto a copiar no puede ser null.");
		}
		this.nombre = otro.nombre;
		this.codigoIATA = otro.codigoIATA;
		this.direccion = otro.direccion;
		this.pais = otro.pais;
		this.coordenadas = otro.coordenadas;
		this.longitudesPistas = copiarArrayDoubles(otro.longitudesPistas);
		this.maxVuelos = otro.maxVuelos;
		this.maxCintas = otro.maxCintas;
		this.cintas = clonarListaCintas(otro.cintas);
		this.vuelos = clonarListaVuelos(otro, otro.vuelos, this, this.cintas);
	}

	private void validarCadenaNoVacia(String cadena, String mensajeError) {
		if (cadena == null || cadena.trim().isEmpty()) {
			throw new IllegalArgumentException(mensajeError);
		}
	}

	private void validarCodigoIATA(String codigo) {
		if (codigo == null || codigo.length() != LONGITUD_IATA) {
			throw new IllegalArgumentException("El código IATA debe tener exactamente 3 letras.");
		}
		for (int i = 0; i < LONGITUD_IATA; i++) {
			if (!Character.isLetter(codigo.charAt(i))) {
				throw new IllegalArgumentException("El código IATA solo puede contener letras.");
			}
		}
	}

	private void validarPistasBasicas(double[] pistas) {
		if (pistas == null || pistas.length == 0) {
			throw new IllegalArgumentException("El aeropuerto debe disponer de al menos una pista.");
		}
		for (int i = 0; i < pistas.length; i++) {
			if (pistas[i] <= 0) {
				throw new IllegalArgumentException("La longitud de cada pista debe ser mayor que cero.");
			}
		}
	}

	private double[] copiarArrayDoubles(double[] original) {
		return Arrays.copyOf(original, original.length);
	}

	private ArrayList<CintaRecogida> clonarListaCintas(ArrayList<CintaRecogida> originales) {
		ArrayList<CintaRecogida> copia = new ArrayList<>();
		for (int i = 0; i < originales.size(); i++) {
			copia.add(originales.get(i).clone());
		}
		return copia;
	}

	private ArrayList<Vuelo> clonarListaVuelos(Aeropuerto aeropuertoOriginal, ArrayList<Vuelo> originales,
			Aeropuerto nuevoAeropuerto, ArrayList<CintaRecogida> nuevasCintas) {
		ArrayList<Vuelo> copia = new ArrayList<>();
		for (int i = 0; i < originales.size(); i++) {
			copia.add(originales.get(i).clonarParaAeropuerto(aeropuertoOriginal, nuevoAeropuerto, nuevasCintas));
		}
		return copia;
	}

	@Override
	public String getIdentificador() {
		return this.codigoIATA;
	}

	/**
	 * Consulta el nombre del aeropuerto.
	 * 
	 * @return nombre del aeropuerto
	 */
	public String getNombre() {
		return this.nombre;
	}

	/**
	 * Consulta el código IATA de tres letras del aeropuerto.
	 * 
	 * @return código IATA en mayúsculas
	 */
	public String getCodigoIATA() {
		return this.codigoIATA;
	}

	/**
	 * Consulta la dirección del aeropuerto.
	 * 
	 * @return dirección del aeropuerto
	 */
	public String getDireccion() {
		return this.direccion;
	}

	/**
	 * Consulta la posición GPS del aeropuerto.
	 * 
	 * @return coordenadas GPS del aeropuerto
	 */
	public GPSCoordinate getCoordenadas() {
		return this.coordenadas;
	}

	/**
	 * Consulta el país del aeropuerto.
	 * 
	 * @return país de origen
	 */
	public String getPais() {
		return this.pais;
	}

	/**
	 * Consulta el número de pistas de aterrizaje disponibles en el aeropuerto.
	 * 
	 * @return cantidad de pistas
	 */
	public int getNumPistas() {
		return this.longitudesPistas.length;
	}

	/**
	 * Consulta las longitudes en metros de todas las pistas del aeropuerto.
	 * 
	 * @return copia del array de longitudes de pista en metros
	 */
	public double[] getLongitudesPistas() {
		return copiarArrayDoubles(this.longitudesPistas);
	}

	/**
	 * Consulta la longitud en metros de la pista más larga del aeropuerto.
	 * 
	 * @return longitud máxima de pista en metros
	 */
	public double getLongitudPistaMaxima() {
		double maxima = this.longitudesPistas[0];
		for (int i = 1; i < this.longitudesPistas.length; i++) {
			if (this.longitudesPistas[i] > maxima) {
				maxima = this.longitudesPistas[i];
			}
		}
		return maxima;
	}

	/**
	 * Indica si el aeropuerto dispone de control de fronteras.
	 * Las subclases deben devolver true únicamente cuando cuenten con control fronterizo.
	 * 
	 * @return true si dispone de control de fronteras; false en caso contrario
	 */
	public abstract boolean tieneControlFronteras();

	/**
	 * Comprueba si el aeropuerto admite un avión según sus características operativas y pistas.
	 * 
	 * @param avion avión a evaluar
	 * @return true si el avión es admitido; false en caso contrario
	 * @throws IllegalArgumentException cuando avion == null
	 */
	public boolean admiteAvion(Avion avion) {
		if (avion == null) {
			throw new IllegalArgumentException("El avión no puede ser null.");
		}
		return obtenerMotivoRechazoAvion(avion) == null;
	}

	/**
	 * Determina el motivo por el que este aeropuerto rechaza un avión dado.
	 * Las subclases deben devolver null cuando el avión sea admitido o una descripción
	 * del motivo en caso contrario.
	 * 
	 * @param avion avión a evaluar (no nulo)
	 * @return mensaje con el motivo de rechazo, o null si el avión es admitido
	 */
	protected abstract String obtenerMotivoRechazoAvion(Avion avion);

	/**
	 * Comprueba si el aeropuerto admite instalar una cinta de recogida dada.
	 * Las subclases deben validar que cinta no sea null y decidir mediante polimorfismo.
	 * 
	 * @param cinta cinta de recogida a evaluar
	 * @return true si la cinta es admitida; false en caso contrario
	 * @throws IllegalArgumentException cuando cinta == null
	 */
	public abstract boolean admiteCinta(CintaRecogida cinta);

	/**
	 * Calcula la tasa de aterrizaje aplicable a un vuelo que aterriza en este aeropuerto.
	 * Las subclases deben validar que vuelo no sea null y aplicar su política tarifaria propia.
	 * 
	 * @param vuelo vuelo para el que se calcula la tasa
	 * @return importe de la tasa de aterrizaje
	 * @throws IllegalArgumentException cuando vuelo == null
	 */
	public abstract double calcularTasaAterrizaje(Vuelo vuelo);

	/**
	 * Registra un nuevo vuelo en el aeropuerto y, si aterriza en él, lo asocia como aeropuerto de destino.
	 * 
	 * @param vuelo vuelo a registrar
	 * @throws IllegalArgumentException cuando vuelo == null, ya existe un vuelo con el mismo
	 * código, ni su salida ni su llegada coinciden con las coordenadas del aeropuerto
	 * o el aeropuerto no admite el avión asignado al vuelo
	 * @throws IllegalStateException cuando se ha alcanzado la capacidad máxima de vuelos
	 */
	public void addVuelo(Vuelo vuelo) {
		if (vuelo == null) {
			throw new IllegalArgumentException("El vuelo no puede ser null.");
		}
		if (!vuelo.getPosicionSalida().equals(this.coordenadas)
				&& !vuelo.getPosicionLlegada().equals(this.coordenadas)) {
			throw new IllegalArgumentException("El vuelo debe salir o llegar a las coordenadas de este aeropuerto.");
		}
		
		String motivoRechazo = obtenerMotivoRechazoAvion(vuelo.getAvionInterno());
		if (motivoRechazo != null) {
			throw new IllegalArgumentException(motivoRechazo);
		}
		
		if (existeElemento(this.vuelos, vuelo.getIdentificador())) {
			throw new IllegalArgumentException("Ya existe un vuelo con ese código en el aeropuerto.");
		}
		if (this.vuelos.size() >= this.maxVuelos) {
			throw new IllegalStateException("Capacidad máxima de vuelos alcanzada.");
		}
		this.vuelos.add(vuelo);
		if (vuelo.getPosicionLlegada().equals(this.coordenadas)) {
			vuelo.asignarAeropuertoDestino(this);
		}
	}

	/**
	 * Elimina un vuelo registrado en el aeropuerto a partir de su código y desvincula
	 * este aeropuerto como destino si el vuelo aterrizaba en él.
	 * 
	 * @param identificadorVuelo código del vuelo a eliminar
	 * @throws IllegalArgumentException cuando el código es null o no corresponde a ningún vuelo registrado
	 */
	public void eliminarVuelo(String identificadorVuelo) {
		Vuelo eliminado = eliminarElemento(this.vuelos, identificadorVuelo, ERROR_VUELO_NO_ENCONTRADO);
		if (eliminado.getPosicionLlegada().equals(this.coordenadas)) {
			eliminado.asignarAeropuertoDestino(null);
		}
	}

	/**
	 * Consulta un vuelo registrado a partir de su código identificativo.
	 * 
	 * @param idVuelo código del vuelo buscado
	 * @return copia independiente del vuelo correspondiente al código indicado
	 * @throws IllegalArgumentException cuando idVuelo == null o el vuelo no existe
	 */
	public Vuelo getVuelo(String idVuelo) {
		return buscarElemento(this.vuelos, idVuelo, ERROR_VUELO_NO_ENCONTRADO).clone();
	}

	/**
	 * Consulta todos los vuelos registrados en el aeropuerto.
	 * 
	 * @return array con copias independientes de los vuelos registrados
	 */
	public Vuelo[] getVuelos() {
		Vuelo[] copia = new Vuelo[this.vuelos.size()];
		for (int i = 0; i < this.vuelos.size(); i++) {
			copia[i] = this.vuelos.get(i).clone();
		}
		return copia;
	}

	/**
	 * Cancela un vuelo registrado en el aeropuerto a partir de su código.
	 * 
	 * @param idVuelo código del vuelo a cancelar
	 * @throws IllegalArgumentException cuando idVuelo == null o el vuelo no existe
	 * @throws IllegalStateException cuando el vuelo ya está cancelado o ya ha despegado
	 */
	public void cancelarVuelo(String idVuelo) {
		Vuelo vuelo = buscarElemento(this.vuelos, idVuelo, ERROR_VUELO_NO_ENCONTRADO);
		vuelo.cancelar();
	}

	/**
	 * Registra el despegue de un vuelo del aeropuerto indicando su fecha y hora real de salida.
	 * 
	 * @param idVuelo código del vuelo que despega
	 * @param fechaHoraReal fecha y hora real de despegue
	 * @throws IllegalArgumentException cuando algún argumento es null o el vuelo no existe
	 * @throws IllegalStateException cuando el vuelo está cancelado o ya ha despegado
	 */
	public void registrarDespegueVuelo(String idVuelo, LocalDateTime fechaHoraReal) {
		Vuelo vuelo = buscarElemento(this.vuelos, idVuelo, ERROR_VUELO_NO_ENCONTRADO);
		vuelo.registrarDespegue(fechaHoraReal);
	}

	/**
	 * Emite una nueva tarjeta de embarque utilizando la credencial de creación del sistema.
	 * 
	 * @return nueva tarjeta de embarque inicializada
	 */
	public TarjetaEmbarque emitirNuevaTarjetaEmbarque() {
		return new TarjetaEmbarque(CREDENCIAL_CREAR_TARJETA);
	}

	/**
	 * Asigna un pasajero a un vuelo del aeropuerto y le emite tarjeta de embarque si no disponía de una.
	 * 
	 * @param idVuelo código del vuelo
	 * @param viajero pasajero a asignar
	 * @throws IllegalArgumentException cuando idVuelo == null, viajero == null,
	 * el vuelo no existe o el pasajero ya está en ese vuelo
	 * @throws IllegalStateException cuando el vuelo no admite al pasajero o a su equipaje
	 */
	public void asignarPasajeroAVuelo(String idVuelo, Viajero viajero) {
		if (viajero == null) {
			throw new IllegalArgumentException("El viajero no puede ser null.");
		}
		Vuelo vuelo = buscarElemento(this.vuelos, idVuelo, ERROR_VUELO_NO_ENCONTRADO);
		vuelo.addViajero(viajero);
		if (!viajero.tieneTarjetaEmbarque()) {
			viajero.asignarTarjetaEmbarque(emitirNuevaTarjetaEmbarque());
		}
	}

	private Vuelo obtenerVueloParaEmbarque(String idVuelo) {
		Vuelo vuelo = buscarElemento(this.vuelos, idVuelo, ERROR_VUELO_NO_ENCONTRADO);
		if (vuelo.isCancelado()) {
			throw new IllegalStateException("No se puede realizar el embarque de un vuelo cancelado.");
		}
		if (vuelo.isDespegado()) {
			throw new IllegalStateException("El vuelo ya ha despegado.");
		}
		return vuelo;
	}

	/**
	 * Realiza el embarque de todos los pasajeros de un vuelo con las tarjetas proporcionadas.
	 * 
	 * @param idVuelo código del vuelo a embarcar
	 * @param tarjetas array de tarjetas de embarque correspondientes a los pasajeros
	 * @throws IllegalArgumentException cuando algún argumento es null, el vuelo no existe,
	 * la longitud de tarjetas no coincide con el número de pasajeros o alguna tarjeta es null
	 * @throws IllegalStateException cuando el vuelo está cancelado, ya ha despegado
	 * o algún pasajero ya había embarcado
	 */
	public void realizarEmbarque(String idVuelo, TarjetaEmbarque[] tarjetas) {
		if (tarjetas == null) {
			throw new IllegalArgumentException("El array de tarjetas no puede ser null.");
		}
		Vuelo vuelo = obtenerVueloParaEmbarque(idVuelo);
		ArrayList<Viajero> pasajeros = vuelo.getViajerosInternos();
		if (pasajeros.size() != tarjetas.length) {
			throw new IllegalArgumentException("Número de tarjetas no coincide con número de pasajeros.");
		}
		for (int i = 0; i < tarjetas.length; i++) {
			if (tarjetas[i] == null) {
				throw new IllegalArgumentException("Ninguna tarjeta de embarque puede ser null.");
			}
		}
		for (int i = 0; i < pasajeros.size(); i++) {
			pasajeros.get(i).embarcar(tarjetas[i], CREDENCIAL_AUTORIZAR_EMBARQUE);
		}
	}

	/**
	 * Realiza el embarque de todos los pasajeros asignados a un vuelo autorizando sus tarjetas.
	 * 
	 * @param idVuelo código del vuelo a embarcar
	 * @throws IllegalArgumentException cuando idVuelo == null o el vuelo no existe
	 * @throws IllegalStateException cuando el vuelo está cancelado, ya ha despegado
	 * o algún pasajero ya había embarcado
	 */
	public void realizarEmbarque(String idVuelo) {
		Vuelo vuelo = obtenerVueloParaEmbarque(idVuelo);
		ArrayList<Viajero> pasajeros = vuelo.getViajerosInternos();
		for (int i = 0; i < pasajeros.size(); i++) {
			Viajero pasajero = pasajeros.get(i);
			if (!pasajero.tieneTarjetaEmbarque()) {
				pasajero.asignarTarjetaEmbarque(emitirNuevaTarjetaEmbarque());
			}
			pasajero.embarcar(CREDENCIAL_AUTORIZAR_EMBARQUE);
		}
	}

	/**
	 * Consulta todos los vuelos operativos del aeropuerto.
	 * 
	 * @return array con copias independientes de los vuelos operativos
	 */
	public Vuelo[] obtenerVuelosOperativos() {
		ArrayList<Vuelo> operativos = new ArrayList<>();
		for (int i = 0; i < this.vuelos.size(); i++) {
			if (this.vuelos.get(i).isOperativo()) {
				operativos.add(this.vuelos.get(i).clone());
			}
		}
		return convertirListaVuelosAArray(operativos);
	}

	/**
	 * Consulta todos los vuelos que se encuentran con retraso respecto a la hora indicada.
	 * 
	 * @param horaActual fecha y hora de referencia
	 * @return array con copias independientes de los vuelos retrasados
	 * @throws IllegalArgumentException cuando horaActual == null
	 */
	public Vuelo[] obtenerVuelosRetrasados(LocalDateTime horaActual) {
		if (horaActual == null) {
			throw new IllegalArgumentException("La hora actual no puede ser null.");
		}
		ArrayList<Vuelo> retrasados = new ArrayList<>();
		for (int i = 0; i < this.vuelos.size(); i++) {
			if (this.vuelos.get(i).isRetrasado(horaActual)) {
				retrasados.add(this.vuelos.get(i).clone());
			}
		}
		return convertirListaVuelosAArray(retrasados);
	}

	/**
	 * Consulta todos los vuelos cancelados del aeropuerto.
	 * 
	 * @return array con copias independientes de los vuelos cancelados
	 */
	public Vuelo[] obtenerVuelosCancelados() {
		ArrayList<Vuelo> cancelados = new ArrayList<>();
		for (int i = 0; i < this.vuelos.size(); i++) {
			if (this.vuelos.get(i).isCancelado()) {
				cancelados.add(this.vuelos.get(i).clone());
			}
		}
		return convertirListaVuelosAArray(cancelados);
	}

	/**
	 * Añade una cinta de recogida de equipajes al aeropuerto.
	 * 
	 * @param cinta cinta de recogida a añadir
	 * @throws IllegalArgumentException cuando cinta == null, no es admitida por este aeropuerto
	 * o ya existe otra con igual identificador
	 * @throws IllegalStateException cuando se ha alcanzado el límite máximo de cintas del aeropuerto
	 */
	public void addCinta(CintaRecogida cinta) {
		if (cinta == null) {
			throw new IllegalArgumentException("La cinta no puede ser null.");
		}
		if (!admiteCinta(cinta)) {
			throw new IllegalArgumentException("Este aeropuerto no admite el tipo de cinta indicado.");
		}
		if (existeElemento(this.cintas, cinta.getIdentificador())) {
			throw new IllegalArgumentException("Ya existe una cinta con ese identificador.");
		}
		if (this.cintas.size() >= this.maxCintas) {
			throw new IllegalStateException("No hay espacio para más cintas de recogida.");
		}
		this.cintas.add(cinta);
	}

	/**
	 * Elimina una cinta de recogida del aeropuerto a partir de su identificador.
	 * 
	 * @param idCinta identificador de la cinta a eliminar
	 * @throws IllegalArgumentException cuando idCinta == null o la cinta no existe
	 * @throws IllegalStateException cuando la cinta tiene equipaje sin recoger o está asignada a un vuelo operativo
	 */
	public void eliminarCinta(String idCinta) {
		CintaRecogida cinta = buscarElemento(this.cintas, idCinta, ERROR_CINTA_NO_ENCONTRADA);
		if (cinta.tieneEquipajePendiente()) {
			throw new IllegalStateException("No se puede eliminar una cinta con equipaje pendiente de recoger.");
		}
		if (estaCintaAsignadaAVueloActivo(cinta, null)) {
			throw new IllegalStateException("No se puede eliminar una cinta asignada a un vuelo operativo.");
		}
		eliminarElemento(this.cintas, idCinta, ERROR_CINTA_NO_ENCONTRADA);
	}

	/**
	 * Consulta una cinta de recogida del aeropuerto a partir de su identificador.
	 * 
	 * @param idCinta identificador de la cinta buscada
	 * @return copia independiente de la cinta de recogida correspondiente
	 * @throws IllegalArgumentException cuando idCinta == null o la cinta no existe
	 */
	public CintaRecogida getCinta(String idCinta) {
		return buscarElemento(this.cintas, idCinta, ERROR_CINTA_NO_ENCONTRADA).clone();
	}

	/**
	 * Modifica el estado operativo de una cinta de recogida registrada en el aeropuerto.
	 * 
	 * @param idCinta identificador de la cinta a modificar
	 * @param operativa true para activar la cinta; false para desactivarla
	 * @throws IllegalArgumentException cuando idCinta == null o la cinta no existe
	 */
	public void setCintaOperativa(String idCinta, boolean operativa) {
		CintaRecogida cinta = buscarElemento(this.cintas, idCinta, ERROR_CINTA_NO_ENCONTRADA);
		cinta.setOperativa(operativa);
	}

	private void validarVueloDeLlegada(Vuelo vuelo) {
		if (!vuelo.getPosicionLlegada().equals(this.coordenadas)) {
			throw new IllegalStateException(
					"Solo se pueden gestionar cintas de recogida para vuelos que aterrizan en este aeropuerto.");
		}
	}

	/**
	 * Asigna una cinta de recogida del aeropuerto a un vuelo de llegada registrado.
	 * 
	 * @param idVuelo código del vuelo
	 * @param cinta cinta de recogida a asignar
	 * @throws IllegalArgumentException cuando algún argumento es null, el vuelo no existe
	 * o la cinta no pertenece al aeropuerto
	 * @throws IllegalStateException cuando el vuelo no aterriza en este aeropuerto, está cancelado,
	 * el avión del vuelo no necesita cinta, la cinta no está operativa o sigue ocupada por otro vuelo
	 */
	public void asignarCintaAVuelo(String idVuelo, CintaRecogida cinta) {
		if (cinta == null) {
			throw new IllegalArgumentException("La cinta no puede ser null.");
		}
		Vuelo vuelo = buscarElemento(this.vuelos, idVuelo, ERROR_VUELO_NO_ENCONTRADO);
		CintaRecogida cintaInterna = buscarElemento(
				this.cintas, cinta.getIdentificador(), "La cinta no pertenece al aeropuerto.");
		validarVueloDeLlegada(vuelo);
		if (estaCintaAsignadaAVueloActivo(cintaInterna, vuelo)) {
			throw new IllegalStateException("La cinta ya está asignada a otro vuelo operativo.");
		}
		vuelo.asignarCinta(cintaInterna);
	}

	private boolean estaCintaAsignadaAVueloActivo(CintaRecogida cinta, Vuelo vueloExcluido) {
		for (int i = 0; i < this.vuelos.size(); i++) {
			Vuelo actual = this.vuelos.get(i);
			if (actual != vueloExcluido && actual.isOperativo()
					&& actual.tieneCintaAsignada(cinta)
					&& (!actual.isEquipajeDescargado() || cinta.tieneEquipajePendiente())) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Descarga el equipaje de un vuelo de llegada en la cinta de recogida que tiene asignada.
	 * 
	 * @param idVuelo código del vuelo cuyo equipaje se descarga
	 * @throws IllegalArgumentException cuando idVuelo == null o el vuelo no existe
	 * @throws IllegalStateException cuando el vuelo no aterriza en este aeropuerto
	 * o no puede descargar su equipaje en la cinta
	 */
	public void descargarEquipajeDeVuelo(String idVuelo) {
		Vuelo vuelo = buscarElemento(this.vuelos, idVuelo, ERROR_VUELO_NO_ENCONTRADO);
		validarVueloDeLlegada(vuelo);
		vuelo.descargarEquipajeEnCinta();
	}

	/**
	 * Consulta las cintas de recogida del aeropuerto que se encuentran operativas.
	 * 
	 * @return array con copias independientes de las cintas operativas
	 */
	public CintaRecogida[] consultarCintasOperativas() {
		ArrayList<CintaRecogida> operativas = new ArrayList<>();
		for (int i = 0; i < this.cintas.size(); i++) {
			if (this.cintas.get(i).isOperativa()) {
				operativas.add(this.cintas.get(i).clone());
			}
		}
		return convertirListaCintasAArray(operativas);
	}

	/**
	 * Consulta las cintas de recogida donde queda algún equipaje pendiente de recoger.
	 * 
	 * @return array con copias independientes de las cintas que contienen equipaje sin recoger
	 */
	public CintaRecogida[] consultarCintasConEquipajePendiente() {
		ArrayList<CintaRecogida> pendientes = new ArrayList<>();
		for (int i = 0; i < this.cintas.size(); i++) {
			if (this.cintas.get(i).tieneEquipajePendiente()) {
				pendientes.add(this.cintas.get(i).clone());
			}
		}
		return convertirListaCintasAArray(pendientes);
	}

	/**
	 * Consulta todas las cintas de recogida registradas en el aeropuerto.
	 * 
	 * @return array con copias independientes de las cintas del aeropuerto
	 */
	public CintaRecogida[] getCintas() {
		CintaRecogida[] copia = new CintaRecogida[this.cintas.size()];
		for (int i = 0; i < this.cintas.size(); i++) {
			copia[i] = this.cintas.get(i).clone();
		}
		return copia;
	}

	private <E extends Identificable> boolean existeElemento(ArrayList<E> lista, String idBuscado) {
		for (int i = 0; i < lista.size(); i++) {
			if (lista.get(i).getIdentificador().equals(idBuscado)) {
				return true;
			}
		}
		return false;
	}

	private <E extends Identificable> E buscarElemento(ArrayList<E> lista, String idBuscado, String mensajeError) {
		if (idBuscado == null) {
			throw new IllegalArgumentException(ERROR_ID_NULO);
		}
		for (int i = 0; i < lista.size(); i++) {
			E actual = lista.get(i);
			if (actual.getIdentificador().equals(idBuscado)) {
				return actual;
			}
		}
		throw new IllegalArgumentException(mensajeError);
	}

	private <E extends Identificable> E eliminarElemento(
			ArrayList<E> lista, String idBuscado, String mensajeError) {
		if (idBuscado == null) {
			throw new IllegalArgumentException(ERROR_ID_NULO);
		}
		for (int i = 0; i < lista.size(); i++) {
			if (lista.get(i).getIdentificador().equals(idBuscado)) {
				return lista.remove(i);
			}
		}
		throw new IllegalArgumentException(mensajeError);
	}

	private Vuelo[] convertirListaVuelosAArray(ArrayList<Vuelo> lista) {
		Vuelo[] resultado = new Vuelo[lista.size()];
		for (int i = 0; i < lista.size(); i++) {
			resultado[i] = lista.get(i);
		}
		return resultado;
	}

	private CintaRecogida[] convertirListaCintasAArray(ArrayList<CintaRecogida> lista) {
		CintaRecogida[] resultado = new CintaRecogida[lista.size()];
		for (int i = 0; i < lista.size(); i++) {
			resultado[i] = lista.get(i);
		}
		return resultado;
	}

	/**
	 * Crea una copia de la configuración básica y tarifas del aeropuerto sin vuelos ni cintas.
	 * 
	 * @return copia del aeropuerto con listas vacías de vuelos y cintas
	 */
	Aeropuerto copiaSinVuelos() {
		try {
			Aeropuerto copia = (Aeropuerto) super.clone();
			copia.longitudesPistas = copiarArrayDoubles(this.longitudesPistas);
			copia.vuelos = new ArrayList<>();
			copia.cintas = new ArrayList<>();
			return copia;
		} catch (CloneNotSupportedException e) {
			throw new AssertionError(e);
		}
	}

	/**
	 * Crea y devuelve una copia profunda del aeropuerto, sus pistas, sus cintas y sus vuelos.
	 * 
	 * @return copia profunda del aeropuerto
	 */
	@Override
	public Aeropuerto clone() {
		try {
			Aeropuerto copia = (Aeropuerto) super.clone();
			copia.longitudesPistas = copiarArrayDoubles(this.longitudesPistas);
			copia.cintas = clonarListaCintas(this.cintas);
			copia.vuelos = clonarListaVuelos(this, this.vuelos, copia, copia.cintas);
			return copia;
		} catch (CloneNotSupportedException e) {
			throw new AssertionError(e);
		}
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null || getClass() != obj.getClass()) {
			return false;
		}
		Aeropuerto otro = (Aeropuerto) obj;
		return this.codigoIATA.equals(otro.codigoIATA);
	}

	/**
	 * Devuelve una representación textual del objeto.
	 * Las subclases deben incluir sus atributos más relevantes.
	 * 
	 * @return representación en cadena del objeto
	 */
	@Override
	public abstract String toString();
}
