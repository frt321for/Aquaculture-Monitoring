package com.iot.aqua.modules.auth.web.view;

import java.util.List;

public record JwtPrincipal(
    Long userId,
    String username,
    String displayName,
    List<String> roleCodes
) {
}
