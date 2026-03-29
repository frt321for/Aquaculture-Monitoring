package com.iot.aqua.modules.auth.web;

import com.iot.aqua.config.AuthProperties;
import com.iot.aqua.modules.auth.web.view.JwtPrincipal;
import com.iot.aqua.modules.auth.web.view.JwtTokenPair;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenService {

    private final AuthProperties authProperties;
    private final SecretKey secretKey;

    public JwtTokenService(AuthProperties authProperties) {
        this.authProperties = authProperties;
        this.secretKey = Keys.hmacShaKeyFor(authProperties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public JwtTokenPair generateTokenPair(JwtPrincipal principal) {
        Instant now = Instant.now();
        Instant accessExpireAt = now.plusSeconds(authProperties.accessTokenExpireSeconds());
        Instant refreshExpireAt = now.plusSeconds(authProperties.refreshTokenExpireSeconds());

        String accessToken = Jwts.builder()
            .issuer(authProperties.issuer())
            .subject(principal.username())
            .claim("uid", principal.userId())
            .claim("name", principal.displayName())
            .claim("roles", principal.roleCodes())
            .claim("typ", "access")
            .issuedAt(Date.from(now))
            .expiration(Date.from(accessExpireAt))
            .signWith(secretKey)
            .compact();

        String refreshToken = Jwts.builder()
            .issuer(authProperties.issuer())
            .subject(principal.username())
            .claim("uid", principal.userId())
            .claim("name", principal.displayName())
            .claim("roles", principal.roleCodes())
            .claim("typ", "refresh")
            .issuedAt(Date.from(now))
            .expiration(Date.from(refreshExpireAt))
            .signWith(secretKey)
            .compact();

        return new JwtTokenPair(accessToken, refreshToken, authProperties.accessTokenExpireSeconds());
    }

    public JwtPrincipal parseRefreshToken(String refreshToken) {
        Claims claims = Jwts.parser()
            .verifyWith(secretKey)
            .build()
            .parseSignedClaims(refreshToken)
            .getPayload();
        if (!"refresh".equals(claims.get("typ", String.class))) {
            throw new IllegalArgumentException("刷新令牌类型非法");
        }
        return new JwtPrincipal(
            longValue(claims.get("uid")),
            claims.getSubject(),
            claims.get("name", String.class),
            claims.get("roles", List.class)
        );
    }

    public JwtPrincipal parseAccessToken(String accessToken) {
        Claims claims = Jwts.parser()
            .verifyWith(secretKey)
            .build()
            .parseSignedClaims(accessToken)
            .getPayload();
        if (!"access".equals(claims.get("typ", String.class))) {
            throw new IllegalArgumentException("访问令牌类型非法");
        }
        return new JwtPrincipal(
            longValue(claims.get("uid")),
            claims.getSubject(),
            claims.get("name", String.class),
            claims.get("roles", List.class)
        );
    }

    private Long longValue(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        return value == null ? null : Long.parseLong(String.valueOf(value));
    }
}
