package mz.txapita.ride.security;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void configurar() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret",
                "dHhhcGl0YS1yaWRlLXRlc3RlLXNlY3JldC1rZXktMTIzNDU2Nzg5MDEyMzQ1Njc4OTA=");
        ReflectionTestUtils.setField(jwtService, "accessExpirationMs", 60_000L);
        ReflectionTestUtils.setField(jwtService, "refreshExpirationMs", 60_000L);
    }

    @Test
    void accessTokenValido() {
        String token = jwtService.gerarAccessToken(7L, "841234567", "PASSAGEIRO");
        Claims claims = jwtService.validarAccessToken(token);
        assertEquals(7L, claims.get("uid", Long.class));
        assertEquals("PASSAGEIRO", claims.get("tipo", String.class));
    }

    @Test
    void refreshTokenNaoServeComoAccessToken() {
        String refresh = jwtService.gerarRefreshToken(7L, "841234567", "PASSAGEIRO");
        assertThrows(IllegalArgumentException.class, () -> jwtService.validarAccessToken(refresh));
    }

    @Test
    void accessTokenNaoServeComoRefreshToken() {
        String access = jwtService.gerarAccessToken(7L, "841234567", "PASSAGEIRO");
        assertThrows(IllegalArgumentException.class, () -> jwtService.validarRefreshToken(access));
    }

    @Test
    void segredoEmFaltaFalhaNoArranque() {
        ReflectionTestUtils.setField(jwtService, "secret", "");
        assertThrows(IllegalStateException.class, () -> jwtService.validarSegredo());
    }
}
