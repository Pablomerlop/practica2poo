package uva.poo.practica2;

/**
 * Representa una maleta estándar facturada en bodega que cumple las condiciones habituales de peso.
 * 
 * @author pablmer
 * @author seraran
 */
public class MaletaEstandar extends Maleta {
	/** Peso máximo permitido en kilogramos para una maleta estándar. */
	public static final double PESO_MAXIMO_KG = 32.0;

	/**
	 * Inicialización de una maleta estándar indicando su identificador, peso y dimensiones.
	 * 
	 * @param identificador código identificativo único de la maleta
	 * @param peso peso de la maleta en kilogramos
	 * @param dimensiones dimensiones de la maleta
	 * @throws IllegalArgumentException cuando identificador o dimensiones son null o cadenas vacías
	 * @throws IllegalArgumentException cuando el peso es menor o igual que cero o supera PESO_MAXIMO_KG
	 */
	public MaletaEstandar(String identificador, double peso, String dimensiones) {
		super(identificador, peso, dimensiones);
		if (peso > PESO_MAXIMO_KG) {
			throw new IllegalArgumentException(
					"Una maleta estándar no puede superar los " + PESO_MAXIMO_KG + " kg.");
		}
	}

	/**
	 * Constructor copia que crea una nueva maleta estándar con el mismo estado que otra.
	 * 
	 * @param otra maleta estándar a copiar
	 * @throws IllegalArgumentException cuando otra == null
	 */
	public MaletaEstandar(MaletaEstandar otra) {
		super(otra);
	}

	@Override
	public boolean vaABodega() {
		return true;
	}

	@Override
	public boolean requiereCintaRecogida() {
		return true;
	}

	@Override
	public boolean esEquipajeEspecial() {
		return false;
	}

	/**
	 * Crea y devuelve una copia independiente de esta maleta estándar.
	 * 
	 * @return copia profunda de la maleta estándar
	 */
	@Override
	public MaletaEstandar clone() {
		return (MaletaEstandar) super.clone();
	}

	@Override
	public String toString() {
		return "MaletaEstandar [id=" + getIdentificador() + ", peso=" + getPeso()
				+ " kg, dimensiones=" + getDimensiones() + ", facturada=" + isFacturada()
				+ ", recogida=" + isRecogida() + "]";
	}
}
