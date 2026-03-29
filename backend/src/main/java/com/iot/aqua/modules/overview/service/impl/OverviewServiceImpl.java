package com.iot.aqua.modules.overview.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iot.aqua.modules.masterdata.entity.AreaEntity;
import com.iot.aqua.modules.masterdata.entity.DeviceEntity;
import com.iot.aqua.modules.masterdata.entity.PondEntity;
import com.iot.aqua.modules.masterdata.mapper.AreaMapper;
import com.iot.aqua.modules.masterdata.mapper.DeviceMapper;
import com.iot.aqua.modules.masterdata.mapper.PondMapper;
import com.iot.aqua.modules.overview.service.OverviewService;
import com.iot.aqua.modules.overview.web.view.OverviewSummaryView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OverviewServiceImpl implements OverviewService {

    private final AreaMapper areaMapper;
    private final PondMapper pondMapper;
    private final DeviceMapper deviceMapper;

    @Override
    public OverviewSummaryView getSummary() {
        long areaCount = areaMapper.selectCount(new LambdaQueryWrapper<AreaEntity>().eq(AreaEntity::getDeleted, 0));
        long pondCount = pondMapper.selectCount(new LambdaQueryWrapper<PondEntity>().eq(PondEntity::getDeleted, 0));
        long deviceCount = deviceMapper.selectCount(new LambdaQueryWrapper<DeviceEntity>().eq(DeviceEntity::getDeleted, 0));
        long onlineDeviceCount = deviceMapper.selectCount(new LambdaQueryWrapper<DeviceEntity>()
            .eq(DeviceEntity::getDeleted, 0)
            .eq(DeviceEntity::getOnlineStatus, "ONLINE"));
        long offlineDeviceCount = deviceMapper.selectCount(new LambdaQueryWrapper<DeviceEntity>()
            .eq(DeviceEntity::getDeleted, 0)
            .eq(DeviceEntity::getOnlineStatus, "OFFLINE"));
        long sensorCount = deviceMapper.selectCount(new LambdaQueryWrapper<DeviceEntity>()
            .eq(DeviceEntity::getDeleted, 0)
            .eq(DeviceEntity::getDeviceType, "SENSOR"));
        long actuatorCount = deviceMapper.selectCount(new LambdaQueryWrapper<DeviceEntity>()
            .eq(DeviceEntity::getDeleted, 0)
            .eq(DeviceEntity::getDeviceType, "ACTUATOR"));

        return new OverviewSummaryView(
            areaCount,
            pondCount,
            deviceCount,
            onlineDeviceCount,
            offlineDeviceCount,
            sensorCount,
            actuatorCount
        );
    }
}
