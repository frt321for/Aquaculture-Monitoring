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
import com.iot.aqua.modules.runtime.entity.TelemetrySnapshotEntity;
import com.iot.aqua.modules.runtime.mapper.CommandLogMapper;
import com.iot.aqua.modules.runtime.mapper.TelemetryRecordMapper;
import com.iot.aqua.modules.runtime.mapper.TelemetrySnapshotMapper;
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
    private final TelemetrySnapshotMapper telemetrySnapshotMapper;
    private final TelemetryRecordMapper telemetryRecordMapper;
    private final CommandLogMapper commandLogMapper;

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

        List<TelemetrySnapshotEntity> snapshots = telemetrySnapshotMapper.selectList(new LambdaQueryWrapper<TelemetrySnapshotEntity>()
            .orderByDesc(TelemetrySnapshotEntity::getCollectedAt));
        long activeAlertCount = snapshots.stream().filter(this::isAlert).count() + offlineDeviceCount;

        List<ScreenAlertView> alerts = snapshots.stream()
            .filter(this::isAlert)
            .limit(6)
            .map(snapshot -> new ScreenAlertView(
                snapshot.getMetricName() + "异常",
                snapshot.getAreaCode() + " / " + snapshot.getPondCode() + " / 当前值 " + snapshot.getMetricValue() + snapshot.getMetricUnit(),
                "WARN"
            )).toList();

        if (offlineDeviceCount > 0) {
            deviceMapper.selectList(new LambdaQueryWrapper<DeviceEntity>()
                    .eq(DeviceEntity::getDeleted, 0)
                    .eq(DeviceEntity::getOnlineStatus, "OFFLINE")
                    .orderByDesc(DeviceEntity::getUpdatedAt))
                .stream()
                .limit(3)
                .forEach(device -> alerts.add(new ScreenAlertView("设备离线", device.getDeviceName() + " / " + device.getDeviceKey(), "ERROR")));
        }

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

    private boolean isAlert(TelemetrySnapshotEntity snapshot) {
        if ("DISSOLVED_OXYGEN".equals(snapshot.getMetricCode())) {
            return snapshot.getMetricValue().doubleValue() < 6.0;
        }
        if ("PH".equals(snapshot.getMetricCode())) {
            return snapshot.getMetricValue().doubleValue() < 6.8 || snapshot.getMetricValue().doubleValue() > 8.5;
        }
        if ("WATER_TEMPERATURE".equals(snapshot.getMetricCode())) {
            return snapshot.getMetricValue().doubleValue() > 28.0;
        }
        return false;
    }
}
