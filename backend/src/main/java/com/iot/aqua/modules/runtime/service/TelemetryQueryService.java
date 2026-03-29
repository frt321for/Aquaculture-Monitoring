package com.iot.aqua.modules.runtime.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iot.aqua.common.api.PageResponse;
import com.iot.aqua.modules.runtime.entity.TelemetryRecordEntity;
import com.iot.aqua.modules.runtime.mapper.TelemetryRecordMapper;
import com.iot.aqua.modules.runtime.web.query.TelemetryQuery;
import com.iot.aqua.modules.runtime.web.view.TelemetryRecordView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class TelemetryQueryService {

    private final TelemetryRecordMapper telemetryRecordMapper;

    public PageResponse<TelemetryRecordView> page(TelemetryQuery query) {
        Page<TelemetryRecordEntity> page = new Page<>(query.pageNo(), query.pageSize());
        LambdaQueryWrapper<TelemetryRecordEntity> wrapper = new LambdaQueryWrapper<TelemetryRecordEntity>()
            .orderByDesc(TelemetryRecordEntity::getCollectedAt);
        if (StringUtils.hasText(query.deviceKey())) {
            wrapper.eq(TelemetryRecordEntity::getDeviceKey, query.deviceKey());
        }
        if (StringUtils.hasText(query.metricCode())) {
            wrapper.eq(TelemetryRecordEntity::getMetricCode, query.metricCode());
        }
        if (StringUtils.hasText(query.areaCode())) {
            wrapper.eq(TelemetryRecordEntity::getAreaCode, query.areaCode());
        }
        if (StringUtils.hasText(query.pondCode())) {
            wrapper.eq(TelemetryRecordEntity::getPondCode, query.pondCode());
        }
        Page<TelemetryRecordEntity> result = telemetryRecordMapper.selectPage(page, wrapper);
        return new PageResponse<>(
            result.getRecords().stream().map(item -> new TelemetryRecordView(
                item.getDeviceKey(),
                item.getMetricCode(),
                item.getMetricName(),
                item.getMetricValue(),
                item.getMetricUnit(),
                item.getQuality(),
                item.getAreaCode(),
                item.getPondCode(),
                item.getCollectedAt()
            )).toList(),
            result.getTotal(),
            result.getCurrent(),
            result.getSize()
        );
    }
}
