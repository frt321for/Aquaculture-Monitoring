package com.iot.aqua.modules.rule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iot.aqua.modules.rule.entity.RuleThresholdEntity;
import com.iot.aqua.modules.rule.mapper.RuleThresholdMapper;
import com.iot.aqua.modules.rule.service.RuleThresholdService;
import com.iot.aqua.modules.rule.web.command.CreateRuleThresholdCommand;
import com.iot.aqua.modules.rule.web.view.RuleThresholdView;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RuleThresholdServiceImpl implements RuleThresholdService {

    private final RuleThresholdMapper ruleThresholdMapper;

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
        entity.setRuleCode(command.ruleCode());
        entity.setRuleName(command.ruleName());
        entity.setMetricCode(command.metricCode());
        entity.setOperatorCode(command.operatorCode());
        entity.setThresholdValue(command.thresholdValue());
        entity.setDurationSeconds(command.durationSeconds());
        entity.setCooldownSeconds(command.cooldownSeconds());
        entity.setActionCommand(command.actionCommand());
        entity.setStatus(command.status());
        entity.setRemark(command.remark());
        entity.setDeleted(0);
        ruleThresholdMapper.insert(entity);
        return toView(entity);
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
