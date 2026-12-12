package com.duoc.parkexpress.model;

import com.parkexpress.exception.ReglaNegocioException;
import com.parkexpress.exception.ValidacionException;

public abstract class Vehiculo implements Gestionable {
    private final String codigoTicket;
    private String patente;
    private int horasEstadia;
    private EstadoVehiculo estado;
    private boolean descuentoAplicado;
    private Cliente cliente;

    public Vehiculo(String codigoTicket, String patente, int horasEstadia, Cliente cliente) throws ValidacionException {
        if (codigoTicket == null || !codigoTicket.trim().matches("^TKT-\\d{4}$")) {
            throw new ValidacionException("El código de ticket debe tener el formato TKT-XXXX (ejemplo: TKT-0001).");
        }
        this.codigoTicket = codigoTicket.trim();
        setPatente(patente);
        setHorasEstadia(horasEstadia);
        setCliente(cliente);
        this.estado = EstadoVehiculo.INGRESADO;
        this.descuentoAplicado = false;
    }

    public Vehiculo(String codigoTicket, String patente, int horasEstadia, EstadoVehiculo estado,
                    boolean descuentoAplicado, Cliente cliente) throws ValidacionException {
        this(codigoTicket, patente, horasEstadia, cliente);
        if (estado == null) {
            throw new ValidacionException("El estado del vehículo es obligatorio.");
        }
        this.estado = estado;
        this.descuentoAplicado = descuentoAplicado;
    }

    public String getCodigoTicket() {
        return codigoTicket;
    }

    public String getPatente() {
        return patente;
    }

    public void setPatente(String patente) throws ValidacionException {
        if (patente == null || patente.trim().isEmpty()) {
            throw new ValidacionException("La patente del vehículo no puede estar vacía.");
        }
        if (!patente.trim().toUpperCase().matches("^[A-Z0-9-]{5,8}$")) {
            throw new ValidacionException("La patente debe tener entre 5 y 8 caracteres alfanuméricos.");
        }
        this.patente = patente.trim().toUpperCase();
    }

    public int getHorasEstadia() {
        return horasEstadia;
    }

    public void setHorasEstadia(int horasEstadia) throws ValidacionException {
        if (horasEstadia < 1 || horasEstadia > 24) {
            throw new ValidacionException("Las horas de estadía deben estar entre 1 y 24 horas.");
        }
        this.horasEstadia = horasEstadia;
    }

    public EstadoVehiculo getEstado() {
        return estado;
    }

    public boolean isDescuentoAplicado() {
        return descuentoAplicado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) throws ValidacionException {
        if (cliente == null) {
            throw new ValidacionException("Debe asociar un cliente responsable al vehículo.");
        }
        this.cliente = cliente;
    }

    public boolean isActivo() {
        return estado == EstadoVehiculo.INGRESADO || estado == EstadoVehiculo.ESTACIONADO;
    }

    public void avanzarEstado() throws ReglaNegocioException {
        if (estado == EstadoVehiculo.INGRESADO) {
            estado = EstadoVehiculo.ESTACIONADO;
        } else if (estado == EstadoVehiculo.ESTACIONADO) {
            estado = EstadoVehiculo.RETIRADO;
        } else {
            throw new ReglaNegocioException("El vehículo ya se encuentra en estado RETIRADO y no puede avanzar más.");
        }
    }

    @Override
    public void aplicarDescuentoConvenio() throws ReglaNegocioException {
        if (estado == EstadoVehiculo.RETIRADO) {
            throw new ReglaNegocioException("No se puede aplicar convenio a un vehículo ya retirado.");
        }
        if (descuentoAplicado) {
            throw new ReglaNegocioException("El descuento de convenio (10%) ya fue aplicado a este ticket.");
        }
        this.descuentoAplicado = true;
    }

    @Override
    public void extenderEstadia(int horasExtra) throws ReglaNegocioException {
        if (estado == EstadoVehiculo.RETIRADO) {
            throw new ReglaNegocioException("No se puede extender la estadía de un vehículo retirado.");
        }
        if (horasExtra < 1) {
            throw new ReglaNegocioException("Las horas extra deben ser al menos 1 hora.");
        }
        if (this.horasEstadia + horasExtra > 24) {
            throw new ReglaNegocioException("Límite excedido: el máximo permitido de estadía total es de 24 horas (actual: "
                    + this.horasEstadia + " hrs).");
        }
        this.horasEstadia += horasExtra;
    }

    public void extenderEstadia(int horasExtra, boolean aplicarConvenio) throws ReglaNegocioException {
        extenderEstadia(horasExtra);
        if (aplicarConvenio && !this.descuentoAplicado) {
            aplicarDescuentoConvenio();
        }
    }

    protected double aplicarRebajaConvenio(double montoBase) {
        return descuentoAplicado ? montoBase * 0.90 : montoBase;
    }

    public abstract double calcularTotalPagar();

    public abstract String getTipoVehiculo();

    public abstract String obtenerDetalleEspecifico();
}