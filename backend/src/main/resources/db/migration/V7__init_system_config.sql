CREATE TABLE IF NOT EXISTS sys_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(128) NOT NULL,
    config_name VARCHAR(128) NOT NULL,
    config_value VARCHAR(255) NOT NULL,
    config_group VARCHAR(64) NOT NULL,
    remark VARCHAR(255) NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_sys_config_key (config_key)
);

INSERT INTO sys_config (config_key, config_name, config_value, config_group, remark)
VALUES
    ('platform.telemetry.interval.seconds', '遥测周期', '10', 'SIMULATOR', '模拟器遥测上报周期'),
    ('platform.heartbeat.interval.seconds', '心跳周期', '30', 'SIMULATOR', '模拟器心跳上报周期'),
    ('platform.alert.oxygen.threshold', '溶氧告警阈值', '6.0', 'ALERT', '低于该值触发预警'),
    ('platform.alert.temperature.threshold', '水温告警阈值', '28.0', 'ALERT', '高于该值触发预警')
ON DUPLICATE KEY UPDATE config_name = VALUES(config_name), config_value = VALUES(config_value);
