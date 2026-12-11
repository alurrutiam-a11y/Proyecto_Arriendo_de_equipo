package model;

public abstract class Equipo implements Asegurable {

    public static final int DIAS_MIN = 1;
    public static final int DIAS_MAX = 30;

    private int id;
    private final String codigo;
    private String marca;
    private String modelo;
    private int diasArriendo;
    private EstadoEquipo estado;
    private Cliente cliente;
    
}
