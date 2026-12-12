package com.duoc.parkexpress.model;

import com.parkexpress.exception.ValidacionException;

public class Automovil extends Vehiculo {
    private TipoCarroceria tipoCarroceria;
    private int numeroPuertas;

    public Automovil(String codigoTicket, String patente, int horasEstadia, Cliente cliente,
                     TipoCarroceria tipoCarroceria, int numeroPuertas) throws ValidacionException {
        super(codigoTicket, patente, horasEstadia, cliente);
        setTipoCarroceria(tipoCarroceria);
        setNumeroPuertas(numeroPuertas);
    }

    public Automovil(String codigoTicket, String patente, int horasEstadia, EstadoVehiculo estado,
                     boolean descuentoAplicado, Cliente cliente,
                     TipoCarroceria tipoCarroceria, int numeroPuertas) throws ValidacionException {
        super(codigoTicket, patente, horasEstadia, estado, descuentoAplicado, cliente);
        setTipoCarroceria(tipoCarroceria);
        setNumeroPuertas(numeroPuertas);
    }

    public TipoCarroceria getTipoCarroceria() {
        return tipoCarroceria;
    }

    public void setTipoCarroceria(TipoCarroceria tipoCarroceria) throws ValidacionException {
        if (tipoCarroceria == null) {
            throw new ValidacionException("Debe seleccionar un tipo de carrocería (SEDAN, SUV o CAMIONETA).");
        }
        this.tipoCarroceria = tipoCarroceria;
    }

    public int getNumeroPuertas() {
        return numeroPuertas;
    }

    public void setNumeroPuertas(int numeroPuertas) throws ValidacionException {
        if (numeroPuertas < 2 || numeroPuertas > 5) {
            throw new ValidacionException("El número de puertas del automóvil debe estar entre 2 y 5.");
        }
        this.numeroPuertas = numeroPuertas;
    }

    @Override
    public double calcularTotalPagar() {
        double recargo = switch (tipoCarroceria) {
            case SEDAN -> 0.0;
            case SUV -> 500.0;
            case CAMIONETA -> 1000.0;
        };
        double subtotal = (getHorasEstadia() * 1500.0) + recargo;
        return aplicarRebajaConvenio(subtotal);
    }

    @Override
    public String getTipoVehiculo() {
        return "AUTOMOVIL";
    }

    @Override
    public String obtenerDetalleEspecifico() {
        return tipoCarroceria.name() + " (" + numeroPuertas + " puertas)";
    }
}
