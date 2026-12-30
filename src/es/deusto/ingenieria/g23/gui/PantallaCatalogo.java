package es.deusto.ingenieria.g23.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;

import es.deusto.ingenieria.g23.domain.Administrador;
import es.deusto.ingenieria.g23.domain.Animal;
import es.deusto.ingenieria.g23.domain.Especie;
import es.deusto.ingenieria.g23.domain.EstadoAnimal;
import es.deusto.ingenieria.g23.domain.Persona;
import es.deusto.ingenieria.g23.domain.Usuario;
import es.deusto.ingenieria.g23.db.GestorBD;

public class PantallaCatalogo extends JFrame {
	private static final long serialVersionUID = 1L;
	//IAG (herramienta: GitHub Copilot)
	private static Persona usuarioActual = null;
	private static PantallaCatalogo instanciaActual = null;

	private JPanel panelNorte, panelIzq, panelCentro, panelFiltros, pControles, contenedor;
	private JTextField txtBuscar;
	private JButton btnBuscar, btnPerfil, btnLimpiar;
	private Map<Especie, JCheckBox> checksEspecie;
	private JCheckBox chkDisponibles;
	private List<Animal> animales;
	private GestorBD gestorBD;
	private transient CarruselFotosEspera carruselEspera;

	public PantallaCatalogo() {
		gestorBD = new GestorBD();
		//IAG (herramienta: GitHub Copilot)
		instanciaActual = this;

		setTitle("Catálogo de Adopciones");
		setSize(950, 600);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		// logo de la empresa:
		ImageIcon logoSinEscalar = new ImageIcon("resources/images/logo.jpg");
		setIconImage(logoSinEscalar.getImage());

		// cabecera
		setLayout(new BorderLayout());
		panelNorte = new JPanel(new BorderLayout());
		panelNorte.setBorder(BorderFactory.createEmptyBorder(12, 15, 5, 20));
		panelNorte.setOpaque(true);
		panelNorte.setBackground(Color.WHITE);
		txtBuscar = new JTextField(15);
		btnBuscar = new JButton("Buscar");
		btnBuscar.setFont(new Font("SansSerif", Font.BOLD, 13));
		btnBuscar.setBackground(Color.ORANGE.darker());
		btnBuscar.setForeground(Color.WHITE);
		btnBuscar.setFocusPainted(false);
		btnBuscar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnBuscar.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));

		panelIzq = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 12));
		JLabel lblNombre = new JLabel("Nombre:");
		lblNombre.setFont(new Font("Arial", Font.BOLD, 15));
		panelIzq.add(lblNombre);
		panelIzq.add(txtBuscar);
		panelIzq.add(btnBuscar);
		panelIzq.setOpaque(true);
		panelIzq.setBackground(Color.WHITE);

		ImageIcon imUsuarioSinEscalar = new ImageIcon("resources/images/usuario.jpg");
		Image usuarioEsc = imUsuarioSinEscalar.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
		ImageIcon imUsuario = new ImageIcon(usuarioEsc);

		//IAG (herramienta: GitHub Copilot)
		btnPerfil = new JButton("Iniciar Sesión", imUsuario);
		btnPerfil.setFont(new Font("SansSerif", Font.BOLD, 13));
		btnPerfil.setForeground(Color.ORANGE.darker());
		btnPerfil.setOpaque(true);
		btnPerfil.setBackground(Color.WHITE);
		btnPerfil.setIconTextGap(10);
		btnPerfil.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(Color.YELLOW.darker(), 2),
				BorderFactory.createEmptyBorder(2, 8, 2, 10)));
		btnPerfil.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnPerfil.setContentAreaFilled(false);
		btnPerfil.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				mostrarMenuCuenta();
			}
		});
		actualizarBotonCuenta();

		// boton quienes somos
		JButton btnQuienes = new JButton("Quiénes somos");
		btnQuienes.setFont(new Font("SansSerif", Font.BOLD, 13));
		btnQuienes.setOpaque(true);
		btnQuienes.setForeground(Color.ORANGE.darker());
		btnQuienes.setBackground(Color.WHITE);
		btnQuienes.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(Color.ORANGE.darker(), 2),
				BorderFactory.createEmptyBorder(7, 14, 7, 14)));
		btnQuienes.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnQuienes.setContentAreaFilled(false);
		btnQuienes.addActionListener(e -> new PantallaQuienesSomos(this).setVisible(true));

		// logo y título de la aplicación
				Image logoEsc = logoSinEscalar.getImage().getScaledInstance(60, 52, Image.SCALE_SMOOTH);
				JLabel lblTitulo = new JLabel("Planeta Animal", new ImageIcon(logoEsc), JLabel.LEFT);
				lblTitulo.setIconTextGap(12);

				JPanel panelCuenta = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
				panelCuenta.setBackground(Color.WHITE);
				panelCuenta.add(btnQuienes);
				panelCuenta.add(btnPerfil);
				lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));

				panelNorte.add(panelCuenta, BorderLayout.EAST);
				panelNorte.add(lblTitulo, BorderLayout.WEST);
				panelNorte.add(panelIzq, BorderLayout.CENTER);

				// Panel izquierdo de filtros
				panelFiltros = new JPanel(new BorderLayout());
				panelFiltros.setPreferredSize(new Dimension(210, 0));
				panelFiltros.setBackground(Color.WHITE);

				Border margen = BorderFactory.createEmptyBorder(10, 15, 15, 0);
				Border linea = BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1, true);
				TitledBorder titulo = BorderFactory.createTitledBorder(linea, "Filtros ");
				titulo.setTitleFont(new Font("SansSerif", Font.BOLD, 13));
				titulo.setTitleColor(Color.ORANGE.darker());
				panelFiltros.setBorder(BorderFactory.createCompoundBorder(margen, titulo));
				pControles = new JPanel(new GridLayout(0, 1, 5, 8));
				pControles.setBackground(Color.WHITE);
				pControles.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

				JLabel lblEspecies = new JLabel("Especies :");
				lblEspecies.setFont(new Font("SansSerif", Font.BOLD, 12));
				pControles.add(lblEspecies);

				checksEspecie = new EnumMap<>(Especie.class);
				for (Especie esp : Especie.values()) {
					JCheckBox chk = new JCheckBox(esp.toString());
					chk.setBackground(Color.WHITE);
					chk.setFont(new Font("SansSerif", Font.PLAIN, 13));
					chk.setFocusPainted(false);
					checksEspecie.put(esp, chk);
					pControles.add(chk);
				}

				pControles.add(new JSeparator());

				chkDisponibles = new JCheckBox("Solo disponibles");
				chkDisponibles.setBackground(Color.WHITE);
				chkDisponibles.setFont(new Font("SansSerif", Font.PLAIN, 13));
				chkDisponibles.setFocusPainted(false);

				btnLimpiar = new JButton("Limpiar filtros");
				btnLimpiar.setFont(new Font("SansSerif", Font.PLAIN, 12));
				btnLimpiar.setBackground(Color.WHITE);
				btnLimpiar.setFocusPainted(false);
				btnLimpiar.setCursor(new Cursor(Cursor.HAND_CURSOR));
				Border lineaLimp = BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1, true);
				Border relleno = BorderFactory.createEmptyBorder(6, 10, 6, 10);
				btnLimpiar.setBorder(BorderFactory.createCompoundBorder(lineaLimp, relleno));

				pControles.add(chkDisponibles);
				pControles.add(new JLabel(""));
				pControles.add(btnLimpiar);

				panelFiltros.add(pControles, BorderLayout.NORTH);

				// panel central (scroll)
				panelCentro = new JPanel(new GridLayout(0, 3, 15, 15));
				panelCentro.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
				panelCentro.setBackground(Color.WHITE);
				contenedor = new JPanel(new BorderLayout());
				contenedor.setBackground(Color.WHITE);
				contenedor.add(panelCentro, BorderLayout.NORTH);
				JScrollPane scrollCentro = new JScrollPane(contenedor);
				scrollCentro.setBorder(BorderFactory.createEmptyBorder());
				scrollCentro.getVerticalScrollBar().setUnitIncrement(20);
				add(panelNorte, BorderLayout.NORTH);
				add(panelFiltros, BorderLayout.WEST);
				add(scrollCentro, BorderLayout.CENTER);

				// eventos del buscador y filtros
				btnBuscar.addActionListener(new ActionListener() {
					@Override
					public void actionPerformed(ActionEvent e) {
						mostrarAnimales();
					}
				});

				btnLimpiar.addActionListener(new ActionListener() {
					@Override
					public void actionPerformed(ActionEvent e) {
						txtBuscar.setText("");
						chkDisponibles.setSelected(false);
						for (JCheckBox chk : checksEspecie.values()) {
							chk.setSelected(false);
						}
						mostrarAnimales();
					}
				});

				for (JCheckBox chk : checksEspecie.values()) {
					chk.addActionListener(e -> mostrarAnimales());
				}
				chkDisponibles.addActionListener(e -> mostrarAnimales());
				txtBuscar.addKeyListener(new java.awt.event.KeyAdapter() {
					@Override
					public void keyReleased(java.awt.event.KeyEvent e) {
						mostrarAnimales();
					}
				});

				recargarAnimales();
				carruselEspera = new CarruselFotosEspera(this, animales);
			}

			public void recargarAnimales() {
				animales = gestorBD.getAnimales();
				if (carruselEspera != null) {
					carruselEspera.actualizarAnimales(animales);
				}
				mostrarAnimales();
			}

			public static void refrescarCatalogoSiAbierto() {
				if (instanciaActual != null) {
					instanciaActual.recargarAnimales();
				}
			}

			//IAG (herramienta: GitHub Copilot)
			public static Persona getUsuarioActual() {
				return usuarioActual;
			}

			//IAG (herramienta: GitHub Copilot)
			public static void setUsuarioActual(Persona usuario) {
				usuarioActual = usuario;
				if (instanciaActual != null) {
					instanciaActual.actualizarBotonCuenta();
				}
			}

			//IAG (herramienta: GitHub Copilot)
			public void actualizarBotonCuenta() {
				if (btnPerfil == null) {
					return;
				}
				if (usuarioActual == null) {
					btnPerfil.setText("Iniciar Sesión");
					btnPerfil.setIcon(cargarIconoPerfil(null));
				} else {
					btnPerfil.setText(usuarioActual.getNombre());
					btnPerfil.setIcon(cargarIconoPerfil(usuarioActual));
				}
				btnPerfil.revalidate();
				btnPerfil.repaint();
			}

			private ImageIcon cargarIconoPerfil(Persona usuario) {
				String ruta = "resources/images/usuario.jpg";
				if (usuario != null && usuario.getDni() != null) {
					String dni = usuario.getDni().trim().toUpperCase();
					String[] extensiones = { ".png", ".jpg", ".jpeg", ".gif" };
					for (String ext : extensiones) {
						java.io.File foto = new java.io.File("resources/images/perfiles", dni + ext);
						if (foto.exists()) {
							ruta = foto.getPath();
							break;
						}
					}
				}
				ImageIcon iconoOriginal = new ImageIcon(ruta);
				Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
				return new ImageIcon(imagenEscalada);
			}

			//IAG (herramienta: GitHub Copilot)
			private void mostrarMenuCuenta() {
				if (usuarioActual == null) {
					DialogoLogin dialogoLogin = new DialogoLogin(this, gestorBD);
					dialogoLogin.setVisible(true);
					return;
				}

				JPopupMenu menuCuenta = new JPopupMenu();

				if (usuarioActual instanceof Administrador) {
					JMenuItem itemAdmin = new JMenuItem("Panel de Administración");
					itemAdmin.addActionListener(e -> new PantallaAdministracion(usuarioActual).setVisible(true));
					menuCuenta.add(itemAdmin);
				} else if (usuarioActual instanceof Usuario) {
					JMenuItem itemPerfil = new JMenuItem("Mi Perfil");
					itemPerfil.addActionListener(e -> new PantallaUsuario(usuarioActual).setVisible(true));
					menuCuenta.add(itemPerfil);
				}

				menuCuenta.addSeparator();

				JMenuItem itemCerrarSesion = new JMenuItem("Cerrar sesión");
				itemCerrarSesion.addActionListener(e -> {
					setUsuarioActual(null);
					JOptionPane.showMessageDialog(this,
							"Has cerrado sesión correctamente.",
							"Sesión cerrada", JOptionPane.INFORMATION_MESSAGE);
				});
				menuCuenta.add(itemCerrarSesion);

				menuCuenta.show(btnPerfil, 0, btnPerfil.getHeight());
			}

			//IAG (herramienta: GitHub Copilot)
			public static void abrirFormularioConSesion(Component padre, Animal animal) {
				Window ventanaPadre = (padre instanceof Window)
						? (Window) padre
						: SwingUtilities.getWindowAncestor(padre);

				if (usuarioActual == null) {
					JOptionPane.showMessageDialog(padre,
							"Es necesario tener una cuenta e iniciar sesión para adoptar o pedir cita.",
							"Sesión requerida", JOptionPane.INFORMATION_MESSAGE);

					GestorBD gestor = (instanciaActual != null) ? instanciaActual.gestorBD : new GestorBD();
					DialogoLogin dialogoLogin = new DialogoLogin(ventanaPadre, gestor);
					dialogoLogin.setVisible(true);

					if (usuarioActual == null) {
						return;
					}
				}

				Window ventanaDetalle = (ventanaPadre instanceof PantallaDetalleAnimal) ? ventanaPadre : null;
				new PantallaFormulario(animal, usuarioActual, ventanaDetalle);
			}

			private void abrirDetalle(Animal animal) {
				PantallaDetalleAnimal detalle = new PantallaDetalleAnimal(animal, this);
				detalle.setVisible(true);
			}

			// metodo para mostrar los animales
			private void mostrarAnimales() {
				panelCentro.removeAll();

				String texto = txtBuscar.getText().trim().toLowerCase();
				boolean hayEspecie = false;
				for (JCheckBox chk : checksEspecie.values()) {
					if (chk.isSelected()) {
						hayEspecie = true;
					}
				}

				for (Animal a : animales) {
					if (!a.getNombre().toLowerCase().contains(texto)) {
						continue;
					}
					if (hayEspecie && (a.getEspecie() == null || !checksEspecie.get(a.getEspecie()).isSelected())) {
						continue;
					}
					if (chkDisponibles.isSelected() && a.getEstado() != EstadoAnimal.DISPONIBLE) {
						continue;
					}
					JPanel tarjeta = new JPanel(new BorderLayout(0, 6));
					tarjeta.setPreferredSize(new Dimension(200, 235));
					tarjeta.setOpaque(true);
					tarjeta.setBackground(Color.WHITE);
					tarjeta.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2));
					tarjeta.setCursor(new Cursor(Cursor.HAND_CURSOR));
					tarjeta.addMouseListener(new MouseAdapter() {
						@Override
						public void mouseEntered(MouseEvent e) {
							tarjeta.setBackground(new Color(255, 244, 225));
							tarjeta.setBorder(BorderFactory.createLineBorder(Color.ORANGE.darker(), 2));
						}

						public void mouseExited(MouseEvent e) {
							tarjeta.setBackground(Color.WHITE);
							tarjeta.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2));
						}

						public void mouseClicked(MouseEvent e) {
							abrirDetalle(a);
						}
					});

					// Hueco central para la imagen
					JLabel lblImagen = new JLabel();
					lblImagen.setHorizontalAlignment(JLabel.CENTER);

					String rutaImagen = null;
					if (a.getRutasFotos() != null && !a.getRutasFotos().isEmpty()) {
						rutaImagen = a.getRutasFotos().get(0);
					}
					java.io.File archivoImagen = (rutaImagen != null) ? new java.io.File(rutaImagen) : null;

					if (archivoImagen != null && archivoImagen.exists()) {
						ImageIcon iconoOriginal = new ImageIcon(rutaImagen);
						Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(220, 170, Image.SCALE_SMOOTH);
						lblImagen.setIcon(new ImageIcon(imagenEscalada));
					} else {
						lblImagen.setText("Sin foto");
						lblImagen.setForeground(Color.LIGHT_GRAY);
					}

					tarjeta.add(lblImagen, BorderLayout.CENTER);

					// Datos inferiores
					JLabel lblNombre = new JLabel(a.getNombre());
					lblNombre.setFont(new Font("SansSerif", Font.BOLD, 15));

					String textoRaza = String.valueOf(a.getEspecie());
					if (a.getRaza() != null && !a.getRaza().trim().isEmpty()) {
						textoRaza = a.getRaza() + " - " + a.getEspecie();
					}
					JLabel lblRaza = new JLabel(textoRaza);
					lblRaza.setFont(new Font("SansSerif", Font.PLAIN, 12));
					lblRaza.setForeground(Color.DARK_GRAY);

					// Preparar texto y color del estado
					String textoEstado = "Sin estado";
					Color colorEstado = new Color(180, 110, 0);
					if (a.getEstado() != null) {
						textoEstado = a.getEstado().toString().replace("_", " ").toLowerCase();
						textoEstado = textoEstado.substring(0, 1).toUpperCase() + textoEstado.substring(1);
					}

					if (a.getEstado() == EstadoAnimal.DISPONIBLE) {
						colorEstado = new Color(45, 106, 79);
					} else if (a.getEstado() == EstadoAnimal.ADOPTADO) {
						colorEstado = new Color(170, 50, 50);
					}

					JLabel lblEstado = new JLabel("● " + textoEstado);
					lblEstado.setFont(new Font("SansSerif", Font.BOLD, 12));
					lblEstado.setForeground(colorEstado);

					JPanel pDatos = new JPanel(new GridLayout(3, 1));
					pDatos.setOpaque(false);
					pDatos.add(lblNombre);
					pDatos.add(lblRaza);
					pDatos.add(lblEstado);
					tarjeta.add(pDatos, BorderLayout.SOUTH);

					panelCentro.add(tarjeta);
				}

				if (panelCentro.getComponentCount() == 0) {
					panelCentro.add(new JLabel("No hay animales que cumplan la búsqueda"));
				}

				panelCentro.revalidate();
				panelCentro.repaint();
			}

			public static void main(String[] args) {
				new GestorBD().inicializarSiNoExiste();
				PantallaCatalogo v = new PantallaCatalogo();
				v.setVisible(true);
			}
		}