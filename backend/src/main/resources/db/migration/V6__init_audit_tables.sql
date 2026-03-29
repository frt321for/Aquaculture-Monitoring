CREATE TABLE IF NOT EXISTS sys_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    permission_code VARCHAR(128) NOT NULL,
    permission_name VARCHAR(128) NOT NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_sys_permission_code (permission_code)
);

CREATE TABLE IF NOT EXISTS sys_role_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_sys_role_permission (role_id, permission_id)
);

CREATE TABLE IF NOT EXISTS sys_audit_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    trace_id VARCHAR(128) NULL,
    action_code VARCHAR(64) NOT NULL,
    action_name VARCHAR(128) NOT NULL,
    operator_id BIGINT NULL,
    operator_name VARCHAR(128) NULL,
    target_type VARCHAR(64) NOT NULL,
    target_id VARCHAR(128) NULL,
    success TINYINT NOT NULL,
    detail VARCHAR(512) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_sys_audit_log_action_time (action_code, created_at),
    KEY idx_sys_audit_log_operator_time (operator_id, created_at)
);

INSERT INTO sys_permission (permission_code, permission_name)
VALUES
    ('dashboard:view', '查看首页总览'),
    ('area:manage', '区域管理'),
    ('pond:manage', '养殖池管理'),
    ('device:manage', '设备管理'),
    ('telemetry:view', '实时数据查看'),
    ('control:execute', '手动控制执行'),
    ('rule:manage', '规则管理'),
    ('alert:view', '告警中心查看'),
    ('audit:view', '审计日志查看'),
    ('user:manage', '用户管理'),
    ('role:manage', '角色权限管理'),
    ('system:manage', '系统配置管理')
ON DUPLICATE KEY UPDATE permission_name = VALUES(permission_name);

INSERT INTO sys_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM sys_role r
JOIN sys_permission p ON 1 = 1
WHERE r.role_code = 'PLATFORM_ADMIN'
ON DUPLICATE KEY UPDATE permission_id = VALUES(permission_id);
