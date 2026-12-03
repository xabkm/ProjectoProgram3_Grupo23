//codigo usado con la ayuda y supervision de una IA (GitHub Copilot)
package es.deusto.ingenieria.g23.domain;

/**
 * Error controlado del inventario. El mensaje explica qué ha fallado y por qué,
 * de forma que se pueda enseñar tal cual al usuario con un JOptionPane.
 */
public class InventarioException extends Exception {

	private static final long serialVersionUID = 1L;

	public InventarioException(String mensaje) {
		super(mensaje);
	}

	public InventarioException(String mensaje, Throwable causa) {
		super(mensaje, causa);
	}
}
