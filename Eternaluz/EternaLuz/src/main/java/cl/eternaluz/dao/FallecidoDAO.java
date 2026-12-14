
package cl.eternaluz.dao;

import cl.eternaluz.conexion.ConexionBD;
import cl.eternaluz.model.Fallecido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class FallecidoDAO {
    private PersonaDAO personaDAO = new PersonaDAO();
    private Date convertirFecha(String fecha) {
        fecha = fecha.trim();

        try {
            LocalDate fechaConvertida = LocalDate.parse(
                    fecha,
                    DateTimeFormatter.ofPattern("d/M/uuuu")
            );

            return Date.valueOf(fechaConvertida);

        } catch (DateTimeParseException e) {
            LocalDate fechaISO = LocalDate.parse(fecha);
            return Date.valueOf(fechaISO);
        }
    }

    // Registrar fallecido

    public boolean registrar(Fallecido fallecido) {

        String sqlFallecido = "INSERT INTO fallecido " +
                "(rut, fechaFallecimiento, lugarFallecimiento) VALUES (?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection()) {

            conexion.setAutoCommit(false);

            try {
                // Registrar los datos comunes de persona
                personaDAO.registrar(conexion, fallecido);

                // Registrar los datos específicos del fallecido
                try (PreparedStatement psFallecido = conexion.prepareStatement(sqlFallecido)) {

                    psFallecido.setString(1, fallecido.getRut());
                    psFallecido.setDate(2, convertirFecha(fallecido.getFechaFallecimiento()));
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

        String sqlFallecido = "UPDATE fallecido SET fechaFallecimiento = ?, " +
                "lugarFallecimiento = ? WHERE rut = ?";

        try (Connection conexion = ConexionBD.getConnection()) {

            conexion.setAutoCommit(false);

            try {
                // Modificar los datos comunes de persona
                boolean personaActualizada = personaDAO.modificar(conexion, fallecido);

                // Modificar los datos específicos del fallecido
                int fallecidoActualizado;

                try (PreparedStatement psFallecido = conexion.prepareStatement(sqlFallecido)) {

                    psFallecido.setDate(1, convertirFecha(fallecido.getFechaFallecimiento()));
                    psFallecido.setString(2, fallecido.getLugarFallecimiento());
                    psFallecido.setString(3, fallecido.getRut());

                    fallecidoActualizado = psFallecido.executeUpdate();
                }

                if (personaActualizada && fallecidoActualizado > 0) {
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

        try (Connection conexion = ConexionBD.getConnection()) {

            conexion.setAutoCommit(false);

            try {
                // Eliminar los datos específicos del fallecido
                try (PreparedStatement psFallecido = conexion.prepareStatement(sqlFallecido)) {
                    psFallecido.setString(1, rut);
                    psFallecido.executeUpdate();
                }

                // Eliminar los datos comunes de persona
                boolean personaEliminada = personaDAO.eliminar(conexion, rut);

                if (personaEliminada) {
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
