package com.iot.aqua.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "mqtt")
public record MqttProperties(String brokerUrl, String clientId, int qos) {
}
