package com.proyecto.viveros.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public CloudinaryService(
            @Value("${cloudinary.cloud_name}") String cloudName,
            @Value("${cloudinary.api_key}") String apiKey,
            @Value("${cloudinary.api_secret}") String apiSecret) {

        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret));
    }

    public String generarUrlPrivada(String publicId) {
        return cloudinary.url()
                .signed(true)
                .type("authenticated")
                .resourceType("image")
                .generate(publicId);
    }

    public String subirImagenPrivadaBase64(String base64) throws IOException {
        if (base64.contains(",")) {
            base64 = base64.split(",")[1];
        }

        byte[] decodedBytes = Base64.getDecoder().decode(base64);

        Map<String, Object> options = new HashMap<>();
        options.put("type", "authenticated"); // imagen privada
        options.put("folder", "evidencias");
        options.put("resource_type", "image");

        Map<String, Object> uploadResult = cloudinary.uploader().upload(decodedBytes, options);

        return (String) uploadResult.get("public_id"); // guardamos solo el public_id
    }

    // Método puente para que PedidoController funcione sin cambiarlo
    public String subirImagenBase64(String base64) throws IOException {
        return subirImagenPrivadaBase64(base64);
    }
}
