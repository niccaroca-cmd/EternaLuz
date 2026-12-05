package cl.eternaluz.controller;

import cl.eternaluz.model.Cliente;
import cl.eternaluz.model.Fallecido;
import cl.eternaluz.model.ServicioFunerario;
import cl.eternaluz.model.ServicioSepultura;
import cl.eternaluz.model.Solicitud;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class SolicitudController {

    @FXML
    private TextField txtCodigo;

    @FXML
    private TextField txtRutCliente;

    @FXML
    private TextField txtRutFallecido;

    @FXML
    private TextField txtCodigoServicio;

    @FXML
    private ComboBox<String> cbPaquete;

    @FXML
    private TextField txtFechaSolicitud;

    @FXML
    private ComboBox<String> cbEstado;

    @FXML
    private TableView<Solicitud> tablaSolicitudes;

    @FXML
    private TableColumn<Solicitud, String> colCodigo;

    @FXML
    private TableColumn<Solicitud, String> colCliente;

    @FXML
    private TableColumn<Solicitud, String> colFallecido;

    @FXML
    private TableColumn<Solicitud, String> colServicio;

    @FXML
    private TableColumn<Solicitud, String> colPaquete;

    @FXML
    private TableColumn<Solicitud, String> colFecha;

    @FXML
    private TableColumn<Solicitud, String> colEstado;

    @FXML
    private Label lblMensaje;

    private ObservableList<Solicitud> listaSolicitudes =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        cbPaquete.getItems().addAll("Básico", "Medio", "Premium");

        cbEstado.getItems().addAll(
                "Pendiente",
                "En proceso",
                "Completada",
                "Cancelada"
        );

        colCodigo.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        String.valueOf(datos.getValue().getCodigo())));

        colCliente.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        datos.getValue().getCliente().getRut()));

        colFallecido.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        datos.getValue().getFallecido().getRut()));

        colServicio.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        String.valueOf(datos.getValue().getServicio().getCodigo())));

        colPaquete.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        datos.getValue().getPaquete()));

        colFecha.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        datos.getValue().getFechaSolicitud()));

        colEstado.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        datos.getValue().getEstado()));

        tablaSolicitudes.setItems(listaSolicitudes);
    }

    @FXML
    public void registrarSolicitud() {

        if (txtCodigo.getText().isEmpty()
                || txtRutCliente.getText().isEmpty()
                || txtRutFallecido.getText().isEmpty()
                || txtCodigoServicio.getText().isEmpty()
                || cbPaquete.getValue() == null
                || txtFechaSolicitud.getText().isEmpty()
                || cbEstado.getValue() == null) {

            lblMensaje.setText("Complete todos los datos");
            return;
        }

        try {

            int codigo = Integer.parseInt(txtCodigo.getText());
            int codigoServicio = Integer.parseInt(txtCodigoServicio.getText());

            Cliente cliente = new Cliente(
                    txtRutCliente.getText(),
                    "Cliente",
                    "",
                    0,
                    "",
                    "",
                    ""
            );

            Fallecido fallecido = new Fallecido(
                    txtRutFallecido.getText(),
                    "Fallecido",
                    "",
                    0,
                    "",
                    "",
                    ""
            );

            ServicioFunerario servicio = new ServicioSepultura(
                    codigoServicio,
                    "Servicio",
                    "",
                    0,
                    ""
            );

            Solicitud solicitud = new Solicitud(
                    codigo,
                    cliente,
                    fallecido,
                    servicio,
                    cbPaquete.getValue(),
                    txtFechaSolicitud.getText(),
                    cbEstado.getValue()
            );

            listaSolicitudes.add(solicitud);

            limpiarFormulario();

            lblMensaje.setText("Solicitud registrada correctamente");

        } catch (NumberFormatException e) {

            lblMensaje.setText("Código y servicio deben ser números");
        }
    }

    @FXML
    public void buscarSolicitud() {

        if (txtCodigo.getText().isEmpty()) {
            lblMensaje.setText("Ingrese el código de la solicitud");
            return;
        }

        try {

            int codigoBuscar = Integer.parseInt(txtCodigo.getText());

            for (Solicitud solicitud : listaSolicitudes) {

                if (solicitud.getCodigo() == codigoBuscar) {

                    txtRutCliente.setText(
                            solicitud.getCliente().getRut());

                    txtRutFallecido.setText(
                            solicitud.getFallecido().getRut());

                    txtCodigoServicio.setText(
                            String.valueOf(solicitud.getServicio().getCodigo()));

                    cbPaquete.setValue(solicitud.getPaquete());
                    txtFechaSolicitud.setText(solicitud.getFechaSolicitud());
                    cbEstado.setValue(solicitud.getEstado());

                    lblMensaje.setText("Solicitud encontrada");
                    return;
                }
            }

            lblMensaje.setText("Solicitud no encontrada");

        } catch (NumberFormatException e) {

            lblMensaje.setText("El código debe ser un número");
        }
    }

    @FXML
    public void modificarSolicitud() {

        try {

            int codigoBuscar = Integer.parseInt(txtCodigo.getText());
            int codigoServicio = Integer.parseInt(txtCodigoServicio.getText());

            for (Solicitud solicitud : listaSolicitudes) {

                if (solicitud.getCodigo() == codigoBuscar) {

                    Cliente cliente = new Cliente(
                            txtRutCliente.getText(),
                            "Cliente",
                            "",
                            0,
                            "",
                            "",
                            ""
                    );

                    Fallecido fallecido = new Fallecido(
                            txtRutFallecido.getText(),
                            "Fallecido",
                            "",
                            0,
                            "",
                            "",
                            ""
                    );

                    ServicioFunerario servicio = new ServicioSepultura(
                            codigoServicio,
                            "Servicio",
                            "",
                            0,
                            ""
                    );

                    solicitud.setCliente(cliente);
                    solicitud.setFallecido(fallecido);
                    solicitud.setServicio(servicio);
                    solicitud.setPaquete(cbPaquete.getValue());
                    solicitud.setFechaSolicitud(txtFechaSolicitud.getText());
                    solicitud.setEstado(cbEstado.getValue());

                    tablaSolicitudes.refresh();

                    lblMensaje.setText("Solicitud modificada correctamente");
                    return;
                }
            }

            lblMensaje.setText("Solicitud no encontrada");

        } catch (NumberFormatException e) {

            lblMensaje.setText("Ingrese códigos numéricos válidos");
        }
    }

    @FXML
    public void eliminarSolicitud() {

        try {

            int codigoBuscar = Integer.parseInt(txtCodigo.getText());

            for (int i = 0; i < listaSolicitudes.size(); i++) {

                Solicitud solicitud = listaSolicitudes.get(i);

                if (solicitud.getCodigo() == codigoBuscar) {

                    listaSolicitudes.remove(i);

                    limpiarFormulario();

                    lblMensaje.setText("Solicitud eliminada correctamente");
                    return;
                }
            }

            lblMensaje.setText("Solicitud no encontrada");

        } catch (NumberFormatException e) {

            lblMensaje.setText("Ingrese un código válido");
        }
    }

    @FXML
    public void limpiarFormulario() {

        txtCodigo.clear();
        txtRutCliente.clear();
        txtRutFallecido.clear();
        txtCodigoServicio.clear();
        txtFechaSolicitud.clear();

        cbPaquete.getSelectionModel().clearSelection();
        cbEstado.getSelectionModel().clearSelection();

        lblMensaje.setText("Formulario limpio");
    }

    @FXML
    public void volverMenu(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/menu-view.fxml")
            );

            Scene scene = new Scene(loader.load());

            Stage stage = (Stage) ((javafx.scene.Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
