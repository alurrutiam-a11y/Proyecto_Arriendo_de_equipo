package dao;
import java.util.List;

public interface ClienteDAO<Cliente> {
    List<Cliente> obtenerTodos() throws PersistenciaException;

    Cliente buscarporRut(String rut) throws PersistenciaException;
    void insertar(Cliente cliente) throws PersistenciaException;



}
