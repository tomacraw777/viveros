package com.proyecto.viveros.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.proyecto.viveros.model.PedidoModel;
import com.proyecto.viveros.model.UsuarioModel;
import com.proyecto.viveros.repository.PedidoRepository;
import com.proyecto.viveros.repository.RecompensaCanjeadaRepository;
import com.proyecto.viveros.repository.UsuarioRepository;
import com.proyecto.viveros.service.CloudinaryService;
import com.proyecto.viveros.service.FcmService;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    @Autowired
    private CloudinaryService cloudinaryService;

    @Autowired
    private FcmService fcmService;

    private final PedidoRepository pedidoRepository;
    private final RecompensaCanjeadaRepository recompensaCanjeadaRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoController(
            PedidoRepository pedidoRepository,
            RecompensaCanjeadaRepository recompensaCanjeadaRepository,
            UsuarioRepository usuarioRepository) {
        this.pedidoRepository = pedidoRepository;
        this.recompensaCanjeadaRepository = recompensaCanjeadaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Helper para validar rol
    private boolean esEmpleado(UsuarioModel usuario) {
        return usuario != null && "EMPLEADO".equalsIgnoreCase(usuario.getRol());
    }

    private boolean esCliente(UsuarioModel usuario) {
        return usuario != null && "CLIENTE".equalsIgnoreCase(usuario.getRol());
    }

    private boolean esAdmin(UsuarioModel usuario) {
        return usuario != null && "ADMIN".equalsIgnoreCase(usuario.getRol());
    }

    @PatchMapping("/{id}/asignar-empleado")
    public ResponseEntity<?> asignarEmpleado(@PathVariable Long id, @RequestParam Long empleadoId) {
        Optional<UsuarioModel> empleadoOpt = usuarioRepository.findById(empleadoId);
        if (empleadoOpt.isEmpty() || !esEmpleado(empleadoOpt.get())) {
            return ResponseEntity.status(403).body("Solo empleados pueden tomar pedidos.");
        }

        Optional<PedidoModel> pedidoOpt = pedidoRepository.findById(id);
        if (pedidoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        PedidoModel pedido = pedidoOpt.get();
        if (pedido.getEmpleadoAsignadoId() != null) {
            return ResponseEntity.badRequest().body("El pedido ya está asignado a otro empleado.");
        }

        pedido.setEmpleadoAsignadoId(empleadoId);
        pedidoRepository.save(pedido);
        return ResponseEntity.ok(pedido);
    }

    @GetMapping("/empleado/{empleadoId}/pendientes")
    public ResponseEntity<List<PedidoModel>> listarPedidosAsignados(@PathVariable Long empleadoId) {
        return ResponseEntity.ok(
                pedidoRepository.findByEmpleadoAsignadoIdAndEstado(empleadoId, "PENDIENTE"));
    }

    @GetMapping("/disponibles")
    public ResponseEntity<List<PedidoModel>> listarPedidosDisponibles() {
        return ResponseEntity.ok(
                pedidoRepository.findByEmpleadoAsignadoIdIsNullAndEstado("PENDIENTE"));
    }

    @PatchMapping("/{id}/confirmar-asistencia")
    public ResponseEntity<?> confirmarAsistencia(
            @PathVariable Long id,
            @RequestParam Long empleadoId,
            @RequestBody(required = false) ConfirmacionAsistenciaRequest body) {
        Optional<UsuarioModel> empleadoOpt = usuarioRepository.findById(empleadoId);
        if (empleadoOpt.isEmpty() || !esEmpleado(empleadoOpt.get())) {
            return ResponseEntity.status(403).body("Solo los empleados pueden confirmar entregas");
        }

        Optional<PedidoModel> pedidoOpt = pedidoRepository.findById(id);
        if (pedidoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        PedidoModel pedido = pedidoOpt.get();

        if (!"PENDIENTE".equalsIgnoreCase(pedido.getEstado())) {
            return ResponseEntity.badRequest().body("El pedido no está en estado PENDIENTE.");
        }

        pedido.setConfirmacionAsistencia(true);
        pedido.setEmpleadoConfirmoId(empleadoId);
        pedido.setFechaConfirmacionAsistencia(LocalDateTime.now());
        pedido.setEstado("ENTREGADO");

        // Subir evidencia si existe
        if (body != null && body.getEvidenciaUrl() != null && !body.getEvidenciaUrl().isEmpty()) {
            try {
                String url = cloudinaryService.subirImagenBase64(body.getEvidenciaUrl());
                pedido.setEvidenciaUrl(url);
            } catch (IOException e) {
                return ResponseEntity.status(500).body("Error al subir imagen a Cloudinary");
            }
        } else {
            pedido.setEvidenciaUrl("sin-evidencia-temporal.jpg");
        }

        // Guardar el motivo de entrega si se envió
        if (body != null && body.getMotivo() != null && !body.getMotivo().isEmpty()) {
            pedido.setMotivoEntrega(body.getMotivo());
        }

        pedidoRepository.save(pedido);

        // Sumar puntos al cliente
        usuarioRepository.findById(pedido.getUsuarioId()).ifPresent(usuario -> {
            int puntosActuales = usuario.getPuntos() != null ? usuario.getPuntos() : 0;
            int cantidad = pedido.getCantidad() != null ? pedido.getCantidad() : 1;
            usuario.setPuntos(puntosActuales + (2 * cantidad));
            usuarioRepository.save(usuario);

            // 🔔 Notificar al cliente
            if (usuario.getFcmToken() != null) {
                fcmService.sendNotificationToToken(
                        usuario.getFcmToken(),
                        "Tu pedido ha sido entregado",
                        "Gracias por tu compra. ¡Disfrútalo!");
            }
        });

        return ResponseEntity.ok(pedido);
    }

    public static class ConfirmacionAsistenciaRequest {
        private String evidenciaUrl;
        private String motivo; // ← Agregado

        public String getEvidenciaUrl() {
            return evidenciaUrl;
        }

        public void setEvidenciaUrl(String evidenciaUrl) {
            this.evidenciaUrl = evidenciaUrl;
        }

        public String getMotivo() {
            return motivo;
        }

        public void setMotivo(String motivo) {
            this.motivo = motivo;
        }
    }

    @GetMapping("/{id}/evidencia-url")
    public ResponseEntity<String> obtenerEvidenciaPrivada(@PathVariable Long id) {
        PedidoModel pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));

        String publicId = pedido.getEvidenciaUrl();

        if (publicId == null || publicId.isEmpty() || publicId.equals("sin-evidencia-temporal.jpg")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Este pedido no tiene evidencia privada");
        }

        // Genera URL privada firmada por 1 hora
        String urlPrivada = cloudinaryService.generarUrlPrivada(publicId);

        return ResponseEntity.ok(urlPrivada);
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<PedidoModel>> listarPorUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(pedidoRepository.findByUsuarioId(usuarioId));
    }

    @GetMapping("/nuevos")
    public ResponseEntity<List<PedidoModel>> listarNuevosPedidos() {
        return ResponseEntity.ok(pedidoRepository.findByVistoPorAdminFalse());
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody PedidoModel pedido) {
        Optional<UsuarioModel> usuarioOpt = usuarioRepository.findById(pedido.getUsuarioId());

        if (usuarioOpt.isEmpty() || !esCliente(usuarioOpt.get())) {
            return ResponseEntity.status(403).body("Solo clientes pueden crear pedidos.");
        }

        PedidoModel pedidoGuardado = pedidoRepository.save(pedido);

        if (pedido.getRecompensaCanjeadaId() != null) {
            recompensaCanjeadaRepository.findById(pedido.getRecompensaCanjeadaId())
                    .ifPresent(r -> {
                        r.setPedidoId(pedidoGuardado.getId());
                        recompensaCanjeadaRepository.save(r);
                    });
        }

        // 🔔 Notificar a empleados y admins
        List<UsuarioModel> empleadosYAdmins = usuarioRepository.findAll().stream()
                .filter(u -> "EMPLEADO".equalsIgnoreCase(u.getRol()) || "ADMIN".equalsIgnoreCase(u.getRol()))
                .toList();

        for (UsuarioModel user : empleadosYAdmins) {
            if (user.getFcmToken() != null) {
                fcmService.sendNotificationToToken(
                        user.getFcmToken(),
                        "Nuevo pedido recibido",
                        "Un cliente ha realizado un nuevo pedido");
            }
        }

        return ResponseEntity.ok(pedidoGuardado);
    }

    @GetMapping
    public ResponseEntity<?> listar(@RequestParam(required = false) Long usuarioId) {
        if (usuarioId != null) {
            Optional<UsuarioModel> usuarioOpt = usuarioRepository.findById(usuarioId);
            if (usuarioOpt.isEmpty() || !esAdmin(usuarioOpt.get())) {
                return ResponseEntity.status(403).body("No autorizado");
            }
        }
        return ResponseEntity.ok(pedidoRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoModel> buscarPorId(@PathVariable Long id) {
        return pedidoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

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
                    pedido.setCuponAplicado(actualizado.getCuponAplicado());
                    pedido.setEvidenciaUrl(actualizado.getEvidenciaUrl());
                    return ResponseEntity.ok(pedidoRepository.save(pedido));
                }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (pedidoRepository.existsById(id)) {
            pedidoRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
