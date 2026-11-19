package ec.edu.uta.venta_vehiculos_api.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String authorization = request.getHeader("Authorization");

        // Solo intenta autenticar si nadie lo hizo antes (IntegrationFilter)
        // y viene un Bearer token.
        if (SecurityContextHolder.getContext().getAuthentication() == null
                && authorization != null
                && authorization.startsWith("Bearer ")) {

            try {
                Claims claims = jwtService.validarToken(authorization.substring(7));

                // Solo se acepta el token de acceso, no el de refresh.
                if (!"access".equals(claims.get("tipo", String.class))) {
                    throw new IllegalArgumentException("Se requiere token de acceso");
                }

                String rol = claims.get("rol", String.class);

                if (!List.of("CONSULTA", "OPERADOR", "ADMIN").contains(rol)) {
                    throw new IllegalArgumentException("Rol inválido");
                }

                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(
                                claims.getSubject(),
                                null,
                                List.of(new SimpleGrantedAuthority("ROLE_" + rol))));

            } catch (Exception e) {
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }
}