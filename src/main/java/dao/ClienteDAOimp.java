package dao;

import conexion.ConexionBD;
import model.Cliente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOimp implements ClienteDAO {
    private static final String COLUMNAS = "id, rut, nombre, telefono";

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT " + COLUMNAS + " FROM cliente ORDER BY nombre";

        try (Connection cnx = ConexionBD.getConnection();
             Statement sentencia = cnx.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {

            while (resultado.next()) {
                clientes.add(mapear(resultado));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer los clientes: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("Hay un cliente con datos inválidos en la base de datos: " + e.getMessage(), e);
        }
        return clientes;
    }
    @Override
    public Cliente buscarPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT " + COLUMNAS + " FROM cliente WHERE rut = ?";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql)) {

            sentencia.setString(1, rut);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el cliente: " + e.getMessage(), e);
        }
    }
    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?)";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setString(1, cliente.getRut());
            sentencia.setString(2, cliente.getNombre());
            sentencia.setString(3, cliente.getTelefono());
            sentencia.executeUpdate();

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    cliente.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el cliente: " + e.getMessage(), e);
        }
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(rs.getInt("id"), rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
    }


}
