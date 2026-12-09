package es.deusto.ingenieria.g23.domain;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

public class Apadrinamiento implements Serializable {
	private static final long serialVersionUID = 1L;

	private String id;
	private Animal animal;
	private Persona padrino;
	private double cuotaMensual;
	private LocalDate fechaInicio;

	public Apadrinamiento() {
	}

	public Apadrinamiento(String id, Animal animal, Persona padrino, double cuotaMensual, LocalDate fechaInicio) {
		this.id = id;
		this.animal = animal;
		this.padrino = padrino;
		this.cuotaMensual = cuotaMensual;
		this.fechaInicio = fechaInicio;
	}

	public String getId() { return id; }
	public void setId(String id) { this.id = id; }

	public Animal getAnimal() { return animal; }
	public void setAnimal(Animal animal) { this.animal = animal; }

	public Persona getPadrino() { return padrino; }
	public void setPadrino(Persona padrino) { this.padrino = padrino; }

	public double getCuotaMensual() { return cuotaMensual; }
	public void setCuotaMensual(double cuotaMensual) { this.cuotaMensual = cuotaMensual; }

	public LocalDate getFechaInicio() { return fechaInicio; }
	public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		Apadrinamiento that = (Apadrinamiento) o;
		return Objects.equals(id, that.id);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}

	@Override
	public String toString() {
		String nomAnimal = (animal != null) ? animal.getNombre() : "N/A";
		String nomPadrino = (padrino != null) ? padrino.getNombre() : "N/A";
		return "Apadrinamiento #" + id + " - Animal: " + nomAnimal + " | Padrino: " + nomPadrino
				+ " (" + cuotaMensual + " €/mes)";
	}
}
