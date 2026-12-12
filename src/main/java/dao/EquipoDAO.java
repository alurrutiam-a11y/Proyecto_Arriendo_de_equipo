package dao;

import model.Cliente;
import model.Equipo;

import java.util.List;

public interface EquipoDAO {
    List<Equipo> obtenerTodos() throws PersistenciaException;
    void insertar(Equipo equipo) throws PersistenciaException;


    void actualizar(Equipo equipo) throws PersistenciaException;


    void eliminar(int id) throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;

    int contarPorCliente(int idCliente) throws PersistenciaException;

    int contarNoDevueltosPorTipo(int idTipo) throws PersistenciaException;
}
