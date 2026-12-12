package dao;

import conexion.ConexionBD;
import model.*;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EquipoDAOimp implements EquipoDAO {
    @Override
    public List<Equipo> obtenerTodos() throws PersistenciaException {


        List<Equipo> equipos = new ArrayList<>();

        Map<Integer, Cliente> clientes = new HashMap<>();

        String sql = "SELECT e.id, e.id_tipo, e.codigo, e.id_estado, e.marca, e.modelo, e.dias_arriendo, "
                + "e.megapixeles, e.lente, e.autonomia_min, e.alcance_m, e.potencia_w, e.incluye_tripode, "
                + "c.id AS id_cliente, c.rut, c.nombre, c.telefono "
                + "FROM equipo e JOIN cliente c ON c.id = e.id_cliente "
                + "ORDER BY e.id";

        try (Connection cnx = ConexionBD.getConnection();
             Statement sentencia = cnx.createStatement();
             ResultSet rs = sentencia.executeQuery(sql)) {

            while (rs.next()) {
                int idCliente = rs.getInt("id_cliente");
                Cliente cliente = clientes.get(idCliente);
                if (cliente == null) {
                    cliente = new Cliente(idCliente, rs.getString("rut"),
                            rs.getString("nombre"), rs.getString("telefono"));
                    clientes.put(idCliente, cliente);
                }
                Equipo equipo = mapear(rs, cliente);
                cliente.agregarEquipo(equipo);
                equipos.add(equipo);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer los equipos: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("Hay un equipo con datos inválidos en la base de datos: " + e.getMessage(), e);
        }

        return equipos;
    }

    private Equipo mapear(ResultSet rs, Cliente cliente) throws SQLException {
        int id = rs.getInt("id");
        String codigo = rs.getString("codigo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int dias = rs.getInt("dias_arriendo");
        EstadoEquipo estado = EstadoEquipo.desdeId(rs.getInt("id_estado"));

        switch (rs.getInt("id_tipo")) {
            case Camara.ID_TIPO:
                return new Camara(id, codigo, marca, modelo, dias, estado, cliente,
                        rs.getInt("megapixeles"), Lente.valueOf(rs.getString("lente")));
            case Dron.ID_TIPO:
                return new Dron(id, codigo, marca, modelo, dias, estado, cliente,
                        rs.getInt("autonomia_min"), rs.getInt("alcance_m"));
            case Iluminacion.ID_TIPO:
                return new Iluminacion(id, codigo, marca, modelo, dias, estado, cliente,
                        rs.getInt("potencia_w"), rs.getBoolean("incluye_tripode"));
            default:
                throw new IllegalArgumentException("Tipo de equipo desconocido en el registro " + id + ".");
        }
    }

    @Override
    public void insertar(Equipo equipo) throws PersistenciaException {

        String sql = "INSERT INTO equipo "
                + "(id_tipo, codigo, id_cliente, id_estado, marca, modelo, dias_arriendo, "
                + "megapixeles, lente, autonomia_min, alcance_m, potencia_w, incluye_tripode) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setInt(1, equipo.getIdTipo());
            sentencia.setString(2, equipo.getCodigo());
            sentencia.setInt(3, equipo.getCliente().getId());
            sentencia.setInt(4, equipo.getEstado().getId());
            sentencia.setString(5, equipo.getMarca());
            sentencia.setString(6, equipo.getModelo());
            sentencia.setInt(7, equipo.getDiasArriendo());
            asignarDatosPropios(sentencia, 8, equipo);

            sentencia.executeUpdate();

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    equipo.setId(claves.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el equipo: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Equipo equipo) throws PersistenciaException {

        String sql = "UPDATE equipo SET id_estado = ?, marca = ?, modelo = ?, dias_arriendo = ?, "
                + "megapixeles = ?, lente = ?, autonomia_min = ?, alcance_m = ?, "
                + "potencia_w = ?, incluye_tripode = ? "
                + "WHERE id = ?";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql)) {

            sentencia.setInt(1, equipo.getEstado().getId());
            sentencia.setString(2, equipo.getMarca());
            sentencia.setString(3, equipo.getModelo());
            sentencia.setInt(4, equipo.getDiasArriendo());
            asignarDatosPropios(sentencia, 5, equipo);
            sentencia.setInt(11, equipo.getId());

            if (sentencia.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo actualizar: el equipo "
                        + equipo.getCodigo() + " ya no existe.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el equipo: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {

        String sql = "DELETE FROM equipo WHERE id = ?";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql)) {

            sentencia.setInt(1, id);
            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el equipo: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        return contar("SELECT COUNT(*) FROM equipo WHERE codigo = ?", codigo) > 0;
    }

    @Override
    public int contarPorCliente(int idCliente) throws PersistenciaException {
        return contar("SELECT COUNT(*) FROM equipo WHERE id_cliente = ?", idCliente);
    }

    @Override
    public int contarNoDevueltosPorTipo(int idTipo) throws PersistenciaException {
        return contar("SELECT COUNT(*) FROM equipo WHERE id_tipo = ? AND id_estado <> ?",
                idTipo, EstadoEquipo.DEVUELTO.getId());
    }

    // ---------------------------------------------------------------- apoyo

    /**
     * Asigna, desde la posición indicada, las 6 columnas de datos propios, en este orden:
     * megapíxeles, lente, autonomía, alcance, potencia e incluye trípode.
     * Las columnas que no corresponden al tipo del equipo quedan en NULL.
     */
    private void asignarDatosPropios(PreparedStatement ps, int desde, Equipo equipo) throws SQLException {
        for (int i = 0; i < 6; i++) {
            ps.setNull(desde + i, i == 1 ? Types.VARCHAR : (i == 5 ? Types.BOOLEAN : Types.INTEGER));
        }
        if (equipo instanceof Camara camara) {
            ps.setInt(desde, camara.getMegapixeles());
            ps.setString(desde + 1, camara.getLente().name());
        } else if (equipo instanceof Dron dron) {
            ps.setInt(desde + 2, dron.getAutonomiaMinutos());
            ps.setInt(desde + 3, dron.getAlcanceMetros());
        } else if (equipo instanceof Iluminacion ilu) {
            ps.setInt(desde + 4, ilu.getPotenciaWatts());
            ps.setBoolean(desde + 5, ilu.isIncluyeTripode());
        } else {
            throw new SQLException("Tipo de equipo no válido.");
        }
    }

    private int contar(String sql, Object... parametros) throws PersistenciaException {
        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql)) {

            for (int i = 0; i < parametros.length; i++) {
                sentencia.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = sentencia.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar la base de datos: " + e.getMessage(), e);
        }
    }

}
