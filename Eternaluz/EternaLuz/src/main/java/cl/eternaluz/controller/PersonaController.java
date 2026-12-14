
package cl.eternaluz.controller;

import cl.eternaluz.model.Persona;
import cl.eternaluz.model.Cliente;
import cl.eternaluz.model.Fallecido;
import cl.eternaluz.repository.PersonaRepository;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.beans.property.SimpleStringProperty;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class PersonaController {

    private final PersonaRepository personaRepository =
            new PersonaRepository();

    @FXML
    private ComboBox<String> cbTipoPersona;

    @FXML
    private TextField txtRut;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtApellido;

    @FXML
    private TextField txtEdad;

    @FXML
    private TextField txtDomicilio;

    @FXML
    private TextField txtTelefono;

    @FXML
    private TextField txtCorreo;

    @FXML
    private TextField txtFechaFallecimiento;

    @FXML
    private TextField txtLugarFallecimiento;

    @FXML
    private TextField txtFiltroPersona;

    @FXML
    private TableView<Persona> tablaPersonas;

    @FXML
    private TableColumn<Persona, String> colRut;

    @FXML
    private TableColumn<Persona, String> colNombre;

    @FXML
    private TableColumn<Persona, String> colApellido;

    @FXML
    private TableColumn<Persona, String> colTipo;

    @FXML
    private TableColumn<Persona, String> colEdad;

    @FXML
    private Label lblMensaje;

    private ObservableList<Persona> listaPersonas =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        cbTipoPersona.getItems().addAll("Cliente", "Fallecido");

        colRut.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        datos.getValue().getRut()));

        colNombre.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        datos.getValue().getNombre()));

        colApellido.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        datos.getValue().getApellido()));

        colEdad.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        String.valueOf(datos.getValue().getEdad())));

        colTipo.setCellValueFactory(datos -> {

            String tipo;

            if (datos.getValue() instanceof Cliente) {
                tipo = "Cliente";
            } else {
                tipo = "Fallecido";
            }

            return new SimpleStringProperty(tipo);
        });

        FilteredList<Persona> personasFiltradas =
                new FilteredList<>(listaPersonas, p -> true);

        tablaPersonas.setItems(personasFiltradas);

        listaPersonas.setAll(personaRepository.listar());

        tablaPersonas.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, personaAnterior,
                              personaSeleccionada) -> {

                    if (personaSeleccionada != null) {

                        txtRut.setText(personaSeleccionada.getRut());
                        txtNombre.setText(personaSeleccionada.getNombre());
                        txtApellido.setText(personaSeleccionada.getApellido());
                        txtEdad.setText(
                                String.valueOf(personaSeleccionada.getEdad()));

                        txtDomicilio.setText(
                                personaSeleccionada.getDomicilio());

                        if (personaSeleccionada instanceof Cliente) {

                            Cliente cliente =
                                    (Cliente) personaSeleccionada;

                            cbTipoPersona.setValue("Cliente");

                            txtTelefono.setText(cliente.getTelefono());
                            txtCorreo.setText(cliente.getCorreo());

                            txtFechaFallecimiento.clear();
                            txtLugarFallecimiento.clear();

                        } else {

                            Fallecido fallecido =
                                    (Fallecido) personaSeleccionada;

                            cbTipoPersona.setValue("Fallecido");

                            txtFechaFallecimiento.setText(
                                    fallecido.getFechaFallecimiento());

                            txtLugarFallecimiento.setText(
                                    fallecido.getLugarFallecimiento());

                            txtTelefono.clear();
                            txtCorreo.clear();
                        }

                        lblMensaje.setText("Persona seleccionada");
                    }
                });

        txtFiltroPersona.textProperty().addListener(
                (observable, valorAnterior, nuevoValor) -> {

                    String filtro = nuevoValor.toLowerCase().trim();

                    personasFiltradas.setPredicate(persona ->
                            filtro.isEmpty()
                                    || persona.getRut().toLowerCase()
                                    .contains(filtro)
                                    || persona.getNombre().toLowerCase()
                                    .contains(filtro)
                                    || persona.getApellido().toLowerCase()
                                    .contains(filtro)
                    );
                });
    }

    // REGISTRAR PERSONA
    @FXML
    public void registrarPersona() {

        String tipo = cbTipoPersona.getValue();

        try {

            // Validaciones generales
            if (tipo == null
                    || txtRut.getText().trim().isEmpty()
                    || txtNombre.getText().trim().isEmpty()
                    || txtApellido.getText().trim().isEmpty()
                    || txtEdad.getText().trim().isEmpty()) {

                lblMensaje.setText(
                        "Complete los datos obligatorios");

                return;
            }

            int edad = Integer.parseInt(txtEdad.getText().trim());

            if (edad <= 0) {
                lblMensaje.setText(
                        "La edad debe ser mayor que cero");
                return;
            }

            boolean resultado;

            // REGISTRO DE CLIENTE
            if (tipo.equals("Cliente")) {

                if (txtDomicilio.getText().trim().isEmpty()
                        || txtTelefono.getText().trim().isEmpty()
                        || txtCorreo.getText().trim().isEmpty()) {

                    lblMensaje.setText(
                            "Complete domicilio, teléfono y correo del cliente");

                    return;
                }

                Cliente cliente = new Cliente(
                        txtRut.getText().trim(),
                        txtNombre.getText().trim(),
                        txtApellido.getText().trim(),
                        edad,
                        txtDomicilio.getText().trim(),
                        txtTelefono.getText().trim(),
                        txtCorreo.getText().trim()
                );

                resultado = personaRepository.registrar(cliente);

            } else {

                // REGISTRO DE FALLECIDO
                if (txtFechaFallecimiento.getText().trim().isEmpty()
                        || txtLugarFallecimiento.getText().trim().isEmpty()) {

                    lblMensaje.setText(
                            "Complete la fecha y lugar de fallecimiento");

                    return;
                }

                Fallecido fallecido = new Fallecido(
                        txtRut.getText().trim(),
                        txtNombre.getText().trim(),
                        txtApellido.getText().trim(),
                        edad,
                        "",
                        txtFechaFallecimiento.getText().trim(),
                        txtLugarFallecimiento.getText().trim()
                );

                resultado = personaRepository.registrar(fallecido);
            }

            if (resultado) {

                listaPersonas.setAll(personaRepository.listar());

                limpiarFormulario();

                lblMensaje.setText(
                        "Persona registrada correctamente");

            } else {

                lblMensaje.setText(
                        "No se pudo registrar la persona");
            }

        } catch (NumberFormatException e) {

            lblMensaje.setText(
                    "La edad debe ser un número");
        }
    }

    // BUSCAR PERSONA
    @FXML
    public void buscarPersona() {

        String rutBuscar = txtRut.getText().trim();

        if (rutBuscar.isEmpty()) {
            lblMensaje.setText(
                    "Ingrese el RUT que desea buscar");
            return;
        }

        boolean encontrada = false;

        for (Persona persona : listaPersonas) {

            if (persona.getRut().equalsIgnoreCase(rutBuscar)) {

                txtRut.setText(persona.getRut());
                txtNombre.setText(persona.getNombre());
                txtApellido.setText(persona.getApellido());

                txtEdad.setText(
                        String.valueOf(persona.getEdad()));

                txtDomicilio.setText(
                        persona.getDomicilio());

                if (persona instanceof Cliente) {

                    Cliente cliente = (Cliente) persona;

                    cbTipoPersona.setValue("Cliente");

                    txtTelefono.setText(cliente.getTelefono());
                    txtCorreo.setText(cliente.getCorreo());

                    txtFechaFallecimiento.clear();
                    txtLugarFallecimiento.clear();

                } else {

                    Fallecido fallecido = (Fallecido) persona;

                    cbTipoPersona.setValue("Fallecido");

                    txtFechaFallecimiento.setText(
                            fallecido.getFechaFallecimiento());

                    txtLugarFallecimiento.setText(
                            fallecido.getLugarFallecimiento());

                    txtTelefono.clear();
                    txtCorreo.clear();
                }

                lblMensaje.setText("Persona encontrada");

                encontrada = true;

                break;
            }
        }

        if (!encontrada) {
            lblMensaje.setText(
                    "No se encontró una persona con ese RUT");
        }
    }

    // MODIFICAR PERSONA
    @FXML
    public void modificarPersona() {

        String rut = txtRut.getText().trim();

        if (rut.isEmpty()
                || txtNombre.getText().trim().isEmpty()
                || txtApellido.getText().trim().isEmpty()
                || txtEdad.getText().trim().isEmpty()) {

            lblMensaje.setText(
                    "Complete los datos obligatorios");

            return;
        }

        try {

            for (Persona persona : listaPersonas) {

                if (persona.getRut().equalsIgnoreCase(rut)) {

                    int edad = Integer.parseInt(
                            txtEdad.getText().trim());

                    if (edad <= 0) {
                        lblMensaje.setText(
                                "La edad debe ser mayor que cero");
                        return;
                    }

                    boolean resultado;

                    // MODIFICAR CLIENTE
                    if (persona instanceof Cliente) {

                        if (txtDomicilio.getText().trim().isEmpty()
                                || txtTelefono.getText().trim().isEmpty()
                                || txtCorreo.getText().trim().isEmpty()) {

                            lblMensaje.setText(
                                    "Complete domicilio, teléfono y correo del cliente");

                            return;
                        }

                        Cliente cliente = (Cliente) persona;

                        cliente.setNombre(
                                txtNombre.getText().trim());

                        cliente.setApellido(
                                txtApellido.getText().trim());

                        cliente.setEdad(edad);

                        cliente.setDomicilio(
                                txtDomicilio.getText().trim());

                        cliente.setTelefono(
                                txtTelefono.getText().trim());

                        cliente.setCorreo(
                                txtCorreo.getText().trim());

                        resultado =
                                personaRepository.modificar(cliente);

                    } else {

                        // MODIFICAR FALLECIDO
                        if (txtFechaFallecimiento.getText().trim().isEmpty()
                                || txtLugarFallecimiento.getText().trim().isEmpty()) {

                            lblMensaje.setText(
                                    "Complete la fecha y lugar de fallecimiento");

                            return;
                        }

                        Fallecido fallecido = (Fallecido) persona;

                        fallecido.setNombre(
                                txtNombre.getText().trim());

                        fallecido.setApellido(
                                txtApellido.getText().trim());

                        fallecido.setEdad(edad);

                        fallecido.setDomicilio("");

                        fallecido.setFechaFallecimiento(
                                txtFechaFallecimiento.getText().trim());

                        fallecido.setLugarFallecimiento(
                                txtLugarFallecimiento.getText().trim());

                        resultado =
                                personaRepository.modificar(fallecido);
                    }

                    if (resultado) {

                        listaPersonas.setAll(
                                personaRepository.listar());

                        lblMensaje.setText(
                                "Persona modificada correctamente");

                    } else {

                        lblMensaje.setText(
                                "No se pudo modificar la persona");
                    }

                    return;
                }
            }

            lblMensaje.setText("No se encontró la persona");

        } catch (NumberFormatException e) {

            lblMensaje.setText(
                    "La edad debe ser un número");
        }
    }

    // ELIMINAR PERSONA
    @FXML
    public void eliminarPersona() {

        String rut = txtRut.getText().trim();

        if (rut.isEmpty()) {
            lblMensaje.setText(
                    "Ingrese el RUT de la persona");
            return;
        }

        for (Persona persona : listaPersonas) {

            if (persona.getRut().equalsIgnoreCase(rut)) {

                Alert alerta = new Alert(
                        Alert.AlertType.CONFIRMATION);

                alerta.setTitle("Confirmar eliminación");

                alerta.setHeaderText(
                        "¿Está seguro de eliminar esta persona?");

                alerta.getButtonTypes().setAll(
                        ButtonType.OK,
                        ButtonType.CANCEL);

                Optional<ButtonType> resultado =
                        alerta.showAndWait();

                if (resultado.isPresent()
                        && resultado.get() == ButtonType.OK) {

                    boolean eliminada;

                    if (persona instanceof Cliente) {

                        eliminada =
                                personaRepository.eliminarCliente(rut);

                    } else {

                        eliminada =
                                personaRepository.eliminarFallecido(rut);
                    }

                    if (eliminada) {

                        listaPersonas.setAll(
                                personaRepository.listar());

                        limpiarFormulario();

                        lblMensaje.setText(
                                "Persona eliminada correctamente");

                    } else {

                        lblMensaje.setText(
                                "No se pudo eliminar la persona");
                    }

                } else {

                    lblMensaje.setText(
                            "Eliminación cancelada");
                }

                return;
            }
        }

        lblMensaje.setText("No se encontró la persona");
    }

    // LIMPIAR FORMULARIO
    @FXML
    public void limpiarFormulario() {

        txtRut.clear();
        txtNombre.clear();
        txtApellido.clear();
        txtEdad.clear();
        txtDomicilio.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        txtFechaFallecimiento.clear();
        txtLugarFallecimiento.clear();

        cbTipoPersona.getSelectionModel().clearSelection();

        tablaPersonas.getSelectionModel().clearSelection();

        lblMensaje.setText("Formulario limpio");
    }

    // VOLVER AL MENU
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
