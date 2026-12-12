package cl.eternaluz;

import cl.eternaluz.conexion.ConexionBD;
import java.sql.Connection;

public class PruebaConexion {

    public static void main(String[] args) {

        try {
            Connection conexion = ConexionBD.getConnection();

            System.out.println("Conexión exitosa a MySQL");

            conexion.close();

        } catch (Exception e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }
}
