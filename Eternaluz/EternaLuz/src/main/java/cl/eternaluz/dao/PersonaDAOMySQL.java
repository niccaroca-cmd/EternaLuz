
package cl.eternaluz.dao;

import cl.eternaluz.model.Persona;
import cl.eternaluz.model.Cliente;
import cl.eternaluz.model.Fallecido;

import java.util.ArrayList;

public class PersonaDAOMySQL implements IPersonaDAO {

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final FallecidoDAO fallecidoDAO = new FallecidoDAO();

    @Override
    public boolean registrar(Persona persona) throws PersistenciaException {

        boolean resultado;

        if (persona instanceof Cliente) {
            resultado = clienteDAO.registrar((Cliente) persona);

        } else if (persona instanceof Fallecido) {
            resultado = fallecidoDAO.registrar((Fallecido) persona);

        } else {
            throw new PersistenciaException("Tipo de persona no válido");
        }

        if (!resultado) {
            throw new PersistenciaException("No se pudo registrar la persona");
        }

        return true;
    }

    @Override
    public ArrayList<Persona> listar() throws PersistenciaException {

        ArrayList<Persona> lista = new ArrayList<>();

        lista.addAll(clienteDAO.listar());
        lista.addAll(fallecidoDAO.listar());

        return lista;
    }

    @Override
    public Persona buscarPorRut(String rut) throws PersistenciaException {

        Cliente cliente = clienteDAO.buscarPorRut(rut);

        if (cliente != null) {
            return cliente;
        }

        Fallecido fallecido = fallecidoDAO.buscarPorRut(rut);

        if (fallecido != null) {
            return fallecido;
        }

        return null;
    }

    @Override
    public boolean modificar(Persona persona) throws PersistenciaException {

        boolean resultado;

        if (persona instanceof Cliente) {
            resultado = clienteDAO.modificar((Cliente) persona);

        } else if (persona instanceof Fallecido) {
            resultado = fallecidoDAO.modificar((Fallecido) persona);

        } else {
            throw new PersistenciaException("Tipo de persona no válido");
        }

        if (!resultado) {
            throw new PersistenciaException("No se pudo modificar la persona");
        }

        return true;
    }


    @Override
    public boolean eliminar(String rut) throws PersistenciaException {

        Cliente cliente = clienteDAO.buscarPorRut(rut);

        if (cliente != null) {
            if (!clienteDAO.eliminar(rut)) {
                throw new PersistenciaException("No se pudo eliminar el cliente");
            }
            return true;
        }

        Fallecido fallecido = fallecidoDAO.buscarPorRut(rut);

        if (fallecido != null) {
            if (!fallecidoDAO.eliminar(rut)) {
                throw new PersistenciaException("No se pudo eliminar el fallecido");
            }
            return true;
        }

        throw new PersistenciaException("No existe una persona con el RUT indicado");
    }

}

