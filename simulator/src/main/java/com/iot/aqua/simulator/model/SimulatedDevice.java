package com.iot.aqua.simulator.model;

public record SimulatedDevice(
    String areaCode,
    String pondCode,
    String deviceKey,
    String deviceName,
    String deviceType,
    String functionCode
) {
}
