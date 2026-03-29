package com.iot.aqua.modules.runtime.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iot.aqua.modules.runtime.entity.CommandLogEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommandLogMapper extends BaseMapper<CommandLogEntity> {
}
