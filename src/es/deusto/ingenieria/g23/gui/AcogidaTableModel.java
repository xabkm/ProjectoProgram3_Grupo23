package es.deusto.ingenieria.g23.gui;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import javax.swing.table.AbstractTableModel;

import es.deusto.ingenieria.g23.domain.Acogida;
import es.deusto.ingenieria.g23.domain.Animal;
import es.deusto.ingenieria.g23.domain.Persona;

public class AcogidaTableModel extends AbstractTableModel{

	private static final long serialVersionUID = 1L;
	
	private static final String[] COLUMNAS_USUARIO = {
			"ID", "Animal", "Especie", "Fecha Inicio", "Estado", "Detalles", "Finalizar"
	};
	
	private static final String[] COLUMNAS_ADMIN = {
			"ID", "Animal", "Especie", "anfitrion" ,"Fecha Inicio", "Estado", "Detalles", "Finalizar"
	};
	
	private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private final List<Acogida> acogidas;
	private final boolean mostrarPersona;
	
	public AcogidaTableModel(List<Acogida> acogidas) {
		this(acogidas, false);
	}
	
	/*
	 * Si es ususario this(acogidas, false);
	 * Si es admin this(acogidas, true);
	 */	
	public AcogidaTableModel(List<Acogida> acogidas, boolean mostrarPersona) {
		this.acogidas = acogidas;
		this.mostrarPersona = mostrarPersona;
	}

	public int getRowCount() {
		return acogidas.size();
	}
	
	public int getColumnCount() {
		if (mostrarPersona) {
		    return COLUMNAS_ADMIN.length;
		} else {
		    return COLUMNAS_USUARIO.length;
		}		
	}
	
	public String getColumnName(int column) {
		if (mostrarPersona) {
		    return COLUMNAS_ADMIN[column];
		} else {
		    return COLUMNAS_USUARIO[column];
		}
	}
	
	public Object getValueAt(int rowIndex, int columnIndex) {
		Acogida a = acogidas.get(rowIndex);
		Animal animal = a.getAnimal();
		if (mostrarPersona) {
			switch (columnIndex) {
			case 0:
				return a.getId_a();
			case 1:
				return (animal != null) ? animal.getNombre() : "Sin asignar";
			case 2:
				return a.getEspecie();
			case 3:
				Persona p = a.getPersona();
				return (p != null) ? p.getNombre() + " " + p.getApellidos() : "Sin asignar";
			case 4:
				return (a.getFecha_ac() != null) ? a.getFecha_ac().format(formatoFecha) : "Sin fecha";
			case 5:
				return a.getEstado();
			case 6:
			case 7:
				return "";
			default:
				return null;
			}
		} else {
			switch (columnIndex) {
			case 0:
				return a.getId_a();
			case 1:
				return (animal != null) ? animal.getNombre() : "Sin asignar";
			case 2:
				return a.getEspecie();
			case 3:
				return (a.getFecha_ac() != null) ? a.getFecha_ac().format(formatoFecha) : "Sin fecha";
			case 4:
				return a.getEstado();
			case 5:
			case 6:
				return "";
			default:
				return null;
			}
		}
	}
	
	// Si es admin tiene que ser una columna mas
	
	public int getColumnaEstado() {
		return mostrarPersona ? 5 : 4;
	}
	
	public int getColumnaDetalles() {
		return mostrarPersona ? 6 : 5;
	}
	
	public int getColumnaFinalizar() {
		return mostrarPersona ? 7 : 6;
	}
	
	
}
