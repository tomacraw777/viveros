package com.proyecto.viveros.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
            .allowedOrigins(
                "http://localhost:8100",       // Ionic en navegador
                "https://localhost",           // Ionic en Android (Capacitor)
                "capacitor://localhost",       // Capacitor apps
                "https://TU-APP.web.app"       // Producción (Firebase Hosting si aplica)
            )
            .allowedMethods("*")
            .allowedHeaders("*")
            .allowCredentials(true);
    }
}
