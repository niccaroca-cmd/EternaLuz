package cl.eternaluz.controller;

import cl.eternaluz.model.ServicioFunerario;
import cl.eternaluz.model.ServicioSepultura;
import cl.eternaluz.model.ServicioCremacion;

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

public class ServicioController {

    @FXML
    private ComboBox<String> cbTipoServicio;

    @FXML
    private TextField txtCodigo;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtDescripcion;

    @FXML
    private TextField txtPrecio;

    @FXML
    private TextField txtTipoSepultura;

    @FXML
    private TextField txtTipoCremacion;

    @FXML
    private TableView<ServicioFunerario> tablaServicios;

    @FXML
    private TableColumn<ServicioFunerario, String> colCodigo;

    @FXML
    private TableColumn<ServicioFunerario, String> colNombre;

    @FXML
    private TableColumn<ServicioFunerario, String> colTipo;

    @FXML
    private TableColumn<ServicioFunerario, String> colPrecio;

    @FXML
    private TableColumn<ServicioFunerario, String> colDescripcion;

    @FXML
    private Label lblMensaje;

    private ObservableList<ServicioFunerario> listaServicios =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        cbTipoServicio.getItems().addAll("Sepultura", "Cremación");

        colCodigo.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        String.valueOf(datos.getValue().getCodigo())));

        colNombre.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        datos.getValue().getNombre()));

        colPrecio.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        String.valueOf(datos.getValue().getPrecio())));

        colDescripcion.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        datos.getValue().getDescripcion()));

        colTipo.setCellValueFactory(datos -> {

            String tipo;

            if (datos.getValue() instanceof ServicioSepultura) {
                tipo = "Sepultura";
            } else {
                tipo = "Cremación";
            }

            return new SimpleStringProperty(tipo);
        });

        tablaServicios.setItems(listaServicios);
    }

    @FXML
    public void registrarServicio() {

        String tipo = cbTipoServicio.getValue();

        if (tipo == null || txtCodigo.getText().isEmpty()
                || txtNombre.getText().isEmpty()
                || txtPrecio.getText().isEmpty()) {

            lblMensaje.setText("Complete los datos obligatorios");
            return;
        }

        try {

            int codigo = Integer.parseInt(txtCodigo.getText());
            double precio = Double.parseDouble(txtPrecio.getText());

            ServicioFunerario servicio;

            if (tipo.equals("Sepultura")) {

                servicio = new ServicioSepultura(
                        codigo,
                        txtNombre.getText(),
                        txtDescripcion.getText(),
                        precio,
                        txtTipoSepultura.getText()
                );

            } else {

                servicio = new ServicioCremacion(
                        codigo,
                        txtNombre.getText(),
                        txtDescripcion.getText(),
                        precio,
                        txtTipoCremacion.getText()
                );
            }

            listaServicios.add(servicio);

            limpiarFormulario();

            lblMensaje.setText("Servicio registrado correctamente");

        } catch (NumberFormatException e) {

            lblMensaje.setText("Código y precio deben ser números");

        }
    }

    @FXML
    public void buscarServicio() {

        if (txtCodigo.getText().isEmpty()) {
            lblMensaje.setText("Ingrese el código del servicio");
            return;
        }

        int codigoBuscar;

        try {
            codigoBuscar = Integer.parseInt(txtCodigo.getText());
        } catch (NumberFormatException e) {
            lblMensaje.setText("El código debe ser un número");
            return;
        }

        for (ServicioFunerario servicio : listaServicios) {

            if (servicio.getCodigo() == codigoBuscar) {

                txtNombre.setText(servicio.getNombre());
                txtDescripcion.setText(servicio.getDescripcion());
                txtPrecio.setText(String.valueOf(servicio.getPrecio()));

                if (servicio instanceof ServicioSepultura) {

                    ServicioSepultura sepultura =
                            (ServicioSepultura) servicio;

                    cbTipoServicio.setValue("Sepultura");
                    txtTipoSepultura.setText(
                            sepultura.getTipoSepultura());

                    txtTipoCremacion.clear();

                } else {

                    ServicioCremacion cremacion =
                            (ServicioCremacion) servicio;

                    cbTipoServicio.setValue("Cremación");
                    txtTipoCremacion.setText(
                            cremacion.getTipoCremacion());

                    txtTipoSepultura.clear();
                }

                lblMensaje.setText("Servicio encontrado");
                return;
            }
        }

        lblMensaje.setText("Servicio no encontrado");
    }

    @FXML
    public void modificarServicio() {

        if (txtCodigo.getText().isEmpty()) {
            lblMensaje.setText("Ingrese el código del servicio");
            return;
        }

        try {

            int codigoBuscar = Integer.parseInt(txtCodigo.getText());
            double precio = Double.parseDouble(txtPrecio.getText());

            for (ServicioFunerario servicio : listaServicios) {

                if (servicio.getCodigo() == codigoBuscar) {

                    servicio.setNombre(txtNombre.getText());
                    servicio.setDescripcion(txtDescripcion.getText());
                    servicio.setPrecio(precio);

                    if (servicio instanceof ServicioSepultura) {

                        ServicioSepultura sepultura =
                                (ServicioSepultura) servicio;

                        sepultura.setTipoSepultura(
                                txtTipoSepultura.getText());

                    } else {

                        ServicioCremacion cremacion =
                                (ServicioCremacion) servicio;

                        cremacion.setTipoCremacion(
                                txtTipoCremacion.getText());
                    }

                    tablaServicios.refresh();

                    lblMensaje.setText("Servicio modificado correctamente");
                    return;
                }
            }

            lblMensaje.setText("Servicio no encontrado");

        } catch (NumberFormatException e) {

            lblMensaje.setText("Código y precio deben ser números");

        }
    }

    @FXML
    public void eliminarServicio() {

        if (txtCodigo.getText().isEmpty()) {
            lblMensaje.setText("Ingrese el código del servicio");
            return;
        }

        try {

            int codigoBuscar = Integer.parseInt(txtCodigo.getText());

            for (int i = 0; i < listaServicios.size(); i++) {

                ServicioFunerario servicio = listaServicios.get(i);

                if (servicio.getCodigo() == codigoBuscar) {

                    listaServicios.remove(i);

                    limpiarFormulario();

                    lblMensaje.setText("Servicio eliminado correctamente");
                    return;
                }
            }

            lblMensaje.setText("Servicio no encontrado");

        } catch (NumberFormatException e) {

            lblMensaje.setText("El código debe ser un número");

        }
    }

    @FXML
    public void limpiarFormulario() {

        cbTipoServicio.getSelectionModel().clearSelection();

        txtCodigo.clear();
        txtNombre.clear();
        txtDescripcion.clear();
        txtPrecio.clear();
        txtTipoSepultura.clear();
        txtTipoCremacion.clear();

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
