package com.equiprent.security.jwt;

import org.springframework.boot.context.properties.EnableConfigurationProperties;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import java.time.Duration;
import java.util.Arrays;
import java.util.Base64;
import java.time.Clock;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(JwtProperties.class)
public class JwtConfiguration {

    private static final int MINIMUM_KEY_BYTES = 32;

    private static final Duration MAX_ACCESS_TOKEN_TTL =
            Duration.ofHours(1);
    @Bean
    public Clock jwtClock() {
        return Clock.systemUTC();
    }
    @Bean
    public SecretKey jwtSigningKey(JwtProperties properties) {

        validateProperties(properties);

        byte[] decodedKey;

        try {
            decodedKey = Base64.getDecoder()
                    .decode(properties.secret());

        } catch (IllegalArgumentException exception) {

            throw new IllegalStateException(
                    "JWT signing secret must use valid Base64 encoding."
            );
        }

        try {
            if (decodedKey.length < MINIMUM_KEY_BYTES) {

                throw new IllegalStateException(
                        "JWT signing key must contain at least 256 bits."
                );
            }

            return new SecretKeySpec(
                    decodedKey,
                    "HmacSHA256"
            );

        } finally {

            Arrays.fill(decodedKey, (byte) 0);
        }
    }

    private void validateProperties(JwtProperties properties) {

        if (properties.secret() == null
                || properties.secret().isBlank()) {

            throw new IllegalStateException(
                    "JWT signing secret is required."
            );
        }

        if (properties.issuer() == null
                || properties.issuer().isBlank()) {

            throw new IllegalStateException(
                    "JWT issuer is required."
            );
        }

        if (properties.audience() == null
                || properties.audience().isBlank()) {

            throw new IllegalStateException(
                    "JWT audience is required."
            );
        }

        Duration ttl = properties.accessTokenTtl();

        if (ttl == null
                || ttl.isZero()
                || ttl.isNegative()) {

            throw new IllegalStateException(
                    "JWT access token lifetime must be positive."
            );
        }

        if (ttl.compareTo(MAX_ACCESS_TOKEN_TTL) > 0) {

            throw new IllegalStateException(
                    "JWT access token lifetime must not exceed 60 minutes."
            );
        }
    }
}