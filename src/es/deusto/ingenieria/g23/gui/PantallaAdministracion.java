package es.deusto.ingenieria.g23.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import es.deusto.ingenieria.g23.domain.Administrador;
import es.deusto.ingenieria.g23.domain.Animal;
import es.deusto.ingenieria.g23.domain.CitaAgenda;
import es.deusto.ingenieria.g23.domain.Especie;
import es.deusto.ingenieria.g23.domain.EstadoAnimal;
import es.deusto.ingenieria.g23.domain.EstadoCita;
import es.deusto.ingenieria.g23.domain.EstadoSolicitud;
import es.deusto.ingenieria.g23.domain.Persona;
import es.deusto.ingenieria.g23.domain.SolicitudAdopcion;
import es.deusto.ingenieria.g23.domain.TipoCita;
import es.deusto.ingenieria.g23.jbdc.GestorBD;

public class PantallaAdministracion extends JFrame {

	private static final long serialVersionUID = 1L;
	private Persona adminActual;
	private GestorBD gestorBD;
	private List<Animal> listaAnimales;
	private AnimalTableModel modeloAnimales;
	private JTable tablaAnimales;
	private List<SolicitudAdopcion> listaSolicitudes;
	private SolicitudTableModel modeloSolicitudes;
	private JTable tablaSolicitudes;
	private List<CitaAgenda> listaCitas;
	private CitaTableModel modeloCitas;
	private JTable tablaCitas;

	public PantallaAdministracion(Persona usuario) {

		if (!(usuario instanceof Administrador)) {
			JOptionPane.showMessageDialog(null,
					"Acceso denegado. Esta vista es exclusiva para administradores.",
					"Error de permisos", JOptionPane.ERROR_MESSAGE);
			dispose();
			return;
		}

		this.adminActual = usuario;
		this.gestorBD = new GestorBD();
		this.listaAnimales = gestorBD.getAnimales();
		this.listaSolicitudes = gestorBD.getSolicitudes();
		this.listaCitas = gestorBD.getCitas();

		setTitle("Panel de Administración - Usuario: " + adminActual.getNombre());
		setSize(950, 650);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLayout(new BorderLayout(10, 10));

		JPanel panelNorte = new JPanel(new BorderLayout());
		panelNorte.setBackground(new Color(45, 106, 79));
		panelNorte.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

		JLabel lblTitulo = new JLabel("PANEL DE ADMINISTRACION", SwingConstants.CENTER);
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
		lblTitulo.setForeground(Color.WHITE);
		panelNorte.add(lblTitulo, BorderLayout.CENTER);

		JTabbedPane pestanas = new JTabbedPane();
		pestanas.addTab("Gestión de Animales", crearPanelAnimales());
		pestanas.addTab("Solicitudes de Adopción", crearPanelAdopciones());
		pestanas.addTab("Agenda de Citas", crearPanelAgenda());

		JPanel panelCentro = new JPanel(new BorderLayout());
		panelCentro.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
		panelCentro.add(pestanas, BorderLayout.CENTER);

		add(panelNorte, BorderLayout.NORTH);
		add(panelCentro, BorderLayout.CENTER);
	}

	private JPanel crearPanelAnimales() {
		JPanel panel = new JPanel(new BorderLayout(5, 10));

		modeloAnimales = new AnimalTableModel(listaAnimales) {
			private static final long serialVersionUID = 1L;

			@Override
			public int getColumnCount() {
				return super.getColumnCount() + 1;
			}

			@Override
			public String getColumnName(int column) {
				if (column == super.getColumnCount()) {
					return "Eliminar Animal";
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

		tablaAnimales = new JTable(modeloAnimales);
		tablaAnimales.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaAnimales.setRowHeight(24);
		tablaAnimales.getColumnModel().getColumn(0).setPreferredWidth(55);

		// Renderizado personalizado para la columna de Estado
		tablaAnimales.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

				if (isSelected) {
					c.setBackground(table.getSelectionBackground());
					c.setForeground(table.getSelectionForeground());
				} else if (value instanceof EstadoAnimal) {
					c.setForeground(Color.BLACK);
					EstadoAnimal estado = (EstadoAnimal) value;
					if (estado == EstadoAnimal.DISPONIBLE) {
						c.setBackground(new Color(215, 245, 220));
					} else if (estado == EstadoAnimal.ADOPTADO) {
						c.setBackground(new Color(255, 215, 215));
					} else {
						c.setBackground(new Color(255, 248, 200));
					}
				}
				return c;
			}
		});

		tablaAnimales.getColumnModel().getColumn(5).setHeaderValue("Editar Animal");
		tablaAnimales.getColumnModel().getColumn(5).setPreferredWidth(20);
		tablaAnimales.getColumnModel().getColumn(6).setPreferredWidth(20);

		tablaAnimales.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				JButton botonCelda = new JButton("Editar");
				botonCelda.setBackground(Color.BLACK);
				botonCelda.setForeground(Color.WHITE);
				botonCelda.setFont(new Font("Arial", Font.BOLD, 12));
				return botonCelda;
			}
		});

		tablaAnimales.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				JButton botonCelda = new JButton("Eliminar");
				botonCelda.setBackground(Color.RED);
				botonCelda.setForeground(Color.WHITE);
				botonCelda.setFont(new Font("Arial", Font.BOLD, 12));
				return botonCelda;
			}
		});

		tablaAnimales.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {
				int columnaClic = tablaAnimales.columnAtPoint(e.getPoint());
				int filaClic = tablaAnimales.rowAtPoint(e.getPoint());

				if (columnaClic == 5 && filaClic != -1) {
					editarAnimal(filaClic);
				} else if (columnaClic == 6 && filaClic != -1) {
					eliminarAnimal(filaClic);
				}
			}
		});

		JScrollPane scrollTabla = new JScrollPane(tablaAnimales);
		panel.add(scrollTabla, BorderLayout.CENTER);

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		JButton btnNuevo = new JButton("Nuevo Animal");
		btnNuevo.setFont(new Font("Arial", Font.BOLD, 14));
		panelBotones.add(btnNuevo);
		panel.add(panelBotones, BorderLayout.SOUTH);

		btnNuevo.addActionListener(e -> nuevoAnimal());

		return panel;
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
				new JLabel("Estado:"), comboEstado,
				new JLabel("Descripción:"), scrollDescripcion,
				new JLabel("Foto principal:"), panelFoto
		};

		int opcion = JOptionPane.showConfirmDialog(this, campos, "Nuevo Animal",
				JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

		if (opcion == JOptionPane.OK_OPTION) {
			if (txtNombre.getText().trim().isEmpty()) {
				JOptionPane.showMessageDialog(this, "El Nombre es obligatorio",
						"Datos incompletos", JOptionPane.ERROR_MESSAGE);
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
					LocalDate.now(),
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
			} else {
				JOptionPane.showMessageDialog(this, "Error al guardar el animal en la base de datos.",
						"Error de BBDD", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	private void guardarFotoConCodigo(java.io.File origen, String codigoAnimal) {
		String nombreOrig = origen.getName();
		int punto = nombreOrig.lastIndexOf('.');
		String ext = (punto >= 0) ? nombreOrig.substring(punto).toLowerCase() : ".png";

		java.io.File carpeta = new java.io.File("resources/images");
		if (!carpeta.exists()) {
			carpeta.mkdirs();
		}

		java.io.File destino = new java.io.File(carpeta, codigoAnimal + ext);
		try {
			java.nio.file.Files.copy(
					origen.toPath(),
					destino.toPath(),
					java.nio.file.StandardCopyOption.REPLACE_EXISTING
			);
		} catch (java.io.IOException ex) {
			JOptionPane.showMessageDialog(
					this,
					"No se ha podido copiar la foto: " + ex.getMessage(),
					"Aviso",
					JOptionPane.WARNING_MESSAGE
			);
		}
	}

	// Modificar los datos del animal seleccionado en la tabla
	private void editarAnimal(int fila) {
		Animal seleccionado = listaAnimales.get(fila);

		JTextField txtNombre = new JTextField(seleccionado.getNombre());
		JComboBox<Especie> comboEspecie = new JComboBox<>(Especie.values());
		comboEspecie.setSelectedItem(seleccionado.getEspecie());
		JTextField txtRaza = new JTextField(seleccionado.getRaza());
		JComboBox<EstadoAnimal> comboEstado = new JComboBox<>(EstadoAnimal.values());
		comboEstado.setSelectedItem(seleccionado.getEstado());

		JComponent[] campos = new JComponent[] {
				new JLabel("Nombre:"), txtNombre,
				new JLabel("Especie:"), comboEspecie,
				new JLabel("Raza:"), txtRaza,
				new JLabel("Estado:"), comboEstado
		};

		int opcion = JOptionPane.showConfirmDialog(this, campos, "Editar Animal (" + seleccionado.getId() + ")",
				JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

		if (opcion == JOptionPane.OK_OPTION) {
			if (txtNombre.getText().trim().isEmpty()) {
				JOptionPane.showMessageDialog(this, "El nombre no puede quedar vacío",
						"Error de validación", JOptionPane.ERROR_MESSAGE);
				return;
			}

			seleccionado.setNombre(txtNombre.getText().trim());
			seleccionado.setEspecie((Especie) comboEspecie.getSelectedItem());
			seleccionado.setRaza(txtRaza.getText().trim());
			seleccionado.setEstado((EstadoAnimal) comboEstado.getSelectedItem());

			if (gestorBD.modificarAnimal(seleccionado, null)) {
				modeloAnimales.fireTableDataChanged();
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

	private JPanel crearPanelAdopciones() {
		JPanel panel = new JPanel(new BorderLayout(5, 10));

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
		tablaSolicitudes.setRowHeight(24);
		tablaSolicitudes.getColumnModel().getColumn(0).setPreferredWidth(60);
		tablaSolicitudes.getColumnModel().getColumn(5).setHeaderValue("Gestionar Estado");
		tablaSolicitudes.getColumnModel().getColumn(5).setPreferredWidth(20);
		tablaSolicitudes.getColumnModel().getColumn(6).setPreferredWidth(20);

		tablaSolicitudes.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				JButton botonCelda = new JButton("Gestionar");
				botonCelda.setBackground(Color.BLACK);
				botonCelda.setForeground(Color.WHITE);
				botonCelda.setFont(new Font("Arial", Font.BOLD, 12));
				return botonCelda;
			}
		});

		tablaSolicitudes.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				JButton botonCelda = new JButton("Eliminar");
				botonCelda.setBackground(Color.RED);
				botonCelda.setForeground(Color.WHITE);
				botonCelda.setFont(new Font("Arial", Font.BOLD, 12));
				return botonCelda;
			}
		});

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

		tablaSolicitudes.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

				if (isSelected) {
					c.setBackground(table.getSelectionBackground());
					c.setForeground(table.getSelectionForeground());
				} else if (value instanceof EstadoSolicitud) {
					c.setForeground(Color.BLACK);
					String estadoTexto = value.toString().toUpperCase();
					if (estadoTexto.contains("APROB") || estadoTexto.contains("ACEPT")) {
						c.setBackground(new Color(215, 245, 220));
					} else if (estadoTexto.contains("RECHAZ") || estadoTexto.contains("DENEG")) {
						c.setBackground(new Color(255, 215, 215));
					} else {
						c.setBackground(new Color(255, 248, 200));
					}
				}
				return c;
			}
		});

		JScrollPane scrollTabla = new JScrollPane(tablaSolicitudes);
		panel.add(scrollTabla, BorderLayout.CENTER);

		return panel;
	}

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
			EstadoSolicitud nuevoEstado = (EstadoSolicitud) comboEstado.getSelectedItem();
			if (gestorBD.modificarEstadoSolicitud(seleccionada.getId(), nuevoEstado)) {
				seleccionada.setEstado(nuevoEstado);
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
				listaSolicitudes.remove(fila);
				modeloSolicitudes.fireTableDataChanged();
			} else {
				JOptionPane.showMessageDialog(this, "Error al eliminar la solicitud de la base de datos.",
						"Error de BBDD", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Pestaña de citas
	private JPanel crearPanelAgenda() {
		JPanel panel = new JPanel(new BorderLayout());
		modeloCitas = new CitaTableModel(listaCitas);
		tablaCitas = new JTable(modeloCitas);

		tablaCitas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaCitas.setRowHeight(24);
		tablaCitas.getColumnModel().getColumn(0).setPreferredWidth(50);
		tablaCitas.getColumnModel().getColumn(1).setPreferredWidth(120);
		tablaCitas.getColumnModel().getColumn(2).setPreferredWidth(140);

		tablaCitas.getColumnModel().getColumn(6).setHeaderValue("Atender Cita");
		tablaCitas.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				JButton botonCelda = new JButton("Atender");
				botonCelda.setBackground(Color.BLACK);
				botonCelda.setForeground(Color.WHITE);
				botonCelda.setFont(new Font("Arial", Font.BOLD, 12));
				return botonCelda;
			}
		});

		tablaCitas.getColumnModel().getColumn(7).setHeaderValue("Cancelar Cita");
		tablaCitas.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				JButton botonCelda = new JButton("Cancelar");
				botonCelda.setBackground(Color.RED);
				botonCelda.setForeground(Color.WHITE);
				botonCelda.setFont(new Font("Arial", Font.BOLD, 12));
				return botonCelda;
			}
		});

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
					c.setForeground(Color.BLACK);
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

		tablaCitas.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

				if (isSelected) {
					c.setBackground(table.getSelectionBackground());
					c.setForeground(table.getSelectionForeground());
				} else if (value instanceof EstadoCita) {
					c.setForeground(Color.BLACK);
					EstadoCita estado = (EstadoCita) value;
					if (estado == EstadoCita.ATENDIDA) {
						c.setBackground(new Color(215, 245, 220));
					} else if (estado == EstadoCita.CANCELADA) {
						c.setBackground(new Color(255, 215, 215));
					} else {
						c.setBackground(new Color(255, 248, 200));
					}
				}
				return c;
			}
		});

		JScrollPane scrollTabla = new JScrollPane(tablaCitas);
		panel.add(scrollTabla, BorderLayout.CENTER);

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
}