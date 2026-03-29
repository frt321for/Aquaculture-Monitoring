package com.iot.aqua.modules.runtime.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iot.aqua.modules.masterdata.entity.DeviceEntity;
import com.iot.aqua.modules.masterdata.mapper.DeviceMapper;
import com.iot.aqua.modules.runtime.entity.CommandLogEntity;
import com.iot.aqua.modules.runtime.entity.TelemetryRecordEntity;
import com.iot.aqua.modules.runtime.entity.TelemetrySnapshotEntity;
import com.iot.aqua.modules.runtime.mapper.CommandLogMapper;
import com.iot.aqua.modules.runtime.mapper.TelemetryRecordMapper;
import com.iot.aqua.modules.runtime.mapper.TelemetrySnapshotMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RuntimeIngestionService {

    private final TelemetrySnapshotMapper telemetrySnapshotMapper;
    private final TelemetryRecordMapper telemetryRecordMapper;
    private final CommandLogMapper commandLogMapper;
    private final DeviceMapper deviceMapper;
    private final AlertLifecycleService alertLifecycleService;

    @Transactional
    public void handleTelemetry(Map<String, Object> payload) {
        TelemetryRecordEntity record = new TelemetryRecordEntity();
        record.setDeviceKey(stringValue(payload.get("deviceKey")));
        record.setMetricCode(stringValue(payload.get("metricCode")));
        record.setMetricName(stringValue(payload.get("metricName")));
        record.setMetricValue(decimalValue(payload.get("metricValue")));
        record.setMetricUnit(stringValue(payload.get("metricUnit")));
        record.setQuality(stringValue(payload.get("quality")));
        record.setAreaCode(stringValue(payload.get("areaCode")));
        record.setPondCode(stringValue(payload.get("pondCode")));
        record.setCollectedAt(dateTimeValue(payload.get("collectedAt")));
        record.setTraceId(stringValue(payload.get("traceId")));
        telemetryRecordMapper.insert(record);

        TelemetrySnapshotEntity snapshot = telemetrySnapshotMapper.selectOne(new LambdaQueryWrapper<TelemetrySnapshotEntity>()
            .eq(TelemetrySnapshotEntity::getDeviceKey, record.getDeviceKey())
            .eq(TelemetrySnapshotEntity::getMetricCode, record.getMetricCode()));
        if (snapshot == null) {
            snapshot = new TelemetrySnapshotEntity();
            snapshot.setDeviceKey(record.getDeviceKey());
            snapshot.setMetricCode(record.getMetricCode());
        }
        snapshot.setMetricName(record.getMetricName());
        snapshot.setMetricValue(record.getMetricValue());
        snapshot.setMetricUnit(record.getMetricUnit());
        snapshot.setQuality(record.getQuality());
        snapshot.setAreaCode(record.getAreaCode());
        snapshot.setPondCode(record.getPondCode());
        snapshot.setCollectedAt(record.getCollectedAt());
        snapshot.setTraceId(record.getTraceId());
        if (snapshot.getId() == null) {
            telemetrySnapshotMapper.insert(snapshot);
        } else {
            telemetrySnapshotMapper.updateById(snapshot);
        }
        alertLifecycleService.evaluateTelemetry(snapshot);
    }

    @Transactional
    public void handleHeartbeat(Map<String, Object> payload) {
        String deviceKey = stringValue(payload.get("deviceKey"));
        DeviceEntity device = deviceMapper.selectOne(new LambdaQueryWrapper<DeviceEntity>()
            .eq(DeviceEntity::getDeviceKey, deviceKey)
            .eq(DeviceEntity::getDeleted, 0));
        if (device != null) {
            device.setOnlineStatus(stringValue(payload.get("onlineStatus")));
            device.setLastHeartbeatAt(dateTimeValue(payload.get("reportedAt")));
            deviceMapper.updateById(device);
            alertLifecycleService.evaluateDeviceHeartbeat(device, device.getLastHeartbeatAt());
        }
    }

    @Transactional
    public void handleCommandReply(Map<String, Object> payload) {
        CommandLogEntity commandLog = new CommandLogEntity();
        commandLog.setCommandId(stringValue(payload.get("commandId")));
        commandLog.setDeviceKey(stringValue(payload.get("deviceKey")));
        commandLog.setSuccess(booleanValue(payload.get("success")) ? 1 : 0);
        commandLog.setResultCode(stringValue(payload.get("resultCode")));
        commandLog.setResultMessage(stringValue(payload.get("resultMessage")));
        commandLog.setReportedAt(dateTimeValue(payload.get("reportedAt")));
        commandLog.setTraceId(stringValue(payload.get("traceId")));
        commandLogMapper.insert(commandLog);
    }

    private String stringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private BigDecimal decimalValue(Object value) {
        return value == null ? BigDecimal.ZERO : new BigDecimal(String.valueOf(value));
    }

    private LocalDateTime dateTimeValue(Object value) {
        if (value == null) {
            return LocalDateTime.now();
        }
        return OffsetDateTime.parse(String.valueOf(value)).toLocalDateTime();
    }

    private boolean booleanValue(Object value) {
        return value != null && Boolean.parseBoolean(String.valueOf(value));
    }
}