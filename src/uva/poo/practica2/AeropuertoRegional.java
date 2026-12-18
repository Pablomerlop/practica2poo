package uva.poo.practica2;

import es.uva.inf.poo.maps.GPSCoordinate;
import java.time.LocalTime;

/**
 * Implementación de un aeropuerto regional con pistas cortas, máximo de tres cintas convencionales
 * y sin admisión de aviones de carga.
 * 
 * @author pablmer
 * @author seraran
 */
public class AeropuertoRegional extends Aeropuerto {
	/** Longitud máxima exclusiva en metros de las pistas de un aeropuerto regional. */
	public static final double LONGITUD_MAXIMA_PISTA_CORTA = 3000.0;
	/** Número máximo de cintas convencionales permitido en un aeropuerto regional. */
	public static final int MAX_CINTAS_REGIONAL = 3;
	/** Hora de inicio del horario diurno de tasa fija estándar. */
	public static final int HORA_INICIO_DIURNO = 7;
	/** Hora de fin del horario diurno de tasa fija estándar. */
	public static final int HORA_FIN_DIURNO = 20;
	/** Factor multiplicador aplicado a la tasa fija fuera del horario diurno. */
	public static final double MULTIPLICADOR_FUERA_HORARIO = 8.0;

	private double tasaFija;

	/**
	 * Inicialización de un aeropuerto regional con sus datos de registro, pistas cortas y tasa fija.
	 * 
	 * @param nombre nombre oficial del aeropuerto
	 * @param codigoIATA código IATA de tres letras del aeropuerto
	 * @param direccion dirección postal del aeropuerto
	 * @param coordenadas posición GPS del aeropuerto
	 * @param pais país donde se ubica el aeropuerto
	 * @param longitudesPistas array con las longitudes en metros de las pistas cortas
	 * @param maxVuelos número máximo de vuelos gestionables
	 * @param maxCintas número máximo de cintas de recogida instalables
	 * @param tasaFija importe fijo de la tasa de aterrizaje en horario diurno
	 * @throws IllegalArgumentException cuando algún argumento es inválido, alguna pista iguala o supera
	 * LONGITUD_MAXIMA_PISTA_CORTA, maxCintas supera MAX_CINTAS_REGIONAL o tasaFija es menor o igual que cero
	 */
	public AeropuertoRegional(String nombre, String codigoIATA, String direccion,
			GPSCoordinate coordenadas, String pais, double[] longitudesPistas,
			int maxVuelos, int maxCintas, double tasaFija) {
		super(nombre, codigoIATA, direccion, coordenadas, pais, longitudesPistas, maxVuelos, maxCintas);
		for (int i = 0; i < longitudesPistas.length; i++) {
			if (longitudesPistas[i] >= LONGITUD_MAXIMA_PISTA_CORTA) {
				throw new IllegalArgumentException(
						"Las pistas de un aeropuerto regional deben ser menores de "
								+ LONGITUD_MAXIMA_PISTA_CORTA + " metros.");
			}
		}
		if (maxCintas > MAX_CINTAS_REGIONAL) {
			throw new IllegalArgumentException(
					"Un aeropuerto regional admite como máximo " + MAX_CINTAS_REGIONAL + " cintas.");
		}
		if (tasaFija <= 0) {
			throw new IllegalArgumentException("La tasa fija de aterrizaje debe ser mayor que cero.");
		}
		this.tasaFija = tasaFija;
	}

	/**
	 * Constructor copia que crea un aeropuerto regional con copia profunda de su estado.
	 * 
	 * @param otro aeropuerto regional a copiar
	 * @throws IllegalArgumentException cuando otro == null
	 */
	public AeropuertoRegional(AeropuertoRegional otro) {
		super(otro);
		this.tasaFija = otro.tasaFija;
	}

	/**
	 * Consulta el importe fijo de la tasa de aterrizaje en horario diurno.
	 * 
	 * @return tasa fija de aterrizaje
	 */
	public double getTasaFija() {
		return this.tasaFija;
	}

	@Override
	public boolean tieneControlFronteras() {
		return false;
	}

	@Override
	public boolean admiteAvion(Avion avion) {
		if (avion == null) {
			throw new IllegalArgumentException("El avión no puede ser null.");
		}
		return !avion.esDeCarga() && avion.getLongitudPistaNecesaria() <= getLongitudPistaMaxima();
	}

	@Override
	protected void validarAdmisionAvion(Avion avion) {
		if (avion == null) {
			throw new IllegalArgumentException("El avión no puede ser null.");
		}
		if (avion.esDeCarga()) {
			throw new IllegalArgumentException("El aeropuerto regional no admite aviones de carga.");
		}
		if (avion.getLongitudPistaNecesaria() > getLongitudPistaMaxima()) {
			throw new IllegalArgumentException(
					"La longitud de pista necesaria del avión supera la pista máxima del aeropuerto regional.");
		}
	}

	@Override
	public boolean admiteCinta(CintaRecogida cinta) {
		if (cinta == null) {
			throw new IllegalArgumentException("La cinta no puede ser null.");
		}
		return !cinta.esEspecial();
	}

	@Override
	public double calcularTasaAterrizaje(Vuelo vuelo) {
		if (vuelo == null) {
			throw new IllegalArgumentException("El vuelo no puede ser null.");
		}
		LocalTime horaLlegada = vuelo.getFechaHoraLlegada().toLocalTime();
		LocalTime inicioDiurno = LocalTime.of(HORA_INICIO_DIURNO, 0);
		LocalTime finDiurno = LocalTime.of(HORA_FIN_DIURNO, 0);
		if (!horaLlegada.isBefore(inicioDiurno) && !horaLlegada.isAfter(finDiurno)) {
			return this.tasaFija;
		}
		return this.tasaFija * MULTIPLICADOR_FUERA_HORARIO;
	}

	/**
	 * Crea y devuelve una copia profunda de este aeropuerto regional.
	 * 
	 * @return copia profunda del aeropuerto regional
	 */
	@Override
	public AeropuertoRegional clone() {
		return (AeropuertoRegional) super.clone();
	}

	@Override
	public String toString() {
		return "AeropuertoRegional [nombre=" + getNombre() + ", codigoIATA=" + getCodigoIATA()
				+ ", pais=" + getPais() + ", pistas=" + getNumPistas()
				+ ", tasaFija=" + this.tasaFija + "]";
	}
}
