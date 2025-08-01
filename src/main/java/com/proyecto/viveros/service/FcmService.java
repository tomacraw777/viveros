package com.proyecto.viveros.service;

import com.google.firebase.messaging.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FcmService {

    public void sendNotification(String title, String body, String token) throws FirebaseMessagingException {
        Message message = Message.builder()
            .setToken(token)
            .setNotification(new Notification(title, body))
            .build();

        FirebaseMessaging.getInstance().send(message);
    }

    public void sendMulticastNotification(String title, String body, List<String> tokens) throws FirebaseMessagingException {
        MulticastMessage message = MulticastMessage.builder()
            .addAllTokens(tokens)
            .setNotification(new Notification(title, body))
            .build();

        FirebaseMessaging.getInstance().sendMulticast(message);
    }
}
