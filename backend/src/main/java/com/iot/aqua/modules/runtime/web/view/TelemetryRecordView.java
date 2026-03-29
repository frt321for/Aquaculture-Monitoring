package com.iot.aqua.modules.runtime.web.view;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TelemetryRecordView(
    String deviceKey,
    String metricCode,
    String metricName,
    BigDecimal metricValue,
    String metricUnit,
    String quality,
    String areaCode,
    String pondCode,
    LocalDateTime collectedAt
) {
}
