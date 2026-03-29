package com.iot.aqua.modules.runtime.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iot.aqua.common.api.PageResponse;
import com.iot.aqua.modules.runtime.entity.AlertEventEntity;
import com.iot.aqua.modules.runtime.mapper.AlertEventMapper;
import com.iot.aqua.modules.runtime.web.view.AlertEventView;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AlertQueryService {

    private final AlertEventMapper alertEventMapper;

    public List<AlertEventView> listActiveAlerts() {
        return alertEventMapper.selectList(activeWrapper().last("limit 20"))
            .stream()
            .map(this::toView)
            .toList();
    }

    public PageResponse<AlertEventView> pageAlerts(String status, long pageNo, long pageSize) {
        Page<AlertEventEntity> page = new Page<>(pageNo <= 0 ? 1 : pageNo, pageSize <= 0 ? 20 : pageSize);
        LambdaQueryWrapper<AlertEventEntity> wrapper = new LambdaQueryWrapper<AlertEventEntity>()
            .orderByDesc(AlertEventEntity::getLastTriggeredAt)
            .orderByDesc(AlertEventEntity::getId);
        if (StringUtils.hasText(status)) {
            wrapper.eq(AlertEventEntity::getAlertStatus, status);
        }
        Page<AlertEventEntity> result = alertEventMapper.selectPage(page, wrapper);
        return new PageResponse<>(result.getRecords().stream().map(this::toView).toList(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    public long countOpenAlerts() {
        Long count = alertEventMapper.selectCount(activeWrapper());
        return count == null ? 0 : count;
    }

    private LambdaQueryWrapper<AlertEventEntity> activeWrapper() {
        return new LambdaQueryWrapper<AlertEventEntity>()
            .in(AlertEventEntity::getAlertStatus, List.of("ACTIVE", "ACKNOWLEDGED"))
            .orderByDesc(AlertEventEntity::getLastTriggeredAt)
            .orderByDesc(AlertEventEntity::getId);
    }

    private AlertEventView toView(AlertEventEntity entity) {
        return new AlertEventView(
            entity.getId(),
            entity.getRuleCode(),
            entity.getAlertTitle(),
            entity.getAlertLevel(),
            entity.getAlertStatus(),
            entity.getSourceType(),
            entity.getAreaCode(),
            entity.getPondCode(),
            entity.getDeviceKey(),
            entity.getMetricCode(),
            entity.getMetricName(),
            entity.getCurrentValue(),
            entity.getFirstTriggeredAt(),
            entity.getLastTriggeredAt(),
            entity.getAcknowledgedAt(),
            entity.getRecoveredAt(),
            entity.getClosedAt(),
            entity.getDetail()
        );
    }
}