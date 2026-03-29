package com.iot.aqua.modules.runtime.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("rt_telemetry_snapshot")
public class TelemetrySnapshotEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String deviceKey;
    private String metricCode;
    private String metricName;
    private BigDecimal metricValue;
    private String metricUnit;
    private String quality;
    private String areaCode;
    private String pondCode;
    private LocalDateTime collectedAt;
    private String traceId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
