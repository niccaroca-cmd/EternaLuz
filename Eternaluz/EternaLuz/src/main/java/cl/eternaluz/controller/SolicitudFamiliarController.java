package cl.eternaluz.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class SolicitudFamiliarController {
    @FXML private TextField txtRutFamiliar;
    @FXML private TextField txtNombreFamiliar;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;

    @FXML private TextField txtRutFallecido;
    @FXML private TextField txtNombreFallecido;
    @FXML private TextField txtApellidoFallecido;

    @FXML private ComboBox<String> cbModalidad;
    @FXML private ComboBox<String> cbPaquete;

    @FXML private TextField txtObservaciones;
    @FXML private Label lblMensaje;

    @FXML
    public  void initialize(){
        cbModalidad.getItems().addAll("sepultura", "cremacion");
        cbPaquete.getItems().addAll("Básico", "Medio", "Premium");
    }
    @FXML
    private void enviarSolicitud() {

        if (txtRutFamiliar.getText().isEmpty()
                || txtNombreFamiliar.getText().isEmpty()
                || txtTelefono.getText().isEmpty()
                || txtRutFallecido.getText().isEmpty()
                || txtNombreFallecido.getText().isEmpty()
                || txtApellidoFallecido.getText().isEmpty()
                || cbModalidad.getValue() == null
                || cbPaquete.getValue() == null) {

            lblMensaje.setText("Complete todos los campos obligatorios.");
            return;
        }

        lblMensaje.setText(
                "Formulario completo. Pendiente conectar con la base de datos."
        );
    }

    @FXML
    private void limpiarFormulario() {

        txtRutFamiliar.clear();
        txtNombreFamiliar.clear();
        txtTelefono.clear();
        txtCorreo.clear();

        txtRutFallecido.clear();
        txtNombreFallecido.clear();
        txtApellidoFallecido.clear();

        cbModalidad.getSelectionModel().clearSelection();
        cbPaquete.getSelectionModel().clearSelection();

        txtObservaciones.clear();
        lblMensaje.setText("");
    }

    @FXML
    private void volverMenu(ActionEvent event) {

        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/view/menu-view.fxml")
            );

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

