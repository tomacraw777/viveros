package com.proyecto.viveros.config;

import com.proyecto.viveros.security.FirebaseTokenFilter;
import com.proyecto.viveros.security.JwtTokenFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import java.util.List;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtTokenFilter jwtTokenFilter;
    private final FirebaseTokenFilter firebaseTokenFilter;

    public SecurityConfig(JwtTokenFilter jwtTokenFilter, FirebaseTokenFilter firebaseTokenFilter) {
        this.jwtTokenFilter = jwtTokenFilter;
        this.firebaseTokenFilter = firebaseTokenFilter;
    }

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration corsConfig = new CorsConfiguration();
        corsConfig.setAllowedOriginPatterns(List.of(
                "http://localhost:8100",
                "https://viverosgo.netlify.app",
                "https://localhost", // <-- IMPORTANTE agregar este
                "capacitor://localhost",
                "ionic://localhost",
                "https://TU-APP-IONIC.web.app",
                "http://localhost",
                "file://*"));

        corsConfig.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        corsConfig.setAllowedHeaders(List.of("*"));
        corsConfig.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig);

        return new CorsFilter(source);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors() // habilita CORS con el filtro declarado arriba
                .and()
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/auth/firebase",
                                "/api/auth/login",
                                "/api/usuarios/login",
                                "/api/usuarios/crear",
                                "/api/usuarios",
                                "/api/usuarios/buscar/**",
                                "/api/usuarios/login-invitado" // Agregar esta línea
                        ).permitAll()
                        .anyRequest().authenticated())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        http.addFilterBefore(firebaseTokenFilter, UsernamePasswordAuthenticationFilter.class);
        http.addFilterBefore(jwtTokenFilter, FirebaseTokenFilter.class);

        return http.build();
    }
}
