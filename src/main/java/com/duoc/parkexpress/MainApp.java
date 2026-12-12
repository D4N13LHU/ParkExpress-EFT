package com.duoc.parkexpress;

import com.parkexpress.controller.MainController;
import com.parkexpress.dao.ClienteDAO;
import com.parkexpress.dao.ClienteDAOImpl;
import com.parkexpress.dao.VehiculoDAO;
import com.parkexpress.dao.VehiculoDAOImpl;
import com.parkexpress.repository.EstacionamientoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            ClienteDAO clienteDAO = new ClienteDAOImpl();
            VehiculoDAO vehiculoDAO = new VehiculoDAOImpl();
            EstacionamientoRepository repository = new EstacionamientoRepository(vehiculoDAO, clienteDAO);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/parkexpress/view/MainView.fxml"));
            Parent root = loader.load();

            MainController controller = loader.getController();
            controller.setRepository(repository);

            primaryStage.setTitle("ParkExpress - Sistema de Gestión de Estacionamiento");
            primaryStage.setScene(new Scene(root));
            primaryStage.show();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error de Inicialización");
            alert.setHeaderText("No se pudo iniciar la aplicación");
            alert.setContentText("Verifique la conexión a MySQL en ConexionBD.java:\n" + e.getMessage());
            alert.showAndWait();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}