package com.proyecto.viveros.controller;

import com.proyecto.viveros.model.UsuarioModel;
import com.proyecto.viveros.repository.UsuarioRepository;
import com.proyecto.viveros.security.JwtUtil;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private JwtUtil jwtUtil;

    // Login con nombre y contraseña
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String nombre = body.get("nombre");
        String contrasena = body.get("contrasena");

        Optional<UsuarioModel> usuarioOpt = usuarioRepository.findByNombreAndContrasena(nombre, contrasena);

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

        String token = jwtUtil.generateToken(usuario.getNombre(), usuario.getRol(), usuario.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("usuarioId", usuario.getId());
        response.put("rol", usuario.getRol());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/firebase")
    public ResponseEntity<?> loginConFirebase(@RequestBody Map<String, String> request) {
        String firebaseToken = request.get("token");
        if (firebaseToken == null || firebaseToken.isEmpty()) {
            return ResponseEntity.badRequest().body("Token Firebase es requerido");
        }

        try {
            FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(firebaseToken);
            String email = decodedToken.getEmail();
            if (email == null || email.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Correo no encontrado en token Firebase");
            }

            Optional<UsuarioModel> usuarioOpt = usuarioRepository.findByCorreo(email);

            // 👉 Si el usuario no existe, lo creamos automáticamente
            UsuarioModel usuario;
            if (usuarioOpt.isEmpty()) {
                usuario = new UsuarioModel();
                usuario.setCorreo(email);
                usuario.setNombre(email.split("@")[0]); // Puedes personalizar esto
                usuario.setActivo(true);
                usuario.setVerificado(true);
                usuario.setRol("cliente"); // Asignar un rol por defecto
                usuario = usuarioRepository.save(usuario);
            } else {
                usuario = usuarioOpt.get();
            }

            // Generar JWT
            String jwt = jwtUtil.generateToken(usuario.getNombre(), usuario.getRol(), usuario.getId());
            Map<String, Object> response = new HashMap<>();
            response.put("token", jwt);
            response.put("usuarioId", usuario.getId());
            response.put("rol", usuario.getRol());
            return ResponseEntity.ok(response);

        } catch (FirebaseAuthException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token Firebase inválido");
        }
    }

}
