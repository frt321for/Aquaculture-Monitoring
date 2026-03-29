package com.iot.aqua.modules.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iot.aqua.modules.system.entity.RoleEntity;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface RoleMapper extends BaseMapper<RoleEntity> {

    @Select("""
        SELECT p.permission_code
        FROM sys_role_permission rp
        JOIN sys_permission p ON rp.permission_id = p.id
        WHERE rp.role_id = #{roleId}
        ORDER BY p.id
        """)
    List<String> selectPermissionCodesByRoleId(Long roleId);
}
