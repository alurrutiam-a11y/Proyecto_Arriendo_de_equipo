package model;

public class Camara extends Equipo {

    public static final String TIPO = "Cámara";
    public static final int ID_TIPO = 1;
    public static final String PREFIJO = "CAM";
    public static final int CAPACIDAD_MAXIMA = 8;

    public static final int MP_MIN = 12;
    public static final int MP_MAX = 108;

    private int megapixeles;
    private Lente lente;

    public Camara(String codigo, String marca, String modelo, int diasArriendo, Cliente cliente,
                  int megapixeles, Lente lente) {
        this(0, codigo, marca, modelo, diasArriendo, EstadoEquipo.RESERVADO, cliente, megapixeles, lente);
    }

    public Camara(int id, String codigo, String marca, String modelo, int diasArriendo,
                  EstadoEquipo estado, Cliente cliente, int megapixeles, Lente lente) {
        super(id, codigo, marca, modelo, diasArriendo, estado, cliente);
        setMegapixeles(megapixeles);
        setLente(lente);
    }

    public int getMegapixeles() {
        return megapixeles;
    }

    public void setMegapixeles(int megapixeles) {
        if (megapixeles < MP_MIN || megapixeles > MP_MAX) {
            throw new IllegalArgumentException("Los megapíxeles deben estar entre " + MP_MIN + " y " + MP_MAX + ".");
        }
        this.megapixeles = megapixeles;
    }

    public Lente getLente() {
        return lente;
    }

    public void setLente(Lente lente) {
        if (lente == null) {
            throw new IllegalArgumentException("Selecciona el tipo de lente.");
        }
        this.lente = lente;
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

    // $15.000 hasta 24 MP, $22.000 de 25 a 48 MP, $30.000 sobre 48 MP; teleobjetivo +$3.000/día
    @Override
    public double calcularTarifaDiaria() {
        double tarifa;
        if (megapixeles <= 24) {
            tarifa = 15000;
        } else if (megapixeles <= 48) {
            tarifa = 22000;
        } else {
            tarifa = 30000;
        }
        if (lente == Lente.TELEOBJETIVO) {
            tarifa += 3000;
        }
        return tarifa;
    }

    @Override
    public double calcularCostoSeguro() {
        return calcularCostoTotal() * PORCENTAJE_SEGURO;
    }
}