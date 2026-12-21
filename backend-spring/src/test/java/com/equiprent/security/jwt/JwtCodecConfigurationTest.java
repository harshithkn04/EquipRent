package com.equiprent.security.jwt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtCodecConfigurationTest {

    private static final String ISSUER =
            "equiprent-test";

    private static final String AUDIENCE =
            "equiprent-api-test";

    private JwtCodecConfiguration configuration;

    private JwtProperties properties;

    private SecretKey signingKey;

    @BeforeEach
    void setUp() {

        configuration = new JwtCodecConfiguration();

        byte[] bytes = new byte[32];

        new SecureRandom().nextBytes(bytes);

        String secret = Base64.getEncoder()
                .encodeToString(bytes);

        properties = new JwtProperties(
                secret,
                ISSUER,
                AUDIENCE,
                Duration.ofMinutes(15)
        );

        signingKey = new JwtConfiguration()
                .jwtSigningKey(properties);
    }

    @Test
    void shouldEncodeAndDecodeValidJwt() {

        JwtEncoder encoder =
                configuration.jwtEncoder(signingKey);

        assertNotNull(encoder);

        JwtDecoder decoder = getDecoder();

        Jwt token = encoder.encode(
                JwtEncoderParameters.from(
                        createHeader(),
                        validClaims().build()
                )
        );

        Jwt decoded = decoder.decode(token.getTokenValue());

        assertEquals("42", decoded.getSubject());

        assertEquals(
                ISSUER,
                decoded.getClaimAsString("iss")
        );

        assertEquals(
                List.of(AUDIENCE),
                decoded.getAudience()
        );

        assertEquals(
                List.of("USER"),
                decoded.getClaimAsStringList("roles")
        );

        assertEquals(
                "access",
                decoded.getClaimAsString("token_use")
        );

        assertEquals(
                "HS256",
                decoded.getHeaders().get("alg")
        );
    }

    @Test
    void shouldRejectTokenSignedWithWrongKey() {

        JwtDecoder decoder = getDecoder();

        byte[] bytes = new byte[32];

        new SecureRandom().nextBytes(bytes);

        SecretKey wrongKey =
                new SecretKeySpec(bytes, "HmacSHA256");

        String token = signToken(
                validClaims().build(),
                wrongKey
        );

        assertThrows(
                JwtException.class,
                () -> decoder.decode(token)
        );
    }

    @Test
    void shouldRejectIncorrectIssuer() {

        assertRejected(
                validClaims()
                        .issuer("invalid-issuer")
                        .build()
        );
    }

    @Test
    void shouldRejectIncorrectOrMissingAudience() {

        assertRejected(
                validClaims()
                        .audience(List.of("another-api"))
                        .build()
        );

        assertRejected(
                validClaims()
                        .claims(claims -> claims.remove("aud"))
                        .build()
        );
    }

    @Test
    void shouldRejectExpiredToken() {

        Instant now = Instant.now();

        assertRejected(
                validClaims()
                        .issuedAt(now.minusSeconds(1200))
                        .notBefore(now.minusSeconds(1200))
                        .expiresAt(now.minusSeconds(180))
                        .build()
        );
    }

    @Test
    void shouldRejectTokenThatIsNotYetValid() {

        Instant now = Instant.now();

        assertRejected(
                validClaims()
                        .notBefore(now.plusSeconds(300))
                        .build()
        );
    }

    @Test
    void shouldRejectTokenWithoutExpiration() {

        assertRejected(
                validClaims()
                        .claims(claims -> claims.remove("exp"))
                        .build()
        );
    }

    @Test
    void shouldRejectIncorrectTokenPurpose() {

        assertRejected(
                validClaims()
                        .claim("token_use", "refresh")
                        .build()
        );
    }

    @Test
    void shouldRejectMissingTokenPurpose() {

        assertRejected(
                validClaims()
                        .claims(
                            claims -> claims.remove("token_use")
                        )
                        .build()
        );
    }

    @Test
    void shouldRejectTokenWithoutSubject() {

        assertRejected(
                validClaims()
                        .claims(claims -> claims.remove("sub"))
                        .build()
        );
    }

    private JwtDecoder getDecoder() {

        JwtDecoder decoder = configuration.jwtDecoder(
                signingKey,
                properties
        );

        assertNotNull(
                decoder,
                "JWT decoder must be configured."
        );

        return decoder;
    }

    private void assertRejected(JwtClaimsSet claims) {

        JwtDecoder decoder = getDecoder();

        String token = signToken(claims, signingKey);

        assertThrows(
                JwtException.class,
                () -> decoder.decode(token)
        );
    }

    private String signToken(
            JwtClaimsSet claims,
            SecretKey key) {

        JwtEncoder encoder = NimbusJwtEncoder
                .withSecretKey(key)
                .algorithm(MacAlgorithm.HS256)
                .build();

        return encoder.encode(
                JwtEncoderParameters.from(
                        createHeader(),
                        claims
                )
        ).getTokenValue();
    }

    private JwsHeader createHeader() {

        return JwsHeader
                .with(MacAlgorithm.HS256)
                .type("JWT")
                .build();
    }

    private JwtClaimsSet.Builder validClaims() {

        Instant now = Instant.now();

        return JwtClaimsSet.builder()
                .issuer(ISSUER)
                .audience(List.of(AUDIENCE))
                .subject("42")
                .issuedAt(now.minusSeconds(10))
                .notBefore(now.minusSeconds(10))
                .expiresAt(now.plusSeconds(900))
                .id(UUID.randomUUID().toString())
                .claim("roles", List.of("USER"))
                .claim("token_use", "access");
    }
}