package cl.eternaluz.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.event.ActionEvent;

import java.io.IOException;

public class MenuController {

    @FXML
    public void abrirPersonas(ActionEvent event) {
        cambiarPantalla("/view/personas-view.fxml", event);
    }

    @FXML
    public void abrirServicios(ActionEvent event) {
        cambiarPantalla("/view/servicios-view.fxml", event);
    }

    @FXML
    public void abrirSolicitudes(ActionEvent event) {
        cambiarPantalla("/view/solicitudes-view.fxml", event);
    }

    @FXML
    public void abrirSolicitudFamiliar(ActionEvent event) {
        cambiarPantalla("/view/solicitud-familiar-view.fxml", event);
    }

    @FXML
    public void abrirResumen(ActionEvent event) {
        cambiarPantalla("/view/resumen-view.fxml", event);
    }

    private void cambiarPantalla(String archivoFXML, ActionEvent event) {

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(archivoFXML));
            Scene scene = new Scene(loader.load());

            Stage stage = (Stage) ((javafx.scene.Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void salir() {
        Platform.exit();
    }
}