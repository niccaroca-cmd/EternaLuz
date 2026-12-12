
package cl.eternaluz.dao;

import cl.eternaluz.conexion.ConexionBD;
import cl.eternaluz.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ClienteDAO {

    // Registrar cliente
    public boolean registrar(Cliente cliente) {

        String sqlPersona = "INSERT INTO persona " +
                "(rut, nombre, apellido, edad, domicilio) VALUES (?, ?, ?, ?, ?)";

        String sqlCliente = "INSERT INTO cliente " +
                "(rut, telefono, correo) VALUES (?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection()) {

            conexion.setAutoCommit(false);

            try {
                try (PreparedStatement psPersona = conexion.prepareStatement(sqlPersona)) {

                    psPersona.setString(1, cliente.getRut());
                    psPersona.setString(2, cliente.getNombre());
                    psPersona.setString(3, cliente.getApellido());
                    psPersona.setInt(4, cliente.getEdad());
                    psPersona.setString(5, cliente.getDomicilio());

                    psPersona.executeUpdate();
                }

                try (PreparedStatement psCliente = conexion.prepareStatement(sqlCliente)) {

                    psCliente.setString(1, cliente.getRut());
                    psCliente.setString(2, cliente.getTelefono());
                    psCliente.setString(3, cliente.getCorreo());

                    psCliente.executeUpdate();
                }

                conexion.commit();
                return true;

            } catch (SQLException e) {
                conexion.rollback();
                System.out.println("Error al registrar cliente: " + e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
            return false;
        }
    }

    // Listar clientes
    public ArrayList<Cliente> listar() {

        ArrayList<Cliente> lista = new ArrayList<>();

        String sql = "SELECT p.rut, p.nombre, p.apellido, p.edad, " +
                "p.domicilio, c.telefono, c.correo " +
                "FROM persona p INNER JOIN cliente c ON p.rut = c.rut";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Cliente cliente = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getInt("edad"),
                        rs.getString("domicilio"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                );

                lista.add(cliente);
            }

        } catch (SQLException e) {
            System.out.println("Error al listar clientes: " + e.getMessage());
        }

        return lista;
    }

    // Buscar cliente por RUT
    public Cliente buscarPorRut(String rut) {

        String sql = "SELECT p.rut, p.nombre, p.apellido, p.edad, " +
                "p.domicilio, c.telefono, c.correo " +
                "FROM persona p INNER JOIN cliente c ON p.rut = c.rut " +
                "WHERE p.rut = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, rut);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Cliente(
                            rs.getString("rut"),
                            rs.getString("nombre"),
                            rs.getString("apellido"),
                            rs.getInt("edad"),
                            rs.getString("domicilio"),
                            rs.getString("telefono"),
                            rs.getString("correo")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar cliente: " + e.getMessage());
        }

        return null;
    }

    // Modificar cliente
    public boolean modificar(Cliente cliente) {

        String sqlPersona = "UPDATE persona SET nombre = ?, apellido = ?, " +
                "edad = ?, domicilio = ? WHERE rut = ?";

        String sqlCliente = "UPDATE cliente SET telefono = ?, correo = ? WHERE rut = ?";

        try (Connection conexion = ConexionBD.getConnection()) {

            conexion.setAutoCommit(false);

            try {
                int personaActualizada;

                try (PreparedStatement psPersona = conexion.prepareStatement(sqlPersona)) {

                    psPersona.setString(1, cliente.getNombre());
                    psPersona.setString(2, cliente.getApellido());
                    psPersona.setInt(3, cliente.getEdad());
                    psPersona.setString(4, cliente.getDomicilio());
                    psPersona.setString(5, cliente.getRut());

                    personaActualizada = psPersona.executeUpdate();
                }

                int clienteActualizado;

                try (PreparedStatement psCliente = conexion.prepareStatement(sqlCliente)) {

                    psCliente.setString(1, cliente.getTelefono());
                    psCliente.setString(2, cliente.getCorreo());
                    psCliente.setString(3, cliente.getRut());

                    clienteActualizado = psCliente.executeUpdate();
                }

                if (personaActualizada > 0 && clienteActualizado > 0) {
                    conexion.commit();
                    return true;
                } else {
                    conexion.rollback();
                    return false;
                }

            } catch (SQLException e) {
                conexion.rollback();
                System.out.println("Error al modificar cliente: " + e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
            return false;
        }
    }

    // Eliminar cliente
    public boolean eliminar(String rut) {

        String sqlCliente = "DELETE FROM cliente WHERE rut = ?";
        String sqlPersona = "DELETE FROM persona WHERE rut = ?";

        try (Connection conexion = ConexionBD.getConnection()) {

            conexion.setAutoCommit(false);

            try {
                try (PreparedStatement psCliente = conexion.prepareStatement(sqlCliente)) {
                    psCliente.setString(1, rut);
                    psCliente.executeUpdate();
                }

                int resultado;

                try (PreparedStatement psPersona = conexion.prepareStatement(sqlPersona)) {
                    psPersona.setString(1, rut);
                    resultado = psPersona.executeUpdate();
                }

                if (resultado > 0) {
                    conexion.commit();
                    return true;
                } else {
                    conexion.rollback();
                    return false;
                }

            } catch (SQLException e) {
                conexion.rollback();
                System.out.println("Error al eliminar cliente: " + e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
            return false;
        }
    }
}
