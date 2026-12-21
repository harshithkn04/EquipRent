package com.equiprent.security.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "equiprent.security.jwt")
public record JwtProperties(

        String secret,

        String issuer,

        String audience,

        Duration accessTokenTtl

) {

    @Override
    public String toString() {
        return "JwtProperties[REDACTED]";
    }
}