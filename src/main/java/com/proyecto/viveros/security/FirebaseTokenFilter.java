package com.proyecto.viveros.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import com.proyecto.viveros.model.UsuarioModel;
import com.proyecto.viveros.repository.UsuarioRepository;
import java.io.IOException;
import java.util.Collections;
import java.util.Optional;

@Component
public class FirebaseTokenFilter extends OncePerRequestFilter {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();

        // Permitir pasar sin filtro para rutas públicas
        if (path.startsWith("/api/auth/login") || path.startsWith("/api/auth/firebase")) {
            filterChain.doFilter(request, response);
            return;
        }

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(7);

        // ⚠️ Detectar si es JWT y no Firebase → dejar que el JwtTokenFilter lo procese
        System.out.println("🔥 Entrando a FirebaseTokenFilter");

System.out.println("👉 Token recibido: " + header);

if (token.split("\\.").length == 3) {
    System.out.println("🔁 Token parece JWT, lo dejamos pasar al siguiente filtro");
    filterChain.doFilter(request, response);
    return;
}


        try {
            FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(token);
            String email = decodedToken.getEmail();

            if (email == null || email.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }

            Optional<UsuarioModel> usuarioOpt = usuarioRepository.findByCorreo(email);
            if (usuarioOpt.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }

            UsuarioModel usuario = usuarioOpt.get();

            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                    usuario.getId().toString(),
                    null,
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().toUpperCase())));
            auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            System.out.println("✅ Autenticado con Firebase como: " + email + ", rol: " + usuario.getRol());


            SecurityContextHolder.getContext().setAuthentication(auth);

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        filterChain.doFilter(request, response);
    }
}
