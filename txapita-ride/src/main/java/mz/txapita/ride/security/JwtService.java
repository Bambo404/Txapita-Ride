package mz.txapita.ride.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.access-token-expiration-ms}")
    private long accessExpirationMs;

    @Value("${app.jwt.refresh-token-expiration-ms}")
    private long refreshExpirationMs;

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String gerarAccessToken(Long userId, String telefone, String tipo) {
        return Jwts.builder()
                .claims(Map.of("uid", userId, "tipo", tipo))
                .subject(telefone)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + accessExpirationMs))
                .signWith(getSigningKey())
                .compact();
    }

    public String gerarRefreshToken(Long userId, String telefone, String tipo) {
        return Jwts.builder()
                .claims(Map.of("uid", userId, "tipo", tipo, "refresh", true))
                .subject(telefone)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + refreshExpirationMs))
                .signWith(getSigningKey())
                .compact();
    }

    public String extrairTelefone(String token) {
        return extrairClaim(token, Claims::getSubject);
    }

    public Long extrairUserId(String token) {
        return extrairClaim(token, c -> c.get("uid", Long.class));
    }

    public String extrairTipo(String token) {
        return extrairClaim(token, c -> c.get("tipo", String.class));
    }

    public <T> T extrairClaim(String token, Function<Claims, T> resolver) {
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return resolver.apply(claims);
    }

    public boolean tokenValido(String token, String telefone) {
        try {
            String subject = extrairTelefone(token);
            return subject.equals(telefone) && !tokenExpirado(token);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean tokenExpirado(String token) {
        Date exp = extrairClaim(token, Claims::getExpiration);
        return exp.before(new Date());
    }
}
