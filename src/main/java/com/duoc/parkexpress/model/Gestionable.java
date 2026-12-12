package com.duoc.parkexpress.model;

import com.parkexpress.exception.ReglaNegocioException;

public interface Gestionable {
    void aplicarDescuentoConvenio() throws ReglaNegocioException;
    void extenderEstadia(int horasExtra) throws ReglaNegocioException;
}