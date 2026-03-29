CREATE TABLE IF NOT EXISTS md_area (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    area_code VARCHAR(64) NOT NULL,
    area_name VARCHAR(128) NOT NULL,
    area_manager VARCHAR(64) NULL,
    contact_phone VARCHAR(32) NULL,
    status VARCHAR(32) NOT NULL,
    remark VARCHAR(255) NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_md_area_code (area_code)
);

INSERT INTO md_area (area_code, area_name, area_manager, contact_phone, status, remark)
VALUES
    ('AREA-01', '一区', '张三', '13800000001', 'ENABLED', '默认区域样例'),
    ('AREA-02', '二区', '李四', '13800000002', 'ENABLED', '默认区域样例'),
    ('AREA-03', '三区', '王五', '13800000003', 'ENABLED', '默认区域样例')
ON DUPLICATE KEY UPDATE area_name = VALUES(area_name);
