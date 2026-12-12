package com.duoc.parkexpress.dao;

import com.parkexpress.config.ConexionBD;
import com.parkexpress.exception.PersistenciaException;
import com.parkexpress.exception.ValidacionException;
import com.parkexpress.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VehiculoDAOImpl implements VehiculoDAO {

    @Override
    public void insertar(Vehiculo vehiculo) throws PersistenciaException {
        String sql = "INSERT INTO vehiculos (codigo_ticket, tipo_vehiculo, patente, horas_estadia, estado, " +
                "descuento_aplicado, cliente_rut, tipo_carroceria, numero_puertas, cilindrada, tipo_moto) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, vehiculo.getCodigoTicket());
                ps.setString(2, vehiculo.getTipoVehiculo());
                ps.setString(3, vehiculo.getPatente());
                ps.setInt(4, vehiculo.getHorasEstadia());
                ps.setString(5, vehiculo.getEstado().name());
                ps.setBoolean(6, vehiculo.isDescuentoAplicado());
                ps.setString(7, vehiculo.getCliente().getRut());
                asignarCamposSubtipo(ps, vehiculo);

                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se pudo registrar el vehículo en la base de datos.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar vehículo: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void actualizar(Vehiculo vehiculo) throws PersistenciaException {
        String sql = "UPDATE vehiculos SET patente = ?, horas_estadia = ?, estado = ?, descuento_aplicado = ?, " +
                "cliente_rut = ?, tipo_carroceria = ?, numero_puertas = ?, cilindrada = ?, tipo_moto = ? " +
                "WHERE codigo_ticket = ?";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, vehiculo.getPatente());
                ps.setInt(2, vehiculo.getHorasEstadia());
                ps.setString(3, vehiculo.getEstado().name());
                ps.setBoolean(4, vehiculo.isDescuentoAplicado());
                ps.setString(5, vehiculo.getCliente().getRut());

                if (vehiculo instanceof Automovil auto) {
                    ps.setString(6, auto.getTipoCarroceria().name());
                    ps.setInt(7, auto.getNumeroPuertas());
                    ps.setNull(8, Types.INTEGER);
                    ps.setNull(9, Types.VARCHAR);
                } else if (vehiculo instanceof Motocicleta moto) {
                    ps.setNull(6, Types.VARCHAR);
                    ps.setNull(7, Types.INTEGER);
                    ps.setInt(8, moto.getCilindrada());
                    ps.setString(9, moto.getTipoMoto().name());
                }
                ps.setString(10, vehiculo.getCodigoTicket());

                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se encontró el ticket " + vehiculo.getCodigoTicket() + " para actualizar.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar vehículo: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void eliminar(String codigoTicket) throws PersistenciaException {
        String sql = "DELETE FROM vehiculos WHERE codigo_ticket = ?";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, codigoTicket);
                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se encontró el ticket " + codigoTicket + " para eliminar.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar vehículo: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public Optional<Vehiculo> buscarPorTicket(String codigoTicket) throws PersistenciaException {
        String sql = "SELECT v.*, c.nombre_completo, c.telefono, c.correo " +
                "FROM vehiculos v INNER JOIN clientes c ON v.cliente_rut = c.rut " +
                "WHERE v.codigo_ticket = ?";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, codigoTicket);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapearVehiculo(rs));
                    }
                }
            }
            return Optional.empty();
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al buscar ticket: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public List<Vehiculo> listarTodos() throws PersistenciaException {
        String sql = "SELECT v.*, c.nombre_completo, c.telefono, c.correo " +
                "FROM vehiculos v INNER JOIN clientes c ON v.cliente_rut = c.rut " +
                "ORDER BY v.codigo_ticket ASC";
        List<Vehiculo> lista = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearVehiculo(rs));
                }
            }
            return lista;
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al listar vehículos: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    private void asignarCamposSubtipo(PreparedStatement ps, Vehiculo vehiculo) throws SQLException {
        if (vehiculo instanceof Automovil auto) {
            ps.setString(8, auto.getTipoCarroceria().name());
            ps.setInt(9, auto.getNumeroPuertas());
            ps.setNull(10, Types.INTEGER);
            ps.setNull(11, Types.VARCHAR);
        } else if (vehiculo instanceof Motocicleta moto) {
            ps.setNull(8, Types.VARCHAR);
            ps.setNull(9, Types.INTEGER);
            ps.setInt(10, moto.getCilindrada());
            ps.setString(11, moto.getTipoMoto().name());
        }
    }

    private Vehiculo mapearVehiculo(ResultSet rs) throws SQLException, ValidacionException {
        Cliente cliente = new Cliente(
                rs.getString("cliente_rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono"),
                rs.getString("correo")
        );

        String ticket = rs.getString("codigo_ticket");
        String tipo = rs.getString("tipo_vehiculo");
        String patente = rs.getString("patente");
        int horas = rs.getInt("horas_estadia");
        EstadoVehiculo estado = EstadoVehiculo.valueOf(rs.getString("estado"));
        boolean descuento = rs.getBoolean("descuento_aplicado");

        if ("AUTOMOVIL".equalsIgnoreCase(tipo)) {
            TipoCarroceria carroceria = TipoCarroceria.valueOf(rs.getString("tipo_carroceria"));
            int puertas = rs.getInt("numero_puertas");
            return new Automovil(ticket, patente, horas, estado, descuento, cliente, carroceria, puertas);
        } else {
            int cilindrada = rs.getInt("cilindrada");
            TipoMoto tipoMoto = TipoMoto.valueOf(rs.getString("tipo_moto"));
            return new Motocicleta(ticket, patente, horas, estado, descuento, cliente, cilindrada, tipoMoto);
        }
    }
}