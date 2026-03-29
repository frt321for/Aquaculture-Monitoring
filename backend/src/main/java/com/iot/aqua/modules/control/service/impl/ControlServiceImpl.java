package com.iot.aqua.modules.control.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iot.aqua.common.api.PageResponse;
import com.iot.aqua.modules.control.service.ControlService;
import com.iot.aqua.modules.control.web.command.SendCommandRequest;
import com.iot.aqua.modules.control.web.view.SendCommandResponse;
import com.iot.aqua.modules.system.entity.AuditLogEntity;
import com.iot.aqua.modules.system.service.AuditLogService;
import com.iot.aqua.modules.runtime.entity.CommandLogEntity;
import com.iot.aqua.modules.runtime.mapper.CommandLogMapper;
import com.iot.aqua.modules.runtime.mqtt.BackendMqttIngestionRunner;
import com.iot.aqua.modules.runtime.web.view.ScreenControlView;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ControlServiceImpl implements ControlService {

    private final BackendMqttIngestionRunner backendMqttIngestionRunner;
    private final CommandLogMapper commandLogMapper;
    private final AuditLogService auditLogService;

    @Override
    public SendCommandResponse sendCommand(SendCommandRequest request) {
        String commandId = "cmd-" + UUID.randomUUID();
        String traceId = "trace-" + UUID.randomUUID();
        backendMqttIngestionRunner.publishCommand(request.deviceKey(), commandId, request.commandCode(), traceId);
        AuditLogEntity auditLog = new AuditLogEntity();
        auditLog.setTraceId(traceId);
        auditLog.setActionCode("CONTROL_SEND");
        auditLog.setActionName("下发控制命令");
        auditLog.setOperatorName("系统管理员");
        auditLog.setTargetType("DEVICE");
        auditLog.setTargetId(request.deviceKey());
        auditLog.setSuccess(1);
        auditLog.setDetail("commandId=" + commandId + ", commandCode=" + request.commandCode());
        auditLogService.save(auditLog);
        return new SendCommandResponse(commandId, traceId, "SENT");
    }

    @Override
    public PageResponse<ScreenControlView> pageLogs(long pageNo, long pageSize) {
        Page<CommandLogEntity> page = new Page<>(pageNo <= 0 ? 1 : pageNo, pageSize <= 0 ? 10 : pageSize);
        Page<CommandLogEntity> result = commandLogMapper.selectPage(page, new LambdaQueryWrapper<CommandLogEntity>()
            .orderByDesc(CommandLogEntity::getReportedAt));
        return new PageResponse<>(
            result.getRecords().stream().map(log -> new ScreenControlView(
                log.getDeviceKey() + " / " + log.getResultCode(),
                log.getCommandId() + " / " + log.getResultMessage()
            )).toList(),
            result.getTotal(),
            result.getCurrent(),
            result.getSize()
        );
    }
}
