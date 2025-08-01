package com.proyecto.viveros.service;

import java.util.List;
import java.util.concurrent.ExecutionException;

import org.springframework.stereotype.Service;

import com.google.firebase.messaging.AndroidConfig;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;

@Service
public class FcmService {

    public void sendNotification(String title, String body, String token)
            throws InterruptedException, ExecutionException {
        Message message = Message.builder()
                .setToken(token)
                .setNotification(Notification.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build())
                .setAndroidConfig(AndroidConfig.builder()
                        .setPriority(AndroidConfig.Priority.HIGH)
                        .build())
                .build();

        FirebaseMessaging.getInstance().sendAsync(message);
    }

    public void sendNotificationToMultiple(String title, String body, List<String> tokens) {
        for (String token : tokens) {
            try {
                sendNotification(title, body, token);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void sendNotificationToToken(String title, String body, String token) {
        try {
            Message message = Message.builder()
                    .setToken(token)
                    .setNotification(
                            Notification.builder()
                                    .setTitle(title)
                                    .setBody(body)
                                    .build())
                    .build();

            FirebaseMessaging.getInstance().send(message);
            System.out.println("✅ Notificación enviada a token: " + token);
        } catch (Exception e) {
            System.err.println("❌ Error al enviar notificación: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
