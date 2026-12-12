package com.duoc.parkexpress.dao;

import com.parkexpress.exception.PersistenciaException;
import com.parkexpress.model.Vehiculo;
import java.util.List;
import java.util.Optional;

public interface VehiculoDAO {
    void insertar(Vehiculo vehiculo) throws PersistenciaException;
    void actualizar(Vehiculo vehiculo) throws PersistenciaException;
    void eliminar(String codigoTicket) throws PersistenciaException;
    Optional<Vehiculo> buscarPorTicket(String codigoTicket) throws PersistenciaException;
    List<Vehiculo> listarTodos() throws PersistenciaException;
}