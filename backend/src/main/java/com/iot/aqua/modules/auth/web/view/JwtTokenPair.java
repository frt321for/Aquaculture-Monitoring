package com.iot.aqua.modules.auth.web.view;

public record JwtTokenPair(String accessToken, String refreshToken, long expiresIn) {
}
