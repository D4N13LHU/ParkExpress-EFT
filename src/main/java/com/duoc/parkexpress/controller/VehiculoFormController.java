package com.duoc.parkexpress.controller;

import com.parkexpress.exception.PersistenciaException;
import com.parkexpress.exception.ReglaNegocioException;
import com.parkexpress.exception.ValidacionException;
import com.parkexpress.model.*;
import com.parkexpress.repository.EstacionamientoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class VehiculoFormController {
    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtTicket;
    @FXML private ComboBox<String> cmbTipoVehiculo;
    @FXML private TextField txtPatente;
    @FXML private TextField txtHoras;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private VBox panelAutomovil;
    @FXML private ComboBox<TipoCarroceria> cmbCarroceria;
    @FXML private TextField txtPuertas;
    @FXML private VBox panelMotocicleta;
    @FXML private TextField txtCilindrada;
    @FXML private ComboBox<TipoMoto> cmbTipoMoto;

    private EstacionamientoRepository repository;
    private Vehiculo vehiculoEditar;

    @FXML
    public void initialize() {
        cmbTipoVehiculo.setItems(FXCollections.observableArrayList("AUTOMOVIL", "MOTOCICLETA"));
        cmbCarroceria.setItems(FXCollections.observableArrayList(TipoCarroceria.values()));
        cmbTipoMoto.setItems(FXCollections.observableArrayList(TipoMoto.values()));

        panelAutomovil.managedProperty().bind(panelAutomovil.visibleProperty());
        panelMotocicleta.managedProperty().bind(panelMotocicleta.visibleProperty());

        cmbTipoVehiculo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarPanelTipo(nuevo));
        cmbTipoVehiculo.setValue("AUTOMOVIL");
    }

    private void actualizarPanelTipo(String tipo) {
        boolean esAuto = "AUTOMOVIL".equals(tipo);
        panelAutomovil.setVisible(esAuto);
        panelMotocicleta.setVisible(!esAuto);
    }

    public void inicializarDatos(EstacionamientoRepository repository, Vehiculo vehiculoEditar) {
        this.repository = repository;
        this.vehiculoEditar = vehiculoEditar;

        try {
            cmbCliente.setItems(FXCollections.observableArrayList(repository.listarClientes()));
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar clientes", e.getMessage());
        }

        if (vehiculoEditar == null) {
            lblTituloFormulario.setText("Nuevo Ingreso de Vehículo");
            txtTicket.setText(repository.generarSiguienteCodigoTicket());
            cmbCarroceria.setValue(TipoCarroceria.SEDAN);
            cmbTipoMoto.setValue(TipoMoto.URBANA);
        } else {
            lblTituloFormulario.setText("Editar Registro (" + vehiculoEditar.getCodigoTicket() + ")");
            txtTicket.setText(vehiculoEditar.getCodigoTicket());
            txtTicket.setDisable(true);
            cmbTipoVehiculo.setValue(vehiculoEditar.getTipoVehiculo());
            cmbTipoVehiculo.setDisable(true);
            txtPatente.setText(vehiculoEditar.getPatente());
            txtHoras.setText(String.valueOf(vehiculoEditar.getHorasEstadia()));

            cmbCliente.getItems().stream()
                    .filter(c -> c.getRut().equals(vehiculoEditar.getCliente().getRut()))
                    .findFirst()
                    .ifPresent(cmbCliente::setValue);

            if (vehiculoEditar instanceof Automovil auto) {
                cmbCarroceria.setValue(auto.getTipoCarroceria());
                txtPuertas.setText(String.valueOf(auto.getNumeroPuertas()));
            } else if (vehiculoEditar instanceof Motocicleta moto) {
                txtCilindrada.setText(String.valueOf(moto.getCilindrada()));
                cmbTipoMoto.setValue(moto.getTipoMoto());
            }
        }
    }

    @FXML
    private void handleGuardar() {
        try {
            String ticket = txtTicket.getText();
            String tipo = cmbTipoVehiculo.getValue();
            String patente = txtPatente.getText();
            Cliente cliente = cmbCliente.getValue();

            if (txtHoras.getText() == null || txtHoras.getText().trim().isEmpty()) {
                throw new ValidacionException("Debe ingresar las horas de estadía.");
            }
            int horas = Integer.parseInt(txtHoras.getText().trim());

            Vehiculo vehiculoConstruido;
            if ("AUTOMOVIL".equals(tipo)) {
                if (txtPuertas.getText() == null || txtPuertas.getText().trim().isEmpty()) {
                    throw new ValidacionException("Debe ingresar el número de puertas del automóvil.");
                }
                int puertas = Integer.parseInt(txtPuertas.getText().trim());
                TipoCarroceria carroceria = cmbCarroceria.getValue();

                if (vehiculoEditar == null) {
                    vehiculoConstruido = new Automovil(ticket, patente, horas, cliente, carroceria, puertas);
                } else {
                    vehiculoConstruido = new Automovil(ticket, patente, horas, vehiculoEditar.getEstado(),
                            vehiculoEditar.isDescuentoAplicado(), cliente, carroceria, puertas);
                }
            } else {
                if (txtCilindrada.getText() == null || txtCilindrada.getText().trim().isEmpty()) {
                    throw new ValidacionException("Debe ingresar la cilindrada en cc de la motocicleta.");
                }
                int cilindrada = Integer.parseInt(txtCilindrada.getText().trim());
                TipoMoto tipoMoto = cmbTipoMoto.getValue();

                if (vehiculoEditar == null) {
                    vehiculoConstruido = new Motocicleta(ticket, patente, horas, cliente, cilindrada, tipoMoto);
                } else {
                    vehiculoConstruido = new Motocicleta(ticket, patente, horas, vehiculoEditar.getEstado(),
                            vehiculoEditar.isDescuentoAplicado(), cliente, cilindrada, tipoMoto);
                }
            }

            if (vehiculoEditar == null) {
                repository.registrarVehiculo(vehiculoConstruido);
            } else {
                repository.actualizarVehiculo(vehiculoConstruido);
            }

            cerrarVentana();
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Formato numérico inválido",
                    "Verifique que horas, número de puertas y cilindrada sean números enteros válidos.");
        } catch (ValidacionException | ReglaNegocioException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de Datos", e.getMessage());
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtTicket.getScene().getWindow();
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