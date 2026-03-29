package com.iot.aqua.simulator.mqtt;

public final class MqttTopics {

    private MqttTopics() {
    }

    public static String telemetry(String deviceKey) {
        return "aqua/%s/telemetry".formatted(deviceKey);
    }

    public static String heartbeat(String deviceKey) {
        return "aqua/%s/heartbeat".formatted(deviceKey);
    }

    public static String command(String deviceKey) {
        return "aqua/%s/command".formatted(deviceKey);
    }

    public static String commandReply(String deviceKey) {
        return "aqua/%s/command-reply".formatted(deviceKey);
    }
}
