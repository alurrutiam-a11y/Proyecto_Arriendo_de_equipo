package model;

public class Dron extends Equipo {
    public static final String TIPO = "Dron";
    public static final int ID_TIPO = 2;
    public static final String PREFIJO = "DRO";
    public static final int CAPACIDAD_MAXIMA = 5;

    public static final int AUTONOMIA_MIN = 15;
    public static final int AUTONOMIA_MAX = 60;
    public static final int ALCANCE_MIN = 500;
    public static final int ALCANCE_MAX = 10000;

    private int autonomiaMinutos;
    private int alcanceMetros;


}
