package com.equiprent.security.jwt;

import com.equiprent.user.UserRole;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;

import javax.crypto.SecretKey;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtAccessTokenServiceTest {

    private JwtAccessTokenService tokenService;

    private JwtDecoder jwtDecoder;

    private JwtProperties properties;

    private Instant issuedAt;

    @BeforeEach
    void setUp() {

        byte[] bytes = new byte[32];

        new SecureRandom().nextBytes(bytes);

        properties = new JwtProperties(
                Base64.getEncoder().encodeToString(bytes),
                "equiprent-test",
                "equiprent-api-test",
                Duration.ofMinutes(15)
        );

        SecretKey signingKey = new JwtConfiguration()
                .jwtSigningKey(properties);

        JwtCodecConfiguration codecConfiguration =
                new JwtCodecConfiguration();

        JwtEncoder jwtEncoder =
                codecConfiguration.jwtEncoder(signingKey);

        jwtDecoder = codecConfiguration.jwtDecoder(
                signingKey,
                properties
        );

        issuedAt = Instant.now()
                .truncatedTo(ChronoUnit.SECONDS);

        Clock fixedClock = Clock.fixed(
                issuedAt,
                ZoneOffset.UTC
        );

        tokenService = new JwtAccessTokenService(
                jwtEncoder,
                properties,
                fixedClock
        );
    }

    @Test
    void shouldGenerateAccessTokenForUser() {

        Jwt jwt = generateAndDecode(42L, UserRole.USER);

        assertEquals("42", jwt.getSubject());

        assertEquals(
                List.of("USER"),
                jwt.getClaimAsStringList("roles")
        );

        assertEquals(
                properties.issuer(),
                jwt.getClaimAsString("iss")
        );

        assertEquals(
                List.of(properties.audience()),
                jwt.getAudience()
        );

        assertEquals(
                "access",
                jwt.getClaimAsString("token_use")
        );
    }

    @Test
    void shouldGenerateAccessTokenForAdministrator() {

        Jwt jwt = generateAndDecode(100L, UserRole.ADMIN);

        assertEquals("100", jwt.getSubject());

        assertEquals(
                List.of("ADMIN"),
                jwt.getClaimAsStringList("roles")
        );
    }

    @Test
    void shouldSetCorrectTokenTimestamps() {

        Jwt jwt = generateAndDecode(42L, UserRole.USER);

        assertEquals(issuedAt, jwt.getIssuedAt());

        assertEquals(issuedAt, jwt.getNotBefore());

        assertEquals(
                issuedAt.plus(properties.accessTokenTtl()),
                jwt.getExpiresAt()
        );
    }

    @Test
    void shouldGenerateUniqueTokenIdentifiers() {

        Jwt firstToken =
                generateAndDecode(42L, UserRole.USER);

        Jwt secondToken =
                generateAndDecode(42L, UserRole.USER);

        assertNotNull(firstToken.getId());

        assertNotNull(secondToken.getId());

        assertNotEquals(
                firstToken.getId(),
                secondToken.getId()
        );
    }

    @Test
    void shouldRejectInvalidUserId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> tokenService.generateAccessToken(
                        null,
                        UserRole.USER
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> tokenService.generateAccessToken(
                        0L,
                        UserRole.USER
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> tokenService.generateAccessToken(
                        -1L,
                        UserRole.USER
                )
        );
    }

    @Test
    void shouldRejectMissingRole() {

        assertThrows(
                IllegalArgumentException.class,
                () -> tokenService.generateAccessToken(
                        42L,
                        null
                )
        );
    }

    @Test
    void shouldNotIncludeSensitiveUserInformation() {

        Jwt jwt = generateAndDecode(42L, UserRole.USER);

        assertFalse(jwt.getClaims().containsKey("password"));

        assertFalse(jwt.getClaims().containsKey("passwordHash"));

        assertFalse(jwt.getClaims().containsKey("email"));

        assertFalse(jwt.getClaims().containsKey("phone"));

        assertFalse(jwt.getClaims().containsKey("secret"));
    }

    private Jwt generateAndDecode(
            Long userId,
            UserRole role) {

        String token = tokenService.generateAccessToken(
                userId,
                role
        );

        assertNotNull(token);

        assertFalse(token.isBlank());

        return jwtDecoder.decode(token);
    }
}