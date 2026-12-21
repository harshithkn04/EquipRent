package com.equiprent.security.jwt;

import com.equiprent.user.UserRole;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import java.util.List;
import java.util.UUID;

@Service
public class JwtAccessTokenService {

    private final JwtEncoder jwtEncoder;

    private final JwtProperties properties;

    private final Clock clock;

    public JwtAccessTokenService(
            JwtEncoder jwtEncoder,
            JwtProperties properties,
            Clock clock) {

        this.jwtEncoder = jwtEncoder;
        this.properties = properties;
        this.clock = clock;
    }

    public String generateAccessToken(
            Long userId,
            UserRole role) {

        return generateAccessToken(userId, role, null);
    }

    public String generateAccessToken(Long userId, UserRole role, String sessionId) {
        if (userId == null || userId <= 0) {

            throw new IllegalArgumentException(
                    "A valid user ID is required."
            );
        }

        if (role == null) {

            throw new IllegalArgumentException(
                    "User role is required."
            );
        }

        Instant issuedAt = clock.instant()
                .truncatedTo(ChronoUnit.SECONDS);

        Instant expiresAt = issuedAt.plus(
                properties.accessTokenTtl()
        );

        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer(properties.issuer())
                .subject(userId.toString())
                .audience(List.of(properties.audience()))
                .issuedAt(issuedAt)
                .notBefore(issuedAt)
                .expiresAt(expiresAt)
                .id(UUID.randomUUID().toString())
                .claim("roles", List.of(role.name()))
                .claim("token_use", "access");
        if (sessionId != null) claims.claim("sid", sessionId);

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .type("JWT")
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims.build())
        ).getTokenValue();
    }
}