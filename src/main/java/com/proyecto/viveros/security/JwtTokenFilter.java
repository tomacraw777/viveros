package com.proyecto.viveros.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import com.proyecto.viveros.repository.UsuarioRepository;
import io.jsonwebtoken.Claims;
import java.io.IOException;
import java.util.Collections;

@Component
public class JwtTokenFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UsuarioRepository usuarioRepository; // Inyectar para obtener rol si quieres validar

    public JwtTokenFilter(JwtUtil jwtUtil, UsuarioRepository usuarioRepository) {
        this.jwtUtil = jwtUtil;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();

        if (path.startsWith("/api/auth/") || path.startsWith("/api/usuarios/login")
                || path.startsWith("/api/usuarios/crear")) {
            filterChain.doFilter(request, response);
            return;
        }

        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(7);

        System.out.println("🛡️ Entrando a JwtTokenFilter");

System.out.println("👉 Token recibido: " + header);

if (!jwtUtil.validarToken(token)) {
    System.out.println("⛔ Token JWT inválido");
    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    return;
}

System.out.println("✅ Autenticado con JWT, usuarioId: " + usuarioId + ", rol: " + rol);


        // Obtener el id del usuario del claim 'id'
        Claims claims = jwtUtil.obtenerTodosLosClaims(token);
        String usuarioId = String.valueOf(claims.get("id"));

        String rol = claims.get("rol", String.class);

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                usuarioId, // Usamos id como principal
                null,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + rol.toUpperCase())));

        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(auth);

        filterChain.doFilter(request, response);
    }
}
