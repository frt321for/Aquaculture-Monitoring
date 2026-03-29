package com.iot.aqua.modules.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iot.aqua.modules.auth.entity.UserEntity;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<UserEntity> {

    @Select("""
        SELECT r.role_code
        FROM sys_user_role ur
        JOIN sys_role r ON ur.role_id = r.id
        WHERE ur.user_id = #{userId}
        ORDER BY r.id
        """)
    List<String> selectRoleCodesByUserId(Long userId);
}
