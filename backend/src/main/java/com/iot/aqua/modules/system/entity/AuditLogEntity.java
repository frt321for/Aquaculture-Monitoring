package com.iot.aqua.modules.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("sys_audit_log")
public class AuditLogEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String traceId;
    private String actionCode;
    private String actionName;
    private Long operatorId;
    private String operatorName;
    private String targetType;
    private String targetId;
    private Integer success;
    private String detail;
    private LocalDateTime createdAt;
}
