package com.proyecto.viveros.config;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

import jakarta.annotation.PostConstruct;

@Configuration
public class FirebaseConfig {

    @Value("${firebase.credentials.json}")
    private String firebaseJson;

    @PostConstruct
    public void initFirebase() {
        try {
            if (firebaseJson == null || firebaseJson.isEmpty()) {
                throw new IllegalStateException("La variable 'firebase.credentials.json' está vacía o no existe.");
            }

            try (ByteArrayInputStream serviceAccount =
                         new ByteArrayInputStream(firebaseJson.getBytes(StandardCharsets.UTF_8))) {

                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                        .build();

                if (FirebaseApp.getApps().isEmpty()) {
                    FirebaseApp.initializeApp(options);
                    System.out.println("✅ Firebase inicializado correctamente.");
                }
            }

        } catch (Exception e) {
            System.err.println("❌ Error al inicializar Firebase: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}
