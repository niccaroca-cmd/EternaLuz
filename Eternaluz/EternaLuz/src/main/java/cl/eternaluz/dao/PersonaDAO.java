
package cl.eternaluz.dao;

import cl.eternaluz.conexion.ConexionBD;
import cl.eternaluz.model.Persona;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class PersonaDAO {

    // Registrar una persona
    public boolean registrar(Persona persona) {

        String sql = "INSERT INTO persona (rut, nombre, apellido, edad, domicilio) VALUES (?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, persona.getRut());
            ps.setString(2, persona.getNombre());
            ps.setString(3, persona.getApellido());
            ps.setInt(4, persona.getEdad());
            ps.setString(5, persona.getDomicilio());

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("Error al registrar persona: " + e.getMessage());
            return false;
        }
    }

    // Listar todas las personas
    public ArrayList<Persona> listar() {

        ArrayList<Persona> lista = new ArrayList<>();

        String sql = "SELECT * FROM persona";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Persona persona = new Persona(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getInt("edad"),
                        rs.getString("domicilio")
                ) {
                };

                lista.add(persona);
            }

        } catch (SQLException e) {
            System.out.println("Error al listar personas: " + e.getMessage());
        }

        return lista;
    }

    // Buscar persona por RUT
    public Persona buscarPorRut(String rut) {

        String sql = "SELECT * FROM persona WHERE rut = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, rut);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Persona(
                            rs.getString("rut"),
                            rs.getString("nombre"),
                            rs.getString("apellido"),
                            rs.getInt("edad"),
                            rs.getString("domicilio")
                    ) {
                    };
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar persona: " + e.getMessage());
        }

        return null;
    }

    // Modificar persona
    public boolean modificar(Persona persona) {

        String sql = "UPDATE persona SET nombre = ?, apellido = ?, edad = ?, domicilio = ? WHERE rut = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, persona.getNombre());
            ps.setString(2, persona.getApellido());
            ps.setInt(3, persona.getEdad());
            ps.setString(4, persona.getDomicilio());
            ps.setString(5, persona.getRut());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al modificar persona: " + e.getMessage());
            return false;
        }
    }

    // Eliminar persona
    public boolean eliminar(String rut) {

        String sql = "DELETE FROM persona WHERE rut = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, rut);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar persona: " + e.getMessage());
            return false;
        }
    }
}
