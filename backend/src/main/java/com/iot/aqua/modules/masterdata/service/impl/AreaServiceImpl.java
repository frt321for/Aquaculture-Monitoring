package com.iot.aqua.modules.masterdata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iot.aqua.common.api.PageResponse;
import com.iot.aqua.modules.masterdata.entity.AreaEntity;
import com.iot.aqua.modules.masterdata.mapper.AreaMapper;
import com.iot.aqua.modules.masterdata.service.AreaService;
import com.iot.aqua.modules.masterdata.web.command.CreateAreaCommand;
import com.iot.aqua.modules.masterdata.web.query.AreaQuery;
import com.iot.aqua.modules.masterdata.web.view.AreaView;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AreaServiceImpl implements AreaService {

    private final AreaMapper areaMapper;

    @Override
    public List<AreaView> listAll() {
        return areaMapper.selectList(new LambdaQueryWrapper<AreaEntity>()
                .eq(AreaEntity::getDeleted, 0)
                .orderByAsc(AreaEntity::getId))
            .stream()
            .map(this::toView)
            .toList();
    }

    @Override
    public PageResponse<AreaView> page(AreaQuery query) {
        Page<AreaEntity> page = new Page<>(query.pageNo(), query.pageSize());
        LambdaQueryWrapper<AreaEntity> wrapper = new LambdaQueryWrapper<AreaEntity>()
            .eq(AreaEntity::getDeleted, 0)
            .orderByDesc(AreaEntity::getId);
        if (StringUtils.hasText(query.keyword())) {
            wrapper.and(item -> item.like(AreaEntity::getAreaCode, query.keyword())
                .or()
                .like(AreaEntity::getAreaName, query.keyword()));
        }
        if (StringUtils.hasText(query.status())) {
            wrapper.eq(AreaEntity::getStatus, query.status());
        }
        Page<AreaEntity> result = areaMapper.selectPage(page, wrapper);
        return new PageResponse<>(result.getRecords().stream().map(this::toView).toList(), result.getTotal(), query.pageNo(), query.pageSize());
    }

    @Override
    @Transactional
    public AreaView create(CreateAreaCommand command) {
        AreaEntity entity = new AreaEntity();
        entity.setAreaCode(command.areaCode());
        entity.setAreaName(command.areaName());
        entity.setAreaManager(command.areaManager());
        entity.setContactPhone(command.contactPhone());
        entity.setStatus(command.status());
        entity.setRemark(command.remark());
        entity.setDeleted(0);
        areaMapper.insert(entity);
        return toView(entity);
    }

    private AreaView toView(AreaEntity entity) {
        return new AreaView(
            entity.getId(),
            entity.getAreaCode(),
            entity.getAreaName(),
            entity.getAreaManager(),
            entity.getContactPhone(),
            entity.getStatus(),
            entity.getRemark()
        );
    }
}
