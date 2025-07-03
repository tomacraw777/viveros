package com.proyecto.viveros.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.proyecto.viveros.model.PedidoModel;
import com.proyecto.viveros.repository.PedidoRepository;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/pedidos")
@CrossOrigin(origins = "*")
public class PedidoController {

    private final PedidoRepository pedidoRepository;

    public PedidoController(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    // 🔸 Crear un nuevo pedido
    @PostMapping
    public ResponseEntity<PedidoModel> crear(@RequestBody PedidoModel pedido) {
        return ResponseEntity.ok(pedidoRepository.save(pedido));
    }

    // 🔸 Obtener todos los pedidos
    @GetMapping
    public ResponseEntity<List<PedidoModel>> listar() {
        return ResponseEntity.ok(pedidoRepository.findAll());
    }

    // 🔸 Obtener pedido por ID
    @GetMapping("/{id}")
    public ResponseEntity<PedidoModel> buscarPorId(@PathVariable Long id) {
        Optional<PedidoModel> pedido = pedidoRepository.findById(id);
        return pedido.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // 🔸 Actualizar pedido
    @PutMapping("/{id}")
    public ResponseEntity<PedidoModel> actualizar(@PathVariable Long id, @RequestBody PedidoModel actualizado) {
        return pedidoRepository.findById(id)
            .map(pedido -> {
                pedido.setDireccion(actualizado.getDireccion());
                pedido.setTipoDireccion(actualizado.getTipoDireccion());
                pedido.setCantidad(actualizado.getCantidad());
                pedido.setPrecioTotal(actualizado.getPrecioTotal());
                pedido.setMetodoPago(actualizado.getMetodoPago());
                pedido.setEstado(actualizado.getEstado());
                pedido.setFechaEntrega(actualizado.getFechaEntrega());
                pedido.setHoraEntrega(actualizado.getHoraEntrega());
                pedido.setCupónAplicado(actualizado.getCupónAplicado());
                pedido.setEvidenciaUrl(actualizado.getEvidenciaUrl());
                return ResponseEntity.ok(pedidoRepository.save(pedido));
            })
            .orElse(ResponseEntity.notFound().build());
    }

    // 🔸 Eliminar pedido
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (pedidoRepository.existsById(id)) {
            pedidoRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // 🔸 Listar pedidos por usuario (para cliente)
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<PedidoModel>> listarPorUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(pedidoRepository.findByUsuarioId(usuarioId));
    }
}