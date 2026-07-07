package com.techlab.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoPedido estado;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<LineaPedido> lineas = new ArrayList<>();

    public Pedido() {
        // Constructor requerido por JPA
    }

    public Pedido(Usuario usuario) {
        setUsuario(usuario);
        this.fecha = LocalDateTime.now();
        this.estado = EstadoPedido.PENDIENTE;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public List<LineaPedido> getLineas() {
        return new ArrayList<>(lineas);
    }

    public Double getTotal() {
        return calcularTotal();
    }

    private void setUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario es obligatorio.");
        }

        this.usuario = usuario;
    }

    private void setEstado(EstadoPedido estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado del pedido es obligatorio.");
        }

        this.estado = estado;
    }

    public boolean estaVacio() {
        return lineas.isEmpty();
    }

    public boolean estaPendiente() {
        return estado == EstadoPedido.PENDIENTE;
    }

    public boolean estaConfirmado() {
        return estado == EstadoPedido.CONFIRMADO;
    }

    public boolean estaCancelado() {
        return estado == EstadoPedido.CANCELADO;
    }

    public void agregarLinea(Producto producto, Integer cantidad) {
        if (!estaPendiente()) {
            throw new IllegalStateException("Solo se pueden agregar productos a un pedido pendiente.");
        }

        if (producto == null) {
            throw new IllegalArgumentException("El producto es obligatorio.");
        }

        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }

        LineaPedido lineaExistente = buscarLineaPorProductoId(producto.getId());

        if (lineaExistente == null) {
            lineas.add(new LineaPedido(this, producto, cantidad));
        } else {
            lineaExistente.aumentarCantidad(cantidad);
        }
    }

    public Integer obtenerCantidadSolicitadaPorProductoId(Long productoId) {
        Integer cantidad = 0;

        LineaPedido linea = buscarLineaPorProductoId(productoId);

        if (linea != null) {
            cantidad = linea.getCantidad();
        }

        return cantidad;
    }

    public Double calcularTotal() {
        Double total = 0.0;

        for (LineaPedido linea : lineas) {
            total += linea.calcularSubtotal();
        }

        return total;
    }

    public void confirmar() {
        if (estaVacio()) {
            throw new IllegalStateException("No se puede confirmar un pedido sin productos.");
        }

        if (!estaPendiente()) {
            throw new IllegalStateException("Solo se puede confirmar un pedido pendiente.");
        }

        setEstado(EstadoPedido.CONFIRMADO);
    }

    public void cancelar() {
        if (estado == EstadoPedido.ENTREGADO) {
            throw new IllegalStateException("No se puede cancelar un pedido entregado.");
        }

        setEstado(EstadoPedido.CANCELADO);
    }

    public void enviar() {
        if (!estaConfirmado()) {
            throw new IllegalStateException("Solo se puede enviar un pedido confirmado.");
        }

        setEstado(EstadoPedido.ENVIADO);
    }

    public void entregar() {
        if (estado != EstadoPedido.ENVIADO) {
            throw new IllegalStateException("Solo se puede entregar un pedido enviado.");
        }

        setEstado(EstadoPedido.ENTREGADO);
    }

    private LineaPedido buscarLineaPorProductoId(Long productoId) {
        LineaPedido lineaEncontrada = null;
        int i = 0;

        while (i < lineas.size() && lineaEncontrada == null) {
            LineaPedido lineaActual = lineas.get(i);

            if (lineaActual.getProducto().getId().equals(productoId)) {
                lineaEncontrada = lineaActual;
            }

            i++;
        }

        return lineaEncontrada;
    }
}