package com.iot.aqua.simulator;

public record DeviceModel(
    int areaCount,
    int pondsPerArea,
    int sensorsPerPond,
    int actuatorsPerPond,
    int telemetryIntervalSeconds,
    int heartbeatIntervalSeconds
) {

    public static DeviceModel defaultModel() {
        return new DeviceModel(3, 2, 3, 3, 10, 30);
    }

    public int pondCount() {
        return areaCount * pondsPerArea;
    }

    public int totalDeviceCount() {
        return pondCount() * (sensorsPerPond + actuatorsPerPond);
    }
}
