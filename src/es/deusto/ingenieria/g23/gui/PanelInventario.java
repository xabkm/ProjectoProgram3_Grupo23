package es.deusto.ingenieria.g23.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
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
import java.util.Locale;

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
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

import es.deusto.ingenieria.g23.domain.CategoriaProducto;
import es.deusto.ingenieria.g23.domain.Inventario;
import es.deusto.ingenieria.g23.domain.InventarioException;
import es.deusto.ingenieria.g23.domain.LineaPedido;
import es.deusto.ingenieria.g23.domain.MovimientoStock;
import es.deusto.ingenieria.g23.domain.NivelStock;
import es.deusto.ingenieria.g23.domain.Pedido;
import es.deusto.ingenieria.g23.domain.Producto;
import es.deusto.ingenieria.g23.db.GestorBD;

public class PanelInventario extends JPanel {

	private static final long serialVersionUID = 1L;

	private static final String todas = "Todas las categorías";

	private static final Color FONDO_GENERAL = new Color(0xF4, 0xF6, 0xF8);
	private static final Color FONDO_TARJETA = Color.WHITE;
	private static final Color COLOR_PRIMARIO = new Color(0x2D, 0x6A, 0x4F);
	private static final Color COLOR_PRIMARIO_HOVER = new Color(0x40, 0x91, 0x6C);
	private static final Color TEXTO_PRINCIPAL = new Color(0x1E, 0x29, 0x3B);
	private static final Color TEXTO_SECUNDARIO = new Color(0x64, 0x74, 0x8B);
	private static final Color BORDE_SUAVE = new Color(0xE2, 0xE8, 0xF0);
	private static final Color BOTON_SECUNDARIO = new Color(0x34, 0x49, 0x5E);
	private static final Color BOTON_SECUNDARIO_HOVER = new Color(0x2C, 0x3E, 0x50);
	private static final Color BOTON_ELIMINAR = new Color(0xE6, 0x39, 0x46);
	private static final Color BOTON_ELIMINAR_HOVER = new Color(0xC1, 0x12, 0x1F);
	private static final Color SELECCION_TABLA = new Color(0xE8, 0xF5, 0xE9);

	private static Font crearFuente(int estilo, int tamanio) {
		boolean disponible = false;
		for (String nombre : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()) {
			if ("Segoe UI".equalsIgnoreCase(nombre)) {
				disponible = true;
				break;
			}
		}
		return new Font(disponible ? "Segoe UI" : "SansSerif", estilo, tamanio);
	}

	private static final Font FUENTE_ENCABEZADO_TABLA = crearFuente(Font.BOLD, 13);
	private static final Font FUENTE_CONTENIDO = crearFuente(Font.PLAIN, 13);
	private static final Font fuente_boton = crearFuente(Font.BOLD, 12);

	private transient Inventario inventario;
	private ProductoTableModel modelo;
	private JTable tabla;
	private JTextField txtBuscar;
	private JComboBox<String> cmbCategoria;
	private JCheckBox chkSoloReponer;
	private JLabel lblAgotados, lblBajos, lblNormales, lblAltos, lblResumen;

	private static final Locale ESPANA = Locale.forLanguageTag("es-ES"); // para escribir los euros como 1,75
	private transient GestorBD gestorBD; // si es null, el inventario es de prueba y no se guarda

	public PanelInventario() {
		this(new Inventario(new GestorBD().getProductos(), new GestorBD().getMovimientosStock()));
		gestorBD = new GestorBD(); // a partir de aquí, cada cambio se guarda en la base de datos
	}

	public PanelInventario(Inventario inventario) {
		this.inventario = inventario;
		setLayout(new BorderLayout(0, 14));
		setBackground(FONDO_GENERAL);

		modelo = new ProductoTableModel(new ArrayList<>());
		tabla = new JTable(modelo);

		add(crearPanelSuperior(), BorderLayout.NORTH);
		configurarTabla();
		add(crearScrollTabla(tabla), BorderLayout.CENTER);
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
		lblResumen.setFont(crearFuente(Font.BOLD, 12));
		lblResumen.setForeground(TEXTO_PRINCIPAL);

		JPanel pResumen = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		pResumen.setOpaque(false);
		pResumen.add(lblAgotados);
		pResumen.add(lblBajos);
		pResumen.add(lblNormales);
		pResumen.add(lblAltos);
		pResumen.add(lblResumen);

		txtBuscar = new JTextField(18);
		txtBuscar.setFont(FUENTE_CONTENIDO);
		txtBuscar.setForeground(TEXTO_PRINCIPAL);
		txtBuscar.setBackground(FONDO_TARJETA);
		txtBuscar.setPreferredSize(new Dimension(220, 36));
		txtBuscar.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDE_SUAVE),
				BorderFactory.createEmptyBorder(6, 10, 6, 10)));

		cmbCategoria = new JComboBox<>();
		cmbCategoria.setFont(FUENTE_CONTENIDO);
		cmbCategoria.setPreferredSize(new Dimension(180, 36));
		cmbCategoria.addItem(todas);
		for (CategoriaProducto categoria : CategoriaProducto.values()) {
			cmbCategoria.addItem(categoria.toString());
		}

		chkSoloReponer = new JCheckBox("Solo lo que hay que reponer");
		chkSoloReponer.setOpaque(false);
		chkSoloReponer.setFont(FUENTE_CONTENIDO);
		chkSoloReponer.setForeground(TEXTO_PRINCIPAL);
		chkSoloReponer.setFocusPainted(false);

		JLabel lblBuscar = new JLabel("Buscar:");
		lblBuscar.setFont(crearFuente(Font.BOLD, 13));
		lblBuscar.setForeground(TEXTO_SECUNDARIO);

		JPanel pFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		pFiltros.setOpaque(false);
		pFiltros.add(lblBuscar);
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

		JPanel panel = new JPanel(new BorderLayout(0, 10));
		panel.setOpaque(false);
		panel.add(pResumen, BorderLayout.NORTH);
		panel.add(pFiltros, BorderLayout.CENTER);
		return panel;
	}

	private void configurarTabla() {
		tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tabla.setRowHeight(40);
		tabla.setFont(FUENTE_CONTENIDO);
		tabla.setForeground(TEXTO_PRINCIPAL);
		tabla.setBackground(FONDO_TARJETA);
		tabla.setSelectionBackground(SELECCION_TABLA);
		tabla.setSelectionForeground(TEXTO_PRINCIPAL);
		tabla.setShowVerticalLines(false);
		tabla.setShowHorizontalLines(true);
		tabla.setGridColor(BORDE_SUAVE);
		tabla.setIntercellSpacing(new Dimension(0, 1));

		JTableHeader cabecera = tabla.getTableHeader();
		cabecera.setPreferredSize(new Dimension(cabecera.getWidth(), 38));
		cabecera.setFont(FUENTE_ENCABEZADO_TABLA);
		cabecera.setBackground(new Color(0xF8, 0xFA, 0xFC));
		cabecera.setForeground(new Color(0x47, 0x55, 0x69));
		cabecera.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xCB, 0xD5, 0xE1)));
		cabecera.setReorderingAllowed(false);

		DefaultTableCellRenderer cabeceraRenderer = new DefaultTableCellRenderer();
		cabeceraRenderer.setHorizontalAlignment(SwingConstants.CENTER);
		cabeceraRenderer.setFont(FUENTE_ENCABEZADO_TABLA);
		cabeceraRenderer.setBackground(new Color(0xF8, 0xFA, 0xFC));
		cabeceraRenderer.setForeground(new Color(0x47, 0x55, 0x69));
		cabeceraRenderer.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xCB, 0xD5, 0xE1)));
		cabecera.setDefaultRenderer(cabeceraRenderer);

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

	private JScrollPane crearScrollTabla(JTable t) {
		JScrollPane scroll = new JScrollPane(t);
		scroll.setBackground(FONDO_TARJETA);
		scroll.getViewport().setBackground(FONDO_TARJETA);
		scroll.setBorder(BorderFactory.createLineBorder(BORDE_SUAVE, 1));
		return scroll;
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
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
		panel.setOpaque(false);

		JButton btnNuevo = new BotonRedondeado("Nuevo", COLOR_PRIMARIO, COLOR_PRIMARIO_HOVER, 10);
		btnNuevo.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				nuevoProducto();
			}
		});

		JButton btnEntrada = new BotonRedondeado("Entrada (+)", COLOR_PRIMARIO, COLOR_PRIMARIO_HOVER, 10);
		btnEntrada.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				moverStock(true);
			}
		});

		JButton btnSalida = new BotonRedondeado("Salida (-)", BOTON_SECUNDARIO, BOTON_SECUNDARIO_HOVER, 10);
		btnSalida.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				moverStock(false);
			}
		});

		JButton btnFijar = new BotonRedondeado("Fijar stock", BOTON_SECUNDARIO, BOTON_SECUNDARIO_HOVER, 10);
		btnFijar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				fijarStock();
			}
		});

		JButton btnEditar = new BotonRedondeado("Editar", BOTON_SECUNDARIO, BOTON_SECUNDARIO_HOVER, 10);
		btnEditar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				editarProducto();
			}
		});

		JButton btnEliminar = new BotonRedondeado("Eliminar", BOTON_ELIMINAR, BOTON_ELIMINAR_HOVER, 10);
		btnEliminar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				eliminarProducto();
			}
		});

		JButton btnPedido = new BotonRedondeado("Generar pedido", BOTON_SECUNDARIO, BOTON_SECUNDARIO_HOVER, 10);
		btnPedido.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				generarPedido();
			}
		});

		JButton btnHistorial = new BotonRedondeado("Historial", BOTON_SECUNDARIO, BOTON_SECUNDARIO_HOVER, 10);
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
		chip.setForeground(colorTextoDe(nivel));
		chip.setFont(fuente_boton);

		Border linea = BorderFactory.createLineBorder(BORDE_SUAVE);
		Border relleno = BorderFactory.createEmptyBorder(5, 10, 5, 10);
		chip.setBorder(BorderFactory.createCompoundBorder(linea, relleno));
		return chip;
	}

	// Colores de la tabla según el nivel de stock
	static Color colorDe(NivelStock nivel) {
		switch (nivel) {
		case AGOTADO:
			return new Color(0xFE, 0xE2, 0xE2);
		case BAJO:
			return new Color(0xFE, 0xF9, 0xC3);
		case NORMAL:
			return new Color(0xE0, 0xF2, 0xFE);
		default:
			return new Color(0xDC, 0xFC, 0xE7);
		}
	}

	static Color colorTextoDe(NivelStock nivel) {
		switch (nivel) {
		case AGOTADO:
			return new Color(0x99, 0x1B, 0x1B);
		case BAJO:
			return new Color(0x85, 0x4D, 0x0E);
		case NORMAL:
			return new Color(0x07, 0x59, 0x85);
		default:
			return new Color(0x16, 0x65, 0x34);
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

		String valorTotal = String.format(ESPANA, "%.2f", inventario.getValorTotal());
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
				int movimientosAntes = inventario.getHistorial().size();
				Producto nuevo = inventario.anadirProducto(txtNombre.getText(),
						(CategoriaProducto) cmbCat.getSelectedItem(), txtUnidad.getText(),
						leerEntero(txtStock.getText(), "Stock inicial"),
						leerEntero(txtMinimo.getText(), "Stock mínimo"),
						leerEntero(txtMaximo.getText(), "Stock máximo"),
						leerDecimal(txtPrecio.getText(), "Precio por unidad"));
				guardarEnBD(List.of(nuevo), true, movimientosAntes);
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
		JTextField txtPrecio = new JTextField(String.format(ESPANA, "%.2f", producto.getPrecioUnitario()));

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
				guardarEnBD(List.of(producto), false, inventario.getHistorial().size());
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
				int movimientosAntes = inventario.getHistorial().size();
				if (entrada) {
					inventario.entradaStock(producto.getId(), cantidad, txtMotivo.getText());
				} else {
					inventario.salidaStock(producto.getId(), cantidad, txtMotivo.getText());
				}
				guardarEnBD(List.of(producto), false, movimientosAntes);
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
				int movimientosAntes = inventario.getHistorial().size();
				inventario.fijarStock(producto.getId(), leerEntero(txtStock.getText(), "Stock real"),
						txtMotivo.getText());
				guardarEnBD(List.of(producto), false, movimientosAntes);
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
		if (gestorBD != null && !gestorBD.eliminarProducto(producto.getId())) {
			JOptionPane.showMessageDialog(this, "Error al eliminar el producto de la base de datos.",
					"Error de BBDD", JOptionPane.ERROR_MESSAGE);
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
		if (inventario.getProductosAReponer().isEmpty()) {
			JOptionPane.showMessageDialog(this,
					"Todos los productos están por encima de su stock mínimo.\nNo hace falta pedir nada.",
					"Pedido de reposición", JOptionPane.INFORMATION_MESSAGE);
			return;
		}

		String entrada = JOptionPane.showInputDialog(this,
				"Presupuesto máximo en € (déjalo vacío para pedir todo lo necesario):",
				"Presupuesto del pedido", JOptionPane.QUESTION_MESSAGE);
		if (entrada == null) {
			return;
		}

		Pedido pedido;
		String textoPresupuesto = entrada.trim().replace(",", ".");
		if (textoPresupuesto.isEmpty()) {
			pedido = inventario.generarPedidoReposicion();
		} else {
			try {
				float presupuesto = Float.parseFloat(textoPresupuesto);
				if (presupuesto < 0) {
					mostrarError("El presupuesto no puede ser negativo.");
					return;
				}
				pedido = inventario.generarPedidoReposicionConPresupuesto(presupuesto);
			} catch (NumberFormatException ex) {
				mostrarError("El presupuesto debe ser un número válido (por ejemplo, 150 o 120.50).");
				return;
			}
		}

		if (pedido.isVacio()) {
			JOptionPane.showMessageDialog(this,
					"El presupuesto indicado no alcanza para completar la reposición de ningún producto.",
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
					int movimientosAntes = inventario.getHistorial().size();
					inventario.recibirPedido(pedido);
					List<Producto> recibidos = new ArrayList<>();
					for (LineaPedido linea : pedido.getLineas()) {
						recibidos.add(linea.getProducto());
					}
					guardarEnBD(recibidos, false, movimientosAntes);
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

	
	// Guarda en la base de datos los productos que han cambiado (nuevos o modificados) y los movimientos
	// que se acaban de apuntar en el historial (movimientosAntes = cuántos había antes de hacer el cambio)
	private void guardarEnBD(List<Producto> productos, boolean sonNuevos, int movimientosAntes) {
		if (gestorBD == null) {
			return;
		}
		boolean todoBien = true;
		for (Producto p : productos) {
			if (sonNuevos) {
				todoBien &= gestorBD.insertarProducto(p);
			} else {
				todoBien &= gestorBD.modificarProducto(p);
			}
		}
		List<MovimientoStock> historial = inventario.getHistorial();
		for (int i = historial.size() - movimientosAntes - 1; i >= 0; i--) { // del más antiguo al más nuevo
			todoBien &= gestorBD.insertarMovimientoStock(historial.get(i));
		}
		if (!todoBien) {
			JOptionPane.showMessageDialog(this, "Error al guardar el cambio en la base de datos.",
					"Error de BBDD", JOptionPane.ERROR_MESSAGE);
		}
	}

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
			setFont(fuente_boton);
			if (isSelected) {
				c.setBackground(table.getSelectionBackground());
				c.setForeground(table.getSelectionForeground());
			} else if (nivel != null) {
				c.setBackground(colorDe(nivel));
				c.setForeground(colorTextoDe(nivel));
			}
			return c;
		}
	}

	private class BotonRedondeado extends JButton {
		private static final long serialVersionUID = 1L;
		private final Color colorNormal;
		private final Color colorHover;
		private final int radio;

		BotonRedondeado(String texto, Color normal, Color hover, int radio) {
			super(texto);
			this.colorNormal = normal;
			this.colorHover = hover;
			this.radio = radio;
			setFont(fuente_boton);
			setForeground(Color.WHITE);
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			setFocusPainted(false);
			setBorderPainted(false);
			setContentAreaFilled(false);
			setOpaque(false);
			setMargin(new Insets(8, 12, 8, 12));
			addMouseListener(new MouseAdapter() {
				@Override
				public void mouseEntered(MouseEvent e) {
					setBackground(colorHover);
					repaint();
				}

				@Override
				public void mouseExited(MouseEvent e) {
					setBackground(colorNormal);
					repaint();
				}
			});
			setBackground(colorNormal);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(getBackground());
			g2.fillRoundRect(0, 0, getWidth(), getHeight(), radio, radio);
			g2.dispose();
			super.paintComponent(g);
		}
	}

}