package com.duoc.parkexpress.repository;

import com.parkexpress.dao.ClienteDAO;
import com.parkexpress.dao.VehiculoDAO;
import com.parkexpress.exception.PersistenciaException;
import com.parkexpress.exception.ReglaNegocioException;
import com.parkexpress.model.Automovil;
import com.parkexpress.model.Cliente;
import com.parkexpress.model.Motocicleta;
import com.parkexpress.model.Vehiculo;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EstacionamientoRepository {
    public static final int MAX_VEHICULOS_ACTIVOS_POR_CLIENTE = 2;
    public static final int CAPACIDAD_MAX_AUTOMOVILES = 20;
    public static final int CAPACIDAD_MAX_MOTOCICLETAS = 10;

    private final VehiculoDAO vehiculoDAO;
    private final ClienteDAO clienteDAO;
    private final List<Vehiculo> vehiculosCache;

    public EstacionamientoRepository(VehiculoDAO vehiculoDAO, ClienteDAO clienteDAO) throws PersistenciaException {
        this.vehiculoDAO = vehiculoDAO;
        this.clienteDAO = clienteDAO;
        this.vehiculosCache = new ArrayList<>();
        recargarVehiculos();
    }

    public final void recargarVehiculos() throws PersistenciaException {
        vehiculosCache.clear();
        vehiculosCache.addAll(vehiculoDAO.listarTodos());
    }

    public List<Vehiculo> obtenerTodosVehiculos() throws PersistenciaException {
        recargarVehiculos();
        return new ArrayList<>(vehiculosCache);
    }

    public void registrarVehiculo(Vehiculo nuevo) throws PersistenciaException, ReglaNegocioException {
        recargarVehiculos();

        if (vehiculoDAO.buscarPorTicket(nuevo.getCodigoTicket()).isPresent()) {
            throw new ReglaNegocioException("El código de ticket " + nuevo.getCodigoTicket() + " ya existe.");
        }

        boolean patenteActiva = vehiculosCache.stream()
                .anyMatch(v -> v.isActivo() && v.getPatente().equalsIgnoreCase(nuevo.getPatente()));
        if (patenteActiva) {
            throw new ReglaNegocioException("La patente " + nuevo.getPatente() + " ya tiene una estadía activa en el recinto.");
        }

        long activosCliente = vehiculosCache.stream()
                .filter(v -> v.isActivo() && v.getCliente().getRut().equalsIgnoreCase(nuevo.getCliente().getRut()))
                .count();
        if (activosCliente >= MAX_VEHICULOS_ACTIVOS_POR_CLIENTE) {
            throw new ReglaNegocioException("Regla R2: El cliente " + nuevo.getCliente().getNombreCompleto()
                    + " ya alcanzó el límite de " + MAX_VEHICULOS_ACTIVOS_POR_CLIENTE + " vehículos activos.");
        }

        if (nuevo instanceof Automovil) {
            long autosActivos = contarAutomovilesActivos();
            if (autosActivos >= CAPACIDAD_MAX_AUTOMOVILES) {
                throw new ReglaNegocioException("Regla R3: Capacidad máxima alcanzada (" + CAPACIDAD_MAX_AUTOMOVILES + " automóviles activos).");
            }
        } else if (nuevo instanceof Motocicleta) {
            long motosActivas = contarMotocicletasActivas();
            if (motosActivas >= CAPACIDAD_MAX_MOTOCICLETAS) {
                throw new ReglaNegocioException("Regla R3: Capacidad máxima alcanzada (" + CAPACIDAD_MAX_MOTOCICLETAS + " motocicletas activas).");
            }
        }

        vehiculoDAO.insertar(nuevo);
        vehiculosCache.add(nuevo);
    }

    public void actualizarVehiculo(Vehiculo editado) throws PersistenciaException, ReglaNegocioException {
        recargarVehiculos();

        boolean patenteDuplicada = vehiculosCache.stream()
                .anyMatch(v -> v.isActivo()
                        && !v.getCodigoTicket().equals(editado.getCodigoTicket())
                        && v.getPatente().equalsIgnoreCase(editado.getPatente()));
        if (patenteDuplicada) {
            throw new ReglaNegocioException("La patente " + editado.getPatente() + " pertenece a otro vehículo activo.");
        }

        if (editado.isActivo()) {
            long activosCliente = vehiculosCache.stream()
                    .filter(v -> v.isActivo()
                            && !v.getCodigoTicket().equals(editado.getCodigoTicket())
                            && v.getCliente().getRut().equalsIgnoreCase(editado.getCliente().getRut()))
                    .count();
            if (activosCliente >= MAX_VEHICULOS_ACTIVOS_POR_CLIENTE) {
                throw new ReglaNegocioException("Regla R2: El cliente seleccionado ya tiene "
                        + MAX_VEHICULOS_ACTIVOS_POR_CLIENTE + " vehículos activos.");
            }
        }

        vehiculoDAO.actualizar(editado);
        recargarVehiculos();
    }

    public void eliminarVehiculo(String codigoTicket) throws PersistenciaException {
        vehiculoDAO.eliminar(codigoTicket);
        vehiculosCache.removeIf(v -> v.getCodigoTicket().equals(codigoTicket));
    }

    public void avanzarEstadoVehiculo(String codigoTicket) throws PersistenciaException, ReglaNegocioException {
        Vehiculo vehiculo = buscarVehiculoEnCache(codigoTicket);
        vehiculo.avanzarEstado();
        vehiculoDAO.actualizar(vehiculo);
        recargarVehiculos();
    }

    public void aplicarConvenioVehiculo(String codigoTicket) throws PersistenciaException, ReglaNegocioException {
        Vehiculo vehiculo = buscarVehiculoEnCache(codigoTicket);
        vehiculo.aplicarDescuentoConvenio();
        vehiculoDAO.actualizar(vehiculo);
        recargarVehiculos();
    }

    public void extenderEstadiaVehiculo(String codigoTicket, int horasExtra) throws PersistenciaException, ReglaNegocioException {
        Vehiculo vehiculo = buscarVehiculoEnCache(codigoTicket);
        vehiculo.extenderEstadia(horasExtra);
        vehiculoDAO.actualizar(vehiculo);
        recargarVehiculos();
    }

    public long contarAutomovilesActivos() {
        return vehiculosCache.stream()
                .filter(v -> v.isActivo() && v instanceof Automovil)
                .count();
    }

    public long contarMotocicletasActivas() {
        return vehiculosCache.stream()
                .filter(v -> v.isActivo() && v instanceof Motocicleta)
                .count();
    }

    public String generarSiguienteCodigoTicket() {
        int maxNumero = 0;
        for (Vehiculo v : vehiculosCache) {
            String numStr = v.getCodigoTicket().substring(4);
            int num = Integer.parseInt(numStr);
            if (num > maxNumero) {
                maxNumero = num;
            }
        }
        return String.format("TKT-%04d", maxNumero + 1);
    }

    private Vehiculo buscarVehiculoEnCache(String codigoTicket) throws PersistenciaException {
        Optional<Vehiculo> encontrado = vehiculosCache.stream()
                .filter(v -> v.getCodigoTicket().equals(codigoTicket))
                .findFirst();
        if (encontrado.isEmpty()) {
            throw new PersistenciaException("No se encontró el vehículo con ticket " + codigoTicket);
        }
        return encontrado.get();
    }

    public List<Cliente> listarClientes() throws PersistenciaException {
        return clienteDAO.listarTodos();
    }

    public void registrarCliente(Cliente cliente) throws PersistenciaException, ReglaNegocioException {
        if (clienteDAO.buscarPorRut(cliente.getRut()).isPresent()) {
            throw new ReglaNegocioException("Ya existe un cliente registrado con el RUT " + cliente.getRut());
        }
        clienteDAO.insertar(cliente);
    }

    public void actualizarCliente(Cliente cliente) throws PersistenciaException {
        clienteDAO.actualizar(cliente);
    }

    public void eliminarCliente(String rut) throws PersistenciaException {
        clienteDAO.eliminar(rut);
    }
}