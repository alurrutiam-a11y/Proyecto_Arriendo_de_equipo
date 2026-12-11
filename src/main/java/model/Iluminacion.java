package model;

public class Iluminacion extends Equipo {

    public static final String TIPO = "Iluminación";
    public static final int ID_TIPO = 3;
    public static final String PREFIJO = "ILU";
    public static final int CAPACIDAD_MAXIMA = 10;

    public static final int POTENCIA_MIN = 50;
    public static final int POTENCIA_MAX = 1000;

    private int potenciaWatts;
    private boolean incluyeTripode;

    public Iluminacion(String codigo, String marca, String modelo, int diasArriendo, Cliente cliente,
                       int potenciaWatts, boolean incluyeTripode) {
        this(0, codigo, marca, modelo, diasArriendo, EstadoEquipo.RESERVADO, cliente,
                potenciaWatts, incluyeTripode);
    }

    public Iluminacion(int id, String codigo, String marca, String modelo, int diasArriendo,
                       EstadoEquipo estado, Cliente cliente, int potenciaWatts, boolean incluyeTripode) {
        super(id, codigo, marca, modelo, diasArriendo, estado, cliente);
        setPotenciaWatts(potenciaWatts);
        this.incluyeTripode = incluyeTripode;
    }

    public int getPotenciaWatts() {
        return potenciaWatts;
    }

    public void setPotenciaWatts(int potenciaWatts) {
        if (potenciaWatts < POTENCIA_MIN || potenciaWatts > POTENCIA_MAX) {
            throw new IllegalArgumentException("La potencia debe estar entre "
                    + POTENCIA_MIN + " y " + POTENCIA_MAX + " W.");
        }
        this.potenciaWatts = potenciaWatts;
    }

    public boolean isIncluyeTripode() {
        return incluyeTripode;
    }

    public void setIncluyeTripode(boolean incluyeTripode) {
        this.incluyeTripode = incluyeTripode;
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

    // $12.000 + $20 por watt + $5.000 por día si incluye trípode
    @Override
    public double calcularTarifaDiaria() {
        double tarifa = 12000 + 20.0 * potenciaWatts;
        if (incluyeTripode) {
            tarifa += 5000;
        }
        return tarifa;
    }

    @Override
    public double calcularCostoSeguro() {
        return calcularCostoTotal() * PORCENTAJE_SEGURO;
    }
}