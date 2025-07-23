package com.proyecto.viveros.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.proyecto.viveros.model.RecompensaModel;
import com.proyecto.viveros.repository.RecompensaRepository;
import java.util.List;

@RestController
@RequestMapping("/api/recompensas")
@CrossOrigin(origins = "http://localhost:8100") // restringido para desarrollo
public class RecompensaController {

    private final RecompensaRepository recompensaRepository;

    public RecompensaController(RecompensaRepository recompensaRepository) {
        this.recompensaRepository = recompensaRepository;
    }

    @PostMapping
    public ResponseEntity<RecompensaModel> crear(@RequestBody RecompensaModel recompensa) {
        RecompensaModel guardada = recompensaRepository.save(recompensa);
        return ResponseEntity.ok(guardada);
    }

    @GetMapping
    public ResponseEntity<List<RecompensaModel>> listar() {
        List<RecompensaModel> lista = recompensaRepository.findAll();
        if (lista.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecompensaModel> buscarPorId(@PathVariable Long id) {
        return recompensaRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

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
                    RecompensaModel guardada = recompensaRepository.save(recompensa);
                    return ResponseEntity.ok(guardada);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (recompensaRepository.existsById(id)) {
            recompensaRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/activas")
    public ResponseEntity<List<RecompensaModel>> listarActivas() {
        List<RecompensaModel> activas = recompensaRepository.findByActivoTrue();
        if (activas.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(activas);
    }
}
