package es.deusto.ingenieria.g23.gui;

import java.awt.AWTEvent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import es.deusto.ingenieria.g23.domain.Animal;
import es.deusto.ingenieria.g23.domain.EstadoAnimal;

// IAG gemini

public class CarruselFotosEspera extends JPanel implements Runnable {

    private static final long serialVersionUID = 1L;

    private static final long TIEMPO_INACTIVIDAD_MS = 8000L;
    private static final long DURACION_DIAPOSITIVA_MS = 4500L;

    private final JFrame ventanaPadre;
    private volatile List<Animal> listaAnimales;
    private final List<Animal> animalesDisponibles;

    private volatile boolean ejecutando = true;
    private volatile boolean modoEsperaActivo = false;
    private volatile long ultimaActividadTimestamp;

    private int indiceActual = 0;
    private Image imagenActual;
    private Animal animalActual;
    private String fraseActual;
    private long ultimoCambioDiapositiva = 0L;

    private JLabel lblBanner;
    private JLabel lblFoto;
    private JLabel lblTituloAnimal;
    private JLabel lblInfoExtra;
    private JPanel panelFicha;

    private final String[] reclamosAdopcion = {
        "¡ADÓPTAME! Estoy buscando un hogar lleno de cariño",
        "¿Me llevas a casa contigo? Prometo ser tu mejor compañía",
        "¡ADÓPTAME! Dale una segunda oportunidad a un amigo fiel",
        "Te estoy esperando... Haz clic en cualquier lugar para conocerme",
        "¡ADÓPTAME! Un pequeño gesto cambia toda mi vida"
    };

    private final Random random = new Random();
    private final AWTEventListener detectorActividadGlobal;

    public CarruselFotosEspera(JFrame ventanaPadre, List<Animal> listaAnimales) {
        this.ventanaPadre = ventanaPadre;
        this.listaAnimales = (listaAnimales != null) ? new ArrayList<>(listaAnimales) : new ArrayList<>();
        this.animalesDisponibles = new ArrayList<>();
        this.ultimaActividadTimestamp = System.currentTimeMillis();

        setOpaque(true);
        setBackground(new Color(24, 32, 48));
        setVisible(false);

        inicializarInterfaz();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                registrarActividad();
            }
        });

        detectorActividadGlobal = new AWTEventListener() {
            @Override
            public void eventDispatched(AWTEvent event) {
                if (!ventanaPadre.isVisible()) {
                    return;
                }
                registrarActividad();
            }
        };

        long mascaraEventos = AWTEvent.MOUSE_EVENT_MASK
                | AWTEvent.MOUSE_MOTION_EVENT_MASK
                | AWTEvent.KEY_EVENT_MASK
                | AWTEvent.MOUSE_WHEEL_EVENT_MASK;

        Toolkit.getDefaultToolkit().addAWTEventListener(detectorActividadGlobal, mascaraEventos);

        ventanaPadre.setGlassPane(this);

        Thread hiloCarrusel = new Thread(this, "Hilo-Carrusel-Espera-Catalogo");
        hiloCarrusel.setDaemon(true);
        hiloCarrusel.start();
    }

    private void inicializarInterfaz() {
        setLayout(new BorderLayout(0, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 40, 18, 40));

        // frase de adopción
        lblBanner = new JLabel("¡ADÓPTAME!", SwingConstants.CENTER);
        lblBanner.setOpaque(true);
        lblBanner.setBackground(new Color(230, 74, 59));
        lblBanner.setForeground(Color.WHITE);
        lblBanner.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblBanner.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        add(lblBanner, BorderLayout.NORTH);

        // foto del animal
        JPanel panelFotoCentro = new JPanel(new GridBagLayout());
        panelFotoCentro.setBackground(new Color(24, 32, 48));
        
        lblFoto = new JLabel("", SwingConstants.CENTER);
        lblFoto.setOpaque(true);
        lblFoto.setBackground(Color.WHITE);
        lblFoto.setForeground(Color.WHITE);
        lblFoto.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblFoto.setPreferredSize(new Dimension(360, 360));
        lblFoto.setMinimumSize(new Dimension(360, 360));
        lblFoto.setMaximumSize(new Dimension(360, 360));
        
        panelFotoCentro.add(lblFoto);
        add(panelFotoCentro, BorderLayout.CENTER);

        
        // informacion del animal + aviso de salida
        JPanel panelSur = new JPanel(new BorderLayout(0, 8));
        panelSur.setBackground(new Color(24, 32, 48));

        panelFicha = new JPanel(new GridLayout(2, 1, 0, 4));
        panelFicha.setBackground(new Color(45, 58, 82));
        panelFicha.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        lblTituloAnimal = new JLabel("", SwingConstants.CENTER);
        lblTituloAnimal.setForeground(Color.WHITE);
        lblTituloAnimal.setFont(new Font("SansSerif", Font.BOLD, 24));

        lblInfoExtra = new JLabel("", SwingConstants.CENTER);
        lblInfoExtra.setForeground(new Color(210, 220, 235));
        lblInfoExtra.setFont(new Font("SansSerif", Font.PLAIN, 15));

        panelFicha.add(lblTituloAnimal);
        panelFicha.add(lblInfoExtra);

        JLabel lblAviso = new JLabel(
                "Mueve el ratón o pulsa cualquier tecla para volver al catálogo",
                SwingConstants.CENTER
        );
        lblAviso.setForeground(new Color(160, 175, 195));
        lblAviso.setFont(new Font("SansSerif", Font.ITALIC, 13));

        panelSur.add(panelFicha, BorderLayout.CENTER);
        panelSur.add(lblAviso, BorderLayout.SOUTH);
        add(panelSur, BorderLayout.SOUTH);
    }

    private void actualizarContenido() {
    	if (fraseActual != null) {
    	    lblBanner.setText(fraseActual);
    	} else {
    	    lblBanner.setText("¡ADÓPTAME!");
    	}
    	
    	// Gemini (para escalar bien la foto)
    	if (imagenActual != null) {
            int lado = 360; // Tamaño del cuadrado
            int imgW = imagenActual.getWidth(this);
            int imgH = imagenActual.getHeight(this);

            Image imagenParaMostrar = imagenActual;
            if (imgW > 0 && imgH > 0) {
                double escala = Math.min((double) lado / imgW, (double) lado / imgH);
                int nuevoW = Math.max(1, (int) (imgW * escala));
                int nuevoH = Math.max(1, (int) (imgH * escala));
                imagenParaMostrar = imagenActual.getScaledInstance(nuevoW, nuevoH, Image.SCALE_SMOOTH);
            }

            lblFoto.setBackground(Color.white);
            lblFoto.setIcon(new ImageIcon(imagenParaMostrar));
            lblFoto.setText(null);


        } else {
            lblFoto.setIcon(null);
            lblFoto.setBorder(null);
            if (animalActual != null) {
                lblFoto.setText(animalActual.getNombre());
            } else {
                lblFoto.setText("Refugio de Animales");
            }        
        }

        if (animalActual != null) {
            panelFicha.setVisible(true);
            lblTituloAnimal.setText(
                    animalActual.getNombre() + "  •  " + animalActual.getEspecie()
                            + " (" + animalActual.getRaza() + ")"
            );

            String infoExtra = calcularTextoEdad(animalActual.getFechaNacimiento())
                    + "   |   " + animalActual.getDescripcion();
            if (infoExtra.length() > 85) {
                infoExtra = infoExtra.substring(0, 82) + "...";
            }
            lblInfoExtra.setText(infoExtra);
        } else {
            panelFicha.setVisible(false);
        }

        
    }

    public synchronized void registrarActividad() {
        ultimaActividadTimestamp = System.currentTimeMillis();
        if (modoEsperaActivo) {
            modoEsperaActivo = false;
            SwingUtilities.invokeLater(() -> {
                setCursor(Cursor.getDefaultCursor());
                setVisible(false);
                ventanaPadre.repaint();
            });
        }
    }

    //IAG (herramienta: Antigravity)
    //ADAPTADO (actualización segura entre hilos de la lista de animales del carrusel al recargar el catálogo)
    public void actualizarAnimales(List<Animal> nuevosAnimales) {
        this.listaAnimales = (nuevosAnimales != null) ? new ArrayList<>(nuevosAnimales) : new ArrayList<>();
    }

    private void actualizarListaDisponibles() {
        animalesDisponibles.clear();
        List<Animal> snapshot = this.listaAnimales;
        for (Animal a : snapshot) {
            if (a != null && a.getEstado() == EstadoAnimal.DISPONIBLE) {
                animalesDisponibles.add(a);
            }
        }
    }

    private void avanzarDiapositiva() {
        actualizarListaDisponibles();
        if (animalesDisponibles.isEmpty()) {
            animalActual = null;
            imagenActual = null;
            fraseActual = "¡ADÓPTAME! Todos nuestros peludos te esperan pronto";
            return;
        }

        if (indiceActual >= animalesDisponibles.size()) {
            indiceActual = 0;
        }

        animalActual = animalesDisponibles.get(indiceActual);
        indiceActual = (indiceActual + 1) % animalesDisponibles.size();

        fraseActual = reclamosAdopcion[random.nextInt(reclamosAdopcion.length)];

        imagenActual = null;
        List<String> rutas = animalActual.getRutasFotos();
        if (rutas != null && !rutas.isEmpty()) {
            String rutaElegida = rutas.get(random.nextInt(rutas.size()));
            File ficheroFoto = new File(rutaElegida);
            if (ficheroFoto.exists()) {
                imagenActual = new ImageIcon(rutaElegida).getImage();
            } else if (getClass().getClassLoader().getResource(rutaElegida) != null) {
                imagenActual = new ImageIcon(getClass().getClassLoader().getResource(rutaElegida)).getImage();
            }
        }
    }

    @Override
    public void run() {
        while (ejecutando) {
            try {
                Thread.sleep(500L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }

            if (!ventanaPadre.isDisplayable() || !ventanaPadre.isVisible()) {
                continue;
            }

            long ahora = System.currentTimeMillis();

            if (!modoEsperaActivo && (ahora - ultimaActividadTimestamp >= TIEMPO_INACTIVIDAD_MS)) {
                modoEsperaActivo = true;
                indiceActual = 0;
                avanzarDiapositiva();
                ultimoCambioDiapositiva = ahora;

                SwingUtilities.invokeLater(() -> {
                    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    actualizarContenido();
                    setVisible(true);
                });
            }

            if (modoEsperaActivo && (ahora - ultimoCambioDiapositiva >= DURACION_DIAPOSITIVA_MS)) {
                avanzarDiapositiva();
                ultimoCambioDiapositiva = ahora;
                SwingUtilities.invokeLater(this::actualizarContenido);
            }
        }
    }

    public void detener() {
        ejecutando = false;
        Toolkit.getDefaultToolkit().removeAWTEventListener(detectorActividadGlobal);
    }

    private String calcularTextoEdad(LocalDate fechaNacimiento) {
        if (fechaNacimiento == null) {
            return "Edad desconocida";
        }
        Period p = Period.between(fechaNacimiento, LocalDate.now());
        if (p.getYears() > 0) {
            if (p.getYears() == 1) {
                return p.getYears() + " año";
            } else {
                return p.getYears() + " años";
            }
        }
        return Math.max(1, p.getMonths()) + " meses";
    }
}