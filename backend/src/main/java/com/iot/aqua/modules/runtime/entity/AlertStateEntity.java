package com.iot.aqua.modules.runtime.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("rt_alert_state")
public class AlertStateEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String stateKey;
    private String sourceType;
    private Long ruleId;
    private String ruleCode;
    private String deviceKey;
    private String metricCode;
    private String areaCode;
    private String pondCode;
    private LocalDateTime firstBreachedAt;
    private LocalDateTime lastBreachedAt;
    private LocalDateTime cooldownUntil;
    private Long activeAlertId;
    private String activeAlertStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}