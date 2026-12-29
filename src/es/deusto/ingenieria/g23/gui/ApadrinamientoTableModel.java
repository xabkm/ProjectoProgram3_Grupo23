package es.deusto.ingenieria.g23.gui;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import javax.swing.table.AbstractTableModel;

import es.deusto.ingenieria.g23.domain.Animal;
import es.deusto.ingenieria.g23.domain.Apadrinamiento;
import es.deusto.ingenieria.g23.domain.Persona;

public class ApadrinamientoTableModel extends AbstractTableModel{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private static final String[] COLUMNAS_USUARIO = {
			"ID", "Animal", "Especie", "Cuota Mensual", "Fecha Inicio", "Editar Cuota", "Cancelar"
	};
	
	private static final String[] COLUMNAS_ADMIN = {
		"ID", "Animal", "Especie", "Padrino", "Cuota Mensual", "Fecha Inicio", "Editar Cuota", "Cancelar"
	};
	
	private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private final List<Apadrinamiento> apadrinamientos;
	private final boolean mostrarPadrino;
	
	public ApadrinamientoTableModel(List<Apadrinamiento> apadrinamientos) {
		this(apadrinamientos, false);
	}
	
	/*
	 * Si es ususario this(apadrinamientos, false);
	 * Si es admin this(apadrinamientos, true);
	 */
	
	public ApadrinamientoTableModel(List<Apadrinamiento> apadrinamientos, boolean mostrarPadrino) {
		this.apadrinamientos = apadrinamientos;
		this.mostrarPadrino = mostrarPadrino;
	}

	@Override
	public int getRowCount() {
		return apadrinamientos.size();
	}

	@Override
	public int getColumnCount() {
		if (mostrarPadrino) {
		    return COLUMNAS_ADMIN.length;
		} else {
		    return COLUMNAS_USUARIO.length;
		}
	}
	
	public String getColumnName(int column) {
		if (mostrarPadrino) {
		    return COLUMNAS_ADMIN[column];
		} else {
		    return COLUMNAS_USUARIO[column];
		}
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		Apadrinamiento ap = apadrinamientos.get(rowIndex);
		Animal animal = ap.getAnimal();
		if(mostrarPadrino) {
			Persona padrino = ap.getPadrino();
			switch (columnIndex) {
			case 0:
				return ap.getId();
			case 1:
				return (animal != null) ? animal.getNombre() : "Sin asignar";
			case 2:
				return (animal != null && animal.getEspecie() != null) ? animal.getEspecie() : "Sin asignar";
			case 3:
				return (padrino != null) ? padrino.getNombre() + " " + padrino.getApellidos() : "Sin asignar";
			case 4:
				return String.format(Locale.forLanguageTag("es-ES"), "%.2f €/mes", ap.getCuotaMensual());
			case 5:
				return (ap.getFechaInicio() != null) ? ap.getFechaInicio().format(formatoFecha) : "Sin fecha";
			case 6:
			case 7:
				return "";
			default:
				return null;
			}
		} else {
			switch (columnIndex) {
			case 0:
				return ap.getId();
			case 1:
				return (animal != null) ? animal.getNombre() : "Sin asignar";
			case 2:
				return (animal != null && animal.getEspecie() != null) ? animal.getEspecie() : "Sin asignar";
			case 3:
				return String.format(Locale.forLanguageTag("es-ES"), "%.2f €/mes", ap.getCuotaMensual());
			case 4:
				return (ap.getFechaInicio() != null) ? ap.getFechaInicio().format(formatoFecha) : "Sin fecha";
			case 5:
			case 6:
				return "";
			default:
				return null;
			}
			
		}
		
	}
	
	// Si es admin tiene que ser una columna mas

	public int getColumnaEditar() {
		return mostrarPadrino ? 6 : 5;
	}
	
	public int getColumnaCancelar() {
		return mostrarPadrino ? 7 : 6;
	}
	
}
