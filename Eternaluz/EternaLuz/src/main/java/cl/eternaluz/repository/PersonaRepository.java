
package cl.eternaluz.repository;

import cl.eternaluz.dao.IPersonaDAO;
import cl.eternaluz.dao.PersonaDAOMySQL;
import cl.eternaluz.dao.PersistenciaException;
import cl.eternaluz.model.Cliente;
import cl.eternaluz.model.Fallecido;
import cl.eternaluz.model.Persona;

import java.util.ArrayList;

public class PersonaRepository {

    private final IPersonaDAO personaDAO;

    public PersonaRepository() {
        personaDAO = new PersonaDAOMySQL();
    }

    public boolean registrar(Cliente cliente) {
        try {
            return personaDAO.registrar(cliente);
        } catch (PersistenciaException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public boolean registrar(Fallecido fallecido) {
        try {
            return personaDAO.registrar(fallecido);
        } catch (PersistenciaException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public ArrayList<Persona> listar() {
        try {
            return personaDAO.listar();
        } catch (PersistenciaException e) {
            System.out.println(e.getMessage());
            return new ArrayList<>();
        }
    }

    public Persona buscarPorRut(String rut) {
        try {
            return personaDAO.buscarPorRut(rut);
        } catch (PersistenciaException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    public boolean modificar(Cliente cliente) {
        try {
            return personaDAO.modificar(cliente);
        } catch (PersistenciaException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public boolean modificar(Fallecido fallecido) {
        try {
            return personaDAO.modificar(fallecido);
        } catch (PersistenciaException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }


    public boolean eliminarCliente(String rut) {
        try {
            Persona persona = personaDAO.buscarPorRut(rut);

            if (persona instanceof Cliente) {
                return personaDAO.eliminar(rut);
            }

            return false;

        } catch (PersistenciaException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public boolean eliminarFallecido(String rut) {
        try {
            Persona persona = personaDAO.buscarPorRut(rut);

            if (persona instanceof Fallecido) {
                return personaDAO.eliminar(rut);
            }

            return false;

        } catch (PersistenciaException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

}
