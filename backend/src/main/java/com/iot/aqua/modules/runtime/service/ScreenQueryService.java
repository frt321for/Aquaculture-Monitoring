package com.iot.aqua.modules.runtime.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iot.aqua.modules.masterdata.entity.AreaEntity;
import com.iot.aqua.modules.masterdata.entity.DeviceEntity;
import com.iot.aqua.modules.masterdata.entity.PondEntity;
import com.iot.aqua.modules.masterdata.mapper.AreaMapper;
import com.iot.aqua.modules.masterdata.mapper.DeviceMapper;
import com.iot.aqua.modules.masterdata.mapper.PondMapper;
import com.iot.aqua.modules.runtime.entity.CommandLogEntity;
import com.iot.aqua.modules.runtime.entity.TelemetryRecordEntity;
import com.iot.aqua.modules.runtime.mapper.CommandLogMapper;
import com.iot.aqua.modules.runtime.mapper.TelemetryRecordMapper;
import com.iot.aqua.modules.runtime.web.view.ScreenAlertView;
import com.iot.aqua.modules.runtime.web.view.ScreenControlView;
import com.iot.aqua.modules.runtime.web.view.ScreenDashboardView;
import com.iot.aqua.modules.runtime.web.view.ScreenMetricPointView;
import com.iot.aqua.modules.runtime.web.view.ScreenSummaryView;
import com.iot.aqua.modules.runtime.web.view.ScreenTopologyNodeView;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ScreenQueryService {

    private final DeviceMapper deviceMapper;
    private final AreaMapper areaMapper;
    private final PondMapper pondMapper;
    private final TelemetryRecordMapper telemetryRecordMapper;
    private final CommandLogMapper commandLogMapper;
    private final AlertQueryService alertQueryService;

    public ScreenDashboardView getDashboard() {
        long onlineDeviceCount = deviceMapper.selectCount(new LambdaQueryWrapper<DeviceEntity>()
            .eq(DeviceEntity::getDeleted, 0)
            .eq(DeviceEntity::getOnlineStatus, "ONLINE"));
        long offlineDeviceCount = deviceMapper.selectCount(new LambdaQueryWrapper<DeviceEntity>()
            .eq(DeviceEntity::getDeleted, 0)
            .eq(DeviceEntity::getOnlineStatus, "OFFLINE"));
        long areaCount = areaMapper.selectCount(new LambdaQueryWrapper<AreaEntity>().eq(AreaEntity::getDeleted, 0));
        long pondCount = pondMapper.selectCount(new LambdaQueryWrapper<PondEntity>().eq(PondEntity::getDeleted, 0));
        long deviceCount = deviceMapper.selectCount(new LambdaQueryWrapper<DeviceEntity>().eq(DeviceEntity::getDeleted, 0));
        long activeAlertCount = alertQueryService.countOpenAlerts();

        List<ScreenAlertView> alerts = alertQueryService.listActiveAlerts().stream()
            .limit(6)
            .map(item -> new ScreenAlertView(
                item.alertTitle(),
                (item.areaCode() == null ? "-" : item.areaCode()) + " / " + (item.pondCode() == null ? "-" : item.pondCode()) + " / 当前值 " + item.currentValue(),
                item.alertLevel()
            )).toList();

        List<ScreenControlView> controls = commandLogMapper.selectList(new LambdaQueryWrapper<CommandLogEntity>()
                .orderByDesc(CommandLogEntity::getReportedAt)
                .last("limit 5"))
            .stream()
            .map(log -> new ScreenControlView(
                log.getDeviceKey() + " / " + log.getResultCode(),
                log.getCommandId() + " / " + log.getResultMessage()
            )).toList();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        List<ScreenMetricPointView> trend = telemetryRecordMapper.selectList(new LambdaQueryWrapper<TelemetryRecordEntity>()
                .eq(TelemetryRecordEntity::getMetricCode, "DISSOLVED_OXYGEN")
                .orderByDesc(TelemetryRecordEntity::getCollectedAt)
                .last("limit 12"))
            .stream()
            .sorted(Comparator.comparing(TelemetryRecordEntity::getCollectedAt))
            .map(record -> new ScreenMetricPointView(record.getCollectedAt().format(formatter), record.getMetricValue().doubleValue()))
            .toList();

        List<AreaEntity> areas = areaMapper.selectList(new LambdaQueryWrapper<AreaEntity>().eq(AreaEntity::getDeleted, 0));
        List<ScreenTopologyNodeView> topology = areas.stream().map(area -> {
            long areaPondCount = pondMapper.selectCount(new LambdaQueryWrapper<PondEntity>().eq(PondEntity::getDeleted, 0).eq(PondEntity::getAreaId, area.getId()));
            long areaDeviceCount = deviceMapper.selectCount(new LambdaQueryWrapper<DeviceEntity>().eq(DeviceEntity::getDeleted, 0).eq(DeviceEntity::getAreaId, area.getId()));
            return new ScreenTopologyNodeView(area.getAreaCode(), area.getAreaName(), areaPondCount, areaDeviceCount);
        }).toList();

        return new ScreenDashboardView(
            new ScreenSummaryView(onlineDeviceCount, offlineDeviceCount, activeAlertCount, "10s", areaCount, pondCount, deviceCount),
            alerts,
            controls,
            trend,
            topology
        );
    }
}