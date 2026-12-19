package uva.poo.practica2;

import fabricante.externo.tarjeta.TarjetaEmbarque;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Implementación de un tipo de dato que representa un pasajero con sus maletas y estado de embarque.
 * 
 * @author pablmer
 * @author seraran
 */
public class Viajero implements Identificable, Cloneable {
	private static final String ERROR_MALETA_NULO = "La maleta no puede ser null.";

	private String identificador;
	private String nombre;
	private String apellidos;
	private int maxMaletas;
	private ArrayList<Maleta> maletas;
	private TarjetaEmbarque tarjetaEmbarque;
	private Vuelo vueloAsignado;

	/**
	 * Inicialización de un viajero indicando su documento identificativo, nombre, apellidos y límite de maletas.
	 * 
	 * @param identificador número de DNI o pasaporte
	 * @param nombre nombre de pila del viajero
	 * @param apellidos apellidos del viajero
	 * @param maxMaletas número máximo de maletas que puede facturar
	 * @throws IllegalArgumentException cuando identificador, nombre o apellidos son null o cadenas vacías
	 * @throws IllegalArgumentException cuando maxMaletas &lt; 0
	 */
	public Viajero(String identificador, String nombre, String apellidos, int maxMaletas) {
		if (identificador == null || identificador.trim().isEmpty()) {
			throw new IllegalArgumentException("El DNI o pasaporte no puede ser nulo ni vacío.");
		}
		if (nombre == null || nombre.trim().isEmpty()) {
			throw new IllegalArgumentException("El nombre no puede ser nulo ni vacío.");
		}
		if (apellidos == null || apellidos.trim().isEmpty()) {
			throw new IllegalArgumentException("Los apellidos no pueden ser nulos ni vacíos.");
		}
		if (maxMaletas < 0) {
			throw new IllegalArgumentException("El máximo de maletas no puede ser negativo.");
		}
		this.identificador = identificador.trim();
		this.nombre = nombre.trim();
		this.apellidos = apellidos.trim();
		this.maxMaletas = maxMaletas;
		this.maletas = new ArrayList<>();
		this.tarjetaEmbarque = null;
		this.vueloAsignado = null;
	}

	/**
	 * Constructor copia que inicializa un viajero con copia profunda de sus maletas y tarjeta de embarque.
	 * El viajero copiado no queda vinculado al vuelo del viajero original.
	 * 
	 * @param otro viajero a copiar
	 * @throws IllegalArgumentException cuando otro == null
	 */
	public Viajero(Viajero otro) {
		if (otro == null) {
			throw new IllegalArgumentException("El viajero a copiar no puede ser null.");
		}
		this.identificador = otro.identificador;
		this.nombre = otro.nombre;
		this.apellidos = otro.apellidos;
		this.maxMaletas = otro.maxMaletas;
		this.maletas = clonarListaMaletas(otro.maletas);
		this.tarjetaEmbarque = clonarTarjetaEmbarque(otro.tarjetaEmbarque);
		this.vueloAsignado = null;
	}

	private ArrayList<Maleta> clonarListaMaletas(ArrayList<Maleta> originales) {
		ArrayList<Maleta> copia = new ArrayList<>();
		for (int i = 0; i < originales.size(); i++) {
			copia.add(originales.get(i).clone());
		}
		return copia;
	}

	private TarjetaEmbarque clonarTarjetaEmbarque(TarjetaEmbarque original) {
		if (original == null) {
			return null;
		}
		TarjetaEmbarque copia = new TarjetaEmbarque(Aeropuerto.CREDENCIAL_CREAR_TARJETA);
		if (original.isEmbarcado()) {
			copia.autorizaEmbarque(Aeropuerto.CREDENCIAL_AUTORIZAR_EMBARQUE);
		}
		return copia;
	}

	@Override
	public String getIdentificador() {
		return this.identificador;
	}

	/**
	 * Consulta el nombre del viajero.
	 * 
	 * @return nombre del viajero
	 */
	public String getNombre() {
		return this.nombre;
	}

	/**
	 * Consulta los apellidos del viajero.
	 * 
	 * @return apellidos del viajero
	 */
	public String getApellidos() {
		return this.apellidos;
	}

	/**
	 * Comprueba si el viajero ya ha embarcado en el vuelo.
	 * 
	 * @return true si ha embarcado; false en caso contrario
	 */
	public boolean isEmbarcado() {
		return this.tarjetaEmbarque != null && this.tarjetaEmbarque.isEmbarcado();
	}

	/**
	 * Comprueba si el viajero dispone de tarjeta de embarque asignada.
	 * 
	 * @return true si tiene tarjeta de embarque; false en caso contrario
	 */
	public boolean tieneTarjetaEmbarque() {
		return this.tarjetaEmbarque != null;
	}

	/**
	 * Consulta la tarjeta de embarque del viajero.
	 * 
	 * @return copia independiente de la tarjeta de embarque asociada
	 * @throws IllegalStateException cuando el viajero no tiene tarjeta de embarque asignada
	 */
	public TarjetaEmbarque getTarjetaEmbarque() {
		if (!tieneTarjetaEmbarque()) {
			throw new IllegalStateException("El viajero no tiene tarjeta de embarque asignada.");
		}
		return clonarTarjetaEmbarque(this.tarjetaEmbarque);
	}

	/**
	 * Asigna una tarjeta de embarque sin usar al viajero.
	 * 
	 * @param tarjeta tarjeta de embarque a asignar
	 * @throws IllegalArgumentException cuando tarjeta == null o ya ha sido usada para embarcar
	 * @throws IllegalStateException cuando el viajero ya ha embarcado
	 */
	public void asignarTarjetaEmbarque(TarjetaEmbarque tarjeta) {
		if (tarjeta == null) {
			throw new IllegalArgumentException("La tarjeta de embarque no puede ser null.");
		}
		if (tarjeta.isEmbarcado()) {
			throw new IllegalArgumentException("No se puede asignar una tarjeta ya utilizada para embarcar.");
		}
		if (isEmbarcado()) {
			throw new IllegalStateException("El viajero ya ha embarcado.");
		}
		this.tarjetaEmbarque = clonarTarjetaEmbarque(tarjeta);
	}

	/**
	 * Consulta el vuelo actualmente asignado al viajero.
	 * 
	 * @return vuelo asignado o null si todavía no pertenece a ningún vuelo
	 */
	Vuelo getVueloAsignado() {
		return this.vueloAsignado;
	}

	/**
	 * Asocia o desvincula el vuelo asignado al viajero.
	 * 
	 * @param vuelo vuelo a asignar, o null para desvincularlo
	 */
	void setVueloAsignado(Vuelo vuelo) {
		this.vueloAsignado = vuelo;
	}

	private Maleta buscarMaleta(String idMaleta) {
		for (int i = 0; i < this.maletas.size(); i++) {
			if (this.maletas.get(i).getIdentificador().equals(idMaleta)) {
				return this.maletas.get(i);
			}
		}
		return null;
	}

	/**
	 * Factura una maleta asociándola al viajero y verificando la capacidad del vuelo si ya tiene uno asignado.
	 * 
	 * @param maleta maleta a facturar
	 * @throws IllegalArgumentException cuando maleta == null o el viajero ya tiene una maleta con igual identificador
	 * @throws IllegalStateException cuando el viajero ya ha embarcado, ha alcanzado su límite de maletas,
	 * la maleta ya fue facturada o recogida, o supera la capacidad del avión del vuelo asignado
	 */
	public void facturarMaleta(Maleta maleta) {
		if (maleta == null) {
			throw new IllegalArgumentException(ERROR_MALETA_NULO);
		}
		if (isEmbarcado()) {
			throw new IllegalStateException("No se puede facturar equipaje después de embarcar.");
		}
		if (maleta.isFacturada() || maleta.isRecogida()) {
			throw new IllegalStateException("La maleta ya ha sido facturada o recogida previamente.");
		}
		if (buscarMaleta(maleta.getIdentificador()) != null) {
			throw new IllegalArgumentException("El viajero ya tiene una maleta con ese identificador.");
		}
		if (this.maletas.size() >= this.maxMaletas) {
			throw new IllegalStateException("Ha sido alcanzado el límite de maletas facturadas.");
		}
		
		if (this.vueloAsignado != null) {
			int bultosBodegaExtra = 0;
			double pesoBodegaExtra = 0.0;
			if (maleta.vaABodega()) {
				bultosBodegaExtra = 1;
				pesoBodegaExtra = maleta.getPeso();
			}
			this.vueloAsignado.validarCapacidadEquipajeExtra(bultosBodegaExtra, pesoBodegaExtra);
		}

		maleta.marcarFacturada();
		this.maletas.add(maleta);
	}

	/**
	 * Comprueba si una maleta pertenece al equipaje facturado de este viajero.
	 * 
	 * @param maleta maleta a comprobar
	 * @return true si está facturada por este viajero; false en caso contrario
	 * @throws IllegalArgumentException cuando maleta == null
	 */
	public boolean tieneMaletaFacturada(Maleta maleta) {
		if (maleta == null) {
			throw new IllegalArgumentException(ERROR_MALETA_NULO);
		}
		return buscarMaleta(maleta.getIdentificador()) != null;
	}

	/**
	 * Retira de una cinta de recogida una maleta perteneciente a este viajero.
	 * 
	 * @param cinta cinta de recogida donde se encuentra la maleta
	 * @param maleta maleta propia a recoger
	 * @param fechaHoraRecogida fecha y hora de la recogida
	 * @throws IllegalArgumentException cuando alguno de los argumentos es null, la maleta no pertenece
	 * al viajero o no se encuentra en la cinta
	 * @throws IllegalStateException cuando la cinta está vacía
	 */
	public void recogerMaleta(CintaRecogida cinta, Maleta maleta, LocalDateTime fechaHoraRecogida) {
		if (cinta == null) {
			throw new IllegalArgumentException("La cinta de recogida no puede ser null.");
		}
		if (maleta == null) {
			throw new IllegalArgumentException(ERROR_MALETA_NULO);
		}
		if (fechaHoraRecogida == null) {
			throw new IllegalArgumentException("La fecha y hora de recogida no puede ser null.");
		}
		Maleta maletaPropia = buscarMaleta(maleta.getIdentificador());
		if (maletaPropia == null) {
			throw new IllegalArgumentException("La maleta indicada no pertenece a este viajero.");
		}
		cinta.retirarMaleta(maletaPropia, fechaHoraRecogida);
		if (maleta != maletaPropia && !maleta.isRecogida()) {
			maleta.registrarRecogida(fechaHoraRecogida);
		}
	}

	/**
	 * Consulta el número de maletas facturadas por el viajero.
	 * 
	 * @return cantidad de maletas facturadas
	 */
	public int getNumMaletas() {
		return this.maletas.size();
	}

	/**
	 * Consulta el número de maletas del viajero que se transportan en la bodega del avión.
	 * 
	 * @return cantidad de maletas de bodega
	 */
	public int getNumMaletasBodega() {
		int bultosBodega = 0;
		for (int i = 0; i < this.maletas.size(); i++) {
			if (this.maletas.get(i).vaABodega()) {
				bultosBodega++;
			}
		}
		return bultosBodega;
	}

	/**
	 * Consulta el peso total en kilogramos de todas las maletas facturadas por el viajero.
	 * 
	 * @return peso total del equipaje en kilogramos
	 */
	public double getPesoTotalEquipaje() {
		double pesoTotal = 0.0;
		for (int i = 0; i < this.maletas.size(); i++) {
			pesoTotal += this.maletas.get(i).getPeso();
		}
		return pesoTotal;
	}
	
	/**
	 * Consulta el peso total en kilogramos del equipaje del viajero que viaja en bodega.
	 * 
	 * @return peso del equipaje de bodega en kilogramos
	 */
	public double getPesoEquipajeBodega() {
		double pesoBodega = 0.0;
		for (int i = 0; i < this.maletas.size(); i++) {
			if (this.maletas.get(i).vaABodega()) {
				pesoBodega += this.maletas.get(i).getPeso();
			}
		}
		return pesoBodega;
	}

	/**
	 * Consulta las maletas facturadas asociadas al viajero.
	 * 
	 * @return array con copias independientes de las maletas facturadas del viajero
	 */
	public Maleta[] getMaletas() {
		Maleta[] copia = new Maleta[this.maletas.size()];
		for (int i = 0; i < this.maletas.size(); i++) {
			copia[i] = this.maletas.get(i).clone();
		}
		return copia;
	}

	/**
	 * Devuelve la lista interna de maletas del viajero para operaciones del paquete.
	 * 
	 * @return lista interna de maletas facturadas
	 */
	ArrayList<Maleta> getMaletasInternas() {
		return this.maletas;
	}

	/**
	 * Autoriza el embarque utilizando la tarjeta previamente asignada al viajero.
	 * 
	 * @param credencialAutorizacion credencial de seguridad para autorizar el embarque
	 * @throws IllegalArgumentException cuando la credencial es null, vacía o incorrecta
	 * @throws IllegalStateException cuando el viajero no tiene tarjeta asignada o ya ha embarcado
	 */
	public void embarcar(String credencialAutorizacion) {
		if (credencialAutorizacion == null || credencialAutorizacion.trim().isEmpty()) {
			throw new IllegalArgumentException("La credencial de autorización no puede ser nula ni vacía.");
		}
		if (!tieneTarjetaEmbarque()) {
			throw new IllegalStateException("El viajero no dispone de tarjeta de embarque.");
		}
		if (isEmbarcado()) {
			throw new IllegalStateException("El viajero ya ha embarcado.");
		}
		this.tarjetaEmbarque.autorizaEmbarque(credencialAutorizacion);
	}

	/**
	 * Autoriza el embarque del viajero proporcionando la tarjeta de embarque y la credencial de autorización.
	 * 
	 * @param tarjeta tarjeta de embarque del viajero
	 * @param credencialAutorizacion credencial de seguridad para autorizar el embarque
	 * @throws IllegalArgumentException cuando tarjeta es null, o la credencial es null, vacía o incorrecta
	 * @throws IllegalStateException cuando el viajero o la tarjeta ya figuran como embarcados
	 */
	public void embarcar(TarjetaEmbarque tarjeta, String credencialAutorizacion) {
		if (tarjeta == null) {
			throw new IllegalArgumentException("Se necesita una tarjeta de embarque.");
		}
		if (credencialAutorizacion == null || credencialAutorizacion.trim().isEmpty()) {
			throw new IllegalArgumentException("La credencial de autorización no puede ser nula ni vacía.");
		}
		if (isEmbarcado() || tarjeta.isEmbarcado()) {
			throw new IllegalStateException("El viajero o la tarjeta ya figuran como embarcados.");
		}
		tarjeta.autorizaEmbarque(credencialAutorizacion);
		this.tarjetaEmbarque = clonarTarjetaEmbarque(tarjeta);
	}

	/**
	 * Crea y devuelve una copia profunda del viajero, sus maletas y su tarjeta de embarque.
	 * 
	 * @return copia profunda del viajero
	 */
	@Override
	public Viajero clone() {
		try {
			Viajero copia = (Viajero) super.clone();
			copia.maletas = clonarListaMaletas(this.maletas);
			copia.tarjetaEmbarque = clonarTarjetaEmbarque(this.tarjetaEmbarque);
			copia.vueloAsignado = null;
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
		Viajero otro = (Viajero) obj;
		return this.identificador.equals(otro.identificador);
	}

	@Override
	public String toString() {
		return "Viajero [id=" + this.identificador + ", nombre=" + this.nombre + " " + this.apellidos
				+ ", embarcado=" + isEmbarcado() + ", maletas=" + getNumMaletas() + "]";
	}
}
