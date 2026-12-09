package cl.eternaluz.controller;

import cl.eternaluz.model.Persona;
import cl.eternaluz.model.Cliente;
import cl.eternaluz.model.Fallecido;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.beans.property.SimpleStringProperty;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class PersonaController {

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

        FilteredList<Persona>personasFiltradas = new FilteredList<>(listaPersonas, p -> true);
        tablaPersonas.setItems(personasFiltradas);

        txtFiltroPersona.textProperty().addListener((observable, valorAnterior, nuevoValor) -> {

            String filtro = nuevoValor.toLowerCase().trim();

            personasFiltradas.setPredicate(persona ->
                    filtro.isEmpty()
                            || persona.getRut().toLowerCase().contains(filtro)
                            || persona.getNombre().toLowerCase().contains(filtro)
                            || persona.getApellido().toLowerCase().contains(filtro)
            );
        });
    }

    @FXML
    public void registrarPersona() {

        String tipo = cbTipoPersona.getValue();
        String rut = txtRut.getText();
        String nombre = txtNombre.getText();
        String apellido = txtApellido.getText();
        String domicilio = txtDomicilio.getText();

        if (tipo == null || rut.isEmpty() || nombre.isEmpty()
                || apellido.isEmpty() || txtEdad.getText().isEmpty()
                || domicilio.isEmpty()) {

            lblMensaje.setText("Complete los datos obligatorios");
            return;
        }

        try {

            int edad = Integer.parseInt(txtEdad.getText());

            Persona persona;

            if (tipo.equals("Cliente")) {

                persona = new Cliente(
                        rut,
                        nombre,
                        apellido,
                        edad,
                        domicilio,
                        txtTelefono.getText(),
                        txtCorreo.getText()
                );

            } else {

                persona = new Fallecido(
                        rut,
                        nombre,
                        apellido,
                        edad,
                        domicilio,
                        txtFechaFallecimiento.getText(),
                        txtLugarFallecimiento.getText()
                );
            }

            listaPersonas.add(persona);

            limpiarFormulario();

            lblMensaje.setText("Persona registrada correctamente");

        } catch (NumberFormatException e) {

            lblMensaje.setText("La edad debe ser un número");

        }
    }

    @FXML
    public void buscarPersona() {

        String rutBuscar = txtRut.getText();

        if (rutBuscar.isEmpty()) {
            lblMensaje.setText("Ingrese el RUT que desea buscar");
            return;
        }

        boolean encontrada = false;

        for (Persona persona : listaPersonas) {

            if (persona.getRut().equalsIgnoreCase(rutBuscar)) {

                txtRut.setText(persona.getRut());
                txtNombre.setText(persona.getNombre());
                txtApellido.setText(persona.getApellido());
                txtEdad.setText(String.valueOf(persona.getEdad()));
                txtDomicilio.setText(persona.getDomicilio());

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
            lblMensaje.setText("No se encontró una persona con ese RUT");
        }
    }

    @FXML
    public void modificarPersona() {

        String rut = txtRut.getText();

        if (rut.isEmpty()) {
            lblMensaje.setText("Ingrese el RUT de la persona");
            return;
        }

        for (Persona persona : listaPersonas) {

            if (persona.getRut().equalsIgnoreCase(rut)) {

                persona.setNombre(txtNombre.getText());
                persona.setApellido(txtApellido.getText());
                persona.setEdad(Integer.parseInt(txtEdad.getText()));
                persona.setDomicilio(txtDomicilio.getText());

                if (persona instanceof Cliente) {

                    Cliente cliente = (Cliente) persona;

                    cliente.setTelefono(txtTelefono.getText());
                    cliente.setCorreo(txtCorreo.getText());

                } else {

                    Fallecido fallecido = (Fallecido) persona;

                    fallecido.setFechaFallecimiento(
                            txtFechaFallecimiento.getText());

                    fallecido.setLugarFallecimiento(
                            txtLugarFallecimiento.getText());
                }

                tablaPersonas.refresh();

                lblMensaje.setText("Persona modificada correctamente");
                return;
            }
        }

        lblMensaje.setText("No se encontró la persona");
    }

    @FXML
    public void eliminarPersona() {

        String rut = txtRut.getText();

        if (rut.isEmpty()) {
            lblMensaje.setText("Ingrese el RUT de la persona");
            return;
        }

        for (int i = 0; i < listaPersonas.size(); i++) {

            Persona persona = listaPersonas.get(i);

            if (persona.getRut().equalsIgnoreCase(rut)) {

                listaPersonas.remove(i);

                limpiarFormulario();

                lblMensaje.setText("Persona eliminada correctamente");
                return;
            }
        }

        lblMensaje.setText("No se encontró la persona");
    }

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