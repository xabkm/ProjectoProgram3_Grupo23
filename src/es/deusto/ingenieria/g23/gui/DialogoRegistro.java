package es.deusto.ingenieria.g23.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;

import es.deusto.ingenieria.g23.domain.Usuario;
import es.deusto.ingenieria.g23.jbdc.GestorBD;

//IAG (herramienta: GitHub Copilot)
public class DialogoRegistro extends JDialog {
	private static final long serialVersionUID = 1L;

	private final GestorBD gestorBD;
	private Usuario usuarioRegistrado;

	private JTextField txtNombre;
	private JTextField txtApellidos;
	private JTextField txtDni;
	private JTextField txtEmail;
	private JTextField txtTelefono;
	private JPasswordField txtPassword;
	private File fotoPerfilSeleccionada;
	private JLabel lblFotoSeleccionada;

	public DialogoRegistro(Window padre, GestorBD gestorBD) {
		super(padre, "Registro de nuevo usuario", ModalityType.APPLICATION_MODAL);
		this.gestorBD = (gestorBD != null) ? gestorBD : new GestorBD();

		setSize(450, 470);
		setResizable(false);
		setLocationRelativeTo(padre);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		JPanel contenedor = new JPanel(new BorderLayout(0, 14));
		contenedor.setBackground(Color.WHITE);
		contenedor.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));

		JLabel lblTitulo = new JLabel("Crear cuenta de usuario");
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 17));
		lblTitulo.setForeground(Color.ORANGE.darker());
		contenedor.add(lblTitulo, BorderLayout.NORTH);

		JPanel panelCampos = new JPanel(new GridLayout(0, 2, 10, 10));
		panelCampos.setBackground(Color.WHITE);

		txtNombre = new JTextField(16);
		txtApellidos = new JTextField(16);
		txtDni = new JTextField(16);
		txtEmail = new JTextField(16);
		txtTelefono = new JTextField(16);
		txtPassword = new JPasswordField(16);

		panelCampos.add(crearEtiqueta("Nombre:"));
		panelCampos.add(txtNombre);
		panelCampos.add(crearEtiqueta("Apellidos:"));
		panelCampos.add(txtApellidos);
		panelCampos.add(crearEtiqueta("DNI:"));
		panelCampos.add(txtDni);
		panelCampos.add(crearEtiqueta("Email:"));
		panelCampos.add(txtEmail);
		panelCampos.add(crearEtiqueta("Teléfono:"));
		panelCampos.add(txtTelefono);
		panelCampos.add(crearEtiqueta("Contraseña:"));
		panelCampos.add(txtPassword);

		JPanel panelFoto = new JPanel(new BorderLayout(6, 0));
		panelFoto.setBackground(Color.WHITE);
		JButton btnFoto = new JButton("Seleccionar...");
		btnFoto.setFont(new Font("SansSerif", Font.PLAIN, 12));
		btnFoto.setBackground(Color.WHITE);
		btnFoto.setFocusPainted(false);
		btnFoto.setCursor(new Cursor(Cursor.HAND_CURSOR));
		lblFotoSeleccionada = new JLabel("Sin foto");
		lblFotoSeleccionada.setFont(new Font("SansSerif", Font.ITALIC, 12));
		lblFotoSeleccionada.setForeground(Color.GRAY);
		btnFoto.addActionListener(e -> seleccionarFotoPerfil());
		panelFoto.add(btnFoto, BorderLayout.WEST);
		panelFoto.add(lblFotoSeleccionada, BorderLayout.CENTER);

		panelCampos.add(crearEtiqueta("Foto de perfil (opcional):"));
		panelCampos.add(panelFoto);

		contenedor.add(panelCampos, BorderLayout.CENTER);

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		panelBotones.setBackground(Color.WHITE);

		JButton btnCancelar = new JButton("Cancelar");
		btnCancelar.setFont(new Font("SansSerif", Font.PLAIN, 13));
		btnCancelar.setBackground(Color.WHITE);
		btnCancelar.setFocusPainted(false);
		btnCancelar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnCancelar.addActionListener(e -> dispose());

		JButton btnRegistrar = new JButton("Registrarse");
		btnRegistrar.setFont(new Font("SansSerif", Font.BOLD, 13));
		btnRegistrar.setBackground(Color.ORANGE.darker());
		btnRegistrar.setForeground(Color.WHITE);
		btnRegistrar.setFocusPainted(false);
		btnRegistrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnRegistrar.addActionListener(e -> registrar());

		panelBotones.add(btnCancelar);
		panelBotones.add(btnRegistrar);
		contenedor.add(panelBotones, BorderLayout.SOUTH);

		getRootPane().setDefaultButton(btnRegistrar);
		setContentPane(contenedor);
	}

	private JLabel crearEtiqueta(String texto) {
		JLabel lbl = new JLabel(texto);
		lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
		lbl.setForeground(Color.DARK_GRAY);
		return lbl;
	}

	private void registrar() {
		String nombre = txtNombre.getText().trim();
		String apellidos = txtApellidos.getText().trim();
		String dni = txtDni.getText().trim().toUpperCase();
		String email = txtEmail.getText().trim();
		String telefono = txtTelefono.getText().trim();
		String password = new String(txtPassword.getPassword()).trim();

		if (nombre.isEmpty() || apellidos.isEmpty() || dni.isEmpty()
				|| email.isEmpty() || telefono.isEmpty() || password.isEmpty()) {
			JOptionPane.showMessageDialog(this,
					"Todos los campos son obligatorios.",
					"Campos incompletos", JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (!dni.matches("\\d{8}[A-Z]")) {
			JOptionPane.showMessageDialog(this,
					"El DNI debe tener 8 números y una letra (ej: 12345678Z).",
					"Formato incorrecto", JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
			JOptionPane.showMessageDialog(this,
					"El email no es válido (ej: nombre@correo.com).",
					"Formato incorrecto", JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (!telefono.matches("\\d{9}")) {
			JOptionPane.showMessageDialog(this,
					"El teléfono debe tener 9 dígitos.",
					"Formato incorrecto", JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (gestorBD.getPersonaPorDni(dni) != null) {
			JOptionPane.showMessageDialog(this,
					"Ya existe una cuenta registrada con ese DNI.",
					"Registro duplicado", JOptionPane.ERROR_MESSAGE);
			return;
		}
		if (gestorBD.existeEmail(email)) {
			JOptionPane.showMessageDialog(this,
					"Ya existe una cuenta registrada con ese email.",
					"Registro duplicado", JOptionPane.ERROR_MESSAGE);
			return;
		}

		Usuario nuevoUsuario = new Usuario(dni, nombre, apellidos, email, telefono);
		if (gestorBD.registrarUsuario(nuevoUsuario, password)) {
			if (fotoPerfilSeleccionada != null && fotoPerfilSeleccionada.exists()) {
				guardarFotoPerfil(fotoPerfilSeleccionada, dni);
			}
			this.usuarioRegistrado = nuevoUsuario;
			PantallaCatalogo.setUsuarioActual(nuevoUsuario);
			JOptionPane.showMessageDialog(this,
					"¡Cuenta creada correctamente! Sesión iniciada como " + nuevoUsuario.getNombre() + ".",
					"Registro completado", JOptionPane.INFORMATION_MESSAGE);
			dispose();
		} else {
			JOptionPane.showMessageDialog(this,
					"No se pudo completar el registro en la base de datos.",
					"Error de BBDD", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void seleccionarFotoPerfil() {
		JFileChooser selector = new JFileChooser();
		selector.setDialogTitle("Seleccionar foto de perfil");
		selector.setFileFilter(new FileNameExtensionFilter(
				"Imágenes (*.jpg, *.jpeg, *.png, *.gif)", "jpg", "jpeg", "png", "gif"));
		if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
			fotoPerfilSeleccionada = selector.getSelectedFile();
			lblFotoSeleccionada.setText(fotoPerfilSeleccionada.getName());
			lblFotoSeleccionada.setForeground(Color.DARK_GRAY);
		}
	}

	private void guardarFotoPerfil(File origen, String dni) {
		String nombreOrig = origen.getName();
		int punto = nombreOrig.lastIndexOf('.');
		String ext = (punto >= 0) ? nombreOrig.substring(punto).toLowerCase() : ".png";

		File carpeta = new File("resources/images/perfiles");
		if (!carpeta.exists()) {
			carpeta.mkdirs();
		}

		File destino = new File(carpeta, dni + ext);
		try {
			Files.copy(origen.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException ex) {
			JOptionPane.showMessageDialog(this,
					"La cuenta se creó, pero no se pudo guardar la foto de perfil: " + ex.getMessage(),
					"Aviso", JOptionPane.WARNING_MESSAGE);
		}
	}

	public Usuario getUsuarioRegistrado() {
		return usuarioRegistrado;
	}
}
