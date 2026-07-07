package com.techlab.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.techlab.model.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByUsuarioId(Long usuarioId);
}