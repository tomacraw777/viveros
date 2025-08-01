package com.proyecto.viveros.controller;

import com.proyecto.viveros.service.FcmService;
import com.google.firebase.messaging.FirebaseMessagingException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private FcmService fcmService;

    public static class NotificationRequest {
        public String title;
        public String body;
        public String token;
    }

    @PostMapping("/send")
    public ResponseEntity<String> sendNotification(@RequestBody NotificationRequest request) {
        try {
            fcmService.sendNotification(request.title, request.body, request.token);
            return ResponseEntity.ok("Notificación enviada correctamente");
        } catch (FirebaseMessagingException e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error al enviar notificación: " + e.getMessage());
        }
    }
}
