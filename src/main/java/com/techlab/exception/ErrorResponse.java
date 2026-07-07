package com.techlab.exception;

import java.time.LocalDateTime;
import java.util.List;

public class ErrorResponse {

    private final LocalDateTime fecha;
    private final int estado;
    private final String error;
    private final String mensaje;
    private final String ruta;
    private final List<String> errores;

    public ErrorResponse(int estado, String error, String mensaje, String ruta) {
        this.fecha = LocalDateTime.now();
        this.estado = estado;
        this.error = error;
        this.mensaje = mensaje;
        this.ruta = ruta;
        this.errores = null;
    }

    public ErrorResponse(int estado, String error, String mensaje, String ruta, List<String> errores) {
        this.fecha = LocalDateTime.now();
        this.estado = estado;
        this.error = error;
        this.mensaje = mensaje;
        this.ruta = ruta;
        this.errores = errores;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public int getEstado() {
        return estado;
    }

    public String getError() {
        return error;
    }

    public String getMensaje() {
        return mensaje;
    }

    public String getRuta() {
        return ruta;
    }

    public List<String> getErrores() {
        return errores;
    }
}