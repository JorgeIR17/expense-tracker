package dev.expensetracker.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filtro que autentica cada petición a partir del token JWT.
 *
 * Lee la cabecera {@code Authorization: Bearer <token>} y, si el token es válido,
 * autentica la petición usando el id de usuario como principal.
 */
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final String BEARER = "Bearer ";

    private final JwtService jwtService;

    /**
     * Crea el filtro.
     *
     * @param jwtService servicio utilizado para validar los tokens
     */
    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    /**
     * Autentica la petición si trae un token válido y continúa con la cadena de filtros.
     *
     * Un token ausente o inválido no interrumpe la petición: queda sin autenticar y, si el
     * recurso lo exige, Spring Security responderá con 401.
     *
     * @param request petición HTTP entrante
     * @param response respuesta HTTP
     * @param chain resto de la cadena de filtros
     * @throws ServletException si falla algún filtro posterior
     * @throws IOException si falla la lectura o escritura de la petición
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith(BEARER)) {
            try {
                Long userId = jwtService.parseUserId(header.substring(BEARER.length()));
                var auth = new UsernamePasswordAuthenticationToken(userId, null, List.of());
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (JwtException | IllegalArgumentException ignored) {
                // Token inválido: se deja la petición sin autenticar (responderá 401 si el recurso lo exige)
            }
        }
        chain.doFilter(request, response);
    }
}
