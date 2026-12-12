package com.duoc.parkexpress.controller;

import com.parkexpress.exception.PersistenciaException;
import com.parkexpress.exception.ReglaNegocioException;
import com.parkexpress.exception.ValidacionException;
import com.parkexpress.model.Cliente;
import com.parkexpress.repository.EstacionamientoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ClienteController {
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colCorreo;

    private EstacionamientoRepository repository;
    private final ObservableList<Cliente> listaClientes = FXCollections.observableArrayList();

    public void setRepository(EstacionamientoRepository repository) {
        this.repository = repository;
        cargarClientes();
    }

    @FXML
    public void initialize() {
        colRut.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRut()));
        colNombre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNombreCompleto()));
        colTelefono.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTelefono()));
        colCorreo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCorreo()));
        tablaClientes.setItems(listaClientes);

        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                txtRut.setText(seleccionado.getRut());
                txtRut.setDisable(true);
                txtNombre.setText(seleccionado.getNombreCompleto());
                txtTelefono.setText(seleccionado.getTelefono());
                txtCorreo.setText(seleccionado.getCorreo());
            }
        });
    }

    private void cargarClientes() {
        try {
            listaClientes.setAll(repository.listarClientes());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void handleRegistrarCliente() {
        try {
            Cliente nuevo = new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText(), txtCorreo.getText());
            repository.registrarCliente(nuevo);
            cargarClientes();
            handleLimpiar();
        } catch (ValidacionException | ReglaNegocioException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Error al registrar cliente", e.getMessage());
        }
    }

    @FXML
    private void handleActualizarCliente() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un cliente de la tabla para actualizar.");
            return;
        }
        try {
            Cliente actualizado = new Cliente(seleccionado.getRut(), txtNombre.getText(), txtTelefono.getText(), txtCorreo.getText());
            repository.actualizarCliente(actualizado);
            cargarClientes();
            handleLimpiar();
        } catch (ValidacionException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Error al actualizar cliente", e.getMessage());
        }
    }

    @FXML
    private void handleEliminarCliente() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un cliente de la tabla para eliminar.");
            return;
        }
        try {
            repository.eliminarCliente(seleccionado.getRut());
            cargarClientes();
            handleLimpiar();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo eliminar", e.getMessage());
        }
    }

    @FXML
    private void handleLimpiar() {
        txtRut.clear();
        txtRut.setDisable(false);
        txtNombre.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        tablaClientes.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleCerrar() {
        Stage stage = (Stage) txtRut.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}