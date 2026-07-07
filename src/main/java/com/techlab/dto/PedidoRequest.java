package com.techlab.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class PedidoRequest {

    @NotNull(message = "El ID del usuario es obligatorio.")
    private Long usuarioId;

    @Valid
    @NotEmpty(message = "El pedido debe tener al menos un producto.")
    private List<LineaPedidoRequest> lineas;

    public PedidoRequest() {
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public List<LineaPedidoRequest> getLineas() {
        return lineas;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public void setLineas(List<LineaPedidoRequest> lineas) {
        this.lineas = lineas;
    }
}