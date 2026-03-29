package com.iot.aqua.modules.control.web.command;

import jakarta.validation.constraints.NotBlank;

public record SendCommandRequest(
    @NotBlank(message = "设备标识不能为空") String deviceKey,
    @NotBlank(message = "命令编码不能为空") String commandCode
) {
}
