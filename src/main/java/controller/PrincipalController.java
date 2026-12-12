package controller;
import dao.ClienteDAOimp;
import dao.EquipoDAOimp;
import dao.PersistenciaException;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.*;
import org.example.proyecto_arriendo_de_equipo.App;
import org.example.proyecto_arriendo_de_equipo.ArriendoService;

import java.io.IOException;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;

public class PrincipalController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final String TODOS = "Todos";

    private final ArriendoService servicio = new ArriendoService(new EquipoDAOimp(), new ClienteDAOimp());

    private final ObservableList<Equipo> equipos = FXCollections.observableArrayList();
    private FilteredList<Equipo> filtrados;

    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;

    @FXML private TableView<Equipo> tabla;
    @FXML private TableColumn<Equipo, String> colCodigo;
    @FXML private TableColumn<Equipo, String> colTipo;
    @FXML private TableColumn<Equipo, String> colCliente;
    @FXML private TableColumn<Equipo, Integer> colDias;
    @FXML private TableColumn<Equipo, String> colEstado;
    @FXML private TableColumn<Equipo, Double> colCosto;
    @FXML private TableColumn<Equipo, String> colDescuento;
    @FXML private TableColumn<Equipo, Double> colSeguro;

    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().toString()));
        colDias.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDiasArriendo()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().toString()));
        colCosto.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().calcularCostoTotal()));
        colDescuento.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDescuento() > 0 ? "-" + Math.round(c.getValue().getDescuento() * 100) + " %" : "—"));
        colSeguro.setCellValueFactory(c -> new SimpleObjectProperty<>(seguroDe(c.getValue())));
        colCosto.setCellFactory(col -> celdaMoneda());
        colSeguro.setCellFactory(col -> celdaMoneda());
        tabla.setPlaceholder(new Label("No hay equipos para mostrar."));

        // I2: cada fila se distingue según el estado del equipo.
        tabla.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Equipo equipo, boolean vacia) {
                super.updateItem(equipo, vacia);
                getStyleClass().removeAll("fila-reservado", "fila-arrendado", "fila-devuelto");
                if (!vacia && equipo != null) {
                    getStyleClass().add(claseFila(equipo.getEstado()));
                }
            }
        });

        // RF3 + I3: la búsqueda en tiempo real se combina con el filtro por tipo.
        filtrados = new FilteredList<>(equipos, e -> true);
        SortedList<Equipo> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);

        cbFiltroTipo.setItems(FXCollections.observableArrayList(
                TODOS, Camara.TIPO, Dron.TIPO, Iluminacion.TIPO));
        cbFiltroTipo.setValue(TODOS);
        cbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());

        cargarTabla();
    }


    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Equipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un equipo de la tabla para editar.");
            return;
        }
        try {
            servicio.validarEditable(seleccionado);
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        Equipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un equipo de la tabla para eliminar.");
            return;
        }
        try {
            servicio.validarEditable(seleccionado);
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el equipo " + describir(seleccionado) + "? Esta acción no se puede deshacer.",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.getDialogPane().getStylesheets().add(App.hojaEstilos());
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.YES) {
            return;
        }
        try {
            servicio.eliminarEquipo(seleccionado);
            cargarTabla();
            mostrarExito("Equipo " + describir(seleccionado) + " eliminado correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Equipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un equipo de la tabla para avanzar su estado.");
            return;
        }
        try {
            servicio.avanzarEstado(seleccionado);
            cargarTabla();
            mostrarExito("Equipo " + seleccionado.getCodigo() + " ahora está "
                    + seleccionado.getEstado() + ".");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void abrirFormulario(Equipo equipo) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/formulario-view.fxml"));
            Parent raiz = loader.load();
            FormularioController formulario = loader.getController();
            formulario.configurar(servicio, equipo);

            Stage ventana = new Stage();
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setTitle(equipo == null ? "Registrar equipo" : "Editar equipo");
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();

            if (formulario.isGuardado()) {
                cargarTabla();
                mostrarExito(formulario.getMensajeResultado());
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }


    private void cargarTabla() {
        try {
            equipos.setAll(servicio.listarEquipos());
        } catch (PersistenciaException e) {
            equipos.clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
        actualizarIndicadores();
    }

    private void actualizarIndicadores() {
        double total = 0;
        for (Equipo equipo : equipos) {
            total += equipo.calcularCostoTotal();
        }
        lblCantidad.setText(String.valueOf(equipos.size()));
        lblTotal.setText(formatearMoneda(total));
    }

    private void aplicarFiltro() {
        String tipo = cbFiltroTipo.getValue();
        String consulta = normalizar(txtBuscar.getText());
        String consultaRut = consulta.replace(".", "");

        filtrados.setPredicate(equipo -> {
            boolean coincideTipo = tipo == null || TODOS.equals(tipo) || tipo.equals(equipo.getTipo());
            if (!coincideTipo) {
                return false;
            }
            if (consulta.isEmpty()) {
                return true;
            }
            Cliente cliente = equipo.getCliente();
            return normalizar(equipo.getCodigo()).contains(consulta)
                    || normalizar(cliente.getRut()).contains(consultaRut)
                    || normalizar(cliente.getNombre()).contains(consulta)
                    || cliente.getTelefono().contains(consulta);
        });
    }

    private String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String sinTildes = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.toLowerCase(LOCALE_CL);
    }

    private double seguroDe(Equipo equipo) {
        return equipo instanceof Asegurable asegurable ? asegurable.calcularCostoSeguro() : 0;
    }

    private String claseFila(EstadoEquipo estado) {
        switch (estado) {
            case RESERVADO:
                return "fila-reservado";
            case ARRENDADO:
                return "fila-arrendado";
            default:
                return "fila-devuelto";
        }
    }

    private TableCell<Equipo, Double> celdaMoneda() {
        TableCell<Equipo, Double> celda = new TableCell<>() {
            @Override
            protected void updateItem(Double valor, boolean vacia) {
                super.updateItem(valor, vacia);
                setText(vacia || valor == null ? null : formatearMoneda(valor));
            }
        };
        celda.getStyleClass().add("celda-moneda");
        return celda;
    }

    private String describir(Equipo equipo) {
        return equipo.getCodigo() + " (" + equipo.getTipo() + ")";
    }

    private String formatearMoneda(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-exito");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-error");
    }

    private void mostrarMensaje(String mensaje, String clase) {
        lblMensaje.getStyleClass().setAll("mensaje", clase);
        lblMensaje.setText(mensaje);
    }
}
