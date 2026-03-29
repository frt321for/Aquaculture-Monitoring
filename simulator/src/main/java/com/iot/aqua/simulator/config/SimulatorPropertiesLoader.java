package com.iot.aqua.simulator.config;

import java.io.InputStream;
import java.util.Map;
import org.yaml.snakeyaml.Yaml;

public final class SimulatorPropertiesLoader {

    private SimulatorPropertiesLoader() {
    }

    @SuppressWarnings("unchecked")
    public static SimulatorProperties load() {
        try (InputStream inputStream = SimulatorPropertiesLoader.class.getClassLoader().getResourceAsStream("application.yml")) {
            if (inputStream == null) {
                throw new IllegalStateException("缺少 simulator application.yml");
            }
            Map<String, Object> root = new Yaml().load(inputStream);
            Map<String, Object> simulator = (Map<String, Object>) root.get("simulator");
            Map<String, Object> mqtt = (Map<String, Object>) simulator.get("mqtt");
            return new SimulatorProperties(
                String.valueOf(mqtt.get("broker-url")),
                String.valueOf(mqtt.get("client-id")),
                Integer.parseInt(String.valueOf(mqtt.get("qos"))),
                Long.parseLong(String.valueOf(simulator.get("telemetry-interval-seconds"))),
                Long.parseLong(String.valueOf(simulator.get("heartbeat-interval-seconds")))
            );
        } catch (Exception exception) {
            throw new IllegalStateException("加载模拟器配置失败", exception);
        }
    }
}
