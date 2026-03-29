CREATE TABLE IF NOT EXISTS rt_telemetry_snapshot (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    device_key VARCHAR(64) NOT NULL,
    metric_code VARCHAR(64) NOT NULL,
    metric_name VARCHAR(128) NOT NULL,
    metric_value DECIMAL(12,4) NOT NULL,
    metric_unit VARCHAR(32) NULL,
    quality VARCHAR(32) NULL,
    area_code VARCHAR(64) NOT NULL,
    pond_code VARCHAR(64) NOT NULL,
    collected_at DATETIME NOT NULL,
    trace_id VARCHAR(128) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_rt_snapshot_device_metric (device_key, metric_code)
);

CREATE TABLE IF NOT EXISTS rt_telemetry_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    device_key VARCHAR(64) NOT NULL,
    metric_code VARCHAR(64) NOT NULL,
    metric_name VARCHAR(128) NOT NULL,
    metric_value DECIMAL(12,4) NOT NULL,
    metric_unit VARCHAR(32) NULL,
    quality VARCHAR(32) NULL,
    area_code VARCHAR(64) NOT NULL,
    pond_code VARCHAR(64) NOT NULL,
    collected_at DATETIME NOT NULL,
    trace_id VARCHAR(128) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_rt_record_device_metric_time (device_key, metric_code, collected_at),
    KEY idx_rt_record_area_pond_time (area_code, pond_code, collected_at)
);

CREATE TABLE IF NOT EXISTS rt_command_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    command_id VARCHAR(128) NOT NULL,
    device_key VARCHAR(64) NOT NULL,
    success TINYINT NOT NULL,
    result_code VARCHAR(64) NOT NULL,
    result_message VARCHAR(255) NULL,
    reported_at DATETIME NOT NULL,
    trace_id VARCHAR(128) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_rt_command_log_device_time (device_key, reported_at),
    KEY idx_rt_command_log_command_id (command_id)
);
