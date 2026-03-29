package com.iot.aqua.modules.masterdata.web.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateDeviceCommand(
    @NotBlank(message = "设备标识不能为空") String deviceKey,
    @NotBlank(message = "设备名称不能为空") String deviceName,
    @NotNull(message = "所属池塘不能为空") Long pondId,
    @NotNull(message = "所属区域不能为空") Long areaId,
    @NotBlank(message = "设备类型不能为空") String deviceType,
    @NotBlank(message = "功能编码不能为空") String functionCode,
    @NotBlank(message = "协议类型不能为空") String protocolType,
    @NotBlank(message = "在线状态不能为空") String onlineStatus,
    @NotBlank(message = "运行状态不能为空") String runningStatus,
    String remark
) {
}
