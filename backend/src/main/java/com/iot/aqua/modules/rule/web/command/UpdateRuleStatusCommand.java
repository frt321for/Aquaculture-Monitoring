package com.iot.aqua.modules.rule.web.command;

import jakarta.validation.constraints.NotBlank;

public record UpdateRuleStatusCommand(
    @NotBlank(message = "状态不能为空") String status
) {
}