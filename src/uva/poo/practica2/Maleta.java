package uva.poo.practica2;

import java.time.LocalDateTime;

/**
 * Clase abstracta que representa una maleta o bulto de equipaje asociado a un viajero.
 * 
 * @author pablmer
 * @author seraran
 */
public abstract class Maleta implements Identificable, Cloneable {
	private String identificador;
	private double peso;
	private String dimensiones;
	private LocalDateTime fechaHoraRecogida;
	private boolean facturada;

	/**
	 * Inicialización de una nueva maleta indicando su identificador único, peso y dimensiones.
	 * 
	 * @param identificador código identificativo único de la maleta
	 * @param peso peso de la maleta en kilogramos
	 * @param dimensiones dimensiones de la maleta
	 * @throws IllegalArgumentException cuando identificador o dimensiones son null o cadenas vacías
	 * @throws IllegalArgumentException cuando el peso es menor o igual que cero
	 */
	protected Maleta(String identificador, double peso, String dimensiones) {
		if (identificador == null || identificador.trim().isEmpty()) {
			throw new IllegalArgumentException("El identificador de la maleta no puede ser nulo ni vacío.");
		}
		if (peso <= 0) {
			throw new IllegalArgumentException("El peso debe ser mayor que cero.");
		}
		if (dimensiones == null || dimensiones.trim().isEmpty()) {
			throw new IllegalArgumentException("Las dimensiones no pueden ser nulas ni vacías.");
		}
		this.identificador = identificador.trim();
		this.peso = peso;
		this.dimensiones = dimensiones.trim();
		this.fechaHoraRecogida = null;
		this.facturada = false;
	}

	/**
	 * Constructor copia que inicializa una maleta con el mismo estado que la maleta indicada.
	 * 
	 * @param otra maleta original a copiar
	 * @throws IllegalArgumentException cuando otra == null
	 */
	protected Maleta(Maleta otra) {
		if (otra == null) {
			throw new IllegalArgumentException("La maleta a copiar no puede ser null.");
		}
		this.identificador = otra.identificador;
		this.peso = otra.peso;
		this.dimensiones = otra.dimensiones;
		this.fechaHoraRecogida = otra.fechaHoraRecogida;
		this.facturada = otra.facturada;
	}

	@Override
	public String getIdentificador() {
		return this.identificador;
	}

	/**
	 * Consulta el peso de la maleta en kilogramos.
	 * 
	 * @return peso de la maleta
	 */
	public double getPeso() {
		return this.peso;
	}

	/**
	 * Consulta las dimensiones de la maleta.
	 * 
	 * @return cadena con las dimensiones
	 */
	public String getDimensiones() {
		return this.dimensiones;
	}

	/**
	 * Comprueba si la maleta ya ha sido facturada.
	 * 
	 * @return true si ha sido facturada; false en caso contrario
	 */
	public boolean isFacturada() {
		return this.facturada;
	}
	
	/**
	 * Marca la maleta como facturada por un viajero.
	 */
	void marcarFacturada() {
		this.facturada = true;
	}

	/**
	 * Comprueba si la maleta ya ha sido recogida.
	 * 
	 * @return true si ha sido recogida; false en caso contrario
	 */
	public boolean isRecogida() {
		return this.fechaHoraRecogida != null;
	}

	/**
	 * Consulta la fecha y hora en la que se recogió la maleta.
	 * 
	 * @return fecha y hora de recogida
	 * @throws IllegalStateException cuando la maleta todavía no ha sido recogida
	 */
	public LocalDateTime getFechaHoraRecogida() {
		if (!isRecogida()) {
			throw new IllegalStateException("La maleta todavía no ha sido recogida.");
		}
		return this.fechaHoraRecogida;
	}

	/**
	 * Registra la fecha y hora de recogida de la maleta.
	 * 
	 * @param fechaHora fecha y hora de la recogida
	 * @throws IllegalArgumentException cuando fechaHora == null
	 * @throws IllegalStateException cuando la maleta ya figura como recogida
	 */
	public void registrarRecogida(LocalDateTime fechaHora) {
		if (fechaHora == null) {
			throw new IllegalArgumentException("La fecha y hora de recogida no puede ser null.");
		}
		if (this.fechaHoraRecogida != null) {
			throw new IllegalStateException("La maleta ya ha sido recogida.");
		}
		this.fechaHoraRecogida = fechaHora;
	}

	/**
	 * Indica si este tipo de maleta se transporta en la bodega del avión.
	 * Las subclases deben devolver true cuando el bulto consume espacio de bodega
	 * y false cuando viaja con el pasajero en cabina.
	 * 
	 * @return true si va a bodega; false en caso contrario
	 */
	public abstract boolean vaABodega();

	/**
	 * Indica si este tipo de maleta debe enviarse a una cinta de recogida tras el aterrizaje.
	 * Por defecto coincide con vaABodega, aunque una subclase puede redefinirlo.
	 * 
	 * @return true si requiere cinta de recogida; false en caso contrario
	 */
	public boolean requiereCintaRecogida() {
		return vaABodega();
	}

	/**
	 * Indica si este bulto requiere condiciones y manipulación especial en una cinta adaptada.
	 * 
	 * @return true si requiere manipulación especial; false en caso contrario
	 */
	public abstract boolean requiereManipulacionEspecial();

	/**
	 * Crea y devuelve una copia independiente de la maleta.
	 * 
	 * @return copia profunda de la maleta
	 */
	@Override
	public Maleta clone() {
		try {
			return (Maleta) super.clone();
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
		Maleta otra = (Maleta) obj;
		return this.identificador.equals(otra.identificador);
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
