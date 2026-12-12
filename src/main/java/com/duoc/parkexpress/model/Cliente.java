package com.duoc.parkexpress.model;

import com.parkexpress.exception.ValidacionException;

public class Cliente {
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;

    public Cliente(String rut, String nombreCompleto, String telefono, String correo) throws ValidacionException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) throws ValidacionException {
        if (rut == null || rut.trim().isEmpty()) {
            throw new ValidacionException("El RUT/DNI del cliente no puede estar vacío.");
        }
        if (!rut.trim().matches("^[0-9]{1,2}\\.[0-9]{3}\\.[0-9]{3}-[0-9kK]$|^[0-9]{7,9}-[0-9kK]$")) {
            throw new ValidacionException("Formato de RUT inválido. Ejemplos válidos: 18.456.789-2 o 18456789-2.");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) throws ValidacionException {
        if (nombreCompleto == null || nombreCompleto.trim().length() < 3) {
            throw new ValidacionException("El nombre completo debe tener al menos 3 caracteres.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws ValidacionException {
        if (telefono == null || !telefono.trim().matches("^\\+?[0-9]{8,15}$")) {
            throw new ValidacionException("El teléfono debe contener entre 8 y 15 dígitos (puede iniciar con +).");
        }
        this.telefono = telefono.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) throws ValidacionException {
        if (correo == null || !correo.trim().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new ValidacionException("Ingrese un correo electrónico válido (ejemplo: usuario@dominio.cl).");
        }
        this.correo = correo.trim().toLowerCase();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}