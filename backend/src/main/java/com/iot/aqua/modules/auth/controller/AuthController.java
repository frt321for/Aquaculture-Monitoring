package com.iot.aqua.modules.auth.controller;

import com.iot.aqua.common.api.ApiResponse;
import com.iot.aqua.modules.auth.service.AuthService;
import com.iot.aqua.modules.auth.web.command.LoginCommand;
import com.iot.aqua.modules.auth.web.command.RefreshTokenCommand;
import com.iot.aqua.modules.auth.web.view.AuthTokenView;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<AuthTokenView> login(@Valid @RequestBody LoginCommand command) {
        return ApiResponse.success(authService.login(command));
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthTokenView> refresh(@Valid @RequestBody RefreshTokenCommand command) {
        return ApiResponse.success(authService.refresh(command.refreshToken()));
    }
}
