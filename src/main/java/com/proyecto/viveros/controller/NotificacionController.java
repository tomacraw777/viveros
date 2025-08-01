package com.proyecto.viveros.controller;

import com.proyecto.viveros.model.UsuarioModel;
import com.proyecto.viveros.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    private final String FCM_API_URL = "https://fcm.googleapis.com/fcm/send";
    private final String SERVER_KEY = "BB4Mpw9wUyc2zac8oYtRbh4WUlSzPnMuImNtc0RiHgprPcBtqjuLjPoV7LUEhSFA5wESuSnJSe25gkcQMmVldUs"; // ⬅️ Reemplaza esto por tu Server Key real

    @PostMapping("/registrar-token")
    public ResponseEntity<?> registrarToken(@RequestBody Map<String, String> body) {
        Long usuarioId = Long.parseLong(body.get("usuarioId"));
        String token = body.get("token");

        Optional<UsuarioModel> usuarioOpt = usuarioRepository.findById(usuarioId);
        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuario no encontrado");
        }

        UsuarioModel usuario = usuarioOpt.get();
        usuario.setTokenNotificacion(token);
        usuarioRepository.save(usuario);

        return ResponseEntity.ok(Collections.singletonMap("mensaje", "Token guardado correctamente"));
    }

    @PostMapping("/enviar")
    public ResponseEntity<?> enviarNotificacion(@RequestBody Map<String, Object> body) {
        Long usuarioId = Long.parseLong(body.get("usuarioId").toString());
        String titulo = body.get("titulo").toString();
        String mensaje = body.get("mensaje").toString();

        Optional<UsuarioModel> usuarioOpt = usuarioRepository.findById(usuarioId);
        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuario no encontrado");
        }

        String token = usuarioOpt.get().getTokenNotificacion();
        if (token == null || token.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("El usuario no tiene token registrado");
        }

        // Crear payload de FCM
        Map<String, Object> notification = new HashMap<>();
        notification.put("title", titulo);
        notification.put("body", mensaje);

        Map<String, Object> payload = new HashMap<>();
        payload.put("to", token);
        payload.put("notification", notification);

        // Enviar a FCM
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "key=" + SERVER_KEY);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(FCM_API_URL, request, String.class);

        return ResponseEntity.ok(Collections.singletonMap("resultado", response.getBody()));
    }
}
