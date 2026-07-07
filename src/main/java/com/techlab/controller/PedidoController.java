package com.techlab.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.techlab.dto.PedidoRequest;
import com.techlab.model.EstadoPedido;
import com.techlab.model.Pedido;
import com.techlab.service.PedidoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public List<Pedido> listarPedidos() {
        return pedidoService.listarPedidos();
    }

    @GetMapping("/{id}")
    public Pedido buscarPedidoPorId(@PathVariable Long id) {
        return pedidoService.buscarPedidoPorId(id);
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<Pedido> listarPedidosPorUsuario(@PathVariable Long usuarioId) {
        return pedidoService.listarPedidosPorUsuario(usuarioId);
    }

    @PostMapping
    public ResponseEntity<Pedido> crearPedido(@Valid @RequestBody PedidoRequest request) {
        Pedido pedidoCreado = pedidoService.crearPedido(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoCreado);
    }

    @PatchMapping("/{id}/confirmar")
    public Pedido confirmarPedido(@PathVariable Long id) {
        return pedidoService.confirmarPedido(id);
    }

    @PatchMapping("/{id}/cancelar")
    public Pedido cancelarPedido(@PathVariable Long id) {
        return pedidoService.cancelarPedido(id);
    }

    @PatchMapping("/{id}/enviar")
    public Pedido enviarPedido(@PathVariable Long id) {
        return pedidoService.enviarPedido(id);
    }

    @PatchMapping("/{id}/entregar")
    public Pedido entregarPedido(@PathVariable Long id) {
        return pedidoService.entregarPedido(id);
    }

    @PatchMapping("/{id}/estado")
    public Pedido actualizarEstado(@PathVariable Long id, @RequestParam EstadoPedido estado) {
        return pedidoService.actualizarEstado(id, estado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarPedido(@PathVariable Long id) {
        pedidoService.eliminarPedido(id);
        return ResponseEntity.noContent().build();
    }
}