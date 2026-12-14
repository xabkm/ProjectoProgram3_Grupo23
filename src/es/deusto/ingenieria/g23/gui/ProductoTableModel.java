package es.deusto.ingenieria.g23.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.table.AbstractTableModel;

import es.deusto.ingenieria.g23.domain.Producto;

public class ProductoTableModel extends AbstractTableModel {
	
	private static final long serialVersionUID = 1L;

	public static final int COL_STOCK = 3;
	public static final int COL_ESTADO = 6;

	private static final Locale ESPANA = Locale.forLanguageTag("es-ES"); // para escribir los euros como 1,75 €

	private static final String[] columnas = { "ID", "Producto", "Categoría", "Stock", "Mínimo", "Máximo", "Estado",
			"Precio/ud", "Valor" };
	
	private transient List<Producto> productos = new ArrayList<>(); // transient para evitar errores de serializacion
	
	public ProductoTableModel(List<Producto> productos) {
		this.productos = productos;
	}
	
	public Producto getProductoEn(int fila) {
		return productos.get(fila);
	}
	
	


	
	
	
	

	@Override
	public int getRowCount() {
		if (productos == null) {
			return 0;
		}
		return productos.size();		
	}

	@Override
	public int getColumnCount() {
		return columnas.length;	
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		Producto p = productos.get(rowIndex);
		switch (columnIndex) {
		case 0:
			return p.getId();
		case 1:
			return p.getNombre();
		case 2:
			return p.getCategoria();
		case COL_STOCK:
			return p; // devuelve el producto entero para que el renderer pinte la barra y el color
		case 4:
			return p.getStockMinimo();
		case 5:
			return p.getStockMaximo();
		case COL_ESTADO:
			return p.getNivel();
		case 7:
			return String.format(ESPANA, "%.2f €", p.getPrecioUnitario());
		case 8:
			return String.format(ESPANA, "%.2f €", p.getValorStock());
		default:
			return null;
		}
	}

	@Override
	public String getColumnName(int column) {
		return columnas[column];
	}

	@Override
	public boolean isCellEditable(int rowIndex, int columnIndex) {
		return false;
	}
		
	}


