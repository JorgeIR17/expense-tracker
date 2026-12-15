package dev.expensetracker;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import dev.expensetracker.security.JwtService;
import io.jsonwebtoken.JwtException;

/** Pruebas unitarias de {@link JwtService}: generación y validación de tokens. */
class JwtServiceTest {

    private static final String SECRET = "unit-test-secret-unit-test-secret-1234567890";

    /** Un token recién generado permite recuperar el id de usuario. */
    @Test
    void generatedTokenContainsUserId() {
        JwtService service = new JwtService(SECRET, 5);

        String token = service.generateToken(42L, "ana@example.com");

        assertThat(service.parseUserId(token)).isEqualTo(42L);
    }

    /** Un token modificado (firma alterada) se rechaza. */
    @Test
    void tamperedTokenIsRejected() {
        JwtService service = new JwtService(SECRET, 5);
        String token = service.generateToken(1L, "ana@example.com");

        assertThatThrownBy(() -> service.parseUserId(token + "x")).isInstanceOf(JwtException.class);
    }

    /** Un token firmado con otra clave se rechaza. */
    @Test
    void tokenSignedWithAnotherKeyIsRejected() {
        String token = new JwtService("another-secret-another-secret-another-123456", 5).generateToken(1L, "a@b.c");

        assertThatThrownBy(() -> new JwtService(SECRET, 5).parseUserId(token)).isInstanceOf(JwtException.class);
    }

    /** Un token caducado se rechaza. */
    @Test
    void expiredTokenIsRejected() {
        JwtService service = new JwtService(SECRET, -1);
        String token = service.generateToken(1L, "ana@example.com");

        assertThatThrownBy(() -> service.parseUserId(token)).isInstanceOf(JwtException.class);
    }
}
