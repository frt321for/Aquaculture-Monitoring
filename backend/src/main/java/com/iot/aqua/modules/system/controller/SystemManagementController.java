package com.iot.aqua.modules.system.controller;

import com.iot.aqua.common.api.ApiResponse;
import com.iot.aqua.modules.system.service.SystemQueryService;
import com.iot.aqua.modules.system.web.view.AuditLogView;
import com.iot.aqua.modules.system.web.view.RoleView;
import com.iot.aqua.modules.system.web.view.SystemConfigView;
import com.iot.aqua.modules.system.web.view.UserView;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/system/manage")
@RequiredArgsConstructor
public class SystemManagementController {

    private final SystemQueryService systemQueryService;

    @GetMapping("/users")
    public ApiResponse<List<UserView>> users() {
        return ApiResponse.success(systemQueryService.listUsers());
    }

    @GetMapping("/roles")
    public ApiResponse<List<RoleView>> roles() {
        return ApiResponse.success(systemQueryService.listRoles());
    }

    @GetMapping("/audit-logs")
    public ApiResponse<List<AuditLogView>> auditLogs() {
        return ApiResponse.success(systemQueryService.listAuditLogs());
    }

    @GetMapping("/configs")
    public ApiResponse<List<SystemConfigView>> configs() {
        return ApiResponse.success(systemQueryService.listConfigs());
    }
}
