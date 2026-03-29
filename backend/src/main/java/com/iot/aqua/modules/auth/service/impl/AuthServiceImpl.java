package com.iot.aqua.modules.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iot.aqua.modules.auth.entity.UserEntity;
import com.iot.aqua.modules.auth.mapper.UserMapper;
import com.iot.aqua.modules.auth.service.AuthService;
import com.iot.aqua.modules.auth.web.command.LoginCommand;
import com.iot.aqua.modules.auth.web.view.AuthTokenView;
import com.iot.aqua.modules.auth.web.view.JwtPrincipal;
import com.iot.aqua.modules.auth.web.view.JwtTokenPair;
import com.iot.aqua.modules.auth.web.JwtTokenService;
import com.iot.aqua.modules.system.entity.AuditLogEntity;
import com.iot.aqua.modules.system.service.AuditLogService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final AuditLogService auditLogService;

    @Override
    public AuthTokenView login(LoginCommand command) {
        UserEntity user = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>()
            .eq(UserEntity::getUsername, command.username())
            .eq(UserEntity::getDeleted, 0));
        if (user == null || !passwordEncoder.matches(command.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        if (!"ENABLED".equalsIgnoreCase(user.getStatus())) {
            throw new IllegalArgumentException("账号已禁用");
        }
        List<String> roleCodes = userMapper.selectRoleCodesByUserId(user.getId());
        JwtPrincipal principal = new JwtPrincipal(user.getId(), user.getUsername(), user.getDisplayName(), roleCodes);
        JwtTokenPair tokenPair = jwtTokenService.generateTokenPair(principal);
        AuditLogEntity auditLog = new AuditLogEntity();
        auditLog.setActionCode("AUTH_LOGIN");
        auditLog.setActionName("用户登录");
        auditLog.setOperatorId(user.getId());
        auditLog.setOperatorName(user.getDisplayName());
        auditLog.setTargetType("USER");
        auditLog.setTargetId(String.valueOf(user.getId()));
        auditLog.setSuccess(1);
        auditLog.setDetail("username=" + user.getUsername());
        auditLogService.save(auditLog);
        return new AuthTokenView(
            tokenPair.accessToken(),
            tokenPair.refreshToken(),
            "Bearer",
            tokenPair.expiresIn(),
            user.getId(),
            user.getUsername(),
            user.getDisplayName(),
            roleCodes
        );
    }

    @Override
    public AuthTokenView refresh(String refreshToken) {
        JwtPrincipal principal = jwtTokenService.parseRefreshToken(refreshToken);
        JwtTokenPair tokenPair = jwtTokenService.generateTokenPair(principal);
        return new AuthTokenView(
            tokenPair.accessToken(),
            tokenPair.refreshToken(),
            "Bearer",
            tokenPair.expiresIn(),
            principal.userId(),
            principal.username(),
            principal.displayName(),
            principal.roleCodes()
        );
    }
}
