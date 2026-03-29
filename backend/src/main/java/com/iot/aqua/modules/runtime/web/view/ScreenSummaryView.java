package com.iot.aqua.modules.runtime.web.view;

public record ScreenSummaryView(
    long onlineDeviceCount,
    long offlineDeviceCount,
    long activeAlertCount,
    String telemetryFrequency,
    long areaCount,
    long pondCount,
    long deviceCount
) {
}
