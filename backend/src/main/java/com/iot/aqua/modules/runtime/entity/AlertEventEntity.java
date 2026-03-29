package com.iot.aqua.modules.runtime.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("rt_alert_event")
public class AlertEventEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String stateKey;
    private Long ruleId;
    private String ruleCode;
    private String alertTitle;
    private String alertLevel;
    private String sourceType;
    private String areaCode;
    private String pondCode;
    private String deviceKey;
    private String metricCode;
    private String metricName;
    private String currentValue;
    private String alertStatus;
    private LocalDateTime firstTriggeredAt;
    private LocalDateTime lastTriggeredAt;
    private LocalDateTime acknowledgedAt;
    private LocalDateTime recoveredAt;
    private LocalDateTime closedAt;
    private String detail;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}