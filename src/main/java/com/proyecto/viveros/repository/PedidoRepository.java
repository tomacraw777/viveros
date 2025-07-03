package com.proyecto.viveros.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.viveros.model.PedidoModel;

public interface PedidoRepository extends JpaRepository<PedidoModel, Long> {

    // Buscar todos los pedidos de un usuario específico
    List<PedidoModel> findByUsuarioId(Long usuarioId);
}
