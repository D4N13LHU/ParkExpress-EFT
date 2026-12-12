package com.duoc.parkexpress.dao;

import com.parkexpress.config.ConexionBD;
import com.parkexpress.exception.PersistenciaException;
import com.parkexpress.exception.ValidacionException;
import com.parkexpress.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDAOImpl implements com.parkexpress.dao.ClienteDAO {

    private static final String SQL_INSERT =
            "INSERT INTO clientes (rut, nombre_completo, telefono, correo) VALUES (?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE clientes SET nombre_completo = ?, telefono = ?, correo = ? WHERE rut = ?";
    private static final String SQL_DELETE =
            "DELETE FROM clientes WHERE rut = ?";
    private static final String SQL_SELECT_BY_RUT =
            "SELECT rut, nombre_completo, telefono, correo FROM clientes WHERE rut = ?";
    private static final String SQL_SELECT_ALL =
            "SELECT rut, nombre_completo, telefono, correo FROM clientes ORDER BY nombre_completo ASC";

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        validarClienteNoNulo(cliente);
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
                ps.setString(1, cliente.getRut());
                ps.setString(2, cliente.getNombreCompleto());
                ps.setString(3, cliente.getTelefono());
                ps.setString(4, cliente.getCorreo());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo registrar el cliente en la base de datos.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar cliente: " + e.getMessage(), e);
        } finally {
            cerrarSeguro(conn);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        validarClienteNoNulo(cliente);
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
                ps.setString(1, cliente.getNombreCompleto());
                ps.setString(2, cliente.getTelefono());
                ps.setString(3, cliente.getCorreo());
                ps.setString(4, cliente.getRut());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException(
                            "No se encontró el cliente con RUT " + cliente.getRut() + " para actualizar.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar cliente: " + e.getMessage(), e);
        } finally {
            cerrarSeguro(conn);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        validarRutNoVacio(rut);
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
                ps.setString(1, rut.trim());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontró el cliente con RUT " + rut + " para eliminar.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se puede eliminar el cliente (puede tener registros asociados): " + e.getMessage(), e);
        } finally {
            cerrarSeguro(conn);
        }
    }

    @Override
    public Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException {
        validarRutNoVacio(rut);
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_RUT)) {
                ps.setString(1, rut.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapearCliente(rs));
                    }
                }
            }
            return Optional.empty();
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al buscar cliente: " + e.getMessage(), e);
        } finally {
            cerrarSeguro(conn);
        }
    }

    @Override
    public List<Cliente> listarTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clientes.add(mapearCliente(rs));
                }
            }
            return clientes;
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al listar clientes: " + e.getMessage(), e);
        } finally {
            cerrarSeguro(conn);
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException, ValidacionException {
        return new Cliente(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono"),
                rs.getString("correo")
        );
    }

    private void validarClienteNoNulo(Cliente cliente) throws PersistenciaException {
        if (cliente == null) {
            throw new PersistenciaException("El objeto cliente no puede ser nulo.");
        }
    }

    private void validarRutNoVacio(String rut) throws PersistenciaException {
        if (rut == null || rut.isBlank()) {
            throw new PersistenciaException("El RUT no puede estar vacío.");
        }
    }

    private void cerrarSeguro(Connection conn) {
        if (conn != null) {
            ConexionBD.cerrarConexion(conn);
        }
    }
}