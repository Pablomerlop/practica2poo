package uva.poo.practica2;

/**
 * Implementación de un avión de largo recorrido apto para cualquier distancia y con pista larga.
 * 
 * @author pablmer
 * @author seraran
 */
public class AvionLargoRecorrido extends Avion {
	/** Longitud mínima en metros de pista larga requerida por un avión de largo recorrido. */
	public static final double LONGITUD_PISTA_MINIMA_M = 3000.0;

	/**
	 * Inicialización de un avión de largo recorrido indicando plazas por clase, capacidad de bodega y pista necesaria.
	 * 
	 * @param matricula matrícula única del avión
	 * @param modelo modelo del avión
	 * @param plazasPrimera número de plazas en primera clase
	 * @param plazasBusiness número de plazas en clase business
	 * @param plazasTurista número de plazas en clase turista
	 * @param equipajeMaxKg peso máximo de equipaje admitido en kilogramos
	 * @param maxMaletas número máximo de maletas o bultos admitidos
	 * @param longitudPistaNecesaria longitud de pista necesaria en metros
	 * @throws IllegalArgumentException cuando algún argumento es inválido, la suma de plazas es menor o igual que cero
	 * o longitudPistaNecesaria es menor que LONGITUD_PISTA_MINIMA_M
	 */
	public AvionLargoRecorrido(String matricula, String modelo, int plazasPrimera, int plazasBusiness,
			int plazasTurista, double equipajeMaxKg, int maxMaletas, double longitudPistaNecesaria) {
		super(matricula, modelo, plazasPrimera, plazasBusiness, plazasTurista,
				equipajeMaxKg, maxMaletas, longitudPistaNecesaria);
		if (plazasPrimera + plazasBusiness + plazasTurista <= 0) {
			throw new IllegalArgumentException("Un avión de largo recorrido debe tener al menos una plaza.");
		}
		if (longitudPistaNecesaria < LONGITUD_PISTA_MINIMA_M) {
			throw new IllegalArgumentException(
					"Un avión de largo recorrido requiere una pista larga de al menos "
							+ LONGITUD_PISTA_MINIMA_M + " m.");
		}
	}

	/**
	 * Constructor copia que crea un avión de largo recorrido con el mismo estado que otro.
	 * 
	 * @param otro avión de largo recorrido a copiar
	 * @throws IllegalArgumentException cuando otro == null
	 */
	public AvionLargoRecorrido(AvionLargoRecorrido otro) {
		super(otro);
	}

	@Override
	protected void validarDistribucionPlazasEspecifica(
			int nuevasPrimera, int nuevasBusiness, int nuevasTurista) {
		if (nuevasPrimera + nuevasBusiness + nuevasTurista <= 0) {
			throw new IllegalArgumentException(
					"Un avión de largo recorrido debe mantener al menos una plaza operativa.");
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
	protected boolean cumpleAlcance(double distanciaKm) {
		return true;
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
	 * Crea y devuelve una copia independiente de este avión de largo recorrido.
	 * 
	 * @return copia profunda del avión de largo recorrido
	 */
	@Override
	public AvionLargoRecorrido clone() {
		return (AvionLargoRecorrido) super.clone();
	}

	@Override
	public String toString() {
		return "AvionLargoRecorrido [matricula=" + getMatricula() + ", modelo=" + getModelo()
				+ ", plazasActuales=" + getPlazasTotales() + "/" + getCapacidadMaximaPasajeros()
				+ ", pistaNecesaria=" + getLongitudPistaNecesaria() + " m]";
	}
}
