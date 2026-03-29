package com.iot.aqua;

import com.iot.aqua.config.AuthProperties;
import com.iot.aqua.config.MqttProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({AuthProperties.class, MqttProperties.class})
public class AquacultureBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(AquacultureBackendApplication.class, args);
    }
}
