package com.equiprent.security.jwt;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import javax.crypto.SecretKey;

import java.time.Instant;
import java.util.Collection;
import java.util.Objects;

@Configuration(proxyBeanMethods = false)
public class JwtCodecConfiguration {

    @Bean
    public JwtEncoder jwtEncoder(SecretKey secretKey) {

        return NimbusJwtEncoder
                .withSecretKey(secretKey)
                .algorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean
    public JwtDecoder jwtDecoder(
            SecretKey secretKey,
            JwtProperties properties) {

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        var issuerAndTimestampValidator =
                JwtValidators.createDefaultWithIssuer(
                        properties.issuer()
                );

        var audienceValidator =
                new JwtClaimValidator<Collection<String>>(
                        JwtClaimNames.AUD,
                        audience -> audience != null
                                && audience.contains(
                                        properties.audience()
                                )
                );

        var expirationValidator =
                new JwtClaimValidator<Instant>(
                        JwtClaimNames.EXP,
                        Objects::nonNull
                );

        var subjectValidator =
                new JwtClaimValidator<String>(
                        JwtClaimNames.SUB,
                        subject -> subject != null
                                && !subject.isBlank()
                );

        var tokenPurposeValidator =
                new JwtClaimValidator<String>(
                        "token_use",
                        "access"::equals
                );

        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        issuerAndTimestampValidator,
                        audienceValidator,
                        expirationValidator,
                        subjectValidator,
                        tokenPurposeValidator
                )
        );

        return decoder;
    }
}