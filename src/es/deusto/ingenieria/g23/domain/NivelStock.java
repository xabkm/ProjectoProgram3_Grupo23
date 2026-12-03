//codigo usado con la ayuda y supervision de una IA (GitHub Copilot)
package es.deusto.ingenieria.g23.domain;

/** Cuánto stock queda de un producto. Lo calcula Producto.getNivel() y la tabla lo pinta de un color. */
public enum NivelStock {
	AGOTADO("Agotado"),
	BAJO("Bajo"),
	NORMAL("Normal"),
	ALTO("Alto");

	private final String etiqueta;

	NivelStock(String etiqueta) {
		this.etiqueta = etiqueta;
	}

	@Override
	public String toString() {
		return etiqueta;
	}
}
