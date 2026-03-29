package com.iot.aqua.modules.rule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iot.aqua.modules.rule.entity.RuleThresholdEntity;
import com.iot.aqua.modules.rule.mapper.RuleThresholdMapper;
import com.iot.aqua.modules.rule.service.RuleThresholdService;
import com.iot.aqua.modules.rule.web.command.CreateRuleThresholdCommand;
import com.iot.aqua.modules.rule.web.view.RuleThresholdView;
import com.iot.aqua.modules.system.entity.AuditLogEntity;
import com.iot.aqua.modules.system.service.AuditLogService;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RuleThresholdServiceImpl implements RuleThresholdService {

    private final RuleThresholdMapper ruleThresholdMapper;
    private final AuditLogService auditLogService;

    @Override
    public List<RuleThresholdView> listAll() {
        return ruleThresholdMapper.selectList(new LambdaQueryWrapper<RuleThresholdEntity>()
                .eq(RuleThresholdEntity::getDeleted, 0)
                .orderByDesc(RuleThresholdEntity::getId))
            .stream()
            .map(this::toView)
            .toList();
    }

    @Override
    @Transactional
    public RuleThresholdView create(CreateRuleThresholdCommand command) {
        RuleThresholdEntity entity = new RuleThresholdEntity();
        applyCommand(entity, command);
        entity.setDeleted(0);
        ruleThresholdMapper.insert(entity);
        saveAuditLog("RULE_CREATE", "创建规则", entity.getRuleCode(), "status=" + entity.getStatus());
        return toView(entity);
    }

    @Override
    @Transactional
    public RuleThresholdView update(Long id, CreateRuleThresholdCommand command) {
        RuleThresholdEntity entity = getRequiredEntity(id);
        applyCommand(entity, command);
        ruleThresholdMapper.updateById(entity);
        saveAuditLog("RULE_UPDATE", "更新规则", entity.getRuleCode(), "status=" + entity.getStatus());
        return toView(entity);
    }

    @Override
    @Transactional
    public RuleThresholdView updateStatus(Long id, String status) {
        RuleThresholdEntity entity = getRequiredEntity(id);
        entity.setStatus(normalizeStatus(status));
        ruleThresholdMapper.updateById(entity);
        saveAuditLog("RULE_STATUS_CHANGE", "切换规则状态", entity.getRuleCode(), "status=" + entity.getStatus());
        return toView(entity);
    }

    private RuleThresholdEntity getRequiredEntity(Long id) {
        RuleThresholdEntity entity = ruleThresholdMapper.selectOne(new LambdaQueryWrapper<RuleThresholdEntity>()
            .eq(RuleThresholdEntity::getId, id)
            .eq(RuleThresholdEntity::getDeleted, 0)
            .last("limit 1"));
        if (entity == null) {
            throw new IllegalArgumentException("规则不存在");
        }
        return entity;
    }

    private void applyCommand(RuleThresholdEntity entity, CreateRuleThresholdCommand command) {
        entity.setRuleCode(command.ruleCode());
        entity.setRuleName(command.ruleName());
        entity.setMetricCode(command.metricCode());
        entity.setOperatorCode(command.operatorCode());
        entity.setThresholdValue(command.thresholdValue());
        entity.setDurationSeconds(command.durationSeconds());
        entity.setCooldownSeconds(command.cooldownSeconds());
        entity.setActionCommand(command.actionCommand());
        entity.setStatus(normalizeStatus(command.status()));
        entity.setRemark(command.remark());
    }

    private String normalizeStatus(String status) {
        String normalized = status == null ? "ENABLED" : status.trim().toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "ENABLED", "DISABLED" -> normalized;
            default -> throw new IllegalArgumentException("不支持的规则状态: " + status);
        };
    }

    private void saveAuditLog(String actionCode, String actionName, String ruleCode, String detail) {
        AuditLogEntity auditLog = new AuditLogEntity();
        auditLog.setActionCode(actionCode);
        auditLog.setActionName(actionName);
        auditLog.setOperatorName("系统管理员");
        auditLog.setTargetType("RULE");
        auditLog.setTargetId(ruleCode);
        auditLog.setSuccess(1);
        auditLog.setDetail(detail);
        auditLogService.save(auditLog);
    }


    private RuleThresholdView toView(RuleThresholdEntity entity) {
        return new RuleThresholdView(
            entity.getId(),
            entity.getRuleCode(),
            entity.getRuleName(),
            entity.getMetricCode(),
            entity.getOperatorCode(),
            entity.getThresholdValue(),
            entity.getDurationSeconds(),
            entity.getCooldownSeconds(),
            entity.getActionCommand(),
            entity.getStatus(),
            entity.getRemark()
        );
    }
}
