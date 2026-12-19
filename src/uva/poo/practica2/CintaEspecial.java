package uva.poo.practica2;

/**
 * Implementación de una cinta de recogida preparada para recibir equipajes especiales.
 * 
 * @author pablmer
 * @author seraran
 */
public class CintaEspecial extends CintaRecogida {

	/**
	 * Inicialización de una cinta especial indicando su identificador, peso máximo y límite de bultos.
	 * 
	 * @param identificador código identificativo de la cinta
	 * @param capacidadMaxima peso máximo soportado en kilogramos
	 * @param maxMaletas número máximo de maletas simultáneas
	 * @throws IllegalArgumentException cuando identificador es null o vacío,
	 * o las capacidades son menores o iguales que cero
	 */
	public CintaEspecial(String identificador, double capacidadMaxima, int maxMaletas) {
		super(identificador, capacidadMaxima, maxMaletas);
	}

	/**
	 * Constructor copia que crea una cinta especial con copia profunda de su contenido.
	 * 
	 * @param otra cinta especial a copiar
	 * @throws IllegalArgumentException cuando otra == null
	 */
	public CintaEspecial(CintaEspecial otra) {
		super(otra);
	}

	@Override
	public boolean requiereInfraestructuraEspecial() {
		return true;
	}

	@Override
	public boolean admiteMaleta(Maleta maleta) {
		if (maleta == null) {
			throw new IllegalArgumentException("La maleta no puede ser null.");
		}
		return maleta.requiereCintaRecogida() && maleta.requiereManipulacionEspecial();
	}

	/**
	 * Crea y devuelve una copia profunda de esta cinta especial.
	 * 
	 * @return copia profunda de la cinta especial
	 */
	@Override
	public CintaEspecial clone() {
		return (CintaEspecial) super.clone();
	}

	@Override
	public String toString() {
		return "CintaEspecial [id=" + getIdentificador() + ", operativa=" + isOperativa()
				+ ", maletas=" + getNumMaletas() + "/" + getMaxMaletas() + "]";
	}
}
