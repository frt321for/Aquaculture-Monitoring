package com.iot.aqua.modules.masterdata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iot.aqua.common.api.PageResponse;
import com.iot.aqua.modules.masterdata.entity.AreaEntity;
import com.iot.aqua.modules.masterdata.entity.DeviceEntity;
import com.iot.aqua.modules.masterdata.entity.PondEntity;
import com.iot.aqua.modules.masterdata.mapper.AreaMapper;
import com.iot.aqua.modules.masterdata.mapper.DeviceMapper;
import com.iot.aqua.modules.masterdata.mapper.PondMapper;
import com.iot.aqua.modules.masterdata.service.DeviceService;
import com.iot.aqua.modules.masterdata.web.command.CreateDeviceCommand;
import com.iot.aqua.modules.masterdata.web.query.DeviceQuery;
import com.iot.aqua.modules.masterdata.web.view.DeviceView;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class DeviceServiceImpl implements DeviceService {

    private final DeviceMapper deviceMapper;
    private final AreaMapper areaMapper;
    private final PondMapper pondMapper;

    @Override
    public List<DeviceView> listAll() {
        List<DeviceEntity> devices = deviceMapper.selectList(new LambdaQueryWrapper<DeviceEntity>()
            .eq(DeviceEntity::getDeleted, 0)
            .orderByAsc(DeviceEntity::getId));
        return toViews(devices);
    }

    @Override
    public PageResponse<DeviceView> page(DeviceQuery query) {
        Page<DeviceEntity> page = new Page<>(query.pageNo(), query.pageSize());
        LambdaQueryWrapper<DeviceEntity> wrapper = new LambdaQueryWrapper<DeviceEntity>()
            .eq(DeviceEntity::getDeleted, 0)
            .orderByDesc(DeviceEntity::getId);
        if (StringUtils.hasText(query.keyword())) {
            wrapper.and(item -> item.like(DeviceEntity::getDeviceKey, query.keyword())
                .or()
                .like(DeviceEntity::getDeviceName, query.keyword()));
        }
        if (query.areaId() != null) {
            wrapper.eq(DeviceEntity::getAreaId, query.areaId());
        }
        if (query.pondId() != null) {
            wrapper.eq(DeviceEntity::getPondId, query.pondId());
        }
        if (StringUtils.hasText(query.deviceType())) {
            wrapper.eq(DeviceEntity::getDeviceType, query.deviceType());
        }
        if (StringUtils.hasText(query.onlineStatus())) {
            wrapper.eq(DeviceEntity::getOnlineStatus, query.onlineStatus());
        }
        Page<DeviceEntity> result = deviceMapper.selectPage(page, wrapper);
        return new PageResponse<>(toViews(result.getRecords()), result.getTotal(), query.pageNo(), query.pageSize());
    }

    @Override
    public DeviceView getById(Long id) {
        DeviceEntity entity = deviceMapper.selectOne(new LambdaQueryWrapper<DeviceEntity>()
            .eq(DeviceEntity::getId, id)
            .eq(DeviceEntity::getDeleted, 0));
        if (entity == null) {
            throw new IllegalArgumentException("设备不存在");
        }
        return toViews(List.of(entity)).get(0);
    }

    @Override
    @Transactional
    public DeviceView create(CreateDeviceCommand command) {
        DeviceEntity entity = new DeviceEntity();
        entity.setDeviceKey(command.deviceKey());
        entity.setDeviceName(command.deviceName());
        entity.setAreaId(command.areaId());
        entity.setPondId(command.pondId());
        entity.setDeviceType(command.deviceType());
        entity.setFunctionCode(command.functionCode());
        entity.setProtocolType(command.protocolType());
        entity.setOnlineStatus(command.onlineStatus());
        entity.setRunningStatus(command.runningStatus());
        entity.setRemark(command.remark());
        entity.setDeleted(0);
        deviceMapper.insert(entity);
        return toViews(List.of(entity)).get(0);
    }

    private List<DeviceView> toViews(List<DeviceEntity> devices) {
        Map<Long, AreaEntity> areaMap = areaMapper.selectList(new LambdaQueryWrapper<AreaEntity>().eq(AreaEntity::getDeleted, 0))
            .stream()
            .collect(java.util.stream.Collectors.toMap(AreaEntity::getId, Function.identity()));
        Map<Long, PondEntity> pondMap = pondMapper.selectList(new LambdaQueryWrapper<PondEntity>().eq(PondEntity::getDeleted, 0))
            .stream()
            .collect(java.util.stream.Collectors.toMap(PondEntity::getId, Function.identity()));

        return devices.stream().map(device -> {
            AreaEntity area = areaMap.get(device.getAreaId());
            PondEntity pond = pondMap.get(device.getPondId());
            return new DeviceView(
                device.getId(),
                device.getDeviceKey(),
                device.getDeviceName(),
                device.getAreaId(),
                area == null ? null : area.getAreaName(),
                device.getPondId(),
                pond == null ? null : pond.getPondName(),
                device.getDeviceType(),
                device.getFunctionCode(),
                device.getProtocolType(),
                device.getOnlineStatus(),
                device.getRunningStatus(),
                device.getLastHeartbeatAt(),
                device.getRemark()
            );
        }).toList();
    }
}
