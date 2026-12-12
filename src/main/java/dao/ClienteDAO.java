package dao;
import model.Cliente;
import java.util.List;


public interface ClienteDAO {
    List<Cliente>obtenerTodos() throws PersistenciaException;
    Cliente buscarPorRut(String rut) throws PersistenciaException;
    void insertar(Cliente cliente) throws PersistenciaException;


}
