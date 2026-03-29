package com.iot.aqua.modules.masterdata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iot.aqua.common.api.PageResponse;
import com.iot.aqua.modules.masterdata.entity.AreaEntity;
import com.iot.aqua.modules.masterdata.entity.PondEntity;
import com.iot.aqua.modules.masterdata.mapper.AreaMapper;
import com.iot.aqua.modules.masterdata.mapper.PondMapper;
import com.iot.aqua.modules.masterdata.service.PondService;
import com.iot.aqua.modules.masterdata.web.command.CreatePondCommand;
import com.iot.aqua.modules.masterdata.web.query.PondQuery;
import com.iot.aqua.modules.masterdata.web.view.PondView;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class PondServiceImpl implements PondService {

    private final PondMapper pondMapper;
    private final AreaMapper areaMapper;

    @Override
    public List<PondView> listAll() {
        List<PondEntity> ponds = pondMapper.selectList(new LambdaQueryWrapper<PondEntity>()
            .eq(PondEntity::getDeleted, 0)
            .orderByAsc(PondEntity::getId));
        return toViews(ponds);
    }

    @Override
    public PageResponse<PondView> page(PondQuery query) {
        Page<PondEntity> page = new Page<>(query.pageNo(), query.pageSize());
        LambdaQueryWrapper<PondEntity> wrapper = new LambdaQueryWrapper<PondEntity>()
            .eq(PondEntity::getDeleted, 0)
            .orderByDesc(PondEntity::getId);
        if (StringUtils.hasText(query.keyword())) {
            wrapper.and(item -> item.like(PondEntity::getPondCode, query.keyword())
                .or()
                .like(PondEntity::getPondName, query.keyword()));
        }
        if (query.areaId() != null) {
            wrapper.eq(PondEntity::getAreaId, query.areaId());
        }
        if (StringUtils.hasText(query.status())) {
            wrapper.eq(PondEntity::getStatus, query.status());
        }
        Page<PondEntity> result = pondMapper.selectPage(page, wrapper);
        return new PageResponse<>(toViews(result.getRecords()), result.getTotal(), query.pageNo(), query.pageSize());
    }

    @Override
    @Transactional
    public PondView create(CreatePondCommand command) {
        PondEntity entity = new PondEntity();
        entity.setPondCode(command.pondCode());
        entity.setPondName(command.pondName());
        entity.setAreaId(command.areaId());
        entity.setWaterDepth(command.waterDepth());
        entity.setAreaSize(command.areaSize());
        entity.setStatus(command.status());
        entity.setRemark(command.remark());
        entity.setDeleted(0);
        pondMapper.insert(entity);
        return toViews(List.of(entity)).get(0);
    }

    private List<PondView> toViews(List<PondEntity> ponds) {
        Map<Long, AreaEntity> areaMap = areaMapper.selectList(new LambdaQueryWrapper<AreaEntity>().eq(AreaEntity::getDeleted, 0))
            .stream()
            .collect(java.util.stream.Collectors.toMap(AreaEntity::getId, Function.identity()));

        return ponds.stream().map(pond -> {
            AreaEntity area = areaMap.get(pond.getAreaId());
            return new PondView(
                pond.getId(),
                pond.getPondCode(),
                pond.getPondName(),
                pond.getAreaId(),
                area == null ? null : area.getAreaName(),
                pond.getWaterDepth(),
                pond.getAreaSize(),
                pond.getStatus(),
                pond.getRemark()
            );
        }).toList();
    }
}
