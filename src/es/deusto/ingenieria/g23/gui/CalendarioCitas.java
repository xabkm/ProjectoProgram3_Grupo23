package es.deusto.ingenieria.g23.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Window;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import es.deusto.ingenieria.g23.domain.Animal;
import es.deusto.ingenieria.g23.domain.CitaAgenda;
import es.deusto.ingenieria.g23.domain.EstadoCita;
import es.deusto.ingenieria.g23.domain.Persona;
import es.deusto.ingenieria.g23.domain.TipoCita;
import es.deusto.ingenieria.g23.db.GestorBD;
import java.util.ArrayList;
import java.util.List;

public class CalendarioCitas extends JPanel{

	private static final long serialVersionUID = 1L;

	private YearMonth mesActual;
    private LocalDate fechaSeleccionada;
    private JLabel lblMesAnio;
    private JPanel pnlDias;
    private JLabel lblSeleccion;
    private JButton btnConfirmar;
    
    private TipoCita tipoCitaSeleccion;
    private LocalTime horaCitaSeleccion;
    
    private Animal animal;
    private Persona persona;
    private GestorBD gestorBD;
    private Window ventanaDetalle;
    
    public CalendarioCitas() {
        this(null, null, null, null);
    }

	public CalendarioCitas(Animal animal, Persona persona, GestorBD gestorBD) {
		this(animal, persona, gestorBD, null);
	}

	public CalendarioCitas(Animal animal, Persona persona, GestorBD gestorBD, Window ventanaDetalle) {
		this.animal = animal;
	    this.persona = persona;
	    this.gestorBD = gestorBD;
	    this.ventanaDetalle = ventanaDetalle;
		this.mesActual = YearMonth.now();
		this.setLayout(new BorderLayout());
		this.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		
		JPanel cabecera = new JPanel(new BorderLayout());
		JButton btnMesAnterior = new JButton("");	
		Image mesAnterior = new ImageIcon("resources/images/btnMesAnterior.png").getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
		btnMesAnterior.setIcon(new ImageIcon(mesAnterior));
		Image mesSiguiente = new ImageIcon("resources/images/btnMesSiguiente.png").getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
		JButton btnMesSiguiente = new JButton("");
		btnMesSiguiente.setIcon(new ImageIcon(mesSiguiente));
		lblMesAnio = new JLabel("", SwingConstants.CENTER);
		
		btnMesAnterior.addActionListener(e ->{
			mesActual = mesActual.minusMonths(1);
			actualizarCalendario();
		});
		
		btnMesSiguiente.addActionListener(e ->{
			mesActual = mesActual.plusMonths(1);
			actualizarCalendario();
		});
		
		cabecera.add(btnMesAnterior, BorderLayout.WEST);
		cabecera.add(lblMesAnio, BorderLayout.CENTER);
		cabecera.add(btnMesSiguiente, BorderLayout.EAST);
		this.add(cabecera, BorderLayout.NORTH);
		
		this.pnlDias = new JPanel(new GridLayout(0, 7, 5, 5));
		this.add(pnlDias, BorderLayout.CENTER);
		
		JPanel parteBaja = new JPanel(new BorderLayout());
		lblSeleccion = new JLabel("Selecciona un dia para la cita:");
		btnConfirmar = new JButton("Confirmar Cita");
		btnConfirmar.setEnabled(false);
		
		btnConfirmar.addActionListener(e -> {
			JComboBox<TipoCita> comboTipoCita = new JComboBox<>(TipoCita.values());
			JComboBox<LocalTime> comboHoraCita = new JComboBox<>();
			for (int i = 9; i <=18;i++) {
				comboHoraCita.addItem(LocalTime.of(i, 0));
				comboHoraCita.addItem(LocalTime.of(i, 30));
			};
			
			JPanel panelCita = new JPanel(new GridLayout(0, 1, 5, 5));
			panelCita.add(new JLabel("Selecciona el tipo de cita:"));
			panelCita.add(comboTipoCita);
			panelCita.add(new JLabel("Selecciona la hora:"));
			panelCita.add(comboHoraCita);
			
			//IAG(Gemini) para ayudar en como hacerlo y arreglar cosas
			int opcion = JOptionPane.showConfirmDialog(this,panelCita, "Tipo de Cita", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
			if (opcion == JOptionPane.OK_OPTION) {
				tipoCitaSeleccion = (TipoCita) comboTipoCita.getSelectedItem();
				horaCitaSeleccion = (LocalTime) comboHoraCita.getSelectedItem();
				
				if (gestorBD != null && animal != null && persona != null) {
					LocalDateTime fechaHoraCita = fechaSeleccionada.atTime(horaCitaSeleccion);
					List<CitaAgenda> citasExistentes = (gestorBD != null) ? gestorBD.getCitas() : new ArrayList<>();

					if (estaOcupado(citasExistentes, fechaHoraCita)) {
						LocalDateTime huecoLibre = buscarPrimerHuecoLibre(
								citasExistentes, fechaHoraCita, fechaSeleccionada.plusDays(30));

						if (huecoLibre == null) {
							JOptionPane.showMessageDialog(this,
									"No hay huecos libres en los próximos 30 días.",
									"Agenda completa", JOptionPane.WARNING_MESSAGE);
							return;
						}

						int aceptarHueco = JOptionPane.showConfirmDialog(this,
								"La hora elegida (" + fechaSeleccionada + " a las " + horaCitaSeleccion + ") ya está ocupada.\n"
										+ "El primer hueco libre es el " + huecoLibre.toLocalDate()
										+ " a las " + huecoLibre.toLocalTime() + ".\n¿Quieres reservar ese hueco?",
								"Hueco alternativo", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

						if (aceptarHueco != JOptionPane.YES_OPTION) {
							return;
						}

						fechaSeleccionada = huecoLibre.toLocalDate();
						horaCitaSeleccion = huecoLibre.toLocalTime();
						fechaHoraCita = huecoLibre;
					}

					if (gestorBD != null && animal != null && persona != null) {
						CitaAgenda cita = new CitaAgenda(
								idCita(),
								fechaHoraCita,
								tipoCitaSeleccion,
								animal,
								persona,
								EstadoCita.PENDIENTE
						);

						gestorBD.insertarCita(cita);
					}};
				
				String seleccion = null;
				switch (tipoCitaSeleccion) {
				    case VETERINARIO:
				        seleccion = "Veterinario";
				        break;
				    case ENTREVISTA_ADOPCION:
				        seleccion = "Entrevista de Adopción";
				        break;
				    case PASEO:
				        seleccion = "Paseo";
				        break;
				    case VISITA_PADRINO:
				        seleccion = "Visita al Padrino";
				        break;
				    case OTRO:
				        seleccion = "Otro";
				        break;
				}
			
				
				
				JOptionPane.showMessageDialog(this, "Cita de " + seleccion + " reservada para el " + fechaSeleccionada +" a las "+horaCitaSeleccion, "Confirmación", JOptionPane.INFORMATION_MESSAGE);
				Window ventana = SwingUtilities.getWindowAncestor(this);
				if (ventana != null) {
					ventana.dispose();
				}
				if (ventanaDetalle != null) {
					ventanaDetalle.dispose();
				}
				PantallaCatalogo.refrescarCatalogoSiAbierto();
			}
			
			
			
		});
		
		parteBaja.add(lblSeleccion, BorderLayout.CENTER);
		parteBaja.add(btnConfirmar, BorderLayout.EAST);
		this.add(parteBaja, BorderLayout.SOUTH);
		
		actualizarCalendario();
		
	}
	
		
	private String idCita() {
		int id = 0;
		for (CitaAgenda cita : gestorBD.getCitas()) {
			// IAG GEMINI: Para que no haya errores si borramos una cita
			try {
				id = Math.max(id, Integer.parseInt(cita.getId().substring(1)));
			} catch (NumberFormatException e) {
				// Ignorar IDs con otro formato
			}
		}
		return "C" + (id + 1);
	}
	
	private LocalDateTime buscarPrimerHuecoLibre(List<CitaAgenda> citasExistentes,
			 LocalDateTime fechaHoraActual,
			 LocalDate fechaLimite) {

		if (!estaOcupado(citasExistentes, fechaHoraActual)) {
			return fechaHoraActual;

		} else if (fechaHoraActual.toLocalDate().isAfter(fechaLimite)) {
			return null;
			// recursividad si esta ocupado se mira el siguiente hueco
			} else {
			LocalDateTime siguienteHueco = calcularSiguienteTramo(fechaHoraActual);
			return buscarPrimerHuecoLibre(citasExistentes, siguienteHueco, fechaLimite);
		}
	}

	private boolean estaOcupado(List<CitaAgenda> citasExistentes, LocalDateTime fechaHora) {
		for (CitaAgenda cita : citasExistentes) {
			if (cita.getFechaHora() != null
					&& cita.getEstado() != EstadoCita.CANCELADA
					&& cita.getFechaHora().equals(fechaHora)) {
				return true;
			}
		}
		return false;
	}

	private LocalDateTime calcularSiguienteTramo(LocalDateTime fechaHora) {
		LocalTime hora = fechaHora.toLocalTime();
		if (hora.isBefore(LocalTime.of(9, 0))) {
			return fechaHora.toLocalDate().atTime(9, 0);
		} else if (hora.isBefore(LocalTime.of(18, 30))) {
			return fechaHora.plusMinutes(30);
		} else {
			return fechaHora.toLocalDate().plusDays(1).atTime(9, 0);
		}
	}
	//IAG(Gemini) sin modificar(solo cambiar nombre de variables)
    private void actualizarCalendario() {
    	pnlDias.removeAll();

        // Título del mes y año en español
        String nombreMes = mesActual.getMonth().getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es-ES"));
        nombreMes = nombreMes.substring(0, 1).toUpperCase() + nombreMes.substring(1);
        lblMesAnio.setText(nombreMes + " " + mesActual.getYear());

        // Cabecera de los días de la semana (Sáb y Dom en rojo)
        String[] diasSemana = {"Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom"};
        for (int i = 0; i < diasSemana.length; i++) {
            JLabel lblDia = new JLabel(diasSemana[i], SwingConstants.CENTER);
            lblDia.setFont(new Font("SansSerif", Font.BOLD, 12));
            if (i >= 5) { // 5 = Sáb, 6 = Dom
                lblDia.setForeground(new Color(198, 40, 40));
            }
            pnlDias.add(lblDia);
        }

        // Huecos en blanco hasta el primer día del mes
        int primerDiaSemana = mesActual.atDay(1).getDayOfWeek().getValue(); // 1=Lunes ... 7=Domingo
        for (int i = 1; i < primerDiaSemana; i++) {
        	pnlDias.add(new JLabel(""));
        }

        // Botones para cada día del mes
        LocalDate hoy = LocalDate.now();
        int totalDias = mesActual.lengthOfMonth();

        for (int dia = 1; dia <= totalDias; dia++) {
            LocalDate fecha = mesActual.atDay(dia);
            JButton btnDia = new JButton(String.valueOf(dia));
            btnDia.setFocusPainted(false);

            boolean esFinDeSemana = fecha.getDayOfWeek() == DayOfWeek.SATURDAY
                                 || fecha.getDayOfWeek() == DayOfWeek.SUNDAY;

            // Color base para fines de semana
            if (esFinDeSemana) {
                btnDia.setBackground(new Color(255, 235, 238)); // Fondo rojizo suave
                btnDia.setForeground(new Color(183, 28, 28));   // Texto rojo oscuro
            }

            // Bloquear fechas pasadas
            if (fecha.isBefore(hoy)) {
                btnDia.setEnabled(false);
            }

            // Resaltar día seleccionado y día actual
            if (fecha.equals(fechaSeleccionada)) {
                btnDia.setBackground(new Color(76, 175, 80));
                btnDia.setForeground(Color.WHITE);
            } else if (fecha.equals(hoy)) {
                btnDia.setBorder(BorderFactory.createLineBorder(new Color(33, 150, 243), 2));
            }

            btnDia.addActionListener(e -> {
                fechaSeleccionada = fecha;
                lblSeleccion.setText("Fecha elegida: " + fechaSeleccionada);
                btnConfirmar.setEnabled(true);
                actualizarCalendario();
            });

            pnlDias.add(btnDia);
        }

        pnlDias.revalidate();
        pnlDias.repaint();
    }	
	
    
    public LocalDate getFechaSeleccionada() {
        return fechaSeleccionada;
    }
	
	//codigo para probar el calendario
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame ventana = new JFrame("Calendario de Adopción");
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.setSize(450, 380);
            ventana.setLocationRelativeTo(null);
            ventana.add(new CalendarioCitas());
            ventana.setVisible(true);
        });
    }

}
