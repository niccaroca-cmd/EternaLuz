
package cl.eternaluz.dao;

import cl.eternaluz.model.Persona;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PersonaDAO {

    public boolean registrar(Connection conexion, Persona persona) throws SQLException {

        String sql = "INSERT INTO persona " +
                "(rut, nombre, apellido, edad, domicilio) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, persona.getRut());
            ps.setString(2, persona.getNombre());
            ps.setString(3, persona.getApellido());
            ps.setInt(4, persona.getEdad());
            ps.setString(5, persona.getDomicilio());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean modificar(Connection conexion, Persona persona) throws SQLException {

        String sql = "UPDATE persona SET nombre = ?, apellido = ?, " +
                "edad = ?, domicilio = ? WHERE rut = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, persona.getNombre());
            ps.setString(2, persona.getApellido());
            ps.setInt(3, persona.getEdad());
            ps.setString(4, persona.getDomicilio());
            ps.setString(5, persona.getRut());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(Connection conexion, String rut) throws SQLException {

        String sql = "DELETE FROM persona WHERE rut = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, rut);
            return ps.executeUpdate() > 0;
        }
    }
}
