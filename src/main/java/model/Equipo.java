package model;
import org.example.proyecto_arriendo_de_equipo.Reglas;

import java.util.regex.Pattern;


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

    protected Equipo(int id, String codigo, String marca, String modelo, int diasArriendo,
                     EstadoEquipo estado, Cliente cliente) {
        setId(id);
        this.codigo = validarCodigo(codigo);
        setMarca(marca);
        setModelo(modelo);
        setDiasArriendo(diasArriendo);
        setEstado(estado);
        setCliente(cliente);
    }

    private String validarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        String limpio = codigo.trim().toUpperCase();
        String prefijo = getPrefijoCodigo();
        if (!Pattern.matches(prefijo + "-\\d{4}", limpio)) {
            throw new IllegalArgumentException("El código debe tener el formato " + prefijo
                    + "-0000 (" + prefijo + ", guion y 4 dígitos). Ejemplo: " + prefijo + "-0123.");
        }
        return limpio;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo no puede estar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public int getDiasArriendo() {
        return diasArriendo;
    }

    public void setDiasArriendo(int diasArriendo) {
        if (diasArriendo < DIAS_MIN || diasArriendo > DIAS_MAX) {
            throw new IllegalArgumentException("Los días de arriendo deben estar entre "
                    + DIAS_MIN + " y " + DIAS_MAX + ".");
        }
        this.diasArriendo = diasArriendo;
    }

    public EstadoEquipo getEstado() {
        return estado;
    }

    public void setEstado(EstadoEquipo estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede estar vacío.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El equipo debe estar asociado a un cliente.");
        }
        this.cliente = cliente;
    }

    public abstract String getTipo();

    public abstract int getIdTipo();

    public abstract String getPrefijoCodigo();
    public abstract int getCapacidadMaxima();

    public abstract double calcularTarifaDiaria();

    public double calcularCostoBase() {
        return calcularTarifaDiaria() * diasArriendo;
    }

    public double getDescuento() {
        return cliente.tieneDescuento() ? Reglas.R4_PORCENTAJE : 0;
    }

    public double calcularCostoTotal() {
        return calcularCostoBase() * (1 - getDescuento());
    }
}