package com.proyecto.viveros.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.proyecto.viveros.model.PedidoModel;
import com.proyecto.viveros.model.UsuarioModel;
import com.proyecto.viveros.repository.PedidoRepository;
import com.proyecto.viveros.repository.UsuarioRepository;
import com.proyecto.viveros.security.JwtUtil;

import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    @Autowired
    private JwtUtil jwtUtil;

    private final UsuarioRepository usuarioRepository;
    private final PedidoRepository pedidoRepository;

    public UsuarioController(UsuarioRepository usuarioRepository, PedidoRepository pedidoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @GetMapping("/test-auth")
    public ResponseEntity<String> testAuth(Authentication auth) {
        return ResponseEntity.ok("Autenticado como: " + auth.getPrincipal());
    }

    @PutMapping("/usuarios/{id}/verificar")
    public ResponseEntity<?> verificarCorreo(@PathVariable Long id) {
        Optional<UsuarioModel> usuarioOpt = usuarioRepository.findById(id);
        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuario no encontrado");
        }

        UsuarioModel usuario = usuarioOpt.get();
        usuario.setVerificado(true);
        usuarioRepository.save(usuario);

        return ResponseEntity.ok("Usuario verificado correctamente");
    }
    
    @PutMapping("/fcm-token")
    public ResponseEntity<?> guardarFcmToken(Authentication authentication, @RequestBody Map<String, String> body) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No autenticado");
        }

        String fcmToken = body.get("fcmToken");
        if (fcmToken == null || fcmToken.isEmpty()) {
            return ResponseEntity.badRequest().body("El token FCM es requerido");
        }

        String principal = authentication.getPrincipal().toString();
        Long usuarioId;
        try {
            usuarioId = Long.parseLong(principal);
        } catch (NumberFormatException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Principal inválido");
        }

        Optional<UsuarioModel> usuarioOpt = usuarioRepository.findById(usuarioId);
        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuario no encontrado");
        }

        UsuarioModel usuario = usuarioOpt.get();
        usuario.setFcmToken(fcmToken);
        usuarioRepository.save(usuario);

        return ResponseEntity.ok("Token FCM guardado correctamente");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String nombre = body.get("nombre");
        String contrasena = body.get("contrasena");

        Optional<UsuarioModel> usuarioOpt = usuarioRepository.findByNombreAndContrasena(nombre, contrasena);

        if (usuarioOpt.isEmpty()) {
            usuarioOpt = usuarioRepository.findByTelefonoAndContrasena(nombre, contrasena);
        }

        if (usuarioOpt.isEmpty()) {
            usuarioOpt = usuarioRepository.findByCorreoAndContrasena(nombre, contrasena);
        }

        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuario o contraseña incorrectos");

        }

        UsuarioModel usuario = usuarioOpt.get();

        if (!usuario.isActivo()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Cuenta inactiva");
        }

        if (!usuario.isVerificado()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Cuenta no verificada");
        }

        String token = jwtUtil.generateToken(
                usuario.getNombre(),
                usuario.getRol(),
                usuario.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("usuario", usuario);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/login-invitado")
    public ResponseEntity<?> loginInvitado(@RequestBody Map<String, String> body) {
        String telefono = body.get("telefono");

        Optional<UsuarioModel> usuarioOpt = usuarioRepository.findByTelefono(telefono);
        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuario no encontrado");
        }

        UsuarioModel usuario = usuarioOpt.get();

        if (!usuario.isActivo()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Cuenta inactiva");
        }

        if (!usuario.isVerificado()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Cuenta no verificada");
        }

        String token = jwtUtil.generateToken(
                usuario.getNombre(),
                usuario.getRol(),
                usuario.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("usuario", usuario);

        return ResponseEntity.ok(response);
    }

    private ResponseEntity<String> validarUsuarioActivoYVerificado(UsuarioModel usuario) {
        if (!usuario.isActivo()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Cuenta inactiva");
        }
        if (!usuario.isVerificado()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Cuenta no verificada");
        }
        return null;
    }

    @GetMapping("/perfil")
    public ResponseEntity<?> obtenerPerfilUsuario(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No autenticado");
        }

        Object principalObj = authentication.getPrincipal();
        Long usuarioId = null;

        if (principalObj instanceof String) {
            try {
                usuarioId = Long.parseLong((String) principalObj);
            } catch (NumberFormatException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("ID de usuario inválido");
            }
        } else if (principalObj instanceof org.springframework.security.core.userdetails.UserDetails) {
            // Si usas UserDetails, podrías necesitar otro método
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("No se puede obtener ID de usuario del principal");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Principal no reconocido");
        }

        Optional<UsuarioModel> usuarioOpt = usuarioRepository.findById(usuarioId);
        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuario no encontrado");
        }

        return ResponseEntity.ok(usuarioOpt.get());
    }


    @GetMapping("/api/usuarios/debug-auth")
    public ResponseEntity<?> debugAuth(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(401).body("No autenticado");
        }
        return ResponseEntity.ok(Map.of(
                "principal", authentication.getPrincipal(),
                "authorities", authentication.getAuthorities()));
    }

    @PatchMapping("/cupon-usado")
    public ResponseEntity<?> marcarCuponComoUsado(@RequestBody Map<String, String> body) {
        String cupon = body.get("cupon");

        if (cupon == null || cupon.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Cupón es requerido");
        }

        List<PedidoModel> pedidos = pedidoRepository.findByCuponAplicadoAndEstado(cupon, "PENDIENTE");

        if (pedidos.isEmpty()) {
            return ResponseEntity.badRequest().body("Cupón no encontrado o ya usado.");
        }

        for (PedidoModel pedido : pedidos) {
            pedido.setEstado("USADO");
            pedidoRepository.save(pedido);
        }

        return ResponseEntity.ok("Cupón marcado como usado");
    }

    @PatchMapping("/{id}/puntos")
    public ResponseEntity<?> actualizarPuntos(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Integer puntos = body.get("puntos");
        if (puntos == null || puntos < 0) {
            return ResponseEntity.badRequest().body("Puntos inválidos");
        }

        return usuarioRepository.findById(id)
                .map(usuario -> {
                    usuario.setPuntos(puntos);
                    usuarioRepository.save(usuario);
                    return ResponseEntity.ok().build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/buscar/correo")
    public ResponseEntity<UsuarioModel> buscarPorCorreo(@RequestParam String correo) {
        return usuarioRepository.findByCorreo(correo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody UsuarioModel nuevoUsuario) {
        limpiarCampos(nuevoUsuario);

        if (nuevoUsuario.getCorreo() != null && usuarioRepository.existsByCorreo(nuevoUsuario.getCorreo())) {
            return ResponseEntity.badRequest().body("Correo ya registrado");
        }

        if (nuevoUsuario.getNombre() != null && usuarioRepository.existsByNombre(nuevoUsuario.getNombre())) {
            return ResponseEntity.badRequest().body("Nombre ya registrado");
        }

        if (nuevoUsuario.getTelefono() != null && usuarioRepository.existsByTelefono(nuevoUsuario.getTelefono())) {
            return ResponseEntity.badRequest().body("Teléfono ya registrado");
        }

        UsuarioModel guardado = usuarioRepository.save(nuevoUsuario);
        return ResponseEntity.ok(guardado);
    }

    private void limpiarCampos(UsuarioModel u) {
        if (u.getCorreo() != null && u.getCorreo().trim().isEmpty()) {
            u.setCorreo(null);
        }
        if (u.getTelefono() != null && u.getTelefono().trim().isEmpty()) {
            u.setTelefono(null);
        }
        if (u.getNombre() != null && u.getNombre().trim().isEmpty()) {
            u.setNombre(null);
        }
    }

    @GetMapping
    public ResponseEntity<?> listar(Authentication authentication) {
        if (authentication == null || authentication.getAuthorities().stream()
                .noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_EMPLEADO"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Acceso denegado");
        }

        List<UsuarioModel> usuarios = usuarioRepository.findAll();
        if (usuarios.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioModel> buscarPorId(@PathVariable Long id) {
        return usuarioRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody UsuarioModel usuarioActualizado) {

        Optional<UsuarioModel> existente = usuarioRepository.findById(id);
        if (existente.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        if (usuarioActualizado.getCorreo() != null &&
                usuarioRepository.existsByCorreoAndIdNot(usuarioActualizado.getCorreo(), id)) {
            return ResponseEntity.badRequest().body("Correo ya registrado");
        }

        if (usuarioActualizado.getNombre() != null &&
                usuarioRepository.existsByNombreAndIdNot(usuarioActualizado.getNombre(), id)) {
            return ResponseEntity.badRequest().body("Nombre ya registrado");
        }

        if (usuarioActualizado.getTelefono() != null &&
                usuarioRepository.existsByTelefonoAndIdNot(usuarioActualizado.getTelefono(), id)) {
            return ResponseEntity.badRequest().body("Teléfono ya registrado");
        }

        usuarioActualizado.setId(id);
        UsuarioModel actualizado = usuarioRepository.save(usuarioActualizado);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (usuarioRepository.existsById(id)) {
            usuarioRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/buscar/telefono")
    public ResponseEntity<UsuarioModel> buscarPorTelefono(@RequestParam String telefono) {
        return usuarioRepository.findByTelefono(telefono)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
