
package cl.eternaluz.controller;

import cl.eternaluz.conexion.ConexionBD;
import cl.eternaluz.model.ServicioFunerario;
import cl.eternaluz.model.ServicioSepultura;
import cl.eternaluz.model.ServicioCremacion;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Optional;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.event.ActionEvent;
import javafx.stage.Stage;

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

    public static ObservableList<ServicioFunerario> listaServicios =
            FXCollections.observableArrayList();

    // REGISTRAR EN MYSQL
    private boolean guardarServicioBD(ServicioFunerario servicio) {

        String sql = "INSERT INTO servicio "
                + "(codigo, nombre, descripcion, precio, tipoServicio, tipoSepultura, tipoCremacion) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, servicio.getCodigo());
            ps.setString(2, servicio.getNombre());
            ps.setString(3, servicio.getDescripcion());
            ps.setDouble(4, servicio.getPrecio());

            if (servicio instanceof ServicioSepultura) {
                ServicioSepultura s = (ServicioSepultura) servicio;

                ps.setString(5, "Sepultura");
                ps.setString(6, s.getTipoSepultura());
                ps.setNull(7, Types.VARCHAR);

            } else {
                ServicioCremacion c = (ServicioCremacion) servicio;

                ps.setString(5, "Cremacion");
                ps.setNull(6, Types.VARCHAR);
                ps.setString(7, c.getTipoCremacion());
            }

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            lblMensaje.setText("Error al guardar: " + e.getMessage());
            return false;
        }
    }

    // CARGAR SERVICIOS DESDE MYSQL
    private void cargarServicios() {

        listaServicios.clear();

        String sql = "SELECT * FROM servicio";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int codigo = rs.getInt("codigo");
                String nombre = rs.getString("nombre");
                String descripcion = rs.getString("descripcion");
                double precio = rs.getDouble("precio");
                String tipo = rs.getString("tipoServicio");

                ServicioFunerario servicio;

                if (tipo.equals("Sepultura")) {

                    servicio = new ServicioSepultura(
                            codigo,
                            nombre,
                            descripcion,
                            precio,
                            rs.getString("tipoSepultura")
                    );

                } else {

                    servicio = new ServicioCremacion(
                            codigo,
                            nombre,
                            descripcion,
                            precio,
                            rs.getString("tipoCremacion")
                    );
                }

                listaServicios.add(servicio);
            }

        } catch (SQLException e) {
            lblMensaje.setText("Error al cargar servicios: " + e.getMessage());
        }
    }

    // MODIFICAR SERVICIO EN MYSQL
    private boolean modificarServicioBD(ServicioFunerario servicio) {

        String sql = "UPDATE servicio SET nombre = ?, descripcion = ?, "
                + "precio = ?, tipoSepultura = ?, tipoCremacion = ? "
                + "WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, servicio.getNombre());
            ps.setString(2, servicio.getDescripcion());
            ps.setDouble(3, servicio.getPrecio());

            if (servicio instanceof ServicioSepultura) {
                ServicioSepultura s = (ServicioSepultura) servicio;

                ps.setString(4, s.getTipoSepultura());
                ps.setNull(5, Types.VARCHAR);

            } else {
                ServicioCremacion c = (ServicioCremacion) servicio;

                ps.setNull(4, Types.VARCHAR);
                ps.setString(5, c.getTipoCremacion());
            }

            ps.setInt(6, servicio.getCodigo());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            lblMensaje.setText("Error al modificar: " + e.getMessage());
            return false;
        }
    }

    // ELIMINAR SERVICIO EN MYSQL
    private boolean eliminarServicioBD(int codigo) {

        String sql = "DELETE FROM servicio WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, codigo);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            lblMensaje.setText("Error al eliminar: " + e.getMessage());
            return false;
        }
    }

    @FXML
    public void initialize() {

        cbTipoServicio.getItems().addAll("Sepultura", "Cremación");

        colCodigo.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        String.valueOf(datos.getValue().getCodigo())));

        colNombre.setCellValueFactory(datos ->
                new SimpleStringProperty(datos.getValue().getNombre()));

        colPrecio.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        String.format("$%,.0f", datos.getValue().getPrecio())
                                .replace(",", ".")));

        colDescripcion.setCellValueFactory(datos ->
                new SimpleStringProperty(datos.getValue().getDescripcion()));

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

        // Cargar los servicios guardados en MySQL
        cargarServicios();

        tablaServicios.getSelectionModel().selectedItemProperty().addListener(
                (observable, servicioAnterior, servicioSeleccionado) -> {

                    if (servicioSeleccionado != null) {

                        txtCodigo.setText(
                                String.valueOf(servicioSeleccionado.getCodigo()));
                        txtNombre.setText(servicioSeleccionado.getNombre());
                        txtDescripcion.setText(servicioSeleccionado.getDescripcion());
                        txtPrecio.setText(
                                String.valueOf(servicioSeleccionado.getPrecio()));

                        if (servicioSeleccionado instanceof ServicioSepultura) {

                            ServicioSepultura sepultura =
                                    (ServicioSepultura) servicioSeleccionado;

                            cbTipoServicio.setValue("Sepultura");
                            txtTipoSepultura.setText(sepultura.getTipoSepultura());
                            txtTipoCremacion.clear();

                        } else {

                            ServicioCremacion cremacion =
                                    (ServicioCremacion) servicioSeleccionado;

                            cbTipoServicio.setValue("Cremación");
                            txtTipoCremacion.setText(cremacion.getTipoCremacion());
                            txtTipoSepultura.clear();
                        }

                        lblMensaje.setText("Servicio seleccionado");
                    }
                }
        );
    }

    // REGISTRAR SERVICIO
    @FXML
    public void registrarServicio() {

        String tipo = cbTipoServicio.getValue();

        if (tipo == null || txtCodigo.getText().trim().isEmpty()
                || txtNombre.getText().trim().isEmpty()
                || txtPrecio.getText().trim().isEmpty()) {

            lblMensaje.setText("Complete los datos obligatorios");
            return;
        }

        try {

            int codigo = Integer.parseInt(txtCodigo.getText());

            if (codigo <= 0) {
                lblMensaje.setText("El código debe ser mayor que cero");
                return;
            }

            for (ServicioFunerario existente : listaServicios) {
                if (existente.getCodigo() == codigo) {
                    lblMensaje.setText("Ya existe un servicio con ese código");
                    return;
                }
            }

            double precio = Double.parseDouble(
                    txtPrecio.getText().replace(".", "")
                            .replace("$", "").trim());

            if (precio <= 0) {
                lblMensaje.setText("El precio debe ser mayor que cero");
                return;
            }

            if (tipo.equals("Sepultura")
                    && txtTipoSepultura.getText().trim().isEmpty()) {

                lblMensaje.setText("Ingrese el tipo de sepultura");
                return;
            }

            if (tipo.equals("Cremación")
                    && txtTipoCremacion.getText().trim().isEmpty()) {

                lblMensaje.setText("Ingrese el tipo de cremación");
                return;
            }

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

            if (!guardarServicioBD(servicio)) {
                return;
            }

            listaServicios.add(servicio);
            limpiarFormulario();

            lblMensaje.setText("Servicio registrado correctamente");

        } catch (NumberFormatException e) {
            lblMensaje.setText("Código y precio deben ser números");
        }
    }

    // BUSCAR SERVICIO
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
                    txtTipoSepultura.setText(sepultura.getTipoSepultura());
                    txtTipoCremacion.clear();

                } else {

                    ServicioCremacion cremacion =
                            (ServicioCremacion) servicio;

                    cbTipoServicio.setValue("Cremación");
                    txtTipoCremacion.setText(cremacion.getTipoCremacion());
                    txtTipoSepultura.clear();
                }

                lblMensaje.setText("Servicio encontrado");
                return;
            }
        }

        lblMensaje.setText("Servicio no encontrado");
    }

    // MODIFICAR SERVICIO
    @FXML
    public void modificarServicio() {

        if (txtCodigo.getText().isEmpty()) {
            lblMensaje.setText("Ingrese el código del servicio");
            return;
        }

        try {

            int codigoBuscar = Integer.parseInt(txtCodigo.getText());

            double precio = Double.parseDouble(
                    txtPrecio.getText().replace(".", "")
                            .replace("$", "").trim());

            if (precio <= 0) {
                lblMensaje.setText("El precio debe ser mayor que cero");
                return;
            }

            if (txtNombre.getText().trim().isEmpty()) {
                lblMensaje.setText("Ingrese el nombre del servicio");
                return;
            }

            if (cbTipoServicio.getValue() == null) {
                lblMensaje.setText("Seleccione el tipo de servicio");
                return;
            }

            if (cbTipoServicio.getValue().equals("Sepultura")
                    && txtTipoSepultura.getText().trim().isEmpty()) {

                lblMensaje.setText("Ingrese el tipo de sepultura");
                return;
            }

            if (cbTipoServicio.getValue().equals("Cremación")
                    && txtTipoCremacion.getText().trim().isEmpty()) {

                lblMensaje.setText("Ingrese el tipo de cremación");
                return;
            }

            for (ServicioFunerario servicio : listaServicios) {

                if (servicio.getCodigo() == codigoBuscar) {

                    if (servicio instanceof ServicioSepultura
                            && !cbTipoServicio.getValue().equals("Sepultura")) {

                        lblMensaje.setText(
                                "No puede cambiar el tipo de un servicio existente");
                        return;
                    }

                    if (servicio instanceof ServicioCremacion
                            && !cbTipoServicio.getValue().equals("Cremación")) {

                        lblMensaje.setText(
                                "No puede cambiar el tipo de un servicio existente");
                        return;
                    }

                    servicio.setNombre(txtNombre.getText());
                    servicio.setDescripcion(txtDescripcion.getText());
                    servicio.setPrecio(precio);

                    if (servicio instanceof ServicioSepultura) {

                        ServicioSepultura sepultura =
                                (ServicioSepultura) servicio;

                        sepultura.setTipoSepultura(txtTipoSepultura.getText());

                    } else {

                        ServicioCremacion cremacion =
                                (ServicioCremacion) servicio;

                        cremacion.setTipoCremacion(txtTipoCremacion.getText());
                    }

                    if (!modificarServicioBD(servicio)) {
                        cargarServicios();
                        return;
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

    // ELIMINAR SERVICIO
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

                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                    alert.setTitle("Confirmar eliminación");
                    alert.setHeaderText("¿Está seguro de eliminar este servicio?");
                    alert.setContentText("Código del servicio: " + codigoBuscar);

                    Optional<ButtonType> resultado = alert.showAndWait();

                    if (resultado.isPresent()
                            && resultado.get() == ButtonType.OK) {

                        if (!eliminarServicioBD(codigoBuscar)) {
                            return;
                        }

                        listaServicios.remove(i);
                        limpiarFormulario();

                        lblMensaje.setText("Servicio eliminado correctamente");
                        return;

                    } else {

                        lblMensaje.setText("Eliminación cancelada");
                        return;
                    }
                }
            }

            lblMensaje.setText("Servicio no encontrado");

        } catch (NumberFormatException e) {
            lblMensaje.setText("El código debe ser un número");
        }
    }

    // LIMPIAR FORMULARIO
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

    // VOLVER AL MENÚ
    @FXML
    public void volverMenu(ActionEvent event) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/menu-view.fxml"));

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
