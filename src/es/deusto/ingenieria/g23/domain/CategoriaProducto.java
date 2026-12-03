//codigo usado con la ayuda y supervision de una IA (GitHub Copilot)
package es.deusto.ingenieria.g23.domain;

public enum CategoriaProducto {
	COMIDA("Comida"),
	MEDICINA("Medicina"),
	HIGIENE("Higiene"),
	ACCESORIOS("Accesorios"),
	OTROS("Otros");

	private final String etiqueta;

	CategoriaProducto(String etiqueta) {
		this.etiqueta = etiqueta;
	}

	@Override
	public String toString() {
		return etiqueta;
	}
}
