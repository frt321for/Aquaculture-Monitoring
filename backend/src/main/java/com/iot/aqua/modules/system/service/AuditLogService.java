package com.iot.aqua.modules.system.service;

import com.iot.aqua.modules.system.entity.AuditLogEntity;

public interface AuditLogService {

    void save(AuditLogEntity entity);
}
