package com.iot.aqua.modules.runtime.web.view;

import java.time.LocalDateTime;

public record AlertEventView(
    Long id,
    String ruleCode,
    String alertTitle,
    String alertLevel,
    String alertStatus,
    String sourceType,
    String areaCode,
    String pondCode,
    String deviceKey,
    String metricCode,
    String metricName,
    String currentValue,
    LocalDateTime firstTriggeredAt,
    LocalDateTime lastTriggeredAt,
    LocalDateTime acknowledgedAt,
    LocalDateTime recoveredAt,
    LocalDateTime closedAt,
    String detail
) {
}