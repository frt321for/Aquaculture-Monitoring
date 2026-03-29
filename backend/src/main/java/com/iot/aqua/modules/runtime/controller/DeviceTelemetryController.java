package com.iot.aqua.modules.runtime.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iot.aqua.common.api.ApiResponse;
import com.iot.aqua.modules.masterdata.entity.DeviceEntity;
import com.iot.aqua.modules.masterdata.mapper.DeviceMapper;
import com.iot.aqua.modules.runtime.entity.TelemetryRecordEntity;
import com.iot.aqua.modules.runtime.mapper.TelemetryRecordMapper;
import com.iot.aqua.modules.runtime.web.view.DeviceTrendPointView;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/devices")
@RequiredArgsConstructor
public class DeviceTelemetryController {

    private final TelemetryRecordMapper telemetryRecordMapper;
    private final DeviceMapper deviceMapper;

    @GetMapping("/{deviceId}/telemetry-trend")
    public ApiResponse<List<DeviceTrendPointView>> telemetryTrend(@PathVariable Long deviceId, @RequestParam(required = false) String metricCode) {
        DeviceEntity device = deviceMapper.selectOne(new LambdaQueryWrapper<DeviceEntity>()
            .eq(DeviceEntity::getId, deviceId)
            .eq(DeviceEntity::getDeleted, 0)
            .last("limit 1"));
        if (device == null) {
            return ApiResponse.success(List.of());
        }
        String resolvedMetricCode = metricCode == null || metricCode.isBlank() ? device.getFunctionCode() : metricCode;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        List<DeviceTrendPointView> trend = telemetryRecordMapper.selectList(new LambdaQueryWrapper<TelemetryRecordEntity>()
                .eq(TelemetryRecordEntity::getDeviceKey, device.getDeviceKey())
                .eq(TelemetryRecordEntity::getMetricCode, resolvedMetricCode)
                .orderByDesc(TelemetryRecordEntity::getCollectedAt)
                .last("limit 12"))
            .stream()
            .sorted(Comparator.comparing(TelemetryRecordEntity::getCollectedAt))
            .map(item -> new DeviceTrendPointView(item.getCollectedAt().format(formatter), item.getMetricValue().doubleValue()))
            .toList();
        return ApiResponse.success(trend);
    }
}
