package com.iot.aqua.modules.runtime.mqtt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.aqua.config.MqttProperties;
import com.iot.aqua.modules.runtime.service.RuntimeIngestionService;
import jakarta.annotation.PreDestroy;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class BackendMqttIngestionRunner implements ApplicationRunner, MqttCallback {

    private final MqttProperties mqttProperties;
    private final RuntimeIngestionService runtimeIngestionService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private MqttClient mqttClient;

    public BackendMqttIngestionRunner(MqttProperties mqttProperties, RuntimeIngestionService runtimeIngestionService) {
        this.mqttProperties = mqttProperties;
        this.runtimeIngestionService = runtimeIngestionService;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        mqttClient = new MqttClient(mqttProperties.brokerUrl(), mqttProperties.clientId(), new MemoryPersistence());
        MqttConnectOptions options = new MqttConnectOptions();
        options.setAutomaticReconnect(true);
        options.setCleanSession(true);
        mqttClient.setCallback(this);
        mqttClient.connect(options);
        mqttClient.subscribe(MqttTopics.TELEMETRY_PATTERN, mqttProperties.qos());
        mqttClient.subscribe(MqttTopics.HEARTBEAT_PATTERN, mqttProperties.qos());
        mqttClient.subscribe(MqttTopics.COMMAND_REPLY_PATTERN, mqttProperties.qos());
    }

    @Override
    public void connectionLost(Throwable cause) {
        System.err.println("Backend MQTT connection lost: " + cause.getMessage());
    }

    @SuppressWarnings("unchecked")
    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        Map<String, Object> payload = objectMapper.readValue(new String(message.getPayload(), StandardCharsets.UTF_8), Map.class);
        if (topic.endsWith("/telemetry")) {
            runtimeIngestionService.handleTelemetry(payload);
        } else if (topic.endsWith("/heartbeat")) {
            runtimeIngestionService.handleHeartbeat(payload);
        } else if (topic.endsWith("/command-reply")) {
            runtimeIngestionService.handleCommandReply(payload);
        }
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
    }

    public void publishCommand(String deviceKey, String commandId, String commandCode, String traceId) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("deviceKey", deviceKey);
            payload.put("commandId", commandId);
            payload.put("commandCode", commandCode);
            payload.put("traceId", traceId);
            byte[] bytes = objectMapper.writeValueAsBytes(payload);
            MqttMessage mqttMessage = new MqttMessage(bytes);
            mqttMessage.setQos(mqttProperties.qos());
            mqttClient.publish("aqua/%s/command".formatted(deviceKey), mqttMessage);
        } catch (Exception exception) {
            throw new IllegalStateException("命令下发失败", exception);
        }
    }

    @PreDestroy
    public void destroy() throws Exception {
        if (mqttClient != null && mqttClient.isConnected()) {
            mqttClient.disconnect();
        }
        if (mqttClient != null) {
            mqttClient.close();
        }
    }
}
