package com.corpaliv.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
        String issuer,
        String audience,
        long accessTokenMinutes,
        long refreshTokenDays
) {

    public long accessTokenSeconds() {
        return accessTokenMinutes * 60;
    }
}
