package com.proyecto.viveros.controller;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.proyecto.viveros.model.RecompensaCanjeadaModel;
import com.proyecto.viveros.repository.RecompensaCanjeadaRepository;

@RestController
@RequestMapping("/api/recompensas/canjeadas")
@CrossOrigin(origins = "http://localhost:8100") // Mejor restringir orígenes
public class RecompensaCanjeadaController {

    private final RecompensaCanjeadaRepository repository;

    public RecompensaCanjeadaController(RecompensaCanjeadaRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<RecompensaCanjeadaModel>> getPorUsuario(@PathVariable Long usuarioId) {
        List<RecompensaCanjeadaModel> canjeadas = repository.findByUsuarioId(usuarioId);
        if (canjeadas.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(canjeadas);
    }

    @PostMapping
    public ResponseEntity<RecompensaCanjeadaModel> registrar(@RequestBody RecompensaCanjeadaModel model) {
        model.setFechaCanje(LocalDateTime.now());
        RecompensaCanjeadaModel guardada = repository.save(model);
        return ResponseEntity.ok(guardada);
    }
}
