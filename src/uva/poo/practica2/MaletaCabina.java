package uva.poo.practica2;

/**
 * Representa una maleta de cabina asociada a un viajero que no viaja en bodega ni se envía a cinta.
 * 
 * @author pablmer
 * @author seraran
 */
public class MaletaCabina extends Maleta {
	/** Peso máximo permitido en kilogramos para una maleta de cabina. */
	public static final double PESO_MAXIMO_KG = 10.0;

	/**
	 * Inicialización de una maleta de cabina indicando su identificador, peso y dimensiones.
	 * 
	 * @param identificador código identificativo único de la maleta
	 * @param peso peso de la maleta en kilogramos
	 * @param dimensiones dimensiones de la maleta
	 * @throws IllegalArgumentException cuando identificador o dimensiones son null o cadenas vacías
	 * @throws IllegalArgumentException cuando el peso es menor o igual que cero o supera PESO_MAXIMO_KG
	 */
	public MaletaCabina(String identificador, double peso, String dimensiones) {
		super(identificador, peso, dimensiones);
		if (peso > PESO_MAXIMO_KG) {
			throw new IllegalArgumentException(
					"Una maleta de cabina no puede superar los " + PESO_MAXIMO_KG + " kg.");
		}
	}

	/**
	 * Constructor copia que crea una nueva maleta de cabina con el mismo estado que otra.
	 * 
	 * @param otra maleta de cabina a copiar
	 * @throws IllegalArgumentException cuando otra == null
	 */
	public MaletaCabina(MaletaCabina otra) {
		super(otra);
	}

	@Override
	public boolean vaABodega() {
		return false;
	}

	@Override
	public boolean requiereCintaRecogida() {
		return false;
	}

	@Override
	public boolean esEquipajeEspecial() {
		return false;
	}

	/**
	 * Crea y devuelve una copia independiente de esta maleta de cabina.
	 * 
	 * @return copia profunda de la maleta de cabina
	 */
	@Override
	public MaletaCabina clone() {
		return (MaletaCabina) super.clone();
	}

	@Override
	public String toString() {
		return "MaletaCabina [id=" + getIdentificador() + ", peso=" + getPeso()
				+ " kg, dimensiones=" + getDimensiones() + ", facturada=" + isFacturada() + "]";
	}
}
