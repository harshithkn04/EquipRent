package com.equiprent.security.jwt;

import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtConfigurationTest {

    private final JwtConfiguration configuration =
            new JwtConfiguration();

    private static final String ISSUER = "equiprent-test";

    private static final String AUDIENCE = "equiprent-api-test";

    private static final Duration TOKEN_TTL =
            Duration.ofMinutes(15);

    @Test
    void shouldCreateValidHmacSha256SigningKey() {

        String secret = generateSecret(32);

        JwtProperties properties = new JwtProperties(
                secret,
                ISSUER,
                AUDIENCE,
                TOKEN_TTL
        );

        SecretKey key = configuration.jwtSigningKey(properties);

        assertNotNull(key);
        assertEquals("HmacSHA256", key.getAlgorithm());
        assertEquals(32, key.getEncoded().length);

        assertArrayEquals(
                Base64.getDecoder().decode(secret),
                key.getEncoded()
        );
    }

    @Test
    void shouldRejectInvalidBase64Secret() {

        String invalidSecret = "invalid-base64-secret!";

        JwtProperties properties = new JwtProperties(
                invalidSecret,
                ISSUER,
                AUDIENCE,
                TOKEN_TTL
        );

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> configuration.jwtSigningKey(properties)
        );

        assertFalse(
                exception.getMessage().contains(invalidSecret)
        );
    }

    @Test
    void shouldRejectSigningKeyBelow256Bits() {

        JwtProperties properties = new JwtProperties(
                generateSecret(31),
                ISSUER,
                AUDIENCE,
                TOKEN_TTL
        );

        assertThrows(
                IllegalStateException.class,
                () -> configuration.jwtSigningKey(properties)
        );
    }

    @Test
    void shouldRejectMissingOrBlankSigningSecret() {

        assertThrows(
                IllegalStateException.class,
                () -> configuration.jwtSigningKey(
                        new JwtProperties(
                                null,
                                ISSUER,
                                AUDIENCE,
                                TOKEN_TTL
                        )
                )
        );

        assertThrows(
                IllegalStateException.class,
                () -> configuration.jwtSigningKey(
                        new JwtProperties(
                                "",
                                ISSUER,
                                AUDIENCE,
                                TOKEN_TTL
                        )
                )
        );
    }

    @Test
    void shouldRejectMissingIssuer() {

        JwtProperties properties = new JwtProperties(
                generateSecret(32),
                "",
                AUDIENCE,
                TOKEN_TTL
        );

        assertThrows(
                IllegalStateException.class,
                () -> configuration.jwtSigningKey(properties)
        );
    }

    @Test
    void shouldRejectMissingAudience() {

        JwtProperties properties = new JwtProperties(
                generateSecret(32),
                ISSUER,
                "",
                TOKEN_TTL
        );

        assertThrows(
                IllegalStateException.class,
                () -> configuration.jwtSigningKey(properties)
        );
    }

    @Test
    void shouldRejectInvalidTokenLifetime() {

        String secret = generateSecret(32);

        assertThrows(
                IllegalStateException.class,
                () -> configuration.jwtSigningKey(
                        new JwtProperties(
                                secret,
                                ISSUER,
                                AUDIENCE,
                                Duration.ZERO
                        )
                )
        );

        assertThrows(
                IllegalStateException.class,
                () -> configuration.jwtSigningKey(
                        new JwtProperties(
                                secret,
                                ISSUER,
                                AUDIENCE,
                                Duration.ofMinutes(-1)
                        )
                )
        );

        assertThrows(
                IllegalStateException.class,
                () -> configuration.jwtSigningKey(
                        new JwtProperties(
                                secret,
                                ISSUER,
                                AUDIENCE,
                                null
                        )
                )
        );
    }

    @Test
    void shouldRejectExcessiveTokenLifetime() {

        JwtProperties properties = new JwtProperties(
                generateSecret(32),
                ISSUER,
                AUDIENCE,
                Duration.ofHours(2)
        );

        assertThrows(
                IllegalStateException.class,
                () -> configuration.jwtSigningKey(properties)
        );
    }

    @Test
    void shouldNotExposeSigningSecretInToString() {

        String secret = generateSecret(32);

        JwtProperties properties = new JwtProperties(
                secret,
                ISSUER,
                AUDIENCE,
                TOKEN_TTL
        );

        assertFalse(
                properties.toString().contains(secret)
        );
    }

    private String generateSecret(int numberOfBytes) {

        byte[] bytes = new byte[numberOfBytes];

        new SecureRandom().nextBytes(bytes);

        return Base64.getEncoder().encodeToString(bytes);
    }
}