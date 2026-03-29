package com.iot.aqua.modules.rule.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("rule_threshold")
public class RuleThresholdEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String ruleCode;
    private String ruleName;
    private String metricCode;
    private String operatorCode;
    private java.math.BigDecimal thresholdValue;
    private Integer durationSeconds;
    private Integer cooldownSeconds;
    private String actionCommand;
    private String status;
    private String remark;
    private Integer deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
