CREATE TABLE IF NOT EXISTS rule_threshold (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    rule_code VARCHAR(64) NOT NULL,
    rule_name VARCHAR(128) NOT NULL,
    metric_code VARCHAR(64) NOT NULL,
    operator_code VARCHAR(16) NOT NULL,
    threshold_value DECIMAL(12,4) NOT NULL,
    duration_seconds INT NOT NULL,
    cooldown_seconds INT NOT NULL,
    action_command VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    remark VARCHAR(255) NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_rule_threshold_code (rule_code)
);

INSERT INTO rule_threshold (rule_code, rule_name, metric_code, operator_code, threshold_value, duration_seconds, cooldown_seconds, action_command, status, remark)
VALUES
    ('RULE-DO-LOW', '溶氧过低联动增氧', 'DISSOLVED_OXYGEN', 'LT', 6.0000, 60, 300, 'START', 'ENABLED', '默认规则样例'),
    ('RULE-TEMP-HIGH', '水温过高预警', 'WATER_TEMPERATURE', 'GT', 28.0000, 120, 300, 'READ', 'ENABLED', '默认规则样例'),
    ('RULE-PH-HIGH', 'PH 偏高预警', 'PH', 'GT', 8.5000, 120, 300, 'READ', 'ENABLED', '默认规则样例')
ON DUPLICATE KEY UPDATE rule_name = VALUES(rule_name);
