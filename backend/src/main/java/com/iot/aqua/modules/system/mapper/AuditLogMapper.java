package com.iot.aqua.modules.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iot.aqua.modules.system.entity.AuditLogEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AuditLogMapper extends BaseMapper<AuditLogEntity> {
}
