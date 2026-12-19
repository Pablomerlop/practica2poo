package uva.poo.practica2;

/**
 * Implementación de un avión regional para vuelos cortos sin primera clase y con pista corta.
 * 
 * @author pablmer
 * @author seraran
 */
public class AvionRegional extends Avion {
	private static final String PREFIJO_ERROR_LIMITE = "Un avión regional no puede superar ";
	/** Distancia máxima exclusiva en kilómetros que puede cubrir un avión regional. */
	public static final double DISTANCIA_MAXIMA_KM = 800.0;
	/** Longitud máxima exclusiva en metros de pista corta para un avión regional. */
	public static final double LONGITUD_PISTA_MAXIMA_M = 3000.0;
	/** Capacidad máxima de pasajeros admitida en un avión regional. */
	public static final int CAPACIDAD_MAXIMA_PASAJEROS = 100;
	/** Capacidad máxima de equipaje en kilogramos admitida en un avión regional. */
	public static final double EQUIPAJE_MAXIMO_KG = 3000.0;
	/** Número máximo de maletas permitido en un avión regional. */
	public static final int MAX_MALETAS_PERMITIDAS = 150;

	/**
	 * Inicialización de un avión regional indicando su configuración sin primera clase.
	 * 
	 * @param matricula matrícula única del avión
	 * @param modelo modelo del avión
	 * @param plazasBusiness número de plazas en clase business
	 * @param plazasTurista número de plazas en clase turista
	 * @param equipajeMaxKg peso máximo de equipaje admitido en kilogramos
	 * @param maxMaletas número máximo de maletas o bultos admitidos
	 * @param longitudPistaNecesaria longitud de pista necesaria en metros
	 * @throws IllegalArgumentException cuando algún argumento infringe los límites del avión regional
	 */
	public AvionRegional(String matricula, String modelo, int plazasBusiness, int plazasTurista,
			double equipajeMaxKg, int maxMaletas, double longitudPistaNecesaria) {
		super(matricula, modelo, 0, plazasBusiness, plazasTurista,
				equipajeMaxKg, maxMaletas, longitudPistaNecesaria);
		int totalPlazas = plazasBusiness + plazasTurista;
		if (totalPlazas <= 0) {
			throw new IllegalArgumentException("Un avión regional debe tener al menos una plaza.");
		}
		if (totalPlazas > CAPACIDAD_MAXIMA_PASAJEROS) {
			throw new IllegalArgumentException(
					PREFIJO_ERROR_LIMITE + CAPACIDAD_MAXIMA_PASAJEROS + " pasajeros.");
		}
		if (equipajeMaxKg > EQUIPAJE_MAXIMO_KG) {
			throw new IllegalArgumentException(
					PREFIJO_ERROR_LIMITE + EQUIPAJE_MAXIMO_KG + " kg de equipaje.");
		}
		if (maxMaletas > MAX_MALETAS_PERMITIDAS) {
			throw new IllegalArgumentException(
					PREFIJO_ERROR_LIMITE + MAX_MALETAS_PERMITIDAS + " maletas.");
		}
		if (longitudPistaNecesaria >= LONGITUD_PISTA_MAXIMA_M) {
			throw new IllegalArgumentException(
					"Un avión regional debe requerir una pista corta menor de " + LONGITUD_PISTA_MAXIMA_M + " m.");
		}
	}

	/**
	 * Constructor copia que crea un avión regional con el mismo estado que otro.
	 * 
	 * @param otro avión regional a copiar
	 * @throws IllegalArgumentException cuando otro == null
	 */
	public AvionRegional(AvionRegional otro) {
		super(otro);
	}

	@Override
	protected void validarDistribucionPlazasEspecifica(
			int nuevasPrimera, int nuevasBusiness, int nuevasTurista) {
		if (nuevasPrimera != 0) {
			throw new IllegalArgumentException("Un avión regional no dispone de primera clase.");
		}
		if (nuevasBusiness + nuevasTurista <= 0) {
			throw new IllegalArgumentException("Un avión regional debe mantener al menos una plaza operativa.");
		}
	}

	@Override
	public boolean puedeCubrirDistancia(double distanciaKm) {
		if (distanciaKm < 0) {
			throw new IllegalArgumentException("La distancia no puede ser negativa.");
		}
		return distanciaKm < DISTANCIA_MAXIMA_KM;
	}
	
	@Override
	protected boolean cumpleAlcance(double distanciaKm) {
		return distanciaKm < DISTANCIA_MAXIMA_KM;
	}

	@Override
	public boolean esDeCarga() {
		return false;
	}

	@Override
	public boolean necesitaCintaRecogida() {
		return true;
	}

	/**
	 * Crea y devuelve una copia independiente de este avión regional.
	 * 
	 * @return copia profunda del avión regional
	 */
	@Override
	public AvionRegional clone() {
		return (AvionRegional) super.clone();
	}

	@Override
	public String toString() {
		return "AvionRegional [matricula=" + getMatricula() + ", modelo=" + getModelo()
				+ ", plazasActuales=" + getPlazasTotales() + "/" + getCapacidadMaximaPasajeros()
				+ ", pistaNecesaria=" + getLongitudPistaNecesaria() + " m]";
	}
}
