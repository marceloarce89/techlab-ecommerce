package com.techlab.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techlab.dto.LineaPedidoRequest;
import com.techlab.dto.PedidoRequest;
import com.techlab.exception.PedidoNoEncontradoException;
import com.techlab.exception.StockInsuficienteException;
import com.techlab.model.EstadoPedido;
import com.techlab.model.LineaPedido;
import com.techlab.model.Pedido;
import com.techlab.model.Producto;
import com.techlab.model.Usuario;
import com.techlab.repository.PedidoRepository;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final UsuarioService usuarioService;
    private final ProductoService productoService;

    public PedidoService(
            PedidoRepository pedidoRepository,
            UsuarioService usuarioService,
            ProductoService productoService
    ) {
        this.pedidoRepository = pedidoRepository;
        this.usuarioService = usuarioService;
        this.productoService = productoService;
    }

    public List<Pedido> listarPedidos() {
        return pedidoRepository.findAll();
    }

    public Pedido buscarPedidoPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new PedidoNoEncontradoException("No se encontró el pedido con ID " + id + "."));
    }

    public List<Pedido> listarPedidosPorUsuario(Long usuarioId) {
        usuarioService.buscarUsuarioPorId(usuarioId);
        return pedidoRepository.findByUsuarioId(usuarioId);
    }

    @Transactional
    public Pedido crearPedido(PedidoRequest request) {
        Usuario usuario = usuarioService.buscarUsuarioPorId(request.getUsuarioId());

        Pedido pedido = new Pedido(usuario);

        for (LineaPedidoRequest lineaRequest : request.getLineas()) {
            Producto producto = productoService.buscarProductoPorId(lineaRequest.getProductoId());
            Integer cantidad = lineaRequest.getCantidad();

            Integer cantidadYaSolicitada = pedido.obtenerCantidadSolicitadaPorProductoId(producto.getId());
            Integer cantidadTotalSolicitada = cantidadYaSolicitada + cantidad;

            if (!producto.tieneStock(cantidadTotalSolicitada)) {
                throw new StockInsuficienteException(
                        "No hay stock suficiente para el producto: " + producto.getNombre()
                );
            }

            pedido.agregarLinea(producto, cantidad);
        }

        return pedidoRepository.save(pedido);
    }

    @Transactional
    public Pedido confirmarPedido(Long id) {
        Pedido pedido = buscarPedidoPorId(id);

        if (!pedido.estaPendiente()) {
            throw new IllegalStateException("Solo se puede confirmar un pedido pendiente.");
        }

        validarStockDisponible(pedido);
        descontarStock(pedido);

        pedido.confirmar();

        return pedidoRepository.save(pedido);
    }

    @Transactional
    public Pedido cancelarPedido(Long id) {
        Pedido pedido = buscarPedidoPorId(id);
        pedido.cancelar();
        return pedidoRepository.save(pedido);
    }

    @Transactional
    public Pedido enviarPedido(Long id) {
        Pedido pedido = buscarPedidoPorId(id);
        pedido.enviar();
        return pedidoRepository.save(pedido);
    }

    @Transactional
    public Pedido entregarPedido(Long id) {
        Pedido pedido = buscarPedidoPorId(id);
        pedido.entregar();
        return pedidoRepository.save(pedido);
    }

    public void eliminarPedido(Long id) {
        Pedido pedido = buscarPedidoPorId(id);
        pedidoRepository.delete(pedido);
    }

    private void validarStockDisponible(Pedido pedido) {
        for (LineaPedido linea : pedido.getLineas()) {
            Producto producto = productoService.buscarProductoPorId(linea.getProducto().getId());

            if (!producto.tieneStock(linea.getCantidad())) {
                throw new StockInsuficienteException(
                        "No hay stock suficiente para el producto: " + producto.getNombre()
                );
            }
        }
    }

    private void descontarStock(Pedido pedido) {
        for (LineaPedido linea : pedido.getLineas()) {
            Producto producto = productoService.buscarProductoPorId(linea.getProducto().getId());
            producto.descontarStock(linea.getCantidad());
        }
    }

    public Pedido actualizarEstado(Long id, EstadoPedido estado) {
        if (estado == EstadoPedido.CONFIRMADO) {
            return confirmarPedido(id);
        }

        if (estado == EstadoPedido.CANCELADO) {
            return cancelarPedido(id);
        }

        if (estado == EstadoPedido.ENVIADO) {
            return enviarPedido(id);
        }

        if (estado == EstadoPedido.ENTREGADO) {
            return entregarPedido(id);
        }

        throw new IllegalArgumentException("Estado no válido para actualización.");
    }
}