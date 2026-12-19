package uva.poo.practica2;

import es.uva.inf.poo.maps.GPSCoordinate;

/**
 * Implementación de un aeropuerto internacional con varias pistas largas, control de fronteras
 * y admisión de todo tipo de aviones y cintas de recogida.
 * 
 * @author pablmer
 * @author seraran
 */
public class AeropuertoInternacional extends Aeropuerto {
	/** Número mínimo de pistas que debe tener un aeropuerto internacional. */
	public static final int MIN_PISTAS = 2;
	/** Longitud mínima exclusiva en metros de cada pista de un aeropuerto internacional. */
	public static final double LONGITUD_MINIMA_PISTA_LARGA = 3500.0;

	private double tasaFija;
	private double importePorKg;

	/**
	 * Inicialización de un aeropuerto internacional con sus datos de registro, pistas largas y tarifas.
	 * 
	 * @param nombre nombre oficial del aeropuerto
	 * @param codigoIATA código IATA de tres letras del aeropuerto
	 * @param direccion dirección postal del aeropuerto
	 * @param coordenadas posición GPS del aeropuerto
	 * @param pais país donde se ubica el aeropuerto
	 * @param longitudesPistas array con las longitudes en metros de las pistas largas
	 * @param maxVuelos número máximo de vuelos gestionables
	 * @param maxCintas número máximo de cintas de recogida instalables
	 * @param tasaFija importe fijo de la tasa de aterrizaje
	 * @param importePorKg importe adicional por cada kilogramo de equipaje del vuelo
	 * @throws IllegalArgumentException cuando algún argumento es inválido, hay menos de MIN_PISTAS pistas,
	 * alguna pista no supera LONGITUD_MINIMA_PISTA_LARGA o las tarifas son menores o iguales que cero
	 */
	public AeropuertoInternacional(String nombre, String codigoIATA, String direccion,
			GPSCoordinate coordenadas, String pais, double[] longitudesPistas,
			int maxVuelos, int maxCintas, double tasaFija, double importePorKg) {
		super(nombre, codigoIATA, direccion, coordenadas, pais, longitudesPistas, maxVuelos, maxCintas);
		if (longitudesPistas.length < MIN_PISTAS) {
			throw new IllegalArgumentException(
					"Un aeropuerto internacional debe disponer de al menos " + MIN_PISTAS + " pistas.");
		}
		for (int i = 0; i < longitudesPistas.length; i++) {
			if (longitudesPistas[i] <= LONGITUD_MINIMA_PISTA_LARGA) {
				throw new IllegalArgumentException(
						"Las pistas de un aeropuerto internacional deben superar los "
								+ LONGITUD_MINIMA_PISTA_LARGA + " metros.");
			}
		}
		if (tasaFija <= 0) {
			throw new IllegalArgumentException("La tasa fija de aterrizaje debe ser mayor que cero.");
		}
		if (importePorKg <= 0) {
			throw new IllegalArgumentException("El importe por kilogramo debe ser mayor que cero.");
		}
		this.tasaFija = tasaFija;
		this.importePorKg = importePorKg;
	}

	/**
	 * Constructor copia que crea un aeropuerto internacional con copia profunda de su estado.
	 * 
	 * @param otro aeropuerto internacional a copiar
	 * @throws IllegalArgumentException cuando otro == null
	 */
	public AeropuertoInternacional(AeropuertoInternacional otro) {
		super(otro);
		this.tasaFija = otro.tasaFija;
		this.importePorKg = otro.importePorKg;
	}

	/**
	 * Consulta el importe fijo de la tasa de aterrizaje del aeropuerto.
	 * 
	 * @return tasa fija de aterrizaje
	 */
	public double getTasaFija() {
		return this.tasaFija;
	}

	/**
	 * Consulta el importe adicional por kilogramo de equipaje aplicado en el aterrizaje.
	 * 
	 * @return importe por kilogramo de equipaje
	 */
	public double getImportePorKg() {
		return this.importePorKg;
	}

	@Override
	public boolean tieneControlFronteras() {
		return true;
	}

	/**
	 * Evalúa la admisión del avión en función de la pista más larga disponible.
	 * Admite aviones de pasajeros y de carga siempre que su pista necesaria no supere
	 * la longitud máxima de pista del aeropuerto.
	 * 
	 * @param avion avión a evaluar (no nulo)
	 * @return mensaje con el motivo de rechazo, o null si el avión es admitido
	 */
	@Override
	protected String obtenerMotivoRechazoAvion(Avion avion) {
		if (avion.getLongitudPistaNecesaria() > getLongitudPistaMaxima()) {
			return "El aeropuerto internacional no dispone de pista suficiente para el avión asignado.";
		}
		return null;
	}

	@Override
	public boolean admiteCinta(CintaRecogida cinta) {
		if (cinta == null) {
			throw new IllegalArgumentException("La cinta no puede ser null.");
		}
		return true;
	}

	/**
	 * Calcula la tasa de aterrizaje sumando la tasa fija y el importe por cada kilogramo
	 * de equipaje total transportado por el vuelo (bodega y cabina).
	 * 
	 * @param vuelo vuelo para el que se calcula la tasa
	 * @return importe total de la tasa de aterrizaje
	 * @throws IllegalArgumentException cuando vuelo == null
	 */
	@Override
	public double calcularTasaAterrizaje(Vuelo vuelo) {
		if (vuelo == null) {
			throw new IllegalArgumentException("El vuelo no puede ser null.");
		}
		return this.tasaFija + this.importePorKg * vuelo.getPesoTotalEquipaje();
	}

	/**
	 * Crea y devuelve una copia profunda de este aeropuerto internacional.
	 * 
	 * @return copia profunda del aeropuerto internacional
	 */
	@Override
	public AeropuertoInternacional clone() {
		return (AeropuertoInternacional) super.clone();
	}

	@Override
	public String toString() {
		return "AeropuertoInternacional [nombre=" + getNombre() + ", codigoIATA=" + getCodigoIATA()
				+ ", pais=" + getPais() + ", pistas=" + getNumPistas()
				+ ", tasaFija=" + this.tasaFija + ", importePorKg=" + this.importePorKg + "]";
	}
}
