package controller;


import dao.PersistenciaException;
import model.*;
import org.example.proyecto_arriendo_de_equipo.ArriendoService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.List;

public class FormularioController {

    private static final String SI = "Sí";
    private static final String NO = "No";

    @FXML private Label lblTitulo;
    @FXML private Label lblEstado;
    @FXML private Label lblMensaje;

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtDias;

    // Datos propios de la cámara
    @FXML private TextField txtMegapixeles;
    @FXML private ComboBox<Lente> cbLente;

    // Datos propios del dron
    @FXML private TextField txtAutonomia;
    @FXML private TextField txtAlcance;

    // Datos propios de la iluminación
    @FXML private TextField txtPotencia;
    @FXML private ComboBox<String> cbTripode;

    // Cliente
    @FXML private CheckBox chkClienteNuevo;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;

    @FXML private Button btnGuardar;

    private ArriendoService servicio;
    /** Equipo que se está editando; null cuando el formulario registra uno nuevo. */
    private Equipo original;
    private boolean guardado;
    private String mensajeResultado = "";

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Camara.TIPO, Dron.TIPO, Iluminacion.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        cbLente.setItems(FXCollections.observableArrayList(Lente.values()));
        cbTripode.setItems(FXCollections.observableArrayList(SI, NO));

        chkClienteNuevo.selectedProperty().addListener((obs, anterior, actual) -> actualizarCamposCliente());

        actualizarCamposPorTipo();
        actualizarCamposCliente();
    }

    public void configurar(ArriendoService servicio, Equipo equipo) {
        this.servicio = servicio;
        this.original = equipo;

        List<Cliente> clientes = List.of();
        try {
            clientes = servicio.listarClientes();
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
        cbCliente.setItems(FXCollections.observableArrayList(clientes));

        if (equipo == null) {
            lblTitulo.setText("Registrar equipo");
            lblEstado.setText(EstadoEquipo.RESERVADO.toString());
            if (clientes.isEmpty()) {
                chkClienteNuevo.setSelected(true);
            }
        } else {
            cargarEquipo(equipo);
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    public String getMensajeResultado() {
        return mensajeResultado;
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onGuardar() {
        try {
            Equipo equipo = construirEquipo();
            if (original == null) {
                servicio.registrarEquipo(equipo);
                mensajeResultado = "Equipo " + equipo.getCodigo() + " registrado correctamente.";
            } else {
                servicio.modificarEquipo(equipo);
                mensajeResultado = "Equipo " + equipo.getCodigo() + " actualizado correctamente.";
            }
            guardado = true;
            cerrar();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    // ---------------------------------------------------------------- apoyo

    private void cargarEquipo(Equipo equipo) {
        lblTitulo.setText("Editar equipo " + equipo.getCodigo());
        lblEstado.setText(equipo.getEstado().toString());

        cbTipo.setValue(equipo.getTipo());
        cbTipo.setDisable(true);

        // El identificador no es editable.
        txtCodigo.setText(equipo.getCodigo());
        txtCodigo.setEditable(false);
        txtCodigo.getStyleClass().add("campo-bloqueado");

        txtMarca.setText(equipo.getMarca());
        txtModelo.setText(equipo.getModelo());
        txtDias.setText(String.valueOf(equipo.getDiasArriendo()));

        if (equipo instanceof Camara camara) {
            txtMegapixeles.setText(String.valueOf(camara.getMegapixeles()));
            cbLente.setValue(camara.getLente());
        } else if (equipo instanceof Dron dron) {
            txtAutonomia.setText(String.valueOf(dron.getAutonomiaMinutos()));
            txtAlcance.setText(String.valueOf(dron.getAlcanceMetros()));
        } else if (equipo instanceof Iluminacion iluminacion) {
            txtPotencia.setText(String.valueOf(iluminacion.getPotenciaWatts()));
            cbTripode.setValue(iluminacion.isIncluyeTripode() ? SI : NO);
        }

        // El cliente de un equipo registrado no se cambia desde la edición.
        cbCliente.setValue(equipo.getCliente());
        chkClienteNuevo.setDisable(true);
        cbCliente.setDisable(true);
    }

    private Equipo construirEquipo() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de equipo.");
        }
        Cliente cliente = obtenerCliente();

        String codigo = txtCodigo.getText();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        int dias = leerEntero(txtDias.getText(), "Días de arriendo: debe ser un número entero.");

        // En edición se conserva el id, el estado y el cliente del equipo original.
        int id = original == null ? 0 : original.getId();
        EstadoEquipo estado = original == null ? EstadoEquipo.RESERVADO : original.getEstado();

        if (Camara.TIPO.equals(tipo)) {
            int mp = leerEntero(txtMegapixeles.getText(), "Megapíxeles: debe ser un número entero.");
            return new Camara(id, codigo, marca, modelo, dias, estado, cliente, mp, cbLente.getValue());
        }
        if (Dron.TIPO.equals(tipo)) {
            int autonomia = leerEntero(txtAutonomia.getText(), "Autonomía: debe ser un número entero.");
            int alcance = leerEntero(txtAlcance.getText(), "Alcance: debe ser un número entero.");
            return new Dron(id, codigo, marca, modelo, dias, estado, cliente, autonomia, alcance);
        }
        int potencia = leerEntero(txtPotencia.getText(), "Potencia: debe ser un número entero.");
        if (cbTripode.getValue() == null) {
            throw new IllegalArgumentException("Selecciona si el equipo incluye trípode (Sí o No).");
        }
        return new Iluminacion(id, codigo, marca, modelo, dias, estado, cliente,
                potencia, SI.equals(cbTripode.getValue()));
    }

    private Cliente obtenerCliente() {
        if (original != null) {
            return original.getCliente();
        }
        if (chkClienteNuevo.isSelected()) {
            return new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
        }
        Cliente seleccionado = cbCliente.getValue();
        if (seleccionado == null) {
            throw new IllegalArgumentException("Selecciona un cliente registrado o marca \"Registrar cliente nuevo\".");
        }
        return seleccionado;
    }

    /** RF6: solo quedan habilitados los datos propios del tipo elegido. */
    private void actualizarCamposPorTipo() {
        String tipo = cbTipo.getValue();
        boolean esCamara = Camara.TIPO.equals(tipo);
        boolean esDron = Dron.TIPO.equals(tipo);
        boolean esIluminacion = Iluminacion.TIPO.equals(tipo);

        habilitar(esCamara, txtMegapixeles, cbLente);
        habilitar(esDron, txtAutonomia, txtAlcance);
        habilitar(esIluminacion, txtPotencia, cbTripode);
    }

    private void actualizarCamposCliente() {
        boolean nuevo = chkClienteNuevo.isSelected();
        cbCliente.setDisable(original != null || nuevo);
        habilitar(nuevo && original == null, txtRut, txtNombre, txtTelefono);
    }

    private void habilitar(boolean habilitado, Node... campos) {
        for (Node campo : campos) {
            campo.setDisable(!habilitado);
        }
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void mostrarError(String mensaje) {
        lblMensaje.getStyleClass().setAll("mensaje", "mensaje-error");
        lblMensaje.setText(mensaje);
    }

    private void cerrar() {
        ((Stage) btnGuardar.getScene().getWindow()).close();
    }
}
