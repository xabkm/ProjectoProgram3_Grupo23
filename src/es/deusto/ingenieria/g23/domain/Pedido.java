//codigo usado con la ayuda y supervision de una IA (GitHub Copilot)
package es.deusto.ingenieria.g23.domain;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Pedido de reposición: lista de lo que hay que comprar para volver a llenar los productos que se acaban. */
public class Pedido {

	private static final Locale ESPANA = Locale.forLanguageTag("es-ES");
	private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	private final LocalDateTime fecha;
	private final List<LineaPedido> lineas;

	public Pedido(LocalDateTime fecha, List<LineaPedido> lineas) {
		this.fecha = fecha;
		this.lineas = Collections.unmodifiableList(new ArrayList<>(lineas));
	}

	public LocalDateTime getFecha() { return fecha; }
	public List<LineaPedido> getLineas() { return lineas; }
	public boolean isVacio() { return lineas.isEmpty(); }

	public double getTotal() {
		double total = 0;
		for (LineaPedido linea : lineas) {
			total += linea.getSubtotal();
		}
		return total;
	}

	/** Texto del pedido listo para enseñar en pantalla o guardar en un archivo. */
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("PEDIDO DE REPOSICIÓN - ").append(fecha.format(FORMATO)).append("\n");
		sb.append("--------------------------------------------------------------\n");
		sb.append(String.format(ESPANA, "%-6s %-26s %8s %9s %10s%n", "ID", "Producto", "Cantidad", "€/ud", "Subtotal"));
		for (LineaPedido linea : lineas) {
			Producto p = linea.getProducto();
			String nombre = p.getNombre().length() > 26 ? p.getNombre().substring(0, 25) + "." : p.getNombre();
			sb.append(String.format(ESPANA, "%-6s %-26s %8d %9.2f %10.2f%n", p.getId(), nombre, linea.getCantidad(),
					p.getPrecioUnitario(), linea.getSubtotal()));
		}
		sb.append("--------------------------------------------------------------\n");
		sb.append(String.format(ESPANA, "TOTAL: %.2f €%n", getTotal()));
		return sb.toString();
	}
}
