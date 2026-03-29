package com.iot.aqua.modules.runtime.mqtt;

public final class MqttTopics {

    private MqttTopics() {
    }

    public static final String TELEMETRY_PATTERN = "aqua/+/telemetry";
    public static final String HEARTBEAT_PATTERN = "aqua/+/heartbeat";
    public static final String COMMAND_REPLY_PATTERN = "aqua/+/command-reply";
}
