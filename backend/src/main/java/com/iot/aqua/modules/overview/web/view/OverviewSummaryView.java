package com.iot.aqua.modules.overview.web.view;

public record OverviewSummaryView(
    long areaCount,
    long pondCount,
    long deviceCount,
    long onlineDeviceCount,
    long offlineDeviceCount,
    long sensorCount,
    long actuatorCount
) {
}
