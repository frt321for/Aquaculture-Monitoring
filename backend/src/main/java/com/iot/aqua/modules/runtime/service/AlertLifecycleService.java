package com.iot.aqua.modules.runtime.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iot.aqua.modules.masterdata.entity.DeviceEntity;
import com.iot.aqua.modules.rule.entity.RuleThresholdEntity;
import com.iot.aqua.modules.rule.mapper.RuleThresholdMapper;
import com.iot.aqua.modules.runtime.entity.AlertEventEntity;
import com.iot.aqua.modules.runtime.entity.AlertStateEntity;
import com.iot.aqua.modules.runtime.entity.TelemetrySnapshotEntity;
import com.iot.aqua.modules.runtime.mapper.AlertEventMapper;
import com.iot.aqua.modules.runtime.mapper.AlertStateMapper;
import com.iot.aqua.modules.system.entity.AuditLogEntity;
import com.iot.aqua.modules.system.service.AuditLogService;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AlertLifecycleService {

    private static final String STATUS_ACTIVE = "ACTIVE";
    private static final String STATUS_ACKNOWLEDGED = "ACKNOWLEDGED";
    private static final String STATUS_RECOVERED = "RECOVERED";
    private static final String STATUS_CLOSED = "CLOSED";
    private static final String SOURCE_RULE = "RULE";
    private static final String SOURCE_DEVICE_OFFLINE = "DEVICE_OFFLINE";

    private final RuleThresholdMapper ruleThresholdMapper;
    private final AlertStateMapper alertStateMapper;
    private final AlertEventMapper alertEventMapper;
    private final AuditLogService auditLogService;

    @Transactional
    public void evaluateTelemetry(TelemetrySnapshotEntity snapshot) {
        List<RuleThresholdEntity> rules = ruleThresholdMapper.selectList(new LambdaQueryWrapper<RuleThresholdEntity>()
            .eq(RuleThresholdEntity::getDeleted, 0)
            .eq(RuleThresholdEntity::getStatus, "ENABLED")
            .eq(RuleThresholdEntity::getMetricCode, snapshot.getMetricCode())
            .orderByAsc(RuleThresholdEntity::getId));
        for (RuleThresholdEntity rule : rules) {
            evaluateRule(rule, snapshot);
        }
    }

    @Transactional
    public void evaluateDeviceHeartbeat(DeviceEntity device, LocalDateTime occurredAt) {
        String stateKey = "OFFLINE:" + device.getDeviceKey();
        AlertStateEntity state = getOrCreateState(stateKey, SOURCE_DEVICE_OFFLINE, null, null, device.getDeviceKey(), device.getFunctionCode(),
            areaCode(device), pondCode(device));
        state.setAreaCode(areaCode(device));
        state.setPondCode(pondCode(device));

        if ("OFFLINE".equals(device.getOnlineStatus())) {
            state.setFirstBreachedAt(state.getFirstBreachedAt() == null ? occurredAt : state.getFirstBreachedAt());
            state.setLastBreachedAt(occurredAt);
            if (state.getActiveAlertId() == null) {
                AlertEventEntity alert = new AlertEventEntity();
                alert.setStateKey(stateKey);
                alert.setSourceType(SOURCE_DEVICE_OFFLINE);
                alert.setAlertTitle("设备离线");
                alert.setAlertLevel("ERROR");
                alert.setAreaCode(areaCode(device));
                alert.setPondCode(pondCode(device));
                alert.setDeviceKey(device.getDeviceKey());
                alert.setMetricCode(device.getFunctionCode());
                alert.setMetricName(device.getDeviceName());
                alert.setCurrentValue(device.getOnlineStatus());
                alert.setAlertStatus(STATUS_ACTIVE);
                alert.setFirstTriggeredAt(occurredAt);
                alert.setLastTriggeredAt(occurredAt);
                alert.setDetail(device.getDeviceName() + " 心跳丢失");
                alertEventMapper.insert(alert);
                state.setActiveAlertId(alert.getId());
                state.setActiveAlertStatus(STATUS_ACTIVE);
            } else {
                refreshAlert(state.getActiveAlertId(), device.getOnlineStatus(), occurredAt, device.getDeviceName() + " 仍处于离线状态");
            }
            saveState(state);
            return;
        }

        recoverStateAlert(state, occurredAt, device.getOnlineStatus(), "设备心跳恢复");
    }

    @Transactional
    public void acknowledge(Long id) {
        AlertEventEntity event = getAlert(id);
        if (!STATUS_ACTIVE.equals(event.getAlertStatus())) {
            throw new IllegalArgumentException("只有 ACTIVE 告警可以确认");
        }
        LocalDateTime now = LocalDateTime.now();
        event.setAlertStatus(STATUS_ACKNOWLEDGED);
        event.setAcknowledgedAt(now);
        event.setLastTriggeredAt(now);
        alertEventMapper.updateById(event);
        AlertStateEntity state = findState(event.getStateKey());
        if (state != null && id.equals(state.getActiveAlertId())) {
            state.setActiveAlertStatus(STATUS_ACKNOWLEDGED);
            saveState(state);
        }
        audit("ALERT_ACK", "确认告警", "ALERT", String.valueOf(id), "status=ACKNOWLEDGED");
    }

    @Transactional
    public void close(Long id) {
        AlertEventEntity event = getAlert(id);
        LocalDateTime now = LocalDateTime.now();
        event.setAlertStatus(STATUS_CLOSED);
        event.setClosedAt(now);
        event.setLastTriggeredAt(now);
        alertEventMapper.updateById(event);

        AlertStateEntity state = findState(event.getStateKey());
        if (state != null && id.equals(state.getActiveAlertId())) {
            state.setActiveAlertId(null);
            state.setActiveAlertStatus(null);
            state.setFirstBreachedAt(null);
            state.setLastBreachedAt(null);
            if (event.getRuleId() != null) {
                RuleThresholdEntity rule = ruleThresholdMapper.selectById(event.getRuleId());
                if (rule != null) {
                    state.setCooldownUntil(now.plusSeconds(rule.getCooldownSeconds()));
                }
            }
            saveState(state);
        }
        audit("ALERT_CLOSE", "关闭告警", "ALERT", String.valueOf(id), "status=CLOSED");
    }

    private void evaluateRule(RuleThresholdEntity rule, TelemetrySnapshotEntity snapshot) {
        LocalDateTime occurredAt = snapshot.getCollectedAt();
        String stateKey = "RULE:" + rule.getId() + ':' + snapshot.getDeviceKey() + ':' + snapshot.getMetricCode();
        AlertStateEntity state = getOrCreateState(stateKey, SOURCE_RULE, rule.getId(), rule.getRuleCode(), snapshot.getDeviceKey(),
            snapshot.getMetricCode(), snapshot.getAreaCode(), snapshot.getPondCode());
        state.setAreaCode(snapshot.getAreaCode());
        state.setPondCode(snapshot.getPondCode());

        if (!matches(rule.getOperatorCode(), snapshot.getMetricValue(), rule.getThresholdValue())) {
            recoverStateAlert(state, occurredAt, formatCurrentValue(snapshot), "规则条件恢复");
            return;
        }

        if (state.getCooldownUntil() != null && occurredAt.isBefore(state.getCooldownUntil()) && state.getActiveAlertId() == null) {
            state.setFirstBreachedAt(null);
            state.setLastBreachedAt(null);
            saveState(state);
            return;
        }

        state.setFirstBreachedAt(state.getFirstBreachedAt() == null ? occurredAt : state.getFirstBreachedAt());
        state.setLastBreachedAt(occurredAt);

        if (state.getActiveAlertId() == null) {
            long breachedSeconds = Duration.between(state.getFirstBreachedAt(), occurredAt).getSeconds();
            if (breachedSeconds >= rule.getDurationSeconds()) {
                AlertEventEntity alert = new AlertEventEntity();
                alert.setStateKey(stateKey);
                alert.setRuleId(rule.getId());
                alert.setRuleCode(rule.getRuleCode());
                alert.setAlertTitle(rule.getRuleName());
                alert.setAlertLevel(resolveLevel(rule));
                alert.setSourceType(SOURCE_RULE);
                alert.setAreaCode(snapshot.getAreaCode());
                alert.setPondCode(snapshot.getPondCode());
                alert.setDeviceKey(snapshot.getDeviceKey());
                alert.setMetricCode(snapshot.getMetricCode());
                alert.setMetricName(snapshot.getMetricName());
                alert.setCurrentValue(formatCurrentValue(snapshot));
                alert.setAlertStatus(STATUS_ACTIVE);
                alert.setFirstTriggeredAt(state.getFirstBreachedAt());
                alert.setLastTriggeredAt(occurredAt);
                alert.setDetail(rule.getRemark());
                alertEventMapper.insert(alert);
                state.setActiveAlertId(alert.getId());
                state.setActiveAlertStatus(STATUS_ACTIVE);
            }
        } else {
            refreshAlert(state.getActiveAlertId(), formatCurrentValue(snapshot), occurredAt, rule.getRemark());
        }
        saveState(state);
    }

    private void recoverStateAlert(AlertStateEntity state, LocalDateTime occurredAt, String currentValue, String detail) {
        if (state.getActiveAlertId() != null) {
            AlertEventEntity alert = alertEventMapper.selectById(state.getActiveAlertId());
            if (alert != null && (STATUS_ACTIVE.equals(alert.getAlertStatus()) || STATUS_ACKNOWLEDGED.equals(alert.getAlertStatus()))) {
                alert.setAlertStatus(STATUS_RECOVERED);
                alert.setRecoveredAt(occurredAt);
                alert.setLastTriggeredAt(occurredAt);
                alert.setCurrentValue(currentValue);
                alert.setDetail(detail);
                alertEventMapper.updateById(alert);
            }
            state.setActiveAlertId(null);
            state.setActiveAlertStatus(null);
            if (state.getRuleId() != null) {
                RuleThresholdEntity rule = ruleThresholdMapper.selectById(state.getRuleId());
                if (rule != null) {
                    state.setCooldownUntil(occurredAt.plusSeconds(rule.getCooldownSeconds()));
                }
            }
        }
        state.setFirstBreachedAt(null);
        state.setLastBreachedAt(null);
        saveState(state);
    }

    private void refreshAlert(Long alertId, String currentValue, LocalDateTime occurredAt, String detail) {
        AlertEventEntity alert = alertEventMapper.selectById(alertId);
        if (alert == null) {
            return;
        }
        alert.setCurrentValue(currentValue);
        alert.setLastTriggeredAt(occurredAt);
        alert.setDetail(detail);
        alertEventMapper.updateById(alert);
    }

    private AlertStateEntity getOrCreateState(String stateKey, String sourceType, Long ruleId, String ruleCode, String deviceKey,
                                               String metricCode, String areaCode, String pondCode) {
        AlertStateEntity state = findState(stateKey);
        if (state != null) {
            return state;
        }
        state = new AlertStateEntity();
        state.setStateKey(stateKey);
        state.setSourceType(sourceType);
        state.setRuleId(ruleId);
        state.setRuleCode(ruleCode);
        state.setDeviceKey(deviceKey);
        state.setMetricCode(metricCode);
        state.setAreaCode(areaCode);
        state.setPondCode(pondCode);
        return state;
    }

    private AlertStateEntity findState(String stateKey) {
        return alertStateMapper.selectOne(new LambdaQueryWrapper<AlertStateEntity>()
            .eq(AlertStateEntity::getStateKey, stateKey)
            .last("limit 1"));
    }

    private void saveState(AlertStateEntity state) {
        if (state.getId() == null) {
            alertStateMapper.insert(state);
        } else {
            alertStateMapper.updateById(state);
        }
    }

    private AlertEventEntity getAlert(Long id) {
        AlertEventEntity event = alertEventMapper.selectById(id);
        if (event == null) {
            throw new IllegalArgumentException("告警不存在");
        }
        return event;
    }

    private boolean matches(String operatorCode, BigDecimal actualValue, BigDecimal thresholdValue) {
        if (actualValue == null || thresholdValue == null) {
            return false;
        }
        return switch (operatorCode) {
            case "LT" -> actualValue.compareTo(thresholdValue) < 0;
            case "LE" -> actualValue.compareTo(thresholdValue) <= 0;
            case "GT" -> actualValue.compareTo(thresholdValue) > 0;
            case "GE" -> actualValue.compareTo(thresholdValue) >= 0;
            case "EQ" -> actualValue.compareTo(thresholdValue) == 0;
            default -> false;
        };
    }

    private String resolveLevel(RuleThresholdEntity rule) {
        return "START".equals(rule.getActionCommand()) ? "ERROR" : "WARN";
    }

    private String formatCurrentValue(TelemetrySnapshotEntity snapshot) {
        return snapshot.getMetricValue() + (snapshot.getMetricUnit() == null ? "" : snapshot.getMetricUnit());
    }

    private String areaCode(DeviceEntity device) {
        return device.getAreaId() == null ? null : "AREA-%02d".formatted(device.getAreaId());
    }

    private String pondCode(DeviceEntity device) {
        return device.getPondId() == null ? null : "POND-%02d".formatted(device.getPondId());
    }

    private void audit(String actionCode, String actionName, String targetType, String targetId, String detail) {
        AuditLogEntity auditLog = new AuditLogEntity();
        auditLog.setActionCode(actionCode);
        auditLog.setActionName(actionName);
        auditLog.setOperatorName("系统管理员");
        auditLog.setTargetType(targetType);
        auditLog.setTargetId(targetId);
        auditLog.setSuccess(1);
        auditLog.setDetail(detail);
        auditLogService.save(auditLog);
    }
}