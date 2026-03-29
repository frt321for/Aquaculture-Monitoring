package com.iot.aqua.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "auth.jwt")
public record AuthProperties(
    String issuer,
    String secret,
    long accessTokenExpireSeconds,
    long refreshTokenExpireSeconds
) {
}
