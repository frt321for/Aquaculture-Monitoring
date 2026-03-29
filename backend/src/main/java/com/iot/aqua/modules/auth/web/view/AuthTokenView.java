package com.iot.aqua.modules.auth.web.view;

import java.util.List;

public record AuthTokenView(
    String accessToken,
    String refreshToken,
    String tokenType,
    long expiresIn,
    Long userId,
    String username,
    String displayName,
    List<String> roleCodes
) {
}
