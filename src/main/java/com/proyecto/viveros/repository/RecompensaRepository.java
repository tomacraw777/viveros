package com.proyecto.viveros.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.viveros.model.RecompensaModel;

public interface RecompensaRepository extends JpaRepository<RecompensaModel, Long> {

    // Buscar todas las recompensas activas
    List<RecompensaModel> findByActivoTrue();

    // Buscar por tipo (CUPON, REGALO, PRODUCTO)
    List<RecompensaModel> findByTipo(String tipo);
}
