package com.iot.aqua.modules.system.web.view;

import java.time.LocalDateTime;

public record AuditLogView(
    String actionCode,
    String actionName,
    String operatorName,
    String targetType,
    String targetId,
    Integer success,
    String detail,
    LocalDateTime createdAt
) {
}
