package cl.eternaluz.controller;

import cl.eternaluz.conexion.ConexionBD;
import cl.eternaluz.model.Persona;
import cl.eternaluz.model.Cliente;
import cl.eternaluz.model.Fallecido;
import cl.eternaluz.model.ServicioFunerario;
import cl.eternaluz.model.ServicioSepultura;
import cl.eternaluz.model.ServicioCremacion;
import cl.eternaluz.model.Solicitud;
import cl.eternaluz.repository.PersonaRepository;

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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class SolicitudController {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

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

    private final PersonaRepository personaRepository =
            new PersonaRepository();

    // CONVERTIR FECHA DE DD/MM/AAAA A AAAA-MM-DD
    private String convertirFechaAISO(String fecha) {
        return LocalDate.parse(fecha.trim(), FORMATO_FECHA).toString();
    }

    // CONVERTIR FECHA DE AAAA-MM-DD A DD/MM/AAAA
    private String convertirFechaAFormulario(String fechaISO) {
        return LocalDate.parse(fechaISO).format(FORMATO_FECHA);
    }

    // BUSCAR SERVICIO EN MYSQL
    private ServicioFunerario buscarServicioBD(int codigo) {

        String sql = "SELECT * FROM servicio WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String tipo = rs.getString("tipoServicio");

                    ServicioFunerario servicio;

                    if ("Sepultura".equals(tipo)) {

                        servicio = new ServicioSepultura(
                                rs.getInt("codigo"),
                                rs.getString("nombre"),
                                rs.getString("descripcion"),
                                rs.getDouble("precio"),
                                rs.getString("tipoSepultura")
                        );

                    } else {

                        servicio = new ServicioCremacion(
                                rs.getInt("codigo"),
                                rs.getString("nombre"),
                                rs.getString("descripcion"),
                                rs.getDouble("precio"),
                                rs.getString("tipoCremacion")
                        );
                    }

                    return servicio;
                }
            }

        } catch (SQLException e) {
            lblMensaje.setText("Error al buscar servicio: " + e.getMessage());
        }

        return null;
    }

    // CARGAR SOLICITUDES DESDE MYSQL
    private void cargarSolicitudes() {

        listaSolicitudes.clear();

        String sql = "SELECT * FROM solicitud";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int codigo = rs.getInt("codigo");

                String rutCliente = rs.getString("rutCliente");
                String rutFallecido = rs.getString("rutFallecido");

                int codigoServicio = rs.getInt("codigoServicio");

                Persona personaCliente =
                        personaRepository.buscarPorRut(rutCliente);

                Persona personaFallecido =
                        personaRepository.buscarPorRut(rutFallecido);

                ServicioFunerario servicio =
                        buscarServicioBD(codigoServicio);

                if (personaCliente instanceof Cliente
                        && personaFallecido instanceof Fallecido
                        && servicio != null) {

                    Solicitud solicitud = new Solicitud(
                            codigo,
                            (Cliente) personaCliente,
                            (Fallecido) personaFallecido,
                            servicio,
                            rs.getString("paquete"),
                            rs.getDate("fechaSolicitud").toString(),
                            rs.getString("estado")
                    );

                    listaSolicitudes.add(solicitud);
                }
            }

        } catch (SQLException e) {
            lblMensaje.setText("Error al cargar solicitudes: " + e.getMessage());
        }
    }

    // REGISTRAR EN MYSQL
    private boolean guardarSolicitudBD(Solicitud solicitud) {

        String sql = "INSERT INTO solicitud "
                + "(codigo, rutCliente, rutFallecido, codigoServicio, "
                + "paquete, fechaSolicitud, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, solicitud.getCodigo());
            ps.setString(2, solicitud.getCliente().getRut());
            ps.setString(3, solicitud.getFallecido().getRut());
            ps.setInt(4, solicitud.getServicio().getCodigo());
            ps.setString(5, solicitud.getPaquete());
            ps.setDate(6, Date.valueOf(solicitud.getFechaSolicitud()));
            ps.setString(7, solicitud.getEstado());

            return ps.executeUpdate() > 0;

        } catch (SQLException | IllegalArgumentException e) {
            lblMensaje.setText("Error al guardar solicitud: " + e.getMessage());
            return false;
        }
    }

    // MODIFICAR EN MYSQL
    private boolean modificarSolicitudBD(Solicitud solicitud) {

        String sql = "UPDATE solicitud SET rutCliente = ?, "
                + "rutFallecido = ?, codigoServicio = ?, paquete = ?, "
                + "fechaSolicitud = ?, estado = ? WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, solicitud.getCliente().getRut());
            ps.setString(2, solicitud.getFallecido().getRut());
            ps.setInt(3, solicitud.getServicio().getCodigo());
            ps.setString(4, solicitud.getPaquete());
            ps.setDate(5, Date.valueOf(solicitud.getFechaSolicitud()));
            ps.setString(6, solicitud.getEstado());
            ps.setInt(7, solicitud.getCodigo());

            return ps.executeUpdate() > 0;

        } catch (SQLException | IllegalArgumentException e) {
            lblMensaje.setText("Error al modificar solicitud: " + e.getMessage());
            return false;
        }
    }

    // ELIMINAR EN MYSQL
    private boolean eliminarSolicitudBD(int codigo) {

        String sql = "DELETE FROM solicitud WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, codigo);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            lblMensaje.setText("Error al eliminar solicitud: " + e.getMessage());
            return false;
        }
    }

    // INICIALIZAR PANTALLA
    @FXML
    public void initialize() {

        cbPaquete.getItems().addAll(
                "Básico",
                "Medio",
                "Premium"
        );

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
                        String.valueOf(
                                datos.getValue().getServicio().getCodigo())));

        colPaquete.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        datos.getValue().getPaquete()));

        colFecha.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        convertirFechaAFormulario(
                                datos.getValue().getFechaSolicitud())));

        colEstado.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        datos.getValue().getEstado()));

        tablaSolicitudes.setItems(listaSolicitudes);

        cargarSolicitudes();
    }

    // REGISTRAR SOLICITUD
    @FXML
    public void registrarSolicitud() {

        if (txtCodigo.getText().trim().isEmpty()
                || txtRutCliente.getText().trim().isEmpty()
                || txtRutFallecido.getText().trim().isEmpty()
                || txtCodigoServicio.getText().trim().isEmpty()
                || cbPaquete.getValue() == null
                || txtFechaSolicitud.getText().trim().isEmpty()
                || cbEstado.getValue() == null) {

            lblMensaje.setText("Complete todos los datos");
            return;
        }

        try {

            int codigo = Integer.parseInt(txtCodigo.getText().trim());

            int codigoServicio = Integer.parseInt(
                    txtCodigoServicio.getText().trim());

            if (codigo <= 0 || codigoServicio <= 0) {
                lblMensaje.setText("Los códigos deben ser mayores que cero");
                return;
            }

            for (Solicitud existente : listaSolicitudes) {
                if (existente.getCodigo() == codigo) {
                    lblMensaje.setText("El código de solicitud ya existe");
                    return;
                }
            }

            String fechaISO = convertirFechaAISO(
                    txtFechaSolicitud.getText());

            Persona personaCliente = personaRepository.buscarPorRut(
                    txtRutCliente.getText().trim());

            Persona personaFallecido = personaRepository.buscarPorRut(
                    txtRutFallecido.getText().trim());

            if (!(personaCliente instanceof Cliente)) {
                lblMensaje.setText(
                        "El RUT no corresponde a un cliente registrado");
                return;
            }

            if (!(personaFallecido instanceof Fallecido)) {
                lblMensaje.setText(
                        "El RUT no corresponde a un fallecido registrado");
                return;
            }

            Cliente cliente = (Cliente) personaCliente;
            Fallecido fallecido = (Fallecido) personaFallecido;

            ServicioFunerario servicio = buscarServicioBD(codigoServicio);

            if (servicio == null) {
                lblMensaje.setText("El servicio no está registrado");
                return;
            }

            Solicitud solicitud = new Solicitud(
                    codigo,
                    cliente,
                    fallecido,
                    servicio,
                    cbPaquete.getValue(),
                    fechaISO,
                    cbEstado.getValue()
            );

            if (!guardarSolicitudBD(solicitud)) {
                return;
            }

            listaSolicitudes.add(solicitud);

            limpiarFormulario();

            lblMensaje.setText("Solicitud registrada correctamente");

        } catch (NumberFormatException e) {

            lblMensaje.setText("Código y servicio deben ser números");

        } catch (DateTimeParseException e) {

            lblMensaje.setText("La fecha debe tener formato DD/MM/AAAA");
        }
    }

    // BUSCAR SOLICITUD
    @FXML
    public void buscarSolicitud() {

        if (txtCodigo.getText().trim().isEmpty()) {
            lblMensaje.setText("Ingrese el código de la solicitud");
            return;
        }

        try {

            int codigoBuscar = Integer.parseInt(
                    txtCodigo.getText().trim());

            for (Solicitud solicitud : listaSolicitudes) {

                if (solicitud.getCodigo() == codigoBuscar) {

                    txtRutCliente.setText(
                            solicitud.getCliente().getRut());

                    txtRutFallecido.setText(
                            solicitud.getFallecido().getRut());

                    txtCodigoServicio.setText(
                            String.valueOf(
                                    solicitud.getServicio().getCodigo()));

                    cbPaquete.setValue(solicitud.getPaquete());

                    txtFechaSolicitud.setText(
                            convertirFechaAFormulario(
                                    solicitud.getFechaSolicitud()));

                    cbEstado.setValue(solicitud.getEstado());

                    tablaSolicitudes.getSelectionModel().select(solicitud);

                    lblMensaje.setText("Solicitud encontrada");
                    return;
                }
            }

            lblMensaje.setText("Solicitud no encontrada");

        } catch (NumberFormatException e) {

            lblMensaje.setText("El código debe ser un número");
        }
    }

    // MODIFICAR SOLICITUD
    @FXML
    public void modificarSolicitud() {

        if (txtCodigo.getText().trim().isEmpty()
                || txtRutCliente.getText().trim().isEmpty()
                || txtRutFallecido.getText().trim().isEmpty()
                || txtCodigoServicio.getText().trim().isEmpty()
                || cbPaquete.getValue() == null
                || txtFechaSolicitud.getText().trim().isEmpty()
                || cbEstado.getValue() == null) {

            lblMensaje.setText("Complete todos los datos");
            return;
        }

        try {

            int codigoBuscar = Integer.parseInt(
                    txtCodigo.getText().trim());

            int codigoServicio = Integer.parseInt(
                    txtCodigoServicio.getText().trim());

            if (codigoBuscar <= 0 || codigoServicio <= 0) {
                lblMensaje.setText("Los códigos deben ser mayores que cero");
                return;
            }

            String fechaISO = convertirFechaAISO(
                    txtFechaSolicitud.getText());

            Persona personaCliente = personaRepository.buscarPorRut(
                    txtRutCliente.getText().trim());

            Persona personaFallecido = personaRepository.buscarPorRut(
                    txtRutFallecido.getText().trim());

            if (!(personaCliente instanceof Cliente)) {
                lblMensaje.setText("Cliente no registrado");
                return;
            }

            if (!(personaFallecido instanceof Fallecido)) {
                lblMensaje.setText("Fallecido no registrado");
                return;
            }

            Cliente cliente = (Cliente) personaCliente;
            Fallecido fallecido = (Fallecido) personaFallecido;

            ServicioFunerario servicio = buscarServicioBD(codigoServicio);

            if (servicio == null) {
                lblMensaje.setText("El servicio no está registrado");
                return;
            }

            for (Solicitud solicitud : listaSolicitudes) {

                if (solicitud.getCodigo() == codigoBuscar) {

                    Solicitud actualizada = new Solicitud(
                            codigoBuscar,
                            cliente,
                            fallecido,
                            servicio,
                            cbPaquete.getValue(),
                            fechaISO,
                            cbEstado.getValue()
                    );

                    if (!modificarSolicitudBD(actualizada)) {
                        return;
                    }

                    solicitud.setCliente(cliente);
                    solicitud.setFallecido(fallecido);
                    solicitud.setServicio(servicio);
                    solicitud.setPaquete(cbPaquete.getValue());
                    solicitud.setFechaSolicitud(fechaISO);
                    solicitud.setEstado(cbEstado.getValue());

                    tablaSolicitudes.refresh();

                    lblMensaje.setText("Solicitud modificada correctamente");
                    return;
                }
            }

            lblMensaje.setText("Solicitud no encontrada");

        } catch (NumberFormatException e) {

            lblMensaje.setText("Ingrese códigos numéricos válidos");

        } catch (DateTimeParseException e) {

            lblMensaje.setText("La fecha debe tener formato DD/MM/AAAA");
        }
    }

    // ELIMINAR SOLICITUD
    @FXML
    public void eliminarSolicitud() {

        if (txtCodigo.getText().trim().isEmpty()) {
            lblMensaje.setText("Ingrese el código de la solicitud");
            return;
        }

        try {

            int codigoBuscar = Integer.parseInt(
                    txtCodigo.getText().trim());

            for (int i = 0; i < listaSolicitudes.size(); i++) {

                Solicitud solicitud = listaSolicitudes.get(i);

                if (solicitud.getCodigo() == codigoBuscar) {

                    if (!eliminarSolicitudBD(codigoBuscar)) {
                        return;
                    }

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

    // LIMPIAR FORMULARIO
    @FXML
    public void limpiarFormulario() {

        txtCodigo.clear();
        txtRutCliente.clear();
        txtRutFallecido.clear();
        txtCodigoServicio.clear();
        txtFechaSolicitud.clear();

        cbPaquete.getSelectionModel().clearSelection();
        cbEstado.getSelectionModel().clearSelection();

        tablaSolicitudes.getSelectionModel().clearSelection();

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
