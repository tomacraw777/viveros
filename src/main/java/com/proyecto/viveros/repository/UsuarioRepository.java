package com.proyecto.viveros.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.viveros.model.UsuarioModel;

public interface UsuarioRepository extends JpaRepository<UsuarioModel, Long> {
   
    Optional<UsuarioModel> findByCorreo(String correo);
    Optional<UsuarioModel> findByTelefono(String telefono);
    boolean existsByCorreo(String correo);
    boolean existsByNombre(String nombre);
    boolean existsByTelefono(String telefono);

}