package com.iot.aqua.simulator;

import com.iot.aqua.simulator.config.SimulatorProperties;
import com.iot.aqua.simulator.config.SimulatorPropertiesLoader;
import com.iot.aqua.simulator.model.DeviceCatalog;
import com.iot.aqua.simulator.mqtt.SimulatorMqttClient;

public class SimulatorApplication {

    public static void main(String[] args) throws Exception {
        DeviceModel model = DeviceModel.defaultModel();
        SimulatorProperties properties = SimulatorPropertiesLoader.load();
        System.out.println("Aquaculture simulator bootstrap complete");
        System.out.println("Areas: " + model.areaCount());
        System.out.println("Ponds: " + model.pondCount());
        System.out.println("Devices: " + model.totalDeviceCount());
        System.out.println("Telemetry interval seconds: " + model.telemetryIntervalSeconds());
        System.out.println("Heartbeat interval seconds: " + model.heartbeatIntervalSeconds());
        System.out.println("MQTT broker: " + properties.brokerUrl());

        new SimulatorMqttClient(properties, DeviceCatalog.createDefaultCatalog()).start();
    }
}
