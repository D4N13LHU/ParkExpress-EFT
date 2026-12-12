package com.duoc.parkexpress.model;

import com.parkexpress.exception.ValidacionException;

public class Motocicleta extends Vehiculo {
    private int cilindrada;
    private TipoMoto tipoMoto;

    public Motocicleta(String codigoTicket, String patente, int horasEstadia, Cliente cliente,
                       int cilindrada, TipoMoto tipoMoto) throws ValidacionException {
        super(codigoTicket, patente, horasEstadia, cliente);
        setCilindrada(cilindrada);
        setTipoMoto(tipoMoto);
    }

    public Motocicleta(String codigoTicket, String patente, int horasEstadia, EstadoVehiculo estado,
                       boolean descuentoAplicado, Cliente cliente,
                       int cilindrada, TipoMoto tipoMoto) throws ValidacionException {
        super(codigoTicket, patente, horasEstadia, estado, descuentoAplicado, cliente);
        setCilindrada(cilindrada);
        setTipoMoto(tipoMoto);
    }

    public int getCilindrada() {
        return cilindrada;
    }

    public void setCilindrada(int cilindrada) throws ValidacionException {
        if (cilindrada < 50 || cilindrada > 2500) {
            throw new ValidacionException("La cilindrada de la motocicleta debe estar entre 50 cc y 2500 cc.");
        }
        this.cilindrada = cilindrada;
    }

    public TipoMoto getTipoMoto() {
        return tipoMoto;
    }

    public void setTipoMoto(TipoMoto tipoMoto) throws ValidacionException {
        if (tipoMoto == null) {
            throw new ValidacionException("Debe seleccionar un tipo de motocicleta.");
        }
        this.tipoMoto = tipoMoto;
    }

    @Override
    public double calcularTotalPagar() {
        double recargo = (cilindrada > 400) ? 400.0 : 0.0;
        double subtotal = (getHorasEstadia() * 800.0) + recargo;
        return aplicarRebajaConvenio(subtotal);
    }

    @Override
    public String getTipoVehiculo() {
        return "MOTOCICLETA";
    }

    @Override
    public String obtenerDetalleEspecifico() {
        return tipoMoto.name() + " (" + cilindrada + " cc)";
    }
}