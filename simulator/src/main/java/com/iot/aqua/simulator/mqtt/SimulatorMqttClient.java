package com.iot.aqua.simulator.mqtt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.aqua.simulator.config.SimulatorProperties;
import com.iot.aqua.simulator.model.SimulatedDevice;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttMessage;

public class SimulatorMqttClient {

    private final SimulatorProperties properties;
    private final List<SimulatedDevice> devices;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Random random = new Random();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    public SimulatorMqttClient(SimulatorProperties properties, List<SimulatedDevice> devices) {
        this.properties = properties;
        this.devices = devices;
    }

    public void start() throws Exception {
        MqttClient client = new MqttClient(properties.brokerUrl(), properties.clientId());
        MqttConnectOptions options = new MqttConnectOptions();
        options.setAutomaticReconnect(true);
        options.setCleanSession(true);
        client.setCallback(new SimulatorCommandCallback(client));
        client.connect(options);

        for (SimulatedDevice device : devices) {
            client.subscribe(MqttTopics.command(device.deviceKey()), properties.qos());
        }

        scheduler.scheduleAtFixedRate(() -> publishTelemetry(client), 3, properties.telemetryIntervalSeconds(), TimeUnit.SECONDS);
        scheduler.scheduleAtFixedRate(() -> publishHeartbeat(client), 5, properties.heartbeatIntervalSeconds(), TimeUnit.SECONDS);
    }

    private void publishTelemetry(MqttClient client) {
        devices.stream()
            .filter(device -> "SENSOR".equals(device.deviceType()))
            .forEach(device -> publish(client, MqttTopics.telemetry(device.deviceKey()), telemetryPayload(device)));
    }

    private void publishHeartbeat(MqttClient client) {
        devices.forEach(device -> publish(client, MqttTopics.heartbeat(device.deviceKey()), heartbeatPayload(device)));
    }

    private void publish(MqttClient client, String topic, Map<String, Object> payload) {
        try {
            byte[] bytes = objectMapper.writeValueAsBytes(payload);
            MqttMessage message = new MqttMessage(bytes);
            message.setQos(properties.qos());
            client.publish(topic, message);
        } catch (Exception exception) {
            System.err.println("Publish failed: " + topic + " -> " + exception.getMessage());
        }
    }

    private Map<String, Object> telemetryPayload(SimulatedDevice device) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("traceId", "trace-" + System.nanoTime());
        payload.put("deviceKey", device.deviceKey());
        payload.put("deviceName", device.deviceName());
        payload.put("areaCode", device.areaCode());
        payload.put("pondCode", device.pondCode());
        payload.put("metricCode", device.functionCode());
        payload.put("metricName", device.functionCode());
        payload.put("metricValue", switch (device.functionCode()) {
            case "DISSOLVED_OXYGEN" -> 5.5 + random.nextDouble() * 2;
            case "PH" -> 7.0 + random.nextDouble() * 0.8;
            case "WATER_TEMPERATURE" -> 24 + random.nextDouble() * 5;
            default -> random.nextDouble() * 10;
        });
        payload.put("metricUnit", switch (device.functionCode()) {
            case "DISSOLVED_OXYGEN" -> "mg/L";
            case "PH" -> "pH";
            case "WATER_TEMPERATURE" -> "℃";
            default -> "";
        });
        payload.put("quality", "GOOD");
        payload.put("collectedAt", OffsetDateTime.now().toString());
        return payload;
    }

    private Map<String, Object> heartbeatPayload(SimulatedDevice device) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("traceId", "trace-" + System.nanoTime());
        payload.put("deviceKey", device.deviceKey());
        payload.put("deviceType", device.deviceType());
        payload.put("onlineStatus", "ONLINE");
        payload.put("reportedAt", OffsetDateTime.now().toString());
        return payload;
    }

    private final class SimulatorCommandCallback implements MqttCallback {

        private final MqttClient client;

        private SimulatorCommandCallback(MqttClient client) {
            this.client = client;
        }

        @Override
        public void connectionLost(Throwable cause) {
            System.err.println("MQTT connection lost: " + cause.getMessage());
        }

        @Override
        public void messageArrived(String topic, MqttMessage message) throws Exception {
            String deviceKey = topic.split("/")[1];
            Map<?, ?> command = objectMapper.readValue(new String(message.getPayload(), StandardCharsets.UTF_8), Map.class);
            Map<String, Object> payload = new HashMap<>();
            Object traceId = command.containsKey("traceId") ? command.get("traceId") : "trace-" + System.nanoTime();
            Object commandId = command.containsKey("commandId") ? command.get("commandId") : "cmd-" + System.nanoTime();
            payload.put("traceId", String.valueOf(traceId));
            payload.put("commandId", String.valueOf(commandId));
            payload.put("deviceKey", deviceKey);
            payload.put("success", true);
            payload.put("resultCode", "SUCCESS");
            payload.put("resultMessage", "command executed");
            payload.put("reportedAt", OffsetDateTime.now().toString());
            publish(client, MqttTopics.commandReply(deviceKey), payload);
        }

        @Override
        public void deliveryComplete(IMqttDeliveryToken token) {
        }
    }
}
