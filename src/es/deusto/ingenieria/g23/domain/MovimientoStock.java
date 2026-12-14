//codigo usado con la ayuda y supervision de una IA (GitHub Copilot)
package es.deusto.ingenieria.g23.domain;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Una anotación del historial: qué producto cambió, cuánto, cuándo y por qué. No se puede modificar. */
public class MovimientoStock {

	private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	private final LocalDateTime fecha;
	private final String productoId;
	private final String productoNombre;
	private final int variacion; // positivo si entra stock, negativo si sale
	private final int stockResultante;
	private final String motivo;

	public MovimientoStock(LocalDateTime fecha, Producto producto, int variacion, String motivo) {
		this.fecha = fecha;
		this.productoId = producto.getId();
		this.productoNombre = producto.getNombre();
		this.variacion = variacion;
		this.stockResultante = producto.getStockActual();
		this.motivo = (motivo == null || motivo.trim().isEmpty()) ? "Sin motivo" : motivo.trim();
	}

	
	// Para recuperar un movimiento guardado en la base de datos (el producto puede haber desaparecido ya)
	public MovimientoStock(LocalDateTime fecha, String productoId, String productoNombre, int variacion,
			int stockResultante, String motivo) {
		this.fecha = fecha;
		this.productoId = productoId;
		this.productoNombre = productoNombre;
		this.variacion = variacion;
		this.stockResultante = stockResultante;
		this.motivo = (motivo == null || motivo.trim().isEmpty()) ? "Sin motivo" : motivo.trim();
	}

	public LocalDateTime getFecha() { return fecha; }
	public String getProductoId() { return productoId; }
	public String getProductoNombre() { return productoNombre; }
	public int getVariacion() { return variacion; }
	public int getStockResultante() { return stockResultante; }
	public String getMotivo() { return motivo; }

	@Override
	public String toString() {
		String signo = variacion > 0 ? "+" : "";
		return fecha.format(FORMATO) + " | " + productoId + " " + productoNombre + " | " + signo + variacion
				+ " (quedan " + stockResultante + ") | " + motivo;
	}
}
