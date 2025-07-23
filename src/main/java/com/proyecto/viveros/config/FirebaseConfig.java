package com.proyecto.viveros.config;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Base64;

import javax.annotation.PostConstruct;

import org.springframework.context.annotation.Configuration;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

@Configuration
public class FirebaseConfig {

    @PostConstruct
    public void initFirebase() {
        try {
            String firebaseBase64 = System.getenv("FIREBASE_CONFIG");
            if (firebaseBase64 == null || firebaseBase64.isEmpty()) {
                throw new IllegalStateException("La variable de entorno FIREBASE_CONFIG está vacía o no existe.");
            }
            System.out.println("Firebase config env: " + (System.getenv("FIREBASE_CONFIG") != null));
            System.out.println("Firebase config length: "
                    + (System.getenv("FIREBASE_CONFIG") != null ? System.getenv("FIREBASE_CONFIG").length() : 0));

            byte[] decodedBytes = Base64.getDecoder().decode(firebaseBase64);
            InputStream serviceAccount = new ByteArrayInputStream(decodedBytes);

            FirebaseOptions options = new FirebaseOptions.Builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();

            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options);
            }

            System.out.println("✅ Firebase inicializado correctamente.");
        } catch (Exception e) {
            System.err.println("❌ Error al inicializar Firebase: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
