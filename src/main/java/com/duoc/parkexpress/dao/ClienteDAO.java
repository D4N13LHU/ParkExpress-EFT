package com.duoc.parkexpress.dao;

import com.parkexpress.exception.PersistenciaException;
import com.parkexpress.model.Cliente;
import java.util.List;
import java.util.Optional;

public interface ClienteDAO {
    void insertar(Cliente cliente) throws PersistenciaException;
    void actualizar(Cliente cliente) throws PersistenciaException;
    void eliminar(String rut) throws PersistenciaException;
    Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException;
    List<Cliente> listarTodos() throws PersistenciaException;
}