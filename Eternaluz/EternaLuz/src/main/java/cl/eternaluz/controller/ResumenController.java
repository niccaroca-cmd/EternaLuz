package cl.eternaluz.controller;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.stage.Stage;
import java.io.IOException;

public class ResumenController {

    @FXML
    private Label lblSepultura;

    @FXML
    private Label lblCremacion;

    @FXML
    private Label lblSolicitudes;

    @FXML
    private Label lblPendientes;

    @FXML
    private Label lblMensaje;

    @FXML
    private void initialize(){
        actualizarResumen();
    }
    @FXML
    private  void actualizarResumen(){
        lblSepultura.setText("0");
        lblCremacion.setText("0");
        lblSolicitudes.setText("0");
        lblPendientes.setText("0");

        lblMensaje.setText("Resumen actualizado");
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
            lblMensaje.setText("Error al volver al menú");
            e.printStackTrace();
        }
    }

    }


