package com.iot.aqua.modules.system.service.impl;

import com.iot.aqua.modules.system.entity.AuditLogEntity;
import com.iot.aqua.modules.system.mapper.AuditLogMapper;
import com.iot.aqua.modules.system.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogMapper auditLogMapper;

    @Override
    public void save(AuditLogEntity entity) {
        auditLogMapper.insert(entity);
    }
}
