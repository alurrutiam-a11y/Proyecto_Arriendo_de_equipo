package model;

public enum EstadoEquipo {

    RESERVADO(1, "Reservado"),
    ARRENDADO(2, "Arrendado"),
    DEVUELTO(3, "Devuelto");

    private final int id;
    private final String etiqueta;

    EstadoEquipo(int id, String etiqueta) {
        this.id = id;
        this.etiqueta = etiqueta;

    }

    public int getId() {
        return id;
    }

    public EstadoEquipo siguiente() {
        return this == DEVUELTO ? null : values()[ordinal() + 1];

    }
    public boolean esUltimo() {
        return this == DEVUELTO;
    }

    public static EstadoEquipo desdeId(int id) {
        for (EstadoEquipo estado : values()) {
            if (estado.id == id) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado desconocido: " + id);
    }

    @Override
    public String toString() {
        return etiqueta;
    }


}
