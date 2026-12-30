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
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;

import es.deusto.ingenieria.g23.domain.Acogida;
import es.deusto.ingenieria.g23.domain.Administrador;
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
import es.deusto.ingenieria.g23.db.GestorBD;

public class PantallaAdministracion extends JFrame {

	//IAG (herramienta: GitHub Copilot)
	private static final Color FONDO_GENERAL = new Color(0xF4, 0xF6, 0xF8);
	private static final Color FONDO_TARJETA = Color.WHITE;
	private static final Color COLOR_PRIMARIO = new Color(0x2D, 0x6A, 0x4F);
	private static final Color COLOR_PRIMARIO_HOVER = new Color(0x40, 0x91, 0x6C);
	private static final Color TEXTO_PRINCIPAL = new Color(0x1E, 0x29, 0x3B);
	private static final Color TEXTO_SECUNDARIO = new Color(0x64, 0x74, 0x8B);
	private static final Color BORDE_SUAVE = new Color(0xE2, 0xE8, 0xF0);
	private static final Color BOTON_EDITAR = new Color(0x34, 0x49, 0x5E);
	private static final Color BOTON_EDITAR_HOVER = new Color(0x2C, 0x3E, 0x50);
	private static final Color BOTON_ELIMINAR = new Color(0xE6, 0x39, 0x46);
	private static final Color BOTON_ELIMINAR_HOVER = new Color(0xC1, 0x12, 0x1F);
	private static final Color BOTON_DETALLES = new Color(0x1B, 0x43, 0x32);
	private static final Color BOTON_DETALLES_HOVER = new Color(0x40, 0x91, 0x6C);
	private static final Color SELECCION_TABLA = new Color(0xE8, 0xF5, 0xE9);
	private static final Color DIALOGO_FONDO = Color.WHITE;
	private static final Color DIALOGO_TEXTO = new Color(0x47, 0x55, 0x69);
	private static final Color DIALOGO_CANCELAR = new Color(0xE2, 0xE8, 0xF0);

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

	private static final Font FUENTE_TITULO = crearFuente(Font.BOLD, 20);
	private static final Font FUENTE_TABS = crearFuente(Font.BOLD, 13);
	private static final Font FUENTE_ENCABEZADO_TABLA = crearFuente(Font.BOLD, 13);
	private static final Font FUENTE_CONTENIDO = crearFuente(Font.PLAIN, 13);
	private static final Font FUENTE_BOTON = crearFuente(Font.BOLD, 13);

	private static final long serialVersionUID = 1L;
	private Persona adminActual;
	private transient GestorBD gestorBD;
	private transient List<Animal> listaAnimales;
	private AnimalTableModel modeloAnimales;
	private JTable tablaAnimales;
	private transient List<SolicitudAdopcion> listaSolicitudes;
	private SolicitudTableModel modeloSolicitudes;
	private JTable tablaSolicitudes;
	private transient List<CitaAgenda> listaCitas;
	private CitaTableModel modeloCitas;
	private JTable tablaCitas;

	//IAG (herramienta: GitHub Copilot)
	private final transient java.util.Map<String, JLabel> etiquetasKPI = new java.util.LinkedHashMap<>();
	private transient TableRowSorter<AnimalTableModel> filtroAnimales;
	private JTextField campoBusquedaAnimales;
	private JComboBox<String> filtroEstadoAnimales;

	
	private JLabel lblResumenApadrinamientos;
	private ApadrinamientoTableModel modeloApadrinamientos;
	private JTable tablaApadrinamientos;
	private List<Apadrinamiento> listaApadrinamientos;
	
	private List<Acogida> listaAcogidas;
	private AcogidaTableModel modeloAcogidas;
	private JTable tablaAcogidas;
	private JLabel lblResumenAcogidas;
	
	//IAG (herramienta: GitHub Copilot)
	@SuppressWarnings("this-escape")
	public PantallaAdministracion(Persona usuario) {
		if (!(usuario instanceof Administrador)) {
			JOptionPane.showMessageDialog(null,
					"Acceso denegado. Esta vista es exclusiva para administradores.",
					"Error de permisos", JOptionPane.ERROR_MESSAGE);
			return;
		}

		this.adminActual = usuario;
		this.gestorBD = new GestorBD();
		this.listaAnimales = gestorBD.getAnimales();
		this.listaSolicitudes = gestorBD.getSolicitudes();
		this.listaCitas = gestorBD.getCitas();
		this.listaApadrinamientos = gestorBD.getApadrinamientos();
		this.listaAcogidas = gestorBD.getAcogidas();

		setTitle("Panel de Administración - Usuario: " + adminActual.getNombre());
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
		contenido.add(crearPanelAnimalesDashboard(), "ANIMALES");
		contenido.add(crearPanelAdopciones(), "SOLICITUDES");
		contenido.add(crearPanelAgenda(), "CITAS");
		contenido.add(new PanelInventario(), "INVENTARIO");
		contenido.add(crearPanelApadrinamientos(), "APADRINAMIENTOS");
		contenido.add(crearPanelAcogidas(), "ACOGIDAS");

		java.util.List<BotonRedondeado> botonesNav = new java.util.ArrayList<>();
		for (Component c : sidebar.getComponents()) {
			if (c instanceof JPanel) {
				for (Component cc : ((JPanel) c).getComponents()) {
					if (cc instanceof BotonRedondeado) {
						botonesNav.add((BotonRedondeado) cc);
					}
				}
			}
		}

		activarNavegacion(sidebar, botonesNav, cardLayout, contenido);
		add(sidebar, BorderLayout.WEST);
		add(contenido, BorderLayout.CENTER);
		actualizarResumenKPIs();
	}

	//IAG (herramienta: GitHub Copilot)
	private JPanel crearSidebar() {
		JPanel sidebar = new JPanel(new BorderLayout());
		sidebar.setPreferredSize(new Dimension(230, 0));
		sidebar.setMinimumSize(new Dimension(230, 0));
		sidebar.setBackground(new Color(0x1B, 0x43, 0x32));
		sidebar.setBorder(BorderFactory.createEmptyBorder(24, 18, 18, 18));

		JPanel encabezado = new JPanel(new BorderLayout(0, 4));
		encabezado.setOpaque(false);
		encabezado.setBorder(BorderFactory.createEmptyBorder(0, 8, 20, 8));
		JLabel titulo = new JLabel("PANEL ADMIN");
		titulo.setFont(crearFuente(Font.BOLD, 18));
		titulo.setForeground(Color.WHITE);
		JLabel subtitulo = new JLabel("Refugio de Animales");
		subtitulo.setFont(FUENTE_CONTENIDO);
		subtitulo.setForeground(new Color(0xB7, 0xE4, 0xC7));
		encabezado.add(titulo, BorderLayout.NORTH);
		encabezado.add(subtitulo, BorderLayout.CENTER);
		sidebar.add(encabezado, BorderLayout.NORTH);

		JPanel navegacion = new JPanel();
		navegacion.setLayout(new GridLayout(6, 1, 0, 8));
		navegacion.setOpaque(false);
		navegacion.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

		BotonRedondeado btnAnimales = new BotonRedondeado("Gestión de Animales", new Color(0x2D, 0x6A, 0x4F), new Color(0x40, 0x91, 0x6C), 10);
		BotonRedondeado btnSolicitudes = new BotonRedondeado("Solicitudes de Adopción", new Color(0x1B, 0x43, 0x32), new Color(0x40, 0x91, 0x6C), 10);
		BotonRedondeado btnCitas = new BotonRedondeado("Agenda de Citas", new Color(0x1B, 0x43, 0x32), new Color(0x40, 0x91, 0x6C), 10);
		BotonRedondeado btnInventario = new BotonRedondeado("Inventario", new Color(0x1B, 0x43, 0x32), new Color(0x40, 0x91, 0x6C), 10);
		BotonRedondeado btnApadrinamientos = new BotonRedondeado("Apadrinamientos", new Color(0x1B, 0x43, 0x32), new Color(0x40, 0x91, 0x6C), 10);
		BotonRedondeado btnAcogidas = new BotonRedondeado("Acogidas", new Color(0x1B, 0x43, 0x32), new Color(0x40, 0x91, 0x6C), 10);
		btnAnimales.setHorizontalAlignment(SwingConstants.LEFT);
		btnSolicitudes.setHorizontalAlignment(SwingConstants.LEFT);
		btnCitas.setHorizontalAlignment(SwingConstants.LEFT);
		btnInventario.setHorizontalAlignment(SwingConstants.LEFT);
		btnApadrinamientos.setHorizontalAlignment(SwingConstants.LEFT);
		btnAcogidas.setHorizontalAlignment(SwingConstants.LEFT);
		btnAnimales.setName("ANIMALES");
		btnSolicitudes.setName("SOLICITUDES");
		btnCitas.setName("CITAS");
		btnInventario.setName("INVENTARIO");
		btnApadrinamientos.setName("APADRINAMIENTOS");
		btnAcogidas.setName("ACOGIDAS");
		navegacion.add(btnAnimales);
		navegacion.add(btnSolicitudes);
		navegacion.add(btnCitas);
		navegacion.add(btnInventario);
		navegacion.add(btnApadrinamientos);
		navegacion.add(btnAcogidas);
		sidebar.add(navegacion, BorderLayout.CENTER);

		JLabel usuario = new JLabel("Usuario: " + adminActual.getNombre());
		usuario.setForeground(new Color(0xB7, 0xE4, 0xC7));
		usuario.setFont(FUENTE_CONTENIDO);
		usuario.setBorder(BorderFactory.createEmptyBorder(14, 8, 4, 8));
		sidebar.add(usuario, BorderLayout.SOUTH);
		return sidebar;
	}

	//IAG (herramienta: GitHub Copilot)
	private void activarNavegacion(JPanel sidebar, java.util.List<BotonRedondeado> botones,
			CardLayout cardLayout, JPanel contenido) {
		for (BotonRedondeado boton : botones) {
			boton.addActionListener(e -> {
				for (BotonRedondeado nav : botones) {
					nav.setBackground(new Color(0x1B, 0x43, 0x32));
				}
				boton.setBackground(new Color(0x2D, 0x6A, 0x4F));
				cardLayout.show(contenido, boton.getName());
			});
		}
	}


	// Formulario con JOptionPane para dar de alta un nuevo animal
	private void nuevoAnimal() {
		String idGenerado = Animal.generarSiguienteId(listaAnimales);
		JTextField txtId = new JTextField(idGenerado);
		txtId.setEditable(false);
		txtId.setEnabled(false);

		JTextField txtNombre = new JTextField();
		JComboBox<Especie> comboEspecie = new JComboBox<>(Especie.values());
		JTextField txtRaza = new JTextField();
		JTextField txtFechaNac = new JTextField(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
		JComboBox<EstadoAnimal> comboEstado = new JComboBox<>(EstadoAnimal.values());

		JTextArea txtDescripcion = new JTextArea(3, 20);
		txtDescripcion.setLineWrap(true);
		txtDescripcion.setWrapStyleWord(true);
		JScrollPane scrollDescripcion = new JScrollPane(txtDescripcion);

		final java.io.File[] fotoSeleccionada = new java.io.File[1];
		JTextField txtRutaFoto = new JTextField();
		txtRutaFoto.setEditable(false);
		JButton btnElegirFoto = new JButton("Seleccionar foto...");
		btnElegirFoto.addActionListener(e -> {
			javax.swing.JFileChooser chooser = new javax.swing.JFileChooser("resources/images");
			chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
					"Imágenes (png, jpg, jpeg, gif)", "png", "jpg", "jpeg", "gif"));
			if (chooser.showOpenDialog(this) == javax.swing.JFileChooser.APPROVE_OPTION) {
				fotoSeleccionada[0] = chooser.getSelectedFile();
				txtRutaFoto.setText(fotoSeleccionada[0].getName());
			}
		});

		JPanel panelFoto = new JPanel(new BorderLayout(5, 0));
		panelFoto.add(txtRutaFoto, BorderLayout.CENTER);
		panelFoto.add(btnElegirFoto, BorderLayout.EAST);

		JComponent[] campos = new JComponent[] {
				new JLabel("ID del Animal (automático):"), txtId,
				new JLabel("Nombre:"), txtNombre,
				new JLabel("Especie:"), comboEspecie,
				new JLabel("Raza:"), txtRaza,
				new JLabel("Fecha de nacimiento (dd/MM/yyyy):"), crearPanelFechaNacimiento(txtFechaNac),
				new JLabel("Estado:"), comboEstado,
				new JLabel("Descripción:"), scrollDescripcion,
				new JLabel("Foto principal:"), panelFoto
		};

		int opcion = mostrarDialogoAnimalFlat(campos, "Nuevo Animal");

		if (opcion == JOptionPane.OK_OPTION) {
			if (txtNombre.getText().trim().isEmpty()) {
				JOptionPane.showMessageDialog(this, "El Nombre es obligatorio",
						"Datos incompletos", JOptionPane.ERROR_MESSAGE);
				return;
			}

			LocalDate fechaNac = parsearFechaNacimiento(txtFechaNac.getText());
			if (fechaNac == null) {
				return;
			}

			String idFinal = Animal.generarSiguienteId(listaAnimales);
			Especie especieSeleccionada = (Especie) comboEspecie.getSelectedItem();
			EstadoAnimal estadoSeleccionado = (EstadoAnimal) comboEstado.getSelectedItem();

			Animal nuevo = new Animal(
					idFinal,
					txtNombre.getText().trim(),
					especieSeleccionada,
					txtRaza.getText().trim(),
					fechaNac,
					estadoSeleccionado
			);

			String descTexto = txtDescripcion.getText().trim();
			if (!descTexto.isEmpty()) {
				nuevo.setDescripcion(descTexto);
			}

			if (fotoSeleccionada[0] != null && fotoSeleccionada[0].exists()) {
				guardarFotoConCodigo(fotoSeleccionada[0], idFinal);
			}

			nuevo.cargarFotosAutomaticamente();

			if (gestorBD.insertarAnimal(nuevo, null)) {
				listaAnimales.add(nuevo);
				modeloAnimales.fireTableDataChanged();
				actualizarResumenKPIs();
				PantallaCatalogo.refrescarCatalogoSiAbierto();
			} else {
				JOptionPane.showMessageDialog(this, "Error al guardar el animal en la base de datos.",
						"Error de BBDD", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	//IAG (herramienta: Antigravity)
	//ADAPTADO (eliminación previa de fotos antiguas con el mismo código antes de copiar la nueva)
	private void guardarFotoConCodigo(java.io.File origen, String codigoAnimal) {
		String nombreOrig = origen.getName();
		int punto = nombreOrig.lastIndexOf('.');
		String ext = (punto >= 0) ? nombreOrig.substring(punto).toLowerCase() : ".png";

		java.io.File carpeta = new java.io.File("resources/images");
		if (!carpeta.exists()) {
			carpeta.mkdirs();
		}

		java.io.File destino = new java.io.File(carpeta, codigoAnimal + ext);
		java.util.regex.Pattern patron = java.util.regex.Pattern.compile(
				"^" + java.util.regex.Pattern.quote(codigoAnimal.trim()) + "(?:[_-]?\\d{1,2})?\\.(?:png|jpe?g|gif)$",
				java.util.regex.Pattern.CASE_INSENSITIVE);
		java.io.File[] existentes = carpeta.listFiles();
		if (existentes != null) {
			for (java.io.File f : existentes) {
				if (f.isFile() && patron.matcher(f.getName()).matches() && !f.toPath().toAbsolutePath().normalize().equals(origen.toPath().toAbsolutePath().normalize())) {
					f.delete();
				}
			}
		}
		try {
			if (!origen.toPath().toAbsolutePath().normalize().equals(destino.toPath().toAbsolutePath().normalize())) {
				java.nio.file.Files.copy(
						origen.toPath(),
						destino.toPath(),
						java.nio.file.StandardCopyOption.REPLACE_EXISTING
				);
			}
		} catch (java.io.IOException ex) {
			JOptionPane.showMessageDialog(
					this,
					"No se ha podido copiar la foto: " + ex.getMessage(),
					"Aviso",
					JOptionPane.WARNING_MESSAGE
			);
		}
	}

	//IAG (herramienta: Antigravity)
	//SIN CAMBIOS
	private JPanel crearPanelFechaNacimiento(JTextField txtFechaNac) {
		JPanel panelFecha = new JPanel(new BorderLayout(5, 0));
		JButton btnCalendario = new JButton("Calendario");
		btnCalendario.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnCalendario.addActionListener(e -> mostrarSelectorFecha(btnCalendario, txtFechaNac));
		panelFecha.add(txtFechaNac, BorderLayout.CENTER);
		panelFecha.add(btnCalendario, BorderLayout.EAST);
		return panelFecha;
	}

	private void mostrarSelectorFecha(Component origen, JTextField txtFechaNac) {
		LocalDate hoy = LocalDate.now();
		LocalDate inicial = hoy;
		String textoActual = txtFechaNac.getText().trim();
		for (DateTimeFormatter fmt : new DateTimeFormatter[] {
				DateTimeFormatter.ofPattern("dd/MM/yyyy"), DateTimeFormatter.ISO_LOCAL_DATE }) {
			try {
				LocalDate parsed = LocalDate.parse(textoActual, fmt);
				if (!parsed.isAfter(hoy)) {
					inicial = parsed;
				}
				break;
			} catch (java.time.format.DateTimeParseException ignored) {
			}
		}

		java.awt.Window ventanaPadre = javax.swing.SwingUtilities.getWindowAncestor(origen);
		JDialog dialogo = new JDialog(ventanaPadre, "Seleccionar fecha", java.awt.Dialog.ModalityType.APPLICATION_MODAL);
		dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		dialogo.setResizable(false);

		JPanel contenedor = new JPanel(new BorderLayout(0, 10));
		contenedor.setBackground(DIALOGO_FONDO);
		contenedor.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

		String[] meses = {
				"Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
				"Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
		};
		JComboBox<String> comboMes = new JComboBox<>(meses);
		comboMes.setFont(FUENTE_CONTENIDO);
		comboMes.setSelectedIndex(inicial.getMonthValue() - 1);

		Integer[] anios = new Integer[41];
		for (int i = 0; i < anios.length; i++) {
			anios[i] = hoy.getYear() - i;
		}
		JComboBox<Integer> comboAnio = new JComboBox<>(anios);
		comboAnio.setFont(FUENTE_CONTENIDO);
		comboAnio.setSelectedItem(inicial.getYear());

		JButton btnAnt = new JButton("<");
		JButton btnSig = new JButton(">");
		for (JButton b : new JButton[] { btnAnt, btnSig }) {
			b.setFont(FUENTE_BOTON);
			b.setBackground(DIALOGO_CANCELAR);
			b.setForeground(TEXTO_PRINCIPAL);
			b.setFocusPainted(false);
			b.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
			b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		}

		JPanel barraSuperior = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
		barraSuperior.setBackground(DIALOGO_FONDO);
		barraSuperior.add(btnAnt);
		barraSuperior.add(comboMes);
		barraSuperior.add(comboAnio);
		barraSuperior.add(btnSig);

		JPanel panelDias = new JPanel(new GridLayout(0, 7, 4, 4));
		panelDias.setBackground(DIALOGO_FONDO);

		final LocalDate fechaSeleccionada = inicial;
		final Runnable[] refrescar = new Runnable[1];
		refrescar[0] = () -> {
			panelDias.removeAll();
			String[] cabeceras = { "L", "M", "X", "J", "V", "S", "D" };
			for (String cab : cabeceras) {
				JLabel lbl = new JLabel(cab, SwingConstants.CENTER);
				lbl.setFont(FUENTE_ENCABEZADO_TABLA);
				lbl.setForeground(TEXTO_SECUNDARIO);
				panelDias.add(lbl);
			}

			int mes = comboMes.getSelectedIndex() + 1;
			int anio = (Integer) comboAnio.getSelectedItem();
			java.time.YearMonth ym = java.time.YearMonth.of(anio, mes);
			int primerDiaSemana = ym.atDay(1).getDayOfWeek().getValue();
			for (int i = 1; i < primerDiaSemana; i++) {
				panelDias.add(new JLabel(""));
			}

			for (int dia = 1; dia <= ym.lengthOfMonth(); dia++) {
				LocalDate fecha = ym.atDay(dia);
				JButton btnDia = new JButton(String.valueOf(dia));
				btnDia.setFont(FUENTE_CONTENIDO);
				btnDia.setFocusPainted(false);
				btnDia.setMargin(new Insets(4, 6, 4, 6));
				btnDia.setOpaque(true);
				btnDia.setBorder(BorderFactory.createLineBorder(BORDE_SUAVE));

				if (fecha.isAfter(hoy)) {
					btnDia.setEnabled(false);
					btnDia.setBackground(FONDO_GENERAL);
					btnDia.setForeground(TEXTO_SECUNDARIO);
				} else {
					btnDia.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
					if (fecha.equals(fechaSeleccionada)) {
						btnDia.setBackground(COLOR_PRIMARIO);
						btnDia.setForeground(Color.WHITE);
					} else {
						btnDia.setBackground(FONDO_TARJETA);
						btnDia.setForeground(TEXTO_PRINCIPAL);
					}
					btnDia.addActionListener(ev -> {
						txtFechaNac.setText(fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
						dialogo.dispose();
					});
				}
				panelDias.add(btnDia);
			}

			panelDias.revalidate();
			panelDias.repaint();
			dialogo.pack();
		};

		comboMes.addActionListener(ev -> refrescar[0].run());
		comboAnio.addActionListener(ev -> refrescar[0].run());
		btnAnt.addActionListener(ev -> {
			int mesIdx = comboMes.getSelectedIndex();
			int anioIdx = comboAnio.getSelectedIndex();
			if (mesIdx > 0) {
				comboMes.setSelectedIndex(mesIdx - 1);
			} else if (anioIdx + 1 < comboAnio.getItemCount()) {
				comboAnio.setSelectedIndex(anioIdx + 1);
				comboMes.setSelectedIndex(11);
			}
		});
		btnSig.addActionListener(ev -> {
			int mesIdx = comboMes.getSelectedIndex();
			int anioIdx = comboAnio.getSelectedIndex();
			if (mesIdx < 11) {
				comboMes.setSelectedIndex(mesIdx + 1);
			} else if (anioIdx > 0) {
				comboAnio.setSelectedIndex(anioIdx - 1);
				comboMes.setSelectedIndex(0);
			}
		});

		contenedor.add(barraSuperior, BorderLayout.NORTH);
		contenedor.add(panelDias, BorderLayout.CENTER);
		dialogo.setContentPane(contenedor);
		refrescar[0].run();
		dialogo.setLocationRelativeTo(ventanaPadre != null ? ventanaPadre : this);
		dialogo.setVisible(true);
	}
	private LocalDate parsearFechaNacimiento(String texto) {
		String limpio = (texto == null) ? "" : texto.trim();
		LocalDate fecha = null;
		DateTimeFormatter[] formatos = new DateTimeFormatter[] {
				DateTimeFormatter.ofPattern("dd/MM/yyyy"),
				DateTimeFormatter.ISO_LOCAL_DATE
		};
		for (DateTimeFormatter fmt : formatos) {
			try {
				fecha = LocalDate.parse(limpio, fmt);
				break;
			} catch (java.time.format.DateTimeParseException ignored) {
			}
		}
		if (fecha == null) {
			JOptionPane.showMessageDialog(this,
					"Formato de fecha no válido. Usa dd/MM/yyyy (ej: 15/03/2021).",
					"Fecha incorrecta", JOptionPane.ERROR_MESSAGE);
			return null;
		}
		if (fecha.isAfter(LocalDate.now())) {
			JOptionPane.showMessageDialog(this,
					"La fecha de nacimiento no puede ser posterior a hoy.",
					"Fecha incorrecta", JOptionPane.ERROR_MESSAGE);
			return null;
		}
		return fecha;
	}

	// Modificar los datos del animal seleccionado en la tabla
	private void editarAnimal(int fila) {
		Animal seleccionado = listaAnimales.get(fila);

		JTextField txtNombre = new JTextField(seleccionado.getNombre());
		JComboBox<Especie> comboEspecie = new JComboBox<>(Especie.values());
		comboEspecie.setSelectedItem(seleccionado.getEspecie());
		JTextField txtRaza = new JTextField(seleccionado.getRaza());
		String fechaInicial = (seleccionado.getFechaNacimiento() != null)
				? seleccionado.getFechaNacimiento().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
				: LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		JTextField txtFechaNac = new JTextField(fechaInicial);
		JComboBox<EstadoAnimal> comboEstado = new JComboBox<>(EstadoAnimal.values());
		comboEstado.setSelectedItem(seleccionado.getEstado());

		final java.io.File[] fotoSeleccionada = new java.io.File[1];
		JTextField txtRutaFoto = new JTextField("Sin cambios");
		txtRutaFoto.setEditable(false);
		JButton btnElegirFoto = new JButton("Seleccionar foto...");
		btnElegirFoto.addActionListener(e -> {
			javax.swing.JFileChooser chooser = new javax.swing.JFileChooser("resources/images");
			chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
					"Imágenes (png, jpg, jpeg, gif)", "png", "jpg", "jpeg", "gif"));
			if (chooser.showOpenDialog(this) == javax.swing.JFileChooser.APPROVE_OPTION) {
				fotoSeleccionada[0] = chooser.getSelectedFile();
				txtRutaFoto.setText(fotoSeleccionada[0].getName());
			}
		});
		JPanel panelFoto = new JPanel(new BorderLayout(5, 0));
		panelFoto.add(txtRutaFoto, BorderLayout.CENTER);
		panelFoto.add(btnElegirFoto, BorderLayout.EAST);

		JComponent[] campos = new JComponent[] {
				new JLabel("Nombre:"), txtNombre,
				new JLabel("Especie:"), comboEspecie,
				new JLabel("Raza:"), txtRaza,
				new JLabel("Fecha de nacimiento (dd/MM/yyyy):"), crearPanelFechaNacimiento(txtFechaNac),
				new JLabel("Estado:"), comboEstado,
				new JLabel("Foto principal (opcional):"), panelFoto
		};

		int opcion = mostrarDialogoAnimalFlat(campos, "Editar Animal (" + seleccionado.getId() + ")");

		if (opcion == JOptionPane.OK_OPTION) {
			if (txtNombre.getText().trim().isEmpty()) {
				JOptionPane.showMessageDialog(this, "El nombre no puede quedar vacío",
						"Error de validación", JOptionPane.ERROR_MESSAGE);
				return;
			}

			LocalDate fechaNac = parsearFechaNacimiento(txtFechaNac.getText());
			if (fechaNac == null) {
				return;
			}

			seleccionado.setNombre(txtNombre.getText().trim());
			seleccionado.setEspecie((Especie) comboEspecie.getSelectedItem());
			seleccionado.setRaza(txtRaza.getText().trim());
			seleccionado.setFechaNacimiento(fechaNac);
			seleccionado.setEstado((EstadoAnimal) comboEstado.getSelectedItem());

			if (fotoSeleccionada[0] != null && fotoSeleccionada[0].exists()) {
				guardarFotoConCodigo(fotoSeleccionada[0], seleccionado.getId());
				seleccionado.cargarFotosAutomaticamente();
			}

			if (gestorBD.modificarAnimal(seleccionado, null)) {
				modeloAnimales.fireTableDataChanged();
				actualizarResumenKPIs();
				PantallaCatalogo.refrescarCatalogoSiAbierto();
			} else {
				JOptionPane.showMessageDialog(this, "Error al actualizar el animal en la base de datos.",
						"Error de BBDD", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Elimina el animal seleccionado con previa confirmación
	private void eliminarAnimal(int fila) {
		Animal seleccionado = listaAnimales.get(fila);
		int confirmacion = JOptionPane.showConfirmDialog(
				this,
				"¿Seguro que quieres eliminar a " + seleccionado.getNombre() + " (" + seleccionado.getId() + ")?",
				"Confirmar borrado",
				JOptionPane.YES_NO_OPTION,
				JOptionPane.QUESTION_MESSAGE
		);

		if (confirmacion == JOptionPane.YES_OPTION) {
			if (gestorBD.borrarAnimal(seleccionado.getId())) {
				listaAnimales.remove(fila);
				modeloAnimales.fireTableDataChanged();
				actualizarResumenKPIs();
				PantallaCatalogo.refrescarCatalogoSiAbierto();

				// Refrescamos solicitudes y citas por si había registros en cascada de este animal
				listaSolicitudes.clear();
				listaSolicitudes.addAll(gestorBD.getSolicitudes());
				modeloSolicitudes.fireTableDataChanged();

				listaCitas.clear();
				listaCitas.addAll(gestorBD.getCitas());
				modeloCitas.fireTableDataChanged();
			} else {
				JOptionPane.showMessageDialog(this, "Error al eliminar el animal de la base de datos.",
						"Error de BBDD", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	//IAG (herramienta: GitHub Copilot)
	private JPanel crearPanelAdopciones() {
		JPanel panel = new JPanel(new BorderLayout(0, 12));
		panel.setBackground(FONDO_TARJETA);
		panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

		modeloSolicitudes = new SolicitudTableModel(listaSolicitudes) {
			private static final long serialVersionUID = 1L;

			@Override
			public int getColumnCount() {
				return super.getColumnCount() + 1;
			}

			@Override
			public String getColumnName(int column) {
				if (column == super.getColumnCount()) {
					return "Eliminar Solicitud";
				}
				return super.getColumnName(column);
			}

			@Override
			public Object getValueAt(int rowIndex, int columnIndex) {
				if (columnIndex == super.getColumnCount()) {
					return "";
				}
				return super.getValueAt(rowIndex, columnIndex);
			}
		};

		tablaSolicitudes = new JTable(modeloSolicitudes);
		tablaSolicitudes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaSolicitudes.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		tablaSolicitudes.getColumnModel().getColumn(0).setPreferredWidth(60);
		tablaSolicitudes.getColumnModel().getColumn(4).setCellRenderer(crearRendererEstadoSolicitud());
		tablaSolicitudes.getColumnModel().getColumn(5).setHeaderValue("Gestionar");
		tablaSolicitudes.getColumnModel().getColumn(5).setMinWidth(60);
		tablaSolicitudes.getColumnModel().getColumn(5).setMaxWidth(65);
		tablaSolicitudes.getColumnModel().getColumn(5).setPreferredWidth(60);
		tablaSolicitudes.getColumnModel().getColumn(6).setHeaderValue("Borrar");
		tablaSolicitudes.getColumnModel().getColumn(6).setMinWidth(60);
		tablaSolicitudes.getColumnModel().getColumn(6).setMaxWidth(65);
		tablaSolicitudes.getColumnModel().getColumn(6).setPreferredWidth(60);
		tablaSolicitudes.getColumnModel().getColumn(5).setCellRenderer(
				crearRendererAccionIcono(crearIconoLapiz(BOTON_EDITAR),
						new Color(0xEE, 0xF2, 0xF7), "Gestionar solicitud"));
		tablaSolicitudes.getColumnModel().getColumn(6).setCellRenderer(
				crearRendererAccionIcono(crearIconoPapelera(BOTON_ELIMINAR),
						new Color(0xFE, 0xE2, 0xE2), "Eliminar solicitud"));
		estilizarTabla(tablaSolicitudes);

		tablaSolicitudes.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {
				int columnaClic = tablaSolicitudes.columnAtPoint(e.getPoint());
				int filaClic = tablaSolicitudes.rowAtPoint(e.getPoint());
				if (columnaClic == 5 && filaClic != -1) {
					gestionarSolicitud(filaClic);
				} else if (columnaClic == 6 && filaClic != -1) {
					eliminarSolicitud(filaClic);
				}
			}
		});

		panel.add(crearScrollTabla(tablaSolicitudes), BorderLayout.CENTER);
		return panel;
	}

	//IAG (herramienta: Antigravity)
	//ADAPTADO (corregido el flujo de adopción: el animal pasa a ADOPTADO al aprobar la solicitud y vuelve a DISPONIBLE si se rechaza, revierte o elimina)
	// Abre un diálogo para aprobar, rechazar o cambiar el estado de la solicitud seleccionada
	private void gestionarSolicitud(int fila) {
		SolicitudAdopcion seleccionada = listaSolicitudes.get(fila);
		String nombreAnimal = (seleccionada.getAnimal() != null) ? seleccionada.getAnimal().getNombre() : "Sin asignar";
		String nombreSolicitante = (seleccionada.getSolicitante() != null) ? seleccionada.getSolicitante().getNombre() : "Sin asignar";
		String fechaFormateada = (seleccionada.getFechaSolicitud() != null)
				? seleccionada.getFechaSolicitud().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
				: "Sin fecha";

		JComboBox<EstadoSolicitud> comboEstado = new JComboBox<>(EstadoSolicitud.values());
		comboEstado.setSelectedItem(seleccionada.getEstado());

		JComponent[] campos = new JComponent[] {
				new JLabel("Solicitud: " + seleccionada.getId()),
				new JLabel("Solicitante: " + nombreSolicitante),
				new JLabel("Animal solicitado: " + nombreAnimal),
				new JLabel("Fecha de registro: " + fechaFormateada),
				new JLabel("Nuevo estado:"), comboEstado
		};

		int opcion = JOptionPane.showConfirmDialog(this, campos, "Gestionar Solicitud (" + seleccionada.getId() + ")",
				JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

		if (opcion == JOptionPane.OK_OPTION) {
			EstadoSolicitud estadoAnterior = seleccionada.getEstado();
			EstadoSolicitud nuevoEstado = (EstadoSolicitud) comboEstado.getSelectedItem();
			if (gestorBD.modificarEstadoSolicitud(seleccionada.getId(), nuevoEstado)) {
				seleccionada.setEstado(nuevoEstado);
				Animal animal = seleccionada.getAnimal();
				if (animal != null) {
					if (nuevoEstado == EstadoSolicitud.APROBADA) {
						animal.setEstado(EstadoAnimal.ADOPTADO);
						String dniAdoptante = (seleccionada.getSolicitante() != null)
								? seleccionada.getSolicitante().getDni()
								: null;
						gestorBD.modificarAnimal(animal, dniAdoptante);
						actualizarEstadoAnimalEnLista(animal.getId(), EstadoAnimal.ADOPTADO);
					} else if ((nuevoEstado == EstadoSolicitud.RECHAZADA || nuevoEstado == EstadoSolicitud.PENDIENTE)
							&& (estadoAnterior == EstadoSolicitud.APROBADA
									|| animal.getEstado() == EstadoAnimal.ADOPTADO)) {
						animal.setEstado(EstadoAnimal.DISPONIBLE);
						gestorBD.modificarAnimal(animal, null);
						actualizarEstadoAnimalEnLista(animal.getId(), EstadoAnimal.DISPONIBLE);
					}
				}
				modeloSolicitudes.fireTableDataChanged();
			} else {
				JOptionPane.showMessageDialog(this, "Error al actualizar la solicitud en la base de datos.",
						"Error de BBDD", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Elimina la solicitud seleccionada tras pedir confirmación
	private void eliminarSolicitud(int fila) {
		SolicitudAdopcion seleccionada = listaSolicitudes.get(fila);
		int confirmacion = JOptionPane.showConfirmDialog(
				this,
				"¿Seguro que quieres eliminar la solicitud " + seleccionada.getId() + "?",
				"Confirmar borrado",
				JOptionPane.YES_NO_OPTION,
				JOptionPane.QUESTION_MESSAGE
		);

		if (confirmacion == JOptionPane.YES_OPTION) {
			if (gestorBD.borrarSolicitud(seleccionada.getId())) {
				Animal animal = seleccionada.getAnimal();
				if (animal != null && (seleccionada.getEstado() == EstadoSolicitud.APROBADA
						|| animal.getEstado() == EstadoAnimal.ADOPTADO)) {
					animal.setEstado(EstadoAnimal.DISPONIBLE);
					gestorBD.modificarAnimal(animal, null);
					actualizarEstadoAnimalEnLista(animal.getId(), EstadoAnimal.DISPONIBLE);
				}
				listaSolicitudes.remove(fila);
				modeloSolicitudes.fireTableDataChanged();
			} else {
				JOptionPane.showMessageDialog(this, "Error al eliminar la solicitud de la base de datos.",
						"Error de BBDD", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	private void actualizarEstadoAnimalEnLista(String idAnimal, EstadoAnimal nuevoEstado) {
		if (idAnimal != null) {
			for (Animal a : listaAnimales) {
				if (idAnimal.equals(a.getId())) {
					a.setEstado(nuevoEstado);
					break;
				}
			}
		}
		if (modeloAnimales != null) {
			modeloAnimales.fireTableDataChanged();
		}
		actualizarResumenKPIs();
		PantallaCatalogo.refrescarCatalogoSiAbierto();
	}

	// Pestaña de citas
	private JPanel crearPanelAgenda() {
		JPanel panel = new JPanel(new BorderLayout(0, 12));
		panel.setBackground(FONDO_TARJETA);
		panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

		modeloCitas = new CitaTableModel(listaCitas);
		tablaCitas = new JTable(modeloCitas);
		tablaCitas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaCitas.getColumnModel().getColumn(0).setPreferredWidth(50);
		tablaCitas.getColumnModel().getColumn(1).setPreferredWidth(120);
		tablaCitas.getColumnModel().getColumn(2).setPreferredWidth(140);

		tablaCitas.getColumnModel().getColumn(6).setHeaderValue("Atender Cita");
		tablaCitas.getColumnModel().getColumn(6).setPreferredWidth(95);
		tablaCitas.getColumnModel().getColumn(6).setCellRenderer(
				crearRendererBoton("Atender", BOTON_EDITAR, BOTON_EDITAR_HOVER));
		tablaCitas.getColumnModel().getColumn(7).setHeaderValue("Cancelar Cita");
		tablaCitas.getColumnModel().getColumn(7).setPreferredWidth(95);
		tablaCitas.getColumnModel().getColumn(7).setCellRenderer(
				crearRendererBoton("Cancelar", BOTON_ELIMINAR, BOTON_ELIMINAR_HOVER));
		tablaCitas.getColumnModel().getColumn(5).setCellRenderer(crearRendererEstadoCita());

		tablaCitas.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {
				int columnaClic = tablaCitas.columnAtPoint(e.getPoint());
				int filaClic = tablaCitas.rowAtPoint(e.getPoint());
				if (columnaClic == 6 && filaClic != -1) {
					atenderCita(filaClic);
				} else if (columnaClic == 7 && filaClic != -1) {
					cancelarCita(filaClic);
				}
			}
		});

		// Conserva el resaltado específico existente para el tipo de cita.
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
				}
				return c;
			}
		});

		estilizarTabla(tablaCitas);
		panel.add(crearScrollTabla(tablaCitas), BorderLayout.CENTER);
		return panel;
	}

	private void atenderCita(int fila) {
		CitaAgenda cita = listaCitas.get(fila);
		cita.setEstado(EstadoCita.ATENDIDA);
		if (gestorBD.modificarCita(cita)) {
			modeloCitas.fireTableDataChanged();
			JOptionPane.showMessageDialog(this, "Cita " + cita.getId() + " marcada como atendida.",
					"Agenda", JOptionPane.INFORMATION_MESSAGE);
		} else {
			JOptionPane.showMessageDialog(this, "Error al actualizar la cita en la base de datos.",
					"Error de BBDD", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void cancelarCita(int fila) {
		CitaAgenda cita = listaCitas.get(fila);
		int conf = JOptionPane.showConfirmDialog(this, "¿Cancelar la cita " + cita.getId() + "?",
				"Confirmar", JOptionPane.YES_NO_OPTION);
		if (conf == JOptionPane.YES_OPTION) {
			cita.setEstado(EstadoCita.CANCELADA);
			if (gestorBD.modificarCita(cita)) {
				modeloCitas.fireTableDataChanged();
			} else {
				JOptionPane.showMessageDialog(this, "Error al cancelar la cita en la base de datos.",
						"Error de BBDD", JOptionPane.ERROR_MESSAGE);
			}
		}
	}
	
	private JPanel crearPanelApadrinamientos() {
		JPanel panel = new JPanel(new BorderLayout(0, 12));
		panel.setBackground(FONDO_TARJETA);
		panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

		JPanel cabecera = new JPanel(new BorderLayout());
		cabecera.setOpaque(false);
		JLabel titulo = new JLabel("Gestión de Apadrinamientos");
		titulo.setFont(crearFuente(Font.BOLD, 16));
		titulo.setForeground(TEXTO_PRINCIPAL);
		lblResumenApadrinamientos = new JLabel();
		lblResumenApadrinamientos.setFont(FUENTE_CONTENIDO);
		lblResumenApadrinamientos.setForeground(TEXTO_SECUNDARIO);
		cabecera.add(titulo, BorderLayout.WEST);
		cabecera.add(lblResumenApadrinamientos, BorderLayout.EAST);

		modeloApadrinamientos = new ApadrinamientoTableModel(listaApadrinamientos, true);
		tablaApadrinamientos = new JTable(modeloApadrinamientos);
		tablaApadrinamientos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaApadrinamientos.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		tablaApadrinamientos.getColumnModel().getColumn(0).setPreferredWidth(65);
		
		int colEditar = modeloApadrinamientos.getColumnaEditar();
		int colCancelar = modeloApadrinamientos.getColumnaCancelar();
		
		tablaApadrinamientos.getColumnModel().getColumn(colEditar).setMinWidth(115);
		tablaApadrinamientos.getColumnModel().getColumn(colEditar).setMaxWidth(130);
		tablaApadrinamientos.getColumnModel().getColumn(colEditar).setCellRenderer(
				crearRendererBoton("Editar cuota", BOTON_EDITAR, BOTON_EDITAR_HOVER));
		tablaApadrinamientos.getColumnModel().getColumn(colCancelar).setMinWidth(105);
		tablaApadrinamientos.getColumnModel().getColumn(colCancelar).setMaxWidth(120);
		tablaApadrinamientos.getColumnModel().getColumn(colCancelar).setCellRenderer(
				crearRendererBoton("Cancelar", BOTON_ELIMINAR, BOTON_ELIMINAR_HOVER));
		
		estilizarTabla(tablaApadrinamientos);

		tablaApadrinamientos.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int columnaClic = tablaApadrinamientos.columnAtPoint(e.getPoint());
				int filaClic = tablaApadrinamientos.rowAtPoint(e.getPoint());
				if (filaClic != -1) {
					if (columnaClic == colEditar) {
						editarCuotaApadrinamiento(filaClic);
					} else if (columnaClic == colCancelar) {
						cancelarApadrinamiento(filaClic);
					}
				}
			}
		});
		
		actualizarResumenAcogidasYApadrinamientos();
		panel.add(cabecera, BorderLayout.NORTH);
		panel.add(crearScrollTabla(tablaApadrinamientos), BorderLayout.CENTER);
		return panel;
	}
	
	
	private void editarCuotaApadrinamiento(int fila) {
		Apadrinamiento ap = listaApadrinamientos.get(fila);
		String nombreAnimal = (ap.getAnimal() != null) ? ap.getAnimal().getNombre() : "el animal";
		String nombrePadrino = (ap.getPadrino() != null) ? ap.getPadrino().getNombre() : "el padrino";
		String entrada = JOptionPane.showInputDialog(this,
				"Introduce la nueva cuota mensual (€) para " + nombreAnimal + " (Padrino: " + nombrePadrino + "):",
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
		Apadrinamiento ap = listaApadrinamientos.get(fila);
		String nombreAnimal = (ap.getAnimal() != null) ? ap.getAnimal().getNombre() : "este animal";
		String nombrePadrino = (ap.getPadrino() != null) ? ap.getPadrino().getNombre() : "el padrino";
		int conf = JOptionPane.showConfirmDialog(this,
				"¿Seguro que deseas cancelar el apadrinamiento de " + nombreAnimal + " (Padrino: " + nombrePadrino + ")?",
				"Cancelar apadrinamiento", JOptionPane.YES_NO_OPTION);
		if (conf != JOptionPane.YES_OPTION) {
			return;
		}
		if (gestorBD.borrarApadrinamiento(ap.getId())) {
			listaApadrinamientos.remove(fila);
			modeloApadrinamientos.fireTableDataChanged();
			actualizarResumenAcogidasYApadrinamientos();
			JOptionPane.showMessageDialog(this, "Apadrinamiento cancelado.",
					"Apadrinamiento cancelado", JOptionPane.INFORMATION_MESSAGE);
		} else {
			JOptionPane.showMessageDialog(this, "Error al cancelar el apadrinamiento en la base de datos.",
					"Error de BBDD", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void actualizarResumenAcogidasYApadrinamientos() {
		if (lblResumenAcogidas != null) {
			int activas = 0;
			for (Acogida a : listaAcogidas) {
				if (a.getEstado() == EstadoAnimal.EN_ACOGIDA) {
					activas++;
				}
			}
			lblResumenAcogidas.setText("Acogidas activas: " + activas + "   |   Total registradas: " + listaAcogidas.size());
		}
		if (lblResumenApadrinamientos != null) {
			double cuotaTotal = 0;
			for (Apadrinamiento ap : listaApadrinamientos) {
				cuotaTotal += ap.getCuotaMensual();
			}
			lblResumenApadrinamientos.setText(String.format(Locale.forLanguageTag("es-ES"),
					"Apadrinamientos activos: %d   |   Recaudación mensual total: %.2f €/mes",
					listaApadrinamientos.size(), cuotaTotal));
		}
	}
	
	private JPanel crearPanelAcogidas() {
		JPanel panel = new JPanel(new BorderLayout(0, 12));
		panel.setBackground(FONDO_TARJETA);
		panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

		JPanel cabecera = new JPanel(new BorderLayout());
		cabecera.setOpaque(false);
		JLabel titulo = new JLabel("Gestión de Acogidas");
		titulo.setFont(crearFuente(Font.BOLD, 16));
		titulo.setForeground(TEXTO_PRINCIPAL);
		lblResumenAcogidas = new JLabel();
		lblResumenAcogidas.setFont(FUENTE_CONTENIDO);
		lblResumenAcogidas.setForeground(TEXTO_SECUNDARIO);
		cabecera.add(titulo, BorderLayout.WEST);
		cabecera.add(lblResumenAcogidas, BorderLayout.EAST);

		modeloAcogidas = new AcogidaTableModel(listaAcogidas, true);
		tablaAcogidas = new JTable(modeloAcogidas);
		tablaAcogidas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaAcogidas.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		tablaAcogidas.getColumnModel().getColumn(0).setPreferredWidth(65);

		int colEstado = modeloAcogidas.getColumnaEstado();
		int colDetalles = modeloAcogidas.getColumnaDetalles();
		int colFinalizar = modeloAcogidas.getColumnaFinalizar();

		tablaAcogidas.getColumnModel().getColumn(colEstado).setCellRenderer(crearRendererEstadoAnimalPildora());
		tablaAcogidas.getColumnModel().getColumn(colDetalles).setMinWidth(105);
		tablaAcogidas.getColumnModel().getColumn(colDetalles).setMaxWidth(120);
		tablaAcogidas.getColumnModel().getColumn(colDetalles).setCellRenderer(
				crearRendererBoton("Detalles", BOTON_DETALLES, BOTON_DETALLES_HOVER));
		tablaAcogidas.getColumnModel().getColumn(colFinalizar).setMinWidth(105);
		tablaAcogidas.getColumnModel().getColumn(colFinalizar).setMaxWidth(120);
		tablaAcogidas.getColumnModel().getColumn(colFinalizar).setCellRenderer(
				crearRendererBoton("Finalizar", BOTON_ELIMINAR, BOTON_ELIMINAR_HOVER));
		estilizarTabla(tablaAcogidas);

		tablaAcogidas.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int columnaClic = tablaAcogidas.columnAtPoint(e.getPoint());
				int filaClic = tablaAcogidas.rowAtPoint(e.getPoint());
				if (filaClic != -1) {
					if (columnaClic == colDetalles) {
						detallesAcogida(filaClic);
					} else if (columnaClic == colFinalizar) {
						finalizarAcogida(filaClic);
					}
				}
			}
		});

		actualizarResumenAcogidas();

		panel.add(cabecera, BorderLayout.NORTH);
		panel.add(crearScrollTabla(tablaAcogidas), BorderLayout.CENTER);
		return panel;
	}

	private void detallesAcogida(int fila) {
		Acogida acogida = listaAcogidas.get(fila);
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
		Acogida seleccionada = listaAcogidas.get(fila);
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
			actualizarResumenAcogidas();
			PantallaCatalogo.refrescarCatalogoSiAbierto();
			JOptionPane.showMessageDialog(this, "Acogida finalizada correctamente para " + nombreAnimal + ".",
					"Acogida finalizada", JOptionPane.INFORMATION_MESSAGE);
		} else {
			JOptionPane.showMessageDialog(this, "Error al finalizar la acogida en la base de datos.",
					"Error de BBDD", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void actualizarResumenAcogidas() {
		if (lblResumenAcogidas != null) {
			int activas = 0;
			for (Acogida a : listaAcogidas) {
				if (a.getEstado() == EstadoAnimal.EN_ACOGIDA) {
					activas++;
				}
			}
			lblResumenAcogidas.setText("Acogidas activas: " + activas + "   |   Total registradas: " + listaAcogidas.size());
		}
	}
	
	// Se mantiene por compatibilidad si otra pantalla todavía lo invoca
	public static List<Animal> cargarAnimalesPrueba() {
		return GestorBD.cargarAnimalesPrueba();
	}

	public static void main(String[] args) {
		new GestorBD().inicializarSiNoExiste();
		Administrador adminPrueba = new Administrador("11111111A", "admin", "Principal", "admin@refugio.es", "600000001");
		PantallaAdministracion ventana = new PantallaAdministracion(adminPrueba);
		ventana.setVisible(true);
	}

	//IAG (herramienta: GitHub Copilot)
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

		javax.swing.table.JTableHeader cabecera = tabla.getTableHeader();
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

		tabla.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
			@Override
			public void mouseMoved(java.awt.event.MouseEvent e) {
				int columna = tabla.columnAtPoint(e.getPoint());
				tabla.setCursor(columna >= 0 ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
				tabla.repaint();
			}
		});
	}

	//IAG (herramienta: GitHub Copilot)
	private JScrollPane crearScrollTabla(JTable tabla) {
		JScrollPane scroll = new JScrollPane(tabla);
		scroll.setBackground(FONDO_TARJETA);
		scroll.getViewport().setBackground(FONDO_TARJETA);
		scroll.setBorder(BorderFactory.createLineBorder(BORDE_SUAVE, 1));
		return scroll;
	}

	//IAG (herramienta: GitHub Copilot)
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
				java.awt.Point posicion = table.getMousePosition();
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





	//IAG (herramienta: GitHub Copilot)
	private DefaultTableCellRenderer crearRendererEstadoAnimalPildora() {
		return new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				JLabel etiqueta = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				etiqueta.setHorizontalAlignment(SwingConstants.CENTER);
				etiqueta.setFont(FUENTE_BOTON);
				String estadoTexto = value == null ? "" : value.toString().replace('_', ' ').toUpperCase();
				etiqueta.setText(estadoTexto);
				if (value == EstadoAnimal.DISPONIBLE) {
					etiqueta.setBackground(new Color(0xDC, 0xFC, 0xE7));
					etiqueta.setForeground(new Color(0x16, 0x65, 0x34));
				} else if (value == EstadoAnimal.EN_ACOGIDA) {
					etiqueta.setBackground(new Color(0xFE, 0xF9, 0xC3));
					etiqueta.setForeground(new Color(0x85, 0x4D, 0x0E));
				} else if (value == EstadoAnimal.ADOPTADO) {
					etiqueta.setBackground(new Color(0xFE, 0xE2, 0xE2));
					etiqueta.setForeground(new Color(0x99, 0x1B, 0x1B));
				} else {
					etiqueta.setBackground(FONDO_TARJETA);
					etiqueta.setForeground(TEXTO_SECUNDARIO);
				}
				etiqueta.setOpaque(true);
				etiqueta.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
				return etiqueta;
			}
		};
	}

	//IAG (herramienta: GitHub Copilot)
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

	//IAG (herramienta: GitHub Copilot)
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

	
	
	//IAG (herramienta: GitHub Copilot)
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

	//IAG (herramienta: GitHub Copilot)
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

	//IAG (herramienta: GitHub Copilot)
	private JPanel crearPanelAnimalesDashboard() {
		JPanel panel = new JPanel(new BorderLayout(0, 16));
		panel.setBackground(FONDO_GENERAL);

		modeloAnimales = new AnimalTableModel(listaAnimales) {
			private static final long serialVersionUID = 1L;
			@Override public int getColumnCount() { return super.getColumnCount() + 1; }
			@Override public String getColumnName(int column) { return column == super.getColumnCount() ? "Eliminar Animal" : super.getColumnName(column); }
			@Override public Object getValueAt(int rowIndex, int columnIndex) { return columnIndex == super.getColumnCount() ? "" : super.getValueAt(rowIndex, columnIndex); }
		};

		tablaAnimales = new JTable(modeloAnimales);
		tablaAnimales.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaAnimales.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		tablaAnimales.getColumnModel().getColumn(0).setPreferredWidth(55);
		tablaAnimales.getColumnModel().getColumn(5).setHeaderValue("Editar");
		tablaAnimales.getColumnModel().getColumn(5).setMinWidth(60);
		tablaAnimales.getColumnModel().getColumn(5).setMaxWidth(65);
		tablaAnimales.getColumnModel().getColumn(5).setPreferredWidth(60);
		tablaAnimales.getColumnModel().getColumn(6).setHeaderValue("Borrar");
		tablaAnimales.getColumnModel().getColumn(6).setMinWidth(60);
		tablaAnimales.getColumnModel().getColumn(6).setMaxWidth(65);
		tablaAnimales.getColumnModel().getColumn(6).setPreferredWidth(60);
		tablaAnimales.getColumnModel().getColumn(4).setCellRenderer(crearRendererEstadoAnimalPildora());
		tablaAnimales.getColumnModel().getColumn(5).setCellRenderer(crearRendererAccionIcono(
				crearIconoLapiz(BOTON_EDITAR), new Color(0xEE, 0xF2, 0xF7), "Editar animal"));
		tablaAnimales.getColumnModel().getColumn(6).setCellRenderer(crearRendererAccionIcono(
				crearIconoPapelera(BOTON_ELIMINAR), new Color(0xFE, 0xE2, 0xE2), "Eliminar animal"));
		estilizarTabla(tablaAnimales);

		filtroAnimales = new TableRowSorter<AnimalTableModel>(modeloAnimales);
		tablaAnimales.setRowSorter(filtroAnimales);
		tablaAnimales.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override public void mouseClicked(java.awt.event.MouseEvent e) {
				int filaVista = tablaAnimales.rowAtPoint(e.getPoint());
				int columna = tablaAnimales.columnAtPoint(e.getPoint());
				if (filaVista < 0) return;
				int filaModelo = tablaAnimales.convertRowIndexToModel(filaVista);
				if (columna == 5) editarAnimal(filaModelo);
				else if (columna == 6) eliminarAnimal(filaModelo);
			}
		});

		JPanel resumen = new JPanel(new GridLayout(1, 4, 16, 0));
		resumen.setOpaque(false);
		resumen.setPreferredSize(new Dimension(0, 52));
		resumen.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
		resumen.add(crearTarjetaKPI("TOTAL ANIMALES", "0", TEXTO_PRINCIPAL, "TOTAL_ANIMALES"));
		resumen.add(crearTarjetaKPI("DISPONIBLES", "0", new Color(0x16, 0x65, 0x34), "DISPONIBLES"));
		resumen.add(crearTarjetaKPI("EN ACOGIDA", "0", new Color(0x85, 0x4D, 0x0E), "EN_ACOGIDA"));
		resumen.add(crearTarjetaKPI("ADOPTADOS", "0", new Color(0x99, 0x1B, 0x1B), "ADOPTADOS"));

		JPanel barra = new JPanel(new BorderLayout(12, 0));
		barra.setOpaque(false);
		JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		filtros.setOpaque(false);
		campoBusquedaAnimales = new JTextField("Buscar por nombre, raza o ID...");
		campoBusquedaAnimales.setForeground(TEXTO_SECUNDARIO);
		campoBusquedaAnimales.setPreferredSize(new Dimension(260, 38));
		campoBusquedaAnimales.setFont(FUENTE_CONTENIDO);
		campoBusquedaAnimales.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDE_SUAVE), BorderFactory.createEmptyBorder(8, 12, 8, 12)));
		campoBusquedaAnimales.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override public void focusGained(java.awt.event.FocusEvent e) {
				if (campoBusquedaAnimales.getText().startsWith("Buscar por")) campoBusquedaAnimales.setText("");
				campoBusquedaAnimales.setForeground(TEXTO_PRINCIPAL);
			}
			@Override public void focusLost(java.awt.event.FocusEvent e) {
				if (campoBusquedaAnimales.getText().trim().isEmpty()) {
					campoBusquedaAnimales.setText("Buscar por nombre, raza o ID...");
					campoBusquedaAnimales.setForeground(TEXTO_SECUNDARIO);
				}
			}
		});
		campoBusquedaAnimales.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
			@Override public void insertUpdate(javax.swing.event.DocumentEvent e) { aplicarFiltroAnimales(); }
			@Override public void removeUpdate(javax.swing.event.DocumentEvent e) { aplicarFiltroAnimales(); }
			@Override public void changedUpdate(javax.swing.event.DocumentEvent e) { aplicarFiltroAnimales(); }
		});
		filtroEstadoAnimales = new JComboBox<>(new String[]{"Todos", "DISPONIBLE", "EN_ACOGIDA", "ADOPTADO"});
		filtroEstadoAnimales.setPreferredSize(new Dimension(155, 38));
		filtroEstadoAnimales.setFont(FUENTE_CONTENIDO);
		filtroEstadoAnimales.addActionListener(e -> aplicarFiltroAnimales());
		filtros.add(campoBusquedaAnimales);
		filtros.add(filtroEstadoAnimales);

		BotonRedondeado nuevo = new BotonRedondeado("+ Nuevo Animal", COLOR_PRIMARIO, COLOR_PRIMARIO_HOVER, 12);
		nuevo.addActionListener(e -> nuevoAnimal());
		barra.add(filtros, BorderLayout.WEST);
		barra.add(nuevo, BorderLayout.EAST);

		JPanel superior = new JPanel(new BorderLayout(0, 10));
		superior.setOpaque(false);
		superior.add(resumen, BorderLayout.NORTH);
		superior.add(barra, BorderLayout.SOUTH);
		panel.add(superior, BorderLayout.NORTH);
		panel.add(crearScrollTabla(tablaAnimales), BorderLayout.CENTER);
		actualizarResumenKPIs();
		return panel;
	}

	//IAG (herramienta: GitHub Copilot)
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

	//IAG (herramienta: GitHub Copilot)
	private void actualizarResumenKPIs() {
		int total = listaAnimales.size();
		int disponibles = 0;
		int acogida = 0;
		int adoptados = 0;
		for (Animal animal : listaAnimales) {
			if (animal.getEstado() == EstadoAnimal.DISPONIBLE) disponibles++;
			else if (animal.getEstado() == EstadoAnimal.EN_ACOGIDA) acogida++;
			else if (animal.getEstado() == EstadoAnimal.ADOPTADO) adoptados++;
		}
		if (etiquetasKPI.containsKey("TOTAL_ANIMALES")) etiquetasKPI.get("TOTAL_ANIMALES").setText(String.valueOf(total));
		if (etiquetasKPI.containsKey("DISPONIBLES")) etiquetasKPI.get("DISPONIBLES").setText(String.valueOf(disponibles));
		if (etiquetasKPI.containsKey("EN_ACOGIDA")) etiquetasKPI.get("EN_ACOGIDA").setText(String.valueOf(acogida));
		if (etiquetasKPI.containsKey("ADOPTADOS")) etiquetasKPI.get("ADOPTADOS").setText(String.valueOf(adoptados));
	}

	//IAG (herramienta: GitHub Copilot)
	private void aplicarFiltroAnimales() {
		if (filtroAnimales == null || campoBusquedaAnimales == null || filtroEstadoAnimales == null) return;
		String texto = campoBusquedaAnimales.getText().trim();
		if (texto.startsWith("Buscar por")) texto = "";
		String estado = (String) filtroEstadoAnimales.getSelectedItem();
		String textoFinal = texto.toLowerCase(java.util.Locale.ROOT);
		filtroAnimales.setRowFilter(new RowFilter<AnimalTableModel, Integer>() {
			@Override
			public boolean include(Entry<? extends AnimalTableModel, ? extends Integer> entry) {
				Object estadoValor = entry.getValue(4);
				if (!"Todos".equals(estado) && (estadoValor == null || !estadoValor.toString().equals(estado))) return false;
				if (textoFinal.isEmpty()) return true;
				for (int columna = 0; columna <= 3; columna++) {
					Object valor = entry.getValue(columna);
					if (valor != null && valor.toString().toLowerCase(java.util.Locale.ROOT).contains(textoFinal)) return true;
				}
				return false;
			}
		});
	}

	private DefaultTableCellRenderer crearRendererAccionIcono(Icon icono, Color fondoHover, String tooltip) {
		return new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				JPanel contenedor = new JPanel(new BorderLayout());
				contenedor.setOpaque(true);
				contenedor.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

				boolean sobreCelda = false;
				java.awt.Point posicion = table.getMousePosition();
				if (posicion != null) {
					sobreCelda = table.rowAtPoint(posicion) == row && table.columnAtPoint(posicion) == column;
				}

				if (isSelected) {
					contenedor.setBackground(SELECCION_TABLA);
				} else if (sobreCelda) {
					contenedor.setBackground(fondoHover);
				} else {
					contenedor.setBackground(FONDO_TARJETA);
				}

				JButton boton = new JButton(icono);
				boton.setToolTipText(tooltip);
				boton.setContentAreaFilled(false);
				boton.setOpaque(false);
				boton.setBorderPainted(false);
				boton.setFocusPainted(false);
				boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
				boton.setHorizontalAlignment(SwingConstants.CENTER);
				contenedor.add(boton, BorderLayout.CENTER);
				return contenedor;
			}
		};
	}

	private Icon crearIconoLapiz(Color color) {
		return new Icon() {
			@Override
			public void paintIcon(Component c, Graphics g, int x, int y) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(color);
				g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g2.drawLine(x + 4, y + 13, x + 12, y + 5);
				g2.drawLine(x + 3, y + 14, x + 5, y + 12);
				g2.fillPolygon(new int[] {x + 12, x + 14, x + 11}, new int[] {y + 5, y + 7, y + 8}, 3);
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

	private Icon crearIconoPapelera(Color color) {
		return new Icon() {
			@Override
			public void paintIcon(Component c, Graphics g, int x, int y) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(color);
				g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g2.drawRoundRect(x + 5, y + 6, 8, 9, 2, 2);
				g2.drawLine(x + 4, y + 6, x + 14, y + 6);
				g2.drawLine(x + 7, y + 4, x + 11, y + 4);
				g2.drawLine(x + 8, y + 8, x + 8, y + 13);
				g2.drawLine(x + 10, y + 8, x + 10, y + 13);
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

	private int mostrarDialogoAnimalFlat(Object[] campos, String titulo) {
		JOptionPane optionPane = new JOptionPane(campos, JOptionPane.PLAIN_MESSAGE, JOptionPane.OK_CANCEL_OPTION);
		JDialog dialog = optionPane.createDialog(this, titulo);
		estilizarDialogoAnimalFlat(dialog);
		dialog.setVisible(true);
		Object valor = optionPane.getValue();
		dialog.dispose();
		if (valor instanceof Integer) {
			return (Integer) valor;
		}
		return JOptionPane.CLOSED_OPTION;
	}

	private void estilizarDialogoAnimalFlat(JDialog dialog) {
		if (dialog == null) {
			return;
		}
		if (dialog.getContentPane() instanceof JComponent) {
			((JComponent) dialog.getContentPane()).setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
		}
		dialog.getContentPane().setBackground(DIALOGO_FONDO);
		estilizarComponentesDialogo(dialog.getContentPane());
		dialog.pack();
	}

	private void estilizarComponentesDialogo(Component componente) {
		if (componente instanceof JPanel) {
			componente.setBackground(DIALOGO_FONDO);
		}

		if (componente instanceof JLabel) {
			JLabel label = (JLabel) componente;
			label.setForeground(DIALOGO_TEXTO);
			label.setFont(FUENTE_CONTENIDO);
		}

		if (componente instanceof JTextField) {
			JTextField campo = (JTextField) componente;
			campo.setFont(FUENTE_CONTENIDO);
			campo.setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createLineBorder(BORDE_SUAVE),
					BorderFactory.createEmptyBorder(7, 10, 7, 10)));
		}

		if (componente instanceof JComboBox) {
			JComboBox<?> combo = (JComboBox<?>) componente;
			combo.setFont(FUENTE_CONTENIDO);
		}

		if (componente instanceof JScrollPane) {
			JScrollPane scroll = (JScrollPane) componente;
			scroll.setBorder(BorderFactory.createLineBorder(BORDE_SUAVE));
			scroll.getViewport().setBackground(DIALOGO_FONDO);
		}

		if (componente instanceof JTextArea) {
			JTextArea area = (JTextArea) componente;
			area.setFont(FUENTE_CONTENIDO);
			area.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
		}

		if (componente instanceof JButton) {
			JButton boton = (JButton) componente;
			boton.setFont(FUENTE_BOTON);
			boton.setFocusPainted(false);
			boton.setBorder(new javax.swing.border.LineBorder(BORDE_SUAVE, 1, true));
			boton.setOpaque(true);
			boton.setMargin(new Insets(8, 14, 8, 14));
			if ("OK".equalsIgnoreCase(boton.getText()) || "Guardar".equalsIgnoreCase(boton.getText())) {
				boton.setText("Guardar");
				boton.setBackground(COLOR_PRIMARIO);
				boton.setForeground(Color.WHITE);
				boton.setBorder(new javax.swing.border.LineBorder(COLOR_PRIMARIO, 1, true));
			} else if ("Cancel".equalsIgnoreCase(boton.getText()) || "Cancelar".equalsIgnoreCase(boton.getText())) {
				boton.setText("Cancelar");
				boton.setBackground(DIALOGO_CANCELAR);
				boton.setForeground(TEXTO_PRINCIPAL);
			}
		}

		if (componente instanceof java.awt.Container) {
			for (Component hijo : ((java.awt.Container) componente).getComponents()) {
				estilizarComponentesDialogo(hijo);
			}
		}
	}
}
