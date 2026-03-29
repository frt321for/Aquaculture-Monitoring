package com.iot.aqua.modules.rule.web.view;

import java.math.BigDecimal;

public record RuleThresholdView(
    Long id,
    String ruleCode,
    String ruleName,
    String metricCode,
    String operatorCode,
    BigDecimal thresholdValue,
    Integer durationSeconds,
    Integer cooldownSeconds,
    String actionCommand,
    String status,
    String remark
) {
}
