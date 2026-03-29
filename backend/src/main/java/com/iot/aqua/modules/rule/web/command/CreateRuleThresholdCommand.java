package com.iot.aqua.modules.rule.web.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreateRuleThresholdCommand(
    @NotBlank(message = "规则编码不能为空") String ruleCode,
    @NotBlank(message = "规则名称不能为空") String ruleName,
    @NotBlank(message = "指标编码不能为空") String metricCode,
    @NotBlank(message = "比较符不能为空") String operatorCode,
    @NotNull(message = "阈值不能为空") BigDecimal thresholdValue,
    @NotNull(message = "持续时长不能为空") Integer durationSeconds,
    @NotNull(message = "冷却时长不能为空") Integer cooldownSeconds,
    @NotBlank(message = "动作命令不能为空") String actionCommand,
    @NotBlank(message = "状态不能为空") String status,
    String remark
) {
}
