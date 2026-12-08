package es.deusto.ingenieria.g23.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;

import es.deusto.ingenieria.g23.domain.CategoriaProducto;
import es.deusto.ingenieria.g23.domain.Inventario;
import es.deusto.ingenieria.g23.domain.InventarioException;
import es.deusto.ingenieria.g23.domain.MovimientoStock;
import es.deusto.ingenieria.g23.domain.NivelStock;
import es.deusto.ingenieria.g23.domain.Pedido;
import es.deusto.ingenieria.g23.domain.Producto;

public class PanelInventario extends JPanel {

	private static final long serialVersionUID = 1L;

	private static final String todas = "Todas las categorías";
	private static final Font fuente_boton = new Font("Arial", Font.BOLD, 12);

	private transient Inventario inventario;
	private ProductoTableModel modelo;
	private JTable tabla;
	private JTextField txtBuscar;
	private JComboBox<String> cmbCategoria;
	private JCheckBox chkSoloReponer;
	private JLabel lblAgotados, lblBajos, lblNormales, lblAltos, lblResumen;

	public PanelInventario() {
		this(Inventario.conDatosDePrueba());
	}

	public PanelInventario(Inventario inventario) {
		this.inventario = inventario;
		setLayout(new BorderLayout(5, 10));

		modelo = new ProductoTableModel(new ArrayList<>());
		tabla = new JTable(modelo);

		add(crearPanelSuperior(), BorderLayout.NORTH);
		configurarTabla();
		add(new JScrollPane(tabla), BorderLayout.CENTER);
		add(crearPanelBotones(), BorderLayout.SOUTH);

		aplicarFiltros();
	}

	// ============================== Construcción de la pantalla =======================

	private JPanel crearPanelSuperior() {
		lblAgotados = crearChip(NivelStock.AGOTADO);
		lblBajos = crearChip(NivelStock.BAJO);
		lblNormales = crearChip(NivelStock.NORMAL);
		lblAltos = crearChip(NivelStock.ALTO);
		lblResumen = new JLabel();
		lblResumen.setFont(new Font("Arial", Font.BOLD, 12));

		JPanel pResumen = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		pResumen.add(lblAgotados);
		pResumen.add(lblBajos);
		pResumen.add(lblNormales);
		pResumen.add(lblAltos);
		pResumen.add(lblResumen);

		txtBuscar = new JTextField(18);
		cmbCategoria = new JComboBox<>();
		cmbCategoria.addItem(todas);
		for (CategoriaProducto categoria : CategoriaProducto.values()) {
			cmbCategoria.addItem(categoria.toString());
		}
		chkSoloReponer = new JCheckBox("Solo lo que hay que reponer");

		JPanel pFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		pFiltros.add(new JLabel("Buscar:"));
		pFiltros.add(txtBuscar);
		pFiltros.add(cmbCategoria);
		pFiltros.add(chkSoloReponer);

		// Filtrar mientras se escribe en el buscador
		txtBuscar.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				aplicarFiltros();
			}
		});

		cmbCategoria.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				aplicarFiltros();
			}
		});

		chkSoloReponer.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				aplicarFiltros();
			}
		});

		JPanel panel = new JPanel(new BorderLayout(0, 8));
		panel.add(pResumen, BorderLayout.NORTH);
		panel.add(pFiltros, BorderLayout.CENTER);
		return panel;
	}

	private void configurarTabla() {
		tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tabla.setRowHeight(26);
		tabla.getTableHeader().setReorderingAllowed(false);
		configurarColumnas();

		// Doble clic en una fila: corregir stock a mano
		tabla.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 2 && tabla.rowAtPoint(e.getPoint()) != -1) {
					fijarStock();
				}
			}
		});

		// Tecla Supr: eliminar producto seleccionado
		tabla.addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_DELETE) {
					eliminarProducto();
				}
			}
		});
	}

	private void configurarColumnas() {
		int[] anchos = { 50, 210, 90, 170, 60, 60, 80, 80, 80 };
		for (int i = 0; i < anchos.length; i++) {
			tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
		}

		RenderizadorNivel renderizador = new RenderizadorNivel();
		tabla.getColumnModel().getColumn(ProductoTableModel.COL_STOCK).setCellRenderer(renderizador);
		tabla.getColumnModel().getColumn(ProductoTableModel.COL_ESTADO).setCellRenderer(renderizador);
	}

	private JPanel crearPanelBotones() {
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));

		JButton btnNuevo = new JButton("Nuevo");
		btnNuevo.setFont(fuente_boton);
		btnNuevo.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				nuevoProducto();
			}
		});

		JButton btnEntrada = new JButton("Entrada (+)");
		btnEntrada.setFont(fuente_boton);
		btnEntrada.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				moverStock(true);
			}
		});

		JButton btnSalida = new JButton("Salida (-)");
		btnSalida.setFont(fuente_boton);
		btnSalida.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				moverStock(false);
			}
		});

		JButton btnFijar = new JButton("Fijar stock");
		btnFijar.setFont(fuente_boton);
		btnFijar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				fijarStock();
			}
		});

		JButton btnEditar = new JButton("Editar");
		btnEditar.setFont(fuente_boton);
		btnEditar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				editarProducto();
			}
		});

		JButton btnEliminar = new JButton("Eliminar");
		btnEliminar.setFont(fuente_boton);
		btnEliminar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				eliminarProducto();
			}
		});

		JButton btnPedido = new JButton("Generar pedido");
		btnPedido.setFont(fuente_boton);
		btnPedido.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				generarPedido();
			}
		});

		JButton btnHistorial = new JButton("Historial");
		btnHistorial.setFont(fuente_boton);
		btnHistorial.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				verHistorial();
			}
		});

		panel.add(btnNuevo);
		panel.add(btnEntrada);
		panel.add(btnSalida);
		panel.add(btnFijar);
		panel.add(btnEditar);
		panel.add(btnEliminar);
		panel.add(btnPedido);
		panel.add(btnHistorial);

		return panel;
	}

	private JLabel crearChip(NivelStock nivel) {
		JLabel chip = new JLabel(nivel.toString());
		chip.setOpaque(true);
		chip.setBackground(colorDe(nivel));
		chip.setFont(fuente_boton);

		Border linea = BorderFactory.createLineBorder(Color.GRAY);
		Border relleno = BorderFactory.createEmptyBorder(4, 10, 4, 10);
		chip.setBorder(BorderFactory.createCompoundBorder(linea, relleno));
		return chip;
	}

	// Colores de la tabla según el nivel de stock
	
	static Color colorDe(NivelStock nivel) {
		switch (nivel) {
		case AGOTADO:
			return new Color(239, 154, 154);
		case BAJO:
			return new Color(255, 204, 128);
		case NORMAL:
			return new Color(255, 245, 157);
		default:
			return new Color(165, 214, 167);
		}
	}

	// ================================= Filtros y resumen ================================

	private void aplicarFiltros() {
		Producto seleccionado = productoSeleccionado();
		CategoriaProducto categoria = null;
		if (cmbCategoria.getSelectedIndex() > 0) {
			categoria = CategoriaProducto.values()[cmbCategoria.getSelectedIndex() - 1];
		}

		List<Producto> listaFiltrada = inventario.buscar(txtBuscar.getText(), categoria, chkSoloReponer.isSelected());
		modelo = new ProductoTableModel(listaFiltrada);
		tabla.setModel(modelo);
		configurarColumnas();

		if (seleccionado != null) {
			seleccionarEnTabla(seleccionado);
		}
		actualizarResumen();
	}

	private void actualizarResumen() {
		lblAgotados.setText("Agotados: " + inventario.contarPorNivel(NivelStock.AGOTADO));
		lblBajos.setText("Stock bajo: " + inventario.contarPorNivel(NivelStock.BAJO));
		lblNormales.setText("Normal: " + inventario.contarPorNivel(NivelStock.NORMAL));
		lblAltos.setText("Alto: " + inventario.contarPorNivel(NivelStock.ALTO));

		int aReponer = inventario.getProductosAReponer().size();
		String textoProductos = "productos";
		if (aReponer == 1) {
			textoProductos = "producto";
		}

		double valorTotal = Math.round(inventario.getValorTotal() * 100.0) / 100.0;
		lblResumen.setText("   Valor del almacén: " + valorTotal + " €   |   Por reponer: " + aReponer + " "
				+ textoProductos);
	}

	private void seleccionarEnTabla(Producto producto) {
		for (int i = 0; i < modelo.getRowCount(); i++) {
			if (modelo.getProductoEn(i).equals(producto)) {
				tabla.setRowSelectionInterval(i, i);
				tabla.scrollRectToVisible(tabla.getCellRect(i, 0, true));
				return;
			}
		}
	}

	private void quitarFiltros() {
		txtBuscar.setText("");
		cmbCategoria.setSelectedIndex(0);
		chkSoloReponer.setSelected(false);
	}

	private Producto productoSeleccionado() {
		int fila = tabla.getSelectedRow();
		if (fila == -1) {
			return null;
		}
		return modelo.getProductoEn(fila);
	}

	private Producto elegirProducto() {
		Producto producto = productoSeleccionado();
		if (producto == null) {
			JOptionPane.showMessageDialog(this, "Selecciona primero un producto de la tabla.", "Inventario",
					JOptionPane.INFORMATION_MESSAGE);
		}
		return producto;
	}

	// ========================= Acciones de los botones =======================

	private void nuevoProducto() {
		JTextField txtNombre = new JTextField();
		JComboBox<CategoriaProducto> cmbCat = new JComboBox<>(CategoriaProducto.values());
		JTextField txtUnidad = new JTextField("unidades");
		JTextField txtStock = new JTextField("0");
		JTextField txtMinimo = new JTextField("5");
		JTextField txtMaximo = new JTextField("50");
		JTextField txtPrecio = new JTextField("0");

		JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
		formulario.add(new JLabel("Nombre:"));
		formulario.add(txtNombre);
		formulario.add(new JLabel("Categoría:"));
		formulario.add(cmbCat);
		formulario.add(new JLabel("Unidad (kg, latas...):"));
		formulario.add(txtUnidad);
		formulario.add(new JLabel("Stock inicial:"));
		formulario.add(txtStock);
		formulario.add(new JLabel("Stock mínimo (aviso):"));
		formulario.add(txtMinimo);
		formulario.add(new JLabel("Stock máximo (capacidad):"));
		formulario.add(txtMaximo);
		formulario.add(new JLabel("Precio por unidad (€):"));
		formulario.add(txtPrecio);

		while (true) {
			int opcion = JOptionPane.showConfirmDialog(this, formulario, "Nuevo producto", JOptionPane.OK_CANCEL_OPTION,
					JOptionPane.PLAIN_MESSAGE);
			if (opcion != JOptionPane.OK_OPTION) {
				return;
			}
			try {
				Producto nuevo = inventario.anadirProducto(txtNombre.getText(),
						(CategoriaProducto) cmbCat.getSelectedItem(), txtUnidad.getText(),
						leerEntero(txtStock.getText(), "Stock inicial"),
						leerEntero(txtMinimo.getText(), "Stock mínimo"),
						leerEntero(txtMaximo.getText(), "Stock máximo"),
						leerDecimal(txtPrecio.getText(), "Precio por unidad"));
				quitarFiltros();
				aplicarFiltros();
				seleccionarEnTabla(nuevo);
				return;
			} catch (InventarioException ex) {
				mostrarError(ex.getMessage());
			}
		}
	}

	private void editarProducto() {
		Producto producto = elegirProducto();
		if (producto == null) {
			return;
		}

		JTextField txtNombre = new JTextField(producto.getNombre());
		JComboBox<CategoriaProducto> cmbCat = new JComboBox<>(CategoriaProducto.values());
		cmbCat.setSelectedItem(producto.getCategoria());
		JTextField txtUnidad = new JTextField(producto.getUnidad());
		JTextField txtMinimo = new JTextField(String.valueOf(producto.getStockMinimo()));
		JTextField txtMaximo = new JTextField(String.valueOf(producto.getStockMaximo()));
		JTextField txtPrecio = new JTextField(String.valueOf(producto.getPrecioUnitario()));

		JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
		formulario.add(new JLabel("Nombre:"));
		formulario.add(txtNombre);
		formulario.add(new JLabel("Categoría:"));
		formulario.add(cmbCat);
		formulario.add(new JLabel("Unidad:"));
		formulario.add(txtUnidad);
		formulario.add(new JLabel("Stock mínimo (aviso):"));
		formulario.add(txtMinimo);
		formulario.add(new JLabel("Stock máximo (capacidad):"));
		formulario.add(txtMaximo);
		formulario.add(new JLabel("Precio por unidad (€):"));
		formulario.add(txtPrecio);

		while (true) {
			int opcion = JOptionPane.showConfirmDialog(this, formulario, "Editar " + producto.getId(),
					JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
			if (opcion != JOptionPane.OK_OPTION) {
				return;
			}
			try {
				inventario.modificarProducto(producto.getId(), txtNombre.getText(),
						(CategoriaProducto) cmbCat.getSelectedItem(), txtUnidad.getText(),
						leerEntero(txtMinimo.getText(), "Stock mínimo"),
						leerEntero(txtMaximo.getText(), "Stock máximo"),
						leerDecimal(txtPrecio.getText(), "Precio por unidad"));
				aplicarFiltros();
				return;
			} catch (InventarioException ex) {
				mostrarError(ex.getMessage());
			}
		}
	}

	private void moverStock(boolean entrada) {
		Producto producto = elegirProducto();
		if (producto == null) {
			return;
		}

		String motivoInicial = "Consumo";
		String titulo = "Salida de stock";
		if (entrada) {
			motivoInicial = "Compra";
			titulo = "Entrada de stock";
		}

		JTextField txtCantidad = new JTextField("1");
		JTextField txtMotivo = new JTextField(motivoInicial);

		JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
		formulario.add(new JLabel("Producto:"));
		formulario.add(
				new JLabel(producto.getNombre() + " (hay " + producto.getStockActual() + " " + producto.getUnidad() + ")"));
		formulario.add(new JLabel("Cantidad:"));
		formulario.add(txtCantidad);
		formulario.add(new JLabel("Motivo:"));
		formulario.add(txtMotivo);

		while (true) {
			int opcion = JOptionPane.showConfirmDialog(this, formulario, titulo, JOptionPane.OK_CANCEL_OPTION,
					JOptionPane.PLAIN_MESSAGE);
			if (opcion != JOptionPane.OK_OPTION) {
				return;
			}
			try {
				int cantidad = leerEntero(txtCantidad.getText(), "Cantidad");
				if (entrada) {
					inventario.entradaStock(producto.getId(), cantidad, txtMotivo.getText());
				} else {
					inventario.salidaStock(producto.getId(), cantidad, txtMotivo.getText());
				}
				aplicarFiltros();
				return;
			} catch (InventarioException ex) {
				mostrarError(ex.getMessage());
			}
		}
	}

	private void fijarStock() {
		Producto producto = elegirProducto();
		if (producto == null) {
			return;
		}

		JTextField txtStock = new JTextField(String.valueOf(producto.getStockActual()));
		JTextField txtMotivo = new JTextField("Recuento manual");

		JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
		formulario.add(new JLabel("Producto:"));
		formulario.add(new JLabel(producto.getNombre()));
		formulario.add(new JLabel("Stock real (" + producto.getUnidad() + "):"));
		formulario.add(txtStock);
		formulario.add(new JLabel("Motivo:"));
		formulario.add(txtMotivo);

		while (true) {
			int opcion = JOptionPane.showConfirmDialog(this, formulario, "Fijar stock de " + producto.getId(),
					JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
			if (opcion != JOptionPane.OK_OPTION) {
				return;
			}
			try {
				inventario.fijarStock(producto.getId(), leerEntero(txtStock.getText(), "Stock real"),
						txtMotivo.getText());
				aplicarFiltros();
				return;
			} catch (InventarioException ex) {
				mostrarError(ex.getMessage());
			}
		}
	}

	private void eliminarProducto() {
		Producto producto = elegirProducto();
		if (producto == null) {
			return;
		}
		int confirmacion = JOptionPane.showConfirmDialog(this,
				"¿Seguro que quieres eliminar '" + producto.getNombre() + "' del inventario?", "Confirmar",
				JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
		if (confirmacion != JOptionPane.YES_OPTION) {
			return;
		}
		try {
			inventario.eliminarProducto(producto.getId());
			aplicarFiltros();
		} catch (InventarioException ex) {
			mostrarError(ex.getMessage());
		}
	}

	private void generarPedido() {
		Pedido pedido = inventario.generarPedidoReposicion();
		if (pedido.isVacio()) {
			JOptionPane.showMessageDialog(this,
					"Todos los productos están por encima de su stock mínimo.\nNo hace falta pedir nada.",
					"Pedido de reposición", JOptionPane.INFORMATION_MESSAGE);
			return;
		}

		JTextArea texto = new JTextArea(pedido.toString());
		texto.setEditable(false);
		texto.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
		JScrollPane scroll = new JScrollPane(texto);
		scroll.setPreferredSize(new Dimension(580, 220));
		String[] opciones = { "Marcar como recibido", "Guardar en archivo", "Cerrar" };

		while (true) {
			int eleccion = JOptionPane.showOptionDialog(this, scroll, "Pedido de reposición",
					JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opciones, opciones[2]);
			if (eleccion == 0) {
				try {
					inventario.recibirPedido(pedido);
					aplicarFiltros();
					JOptionPane.showMessageDialog(this, "Pedido recibido: el stock se ha actualizado.",
							"Pedido de reposición", JOptionPane.INFORMATION_MESSAGE);
				} catch (InventarioException ex) {
					mostrarError(ex.getMessage());
				}
				return;
			} else if (eleccion == 1) {
				guardarPedido(pedido);
			} else {
				return;
			}
		}
	}

	private void guardarPedido(Pedido pedido) {
		JFileChooser selector = new JFileChooser();
		DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyyMMdd_HHmm");
		String fecha = LocalDateTime.now().format(formato);
		selector.setSelectedFile(new File("pedido_" + fecha + ".txt"));

		if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
			return;
		}

		File archivo = selector.getSelectedFile();
		if (archivo.exists()) {
			int resp = JOptionPane.showConfirmDialog(this, "El archivo ya existe. ¿Quieres reemplazarlo?", "Confirmar",
					JOptionPane.YES_NO_OPTION);
			if (resp != JOptionPane.YES_OPTION) {
				return;
			}
		}

		try {
			BufferedWriter escritor = new BufferedWriter(new FileWriter(archivo));
			escritor.write(pedido.toString());
			escritor.close();
			JOptionPane.showMessageDialog(this, "Pedido guardado en:\n" + archivo.getAbsolutePath(),
					"Pedido de reposición", JOptionPane.INFORMATION_MESSAGE);
		} catch (IOException ex) {
			mostrarError("No se pudo guardar el pedido en '" + archivo.getAbsolutePath() + "': " + ex.getMessage());
		}
	}

	private void verHistorial() {
		List<MovimientoStock> historial = inventario.getHistorial();
		if (historial.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Todavía no hay movimientos de stock.", "Historial",
					JOptionPane.INFORMATION_MESSAGE);
			return;
		}

		String textoHistorial = "";
		for (MovimientoStock movimiento : historial) {
			textoHistorial += movimiento + "\n";
		}

		JTextArea texto = new JTextArea(textoHistorial);
		texto.setEditable(false);
		texto.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
		JScrollPane scroll = new JScrollPane(texto);
		scroll.setPreferredSize(new Dimension(700, 260));
		JOptionPane.showMessageDialog(this, scroll, "Historial de movimientos (el más reciente primero)",
				JOptionPane.PLAIN_MESSAGE);
	}

	// ======================= Utilidades =======================

	private void mostrarError(String mensaje) {
		JOptionPane.showMessageDialog(this, mensaje, "Error en el inventario", JOptionPane.ERROR_MESSAGE);
	}

	static int leerEntero(String texto, String campo) throws InventarioException {
		try {
			return Integer.parseInt(texto.trim());
		} catch (NumberFormatException e) {
			throw new InventarioException(
					"El campo '" + campo + "' tiene que ser un número entero (has escrito '" + texto.trim() + "').", e);
		}
	}

	static double leerDecimal(String texto, String campo) throws InventarioException {
		try {
			return Double.parseDouble(texto.trim().replace(',', '.'));
		} catch (NumberFormatException e) {
			throw new InventarioException("El campo '" + campo + "' tiene que ser un número, por ejemplo 2,50 (has escrito '"
					+ texto.trim() + "').", e);
		}
	}

	// ========================== Renderizador de la tabla ==================================

	private class RenderizadorNivel extends DefaultTableCellRenderer {

		private static final long serialVersionUID = 1L;

		@Override
		public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
				boolean hasFocus, int row, int column) {
			Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
			NivelStock nivel = null;
			if (value instanceof Producto) {
				Producto p = (Producto) value;
				nivel = p.getNivel();
				setText(p.getStockActual() + " / " + p.getStockMaximo() + " " + p.getUnidad() + "  (" + p.getPorcentaje()
						+ "%)");
			} else if (value instanceof NivelStock) {
				nivel = (NivelStock) value;
			}
			setHorizontalAlignment(JLabel.CENTER);
			if (isSelected) {
				c.setBackground(table.getSelectionBackground());
				c.setForeground(table.getSelectionForeground());
			} else if (nivel != null) {
				c.setBackground(colorDe(nivel));
				c.setForeground(Color.BLACK);
			}
			return c;
		}
	}

}