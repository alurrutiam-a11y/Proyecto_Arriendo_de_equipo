package dao;
import model.Cliente;
import java.util.List;


public interface ClienteDAO {
    List<Cliente>obtenerTodos() throws PersistenciaExeption;
    Cliente buscarPorRut(String rut) throws PersistenciaExeption;
    void insertar(Cliente cliente) throws PersistenciaExeption;


}
