package uva.poo.practica2;

/**
 * Implementación de una cinta de recogida convencional destinada al equipaje estándar de bodega.
 * 
 * @author pablmer
 * @author seraran
 */
public class CintaConvencional extends CintaRecogida {

	/**
	 * Inicialización de una cinta convencional indicando su identificador, peso máximo y límite de bultos.
	 * 
	 * @param identificador código identificativo de la cinta
	 * @param capacidadMaxima peso máximo soportado en kilogramos
	 * @param maxMaletas número máximo de maletas simultáneas
	 * @throws IllegalArgumentException cuando identificador es null o vacío,
	 * o las capacidades son menores o iguales que cero
	 */
	public CintaConvencional(String identificador, double capacidadMaxima, int maxMaletas) {
		super(identificador, capacidadMaxima, maxMaletas);
	}

	/**
	 * Constructor copia que crea una cinta convencional con copia profunda de su contenido.
	 * 
	 * @param otra cinta convencional a copiar
	 * @throws IllegalArgumentException cuando otra == null
	 */
	public CintaConvencional(CintaConvencional otra) {
		super(otra);
	}

	@Override
	public boolean requiereInfraestructuraEspecial() {
		return false;
	}

	@Override
	public boolean admiteMaleta(Maleta maleta) {
		if (maleta == null) {
			throw new IllegalArgumentException("La maleta no puede ser null.");
		}
		return maleta.requiereCintaRecogida() && !maleta.requiereManipulacionEspecial();
	}

	/**
	 * Crea y devuelve una copia profunda de esta cinta convencional.
	 * 
	 * @return copia profunda de la cinta convencional
	 */
	@Override
	public CintaConvencional clone() {
		return (CintaConvencional) super.clone();
	}

	@Override
	public String toString() {
		return "CintaConvencional [id=" + getIdentificador() + ", operativa=" + isOperativa()
				+ ", maletas=" + getNumMaletas() + "/" + getMaxMaletas() + "]";
	}
}
