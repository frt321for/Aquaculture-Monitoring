package com.iot.aqua.modules.runtime.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iot.aqua.modules.runtime.entity.TelemetryRecordEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TelemetryRecordMapper extends BaseMapper<TelemetryRecordEntity> {
}
