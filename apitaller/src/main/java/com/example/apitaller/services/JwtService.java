package com.example.apitaller.services;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {

    private static final String ISSUER = "gestion-centro-api";
    private static final long EXPIRATION_MS = 86_400_000L; // 24 horas

    private final SecretKey secretKey;

    public JwtService(
            @Value("${jwt.secret:}") String configuredSecret
    ) {
        this.secretKey = buildSecretKey(configuredSecret);
    }

    private SecretKey buildSecretKey(String configuredSecret) {
        if (configuredSecret == null || configuredSecret.isBlank()) {
            return Jwts.SIG.HS256.key().build();
        }

        byte[] keyBytes;
        try {
            keyBytes = Decoders.BASE64.decode(configuredSecret.trim());
        } catch (IllegalArgumentException ex) {
            keyBytes = configuredSecret.trim().getBytes(StandardCharsets.UTF_8);
        }

        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(Authentication authentication) {
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority != null && authority.startsWith("ROLE_"))
                .distinct()
                .toList();

        long now = System.currentTimeMillis();

        return Jwts.builder()
                .subject(authentication.getName())
                .issuer(ISSUER)
                .issuedAt(new Date(now))
                .expiration(new Date(now + EXPIRATION_MS))
                .claim("roles", roles)
                .signWith(secretKey)
                .compact();
    }

    public SecretKey getSecretKey() {
        return secretKey;
    }

    public String generateToken(@NotBlank(message = "El email es obligatorio") @Email(message = "El email debe ser válido") String email) {
        return null;
    }
}