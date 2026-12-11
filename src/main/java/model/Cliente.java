package model;

import org.example.proyecto_arriendo_de_equipo.Reglas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

public class Cliente {

    private static final Pattern RUT_LIMPIO = Pattern.compile("^\\d{7,8}[0-9K]$");
    private static final Pattern TELEFONO = Pattern.compile("^\\d{9}$");
    private static final Pattern NOMBRE = Pattern.compile("^[\\p{L}][\\p{L} .'-]*$");

    private int id;
    private String rut;
    private String nombre;
    private String telefono;
    private final List<Equipo> equipos = new ArrayList<>();

    public Cliente(String rut, String nombre, String telefono) {
        this(0, rut, nombre, telefono);
    }

    public Cliente(int id, String rut, String nombre, String telefono) {
        setId(id);
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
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

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT no puede estar vacío.");
        }
        String limpio = rut.replace(".", "").replace("-", "").replace(" ", "").toUpperCase();
        if (!RUT_LIMPIO.matcher(limpio).matches()) {
            throw new IllegalArgumentException("El RUT no tiene un formato válido (ej. 12.345.678-5).");
        }
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char digito = limpio.charAt(limpio.length() - 1);
        if (calcularDigitoVerificador(cuerpo) != digito) {
            throw new IllegalArgumentException("El dígito verificador del RUT no es correcto.");
        }
        this.rut = cuerpo + "-" + digito;
    }

    static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.digit(cuerpo.charAt(i), 10) * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return (char) ('0' + resto);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío.");
        }
        String limpio = nombre.trim();
        if (limpio.length() > 100 || !NOMBRE.matcher(limpio).matches()) {
            throw new IllegalArgumentException("El nombre solo puede contener letras y espacios (máximo 100 caracteres).");
        }
        this.nombre = limpio;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("El teléfono no puede estar vacío.");
        }
        String limpio = telefono.replace(" ", "");
        if (!TELEFONO.matcher(limpio).matches()) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = limpio;
    }

    public List<Equipo> getEquipos() {
        return Collections.unmodifiableList(equipos);
    }

    public void agregarEquipo(Equipo equipo) {
        equipos.add(equipo);
    }

    /** R4: true si la regla está activa y el cliente tiene 3 o más equipos asociados. */
    public boolean tieneDescuento() {
        return Reglas.R4_DESCUENTO_POR_CANTIDAD && equipos.size() >= Reglas.R4_MIN_EQUIPOS;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Cliente otro && Objects.equals(rut, otro.rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }

    @Override
    public String toString() {
        return rut + " - " + nombre;
    }
}