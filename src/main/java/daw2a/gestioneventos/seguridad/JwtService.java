package daw2a.gestioneventos.seguridad;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long ttlSeconds;

    public JwtService(
            @Value("${security.jwt.secret:}") String base64Secret,
            @Value("${security.jwt.ttl-seconds:900}") long ttlSeconds) {
        if (base64Secret.isBlank()) {
            throw new IllegalStateException("Configura JWT_SECRET como una clave Base64 de al menos 32 bytes");
        }
        if (ttlSeconds <= 0) {
            throw new IllegalArgumentException("El tiempo de vida del JWT debe ser positivo");
        }

        byte[] keyBytes = Decoders.BASE64.decode(base64Secret);
        if (keyBytes.length < 32) {
            throw new IllegalArgumentException("JWT_SECRET debe decodificar al menos 32 bytes");
        }

        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.ttlSeconds = ttlSeconds;
    }

    public String generateToken(UserDetails userDetails) {
        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plusSeconds(ttlSeconds);
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("roles", roles)
                .id(UUID.randomUUID().toString())
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey)
                .compact();
    }

    public Claims parseClaims(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        if (claims.getSubject() == null || claims.getId() == null || claims.getExpiration() == null) {
            throw new IllegalArgumentException("El JWT debe incluir sub, jti y exp");
        }
        return claims;
    }

    public long getTtlSeconds() {
        return ttlSeconds;
    }
}
