package com.proyecto.viveros.config;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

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
            // Leer variable de entorno FIREBASE_CONFIG (JSON codificado en base64)
            String base64Config = System.getenv("FIREBASE_CONFIG");
            if (base64Config == null || base64Config.isEmpty()) {
                throw new IllegalStateException("La variable de entorno FIREBASE_CONFIG está vacía o no existe.");
            }

            // Decodificar Base64 a JSON string
            byte[] decodedBytes = Base64.getDecoder().decode(base64Config);
            String jsonConfig = new String(decodedBytes, StandardCharsets.UTF_8);

            // Crear InputStream desde JSON decodificado
            try (ByteArrayInputStream serviceAccount = new ByteArrayInputStream(jsonConfig.getBytes(StandardCharsets.UTF_8))) {
                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                        .build();

                // Inicializar FirebaseApp si no está inicializado aún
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
