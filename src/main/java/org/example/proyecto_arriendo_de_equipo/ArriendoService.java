package org.example.proyecto_arriendo_de_equipo;

import dao.ClienteDAO;
import dao.EquipoDAO;
import dao.PersistenciaException;
import model.Cliente;
import model.Equipo;
import dao.PersistenciaException;
import model.EstadoEquipo;

import java.util.List;

public class ArriendoService {
    private final EquipoDAO equipoDAO;
    private final ClienteDAO clienteDAO;

    public ArriendoService(EquipoDAO equipoDAO, ClienteDAO clienteDAO) {
        this.equipoDAO = equipoDAO;
        this.clienteDAO = clienteDAO;
    }

    public List<Equipo> listarEquipos() throws PersistenciaException {
        return equipoDAO.obtenerTodos();
    }

    public List<Cliente> listarClientes() throws PersistenciaException {
        return clienteDAO.obtenerTodos();
    }

    public void registrarEquipo(Equipo equipo) throws PersistenciaException {
        Cliente cliente = equipo.getCliente();
        boolean clienteNuevo = cliente.getId() == 0;

        if (equipoDAO.existeCodigo(equipo.getCodigo())) {
            throw new IllegalArgumentException("Ya existe un equipo con el código "
                    + equipo.getCodigo() + ". Usa un código distinto.");
        }

        if (clienteNuevo) {
            if (clienteDAO.buscarPorRut(cliente.getRut()) != null) {
                throw new IllegalArgumentException("El RUT " + cliente.getRut()
                        + " ya está registrado. Selecciónalo en la lista de clientes.");
            }
        } else if (Reglas.R2_LIMITE_POR_CLIENTE
                && equipoDAO.contarPorCliente(cliente.getId()) >= Reglas.MAX_EQUIPOS_POR_CLIENTE) {
            throw new IllegalArgumentException("No se puede registrar: el cliente " + cliente.getNombre()
                    + " ya tiene " + Reglas.MAX_EQUIPOS_POR_CLIENTE + " equipos asociados (máximo permitido).");
        }

        // R3: capacidad por tipo, sin contar los equipos devueltos.
        if (Reglas.R3_CAPACIDAD_POR_TIPO
                && equipoDAO.contarNoDevueltosPorTipo(equipo.getIdTipo()) >= equipo.getCapacidadMaxima()) {
            throw new IllegalArgumentException("No se puede registrar: ya hay "
                    + equipo.getCapacidadMaxima() + " equipos de tipo " + equipo.getTipo()
                    + " sin devolver (capacidad máxima del tipo).");
        }

        if (clienteNuevo) {
            clienteDAO.insertar(cliente);
        }
        equipoDAO.insertar(equipo);
    }

    /** Guarda los cambios de un equipo existente (el código y el cliente no se modifican). */
    public void modificarEquipo(Equipo equipo) throws PersistenciaException {
        validarEditable(equipo);
        equipoDAO.actualizar(equipo);
    }

    /** Pasa el equipo al siguiente estado: Reservado → Arrendado → Devuelto. */
    public void avanzarEstado(Equipo equipo) throws PersistenciaException {
        EstadoEquipo siguiente = equipo.getEstado().siguiente();
        if (siguiente == null) {
            throw new IllegalArgumentException("El equipo " + equipo.getCodigo()
                    + " ya está en el último estado (" + equipo.getEstado() + ").");
        }
        equipo.setEstado(siguiente);
        equipoDAO.actualizar(equipo);
    }

    public void eliminarEquipo(Equipo equipo) throws PersistenciaException {
        validarEditable(equipo);
        equipoDAO.eliminar(equipo.getId());
    }

    /** R1: un equipo en el último estado (Devuelto) no puede editarse ni eliminarse. */
    public void validarEditable(Equipo equipo) {
        if (Reglas.R1_AVANCE_DE_ESTADO && equipo.getEstado().esUltimo()) {
            throw new IllegalArgumentException("El equipo " + equipo.getCodigo() + " está en el último estado ("
                    + equipo.getEstado() + ") y no puede editarse ni eliminarse.");
        }
    }
}


