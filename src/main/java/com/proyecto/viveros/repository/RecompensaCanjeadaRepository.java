package com.proyecto.viveros.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.proyecto.viveros.model.RecompensaCanjeadaModel;

@Repository
public interface RecompensaCanjeadaRepository extends JpaRepository<RecompensaCanjeadaModel, Long> {
    List<RecompensaCanjeadaModel> findByUsuarioId(Long usuarioId);
}
