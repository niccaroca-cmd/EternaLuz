package cl.eternaluz.controller;

import cl.eternaluz.conexion.ConexionBD;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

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
    private void initialize() {
        actualizarResumen();
    }

    @FXML
    private void actualizarResumen() {

        String sqlSepultura =
                "SELECT COUNT(*) FROM servicio WHERE tipoServicio = ?";

        String sqlCremacion =
                "SELECT COUNT(*) FROM servicio WHERE tipoServicio = ?";

        String sqlSolicitudes =
                "SELECT COUNT(*) FROM solicitud";

        String sqlPendientes =
                "SELECT COUNT(*) FROM solicitud WHERE estado = ?";

        try (Connection conexion = ConexionBD.getConnection()) {

            lblSepultura.setText(
                    obtenerCantidad(conexion, sqlSepultura, "Sepultura")
            );

            lblCremacion.setText(
                    obtenerCantidad(conexion, sqlCremacion, "Cremacion")
            );

            lblSolicitudes.setText(
                    obtenerCantidad(conexion, sqlSolicitudes, null)
            );

            lblPendientes.setText(
                    obtenerCantidad(conexion, sqlPendientes, "Pendiente")
            );

            lblMensaje.setText("Resumen actualizado correctamente.");

        } catch (SQLException e) {

            lblMensaje.setText("Error al consultar la base de datos.");
            e.printStackTrace();
        }
    }

    private String obtenerCantidad(
            Connection conexion,
            String sql,
            String parametro) throws SQLException {

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            if (parametro != null) {
                ps.setString(1, parametro);
            }

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return String.valueOf(rs.getInt(1));
                }
            }
        }

        return "0";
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

            lblMensaje.setText("Error al volver al menú.");
            e.printStackTrace();
        }
    }
}
