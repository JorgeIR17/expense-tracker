package dev.expensetracker.security;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * Genera y valida tokens JWT firmados con HMAC-SHA256.
 *
 * El campo {@code sub} (subject) del token contiene el identificador del usuario.
 */
@Service
public class JwtService {

    private final SecretKey key;
    private final Duration expiration;

    /**
     * Crea el servicio a partir de la configuración de la aplicación.
     *
     * @param secret clave de firma; debe tener al menos 32 caracteres (256 bits)
     * @param expirationMinutes minutos de validez de cada token generado
     */
    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-minutes}") long expirationMinutes) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = Duration.ofMinutes(expirationMinutes);
    }

    /**
     * Genera un token firmado para un usuario.
     *
     * @param userId identificador del usuario (se guarda en {@code sub})
     * @param email email del usuario (se guarda como claim informativo)
     * @return el token JWT en formato compacto
     */
    public String generateToken(Long userId, String email) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("email", email)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expiration.toMillis()))
                .signWith(key)
                .compact();
    }

    /**
     * Valida un token y extrae el identificador de usuario.
     *
     * @param token token JWT sin el prefijo {@code Bearer}
     * @return el id del usuario contenido en el token
     * @throws JwtException si el token es inválido, ha sido manipulado o ha caducado
     */
    public Long parseUserId(String token) {
        String subject = Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
        try {
            return Long.valueOf(subject);
        } catch (NumberFormatException e) {
            throw new JwtException("Subject no válido", e);
        }
    }
}
