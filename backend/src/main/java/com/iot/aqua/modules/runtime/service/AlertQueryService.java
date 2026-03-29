package com.iot.aqua.modules.runtime.service;

import com.iot.aqua.modules.masterdata.entity.DeviceEntity;
import com.iot.aqua.modules.masterdata.mapper.DeviceMapper;
import com.iot.aqua.modules.runtime.entity.TelemetrySnapshotEntity;
import com.iot.aqua.modules.runtime.mapper.TelemetrySnapshotMapper;
import com.iot.aqua.modules.runtime.web.view.ActiveAlertView;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AlertQueryService {

    private final TelemetrySnapshotMapper telemetrySnapshotMapper;
    private final DeviceMapper deviceMapper;

    public List<ActiveAlertView> listActiveAlerts() {
        List<ActiveAlertView> alerts = new ArrayList<>();
        telemetrySnapshotMapper.selectList(null).stream()
            .filter(this::isAlert)
            .sorted(Comparator.comparing(TelemetrySnapshotEntity::getCollectedAt).reversed())
            .forEach(snapshot -> alerts.add(new ActiveAlertView(
                snapshot.getMetricName() + "异常",
                "WARN",
                snapshot.getAreaCode(),
                snapshot.getPondCode(),
                snapshot.getDeviceKey(),
                snapshot.getMetricCode(),
                snapshot.getMetricName(),
                snapshot.getMetricValue() + (snapshot.getMetricUnit() == null ? "" : snapshot.getMetricUnit()),
                snapshot.getCollectedAt()
            )));

        deviceMapper.selectList(null).stream()
            .filter(device -> "OFFLINE".equals(device.getOnlineStatus()))
            .forEach(device -> alerts.add(new ActiveAlertView(
                "设备离线",
                "ERROR",
                areaCode(device),
                pondCode(device),
                device.getDeviceKey(),
                device.getFunctionCode(),
                device.getDeviceName(),
                device.getOnlineStatus(),
                device.getLastHeartbeatAt()
            )));

        return alerts.stream().limit(20).toList();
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

    private String areaCode(DeviceEntity device) {
        return device.getAreaId() == null ? null : "AREA-%02d".formatted(device.getAreaId());
    }

    private String pondCode(DeviceEntity device) {
        return device.getPondId() == null ? null : "POND-%02d".formatted(device.getPondId());
    }
}
