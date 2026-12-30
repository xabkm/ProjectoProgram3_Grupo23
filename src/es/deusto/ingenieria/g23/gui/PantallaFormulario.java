package es.deusto.ingenieria.g23.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalDateTime;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import es.deusto.ingenieria.g23.domain.Animal;
import es.deusto.ingenieria.g23.domain.Especie;
import es.deusto.ingenieria.g23.domain.EstadoAnimal;
import es.deusto.ingenieria.g23.domain.EstadoSolicitud;
import es.deusto.ingenieria.g23.domain.Persona;
import es.deusto.ingenieria.g23.domain.SolicitudAdopcion;
import es.deusto.ingenieria.g23.db.GestorBD;

public class PantallaFormulario extends JFrame {

	private static final long serialVersionUID = 1L;
	private GestorBD gestorBD;

	//IAG (herramienta: GitHub Copilot)
	public PantallaFormulario(Animal animal) {
		this(animal, PantallaCatalogo.getUsuarioActual(), null);
	}

	//IAG (herramienta: GitHub Copilot)
	public PantallaFormulario(Animal animal, Persona usuarioActual) {
		this(animal, usuarioActual, null);
	}

	public PantallaFormulario(Animal animal, Persona usuarioActual, Window ventanaDetalle) {
		this.gestorBD = new GestorBD();

		JFrame panelPrincipal = this;
		JPanel separacion = new JPanel(new BorderLayout());
		separacion.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
		JPanel pnlFormulario = new JPanel();
		pnlFormulario.setLayout(new BoxLayout(pnlFormulario, BoxLayout.Y_AXIS));
		panelPrincipal.setTitle("FORMULARIO ADOPCION");

		// Titulo y botones
		JLabel titulo = new JLabel("Solicitud de adopcion de " + animal.getNombre());
		titulo.setFont(new Font("Arial", Font.BOLD, 16));
		titulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
		separacion.add(titulo, BorderLayout.NORTH);

		JButton finalizarBtt = new JButton("Finalizar");
		JButton cancelarBtt = new JButton("Cancelar");
		JPanel panelButton = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		panelButton.add(cancelarBtt);
		panelButton.add(finalizarBtt);
		separacion.add(panelButton, BorderLayout.SOUTH);

		panelPrincipal.getRootPane().setDefaultButton(finalizarBtt);

		// Campos del formulario
		JTextField campoNombre = new JTextField(20);
		JTextField campoApellidos = new JTextField(20);
		JTextField campoDni = new JTextField(20);
		JTextField campoEmail = new JTextField(20);
		JTextField campoTlf = new JTextField(20);

		//IAG (herramienta: GitHub Copilot)
		if (usuarioActual != null) {
			if (usuarioActual.getNombre() != null) {
				campoNombre.setText(usuarioActual.getNombre());
			}
			if (usuarioActual.getApellidos() != null) {
				campoApellidos.setText(usuarioActual.getApellidos());
			}
			if (usuarioActual.getDni() != null && !usuarioActual.getDni().trim().isEmpty()) {
				campoDni.setText(usuarioActual.getDni());
				campoDni.setEditable(false);
				campoDni.setEnabled(false);
			}
			if (usuarioActual.getEmail() != null) {
				campoEmail.setText(usuarioActual.getEmail());
			}
			if (usuarioActual.getTelefono() != null) {
				campoTlf.setText(usuarioActual.getTelefono());
			}
		}

		pnlFormulario.add(crearFila("Nombre:", campoNombre));
		pnlFormulario.add(crearFila("Apellidos:", campoApellidos));
		pnlFormulario.add(crearFila("DNI:", campoDni));
		pnlFormulario.add(crearFila("Email:", campoEmail));
		pnlFormulario.add(crearFila("Telefono:", campoTlf));

		separacion.add(pnlFormulario, BorderLayout.CENTER);
		panelPrincipal.add(separacion);

		// Guardar persona, solicitud y estado del animal en BBDD
		finalizarBtt.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String nombre = campoNombre.getText().trim();
				String apellidos = campoApellidos.getText().trim();
				String dni = campoDni.getText().trim().toUpperCase();
				String email = campoEmail.getText().trim();
				String tlf = campoTlf.getText().trim();

				if (nombre.isEmpty()) {
					JOptionPane.showMessageDialog(panelPrincipal, "El nombre es obligatorio");
					return;
				}
				if (apellidos.isEmpty()) {
					JOptionPane.showMessageDialog(panelPrincipal, "Los apellidos son obligatorios");
					return;
				}
				if (!dni.matches("\\d{8}[A-Z]")) {
					JOptionPane.showMessageDialog(panelPrincipal,
							"El DNI debe tener 8 números y una letra (ej: 12345678Z)");
					return;
				}
				if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
					JOptionPane.showMessageDialog(panelPrincipal,
							"El email no es válido (ej: nombre@correo.com)");
					return;
				}
				if (!tlf.matches("\\d{9}")) {
					JOptionPane.showMessageDialog(panelPrincipal, "El teléfono debe tener 9 números");
					return;
				}

				Persona persona = new Persona();
				persona.setNombre(nombre);
				persona.setApellidos(apellidos);
				persona.setDni(dni);
				persona.setEmail(email);
				persona.setTelefono(tlf);

				// Insertamos la persona si no existe en BBDD, o actualizamos sus datos si ya estaba
				if (gestorBD.getPersonaPorDni(dni) == null) {
					gestorBD.insertarPersona(persona);
				} else {
					gestorBD.modificarPersona(persona);
				}

				SolicitudAdopcion solicitud = new SolicitudAdopcion();
				solicitud.setId(siguienteIdSolicitud());
				solicitud.setSolicitante(persona);
				solicitud.setFechaSolicitud(LocalDateTime.now());
				solicitud.setEstado(EstadoSolicitud.PENDIENTE);
				solicitud.setAnimal(animal);

				
				if (gestorBD.insertarSolicitud(solicitud)) {
					JOptionPane.showMessageDialog(panelPrincipal,
							"La solicitud (" + solicitud.getId() + ") ha sido registrada y queda pendiente de aprobación.\nFecha: "
									+ solicitud.getFechaSolicitud().toLocalDate()
									+ "\nDNI: " + persona.getDni());
				} else {
					JOptionPane.showMessageDialog(panelPrincipal,
							"Error al guardar la solicitud en la base de datos.",
							"Error de BBDD", JOptionPane.ERROR_MESSAGE);
					return;
				}
				
				
				int opcion = JOptionPane.showConfirmDialog(panelPrincipal, "Quieres concertar una cita?" , "Cita", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE); 
				
				if (opcion == JOptionPane.OK_OPTION) {
					panelPrincipal.getContentPane().removeAll();
				    panelPrincipal.getContentPane().add(new CalendarioCitas(animal, persona, gestorBD, ventanaDetalle));
				    panelPrincipal.setTitle("Reservar cita para " + animal.getNombre());
				    panelPrincipal.setSize(450, 380);
				    panelPrincipal.revalidate();
				    panelPrincipal.repaint();
				} else {
					panelPrincipal.dispose();
					if (ventanaDetalle != null) {
						ventanaDetalle.dispose();
					}
					PantallaCatalogo.refrescarCatalogoSiAbierto();
				}
				
			}
		});

		cancelarBtt.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				panelPrincipal.dispose();
			}
		});

		panelPrincipal.setSize(500, 350);
		panelPrincipal.setResizable(false);
		panelPrincipal.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		panelPrincipal.setLocationRelativeTo(null);
		panelPrincipal.setVisible(true);
	}

	private String siguienteIdSolicitud() {
		int max = 0;
		for (SolicitudAdopcion s : gestorBD.getSolicitudes()) {
			try {
				max = Math.max(max, Integer.parseInt(s.getId().substring(1)));
			} catch (NumberFormatException e) {
				// Si el código no tiene el formato esperado, se ignora
			}
		}
		return "S" + (max + 1);
	}

	// IAG (herramienta: Gemini)
	// Gemini me ha dado la idea y codigo de usar BoxLayout y FlowLayout dentro
	// SIN CAMBIOS
	private static JPanel crearFila(String texto, JTextField campoTexto) {
		JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
		JLabel lbl = new JLabel(texto);
		lbl.setPreferredSize(new Dimension(85, 20));
		fila.add(lbl);
		fila.add(campoTexto);
		return fila;
	}

	public static void main(String[] args) {
		new GestorBD().inicializarSiNoExiste();
		new PantallaFormulario(new Animal("A001", "Toby", Especie.PERRO, "Mestizo",
				LocalDate.of(2022, 5, 10), EstadoAnimal.DISPONIBLE)).setVisible(true);
	}
}
