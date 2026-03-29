package com.iot.aqua;

import com.iot.aqua.config.AuthProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AuthProperties.class)
public class AquacultureBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(AquacultureBackendApplication.class, args);
    }
}
