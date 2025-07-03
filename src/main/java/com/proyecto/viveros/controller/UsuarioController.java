package com.proyecto.viveros.controller;

import java.util.List;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.proyecto.viveros.model.UsuarioModel;
import com.proyecto.viveros.repository.UsuarioRepository;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;

    public UsuarioController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody UsuarioModel nuevoUsuario) {
        if (usuarioRepository.existsByCorreo(nuevoUsuario.getCorreo())) {
            return ResponseEntity.badRequest().body("Correo ya registrado");
        }
        if (usuarioRepository.existsByNombre(nuevoUsuario.getNombre())) {
            return ResponseEntity.badRequest().body("Nombre ya registrado");
        }
        if (nuevoUsuario.getTelefono() != null && usuarioRepository.existsByTelefono(nuevoUsuario.getTelefono())) {
            return ResponseEntity.badRequest().body("Teléfono ya registrado");
        }

        UsuarioModel guardado = usuarioRepository.save(nuevoUsuario);
        return ResponseEntity.ok(guardado);
    }

    @GetMapping
    public ResponseEntity<List<UsuarioModel>> listar() {
        return ResponseEntity.ok(usuarioRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioModel> buscarPorId(@PathVariable Long id) {
        Optional<UsuarioModel> usuario = usuarioRepository.findById(id);
        return usuario.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioModel> actualizar(@PathVariable Long id, @RequestBody UsuarioModel actualizado) {
        return usuarioRepository.findById(id)
            .map(usuario -> {
                usuario.setNombre(actualizado.getNombre());
                usuario.setCorreo(actualizado.getCorreo());
                usuario.setTelefono(actualizado.getTelefono());
                usuario.setRol(actualizado.getRol());
                usuario.setPuntos(actualizado.getPuntos());
                usuario.setActivo(actualizado.isActivo());
                usuario.setVerificado(actualizado.isVerificado());
                return ResponseEntity.ok(usuarioRepository.save(usuario));
            })
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (usuarioRepository.existsById(id)) {
            usuarioRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/buscar/correo")
    public ResponseEntity<UsuarioModel> buscarPorCorreo(@RequestParam String correo) {
        Optional<UsuarioModel> usuario = usuarioRepository.findByCorreo(correo);
        return usuario.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/buscar/telefono")
    public ResponseEntity<UsuarioModel> buscarPorTelefono(@RequestParam String telefono) {
        Optional<UsuarioModel> usuario = usuarioRepository.findByTelefono(telefono);
        return usuario.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}