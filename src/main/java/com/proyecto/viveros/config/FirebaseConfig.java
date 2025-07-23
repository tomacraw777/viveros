package com.proyecto.viveros.config;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.springframework.context.annotation.Configuration;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

import jakarta.annotation.PostConstruct;

@Configuration
public class FirebaseConfig {

    @PostConstruct
    public void initFirebase() {
        try {
            String firebaseJson = System.getenv("FIREBASE_CREDENTIALS_JSON");

            if (firebaseJson == null || firebaseJson.isEmpty()) {
                throw new IllegalStateException("Variable de entorno FIREBASE_CREDENTIALS_JSON no encontrada o vacía.");
            }

            // Reemplaza las secuencias de escape \\n por saltos de línea reales
            firebaseJson = firebaseJson.replace("\\n", "\n");

            try (InputStream serviceAccount = new ByteArrayInputStream(firebaseJson.getBytes(StandardCharsets.UTF_8))) {
                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                        .build();

                if (FirebaseApp.getApps().isEmpty()) {
                    FirebaseApp.initializeApp(options);
                    System.out.println("Firebase inicializado correctamente.");
                }
            }

        } catch (Exception e) {
            System.err.println("Error al inicializar Firebase: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}
