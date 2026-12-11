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

    public Dron(String codigo, String marca, String modelo, int diasArriendo, Cliente cliente,
                int autonomiaMinutos, int alcanceMetros) {
        this(0, codigo, marca, modelo, diasArriendo, EstadoEquipo.RESERVADO, cliente,
                autonomiaMinutos, alcanceMetros);
    }

    public Dron(int id, String codigo, String marca, String modelo, int diasArriendo,
                EstadoEquipo estado, Cliente cliente, int autonomiaMinutos, int alcanceMetros) {
        super(id, codigo, marca, modelo, diasArriendo, estado, cliente);
        setAutonomiaMinutos(autonomiaMinutos);
        setAlcanceMetros(alcanceMetros);
    }

    public int getAutonomiaMinutos() {
        return autonomiaMinutos;
    }

    public void setAutonomiaMinutos(int autonomiaMinutos) {
        if (autonomiaMinutos < AUTONOMIA_MIN || autonomiaMinutos > AUTONOMIA_MAX) {
            throw new IllegalArgumentException("La autonomía debe estar entre "
                    + AUTONOMIA_MIN + " y " + AUTONOMIA_MAX + " minutos.");
        }
        this.autonomiaMinutos = autonomiaMinutos;
    }

    public int getAlcanceMetros() {
        return alcanceMetros;
    }

    public void setAlcanceMetros(int alcanceMetros) {
        if (alcanceMetros < ALCANCE_MIN || alcanceMetros > ALCANCE_MAX) {
            throw new IllegalArgumentException("El alcance debe estar entre "
                    + ALCANCE_MIN + " y " + ALCANCE_MAX + " metros.");
        }
        this.alcanceMetros = alcanceMetros;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int getIdTipo() {
        return ID_TIPO;
    }

    @Override
    public String getPrefijoCodigo() {
        return PREFIJO;
    }

    @Override
    public int getCapacidadMaxima() {
        return CAPACIDAD_MAXIMA;
    }

    @Override
    public double calcularTarifaDiaria() {
        return 25000 + 300.0 * autonomiaMinutos + 1.0 * alcanceMetros;
    }

    @Override
    public double calcularCostoSeguro() {
        return calcularCostoTotal() * PORCENTAJE_SEGURO;
    }
}