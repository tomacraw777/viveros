package com.proyecto.viveros.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

import com.proyecto.viveros.model.UsuarioModel;

public interface UsuarioRepository extends JpaRepository<UsuarioModel, Long> {

    Optional<UsuarioModel> findByCorreo(String correo);
    Optional<UsuarioModel> findByTelefono(String telefono);
    Optional<UsuarioModel> findByNombreAndContrasena(String nombre, String contrasena);
    Optional<UsuarioModel> findByTelefonoAndContrasena(String telefono, String contrasena);  // <-- Agregado
    Optional<UsuarioModel> findByCorreoAndContrasena(String correo, String contrasena);
    List<UsuarioModel> findByRolIn(List<String> roles);
    boolean existsByCorreo(String correo);
    boolean existsByNombre(String nombre);
    boolean existsByTelefono(String telefono);
    
    boolean existsByCorreoAndIdNot(String correo, Long id);
    boolean existsByNombreAndIdNot(String nombre, Long id);
    boolean existsByTelefonoAndIdNot(String telefono, Long id);
}

