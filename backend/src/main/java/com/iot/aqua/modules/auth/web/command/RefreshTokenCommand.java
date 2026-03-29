package com.iot.aqua.modules.auth.web.command;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenCommand(
    @NotBlank(message = "刷新令牌不能为空") String refreshToken
) {
}
