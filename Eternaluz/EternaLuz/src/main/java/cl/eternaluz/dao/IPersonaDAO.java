package cl.eternaluz.dao;

import cl.eternaluz.model.Persona;
import java.util.ArrayList;

public interface IPersonaDAO {

    boolean registrar(Persona persona) throws PersistenciaException;

    ArrayList<Persona> listar() throws PersistenciaException;

    Persona buscarPorRut(String rut) throws PersistenciaException;

    boolean modificar(Persona persona) throws PersistenciaException;

    boolean eliminar(String rut) throws PersistenciaException;
}
