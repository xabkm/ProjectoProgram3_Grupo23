//codigo usado con la ayuda y supervision de una IA (GitHub Copilot)
package es.deusto.ingenieria.g23.domain;

/** Una línea de un pedido: cuántas unidades de un producto hay que comprar. */
public class LineaPedido {

	private final Producto producto;
	private final int cantidad;

	public LineaPedido(Producto producto, int cantidad) {
		this.producto = producto;
		this.cantidad = cantidad;
	}

	public Producto getProducto() { return producto; }
	public int getCantidad() { return cantidad; }

	public double getSubtotal() {
		return cantidad * producto.getPrecioUnitario();
	}
}
