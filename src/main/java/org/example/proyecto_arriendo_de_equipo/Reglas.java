package org.example.proyecto_arriendo_de_equipo;

public final class Reglas {

    public static final boolean R1_AVANCE_DE_ESTADO = false;

    public static final boolean R2_LIMITE_POR_CLIENTE = false;
    public static final int MAX_EQUIPOS_POR_CLIENTE = 3;

    public static final boolean R3_CAPACIDAD_POR_TIPO = false;

    public static final boolean R4_DESCUENTO_POR_CANTIDAD = false;
    public static final int R4_MIN_EQUIPOS = 3;
    public static final double R4_PORCENTAJE = 0.10;

    private Reglas() {
    }
}