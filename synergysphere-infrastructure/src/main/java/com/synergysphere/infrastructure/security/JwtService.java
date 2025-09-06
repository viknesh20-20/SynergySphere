package com.synergysphere.infrastructure.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.Set;
import java.util.UUID;

/**
 * JWT token service for authentication and authorization
 */
@Service
public class JwtService {

    private final Algorithm algorithm;
    private final JWTVerifier verifier;
    private final long accessTokenExpiration;
    private final long refreshTokenExpiration;

    public JwtService(
        @Value("${jwt.secret}") String secret,
        @Value("${jwt.access-token-expiration}") long accessTokenExpiration,
        @Value("${jwt.refresh-token-expiration}") long refreshTokenExpiration
    ) {
        this.algorithm = Algorithm.HMAC256(secret);
        this.verifier = JWT.require(algorithm).build();
        this.accessTokenExpiration = accessTokenExpiration;
        this.refreshTokenExpiration = refreshTokenExpiration;
    }

    public String generateAccessToken(UUID userId, String email, Set<String> roles) {
        Instant now = Instant.now();
        return JWT.create()
            .withSubject(userId.toString())
            .withClaim("email", email)
            .withClaim("roles", new ArrayList<>(roles))
            .withClaim("type", "access")
            .withIssuedAt(Date.from(now))
            .withExpiresAt(Date.from(now.plus(accessTokenExpiration, ChronoUnit.MILLIS)))
            .sign(algorithm);
    }

    public String generateRefreshToken(UUID userId) {
        Instant now = Instant.now();
        return JWT.create()
            .withSubject(userId.toString())
            .withClaim("type", "refresh")
            .withIssuedAt(Date.from(now))
            .withExpiresAt(Date.from(now.plus(refreshTokenExpiration, ChronoUnit.MILLIS)))
            .sign(algorithm);
    }

    public TokenValidationResult validateToken(String token) {
        try {
            DecodedJWT decodedJWT = verifier.verify(token);
            
            UUID userId = UUID.fromString(decodedJWT.getSubject());
            String email = decodedJWT.getClaim("email").asString();
            String[] rolesArray = decodedJWT.getClaim("roles").asArray(String.class);
            String tokenType = decodedJWT.getClaim("type").asString();
            
            Set<String> roles = rolesArray != null ? Set.of(rolesArray) : Set.of();
            
            return new TokenValidationResult(true, userId, email, roles, tokenType, null);
        } catch (JWTVerificationException e) {
            return new TokenValidationResult(false, null, null, null, null, e.getMessage());
        }
    }

    public boolean isTokenExpired(String token) {
        try {
            DecodedJWT decodedJWT = verifier.verify(token);
            return decodedJWT.getExpiresAt().before(new Date());
        } catch (JWTVerificationException e) {
            return true;
        }
    }

    public record TokenValidationResult(
        boolean isValid,
        UUID userId,
        String email,
        Set<String> roles,
        String tokenType,
        String errorMessage
    ) {}
}
