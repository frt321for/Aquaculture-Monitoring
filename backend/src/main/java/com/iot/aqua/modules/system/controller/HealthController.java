package com.iot.aqua.modules.system.controller;

import com.iot.aqua.common.api.ApiResponse;
import java.time.OffsetDateTime;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/system")
public class HealthController {

    @GetMapping({"/health", "/healthz"})
    public ApiResponse<Map<String, Object>> health() {
        return new ApiResponse<>(true, "SYS-000", "ok", Map.of(
                "service", "backend",
                "status", "UP",
                "timestamp", OffsetDateTime.now().toString()
        ), null);
    }
}
