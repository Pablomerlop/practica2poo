package uva.poo.practica2;

/**
 * Representa un equipaje especial que requiere condiciones específicas de transporte y cinta especial.
 * 
 * @author pablmer
 * @author seraran
 */
public class EquipajeEspecial extends Maleta {
	private String tipoEquipaje;

	/**
	 * Inicialización de un equipaje especial indicando su identificador, peso, dimensiones y tipo.
	 * 
	 * @param identificador código identificativo único del equipaje
	 * @param peso peso del equipaje en kilogramos
	 * @param dimensiones dimensiones del equipaje
	 * @param tipoEquipaje descripción de la naturaleza del equipaje especial
	 * @throws IllegalArgumentException cuando algún texto es null o vacío o el peso es menor o igual que cero
	 */
	public EquipajeEspecial(String identificador, double peso, String dimensiones, String tipoEquipaje) {
		super(identificador, peso, dimensiones);
		if (tipoEquipaje == null || tipoEquipaje.trim().isEmpty()) {
			throw new IllegalArgumentException("El tipo de equipaje especial no puede ser nulo ni vacío.");
		}
		this.tipoEquipaje = tipoEquipaje.trim();
	}

	/**
	 * Constructor copia que crea un nuevo equipaje especial con el mismo estado que otro.
	 * 
	 * @param otro equipaje especial a copiar
	 * @throws IllegalArgumentException cuando otro == null
	 */
	public EquipajeEspecial(EquipajeEspecial otro) {
		super(otro);
		this.tipoEquipaje = otro.tipoEquipaje;
	}

	/**
	 * Consulta el tipo o naturaleza del equipaje especial.
	 * 
	 * @return tipo de equipaje especial
	 */
	public String getTipoEquipaje() {
		return this.tipoEquipaje;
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
		return true;
	}

	/**
	 * Crea y devuelve una copia independiente de este equipaje especial.
	 * 
	 * @return copia profunda del equipaje especial
	 */
	@Override
	public EquipajeEspecial clone() {
		return (EquipajeEspecial) super.clone();
	}

	@Override
	public String toString() {
		return "EquipajeEspecial [id=" + getIdentificador() + ", tipo=" + this.tipoEquipaje
				+ ", peso=" + getPeso() + " kg, dimensiones=" + getDimensiones()
				+ ", facturada=" + isFacturada() + ", recogida=" + isRecogida() + "]";
	}
}
