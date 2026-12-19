package uva.poo.practica2;

import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Clase abstracta que representa una cinta de recogida de equipajes.
 * 
 * @author pablmer
 * @author seraran
 */
public abstract class CintaRecogida implements Identificable, Cloneable {
	private static final double EPSILON = 1e-9;

	private String identificador;
	private double capacidadMaxima;
	private int maxMaletas;
	private ArrayList<Maleta> maletas;
	private boolean operativa;

	/**
	 * Inicialización de una cinta de recogida indicando su identificador, peso máximo y límite de bultos.
	 * 
	 * @param identificador código identificativo de la cinta
	 * @param capacidadMaxima peso máximo soportado en kilogramos
	 * @param maxMaletas número máximo de maletas simultáneas
	 * @throws IllegalArgumentException cuando identificador es null o vacío
	 * @throws IllegalArgumentException cuando capacidadMaxima <= 0 o maxMaletas <= 0
	 */
	protected CintaRecogida(String identificador, double capacidadMaxima, int maxMaletas) {
		if (identificador == null || identificador.trim().isEmpty()) {
			throw new IllegalArgumentException("El identificador de la cinta no puede ser nulo ni vacío.");
		}
		if (capacidadMaxima <= 0) {
			throw new IllegalArgumentException("La capacidad máxima debe ser mayor que cero.");
		}
		if (maxMaletas <= 0) {
			throw new IllegalArgumentException("El número máximo de maletas debe ser mayor que cero.");
		}
		this.identificador = identificador.trim();
		this.capacidadMaxima = capacidadMaxima;
		this.maxMaletas = maxMaletas;
		this.maletas = new ArrayList<>();
		this.operativa = false;
	}

	/**
	 * Constructor copia que crea una cinta de recogida con copia profunda de las maletas depositadas.
	 * 
	 * @param otra cinta de recogida a copiar
	 * @throws IllegalArgumentException cuando otra == null
	 */
	protected CintaRecogida(CintaRecogida otra) {
		if (otra == null) {
			throw new IllegalArgumentException("La cinta a copiar no puede ser null.");
		}
		this.identificador = otra.identificador;
		this.capacidadMaxima = otra.capacidadMaxima;
		this.maxMaletas = otra.maxMaletas;
		this.maletas = clonarListaMaletas(otra.maletas);
		this.operativa = otra.operativa;
	}

	private ArrayList<Maleta> clonarListaMaletas(ArrayList<Maleta> originales) {
		ArrayList<Maleta> copia = new ArrayList<>();
		for (int i = 0; i < originales.size(); i++) {
			copia.add(originales.get(i).clone());
		}
		return copia;
	}

	@Override
	public String getIdentificador() {
		return this.identificador;
	}

	/**
	 * Consulta la capacidad máxima de peso de la cinta en kilogramos.
	 * 
	 * @return capacidad máxima en kilogramos
	 */
	public double getCapacidadMaxima() {
		return this.capacidadMaxima;
	}

	/**
	 * Consulta el peso acumulado actual de las maletas depositadas en la cinta.
	 * 
	 * @return peso acumulado en kilogramos
	 */
	public double getPesoAcumulado() {
		double sumaPesos = 0.0;
		for (int i = 0; i < this.maletas.size(); i++) {
			sumaPesos += this.maletas.get(i).getPeso();
		}
		return sumaPesos;
	}

	/**
	 * Consulta la capacidad de peso libre disponible en la cinta en kilogramos.
	 * 
	 * @return capacidad libre en kilogramos
	 */
	public double getCapacidadLibre() {
		double libre = this.capacidadMaxima - getPesoAcumulado();
		if (libre < 0.0) {
	        return 0.0;
	    }
	    return libre;
	}

	/**
	 * Consulta el número máximo de maletas que admite la cinta.
	 * 
	 * @return número máximo de maletas
	 */
	public int getMaxMaletas() {
		return this.maxMaletas;
	}

	/**
	 * Consulta el número de maletas depositadas actualmente en la cinta.
	 * 
	 * @return cantidad de maletas en la cinta
	 */
	public int getNumMaletas() {
		return this.maletas.size();
	}

	/**
	 * Consulta cuántos bultos más caben actualmente en la cinta.
	 * 
	 * @return número de huecos disponibles
	 */
	public int getHuecosLibres() {
		return this.maxMaletas - this.maletas.size();
	}

	/**
	 * Comprueba si la cinta de recogida se encuentra operativa.
	 * 
	 * @return true si está operativa; false en caso contrario
	 */
	public boolean isOperativa() {
		return this.operativa;
	}

	/**
	 * Cambia el estado operativo de la cinta de recogida.
	 * 
	 * @param operativa true para activar la cinta; false para desactivarla
	 */
	public void setOperativa(boolean operativa) {
		this.operativa = operativa;
	}

	/**
	 * Indica si la cinta está preparada para equipajes especiales.
	 * Las subclases deben indicar si la cinta es de tipo especial o convencional.
	 * 
	 * @return true si es una cinta especial; false en caso contrario
	 */
	public abstract boolean esEspecial();

	/**
	 * Comprueba si esta cinta admite una maleta según el tipo de equipaje.
	 * Las subclases deben validar que el parámetro no sea null y decidir la compatibilidad
	 * mediante los métodos polimórficos de la maleta.
	 * 
	 * @param maleta maleta a evaluar
	 * @return true si la cinta admite la maleta; false en caso contrario
	 * @throws IllegalArgumentException cuando maleta == null
	 */
	public abstract boolean admiteMaleta(Maleta maleta);

	/**
	 * Comprueba si una maleta concreta se encuentra actualmente en la cinta.
	 * 
	 * @param maleta maleta a buscar
	 * @return true si la maleta está en la cinta; false en caso contrario
	 * @throws IllegalArgumentException cuando maleta == null
	 */
	public boolean contieneMaleta(Maleta maleta) {
		if (maleta == null) {
			throw new IllegalArgumentException("La maleta a consultar no puede ser null.");
		}
		return buscarIndiceMaleta(maleta.getIdentificador()) != -1;
	}

	private int buscarIndiceMaleta(String idMaleta) {
		for (int i = 0; i < this.maletas.size(); i++) {
			if (this.maletas.get(i).getIdentificador().equals(idMaleta)) {
				return i;
			}
		}
		return -1;
	}

	/**
	 * Deposita una maleta en la cinta de recogida.
	 * 
	 * @param maleta maleta a depositar
	 * @throws IllegalArgumentException cuando maleta == null, no es admitida por este tipo de cinta,
	 * ya está en la cinta o su peso supera getCapacidadLibre()
	 * @throws IllegalStateException cuando la cinta no está operativa, está llena de bultos
	 * o la maleta ya fue recogida
	 */
	public void depositarMaleta(Maleta maleta) {
		if (maleta == null) {
			throw new IllegalArgumentException("La maleta no puede ser null.");
		}
		if (!this.operativa) {
			throw new IllegalStateException("La cinta no está operativa.");
		}
		if (!admiteMaleta(maleta)) {
			throw new IllegalArgumentException("Esta cinta no admite el tipo de equipaje indicado.");
		}
		if (maleta.isRecogida()) {
			throw new IllegalStateException("No se puede depositar en la cinta una maleta ya recogida.");
		}
		if (contieneMaleta(maleta)) {
			throw new IllegalArgumentException("La maleta ya se encuentra en la cinta.");
		}
		if (this.maletas.size() >= this.maxMaletas) {
			throw new IllegalStateException("No caben más maletas en la cinta.");
		}
		if (maleta.getPeso() > getCapacidadLibre() + EPSILON) {
			throw new IllegalArgumentException("No hay capacidad libre suficiente.");
		}
		this.maletas.add(maleta);
	}

	/**
	 * Retira una maleta de la cinta y registra su fecha y hora de recogida.
	 * 
	 * @param maleta maleta a retirar
	 * @param fechaHoraRecogida fecha y hora en la que se retira
	 * @throws IllegalArgumentException cuando maleta == null, fechaHoraRecogida == null
	 * o la maleta no se encuentra en la cinta
	 * @throws IllegalStateException cuando no queda equipaje en la cinta
	 */
	public void retirarMaleta(Maleta maleta, LocalDateTime fechaHoraRecogida) {
		if (maleta == null) {
			throw new IllegalArgumentException("La maleta a retirar no puede ser null.");
		}
		if (fechaHoraRecogida == null) {
			throw new IllegalArgumentException("La fecha y hora de recogida no puede ser null.");
		}
		if (this.maletas.isEmpty()) {
			throw new IllegalStateException("No queda equipaje en la cinta.");
		}
		int indice = buscarIndiceMaleta(maleta.getIdentificador());
		if (indice == -1) {
			throw new IllegalArgumentException("La maleta indicada no se encuentra en la cinta.");
		}
		Maleta maletaInterna = this.maletas.remove(indice);
		maletaInterna.registrarRecogida(fechaHoraRecogida);
		if (maleta != maletaInterna && !maleta.isRecogida()) {
			maleta.registrarRecogida(fechaHoraRecogida);
		}
	}

	/**
	 * Comprueba si queda alguna maleta pendiente de recoger en la cinta.
	 * 
	 * @return true si hay al menos una maleta; false en caso contrario
	 */
	public boolean tieneEquipajePendiente() {
		return !this.maletas.isEmpty();
	}

	/**
	 * Consulta las maletas depositadas actualmente en la cinta.
	 * 
	 * @return array con copias independientes de las maletas presentes en la cinta
	 */
	public Maleta[] getMaletas() {
		Maleta[] copia = new Maleta[this.maletas.size()];
		for (int i = 0; i < this.maletas.size(); i++) {
			copia[i] = this.maletas.get(i).clone();
		}
		return copia;
	}

	/**
	 * Crea y devuelve una copia profunda de la cinta de recogida y sus maletas.
	 * 
	 * @return copia profunda de la cinta de recogida
	 */
	@Override
	public CintaRecogida clone() {
		try {
			CintaRecogida copia = (CintaRecogida) super.clone();
			copia.maletas = clonarListaMaletas(this.maletas);
			return copia;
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
		CintaRecogida otra = (CintaRecogida) obj;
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
