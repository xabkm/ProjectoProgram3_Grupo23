//codigo usado con la ayuda y supervision de una IA (GitHub Copilot)
package es.deusto.ingenieria.g23.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Inventario de suministros del refugio. Guarda los productos y el historial de movimientos,
 * y contiene toda la lógica: altas, bajas, entradas y salidas de stock, recuentos manuales,
 * búsqueda y pedidos de reposición. Todos los errores salen como InventarioException.
 */
public class Inventario {

	private final List<Producto> productos = new ArrayList<>();
	private final List<MovimientoStock> historial = new ArrayList<>(); // el más reciente va el primero

	
	public Inventario() {
	}

	// Inventario con lo que hay guardado en la base de datos (el historial con el más reciente primero)
	public Inventario(List<Producto> productos, List<MovimientoStock> historial) {
		this.productos.addAll(productos);
		this.historial.addAll(historial);
	}

	//Consulta 

	// Vista de solo lectura: para cambiar algo hay que usar los métodos del inventario. 
	public List<Producto> getProductos() {
		return Collections.unmodifiableList(productos);
	}

	public List<MovimientoStock> getHistorial() {
		return Collections.unmodifiableList(historial);
	}

	public Producto obtener(String id) throws InventarioException {
		for (Producto p : productos) {
			if (p.getId().equals(id)) {
				return p;
			}
		}
		throw new InventarioException("No existe ningún producto con ID " + id + ".");
	}

	/**
	 * Filtra los productos. Cualquier filtro se puede dejar sin usar:
	 * texto vacío o null, categoría null, soloAReponer false.
	 */
	public List<Producto> buscar(String texto, CategoriaProducto categoria, boolean soloAReponer) {
		String t = (texto == null) ? "" : texto.trim().toLowerCase();
		List<Producto> resultado = new ArrayList<>();
		for (Producto p : productos) {
			if (categoria != null && p.getCategoria() != categoria) {
				continue;
			}
			if (soloAReponer && !p.necesitaReposicion()) {
				continue;
			}
			if (!t.isEmpty() && !p.getNombre().toLowerCase().contains(t) && !p.getId().toLowerCase().contains(t)) {
				continue;
			}
			resultado.add(p);
		}
		return resultado;
	}

	public int contarPorNivel(NivelStock nivel) {
		int total = 0;
		for (Producto p : productos) {
			if (p.getNivel() == nivel) {
				total++;
			}
		}
		return total;
	}

	/** Dinero que vale todo lo que hay ahora mismo en el almacén. */
	public double getValorTotal() {
		double total = 0;
		for (Producto p : productos) {
			total += p.getValorStock();
		}
		return total;
	}

	// Altas, cambios y bajas

	//MGenera el siguiente código libre tipo P001, P002... 
	public String generarSiguienteId() {
		int maximo = 0;
		for (Producto p : productos) {
			if (p.getId().matches("^P\\d{1,6}$")) {
				maximo = Math.max(maximo, Integer.parseInt(p.getId().substring(1)));
			}
		}
		return String.format("P%03d", maximo + 1);
	}

	public Producto anadirProducto(String nombre, CategoriaProducto categoria, String unidad, int stockInicial,
			int stockMinimo, int stockMaximo, double precioUnitario) throws InventarioException {
		Producto nuevo = new Producto(generarSiguienteId(), nombre, categoria, unidad, stockInicial, stockMinimo,
				stockMaximo, precioUnitario);
		if (buscarPorNombre(nuevo.getNombre()) != null) {
			throw new InventarioException("Ya existe un producto llamado '" + nuevo.getNombre() + "'.");
		}
		productos.add(nuevo);
		if (stockInicial > 0) {
			registrar(nuevo, stockInicial, "Alta del producto");
		}
		return nuevo;
	}

	public void modificarProducto(String id, String nombre, CategoriaProducto categoria, String unidad,
			int stockMinimo, int stockMaximo, double precioUnitario) throws InventarioException {
		Producto producto = obtener(id);
		Producto otro = (nombre == null) ? null : buscarPorNombre(nombre.trim());
		if (otro != null && otro != producto) {
			throw new InventarioException("Ya existe otro producto llamado '" + nombre.trim() + "'.");
		}
		producto.modificar(nombre, categoria, unidad, stockMinimo, stockMaximo, precioUnitario);
	}

	public void eliminarProducto(String id) throws InventarioException {
		productos.remove(obtener(id));
	}

	private Producto buscarPorNombre(String nombre) {
		for (Producto p : productos) {
			if (p.getNombre().equalsIgnoreCase(nombre)) {
				return p;
			}
		}
		return null;
	}

	// ---------- Movimientos de stock ----------

	public void entradaStock(String id, int cantidad, String motivo) throws InventarioException {
		Producto producto = obtener(id);
		producto.sumar(cantidad);
		registrar(producto, cantidad, motivo);
	}

	public void salidaStock(String id, int cantidad, String motivo) throws InventarioException {
		Producto producto = obtener(id);
		producto.restar(cantidad);
		registrar(producto, -cantidad, motivo);
	}

	/** Ajuste manual: se pone el stock que se ha contado de verdad. */
	public void fijarStock(String id, int nuevoStock, String motivo) throws InventarioException {
		Producto producto = obtener(id);
		int antes = producto.getStockActual();
		producto.fijarStock(nuevoStock);
		if (nuevoStock != antes) {
			registrar(producto, nuevoStock - antes, motivo);
		}
	}

	private void registrar(Producto producto, int variacion, String motivo) {
		historial.add(0, new MovimientoStock(LocalDateTime.now(), producto, variacion, motivo));
	}

	// ---------- Pedidos ----------

	/** Productos que han llegado al mínimo (o menos) y hay que volver a pedir. */
	public List<Producto> getProductosAReponer() {
		return buscar(null, null, true);
	}

	/** Pedido con lo necesario para llenar hasta el máximo cada producto que se está acabando. */
	public Pedido generarPedidoReposicion() {
		List<LineaPedido> lineas = new ArrayList<>();
		for (Producto p : getProductosAReponer()) {
			if (p.getCantidadParaCompletar() > 0) {
				lineas.add(new LineaPedido(p, p.getCantidadParaCompletar()));
			}
		}
		return new Pedido(LocalDateTime.now(), lineas);
	}
	/** Pedido con lo necesario para llenar cada producto pero teniendo en cuenta que hay que tener un presupuesto. */
	public Pedido generarPedidoReposicionConPresupuesto(float presupuesto) {
		if (presupuesto <= 0) {
			return new Pedido(LocalDateTime.now(), new ArrayList<>());
		}

		List<LineaPedido> candidatas = new ArrayList<>();
		for (Producto p : getProductosAReponer()) {
			if (p.getCantidadParaCompletar() > 0) {
				candidatas.add(new LineaPedido(p, p.getCantidadParaCompletar()));
			}
		}

		List<LineaPedido> pedidoActual = new ArrayList<>();
		List<LineaPedido> mejorPedido = new ArrayList<>();

		buscarMejorPedido(candidatas, 0, presupuesto, 0.0, pedidoActual, mejorPedido);

		return new Pedido(LocalDateTime.now(), mejorPedido);
	}

	private void buscarMejorPedido(List<LineaPedido> candidatas,
									 int indiceInicio,
									 double presupuesto,
									 double gastoActual,
									 List<LineaPedido> pedidoActual,
									 List<LineaPedido> mejorPedido) {

		
		if (gastoActual > presupuesto + 0.001) {
			return;
		}
		if (esMejorPedido(pedidoActual, mejorPedido)) {
			mejorPedido.clear();
			mejorPedido.addAll(pedidoActual);
		}
		if (indiceInicio >= candidatas.size()) {
			return;
		}
		
		// Recursividad
		for (int i = indiceInicio; i < candidatas.size(); i++) {
			LineaPedido linea = candidatas.get(i);

			// Se comprueba que la línea no esté ya en el pedido actual y quepa en el presupuesto
			if (!pedidoActual.contains(linea) && gastoActual + linea.getSubtotal() <= presupuesto + 0.001) {
				// Se añade la línea al pedido actual
				pedidoActual.add(linea);

				
				buscarMejorPedido(candidatas, i + 1, presupuesto, gastoActual + linea.getSubtotal(),
						pedidoActual, mejorPedido);

				
				pedidoActual.remove(linea);
			}
		}
	}

	private boolean esMejorPedido(List<LineaPedido> actual, List<LineaPedido> mejor) {
		int agotadosActual = 0;
		double totalActual = 0;
		for (LineaPedido linea : actual) {
			if (linea.getProducto().getNivel() == NivelStock.AGOTADO) {
				agotadosActual++;
			}
			totalActual += linea.getSubtotal();
		}

		int agotadosMejor = 0;
		double totalMejor = 0;
		for (LineaPedido linea : mejor) {
			if (linea.getProducto().getNivel() == NivelStock.AGOTADO) {
				agotadosMejor++;
			}
			totalMejor += linea.getSubtotal();
		}

		if (agotadosActual != agotadosMejor) {
			return agotadosActual > agotadosMejor;
		}
		if (actual.size() != mejor.size()) {
			return actual.size() > mejor.size();
		}
		return totalActual > totalMejor;
	}
	/** Da por llegado un pedido: suma al stock todas sus líneas. Si alguna no cabe, no se cambia nada. */
	public void recibirPedido(Pedido pedido) throws InventarioException {
		for (LineaPedido linea : pedido.getLineas()) {
			Producto p = linea.getProducto();
			if (!productos.contains(p)) {
				throw new InventarioException("El producto '" + p.getNombre()
						+ "' ya no está en el inventario. Genera el pedido otra vez.");
			}
			if (p.getStockActual() + linea.getCantidad() > p.getStockMaximo()) {
				throw new InventarioException("El pedido ya no cabe: de '" + p.getNombre() + "' hay "
						+ p.getStockActual() + " y llegan " + linea.getCantidad() + " (máximo " + p.getStockMaximo()
						+ "). Genera el pedido otra vez.");
			}
		}
		for (LineaPedido linea : pedido.getLineas()) {
			linea.getProducto().sumar(linea.getCantidad()); // ya comprobado: no puede fallar
			registrar(linea.getProducto(), linea.getCantidad(), "Pedido recibido");
		}
	}

	// ---------- Datos de ejemplo ----------

	/** Inventario con productos de ejemplo para arrancar la aplicación. */
	public static Inventario conDatosDePrueba() {
		Inventario inventario = new Inventario();
		try {
			inventario.anadirProducto("Pienso para perro adulto", CategoriaProducto.COMIDA, "kg", 45, 20, 100, 2.10);
			inventario.anadirProducto("Pienso para gato", CategoriaProducto.COMIDA, "kg", 12, 15, 60, 2.60);
			inventario.anadirProducto("Latas de comida húmeda", CategoriaProducto.COMIDA, "latas", 0, 24, 120, 0.95);
			inventario.anadirProducto("Semillas para loros", CategoriaProducto.COMIDA, "kg", 22, 5, 25, 3.40);
			inventario.anadirProducto("Vacuna antirrábica", CategoriaProducto.MEDICINA, "dosis", 14, 10, 40, 8.50);
			inventario.anadirProducto("Antiparasitario", CategoriaProducto.MEDICINA, "unidades", 6, 10, 50, 12.00);
			inventario.anadirProducto("Vendas", CategoriaProducto.MEDICINA, "rollos", 30, 10, 40, 1.20);
			inventario.anadirProducto("Arena para gatos", CategoriaProducto.HIGIENE, "sacos", 8, 6, 30, 7.90);
			inventario.anadirProducto("Champú canino", CategoriaProducto.HIGIENE, "botes", 3, 4, 15, 5.50);
			inventario.anadirProducto("Correas", CategoriaProducto.ACCESORIOS, "unidades", 9, 3, 15, 6.00);
			inventario.anadirProducto("Mantas", CategoriaProducto.ACCESORIOS, "unidades", 20, 5, 25, 4.50);
		} catch (InventarioException e) {
			// No puede pasar: los datos de arriba son fijos y correctos
			throw new IllegalStateException("Los datos de prueba del inventario no son válidos: " + e.getMessage(), e);
		}
		inventario.historial.clear(); // el stock inicial no cuenta como movimiento
		return inventario;
	}
}
