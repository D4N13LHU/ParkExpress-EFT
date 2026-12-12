package com.duoc.parkexpress.controller;

import com.parkexpress.exception.PersistenciaException;
import com.parkexpress.exception.ReglaNegocioException;
import com.parkexpress.model.Vehiculo;
import com.parkexpress.repository.EstacionamientoRepository;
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
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class MainController {
    @FXML private TextField txtBuscar;
    @FXML private Label lblCuposAutos;
    @FXML private Label lblCuposMotos;
    @FXML private TableView<Vehiculo> tablaVehiculos;
    @FXML private TableColumn<Vehiculo, String> colTicket;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colPatente;
    @FXML private TableColumn<Vehiculo, String> colDetalle;
    @FXML private TableColumn<Vehiculo, String> colCliente;
    @FXML private TableColumn<Vehiculo, Integer> colHoras;
    @FXML private TableColumn<Vehiculo, String> colEstado;
    @FXML private TableColumn<Vehiculo, String> colConvenio;
    @FXML private TableColumn<Vehiculo, String> colTotal;

    private EstacionamientoRepository repository;
    private final ObservableList<Vehiculo> listaObservable = FXCollections.observableArrayList();
    private FilteredList<Vehiculo> listaFiltrada;

    public void setRepository(EstacionamientoRepository repository) {
        this.repository = repository;
        cargarDatos();
    }

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarFiltroEnTiempoReal();
    }

    private void configurarColumnas() {
        colTicket.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigoTicket()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipoVehiculo()));
        colPatente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPatente()));
        colDetalle.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().obtenerDetalleEspecifico()));
        colCliente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCliente().toString()));
        colHoras.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getHorasEstadia()));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado().name()));
        colConvenio.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().isDescuentoAplicado() ? "Sí (10%)" : "No"));
        colTotal.setCellValueFactory(data -> new SimpleStringProperty(String.format("$%,.0f", data.getValue().calcularTotalPagar())));
    }

    private void configurarFiltroEnTiempoReal() {
        listaFiltrada = new FilteredList<>(listaObservable, p -> true);
        txtBuscar.textProperty().addListener((obs, valorAnterior, valorNuevo) -> {
            String filtro = valorNuevo == null ? "" : valorNuevo.trim().toLowerCase();
            listaFiltrada.setPredicate(v -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                return v.getCodigoTicket().toLowerCase().contains(filtro)
                        || v.getPatente().toLowerCase().contains(filtro)
                        || v.getTipoVehiculo().toLowerCase().contains(filtro)
                        || v.getEstado().name().toLowerCase().contains(filtro)
                        || v.getCliente().getNombreCompleto().toLowerCase().contains(filtro)
                        || v.getCliente().getRut().toLowerCase().contains(filtro);
            });
        });

        SortedList<Vehiculo> listaOrdenada = new SortedList<>(listaFiltrada);
        listaOrdenada.comparatorProperty().bind(tablaVehiculos.comparatorProperty());
        tablaVehiculos.setItems(listaOrdenada);
    }

    private void cargarDatos() {
        try {
            listaObservable.setAll(repository.obtenerTodosVehiculos());
            actualizarIndicadoresCupos();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    private void actualizarIndicadoresCupos() {
        long autosActivos = repository.contarAutomovilesActivos();
        long motosActivas = repository.contarMotocicletasActivas();
        lblCuposAutos.setText("Automóviles activos: " + autosActivos + " / " + EstacionamientoRepository.CAPACIDAD_MAX_AUTOMOVILES);
        lblCuposMotos.setText("Motocicletas activas: " + motosActivas + " / " + EstacionamientoRepository.CAPACIDAD_MAX_MOTOCICLETAS);
    }

    @FXML
    private void handleNuevoVehiculo() {
        abrirFormularioVehiculo(null);
    }

    @FXML
    private void handleEditarVehiculo() {
        Vehiculo seleccionado = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un vehículo de la tabla para editar.");
            return;
        }
        abrirFormularioVehiculo(seleccionado);
    }

    private void abrirFormularioVehiculo(Vehiculo vehiculoEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/parkexpress/view/VehiculoForm.fxml"));
            Parent root = loader.load();

            VehiculoFormController controller = loader.getController();
            controller.inicializarDatos(repository, vehiculoEditar);

            Stage stage = new Stage();
            stage.setTitle(vehiculoEditar == null ? "Registrar Ingreso de Vehículo" : "Editar Registro " + vehiculoEditar.getCodigoTicket());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.showAndWait();

            cargarDatos();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Interfaz", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void handleAvanzarEstado() {
        Vehiculo seleccionado = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un vehículo para avanzar su estado.");
            return;
        }
        try {
            repository.avanzarEstadoVehiculo(seleccionado.getCodigoTicket());
            cargarDatos();
        } catch (ReglaNegocioException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Operación no permitida", e.getMessage());
        }
    }

    @FXML
    private void handleExtenderEstadia() {
        Vehiculo seleccionado = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un vehículo para extender su estadía.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Extender Estadía");
        dialog.setHeaderText("Ticket: " + seleccionado.getCodigoTicket() + " | Horas actuales: " + seleccionado.getHorasEstadia());
        dialog.setContentText("Ingrese horas extra a sumar (máximo 24 hrs totales):");

        Optional<String> resultado = dialog.showAndWait();
        if (resultado.isPresent()) {
            try {
                int horasExtra = Integer.parseInt(resultado.get().trim());
                repository.extenderEstadiaVehiculo(seleccionado.getCodigoTicket(), horasExtra);
                cargarDatos();
            } catch (NumberFormatException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Dato inválido", "Debe ingresar un número entero válido de horas.");
            } catch (ReglaNegocioException | PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.WARNING, "Regla de Negocio", e.getMessage());
            }
        }
    }

    @FXML
    private void handleAplicarConvenio() {
        Vehiculo seleccionado = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un vehículo para aplicar descuento de convenio.");
            return;
        }
        try {
            repository.aplicarConvenioVehiculo(seleccionado.getCodigoTicket());
            cargarDatos();
        } catch (ReglaNegocioException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Regla de Negocio", e.getMessage());
        }
    }

    @FXML
    private void handleEliminarVehiculo() {
        Vehiculo seleccionado = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un vehículo de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Eliminar registro " + seleccionado.getCodigoTicket() + "?");
        confirmacion.setContentText("Patente: " + seleccionado.getPatente() + ". Esta acción no se puede deshacer.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminarVehiculo(seleccionado.getCodigoTicket());
                cargarDatos();
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void handleGestionarClientes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/parkexpress/view/ClienteView.fxml"));
            Parent root = loader.load();

            ClienteController controller = loader.getController();
            controller.setRepository(repository);

            Stage stage = new Stage();
            stage.setTitle("Gestión de Clientes - ParkExpress");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.showAndWait();

            cargarDatos();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Interfaz", "No se pudo abrir la gestión de clientes: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}