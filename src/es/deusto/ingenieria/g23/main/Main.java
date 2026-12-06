package es.deusto.ingenieria.g23.main;

import javax.swing.SwingUtilities;
import es.deusto.ingenieria.g23.gui.PantallaCatalogo;
import es.deusto.ingenieria.g23.jbdc.GestorBD;

public class Main {

	public static void main(String[] args) {
		GestorBD bd = new GestorBD();
		bd.inicializarSiNoExiste();

		SwingUtilities.invokeLater(() -> new PantallaCatalogo().setVisible(true));
	}
}