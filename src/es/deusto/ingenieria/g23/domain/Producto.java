//codigo usado con la ayuda y supervision de una IA (GitHub Copilot)
package es.deusto.ingenieria.g23.domain;

import java.util.Objects;

/**
 * Un producto del inventario del refugio (comida, medicinas, material de limpieza...).
 * Guarda cuánto hay (stockActual), a partir de cuánto hay que reponer (stockMinimo)
 * y cuánto cabe como máximo (stockMaximo). Nunca puede existir un Producto con datos
 * incorrectos: si algo no es válido, se lanza una InventarioException que lo explica.
 */
public class Producto {

	private final String id;
	private String nombre;
	private CategoriaProducto categoria;
	private String unidad;
	private int stockActual;
	private int stockMinimo;
	private int stockMaximo;
	private double precioUnitario;

	public Producto(String id, String nombre, CategoriaProducto categoria, String unidad, int stockActual,
			int stockMinimo, int stockMaximo, double precioUnitario) throws InventarioException {
		if (id == null || id.trim().isEmpty()) {
			throw new InventarioException("El producto necesita un ID.");
		}
		validarDatos(nombre, categoria, unidad, stockMinimo, stockMaximo, precioUnitario);
		validarStock(stockActual, stockMaximo);
		this.id = id.trim();
		this.nombre = nombre.trim();
		this.categoria = categoria;
		this.unidad = unidad.trim();
		this.stockActual = stockActual;
		this.stockMinimo = stockMinimo;
		this.stockMaximo = stockMaximo;
		this.precioUnitario = precioUnitario;
	}

	// ---------- Validaciones ----------

	private static void validarDatos(String nombre, CategoriaProducto categoria, String unidad, int stockMinimo,
			int stockMaximo, double precioUnitario) throws InventarioException {
		if (nombre == null || nombre.trim().isEmpty()) {
			throw new InventarioException("El nombre del producto no puede estar vacío.");
		}
		if (categoria == null) {
			throw new InventarioException("Hay que elegir una categoría para el producto.");
		}
		if (unidad == null || unidad.trim().isEmpty()) {
			throw new InventarioException("Hay que indicar la unidad del producto (kg, latas, dosis...).");
		}
		if (stockMinimo < 0) {
			throw new InventarioException("El stock mínimo no puede ser negativo (has puesto " + stockMinimo + ").");
		}
		if (stockMaximo <= 0) {
			throw new InventarioException("El stock máximo tiene que ser mayor que 0 (has puesto " + stockMaximo + ").");
		}
		if (stockMaximo < stockMinimo) {
			throw new InventarioException("El stock máximo (" + stockMaximo + ") no puede ser menor que el mínimo ("
					+ stockMinimo + ").");
		}
		if (Double.isNaN(precioUnitario) || precioUnitario < 0) {
			throw new InventarioException("El precio por unidad no puede ser negativo.");
		}
	}

	private static void validarStock(int stock, int stockMaximo) throws InventarioException {
		if (stock < 0) {
			throw new InventarioException("El stock no puede ser negativo (has puesto " + stock + ").");
		}
		if (stock > stockMaximo) {
			throw new InventarioException("El stock (" + stock + ") supera la capacidad máxima (" + stockMaximo + ").");
		}
	}

	// ---------- Lógica de stock ----------

	/** Cuánto stock queda, comparado con los límites del producto. */
	public NivelStock getNivel() {
		if (stockActual == 0) {
			return NivelStock.AGOTADO;
		}
		if (stockActual <= stockMinimo) {
			return NivelStock.BAJO;
		}
		if (stockActual * 100 >= stockMaximo * 75) { // a partir del 75 % de la capacidad
			return NivelStock.ALTO;
		}
		return NivelStock.NORMAL;
	}

	/** Porcentaje de la capacidad máxima que está ocupado (0-100). */
	public int getPorcentaje() {
		return (int) Math.round(stockActual * 100.0 / stockMaximo);
	}

	/** Hay que pedir más cuando se ha llegado al mínimo (o por debajo). */
	public boolean necesitaReposicion() {
		return stockActual <= stockMinimo;
	}

	/** Unidades que faltan para llenar hasta el máximo. */
	public int getCantidadParaCompletar() {
		return stockMaximo - stockActual;
	}

	public double getValorStock() {
		return stockActual * precioUnitario;
	}

	/** Mete unidades (compra, donación...). No puede pasar de la capacidad máxima. */
	public void sumar(int cantidad) throws InventarioException {
		if (cantidad <= 0) {
			throw new InventarioException("La cantidad tiene que ser mayor que 0 (has puesto " + cantidad + ").");
		}
		if (stockActual + cantidad > stockMaximo) {
			throw new InventarioException("No caben " + cantidad + " " + unidad + " más de '" + nombre + "': hay "
					+ stockActual + " y la capacidad máxima es " + stockMaximo + ".");
		}
		stockActual += cantidad;
	}

	/** Saca unidades (consumo, caducidad...). No se puede sacar más de lo que hay. */
	public void restar(int cantidad) throws InventarioException {
		if (cantidad <= 0) {
			throw new InventarioException("La cantidad tiene que ser mayor que 0 (has puesto " + cantidad + ").");
		}
		if (cantidad > stockActual) {
			throw new InventarioException("No se pueden sacar " + cantidad + " " + unidad + " de '" + nombre
					+ "': solo quedan " + stockActual + ".");
		}
		stockActual -= cantidad;
	}

	/** Corrige el stock a mano, por ejemplo después de contar lo que hay en el almacén. */
	public void fijarStock(int nuevoStock) throws InventarioException {
		validarStock(nuevoStock, stockMaximo);
		this.stockActual = nuevoStock;
	}

	/** Cambia los datos del producto. Si algo no es válido no se cambia nada. */
	public void modificar(String nombre, CategoriaProducto categoria, String unidad, int stockMinimo, int stockMaximo,
			double precioUnitario) throws InventarioException {
		validarDatos(nombre, categoria, unidad, stockMinimo, stockMaximo, precioUnitario);
		if (stockActual > stockMaximo) {
			throw new InventarioException("El stock actual (" + stockActual + ") supera el nuevo máximo ("
					+ stockMaximo + "). Primero ajusta el stock.");
		}
		this.nombre = nombre.trim();
		this.categoria = categoria;
		this.unidad = unidad.trim();
		this.stockMinimo = stockMinimo;
		this.stockMaximo = stockMaximo;
		this.precioUnitario = precioUnitario;
	}

	// ---------- Getters ----------

	public String getId() { return id; }
	public String getNombre() { return nombre; }
	public CategoriaProducto getCategoria() { return categoria; }
	public String getUnidad() { return unidad; }
	public int getStockActual() { return stockActual; }
	public int getStockMinimo() { return stockMinimo; }
	public int getStockMaximo() { return stockMaximo; }
	public double getPrecioUnitario() { return precioUnitario; }

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		Producto otro = (Producto) o;
		return Objects.equals(id, otro.id);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}

	@Override
	public String toString() {
		return "Producto [" + id + " - " + nombre + ": " + stockActual + "/" + stockMaximo + " " + unidad + "]";
	}
}
