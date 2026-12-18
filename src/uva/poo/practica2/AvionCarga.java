package uva.poo.practica2;

/**
 * Implementación de un avión de carga con alta capacidad de bodega, pista larga y sin necesidad de cinta de recogida.
 * 
 * @author pablmer
 * @author seraran
 */
public class AvionCarga extends Avion {
	/** Longitud mínima en metros de pista larga requerida por un avión de carga. */
	public static final double LONGITUD_PISTA_MINIMA_M = 3000.0;
	/** Número máximo de pasajeros admitido en un avión de carga. */
	public static final int CAPACIDAD_MAXIMA_PASAJEROS = 10;
	/** Capacidad mínima en kilogramos que debe soportar un avión de carga. */
	public static final double EQUIPAJE_MINIMO_KG = 5000.0;

	/**
	 * Inicialización de un avión de carga indicando su matrícula, modelo, plazas opcionales y capacidad de carga.
	 * 
	 * @param matricula matrícula única del avión
	 * @param modelo modelo del avión
	 * @param plazasPasajeros número reducido o nulo de plazas para pasajeros
	 * @param equipajeMaxKg peso máximo de carga admitido en kilogramos
	 * @param maxMaletas número máximo de bultos admitidos
	 * @param longitudPistaNecesaria longitud de pista necesaria en metros
	 * @throws IllegalArgumentException cuando algún argumento infringe los límites del avión de carga
	 */
	public AvionCarga(String matricula, String modelo, int plazasPasajeros,
			double equipajeMaxKg, int maxMaletas, double longitudPistaNecesaria) {
		super(matricula, modelo, 0, 0, plazasPasajeros,
				equipajeMaxKg, maxMaletas, longitudPistaNecesaria);
		if (plazasPasajeros > CAPACIDAD_MAXIMA_PASAJEROS) {
			throw new IllegalArgumentException(
					"Un avión de carga no puede superar " + CAPACIDAD_MAXIMA_PASAJEROS + " pasajeros.");
		}
		if (equipajeMaxKg < EQUIPAJE_MINIMO_KG) {
			throw new IllegalArgumentException(
					"Un avión de carga debe tener una capacidad mínima de " + EQUIPAJE_MINIMO_KG + " kg.");
		}
		if (longitudPistaNecesaria < LONGITUD_PISTA_MINIMA_M) {
			throw new IllegalArgumentException(
					"Un avión de carga requiere una pista larga de al menos " + LONGITUD_PISTA_MINIMA_M + " m.");
		}
	}

	/**
	 * Constructor copia que crea un avión de carga con el mismo estado que otro.
	 * 
	 * @param otro avión de carga a copiar
	 * @throws IllegalArgumentException cuando otro == null
	 */
	public AvionCarga(AvionCarga otro) {
		super(otro);
	}

	@Override
	protected void validarDistribucionPlazasEspecifica(
			int nuevasPrimera, int nuevasBusiness, int nuevasTurista) {
		if (nuevasPrimera != 0 || nuevasBusiness != 0) {
			throw new IllegalArgumentException(
					"Un avión de carga no dispone de plazas en primera clase ni business.");
		}
		if (nuevasTurista > CAPACIDAD_MAXIMA_PASAJEROS) {
			throw new IllegalArgumentException(
					"Un avión de carga no puede superar " + CAPACIDAD_MAXIMA_PASAJEROS + " pasajeros.");
		}
	}

	@Override
	public boolean puedeCubrirDistancia(double distanciaKm) {
		if (distanciaKm < 0) {
			throw new IllegalArgumentException("La distancia no puede ser negativa.");
		}
		return true;
	}

	@Override
	public boolean esDeCarga() {
		return true;
	}

	@Override
	public boolean necesitaCintaRecogida() {
		return false;
	}

	/**
	 * Crea y devuelve una copia independiente de este avión de carga.
	 * 
	 * @return copia profunda del avión de carga
	 */
	@Override
	public AvionCarga clone() {
		return (AvionCarga) super.clone();
	}

	@Override
	public String toString() {
		return "AvionCarga [matricula=" + getMatricula() + ", modelo=" + getModelo()
				+ ", plazasActuales=" + getPlazasTotales() + "/" + getCapacidadMaximaPasajeros()
				+ ", cargaMaxKg=" + getEquipajeMaxKg() + ", pistaNecesaria="
				+ getLongitudPistaNecesaria() + " m]";
	}
}
