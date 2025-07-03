package com.proyecto.viveros.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.proyecto.viveros.model.RecompensaModel;
import com.proyecto.viveros.repository.RecompensaRepository;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/recompensas")
@CrossOrigin(origins = "*")
public class RecompensaController {

    private final RecompensaRepository recompensaRepository;

    public RecompensaController(RecompensaRepository recompensaRepository) {
        this.recompensaRepository = recompensaRepository;
    }

    // Crear nueva recompensa
    @PostMapping
    public ResponseEntity<RecompensaModel> crear(@RequestBody RecompensaModel recompensa) {
        return ResponseEntity.ok(recompensaRepository.save(recompensa));
    }

    // Obtener todas las recompensas
    @GetMapping
    public ResponseEntity<List<RecompensaModel>> listar() {
        return ResponseEntity.ok(recompensaRepository.findAll());
    }

    // Obtener recompensa por ID
    @GetMapping("/{id}")
    public ResponseEntity<RecompensaModel> buscarPorId(@PathVariable Long id) {
        Optional<RecompensaModel> recompensa = recompensaRepository.findById(id);
        return recompensa.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // Actualizar recompensa
    @PutMapping("/{id}")
    public ResponseEntity<RecompensaModel> actualizar(@PathVariable Long id, @RequestBody RecompensaModel actualizada) {
        return recompensaRepository.findById(id)
            .map(recompensa -> {
                recompensa.setNombre(actualizada.getNombre());
                recompensa.setDescripcion(actualizada.getDescripcion());
                recompensa.setTipo(actualizada.getTipo());
                recompensa.setPuntosRequeridos(actualizada.getPuntosRequeridos());
                recompensa.setDescuento(actualizada.getDescuento());
                recompensa.setActivo(actualizada.isActivo());
                recompensa.setImagenUrl(actualizada.getImagenUrl());
                return ResponseEntity.ok(recompensaRepository.save(recompensa));
            })
            .orElse(ResponseEntity.notFound().build());
    }

    // Eliminar recompensa
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (recompensaRepository.existsById(id)) {
            recompensaRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // Listar solo recompensas activas
    @GetMapping("/activas")
    public ResponseEntity<List<RecompensaModel>> listarActivas() {
        return ResponseEntity.ok(recompensaRepository.findByActivoTrue());
    }
}