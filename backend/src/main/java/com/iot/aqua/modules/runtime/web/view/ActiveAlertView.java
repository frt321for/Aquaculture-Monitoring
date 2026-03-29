package com.iot.aqua.modules.runtime.web.view;

import java.time.LocalDateTime;

public record ActiveAlertView(
    String alertTitle,
    String alertLevel,
    String areaCode,
    String pondCode,
    String deviceKey,
    String metricCode,
    String metricName,
    String currentValue,
    LocalDateTime collectedAt
) {
}
