package com.iot.aqua.modules.masterdata.web.view;

import java.time.LocalDateTime;

public record DeviceView(
    Long id,
    String deviceKey,
    String deviceName,
    Long areaId,
    String areaName,
    Long pondId,
    String pondName,
    String deviceType,
    String functionCode,
    String protocolType,
    String onlineStatus,
    String runningStatus,
    LocalDateTime lastHeartbeatAt,
    String remark
) {
}
