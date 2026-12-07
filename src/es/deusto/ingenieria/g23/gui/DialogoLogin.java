package es.deusto.ingenieria.g23.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import es.deusto.ingenieria.g23.domain.Persona;
import es.deusto.ingenieria.g23.jbdc.GestorBD;

//IAG (herramienta: GitHub Copilot)
public class DialogoLogin extends JDialog {
	private static final long serialVersionUID = 1L;

	private final GestorBD gestorBD;
	private Persona usuarioAutenticado;

	private JTextField txtUsuario;
	private JPasswordField txtClave;

	public DialogoLogin(Window padre, GestorBD gestorBD) {
		super(padre, "Iniciar sesión", ModalityType.APPLICATION_MODAL);
		this.gestorBD = (gestorBD != null) ? gestorBD : new GestorBD();

		setSize(400, 290);
		setResizable(false);
		setLocationRelativeTo(padre);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		JPanel contenedor = new JPanel(new BorderLayout(0, 12));
		contenedor.setBackground(Color.WHITE);
		contenedor.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));

		JLabel lblTitulo = new JLabel("Iniciar sesión");
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 17));
		lblTitulo.setForeground(Color.ORANGE.darker());
		contenedor.add(lblTitulo, BorderLayout.NORTH);

		JPanel panelCampos = new JPanel(new GridLayout(0, 1, 5, 6));
		panelCampos.setBackground(Color.WHITE);

		txtUsuario = new JTextField(18);
		txtClave = new JPasswordField(18);

		JLabel lblUsuario = new JLabel("Usuario o email:");
		lblUsuario.setFont(new Font("SansSerif", Font.BOLD, 13));
		lblUsuario.setForeground(Color.DARK_GRAY);

		JLabel lblClave = new JLabel("Contraseña:");
		lblClave.setFont(new Font("SansSerif", Font.BOLD, 13));
		lblClave.setForeground(Color.DARK_GRAY);

		panelCampos.add(lblUsuario);
		panelCampos.add(txtUsuario);
		panelCampos.add(lblClave);
		panelCampos.add(txtClave);
		contenedor.add(panelCampos, BorderLayout.CENTER);

		JPanel panelSur = new JPanel(new BorderLayout(0, 8));
		panelSur.setBackground(Color.WHITE);

		JButton btnIrRegistro = new JButton("¿No tienes cuenta? Registrarse");
		btnIrRegistro.setFont(new Font("SansSerif", Font.PLAIN, 12));
		btnIrRegistro.setForeground(Color.ORANGE.darker());
		btnIrRegistro.setBorderPainted(false);
		btnIrRegistro.setContentAreaFilled(false);
		btnIrRegistro.setFocusPainted(false);
		btnIrRegistro.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnIrRegistro.addActionListener(e -> abrirRegistro());

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		panelBotones.setBackground(Color.WHITE);

		JButton btnCancelar = new JButton("Cancelar");
		btnCancelar.setFont(new Font("SansSerif", Font.PLAIN, 13));
		btnCancelar.setBackground(Color.WHITE);
		btnCancelar.setFocusPainted(false);
		btnCancelar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnCancelar.addActionListener(e -> dispose());

		JButton btnEntrar = new JButton("Iniciar sesión");
		btnEntrar.setFont(new Font("SansSerif", Font.BOLD, 13));
		btnEntrar.setBackground(Color.ORANGE.darker());
		btnEntrar.setForeground(Color.WHITE);
		btnEntrar.setFocusPainted(false);
		btnEntrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnEntrar.addActionListener(e -> iniciarSesion());

		panelBotones.add(btnCancelar);
		panelBotones.add(btnEntrar);

		panelSur.add(panelBotones, BorderLayout.NORTH);
		panelSur.add(btnIrRegistro, BorderLayout.SOUTH);
		contenedor.add(panelSur, BorderLayout.SOUTH);

		getRootPane().setDefaultButton(btnEntrar);
		setContentPane(contenedor);
	}

	private void iniciarSesion() {
		String identificador = txtUsuario.getText().trim();
		String clave = new String(txtClave.getPassword());

		if (identificador.isEmpty() || clave.isEmpty()) {
			JOptionPane.showMessageDialog(this,
					"Introduce tu usuario/email y contraseña.",
					"Campos incompletos", JOptionPane.WARNING_MESSAGE);
			return;
		}

		Persona persona = gestorBD.autenticarUsuario(identificador, clave);
		if (persona != null) {
			this.usuarioAutenticado = persona;
			PantallaCatalogo.setUsuarioActual(persona);
			dispose();
		} else {
			JOptionPane.showMessageDialog(this,
					"Usuario o contraseña incorrectos.",
					"Error de autenticación", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void abrirRegistro() {
		DialogoRegistro dialogoRegistro = new DialogoRegistro(this, gestorBD);
		dialogoRegistro.setVisible(true);
		if (dialogoRegistro.getUsuarioRegistrado() != null) {
			this.usuarioAutenticado = dialogoRegistro.getUsuarioRegistrado();
			dispose();
		}
	}

	public Persona getUsuarioAutenticado() {
		return usuarioAutenticado;
	}
}
