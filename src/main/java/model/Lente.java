package model;

public enum Lente {
    FIJO("Fijo"),
    ZOOM("Zoom"),
    GRAN_ANGULAR("Gran angular"),
    TELEOBJETIVO("Teleobjetivo");

    private final String etiqueta;

    Lente(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
