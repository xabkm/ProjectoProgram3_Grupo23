package es.deusto.ingenieria.g23.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;

import es.deusto.ingenieria.g23.domain.Animal;
import es.deusto.ingenieria.g23.domain.CitaAgenda;
import es.deusto.ingenieria.g23.domain.EstadoAnimal;
import es.deusto.ingenieria.g23.domain.EstadoCita;
import es.deusto.ingenieria.g23.domain.EstadoSolicitud;
import es.deusto.ingenieria.g23.domain.Persona;
import es.deusto.ingenieria.g23.domain.SolicitudAdopcion;
import es.deusto.ingenieria.g23.domain.TipoCita;
import es.deusto.ingenieria.g23.domain.Usuario;
import es.deusto.ingenieria.g23.jbdc.GestorBD;

public class PantallaUsuario extends JFrame {
	private static final long serialVersionUID = 1L;
	private Persona usuarioActual;
	private GestorBD gestorBD;

	private List<Animal> listaAnimales;
	private AnimalTableModel modeloAnimales;
	private JTable tablaAnimales;

	private List<SolicitudAdopcion> misSolicitudes;
	private SolicitudTableModel modeloSolicitudes;
	private JTable tablaSolicitudes;

	private List<CitaAgenda> misCitas;
	private CitaTableModel modeloCitas;
	private JTable tablaCitas;

	public PantallaUsuario(Persona usuario) {
		this.usuarioActual = usuario;
		this.gestorBD = new GestorBD();

		this.listaAnimales = gestorBD.getAnimales();
		this.misSolicitudes = cargarMisSolicitudesBD();
		this.misCitas = cargarMisCitasBD();

		setTitle("Panel de Usuario - " + usuarioActual.getNombre());
		setSize(950, 650);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLayout(new BorderLayout(10, 10));

		JPanel panelNorte = new JPanel(new BorderLayout());
		panelNorte.setBackground(new Color(45, 106, 79));
		panelNorte.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
		JLabel lblTitulo = new JLabel("BIENVENIDO/A, " + usuarioActual.getNombre().toUpperCase(), JLabel.CENTER);
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
		lblTitulo.setForeground(Color.WHITE);
		panelNorte.add(lblTitulo, BorderLayout.CENTER);

		JTabbedPane pestanas = new JTabbedPane();
		pestanas.addTab("Animales en Adopción", crearPanelAnimales());
		pestanas.addTab("Mis Solicitudes", crearPanelMisSolicitudes());
		pestanas.addTab("Mis Citas", crearPanelMisCitas());

		JPanel panelCentro = new JPanel(new BorderLayout());
		panelCentro.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
		panelCentro.add(pestanas, BorderLayout.CENTER);
		add(panelNorte, BorderLayout.NORTH);
		add(panelCentro, BorderLayout.CENTER);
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

	private JPanel crearPanelAnimales() {
		JPanel panelanimales = new JPanel(new BorderLayout(5, 10));
		panelanimales.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
		modeloAnimales = new AnimalTableModel(listaAnimales);
		tablaAnimales = new JTable(modeloAnimales);
		tablaAnimales.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaAnimales.setRowHeight(24);

		tablaAnimales.getColumnModel().getColumn(0).setPreferredWidth(55);
		tablaAnimales.getColumnModel().getColumn(5).setHeaderValue("Solicitar Adopción");
		tablaAnimales.getTableHeader().repaint();

		tablaAnimales.getColumnModel().getColumn(5).setPreferredWidth(20);
		tablaAnimales.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				JButton botonCelda = new JButton("Adoptar");
				botonCelda.setBackground(Color.BLACK);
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
					solicitarAdopcion(filaClic);
				}
			}
		});

		tablaAnimales.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				if (isSelected) {
					c.setBackground(table.getBackground());
					c.setForeground(table.getForeground());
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

		JScrollPane scroll = new JScrollPane(tablaAnimales);
		JPanel panelTabla = new JPanel(new BorderLayout());
		panelTabla.setBorder(BorderFactory.createTitledBorder("Nuestros animales"));
		panelTabla.add(scroll, BorderLayout.CENTER);
		panelanimales.add(panelTabla, BorderLayout.CENTER);

		return panelanimales;
	}

	// Siguiente código libre tipo S1, S2... revisando todas las solicitudes en BBDD
	private String siguienteIdSolicitud() {
		int max = 0;
		for (SolicitudAdopcion s : gestorBD.getSolicitudes()) {
			try {
				max = Math.max(max, Integer.parseInt(s.getId().substring(1)));
			} catch (NumberFormatException e) {
				// si el código no tiene el formato esperado, se ignora
			}
		}
		return "S" + (max + 1);
	}

	private void solicitarAdopcion(int fila) {
		Animal seleccionado = listaAnimales.get(fila);
		if (seleccionado.getEstado() != EstadoAnimal.DISPONIBLE) {
			JOptionPane.showMessageDialog(this,
					"Lo sentimos, " + seleccionado.getNombre() + " no está disponible actualmente.",
					"No disponible", JOptionPane.ERROR_MESSAGE);
			return;
		}
		for (SolicitudAdopcion s : misSolicitudes) {
			if (s.getAnimal() != null && s.getAnimal().getId().equals(seleccionado.getId())
					&& s.getEstado() == EstadoSolicitud.PENDIENTE) {
				JOptionPane.showMessageDialog(this,
						"Ya tienes una solicitud pendiente para " + seleccionado.getNombre() + ".",
						"Solicitud repetida", JOptionPane.WARNING_MESSAGE);
				return;
			}
		}
		int pregunta = JOptionPane.showConfirmDialog(this,
				"¿Deseas enviar una solicitud de adopción para " + seleccionado.getNombre() + "?",
				"Confirmar solicitud", JOptionPane.YES_NO_OPTION);
		if (pregunta == JOptionPane.YES_OPTION) {
			SolicitudAdopcion nuevaSolicitud = new SolicitudAdopcion(
					siguienteIdSolicitud(),
					seleccionado,
					usuarioActual,
					LocalDateTime.now(),
					EstadoSolicitud.PENDIENTE
			);
			if (gestorBD.insertarSolicitud(nuevaSolicitud)) {
				misSolicitudes.add(nuevaSolicitud);
				modeloSolicitudes.fireTableDataChanged();
				JOptionPane.showMessageDialog(this, "Solicitud enviada. Se revisará pronto.",
						"Éxito", JOptionPane.INFORMATION_MESSAGE);
			} else {
				JOptionPane.showMessageDialog(this, "Error al guardar la solicitud en la base de datos.",
						"Error de BBDD", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	private JPanel crearPanelMisSolicitudes() {
		JPanel panelsolicitudes = new JPanel(new BorderLayout(5, 10));
		panelsolicitudes.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
		modeloSolicitudes = new SolicitudTableModel(misSolicitudes);
		tablaSolicitudes = new JTable(modeloSolicitudes);
		tablaSolicitudes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaSolicitudes.setRowHeight(24);
		tablaSolicitudes.getColumnModel().getColumn(5).setPreferredWidth(20);
		tablaSolicitudes.getColumnModel().getColumn(5).setHeaderValue("Retirar Solicitud");

		tablaSolicitudes.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				JButton botonCelda = new JButton("Retirar");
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
					retirarSolicitud(filaClic);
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
					EstadoSolicitud solicitud = (EstadoSolicitud) value;

					if (solicitud == EstadoSolicitud.APROBADA) {
						c.setBackground(new Color(215, 245, 220));
					} else if (solicitud == EstadoSolicitud.RECHAZADA) {
						c.setBackground(new Color(255, 215, 215));
					} else {
						c.setBackground(new Color(255, 248, 200));
					}
				}
				return c;
			}
		});

		JScrollPane scroll = new JScrollPane(tablaSolicitudes);
		JPanel panelTablaSol = new JPanel(new BorderLayout());
		panelTablaSol.setBorder(BorderFactory.createTitledBorder("Tus Solicitudes"));
		panelTablaSol.add(scroll, BorderLayout.CENTER);
		panelsolicitudes.add(panelTablaSol, BorderLayout.CENTER);
		return panelsolicitudes;
	}

	private void retirarSolicitud(int fila) {
		SolicitudAdopcion seleccionada = misSolicitudes.get(fila);
		int conf = JOptionPane.showConfirmDialog(this, "¿Seguro que quieres cancelar tu solicitud?",
				"Confirmar", JOptionPane.YES_NO_OPTION);
		if (conf == JOptionPane.YES_OPTION) {
			if (gestorBD.borrarSolicitud(seleccionada.getId())) {
				misSolicitudes.remove(fila);
				modeloSolicitudes.fireTableDataChanged();
			} else {
				JOptionPane.showMessageDialog(this, "Error al eliminar la solicitud de la base de datos.",
						"Error de BBDD", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	private JPanel crearPanelMisCitas() {
		JPanel panelcitas = new JPanel(new BorderLayout());
		panelcitas.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

		modeloCitas = new CitaTableModel(misCitas);
		tablaCitas = new JTable(modeloCitas);
		tablaCitas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaCitas.setRowHeight(24);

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

		tablaCitas.getColumnModel().getColumn(6).setHeaderValue("Detalles de la Cita");
		tablaCitas.getColumnModel().getColumn(7).setHeaderValue("Cancelar Cita");
		tablaCitas.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				JButton botonCelda = new JButton("Detalles");
				botonCelda.setBackground(Color.BLACK);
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
					detallesCita(filaClic);
				} else if (columnaClic == 7 && filaClic != -1) {
					cancelarCita(filaClic);
				}
			}
		});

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

		JScrollPane scroll = new JScrollPane(tablaCitas);
		JPanel panelTablaCit = new JPanel(new BorderLayout());
		panelTablaCit.setBorder(BorderFactory.createTitledBorder("Tus Citas"));
		panelTablaCit.add(scroll, BorderLayout.CENTER);
		panelcitas.add(panelTablaCit, BorderLayout.CENTER);

		return panelcitas;
	}

	private void detallesCita(int fila) {
		CitaAgenda selec = misCitas.get(fila);
		JOptionPane.showMessageDialog(this,
				"Acude a tu cita en la sede de la asociación 10 minutos antes del " + selec.getFechaHora()
						+ " para la " + selec.getTipoCita() + ".\nNo olvides traer tu DNI.",
				"Información", JOptionPane.INFORMATION_MESSAGE);
	}

	private void cancelarCita(int fila) {
		CitaAgenda seleccionado = misCitas.get(fila);

		int pregunta = JOptionPane.showConfirmDialog(this,
				"¿Deseas cancelar la cita del día " + seleccionado.getFechaHora() + " para " + seleccionado.getTipoCita() + "?",
				"Confirmar solicitud", JOptionPane.YES_NO_OPTION);
		if (pregunta == JOptionPane.YES_OPTION) {
			seleccionado.setEstado(EstadoCita.CANCELADA);
			if (gestorBD.modificarCita(seleccionado)) {
				modeloCitas.fireTableDataChanged();
				JOptionPane.showMessageDialog(this, "Cita cancelada.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
			} else {
				JOptionPane.showMessageDialog(this, "Error al cancelar la cita en la base de datos.",
						"Error de BBDD", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	public static void main(String[] args) {
		new GestorBD().inicializarSiNoExiste();
		Usuario usuarioPrueba = new Usuario("00000000T", "usuario", "Prueba", "usuario@refugio.es", "600000000");
		PantallaUsuario ventana = new PantallaUsuario(usuarioPrueba);
		ventana.setVisible(true);
	}
}
