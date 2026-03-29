package com.iot.aqua.modules.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iot.aqua.modules.auth.entity.UserEntity;
import com.iot.aqua.modules.auth.mapper.UserMapper;
import com.iot.aqua.modules.system.entity.AuditLogEntity;
import com.iot.aqua.modules.system.entity.PermissionEntity;
import com.iot.aqua.modules.system.entity.RoleEntity;
import com.iot.aqua.modules.system.entity.SystemConfigEntity;
import com.iot.aqua.modules.system.mapper.AuditLogMapper;
import com.iot.aqua.modules.system.mapper.PermissionMapper;
import com.iot.aqua.modules.system.mapper.RoleMapper;
import com.iot.aqua.modules.system.mapper.SystemConfigMapper;
import com.iot.aqua.modules.system.web.view.AuditLogView;
import com.iot.aqua.modules.system.web.view.RoleView;
import com.iot.aqua.modules.system.web.view.SystemConfigView;
import com.iot.aqua.modules.system.web.view.UserView;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SystemQueryService {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;
    private final AuditLogMapper auditLogMapper;
    private final SystemConfigMapper systemConfigMapper;

    public List<UserView> listUsers() {
        return userMapper.selectList(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getDeleted, 0).orderByAsc(UserEntity::getId))
            .stream()
            .map(user -> new UserView(user.getId(), user.getUsername(), user.getDisplayName(), user.getStatus()))
            .toList();
    }

    public List<RoleView> listRoles() {
        List<PermissionEntity> permissions = permissionMapper.selectList(new LambdaQueryWrapper<PermissionEntity>().eq(PermissionEntity::getDeleted, 0));
        return roleMapper.selectList(new LambdaQueryWrapper<RoleEntity>().eq(RoleEntity::getDeleted, 0).orderByAsc(RoleEntity::getId))
            .stream()
            .map(role -> new RoleView(
                role.getId(),
                role.getRoleCode(),
                role.getRoleName(),
                roleMapper.selectPermissionCodesByRoleId(role.getId())
            ))
            .toList();
    }

    public List<AuditLogView> listAuditLogs() {
        return auditLogMapper.selectList(new LambdaQueryWrapper<AuditLogEntity>().orderByDesc(AuditLogEntity::getCreatedAt).last("limit 20"))
            .stream()
            .map(log -> new AuditLogView(
                log.getActionCode(),
                log.getActionName(),
                log.getOperatorName(),
                log.getTargetType(),
                log.getTargetId(),
                log.getSuccess(),
                log.getDetail(),
                log.getCreatedAt()
            ))
            .toList();
    }

    public List<SystemConfigView> listConfigs() {
        return systemConfigMapper.selectList(new LambdaQueryWrapper<SystemConfigEntity>().eq(SystemConfigEntity::getDeleted, 0).orderByAsc(SystemConfigEntity::getConfigGroup).orderByAsc(SystemConfigEntity::getId))
            .stream()
            .map(item -> new SystemConfigView(item.getConfigKey(), item.getConfigName(), item.getConfigValue(), item.getConfigGroup(), item.getRemark()))
            .toList();
    }
}
