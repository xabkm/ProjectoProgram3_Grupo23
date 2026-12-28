package es.deusto.ingenieria.g23.gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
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
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

import es.deusto.ingenieria.g23.domain.Acogida;
import es.deusto.ingenieria.g23.domain.Animal;
import es.deusto.ingenieria.g23.domain.Apadrinamiento;
import es.deusto.ingenieria.g23.domain.CitaAgenda;
import es.deusto.ingenieria.g23.domain.Especie;
import es.deusto.ingenieria.g23.domain.EstadoAnimal;
import es.deusto.ingenieria.g23.domain.EstadoCita;
import es.deusto.ingenieria.g23.domain.EstadoSolicitud;
import es.deusto.ingenieria.g23.domain.Persona;
import es.deusto.ingenieria.g23.domain.SolicitudAdopcion;
import es.deusto.ingenieria.g23.domain.TipoCita;
import es.deusto.ingenieria.g23.domain.Usuario;
import es.deusto.ingenieria.g23.db.GestorBD;

public class PantallaUsuario extends JFrame {

	//IAG (herramienta: GitHub Copilot)
	private static final Color FONDO_GENERAL = new Color(0xF4, 0xF6, 0xF8);
	private static final Color FONDO_TARJETA = Color.WHITE;
	private static final Color SIDEBAR_FONDO = new Color(0x1B, 0x43, 0x32);
	private static final Color COLOR_PRIMARIO = new Color(0x2D, 0x6A, 0x4F);
	private static final Color COLOR_PRIMARIO_HOVER = new Color(0x40, 0x91, 0x6C);
	private static final Color TEXTO_PRINCIPAL = new Color(0x1E, 0x29, 0x3B);
	private static final Color TEXTO_SECUNDARIO = new Color(0x64, 0x74, 0x8B);
	private static final Color BORDE_SUAVE = new Color(0xE2, 0xE8, 0xF0);
	private static final Color BOTON_DETALLES = new Color(0x34, 0x49, 0x5E);
	private static final Color BOTON_DETALLES_HOVER = new Color(0x2C, 0x3E, 0x50);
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
	private static final Font FUENTE_BOTON = crearFuente(Font.BOLD, 13);

	private static final long serialVersionUID = 1L;
	private Persona usuarioActual;
	private transient GestorBD gestorBD;

	private transient List<SolicitudAdopcion> historialAdopciones;
	private HistorialAdopcionTableModel modeloHistorial;
	private JTable tablaHistorial;

	private transient List<SolicitudAdopcion> misSolicitudes;
	private SolicitudTableModel modeloSolicitudes;
	private JTable tablaSolicitudes;

	private transient List<CitaAgenda> misCitas;
	private CitaTableModel modeloCitas;
	private JTable tablaCitas;

	private transient List<Acogida> misAcogidas;
	private AcogidaTableModel modeloAcogidas;
	private JTable tablaAcogidas;
	private JLabel lblResumenAcogidas;

	private transient List<Apadrinamiento> misApadrinamientos;
	private ApadrinamientoTableModel modeloApadrinamientos;
	private JTable tablaApadrinamientos;
	private JLabel lblResumenApadrinamientos;

	private final transient Map<String, JLabel> etiquetasKPI = new LinkedHashMap<>();
	private transient TableRowSorter<HistorialAdopcionTableModel> filtroHistorial;
	private JTextField campoBusquedaHistorial;
	private JComboBox<String> filtroEspecieHistorial;
	private JLabel lblSaludoUsuario;

	@SuppressWarnings("this-escape")
	public PantallaUsuario(Persona usuario) {
		this.usuarioActual = usuario;
		this.gestorBD = new GestorBD();

		this.misSolicitudes = cargarMisSolicitudesBD();
		this.historialAdopciones = cargarHistorialAdopciones();
		this.misCitas = cargarMisCitasBD();
		this.misAcogidas = cargarMisAcogidasBD();
		this.misApadrinamientos = cargarMisApadrinamientosBD();

		setTitle("Panel de Usuario - " + usuarioActual.getNombre());
		setSize(1100, 700);
		setMinimumSize(new Dimension(950, 600));
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLayout(new BorderLayout());
		getContentPane().setBackground(FONDO_GENERAL);

		JPanel sidebar = crearSidebar();
		CardLayout cardLayout = new CardLayout();
		JPanel contenido = new JPanel(cardLayout);
		contenido.setBackground(FONDO_GENERAL);
		contenido.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
		contenido.add(crearPanelHistorialAdopciones(), "HISTORIAL");
		contenido.add(crearPanelMisSolicitudes(), "SOLICITUDES");
		contenido.add(crearPanelMisCitas(), "CITAS");
		contenido.add(crearPanelMisAcogidas(), "ACOGIDAS");
		contenido.add(crearPanelMisApadrinamientos(), "APADRINAMIENTOS");

		List<BotonRedondeado> botonesNav = new ArrayList<>();
		for (Component c : sidebar.getComponents()) {
			if (c instanceof JPanel) {
				for (Component cc : ((JPanel) c).getComponents()) {
					if (cc instanceof BotonRedondeado) {
						botonesNav.add((BotonRedondeado) cc);
					}
				}
			}
		}

		activarNavegacion(botonesNav, cardLayout, contenido);
		add(sidebar, BorderLayout.WEST);
		add(contenido, BorderLayout.CENTER);
		actualizarCuantas();
	}

	private JPanel crearSidebar() {
		JPanel sidebar = new JPanel(new BorderLayout());
		sidebar.setPreferredSize(new Dimension(230, 0));
		sidebar.setMinimumSize(new Dimension(230, 0));
		sidebar.setBackground(SIDEBAR_FONDO);
		sidebar.setBorder(BorderFactory.createEmptyBorder(24, 18, 18, 18));

		JPanel encabezado = new JPanel(new BorderLayout(0, 4));
		encabezado.setOpaque(false);
		encabezado.setBorder(BorderFactory.createEmptyBorder(0, 8, 20, 8));
		JLabel titulo = new JLabel("ÁREA PERSONAL");
		titulo.setFont(crearFuente(Font.BOLD, 18));
		titulo.setForeground(Color.WHITE);
		JLabel subtitulo = new JLabel("Refugio de Animales");
		subtitulo.setFont(FUENTE_CONTENIDO);
		subtitulo.setForeground(new Color(0xB7, 0xE4, 0xC7));
		encabezado.add(titulo, BorderLayout.NORTH);
		encabezado.add(subtitulo, BorderLayout.CENTER);
		sidebar.add(encabezado, BorderLayout.NORTH);

		JPanel navegacion = new JPanel(new GridLayout(5, 1, 0, 8));
		navegacion.setOpaque(false);
		navegacion.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

		BotonRedondeado btnHistorial = new BotonRedondeado("Historial de Adopciones", COLOR_PRIMARIO, COLOR_PRIMARIO_HOVER, 10);
		BotonRedondeado btnSolicitudes = new BotonRedondeado("Mis Solicitudes", SIDEBAR_FONDO, COLOR_PRIMARIO_HOVER, 10);
		BotonRedondeado btnCitas = new BotonRedondeado("Mis Citas", SIDEBAR_FONDO, COLOR_PRIMARIO_HOVER, 10);
		BotonRedondeado btnAcogidas = new BotonRedondeado("Mis Acogidas", SIDEBAR_FONDO, COLOR_PRIMARIO_HOVER, 10);
		BotonRedondeado btnApadrinamientos = new BotonRedondeado("Mis Apadrinamientos", SIDEBAR_FONDO, COLOR_PRIMARIO_HOVER, 10);
		btnHistorial.setHorizontalAlignment(SwingConstants.LEFT);
		btnSolicitudes.setHorizontalAlignment(SwingConstants.LEFT);
		btnCitas.setHorizontalAlignment(SwingConstants.LEFT);
		btnAcogidas.setHorizontalAlignment(SwingConstants.LEFT);
		btnApadrinamientos.setHorizontalAlignment(SwingConstants.LEFT);
		btnHistorial.setName("HISTORIAL");
		btnSolicitudes.setName("SOLICITUDES");
		btnCitas.setName("CITAS");
		btnAcogidas.setName("ACOGIDAS");
		btnApadrinamientos.setName("APADRINAMIENTOS");
		navegacion.add(btnHistorial);
		navegacion.add(btnSolicitudes);
		navegacion.add(btnCitas);
		navegacion.add(btnAcogidas);
		navegacion.add(btnApadrinamientos);
		sidebar.add(navegacion, BorderLayout.CENTER);

		//IAG (herramienta: Antigravity)
		//ADAPTADO (añadido botón de configuración con engranaje, edición de perfil y borrado de cuenta)
		JPanel pieSidebar = new JPanel(new BorderLayout(8, 0));
		pieSidebar.setOpaque(false);
		pieSidebar.setBorder(BorderFactory.createEmptyBorder(14, 8, 4, 4));

		lblSaludoUsuario = new JLabel("Hola, " + usuarioActual.getNombre());
		lblSaludoUsuario.setForeground(new Color(0xB7, 0xE4, 0xC7));
		lblSaludoUsuario.setFont(FUENTE_CONTENIDO);

		JButton btnConfiguracion = new JButton(crearIconoEngranaje(new Color(0xB7, 0xE4, 0xC7)));
		btnConfiguracion.setToolTipText("Configuración");
		btnConfiguracion.setOpaque(false);
		btnConfiguracion.setContentAreaFilled(false);
		btnConfiguracion.setBorderPainted(false);
		btnConfiguracion.setFocusPainted(false);
		btnConfiguracion.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnConfiguracion.setPreferredSize(new Dimension(30, 30));
		btnConfiguracion.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				btnConfiguracion.setIcon(crearIconoEngranaje(Color.WHITE));
			}

			@Override
			public void mouseExited(MouseEvent e) {
				btnConfiguracion.setIcon(crearIconoEngranaje(new Color(0xB7, 0xE4, 0xC7)));
			}
		});
		btnConfiguracion.addActionListener(e -> mostrarMenuConfiguracion(btnConfiguracion));

		pieSidebar.add(lblSaludoUsuario, BorderLayout.CENTER);
		pieSidebar.add(btnConfiguracion, BorderLayout.EAST);
		sidebar.add(pieSidebar, BorderLayout.SOUTH);
		return sidebar;
	}

	private void mostrarMenuConfiguracion(Component origen) {
		JPopupMenu menu = new JPopupMenu();

		JMenuItem itemEditar = new JMenuItem("Editar perfil");
		itemEditar.setFont(FUENTE_CONTENIDO);
		itemEditar.setForeground(TEXTO_PRINCIPAL);
		itemEditar.addActionListener(e -> editarPerfil());
		menu.add(itemEditar);

		menu.addSeparator();

		JMenuItem itemEliminar = new JMenuItem("Eliminar Cuenta");
		itemEliminar.setFont(FUENTE_CONTENIDO);
		itemEliminar.setForeground(BOTON_ELIMINAR);
		itemEliminar.addActionListener(e -> eliminarCuentaActual());
		menu.add(itemEliminar);

		menu.show(origen, 0, -menu.getPreferredSize().height);
	}

	private void editarPerfil() {
		JTextField txtNombre = new JTextField(usuarioActual.getNombre() != null ? usuarioActual.getNombre() : "");
		JTextField txtApellidos = new JTextField(usuarioActual.getApellidos() != null ? usuarioActual.getApellidos() : "");
		JTextField txtEmail = new JTextField(usuarioActual.getEmail() != null ? usuarioActual.getEmail() : "");
		JTextField txtTelefono = new JTextField(usuarioActual.getTelefono() != null ? usuarioActual.getTelefono() : "");
		JPasswordField txtPassword = new JPasswordField();

		final File[] nuevaFoto = new File[1];
		JLabel lblFoto = new JLabel("Sin cambios");
		lblFoto.setFont(FUENTE_CONTENIDO);
		lblFoto.setForeground(TEXTO_SECUNDARIO);
		JButton btnFoto = new JButton("Seleccionar...");
		btnFoto.addActionListener(e -> {
			JFileChooser chooser = new JFileChooser();
			chooser.setDialogTitle("Seleccionar nueva foto de perfil");
			chooser.setFileFilter(new FileNameExtensionFilter(
					"Imágenes (*.jpg, *.jpeg, *.png, *.gif)", "jpg", "jpeg", "png", "gif"));
			if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
				nuevaFoto[0] = chooser.getSelectedFile();
				lblFoto.setText(nuevaFoto[0].getName());
				lblFoto.setForeground(TEXTO_PRINCIPAL);
			}
		});
		JPanel panelFoto = new JPanel(new BorderLayout(8, 0));
		panelFoto.add(btnFoto, BorderLayout.WEST);
		panelFoto.add(lblFoto, BorderLayout.CENTER);

		JComponent[] campos = new JComponent[] {
				new JLabel("Nombre:"), txtNombre,
				new JLabel("Apellidos:"), txtApellidos,
				new JLabel("Email:"), txtEmail,
				new JLabel("Teléfono:"), txtTelefono,
				new JLabel("Nueva contraseña (dejar vacío para mantener):"), txtPassword,
				new JLabel("Foto de perfil (opcional):"), panelFoto
		};

		int opcion = JOptionPane.showConfirmDialog(
				this, campos, "Editar perfil", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
		if (opcion != JOptionPane.OK_OPTION) {
			return;
		}

		String nombre = txtNombre.getText().trim();
		String apellidos = txtApellidos.getText().trim();
		String email = txtEmail.getText().trim();
		String telefono = txtTelefono.getText().trim();
		String nuevaPassword = new String(txtPassword.getPassword()).trim();

		if (nombre.isEmpty() || apellidos.isEmpty() || email.isEmpty() || telefono.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Nombre, apellidos, email y teléfono son obligatorios.",
					"Campos incompletos", JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
			JOptionPane.showMessageDialog(this, "El email no es válido (ej: nombre@correo.com).",
					"Formato incorrecto", JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (!telefono.matches("\\d{9}")) {
			JOptionPane.showMessageDialog(this, "El teléfono debe tener 9 dígitos.",
					"Formato incorrecto", JOptionPane.WARNING_MESSAGE);
			return;
		}

		usuarioActual.setNombre(nombre);
		usuarioActual.setApellidos(apellidos);
		usuarioActual.setEmail(email);
		usuarioActual.setTelefono(telefono);

		if (!gestorBD.modificarPersona(usuarioActual)) {
			JOptionPane.showMessageDialog(this, "No se pudieron guardar los cambios en la base de datos.",
					"Error de BBDD", JOptionPane.ERROR_MESSAGE);
			return;
		}
		if (!nuevaPassword.isEmpty()) {
			gestorBD.modificarPasswordUsuario(usuarioActual.getDni(), nuevaPassword);
		}
		if (nuevaFoto[0] != null && nuevaFoto[0].exists()) {
			guardarFotoPerfil(nuevaFoto[0], usuarioActual.getDni());
		}

		setTitle("Panel de Usuario - " + usuarioActual.getNombre());
		if (lblSaludoUsuario != null) {
			lblSaludoUsuario.setText("Hola, " + usuarioActual.getNombre());
		}
		PantallaCatalogo.setUsuarioActual(usuarioActual);
		JOptionPane.showMessageDialog(this, "Perfil actualizado correctamente.",
				"Perfil actualizado", JOptionPane.INFORMATION_MESSAGE);
	}

	private void guardarFotoPerfil(File origen, String dni) {
		if (dni == null) {
			return;
		}
		String dniLimpio = dni.trim().toUpperCase();
		eliminarFotoPerfil(dniLimpio);

		String nombreOrig = origen.getName();
		int punto = nombreOrig.lastIndexOf('.');
		String ext = (punto >= 0) ? nombreOrig.substring(punto).toLowerCase() : ".png";

		File carpeta = new File("resources/images/perfiles");
		if (!carpeta.exists()) {
			carpeta.mkdirs();
		}
		File destino = new File(carpeta, dniLimpio + ext);
		try {
			Files.copy(origen.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException ex) {
			JOptionPane.showMessageDialog(this,
					"Los datos se guardaron, pero no se pudo actualizar la foto de perfil: " + ex.getMessage(),
					"Aviso", JOptionPane.WARNING_MESSAGE);
		}
	}

	private void eliminarCuentaActual() {
		int confirmacion = JOptionPane.showConfirmDialog(
				this,
				"¿Seguro que deseas eliminar tu cuenta?\nSe borrarán tus datos, solicitudes y citas de forma permanente.",
				"Eliminar Cuenta",
				JOptionPane.YES_NO_OPTION,
				JOptionPane.WARNING_MESSAGE
		);
		if (confirmacion != JOptionPane.YES_OPTION) {
			return;
		}

		if (gestorBD.eliminarPersona(usuarioActual.getDni())) {
			eliminarFotoPerfil(usuarioActual.getDni());
			PantallaCatalogo.setUsuarioActual(null);
			PantallaCatalogo.refrescarCatalogoSiAbierto();
			JOptionPane.showMessageDialog(
					this,
					"Tu cuenta ha sido eliminada correctamente.",
					"Cuenta eliminada",
					JOptionPane.INFORMATION_MESSAGE
			);
			dispose();
		} else {
			JOptionPane.showMessageDialog(
					this,
					"No se pudo eliminar la cuenta en la base de datos.",
					"Error de BBDD",
					JOptionPane.ERROR_MESSAGE
			);
		}
	}

	private void eliminarFotoPerfil(String dni) {
		if (dni == null) {
			return;
		}
		String dniLimpio = dni.trim().toUpperCase();
		String[] extensiones = { ".png", ".jpg", ".jpeg", ".gif" };
		for (String ext : extensiones) {
			File foto = new File("resources/images/perfiles", dniLimpio + ext);
			if (foto.exists()) {
				foto.delete();
			}
		}
	}

	private Icon crearIconoEngranaje(Color color) {
		return new Icon() {
			@Override
			public void paintIcon(Component c, Graphics g, int x, int y) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(color);
				int cx = x + getIconWidth() / 2;
				int cy = y + getIconHeight() / 2;
				g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				for (int i = 0; i < 8; i++) {
					double angulo = Math.toRadians(i * 45);
					int x1 = cx + (int) Math.round(Math.cos(angulo) * 5.5);
					int y1 = cy + (int) Math.round(Math.sin(angulo) * 5.5);
					int x2 = cx + (int) Math.round(Math.cos(angulo) * 8.0);
					int y2 = cy + (int) Math.round(Math.sin(angulo) * 8.0);
					g2.drawLine(x1, y1, x2, y2);
				}
				g2.setStroke(new BasicStroke(2.0f));
				g2.drawOval(cx - 5, cy - 5, 10, 10);
				g2.dispose();
			}

			@Override
			public int getIconWidth() {
				return 18;
			}

			@Override
			public int getIconHeight() {
				return 18;
			}
		};
	}

	private void activarNavegacion(List<BotonRedondeado> botones, CardLayout cardLayout, JPanel contenido) {
		for (BotonRedondeado boton : botones) {
			boton.addActionListener(e -> {
				for (BotonRedondeado nav : botones) {
					nav.setBackground(SIDEBAR_FONDO);
				}
				boton.setBackground(COLOR_PRIMARIO);
				recargarDatosDesdeBD();
				cardLayout.show(contenido, boton.getName());
			});
		}
	}

	private void recargarDatosDesdeBD() {
		misSolicitudes.clear();
		misSolicitudes.addAll(cargarMisSolicitudesBD());
		if (modeloSolicitudes != null) {
			modeloSolicitudes.fireTableDataChanged();
		}

		actualizarHistorialAdopciones();

		misCitas.clear();
		misCitas.addAll(cargarMisCitasBD());
		if (modeloCitas != null) {
			modeloCitas.fireTableDataChanged();
		}

		misAcogidas.clear();
		misAcogidas.addAll(cargarMisAcogidasBD());
		if (modeloAcogidas != null) {
			modeloAcogidas.fireTableDataChanged();
		}

		misApadrinamientos.clear();
		misApadrinamientos.addAll(cargarMisApadrinamientosBD());
		if (modeloApadrinamientos != null) {
			modeloApadrinamientos.fireTableDataChanged();
		}

		actualizarCuantas();
	}

	private List<Acogida> cargarMisAcogidasBD() {
		if (usuarioActual == null || usuarioActual.getDni() == null) {
			return new ArrayList<>();
		}
		return gestorBD.getAcogidasPorDni(usuarioActual.getDni());
	}

	private List<Apadrinamiento> cargarMisApadrinamientosBD() {
		if (usuarioActual == null || usuarioActual.getDni() == null) {
			return new ArrayList<>();
		}
		return gestorBD.getApadrinamientosPorDni(usuarioActual.getDni());
	}

	private List<SolicitudAdopcion> cargarMisSolicitudesBD() {
		List<SolicitudAdopcion> resultado = new ArrayList<>();
		if (usuarioActual == null || usuarioActual.getDni() == null) {
			return resultado;
		}
		for (SolicitudAdopcion s : gestorBD.getSolicitudes()) {
			if (s.getSolicitante() != null && usuarioActual.getDni().equals(s.getSolicitante().getDni())) {
				resultado.add(s);
			}
		}
		return resultado;
	}

	private List<CitaAgenda> cargarMisCitasBD() {
		List<CitaAgenda> resultado = new ArrayList<>();
		if (usuarioActual == null || usuarioActual.getDni() == null) {
			return resultado;
		}
		for (CitaAgenda c : gestorBD.getCitas()) {
			if (c.getPersonaAsignada() != null && usuarioActual.getDni().equals(c.getPersonaAsignada().getDni())) {
				resultado.add(c);
			}
		}
		return resultado;
	}

	//IAG (herramienta: Antigravity)
	//SIN CAMBIOS
	private List<SolicitudAdopcion> cargarHistorialAdopciones() {
		List<SolicitudAdopcion> resultado = new ArrayList<>();
		for (SolicitudAdopcion s : misSolicitudes) {
			if (s.getEstado() == EstadoSolicitud.APROBADA) {
				resultado.add(s);
			}
		}
		return resultado;
	}

	private void actualizarHistorialAdopciones() {
		historialAdopciones.clear();
		historialAdopciones.addAll(cargarHistorialAdopciones());
		if (modeloHistorial != null) {
			modeloHistorial.fireTableDataChanged();
		}
	}

	private JPanel crearPanelHistorialAdopciones() {
		JPanel panel = new JPanel(new BorderLayout(0, 16));
		panel.setBackground(FONDO_GENERAL);

		modeloHistorial = new HistorialAdopcionTableModel(historialAdopciones);
		tablaHistorial = new JTable(modeloHistorial);
		tablaHistorial.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaHistorial.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

		tablaHistorial.getColumnModel().getColumn(0).setPreferredWidth(60);
		tablaHistorial.getColumnModel().getColumn(4).setPreferredWidth(130);
		tablaHistorial.getColumnModel().getColumn(5).setCellRenderer(crearRendererEstadoSolicitud());
		tablaHistorial.getColumnModel().getColumn(6).setMinWidth(105);
		tablaHistorial.getColumnModel().getColumn(6).setMaxWidth(120);
		tablaHistorial.getColumnModel().getColumn(6).setPreferredWidth(110);
		tablaHistorial.getColumnModel().getColumn(6).setCellRenderer(
				crearRendererBoton("Detalles", BOTON_DETALLES, BOTON_DETALLES_HOVER));
		estilizarTabla(tablaHistorial);

		filtroHistorial = new TableRowSorter<>(modeloHistorial);
		tablaHistorial.setRowSorter(filtroHistorial);

		tablaHistorial.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int filaVista = tablaHistorial.rowAtPoint(e.getPoint());
				int columnaClic = tablaHistorial.columnAtPoint(e.getPoint());
				if (columnaClic == 6 && filaVista != -1) {
					int filaModelo = tablaHistorial.convertRowIndexToModel(filaVista);
					mostrarDetallesAdopcion(filaModelo);
				}
			}
		});

		JPanel resumen = new JPanel(new GridLayout(1, 4, 16, 0));
		resumen.setOpaque(false);
		resumen.setPreferredSize(new Dimension(0, 52));
		resumen.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
		resumen.add(crearTarjetaKPI("ADOPCIONES CUMPLIDAS", "0", new Color(0x16, 0x65, 0x34), "ADOPCIONES_CUMPLIDAS"));
		resumen.add(crearTarjetaKPI("MIS SOLICITUDES", "0", TEXTO_PRINCIPAL, "TOTAL_SOLICITUDES"));
		resumen.add(crearTarjetaKPI("PENDIENTES", "0", new Color(0x85, 0x4D, 0x0E), "SOLICITUDES_PENDIENTES"));
		resumen.add(crearTarjetaKPI("CITAS PENDIENTES", "0", new Color(0x1D, 0x4E, 0xD8), "CITAS_PENDIENTES"));

		JPanel barraFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		barraFiltros.setOpaque(false);
		campoBusquedaHistorial = new JTextField("Buscar por animal, raza o ID...");
		campoBusquedaHistorial.setForeground(TEXTO_SECUNDARIO);
		campoBusquedaHistorial.setPreferredSize(new Dimension(260, 38));
		campoBusquedaHistorial.setFont(FUENTE_CONTENIDO);
		campoBusquedaHistorial.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDE_SUAVE),
				BorderFactory.createEmptyBorder(8, 12, 8, 12)));
		campoBusquedaHistorial.addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				if (campoBusquedaHistorial.getText().startsWith("Buscar por")) {
					campoBusquedaHistorial.setText("");
				}
				campoBusquedaHistorial.setForeground(TEXTO_PRINCIPAL);
			}

			@Override
			public void focusLost(FocusEvent e) {
				if (campoBusquedaHistorial.getText().trim().isEmpty()) {
					campoBusquedaHistorial.setText("Buscar por animal, raza o ID...");
					campoBusquedaHistorial.setForeground(TEXTO_SECUNDARIO);
				}
			}
		});
		campoBusquedaHistorial.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				aplicarFiltroHistorial();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				aplicarFiltroHistorial();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				aplicarFiltroHistorial();
			}
		});

		List<String> especies = new ArrayList<>();
		especies.add("Todas las especies");
		for (Especie esp : Especie.values()) {
			especies.add(esp.name());
		}
		filtroEspecieHistorial = new JComboBox<>(especies.toArray(new String[0]));
		filtroEspecieHistorial.setPreferredSize(new Dimension(170, 38));
		filtroEspecieHistorial.setFont(FUENTE_CONTENIDO);
		filtroEspecieHistorial.addActionListener(e -> aplicarFiltroHistorial());

		barraFiltros.add(campoBusquedaHistorial);
		barraFiltros.add(filtroEspecieHistorial);

		JPanel superior = new JPanel(new BorderLayout(0, 10));
		superior.setOpaque(false);
		superior.add(resumen, BorderLayout.NORTH);
		superior.add(barraFiltros, BorderLayout.SOUTH);

		panel.add(superior, BorderLayout.NORTH);
		panel.add(crearScrollTabla(tablaHistorial), BorderLayout.CENTER);
		return panel;
	}

	private JPanel crearTarjetaKPI(String titulo, String valor, Color colorValor, String clave) {
		TarjetaKPI tarjeta = new TarjetaKPI();
		tarjeta.setLayout(new BorderLayout(0, 4));
		JLabel lblTitulo = new JLabel(titulo);
		lblTitulo.setFont(crearFuente(Font.BOLD, 10));
		lblTitulo.setForeground(TEXTO_SECUNDARIO);
		JLabel lblValor = new JLabel(valor);
		lblValor.setFont(crearFuente(Font.BOLD, 16));
		lblValor.setForeground(colorValor);
		tarjeta.add(lblTitulo, BorderLayout.NORTH);
		tarjeta.add(lblValor, BorderLayout.CENTER);
		etiquetasKPI.put(clave, lblValor);
		return tarjeta;
	}

	private void actualizarCuantas() {
		int pendientes = 0;
		for (SolicitudAdopcion s : misSolicitudes) {
			if (s.getEstado() == EstadoSolicitud.PENDIENTE) {
				pendientes++;
			}
		}
		int citasPendientes = 0;
		for (CitaAgenda c : misCitas) {
			if (c.getEstado() == EstadoCita.PENDIENTE) {
				citasPendientes++;
			}
		}
		if (etiquetasKPI.containsKey("ADOPCIONES_CUMPLIDAS")) {
			etiquetasKPI.get("ADOPCIONES_CUMPLIDAS").setText(String.valueOf(historialAdopciones.size()));
		}
		if (etiquetasKPI.containsKey("TOTAL_SOLICITUDES")) {
			etiquetasKPI.get("TOTAL_SOLICITUDES").setText(String.valueOf(misSolicitudes.size()));
		}
		if (etiquetasKPI.containsKey("SOLICITUDES_PENDIENTES")) {
			etiquetasKPI.get("SOLICITUDES_PENDIENTES").setText(String.valueOf(pendientes));
		}
		if (etiquetasKPI.containsKey("CITAS_PENDIENTES")) {
			etiquetasKPI.get("CITAS_PENDIENTES").setText(String.valueOf(citasPendientes));
		}
		actualizarResumenAcogidasYApadrinamientos();
	}

	private void actualizarResumenAcogidasYApadrinamientos() {
		if (lblResumenAcogidas != null) {
			int activas = 0;
			for (Acogida a : misAcogidas) {
				if (a.getEstado() == EstadoAnimal.EN_ACOGIDA) {
					activas++;
				}
			}
			lblResumenAcogidas.setText("Acogidas activas: " + activas + "   |   Total registradas: " + misAcogidas.size());
		}
		if (lblResumenApadrinamientos != null) {
			double cuotaTotal = 0;
			for (Apadrinamiento ap : misApadrinamientos) {
				cuotaTotal += ap.getCuotaMensual();
			}
			lblResumenApadrinamientos.setText(String.format(Locale.forLanguageTag("es-ES"),
					"Apadrinamientos activos: %d   |   Aportación mensual total: %.2f €/mes",
					misApadrinamientos.size(), cuotaTotal));
		}
	}

	private void aplicarFiltroHistorial() {
		if (filtroHistorial == null || campoBusquedaHistorial == null || filtroEspecieHistorial == null) {
			return;
		}
		String texto = campoBusquedaHistorial.getText().trim();
		if (texto.startsWith("Buscar por")) {
			texto = "";
		}
		String especie = (String) filtroEspecieHistorial.getSelectedItem();
		String textoFinal = texto.toLowerCase(Locale.ROOT);
		filtroHistorial.setRowFilter(new RowFilter<HistorialAdopcionTableModel, Integer>() {
			@Override
			public boolean include(Entry<? extends HistorialAdopcionTableModel, ? extends Integer> entry) {
				Object especieValor = entry.getValue(2);
				if (!"Todas las especies".equals(especie)
						&& (especieValor == null || !especieValor.toString().equals(especie))) {
					return false;
				}
				if (textoFinal.isEmpty()) {
					return true;
				}
				for (int columna = 0; columna <= 4; columna++) {
					Object valor = entry.getValue(columna);
					if (valor != null && valor.toString().toLowerCase(Locale.ROOT).contains(textoFinal)) {
						return true;
					}
				}
				return false;
			}
		});
	}

	private void mostrarDetallesAdopcion(int fila) {
		SolicitudAdopcion adopcion = historialAdopciones.get(fila);
		Animal animal = adopcion.getAnimal();
		String fecha = (adopcion.getFechaSolicitud() != null)
				? adopcion.getFechaSolicitud().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
				: "Sin fecha";
		String mensaje;
		if (animal != null) {
			mensaje = "ID de Solicitud: " + adopcion.getId()
					+ "\nAnimal adoptado: " + animal.getNombre() + " (" + animal.getId() + ")"
					+ "\nEspecie: " + animal.getEspecie()
					+ "\nRaza: " + animal.getRaza()
					+ "\nFecha de nacimiento: " + animal.getFechaNacimiento()
					+ "\nVacunado: " + (animal.isVacunado() ? "Sí" : "No")
					+ "\nEsterilizado: " + (animal.isEsterilizado() ? "Sí" : "No")
					+ "\nFecha de adopción: " + fecha
					+ "\nEstado: " + adopcion.getEstado();
		} else {
			mensaje = "ID de Solicitud: " + adopcion.getId()
					+ "\nFecha de adopción: " + fecha
					+ "\nEstado: " + adopcion.getEstado();
		}
		JOptionPane.showMessageDialog(this, mensaje, "Detalles de la Adopción", JOptionPane.INFORMATION_MESSAGE);
	}

	private JPanel crearPanelMisSolicitudes() {
		JPanel panel = new JPanel(new BorderLayout(0, 12));
		panel.setBackground(FONDO_TARJETA);
		panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

		modeloSolicitudes = new SolicitudTableModel(misSolicitudes);
		tablaSolicitudes = new JTable(modeloSolicitudes);
		tablaSolicitudes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaSolicitudes.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		tablaSolicitudes.getColumnModel().getColumn(0).setPreferredWidth(60);
		tablaSolicitudes.getColumnModel().getColumn(4).setCellRenderer(crearRendererEstadoSolicitud());
		tablaSolicitudes.getColumnModel().getColumn(5).setHeaderValue("Retirar Solicitud");
		tablaSolicitudes.getColumnModel().getColumn(5).setMinWidth(110);
		tablaSolicitudes.getColumnModel().getColumn(5).setMaxWidth(125);
		tablaSolicitudes.getColumnModel().getColumn(5).setPreferredWidth(115);
		tablaSolicitudes.getColumnModel().getColumn(5).setCellRenderer(
				crearRendererBoton("Retirar", BOTON_ELIMINAR, BOTON_ELIMINAR_HOVER));
		estilizarTabla(tablaSolicitudes);

		tablaSolicitudes.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int columnaClic = tablaSolicitudes.columnAtPoint(e.getPoint());
				int filaClic = tablaSolicitudes.rowAtPoint(e.getPoint());
				if (columnaClic == 5 && filaClic != -1) {
					retirarSolicitud(filaClic);
				}
			}
		});

		panel.add(crearScrollTabla(tablaSolicitudes), BorderLayout.CENTER);
		return panel;
	}

	private void retirarSolicitud(int fila) {
		SolicitudAdopcion seleccionada = misSolicitudes.get(fila);
		if (seleccionada.getEstado() != EstadoSolicitud.PENDIENTE) {
			JOptionPane.showMessageDialog(this,
					"Solo se pueden retirar solicitudes en estado pendiente.",
					"Acción no permitida", JOptionPane.WARNING_MESSAGE);
			return;
		}

		int conf = JOptionPane.showConfirmDialog(this, "¿Seguro que quieres cancelar tu solicitud?",
				"Confirmar", JOptionPane.YES_NO_OPTION);
		if (conf == JOptionPane.YES_OPTION) {
			if (gestorBD.borrarSolicitud(seleccionada.getId())) {
				Animal animal = seleccionada.getAnimal();
				if (animal != null && animal.getEstado() == EstadoAnimal.ADOPTADO) {
					animal.setEstado(EstadoAnimal.DISPONIBLE);
					gestorBD.modificarAnimal(animal, null);
					PantallaCatalogo.refrescarCatalogoSiAbierto();
				}
				misSolicitudes.remove(fila);
				modeloSolicitudes.fireTableDataChanged();
				actualizarHistorialAdopciones();
				actualizarCuantas();
				JOptionPane.showMessageDialog(this, "Solicitud retirada correctamente.",
						"Solicitud retirada", JOptionPane.INFORMATION_MESSAGE);
			} else {
				JOptionPane.showMessageDialog(this, "Error al eliminar la solicitud de la base de datos.",
						"Error de BBDD", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	private JPanel crearPanelMisCitas() {
		JPanel panel = new JPanel(new BorderLayout(0, 12));
		panel.setBackground(FONDO_TARJETA);
		panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

		modeloCitas = new CitaTableModel(misCitas);
		tablaCitas = new JTable(modeloCitas);
		tablaCitas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaCitas.getColumnModel().getColumn(0).setPreferredWidth(50);
		tablaCitas.getColumnModel().getColumn(1).setPreferredWidth(120);
		tablaCitas.getColumnModel().getColumn(2).setPreferredWidth(140);

		tablaCitas.getColumnModel().getColumn(6).setHeaderValue("Detalles de la Cita");
		tablaCitas.getColumnModel().getColumn(6).setPreferredWidth(105);
		tablaCitas.getColumnModel().getColumn(6).setCellRenderer(
				crearRendererBoton("Detalles", BOTON_DETALLES, BOTON_DETALLES_HOVER));

		tablaCitas.getColumnModel().getColumn(7).setHeaderValue("Cancelar Cita");
		tablaCitas.getColumnModel().getColumn(7).setPreferredWidth(105);
		tablaCitas.getColumnModel().getColumn(7).setCellRenderer(
				crearRendererBoton("Cancelar", BOTON_ELIMINAR, BOTON_ELIMINAR_HOVER));

		tablaCitas.getColumnModel().getColumn(5).setCellRenderer(crearRendererEstadoCita());

		tablaCitas.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int columnaClic = tablaCitas.columnAtPoint(e.getPoint());
				int filaClic = tablaCitas.rowAtPoint(e.getPoint());
				if (columnaClic == 6 && filaClic != -1) {
					detallesCita(filaClic);
				} else if (columnaClic == 7 && filaClic != -1) {
					cancelarCita(filaClic);
				}
			}
		});

		tablaCitas.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				if (isSelected) {
					c.setBackground(table.getSelectionBackground());
					c.setForeground(table.getSelectionForeground());
				} else if (value instanceof TipoCita) {
					c.setForeground(TEXTO_PRINCIPAL);
					TipoCita tipo = (TipoCita) value;
					if (tipo == TipoCita.VETERINARIO) {
						c.setBackground(new Color(220, 235, 255));
					} else if (tipo == TipoCita.ENTREVISTA_ADOPCION) {
						c.setBackground(new Color(255, 235, 210));
					} else if (tipo == TipoCita.PASEO) {
						c.setBackground(new Color(215, 245, 220));
					} else if (tipo == TipoCita.VISITA_PADRINO) {
						c.setBackground(new Color(240, 220, 255));
					} else {
						c.setBackground(Color.WHITE);
					}
				} else {
					c.setBackground(FONDO_TARJETA);
					c.setForeground(TEXTO_PRINCIPAL);
				}
				return c;
			}
		});

		estilizarTabla(tablaCitas);
		panel.add(crearScrollTabla(tablaCitas), BorderLayout.CENTER);
		return panel;
	}

	private String formatearFechaHoraCita(LocalDateTime fechaHora) {
		if (fechaHora == null) {
			return "Sin fecha";
		}
		return fechaHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm"));
	}

	private String formatearTipoCita(TipoCita tipo) {
		if (tipo == null) {
			return "Sin especificar";
		}
		switch (tipo) {
		case VETERINARIO:
			return "Veterinario";
		case ENTREVISTA_ADOPCION:
			return "Entrevista de adopción";
		case PASEO:
			return "Paseo";
		case VISITA_PADRINO:
			return "Visita al padrino";
		case OTRO:
		default:
			return "Otro";
		}
	}

	private void detallesCita(int fila) {
		CitaAgenda selec = misCitas.get(fila);
		String fechaTexto = formatearFechaHoraCita(selec.getFechaHora());
		String tipoTexto = formatearTipoCita(selec.getTipoCita());
		String animalTexto = (selec.getAnimal() != null) ? selec.getAnimal().getNombre() : "Sin asignar";

		String avisoEstado;
		if (selec.getEstado() == EstadoCita.CANCELADA) {
			avisoEstado = "Esta cita fue cancelada.";
		} else if (selec.getEstado() == EstadoCita.ATENDIDA) {
			avisoEstado = "Esta cita ya ha sido atendida.";
		} else {
			avisoEstado = "Acude a la sede de la asociación 10 minutos antes.\nNo olvides traer tu DNI.";
		}

		String mensaje = "ID de Cita: " + selec.getId()
				+ "\nAnimal: " + animalTexto
				+ "\nTipo: " + tipoTexto
				+ "\nFecha y hora: " + fechaTexto
				+ "\nEstado: " + selec.getEstado()
				+ "\n\n" + avisoEstado;

		JOptionPane.showMessageDialog(this, mensaje, "Detalles de la Cita", JOptionPane.INFORMATION_MESSAGE);
	}

	private void cancelarCita(int fila) {
		CitaAgenda seleccionado = misCitas.get(fila);
		if (seleccionado.getEstado() == EstadoCita.CANCELADA) {
			JOptionPane.showMessageDialog(this, "Esta cita ya está cancelada.",
					"Aviso", JOptionPane.INFORMATION_MESSAGE);
			return;
		}
		if (seleccionado.getEstado() == EstadoCita.ATENDIDA) {
			JOptionPane.showMessageDialog(this, "No se puede cancelar una cita que ya ha sido atendida.",
					"Acción no permitida", JOptionPane.WARNING_MESSAGE);
			return;
		}

		String fechaTexto = formatearFechaHoraCita(seleccionado.getFechaHora());
		String tipoTexto = formatearTipoCita(seleccionado.getTipoCita());
		int pregunta = JOptionPane.showConfirmDialog(this,
				"¿Deseas cancelar la cita del " + fechaTexto + " (" + tipoTexto + ")?",
				"Confirmar cancelación", JOptionPane.YES_NO_OPTION);
		if (pregunta == JOptionPane.YES_OPTION) {
			EstadoCita estadoAnterior = seleccionado.getEstado();
			seleccionado.setEstado(EstadoCita.CANCELADA);
			if (gestorBD.modificarCita(seleccionado)) {
				modeloCitas.fireTableDataChanged();
				actualizarCuantas();
				JOptionPane.showMessageDialog(this, "Cita cancelada.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
			} else {
				seleccionado.setEstado(estadoAnterior);
				JOptionPane.showMessageDialog(this, "Error al cancelar la cita en la base de datos.",
						"Error de BBDD", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	private JPanel crearPanelMisAcogidas() {
		JPanel panel = new JPanel(new BorderLayout(0, 12));
		panel.setBackground(FONDO_TARJETA);
		panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

		JPanel cabecera = new JPanel(new BorderLayout());
		cabecera.setOpaque(false);
		JLabel titulo = new JLabel("Mis Acogidas");
		titulo.setFont(crearFuente(Font.BOLD, 16));
		titulo.setForeground(TEXTO_PRINCIPAL);
		lblResumenAcogidas = new JLabel();
		lblResumenAcogidas.setFont(FUENTE_CONTENIDO);
		lblResumenAcogidas.setForeground(TEXTO_SECUNDARIO);
		cabecera.add(titulo, BorderLayout.WEST);
		cabecera.add(lblResumenAcogidas, BorderLayout.EAST);

		modeloAcogidas = new AcogidaTableModel(misAcogidas);
		tablaAcogidas = new JTable(modeloAcogidas);
		tablaAcogidas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaAcogidas.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		tablaAcogidas.getColumnModel().getColumn(0).setPreferredWidth(65);
		tablaAcogidas.getColumnModel().getColumn(4).setCellRenderer(crearRendererEstadoAcogida());
		tablaAcogidas.getColumnModel().getColumn(5).setMinWidth(105);
		tablaAcogidas.getColumnModel().getColumn(5).setMaxWidth(120);
		tablaAcogidas.getColumnModel().getColumn(5).setCellRenderer(
				crearRendererBoton("Detalles", BOTON_DETALLES, BOTON_DETALLES_HOVER));
		tablaAcogidas.getColumnModel().getColumn(6).setMinWidth(105);
		tablaAcogidas.getColumnModel().getColumn(6).setMaxWidth(120);
		tablaAcogidas.getColumnModel().getColumn(6).setCellRenderer(
				crearRendererBoton("Finalizar", BOTON_ELIMINAR, BOTON_ELIMINAR_HOVER));
		estilizarTabla(tablaAcogidas);

		tablaAcogidas.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int columnaClic = tablaAcogidas.columnAtPoint(e.getPoint());
				int filaClic = tablaAcogidas.rowAtPoint(e.getPoint());
				if (filaClic != -1) {
					if (columnaClic == 5) {
						detallesAcogida(filaClic);
					} else if (columnaClic == 6) {
						finalizarAcogida(filaClic);
					}
				}
			}
		});

		panel.add(cabecera, BorderLayout.NORTH);
		panel.add(crearScrollTabla(tablaAcogidas), BorderLayout.CENTER);
		return panel;
	}

	private void detallesAcogida(int fila) {
		Acogida acogida = misAcogidas.get(fila);
		Animal animal = acogida.getAnimal();
		String fecha = (acogida.getFecha_ac() != null)
				? acogida.getFecha_ac().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
				: "Sin fecha";
		String estadoTexto = (acogida.getEstado() == EstadoAnimal.EN_ACOGIDA) ? "En acogida activa" : "Finalizada";
		String mensaje = "ID de Acogida: " + acogida.getId_a()
				+ "\nAnimal: " + (animal != null ? animal.getNombre() + " (" + animal.getId() + ")" : "Sin asignar")
				+ "\nEspecie: " + acogida.getEspecie()
				+ (animal != null ? "\nRaza: " + animal.getRaza() : "")
				+ "\nFecha de inicio: " + fecha
				+ "\nEstado: " + estadoTexto;
		JOptionPane.showMessageDialog(this, mensaje, "Detalles de la Acogida", JOptionPane.INFORMATION_MESSAGE);
	}

	private void finalizarAcogida(int fila) {
		Acogida seleccionada = misAcogidas.get(fila);
		if (seleccionada.getEstado() != EstadoAnimal.EN_ACOGIDA) {
			JOptionPane.showMessageDialog(this, "Esta acogida ya está finalizada.",
					"Aviso", JOptionPane.INFORMATION_MESSAGE);
			return;
		}
		String nombreAnimal = (seleccionada.getAnimal() != null) ? seleccionada.getAnimal().getNombre() : "el animal";
		int conf = JOptionPane.showConfirmDialog(this,
				"¿Deseas finalizar la acogida de " + nombreAnimal + "?\nEl animal volverá a estar disponible en el catálogo.",
				"Finalizar acogida", JOptionPane.YES_NO_OPTION);
		if (conf != JOptionPane.YES_OPTION) {
			return;
		}
		if (gestorBD.finalizarAcogida(seleccionada.getId_a())) {
			seleccionada.setEstado(EstadoAnimal.DISPONIBLE);
			if (seleccionada.getAnimal() != null) {
				seleccionada.getAnimal().setEstado(EstadoAnimal.DISPONIBLE);
			}
			modeloAcogidas.fireTableDataChanged();
			actualizarResumenAcogidasYApadrinamientos();
			PantallaCatalogo.refrescarCatalogoSiAbierto();
			JOptionPane.showMessageDialog(this, "Acogida finalizada. ¡Gracias por haber cuidado de " + nombreAnimal + "!",
					"Acogida finalizada", JOptionPane.INFORMATION_MESSAGE);
		} else {
			JOptionPane.showMessageDialog(this, "Error al finalizar la acogida en la base de datos.",
					"Error de BBDD", JOptionPane.ERROR_MESSAGE);
		}
	}

	private JPanel crearPanelMisApadrinamientos() {
		JPanel panel = new JPanel(new BorderLayout(0, 12));
		panel.setBackground(FONDO_TARJETA);
		panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

		JPanel cabecera = new JPanel(new BorderLayout());
		cabecera.setOpaque(false);
		JLabel titulo = new JLabel("Mis Apadrinamientos");
		titulo.setFont(crearFuente(Font.BOLD, 16));
		titulo.setForeground(TEXTO_PRINCIPAL);
		lblResumenApadrinamientos = new JLabel();
		lblResumenApadrinamientos.setFont(FUENTE_CONTENIDO);
		lblResumenApadrinamientos.setForeground(TEXTO_SECUNDARIO);
		cabecera.add(titulo, BorderLayout.WEST);
		cabecera.add(lblResumenApadrinamientos, BorderLayout.EAST);

		modeloApadrinamientos = new ApadrinamientoTableModel(misApadrinamientos);
		tablaApadrinamientos = new JTable(modeloApadrinamientos);
		tablaApadrinamientos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaApadrinamientos.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		tablaApadrinamientos.getColumnModel().getColumn(0).setPreferredWidth(65);
		tablaApadrinamientos.getColumnModel().getColumn(5).setMinWidth(115);
		tablaApadrinamientos.getColumnModel().getColumn(5).setMaxWidth(130);
		tablaApadrinamientos.getColumnModel().getColumn(5).setCellRenderer(
				crearRendererBoton("Editar cuota", BOTON_DETALLES, BOTON_DETALLES_HOVER));
		tablaApadrinamientos.getColumnModel().getColumn(6).setMinWidth(105);
		tablaApadrinamientos.getColumnModel().getColumn(6).setMaxWidth(120);
		tablaApadrinamientos.getColumnModel().getColumn(6).setCellRenderer(
				crearRendererBoton("Cancelar", BOTON_ELIMINAR, BOTON_ELIMINAR_HOVER));
		estilizarTabla(tablaApadrinamientos);

		tablaApadrinamientos.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int columnaClic = tablaApadrinamientos.columnAtPoint(e.getPoint());
				int filaClic = tablaApadrinamientos.rowAtPoint(e.getPoint());
				if (filaClic != -1) {
					if (columnaClic == 5) {
						editarCuotaApadrinamiento(filaClic);
					} else if (columnaClic == 6) {
						cancelarApadrinamiento(filaClic);
					}
				}
			}
		});

		panel.add(cabecera, BorderLayout.NORTH);
		panel.add(crearScrollTabla(tablaApadrinamientos), BorderLayout.CENTER);
		return panel;
	}

	private void editarCuotaApadrinamiento(int fila) {
		Apadrinamiento ap = misApadrinamientos.get(fila);
		String nombreAnimal = (ap.getAnimal() != null) ? ap.getAnimal().getNombre() : "el animal";
		String entrada = JOptionPane.showInputDialog(this,
				"Introduce la nueva cuota mensual (€) para " + nombreAnimal + ":",
				String.valueOf(ap.getCuotaMensual()));
		if (entrada == null) {
			return;
		}
		double nuevaCuota;
		try {
			nuevaCuota = Double.parseDouble(entrada.trim().replace(",", "."));
			if (!Double.isFinite(nuevaCuota) || nuevaCuota <= 0) {
				throw new NumberFormatException();
			}
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "La cuota debe ser un número positivo (ej: 15).",
					"Importe no válido", JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (gestorBD.modificarCuotaApadrinamiento(ap.getId(), nuevaCuota)) {
			ap.setCuotaMensual(nuevaCuota);
			modeloApadrinamientos.fireTableDataChanged();
			actualizarResumenAcogidasYApadrinamientos();
			JOptionPane.showMessageDialog(this, "Cuota mensual actualizada correctamente.",
					"Apadrinamiento actualizado", JOptionPane.INFORMATION_MESSAGE);
		} else {
			JOptionPane.showMessageDialog(this, "Error al actualizar la cuota en la base de datos.",
					"Error de BBDD", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void cancelarApadrinamiento(int fila) {
		Apadrinamiento ap = misApadrinamientos.get(fila);
		String nombreAnimal = (ap.getAnimal() != null) ? ap.getAnimal().getNombre() : "este animal";
		int conf = JOptionPane.showConfirmDialog(this,
				"¿Seguro que deseas cancelar el apadrinamiento de " + nombreAnimal + "?",
				"Cancelar apadrinamiento", JOptionPane.YES_NO_OPTION);
		if (conf != JOptionPane.YES_OPTION) {
			return;
		}
		if (gestorBD.borrarApadrinamiento(ap.getId())) {
			misApadrinamientos.remove(fila);
			modeloApadrinamientos.fireTableDataChanged();
			actualizarResumenAcogidasYApadrinamientos();
			JOptionPane.showMessageDialog(this, "Apadrinamiento cancelado.",
					"Apadrinamiento cancelado", JOptionPane.INFORMATION_MESSAGE);
		} else {
			JOptionPane.showMessageDialog(this, "Error al cancelar el apadrinamiento en la base de datos.",
					"Error de BBDD", JOptionPane.ERROR_MESSAGE);
		}
	}

	private DefaultTableCellRenderer crearRendererEstadoAcogida() {
		return new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				JLabel etiqueta = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				etiqueta.setHorizontalAlignment(SwingConstants.CENTER);
				etiqueta.setFont(FUENTE_BOTON);
				etiqueta.setOpaque(true);
				if (value == EstadoAnimal.EN_ACOGIDA) {
					etiqueta.setText("EN ACOGIDA");
					etiqueta.setBackground(new Color(0xFE, 0xF9, 0xC3));
					etiqueta.setForeground(new Color(0x85, 0x4D, 0x0E));
				} else if (value == EstadoAnimal.DISPONIBLE) {
					etiqueta.setText("FINALIZADA");
					etiqueta.setBackground(new Color(0xDC, 0xFC, 0xE7));
					etiqueta.setForeground(new Color(0x16, 0x65, 0x34));
				} else {
					etiqueta.setText(value == null ? "" : value.toString());
					etiqueta.setBackground(FONDO_TARJETA);
					etiqueta.setForeground(TEXTO_PRINCIPAL);
				}
				return etiqueta;
			}
		};
	}

	private static class AcogidaTableModel extends AbstractTableModel {
		private static final long serialVersionUID = 1L;
		private static final String[] COLUMNAS = {
				"ID", "Animal", "Especie", "Fecha Inicio", "Estado", "Detalles", "Finalizar"
		};
		private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		private final List<Acogida> acogidas;

		AcogidaTableModel(List<Acogida> acogidas) {
			this.acogidas = acogidas;
		}

		@Override
		public int getRowCount() {
			return acogidas.size();
		}

		@Override
		public int getColumnCount() {
			return COLUMNAS.length;
		}

		@Override
		public String getColumnName(int column) {
			return COLUMNAS[column];
		}

		@Override
		public Object getValueAt(int rowIndex, int columnIndex) {
			Acogida a = acogidas.get(rowIndex);
			Animal animal = a.getAnimal();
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

	private static class ApadrinamientoTableModel extends AbstractTableModel {
		private static final long serialVersionUID = 1L;
		private static final String[] COLUMNAS = {
				"ID", "Animal", "Especie", "Cuota Mensual", "Fecha Inicio", "Editar Cuota", "Cancelar"
		};
		private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		private final List<Apadrinamiento> apadrinamientos;

		ApadrinamientoTableModel(List<Apadrinamiento> apadrinamientos) {
			this.apadrinamientos = apadrinamientos;
		}

		@Override
		public int getRowCount() {
			return apadrinamientos.size();
		}

		@Override
		public int getColumnCount() {
			return COLUMNAS.length;
		}

		@Override
		public String getColumnName(int column) {
			return COLUMNAS[column];
		}

		@Override
		public Object getValueAt(int rowIndex, int columnIndex) {
			Apadrinamiento ap = apadrinamientos.get(rowIndex);
			Animal animal = ap.getAnimal();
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

	private void estilizarTabla(JTable tabla) {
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

		tabla.addMouseMotionListener(new MouseMotionAdapter() {
			@Override
			public void mouseMoved(MouseEvent e) {
				int columna = tabla.columnAtPoint(e.getPoint());
				tabla.setCursor(columna >= 0 ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
				tabla.repaint();
			}
		});
	}

	private JScrollPane crearScrollTabla(JTable tabla) {
		JScrollPane scroll = new JScrollPane(tabla);
		scroll.setBackground(FONDO_TARJETA);
		scroll.getViewport().setBackground(FONDO_TARJETA);
		scroll.setBorder(BorderFactory.createLineBorder(BORDE_SUAVE, 1));
		return scroll;
	}

	private DefaultTableCellRenderer crearRendererBoton(String texto, Color normal, Color hover) {
		return new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				JPanel contenedor = new JPanel(new BorderLayout());
				contenedor.setBorder(BorderFactory.createEmptyBorder(5, 6, 5, 6));
				contenedor.setBackground(isSelected ? SELECCION_TABLA : FONDO_TARJETA);

				boolean sobreCelda = false;
				Point posicion = table.getMousePosition();
				if (posicion != null) {
					sobreCelda = table.rowAtPoint(posicion) == row && table.columnAtPoint(posicion) == column;
				}

				JButton boton = new JButton(texto);
				boton.setFont(FUENTE_BOTON);
				boton.setForeground(Color.WHITE);
				boton.setBackground(sobreCelda ? hover : normal);
				boton.setOpaque(true);
				boton.setBorderPainted(false);
				boton.setFocusPainted(false);
				boton.setMargin(new Insets(6, 10, 6, 10));
				contenedor.add(boton, BorderLayout.CENTER);
				return contenedor;
			}
		};
	}

	private static class HistorialAdopcionTableModel extends AbstractTableModel {
		private static final long serialVersionUID = 1L;
		private static final String[] COLUMNAS = {
				"ID", "Animal", "Especie", "Raza", "Fecha de Adopción", "Estado", "Detalles"
		};
		private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
		private final List<SolicitudAdopcion> adopciones;

		HistorialAdopcionTableModel(List<SolicitudAdopcion> adopciones) {
			this.adopciones = adopciones;
		}

		@Override
		public int getRowCount() {
			return adopciones.size();
		}

		@Override
		public int getColumnCount() {
			return COLUMNAS.length;
		}

		@Override
		public String getColumnName(int column) {
			return COLUMNAS[column];
		}

		@Override
		public Object getValueAt(int rowIndex, int columnIndex) {
			SolicitudAdopcion s = adopciones.get(rowIndex);
			Animal a = s.getAnimal();
			switch (columnIndex) {
			case 0:
				return s.getId();
			case 1:
				return (a != null) ? a.getNombre() : "Sin asignar";
			case 2:
				return (a != null && a.getEspecie() != null) ? a.getEspecie() : "Sin asignar";
			case 3:
				return (a != null) ? a.getRaza() : "Sin asignar";
			case 4:
				return (s.getFechaSolicitud() != null) ? s.getFechaSolicitud().format(formatoFecha) : "Sin fecha";
			case 5:
				return s.getEstado();
			case 6:
				return "";
			default:
				return null;
			}
		}
	}

	private DefaultTableCellRenderer crearRendererEstadoSolicitud() {
		return new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				JLabel etiqueta = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				etiqueta.setHorizontalAlignment(SwingConstants.CENTER);
				etiqueta.setFont(FUENTE_BOTON);
				String texto = value == null ? "" : value.toString().replace('_', ' ').toUpperCase();
				etiqueta.setText(texto);
				etiqueta.setOpaque(true);
				if (value instanceof EstadoSolicitud) {
					EstadoSolicitud estado = (EstadoSolicitud) value;
					if (estado == EstadoSolicitud.APROBADA) {
						etiqueta.setBackground(new Color(0xDC, 0xFC, 0xE7));
						etiqueta.setForeground(new Color(0x16, 0x65, 0x34));
					} else if (estado == EstadoSolicitud.RECHAZADA) {
						etiqueta.setBackground(new Color(0xFE, 0xE2, 0xE2));
						etiqueta.setForeground(new Color(0x99, 0x1B, 0x1B));
					} else {
						etiqueta.setBackground(new Color(0xFE, 0xF9, 0xC3));
						etiqueta.setForeground(new Color(0x85, 0x4D, 0x0E));
					}
				}
				return etiqueta;
			}
		};
	}

	private DefaultTableCellRenderer crearRendererEstadoCita() {
		return new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				JLabel etiqueta = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				etiqueta.setHorizontalAlignment(SwingConstants.CENTER);
				etiqueta.setFont(FUENTE_BOTON);
				String texto = value == null ? "" : value.toString().replace('_', ' ').toUpperCase();
				etiqueta.setText(texto);
				etiqueta.setOpaque(true);
				if (value instanceof EstadoCita) {
					EstadoCita estado = (EstadoCita) value;
					if (estado == EstadoCita.ATENDIDA) {
						etiqueta.setBackground(new Color(0xDC, 0xFC, 0xE7));
						etiqueta.setForeground(new Color(0x16, 0x65, 0x34));
					} else if (estado == EstadoCita.CANCELADA) {
						etiqueta.setBackground(new Color(0xFE, 0xE2, 0xE2));
						etiqueta.setForeground(new Color(0x99, 0x1B, 0x1B));
					} else {
						etiqueta.setBackground(new Color(0xFE, 0xF9, 0xC3));
						etiqueta.setForeground(new Color(0x85, 0x4D, 0x0E));
					}
				}
				return etiqueta;
			}
		};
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
			setFont(FUENTE_BOTON);
			setForeground(Color.WHITE);
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			setFocusPainted(false);
			setBorderPainted(false);
			setContentAreaFilled(false);
			setOpaque(false);
			setMargin(new Insets(8, 14, 8, 14));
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

	private class TarjetaKPI extends JPanel {
		private static final long serialVersionUID = 1L;

		TarjetaKPI() {
			setOpaque(false);
			setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
			setPreferredSize(new Dimension(0, 52));
			setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(FONDO_TARJETA);
			g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
			g2.setColor(BORDE_SUAVE);
			g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
			g2.dispose();
			super.paintComponent(g);
		}
	}

	public static void main(String[] args) {
		new GestorBD().inicializarSiNoExiste();
		Usuario usuarioPrueba = new Usuario("00000000T", "usuario", "Prueba", "usuario@refugio.es", "600000000");
		PantallaUsuario ventana = new PantallaUsuario(usuarioPrueba);
		ventana.setVisible(true);
	}
}