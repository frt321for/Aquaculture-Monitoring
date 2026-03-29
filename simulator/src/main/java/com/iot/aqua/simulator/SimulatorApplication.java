package com.iot.aqua.simulator;

public class SimulatorApplication {

    public static void main(String[] args) {
        DeviceModel model = DeviceModel.defaultModel();
        System.out.println("Aquaculture simulator bootstrap complete");
        System.out.println("Areas: " + model.areaCount());
        System.out.println("Ponds: " + model.pondCount());
        System.out.println("Devices: " + model.totalDeviceCount());
        System.out.println("Telemetry interval seconds: " + model.telemetryIntervalSeconds());
        System.out.println("Heartbeat interval seconds: " + model.heartbeatIntervalSeconds());
    }
}
