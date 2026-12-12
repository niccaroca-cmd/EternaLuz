
package cl.eternaluz.dao;

import cl.eternaluz.conexion.ConexionBD;
import cl.eternaluz.model.Fallecido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class FallecidoDAO {

    // Registrar fallecido
    public boolean registrar(Fallecido fallecido) {

        String sqlPersona = "INSERT INTO persona " +
                "(rut, nombre, apellido, edad, domicilio) VALUES (?, ?, ?, ?, ?)";

        String sqlFallecido = "INSERT INTO fallecido " +
                "(rut, fechaFallecimiento, lugarFallecimiento) VALUES (?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection()) {

            conexion.setAutoCommit(false);

            try {
                try (PreparedStatement psPersona = conexion.prepareStatement(sqlPersona)) {

                    psPersona.setString(1, fallecido.getRut());
                    psPersona.setString(2, fallecido.getNombre());
                    psPersona.setString(3, fallecido.getApellido());
                    psPersona.setInt(4, fallecido.getEdad());
                    psPersona.setString(5, fallecido.getDomicilio());

                    psPersona.executeUpdate();
                }

                try (PreparedStatement psFallecido = conexion.prepareStatement(sqlFallecido)) {

                    psFallecido.setString(1, fallecido.getRut());
                    psFallecido.setString(2, fallecido.getFechaFallecimiento());
                    psFallecido.setString(3, fallecido.getLugarFallecimiento());

                    psFallecido.executeUpdate();
                }

                conexion.commit();
                return true;

            } catch (SQLException e) {
                conexion.rollback();
                System.out.println("Error al registrar fallecido: " + e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
            return false;
        }
    }

    // Listar fallecidos
    public ArrayList<Fallecido> listar() {

        ArrayList<Fallecido> lista = new ArrayList<>();

        String sql = "SELECT p.rut, p.nombre, p.apellido, p.edad, " +
                "p.domicilio, f.fechaFallecimiento, f.lugarFallecimiento " +
                "FROM persona p INNER JOIN fallecido f ON p.rut = f.rut";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Fallecido fallecido = new Fallecido(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getInt("edad"),
                        rs.getString("domicilio"),
                        rs.getString("fechaFallecimiento"),
                        rs.getString("lugarFallecimiento")
                );

                lista.add(fallecido);
            }

        } catch (SQLException e) {
            System.out.println("Error al listar fallecidos: " + e.getMessage());
        }

        return lista;
    }

    // Buscar fallecido por RUT
    public Fallecido buscarPorRut(String rut) {

        String sql = "SELECT p.rut, p.nombre, p.apellido, p.edad, " +
                "p.domicilio, f.fechaFallecimiento, f.lugarFallecimiento " +
                "FROM persona p INNER JOIN fallecido f ON p.rut = f.rut " +
                "WHERE p.rut = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, rut);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Fallecido(
                            rs.getString("rut"),
                            rs.getString("nombre"),
                            rs.getString("apellido"),
                            rs.getInt("edad"),
                            rs.getString("domicilio"),
                            rs.getString("fechaFallecimiento"),
                            rs.getString("lugarFallecimiento")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar fallecido: " + e.getMessage());
        }

        return null;
    }

    // Modificar fallecido
    public boolean modificar(Fallecido fallecido) {

        String sqlPersona = "UPDATE persona SET nombre = ?, apellido = ?, " +
                "edad = ?, domicilio = ? WHERE rut = ?";

        String sqlFallecido = "UPDATE fallecido SET fechaFallecimiento = ?, " +
                "lugarFallecimiento = ? WHERE rut = ?";

        try (Connection conexion = ConexionBD.getConnection()) {

            conexion.setAutoCommit(false);

            try {
                int personaActualizada;

                try (PreparedStatement psPersona = conexion.prepareStatement(sqlPersona)) {

                    psPersona.setString(1, fallecido.getNombre());
                    psPersona.setString(2, fallecido.getApellido());
                    psPersona.setInt(3, fallecido.getEdad());
                    psPersona.setString(4, fallecido.getDomicilio());
                    psPersona.setString(5, fallecido.getRut());

                    personaActualizada = psPersona.executeUpdate();
                }

                int fallecidoActualizado;

                try (PreparedStatement psFallecido = conexion.prepareStatement(sqlFallecido)) {

                    psFallecido.setString(1, fallecido.getFechaFallecimiento());
                    psFallecido.setString(2, fallecido.getLugarFallecimiento());
                    psFallecido.setString(3, fallecido.getRut());

                    fallecidoActualizado = psFallecido.executeUpdate();
                }

                if (personaActualizada > 0 && fallecidoActualizado > 0) {
                    conexion.commit();
                    return true;
                } else {
                    conexion.rollback();
                    return false;
                }

            } catch (SQLException e) {
                conexion.rollback();
                System.out.println("Error al modificar fallecido: " + e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
            return false;
        }
    }

    // Eliminar fallecido
    public boolean eliminar(String rut) {

        String sqlFallecido = "DELETE FROM fallecido WHERE rut = ?";
        String sqlPersona = "DELETE FROM persona WHERE rut = ?";

        try (Connection conexion = ConexionBD.getConnection()) {

            conexion.setAutoCommit(false);

            try {
                try (PreparedStatement psFallecido = conexion.prepareStatement(sqlFallecido)) {
                    psFallecido.setString(1, rut);
                    psFallecido.executeUpdate();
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
                System.out.println("Error al eliminar fallecido: " + e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
            return false;
        }
    }
}
