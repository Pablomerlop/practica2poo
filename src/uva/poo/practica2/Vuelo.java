package uva.poo.practica2;

import es.uva.inf.poo.maps.GPSCoordinate;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Implementación de un tipo de dato que representa un vuelo comercial, sus pasajeros y su logística de equipaje.
 * 
 * @author pablmer
 * @author seraran
 */
public class Vuelo implements Identificable, Cloneable {
	private static final double EPSILON = 1e-9;

	private String codigo;
	private Avion avion;
	private LocalDateTime fechaHoraSalida;
	private LocalDateTime fechaHoraLlegada;
	private LocalDateTime fechaHoraSalidaReal;
	private GPSCoordinate posicionSalida;
	private GPSCoordinate posicionLlegada;
	private ArrayList<Viajero> viajeros;
	private ArrayList<CintaRecogida> cintasAsignadas;
	private Aeropuerto aeropuertoDestino;
	private boolean cancelado;
	private boolean equipajeDescargado;

	/**
	 * Inicialización de un vuelo con su código, avión, fechas estimadas y coordenadas de origen y destino.
	 * 
	 * @param codigo código identificativo del vuelo
	 * @param avion avión asignado al vuelo
	 * @param fechaHoraSalida fecha y hora estimada de salida
	 * @param fechaHoraLlegada fecha y hora estimada de llegada
	 * @param posicionSalida coordenadas GPS del aeropuerto de salida
	 * @param posicionLlegada coordenadas GPS del aeropuerto de llegada
	 * @throws IllegalArgumentException cuando algún argumento es null, el código está vacío,
	 * !fechaHoraLlegada.isAfter(fechaHoraSalida) o el avión asignado no puede cubrir la distancia del vuelo
	 */
	public Vuelo(String codigo, Avion avion, LocalDateTime fechaHoraSalida,
			LocalDateTime fechaHoraLlegada, GPSCoordinate posicionSalida, GPSCoordinate posicionLlegada) {
		if (codigo == null || codigo.trim().isEmpty()) {
			throw new IllegalArgumentException("El código del vuelo no puede ser nulo ni vacío.");
		}
		if (avion == null) {
			throw new IllegalArgumentException("El avión asignado no puede ser null.");
		}
		if (fechaHoraSalida == null || fechaHoraLlegada == null) {
			throw new IllegalArgumentException("Las fechas de salida y llegada no pueden ser null.");
		}
		if (!fechaHoraLlegada.isAfter(fechaHoraSalida)) {
			throw new IllegalArgumentException("La fecha de llegada debe ser posterior a la de salida.");
		}
		if (posicionSalida == null || posicionLlegada == null) {
			throw new IllegalArgumentException("Las coordenadas GPS de salida y llegada no pueden ser null.");
		}
		double distancia = posicionSalida.getDistanceTo(posicionLlegada);
		if (!avion.puedeCubrirDistancia(distancia)) {
			throw new IllegalArgumentException("El avión asignado no puede cubrir la distancia del vuelo.");
		}
		this.codigo = codigo.trim();
		this.avion = avion.clone();
		this.fechaHoraSalida = fechaHoraSalida;
		this.fechaHoraLlegada = fechaHoraLlegada;
		this.fechaHoraSalidaReal = null;
		this.posicionSalida = posicionSalida;
		this.posicionLlegada = posicionLlegada;
		this.viajeros = new ArrayList<>();
		this.cintasAsignadas = new ArrayList<>();
		this.aeropuertoDestino = null;
		this.cancelado = false;
		this.equipajeDescargado = false;
	}

	/**
	 * Constructor copia que crea un vuelo con copia profunda de su avión, viajeros, cintas asignadas
	 * y configuración del aeropuerto de destino.
	 * 
	 * @param otro vuelo a copiar
	 * @throws IllegalArgumentException cuando otro == null
	 */
	public Vuelo(Vuelo otro) {
		if (otro == null) {
			throw new IllegalArgumentException("El vuelo a copiar no puede ser null.");
		}
		this.codigo = otro.codigo;
		this.avion = otro.avion.clone();
		this.fechaHoraSalida = otro.fechaHoraSalida;
		this.fechaHoraLlegada = otro.fechaHoraLlegada;
		this.fechaHoraSalidaReal = otro.fechaHoraSalidaReal;
		this.posicionSalida = otro.posicionSalida;
		this.posicionLlegada = otro.posicionLlegada;
		this.viajeros = clonarListaViajeros(otro.viajeros, this);
		this.cintasAsignadas = clonarListaCintas(otro.cintasAsignadas);
		if (otro.aeropuertoDestino != null) {
			this.aeropuertoDestino = otro.aeropuertoDestino.copiaSinVuelos();
		}
		this.cancelado = otro.cancelado;
		this.equipajeDescargado = otro.equipajeDescargado;
	}

	private ArrayList<Viajero> clonarListaViajeros(ArrayList<Viajero> originales, Vuelo vueloDestino) {
		ArrayList<Viajero> copia = new ArrayList<>();
		for (int i = 0; i < originales.size(); i++) {
			Viajero viajeroCopia = originales.get(i).clone();
			viajeroCopia.setVueloAsignado(vueloDestino);
			copia.add(viajeroCopia);
		}
		return copia;
	}

	private ArrayList<CintaRecogida> clonarListaCintas(ArrayList<CintaRecogida> originales) {
		ArrayList<CintaRecogida> copia = new ArrayList<>();
		for (int i = 0; i < originales.size(); i++) {
			copia.add(originales.get(i).clone());
		}
		return copia;
	}

	@Override
	public String getIdentificador() {
		return this.codigo;
	}

	/**
	 * Consulta el código del vuelo.
	 * 
	 * @return código del vuelo
	 */
	public String getCodigo() {
		return this.codigo;
	}

	/**
	 * Consulta el avión asignado al vuelo.
	 * 
	 * @return copia independiente del avión del vuelo
	 */
	public Avion getAvion() {
		return this.avion.clone();
	}

	/**
	 * Devuelve la referencia interna al avión asignado para validaciones dentro del paquete.
	 * 
	 * @return avión interno del vuelo
	 */
	Avion getAvionInterno() {
		return this.avion;
	}

	/**
	 * Redistribuye las plazas por clase del avión asignado al vuelo sin quedar por debajo
	 * de los viajeros ya asignados.
	 * 
	 * @param nuevasPrimera nuevo número de plazas en primera clase
	 * @param nuevasBusiness nuevo número de plazas en clase business
	 * @param nuevasTurista nuevo número de plazas en clase turista
	 * @throws IllegalArgumentException cuando la nueva distribución incumple las restricciones del avión
	 * @throws IllegalStateException cuando el vuelo está cancelado, ya ha despegado
	 * o el nuevo total de plazas es inferior al número actual de viajeros
	 */
	public void redistribuirPlazasAvion(int nuevasPrimera, int nuevasBusiness, int nuevasTurista) {
		if (this.cancelado) {
			throw new IllegalStateException("No se pueden redistribuir plazas en un vuelo cancelado.");
		}
		if (isDespegado()) {
			throw new IllegalStateException("No se pueden redistribuir plazas tras el despegue.");
		}
		if (nuevasPrimera + nuevasBusiness + nuevasTurista < this.viajeros.size()) {
			throw new IllegalStateException(
					"No se pueden reducir las plazas por debajo del número actual de viajeros.");
		}
		this.avion.redistribuirPlazas(nuevasPrimera, nuevasBusiness, nuevasTurista);
	}

	/**
	 * Consulta la fecha y hora estimada de salida.
	 * 
	 * @return fecha y hora estimada de salida
	 */
	public LocalDateTime getFechaHoraSalida() {
		return this.fechaHoraSalida;
	}

	/**
	 * Modifica la fecha y hora estimada de salida del vuelo.
	 * 
	 * @param nuevaFechaSalida nueva fecha y hora estimada de salida
	 * @throws IllegalArgumentException cuando nuevaFechaSalida == null
	 * o no es anterior a la fecha estimada de llegada
	 * @throws IllegalStateException cuando el vuelo está cancelado o ya ha despegado
	 */
	public void setFechaHoraSalida(LocalDateTime nuevaFechaSalida) {
		if (nuevaFechaSalida == null) {
			throw new IllegalArgumentException("La nueva fecha de salida no puede ser null.");
		}
		if (!this.fechaHoraLlegada.isAfter(nuevaFechaSalida)) {
			throw new IllegalArgumentException("La fecha de salida debe ser anterior a la de llegada.");
		}
		if (this.cancelado) {
			throw new IllegalStateException("No se puede reprogramar un vuelo cancelado.");
		}
		if (isDespegado()) {
			throw new IllegalStateException("No se puede cambiar la hora estimada de salida tras despegar.");
		}
		this.fechaHoraSalida = nuevaFechaSalida;
	}

	/**
	 * Consulta la fecha y hora estimada de llegada.
	 * 
	 * @return fecha y hora estimada de llegada
	 */
	public LocalDateTime getFechaHoraLlegada() {
		return this.fechaHoraLlegada;
	}

	/**
	 * Modifica la fecha y hora estimada de llegada del vuelo.
	 * 
	 * @param nuevaFechaLlegada nueva fecha y hora estimada de llegada
	 * @throws IllegalArgumentException cuando nuevaFechaLlegada == null
	 * o no es posterior a la fecha estimada de salida
	 * @throws IllegalStateException cuando el vuelo está cancelado
	 */
	public void setFechaHoraLlegada(LocalDateTime nuevaFechaLlegada) {
		if (nuevaFechaLlegada == null) {
			throw new IllegalArgumentException("La nueva fecha de llegada no puede ser null.");
		}
		if (!nuevaFechaLlegada.isAfter(this.fechaHoraSalida)) {
			throw new IllegalArgumentException("La fecha de llegada debe ser posterior a la de salida.");
		}
		if (this.cancelado) {
			throw new IllegalStateException("No se puede reprogramar un vuelo cancelado.");
		}
		this.fechaHoraLlegada = nuevaFechaLlegada;
	}

	/**
	 * Consulta la posición GPS del aeropuerto de salida.
	 * 
	 * @return coordenadas GPS de salida
	 */
	public GPSCoordinate getPosicionSalida() {
		return this.posicionSalida;
	}

	/**
	 * Consulta la posición GPS del aeropuerto de llegada.
	 * 
	 * @return coordenadas GPS de llegada
	 */
	public GPSCoordinate getPosicionLlegada() {
		return this.posicionLlegada;
	}

	/**
	 * Modifica la posición GPS del aeropuerto de llegada.
	 * 
	 * @param nuevaPosicionLlegada nuevas coordenadas GPS de llegada
	 * @throws IllegalArgumentException cuando nuevaPosicionLlegada == null
	 * o el avión asignado no puede cubrir la nueva distancia del vuelo
	 * @throws IllegalStateException cuando el vuelo está cancelado
	 */
	public void setPosicionLlegada(GPSCoordinate nuevaPosicionLlegada) {
		if (nuevaPosicionLlegada == null) {
			throw new IllegalArgumentException("La nueva posición GPS de llegada no puede ser null.");
		}
		if (this.cancelado) {
			throw new IllegalStateException("No se puede cambiar el destino de un vuelo cancelado.");
		}
		double nuevaDistancia = this.posicionSalida.getDistanceTo(nuevaPosicionLlegada);
		if (!this.avion.puedeCubrirDistancia(nuevaDistancia)) {
			throw new IllegalArgumentException("El avión asignado no puede cubrir la nueva distancia del vuelo.");
		}
		this.posicionLlegada = nuevaPosicionLlegada;
		if (this.aeropuertoDestino != null
				&& !this.aeropuertoDestino.getCoordenadas().equals(nuevaPosicionLlegada)) {
			this.aeropuertoDestino = null;
		}
	}

	/**
	 * Consulta la distancia en kilómetros entre el aeropuerto de salida y el de llegada.
	 * 
	 * @return distancia del trayecto en kilómetros
	 */
	public double getDistancia() {
		return this.posicionSalida.getDistanceTo(this.posicionLlegada);
	}

	/**
	 * Asocia el aeropuerto de destino en el que aterriza este vuelo.
	 * 
	 * @param aeropuerto aeropuerto de destino
	 */
	void asignarAeropuertoDestino(Aeropuerto aeropuerto) {
		this.aeropuertoDestino = aeropuerto;
	}

	/**
	 * Comprueba si el vuelo tiene un aeropuerto de destino registrado.
	 * 
	 * @return true si tiene aeropuerto de destino asignado; false en caso contrario
	 */
	public boolean tieneAeropuertoDestino() {
		return this.aeropuertoDestino != null;
	}

	/**
	 * Consulta la tasa de aterrizaje que aplicará el aeropuerto de destino a este vuelo.
	 * 
	 * @return importe de la tasa de aterrizaje
	 * @throws IllegalStateException cuando el vuelo no tiene un aeropuerto de destino asignado
	 */
	public double getTasaAterrizaje() {
		if (this.aeropuertoDestino == null) {
			throw new IllegalStateException("El vuelo no tiene un aeropuerto de destino asignado.");
		}
		return this.aeropuertoDestino.calcularTasaAterrizaje(this);
	}

	/**
	 * Comprueba si el vuelo tiene una cinta de recogida asignada.
	 * 
	 * @return true si tiene cinta asignada; false en caso contrario
	 */
	public boolean tieneCintaAsignada() {
		return !this.cintasAsignadas.isEmpty();
	}

	/**
	 * Comprueba si una cinta de recogida concreta está asignada a este vuelo.
	 * 
	 * @param cinta cinta de recogida a comprobar
	 * @return true si la cinta está asignada al vuelo; false en caso contrario
	 * @throws IllegalArgumentException cuando cinta == null
	 */
	public boolean tieneCintaAsignada(CintaRecogida cinta) {
		if (cinta == null) {
			throw new IllegalArgumentException("La cinta a consultar no puede ser null.");
		}
		for (int i = 0; i < this.cintasAsignadas.size(); i++) {
			if (this.cintasAsignadas.get(i).getIdentificador().equals(cinta.getIdentificador())) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Consulta la primera cinta de recogida asignada al vuelo.
	 * 
	 * @return copia independiente de la cinta de recogida asignada
	 * @throws IllegalStateException cuando el vuelo no tiene ninguna cinta asignada
	 */
	public CintaRecogida getCintaAsignada() {
		if (!tieneCintaAsignada()) {
			throw new IllegalStateException("El vuelo no tiene ninguna cinta asignada.");
		}
		return this.cintasAsignadas.get(0).clone();
	}

	/**
	 * Consulta todas las cintas de recogida asignadas al vuelo.
	 * 
	 * @return array con copias independientes de las cintas asignadas
	 */
	public CintaRecogida[] getCintasAsignadas() {
		CintaRecogida[] copia = new CintaRecogida[this.cintasAsignadas.size()];
		for (int i = 0; i < this.cintasAsignadas.size(); i++) {
			copia[i] = this.cintasAsignadas.get(i).clone();
		}
		return copia;
	}

	/**
	 * Comprueba si el vuelo se encuentra cancelado.
	 * 
	 * @return true si está cancelado; false en caso contrario
	 */
	public boolean isCancelado() {
		return this.cancelado;
	}

	/**
	 * Cancela el vuelo y libera sus cintas asignadas si las tuviera.
	 * 
	 * @throws IllegalStateException cuando el vuelo ya está cancelado o ya ha despegado
	 */
	public void cancelar() {
		if (this.cancelado) {
			throw new IllegalStateException("El vuelo ya está cancelado.");
		}
		if (isDespegado()) {
			throw new IllegalStateException("No se puede cancelar un vuelo que ya ha despegado.");
		}
		this.cancelado = true;
		this.cintasAsignadas.clear();
	}

	/**
	 * Comprueba si el vuelo se encuentra operativo (no cancelado).
	 * 
	 * @return true si está operativo; false en caso contrario
	 */
	public boolean isOperativo() {
		return !this.cancelado;
	}

	/**
	 * Comprueba si el vuelo ya ha despegado.
	 * 
	 * @return true si se ha registrado el despegue; false en caso contrario
	 */
	public boolean isDespegado() {
		return this.fechaHoraSalidaReal != null;
	}

	/**
	 * Consulta la fecha y hora real en la que despegó el vuelo.
	 * 
	 * @return fecha y hora real de salida
	 * @throws IllegalStateException cuando el vuelo aún no ha despegado
	 */
	public LocalDateTime getFechaHoraSalidaReal() {
		if (!isDespegado()) {
			throw new IllegalStateException("El vuelo aún no ha despegado.");
		}
		return this.fechaHoraSalidaReal;
	}

	/**
	 * Registra la fecha y hora real de despegue del vuelo.
	 * 
	 * @param fechaHoraReal fecha y hora en la que despega el vuelo
	 * @throws IllegalArgumentException cuando fechaHoraReal == null
	 * @throws IllegalStateException cuando el vuelo está cancelado o ya ha despegado
	 */
	public void registrarDespegue(LocalDateTime fechaHoraReal) {
		if (fechaHoraReal == null) {
			throw new IllegalArgumentException("La fecha y hora real de salida no puede ser null.");
		}
		if (this.cancelado) {
			throw new IllegalStateException("Un vuelo cancelado no puede despegar.");
		}
		if (isDespegado()) {
			throw new IllegalStateException("El vuelo ya ha despegado.");
		}
		this.fechaHoraSalidaReal = fechaHoraReal;
	}

	/**
	 * Comprueba si el vuelo está retrasado con respecto a la fecha y hora actual indicada.
	 * 
	 * @param horaActual fecha y hora de referencia para la consulta
	 * @return true si el vuelo no está cancelado y acumula retraso; false en caso contrario
	 * @throws IllegalArgumentException cuando horaActual == null
	 */
	public boolean isRetrasado(LocalDateTime horaActual) {
		if (horaActual == null) {
			throw new IllegalArgumentException("La hora actual no puede ser null.");
		}
		if (this.cancelado) {
			return false;
		}
		if (isDespegado()) {
			return this.fechaHoraSalidaReal.isAfter(this.fechaHoraSalida);
		}
		return horaActual.isAfter(this.fechaHoraSalida);
	}

	/**
	 * Consulta el número total de maletas facturadas entre todos los viajeros del vuelo.
	 * 
	 * @return total de maletas en el vuelo
	 */
	public int getNumeroMaletasTotales() {
		int totalMaletas = 0;
		for (int i = 0; i < this.viajeros.size(); i++) {
			totalMaletas += this.viajeros.get(i).getNumMaletas();
		}
		return totalMaletas;
	}

	/**
	 * Consulta el número total de maletas que viajan en la bodega del avión.
	 * 
	 * @return total de maletas en bodega
	 */
	public int getNumeroMaletasBodega() {
		int totalBodega = 0;
		for (int i = 0; i < this.viajeros.size(); i++) {
			totalBodega += this.viajeros.get(i).getNumMaletasBodega();
		}
		return totalBodega;
	}

	/**
	 * Consulta el peso total en kilogramos del equipaje de todos los viajeros del vuelo.
	 * 
	 * @return peso total del equipaje en kilogramos
	 */
	public double getPesoTotalEquipaje() {
		double pesoTotal = 0.0;
		for (int i = 0; i < this.viajeros.size(); i++) {
			pesoTotal += this.viajeros.get(i).getPesoTotalEquipaje();
		}
		return pesoTotal;
	}

	/**
	 * Consulta el peso total en kilogramos del equipaje que viaja en la bodega del avión.
	 * 
	 * @return peso total del equipaje de bodega en kilogramos
	 */
	public double getPesoEquipajeBodega() {
		double pesoBodega = 0.0;
		for (int i = 0; i < this.viajeros.size(); i++) {
			pesoBodega += this.viajeros.get(i).getPesoEquipajeBodega();
		}
		return pesoBodega;
	}

	/**
	 * Verifica si el avión admite añadir el número de bultos y el peso de bodega indicados.
	 * 
	 * @param bultosBodegaExtra número adicional de bultos para bodega
	 * @param pesoBodegaExtra peso adicional en kilogramos para bodega
	 * @throws IllegalStateException cuando el vuelo está cancelado, ya ha despegado
	 * o se supera la capacidad de bodega del avión
	 */
	void validarCapacidadEquipajeExtra(int bultosBodegaExtra, double pesoBodegaExtra) {
		if (this.cancelado) {
			throw new IllegalStateException("El vuelo está cancelado.");
		}
		if (isDespegado()) {
			throw new IllegalStateException("El vuelo ya ha despegado.");
		}
		if (getNumeroMaletasBodega() + bultosBodegaExtra > this.avion.getMaxMaletas()) {
			throw new IllegalStateException("El equipaje excede el número máximo de maletas del avión.");
		}
		if (getPesoEquipajeBodega() + pesoBodegaExtra > this.avion.getEquipajeMaxKg() + EPSILON) {
			throw new IllegalStateException("El equipaje excede el peso máximo del avión.");
		}
	}

	private boolean existeViajero(String idViajero) {
		for (int i = 0; i < this.viajeros.size(); i++) {
			if (this.viajeros.get(i).getIdentificador().equals(idViajero)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Asigna un viajero al vuelo verificando plazas disponibles y límites de equipaje del avión.
	 * 
	 * @param viajero viajero a añadir al vuelo
	 * @throws IllegalArgumentException cuando viajero == null o ya está asignado a este vuelo
	 * @throws IllegalStateException cuando el vuelo está cancelado, ya ha despegado, está lleno,
	 * el viajero pertenece a otro vuelo o su equipaje excede la capacidad de bodega del avión
	 */
	public void addViajero(Viajero viajero) {
		if (viajero == null) {
			throw new IllegalArgumentException("El viajero no puede ser null.");
		}
		if (existeViajero(viajero.getIdentificador())) {
			throw new IllegalArgumentException("El viajero ya está asignado a este vuelo.");
		}
		if (this.cancelado) {
			throw new IllegalStateException("No se pueden añadir viajeros a un vuelo cancelado.");
		}
		if (isDespegado()) {
			throw new IllegalStateException("No se pueden añadir viajeros a un vuelo que ya ha despegado.");
		}
		if (viajero.getVueloAsignado() != null) {
			throw new IllegalStateException("El viajero ya está asignado a otro vuelo.");
		}
		if (this.viajeros.size() >= this.avion.getPlazasTotales()) {
			throw new IllegalStateException("El vuelo está lleno según las plazas actuales del avión.");
		}
		
		validarCapacidadEquipajeExtra(viajero.getNumMaletasBodega(), viajero.getPesoEquipajeBodega());
		this.viajeros.add(viajero);
		viajero.setVueloAsignado(this);
	}

	/**
	 * Asigna una cinta de recogida operativa al vuelo.
	 * 
	 * @param cinta cinta de recogida a asignar
	 * @throws IllegalArgumentException cuando cinta == null
	 * @throws IllegalStateException cuando el vuelo está cancelado, el avión asignado no necesita cinta
	 * o la cinta no está operativa
	 */
	public void asignarCinta(CintaRecogida cinta) {
		if (cinta == null) {
			throw new IllegalArgumentException("La cinta asignada no puede ser null.");
		}
		if (this.cancelado) {
			throw new IllegalStateException("No se puede asignar cinta a un vuelo cancelado.");
		}
		if (!this.avion.necesitaCintaRecogida()) {
			throw new IllegalStateException("El avión asignado a este vuelo no necesita cinta de recogida.");
		}
		if (!cinta.isOperativa()) {
			throw new IllegalStateException("La cinta asignada debe estar operativa.");
		}
		if (!tieneCintaAsignada(cinta)) {
			this.cintasAsignadas.add(cinta);
		}
	}

	/**
	 * Comprueba si el equipaje del vuelo ya ha sido descargado en la cinta de recogida.
	 * 
	 * @return true si ya fue descargado; false en caso contrario
	 */
	public boolean isEquipajeDescargado() {
		return this.equipajeDescargado;
	}

	/**
	 * Descarga en las cintas de recogida asignadas todas las maletas del vuelo que requieren cinta,
	 * distribuyendo cada bulto en una cinta compatible con capacidad suficiente.
	 * 
	 * @throws IllegalStateException cuando el vuelo está cancelado, el avión no necesita cinta,
	 * no tiene cintas asignadas, alguna cinta no está operativa, el equipaje ya fue descargado,
	 * no existe cinta compatible para alguna maleta o las cintas no tienen capacidad suficiente
	 */
	public void descargarEquipajeEnCinta() {
		if (this.cancelado) {
			throw new IllegalStateException("No se puede descargar equipaje de un vuelo cancelado.");
		}
		if (!this.avion.necesitaCintaRecogida()) {
			throw new IllegalStateException("El avión asignado a este vuelo no necesita cinta de recogida.");
		}
		if (!tieneCintaAsignada()) {
			throw new IllegalStateException("El vuelo no tiene ninguna cinta de recogida asignada.");
		}
		if (this.equipajeDescargado) {
			throw new IllegalStateException("El equipaje de este vuelo ya ha sido descargado.");
		}
		for (int i = 0; i < this.cintasAsignadas.size(); i++) {
			if (!this.cintasAsignadas.get(i).isOperativa()) {
				throw new IllegalStateException("Alguna cinta asignada al vuelo no está operativa.");
			}
		}
		ArrayList<Maleta> maletasParaCinta = obtenerMaletasParaCinta();
		CintaRecogida[] destinos = planificarDescarga(maletasParaCinta);
		for (int i = 0; i < maletasParaCinta.size(); i++) {
			destinos[i].depositarMaleta(maletasParaCinta.get(i));
		}
		this.equipajeDescargado = true;
	}

	private ArrayList<Maleta> obtenerMaletasParaCinta() {
		ArrayList<Maleta> resultado = new ArrayList<>();
		for (int i = 0; i < this.viajeros.size(); i++) {
			ArrayList<Maleta> maletasViajero = this.viajeros.get(i).getMaletasInternas();
			for (int j = 0; j < maletasViajero.size(); j++) {
				Maleta maleta = maletasViajero.get(j);
				if (maleta.requiereCintaRecogida()) {
					resultado.add(maleta);
				}
			}
		}
		return resultado;
	}

	private CintaRecogida[] planificarDescarga(ArrayList<Maleta> maletas) {
		int numCintas = this.cintasAsignadas.size();
		int[] huecosRestantes = new int[numCintas];
		double[] pesoRestante = new double[numCintas];
		for (int i = 0; i < numCintas; i++) {
			huecosRestantes[i] = this.cintasAsignadas.get(i).getHuecosLibres();
			pesoRestante[i] = this.cintasAsignadas.get(i).getCapacidadLibre();
		}
		CintaRecogida[] destinos = new CintaRecogida[maletas.size()];
		for (int i = 0; i < maletas.size(); i++) {
			Maleta maleta = maletas.get(i);
			int indiceCinta = seleccionarCintaParaMaleta(maleta, huecosRestantes, pesoRestante);
			huecosRestantes[indiceCinta]--;
			pesoRestante[indiceCinta] -= maleta.getPeso();
			destinos[i] = this.cintasAsignadas.get(indiceCinta);
		}
		return destinos;
	}

	private int seleccionarCintaParaMaleta(Maleta maleta, int[] huecosRestantes, double[] pesoRestante) {
		boolean existeCompatible = false;
		boolean existeConHueco = false;
		for (int i = 0; i < this.cintasAsignadas.size(); i++) {
			CintaRecogida cinta = this.cintasAsignadas.get(i);
			if (cinta.admiteMaleta(maleta)) {
				existeCompatible = true;
				if (huecosRestantes[i] > 0) {
					existeConHueco = true;
					if (maleta.getPeso() <= pesoRestante[i] + EPSILON) {
						return i;
					}
				}
			}
		}
		if (!existeCompatible) {
			throw new IllegalStateException(
					"No hay ninguna cinta compatible asignada para la maleta " + maleta.getIdentificador() + ".");
		}
		if (!existeConHueco) {
			throw new IllegalStateException("No caben todas las maletas del vuelo en las cintas asignadas.");
		}
		throw new IllegalStateException(
				"El peso del equipaje del vuelo supera la capacidad libre de las cintas asignadas.");
	}

	/**
	 * Consulta el número de viajeros asignados actualmente al vuelo.
	 * 
	 * @return número de viajeros en el vuelo
	 */
	public int getNumViajeros() {
		return this.viajeros.size();
	}

	/**
	 * Consulta la lista de viajeros asignados al vuelo.
	 * 
	 * @return array con copias independientes de los viajeros del vuelo
	 */
	public Viajero[] getViajeros() {
		Viajero[] copia = new Viajero[this.viajeros.size()];
		for (int i = 0; i < this.viajeros.size(); i++) {
			copia[i] = this.viajeros.get(i).clone();
		}
		return copia;
	}

	/**
	 * Devuelve la lista interna de viajeros para operaciones de embarque.
	 * 
	 * @return lista interna de viajeros del vuelo
	 */
	ArrayList<Viajero> getViajerosInternos() {
		return this.viajeros;
	}
	
	private CintaRecogida buscarCintaPorId(ArrayList<CintaRecogida> lista, String idCinta) {
		for (int i = 0; i < lista.size(); i++) {
			if (lista.get(i).getIdentificador().equals(idCinta)) {
				return lista.get(i);
			}
		}
		return null;
	}

	/**
	 * Clona este vuelo reasignando sus referencias de cintas y aeropuerto de destino
	 * a las de un aeropuerto clonado.
	 * 
	 * @param aeropuertoOriginal aeropuerto original que se está clonando
	 * @param nuevoAeropuerto instancia clonada del aeropuerto
	 * @param nuevasCintas lista de cintas clonadas del nuevo aeropuerto
	 * @return copia profunda del vuelo enlazada al aeropuerto clonado
	 */
	Vuelo clonarParaAeropuerto(Aeropuerto aeropuertoOriginal, Aeropuerto nuevoAeropuerto,
			ArrayList<CintaRecogida> nuevasCintas) {
		try {
			Vuelo copia = (Vuelo) super.clone();
			copia.avion = this.avion.clone();
			copia.viajeros = clonarListaViajeros(this.viajeros, copia);
			copia.cintasAsignadas = new ArrayList<>();
			for (int i = 0; i < this.cintasAsignadas.size(); i++) {
				CintaRecogida cintaOriginal = this.cintasAsignadas.get(i);
				CintaRecogida cintaEnCopia = buscarCintaPorId(nuevasCintas, cintaOriginal.getIdentificador());
				if (cintaEnCopia != null) {
					copia.cintasAsignadas.add(cintaEnCopia);
				} else {
					copia.cintasAsignadas.add(cintaOriginal.clone());
				}
			}
			if (this.aeropuertoDestino == aeropuertoOriginal) {
				copia.aeropuertoDestino = nuevoAeropuerto;
			} else if (this.aeropuertoDestino != null) {
				copia.aeropuertoDestino = this.aeropuertoDestino.copiaSinVuelos();
			} else {
				copia.aeropuertoDestino = null;
			}
			return copia;
		} catch (CloneNotSupportedException e) {
			throw new AssertionError(e);
		}
	}

	/**
	 * Crea y devuelve una copia profunda del vuelo, su avión, sus viajeros y sus cintas asignadas.
	 * 
	 * @return copia profunda del vuelo
	 */
	@Override
	public Vuelo clone() {
		try {
			Vuelo copia = (Vuelo) super.clone();
			copia.avion = this.avion.clone();
			copia.viajeros = clonarListaViajeros(this.viajeros, copia);
			copia.cintasAsignadas = clonarListaCintas(this.cintasAsignadas);
			if (this.aeropuertoDestino != null) {
				copia.aeropuertoDestino = this.aeropuertoDestino.copiaSinVuelos();
			}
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
		Vuelo otro = (Vuelo) obj;
		return this.codigo.equals(otro.codigo);
	}

	@Override
	public String toString() {
		return "Vuelo [codigo=" + this.codigo + ", avion=" + this.avion.getMatricula()
				+ ", viajeros=" + getNumViajeros() + ", cancelado=" + this.cancelado + "]";
	}
}
