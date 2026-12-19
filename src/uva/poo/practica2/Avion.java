package uva.poo.practica2;

/**
 * Clase abstracta que representa un avión, su configuración de capacidad y sus requisitos operativos.
 * 
 * @author pablmer
 * @author seraran
 */
public abstract class Avion implements Identificable, Cloneable {
	private String matricula;
	private String modelo;
	private int plazasPrimera;
	private int plazasBusiness;
	private int plazasTurista;
	private int capacidadMaximaPasajeros;
	private int maxMaletas;
	private double equipajeMaxKg;
	private double longitudPistaNecesaria;

	/**
	 * Inicialización de un avión indicando sus datos identificativos, plazas por clase, capacidad de bodega
	 * y longitud mínima de pista necesaria.
	 * 
	 * @param matricula matrícula única del avión
	 * @param modelo modelo del avión
	 * @param plazasPrimera número de plazas en primera clase
	 * @param plazasBusiness número de plazas en clase business
	 * @param plazasTurista número de plazas en clase turista
	 * @param equipajeMaxKg peso máximo de equipaje admitido en kilogramos
	 * @param maxMaletas número máximo de maletas o bultos admitidos
	 * @param longitudPistaNecesaria longitud mínima de pista requerida en metros
	 * @throws IllegalArgumentException cuando matrícula o modelo son null o cadenas vacías
	 * @throws IllegalArgumentException cuando alguna clase tiene plazas negativas
	 * @throws IllegalArgumentException cuando equipajeMaxKg o longitudPistaNecesaria son menores
	 * o iguales que cero, o maxMaletas es negativo
	 */
	protected Avion(String matricula, String modelo, int plazasPrimera, int plazasBusiness,
			int plazasTurista, double equipajeMaxKg, int maxMaletas, double longitudPistaNecesaria) {
		if (matricula == null || matricula.trim().isEmpty()) {
			throw new IllegalArgumentException("La matrícula no puede ser nula ni vacía.");
		}
		if (modelo == null || modelo.trim().isEmpty()) {
			throw new IllegalArgumentException("El modelo no puede ser nulo ni vacío.");
		}
		if (plazasPrimera < 0 || plazasBusiness < 0 || plazasTurista < 0) {
			throw new IllegalArgumentException("El número de plazas por clase no puede ser negativo.");
		}
		if (equipajeMaxKg <= 0) {
			throw new IllegalArgumentException("La capacidad máxima de equipaje debe ser positiva.");
		}
		if (maxMaletas < 0) {
			throw new IllegalArgumentException("El número máximo de maletas no puede ser negativo.");
		}
		if (longitudPistaNecesaria <= 0) {
			throw new IllegalArgumentException("La longitud de pista necesaria debe ser mayor que cero.");
		}
		this.matricula = matricula.trim();
		this.modelo = modelo.trim();
		this.plazasPrimera = plazasPrimera;
		this.plazasBusiness = plazasBusiness;
		this.plazasTurista = plazasTurista;
		this.capacidadMaximaPasajeros = plazasPrimera + plazasBusiness + plazasTurista;
		this.equipajeMaxKg = equipajeMaxKg;
		this.maxMaletas = maxMaletas;
		this.longitudPistaNecesaria = longitudPistaNecesaria;
	}

	/**
	 * Constructor copia que crea un avión con el mismo estado que el avión indicado.
	 * 
	 * @param otro avión a copiar
	 * @throws IllegalArgumentException cuando otro == null
	 */
	protected Avion(Avion otro) {
		if (otro == null) {
			throw new IllegalArgumentException("El avión a copiar no puede ser null.");
		}
		this.matricula = otro.matricula;
		this.modelo = otro.modelo;
		this.plazasPrimera = otro.plazasPrimera;
		this.plazasBusiness = otro.plazasBusiness;
		this.plazasTurista = otro.plazasTurista;
		this.capacidadMaximaPasajeros = otro.capacidadMaximaPasajeros;
		this.equipajeMaxKg = otro.equipajeMaxKg;
		this.maxMaletas = otro.maxMaletas;
		this.longitudPistaNecesaria = otro.longitudPistaNecesaria;
	}

	@Override
	public String getIdentificador() {
		return this.matricula;
	}

	/**
	 * Consulta la matrícula del avión.
	 * 
	 * @return matrícula única del avión
	 */
	public String getMatricula() {
		return this.matricula;
	}

	/**
	 * Consulta el modelo del avión.
	 * 
	 * @return modelo del avión
	 */
	public String getModelo() {
		return this.modelo;
	}

	/**
	 * Consulta el número actual de plazas de primera clase.
	 * 
	 * @return plazas en primera clase
	 */
	public int getPlazasPrimera() {
		return this.plazasPrimera;
	}

	/**
	 * Consulta el número actual de plazas de clase business.
	 * 
	 * @return plazas en clase business
	 */
	public int getPlazasBusiness() {
		return this.plazasBusiness;
	}

	/**
	 * Consulta el número actual de plazas de clase turista.
	 * 
	 * @return plazas en clase turista
	 */
	public int getPlazasTurista() {
		return this.plazasTurista;
	}

	/**
	 * Consulta la suma actual de plazas configuradas entre las tres clases.
	 * 
	 * @return total actual de plazas disponibles
	 */
	public int getPlazasTotales() {
		return this.plazasPrimera + this.plazasBusiness + this.plazasTurista;
	}

	/**
	 * Consulta el número máximo de pasajeros que puede transportar el avión.
	 * 
	 * @return capacidad máxima de pasajeros del avión
	 */
	public int getCapacidadMaximaPasajeros() {
		return this.capacidadMaximaPasajeros;
	}

	/**
	 * Consulta la capacidad máxima de equipaje en kilogramos.
	 * 
	 * @return peso máximo de equipaje en kilogramos
	 */
	public double getEquipajeMaxKg() {
		return this.equipajeMaxKg;
	}

	/**
	 * Consulta el número máximo de maletas o bultos que admite el avión.
	 * 
	 * @return número máximo de maletas
	 */
	public int getMaxMaletas() {
		return this.maxMaletas;
	}

	/**
	 * Consulta la longitud mínima de pista necesaria para operar el avión en metros.
	 * 
	 * @return longitud de pista necesaria en metros
	 */
	public double getLongitudPistaNecesaria() {
		return this.longitudPistaNecesaria;
	}

	/**
	 * Modifica la distribución de plazas por clase sin superar la capacidad máxima del avión
	 * y respetando las restricciones de cada subtipo de avión.
	 * 
	 * @param nuevasPrimera nuevo número de plazas en primera clase
	 * @param nuevasBusiness nuevo número de plazas en clase business
	 * @param nuevasTurista nuevo número de plazas en clase turista
	 * @throws IllegalArgumentException cuando algún valor es negativo, supera getCapacidadMaximaPasajeros()
	 * o incumple las restricciones propias del tipo de avión
	 */
	public void redistribuirPlazas(int nuevasPrimera, int nuevasBusiness, int nuevasTurista) {
		if (nuevasPrimera < 0 || nuevasBusiness < 0 || nuevasTurista < 0) {
			throw new IllegalArgumentException("Las plazas por clase no pueden ser negativas.");
		}
		int nuevoTotal = nuevasPrimera + nuevasBusiness + nuevasTurista;
		if (nuevoTotal > this.capacidadMaximaPasajeros) {
			throw new IllegalArgumentException("La nueva distribución supera el máximo de plazas del avión.");
		}
		validarDistribucionPlazasEspecifica(nuevasPrimera, nuevasBusiness, nuevasTurista);
		this.plazasPrimera = nuevasPrimera;
		this.plazasBusiness = nuevasBusiness;
		this.plazasTurista = nuevasTurista;
	}

	/**
	 * Valida las restricciones de distribución de plazas específicas de cada subtipo de avión.
	 * Las subclases deben lanzar IllegalArgumentException si la configuración no es válida.
	 * 
	 * @param nuevasPrimera nuevo número de plazas en primera clase
	 * @param nuevasBusiness nuevo número de plazas en clase business
	 * @param nuevasTurista nuevo número de plazas en clase turista
	 * @throws IllegalArgumentException cuando la distribución infringe las reglas del subtipo de avión
	 */
	protected abstract void validarDistribucionPlazasEspecifica(
			int nuevasPrimera, int nuevasBusiness, int nuevasTurista);

	/**
	 * Comprueba si el avión tiene autonomía para cubrir una distancia dada en kilómetros.
	 * 
	 * @param distanciaKm distancia del trayecto en kilómetros
	 * @return true si el avión puede cubrir la distancia; false en caso contrario
	 * @throws IllegalArgumentException cuando distanciaKm es negativa
	 */
	public boolean puedeCubrirDistancia(double distanciaKm) {
		if (distanciaKm < 0) {
			throw new IllegalArgumentException("La distancia no puede ser negativa.");
		}
		return cumpleAlcance(distanciaKm);
	}

	/**
	 * Evalúa la regla de alcance de cada subtipo de avión para una distancia no negativa.
	 * 
	 * @param distanciaKm distancia no negativa en kilómetros
	 * @return true si el avión puede cubrir la distancia; false en caso contrario
	 */
	protected abstract boolean cumpleAlcance(double distanciaKm);

	/**
	 * Indica si se trata de un avión de carga.
	 * Las subclases deben devolver true únicamente para aviones diseñados para transporte de carga.
	 * 
	 * @return true si es un avión de carga; false en caso contrario
	 */
	public abstract boolean esDeCarga();

	/**
	 * Indica si los vuelos operados por este avión necesitan cinta de recogida de equipajes.
	 * Las subclases deben devolver false cuando el avión no utilice cintas de recogida.
	 * 
	 * @return true si necesita cinta de recogida; false en caso contrario
	 */
	public abstract boolean necesitaCintaRecogida();

	/**
	 * Crea y devuelve una copia independiente del avión.
	 * 
	 * @return copia profunda del avión
	 */
	@Override
	public Avion clone() {
		try {
			return (Avion) super.clone();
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
		Avion otro = (Avion) obj;
		return this.matricula.equals(otro.matricula);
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
