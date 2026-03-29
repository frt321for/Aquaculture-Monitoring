package com.iot.aqua.simulator.config;

public record SimulatorProperties(
    String brokerUrl,
    String clientId,
    int qos,
    long telemetryIntervalSeconds,
    long heartbeatIntervalSeconds
) {
}
