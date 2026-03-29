CREATE TABLE IF NOT EXISTS md_pond (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    pond_code VARCHAR(64) NOT NULL,
    pond_name VARCHAR(128) NOT NULL,
    area_id BIGINT NOT NULL,
    water_depth DECIMAL(6,2) NULL,
    area_size DECIMAL(10,2) NULL,
    status VARCHAR(32) NOT NULL,
    remark VARCHAR(255) NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_md_pond_code (pond_code),
    KEY idx_md_pond_area_id (area_id)
);

CREATE TABLE IF NOT EXISTS md_device (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    device_key VARCHAR(64) NOT NULL,
    device_name VARCHAR(128) NOT NULL,
    pond_id BIGINT NOT NULL,
    area_id BIGINT NOT NULL,
    device_type VARCHAR(32) NOT NULL,
    function_code VARCHAR(64) NOT NULL,
    protocol_type VARCHAR(32) NOT NULL,
    online_status VARCHAR(32) NOT NULL,
    running_status VARCHAR(32) NOT NULL,
    last_heartbeat_at DATETIME NULL,
    remark VARCHAR(255) NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_md_device_key (device_key),
    KEY idx_md_device_pond_id (pond_id),
    KEY idx_md_device_area_id (area_id)
);

INSERT INTO md_pond (pond_code, pond_name, area_id, water_depth, area_size, status, remark)
VALUES
    ('POND-01', '一区一号池', 1, 1.80, 500.00, 'ENABLED', '默认池塘样例'),
    ('POND-02', '一区二号池', 1, 1.60, 480.00, 'ENABLED', '默认池塘样例'),
    ('POND-03', '二区一号池', 2, 1.75, 510.00, 'ENABLED', '默认池塘样例'),
    ('POND-04', '二区二号池', 2, 1.70, 470.00, 'ENABLED', '默认池塘样例'),
    ('POND-05', '三区一号池', 3, 1.90, 530.00, 'ENABLED', '默认池塘样例'),
    ('POND-06', '三区二号池', 3, 1.85, 520.00, 'ENABLED', '默认池塘样例')
ON DUPLICATE KEY UPDATE pond_name = VALUES(pond_name);

INSERT INTO md_device (device_key, device_name, pond_id, area_id, device_type, function_code, protocol_type, online_status, running_status, last_heartbeat_at, remark)
VALUES
    ('DEV-DO-01', '一区一号池溶氧传感器', 1, 1, 'SENSOR', 'DISSOLVED_OXYGEN', 'MQTT', 'ONLINE', 'IDLE', NOW(), '默认设备样例'),
    ('DEV-PH-01', '一区一号池PH传感器', 1, 1, 'SENSOR', 'PH', 'MQTT', 'ONLINE', 'IDLE', NOW(), '默认设备样例'),
    ('DEV-TEMP-01', '一区一号池水温传感器', 1, 1, 'SENSOR', 'WATER_TEMPERATURE', 'MQTT', 'ONLINE', 'IDLE', NOW(), '默认设备样例'),
    ('DEV-AER-01', '一区一号池增氧机', 1, 1, 'ACTUATOR', 'AERATOR', 'MQTT', 'ONLINE', 'STOPPED', NOW(), '默认设备样例'),
    ('DEV-FEED-01', '一区一号池投饵机', 1, 1, 'ACTUATOR', 'FEEDER', 'MQTT', 'ONLINE', 'STOPPED', NOW(), '默认设备样例'),
    ('DEV-PUMP-01', '一区一号池水泵', 1, 1, 'ACTUATOR', 'WATER_PUMP', 'MQTT', 'OFFLINE', 'STOPPED', DATE_SUB(NOW(), INTERVAL 2 MINUTE), '默认设备样例')
ON DUPLICATE KEY UPDATE device_name = VALUES(device_name);
