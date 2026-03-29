package com.iot.aqua.modules.masterdata.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("md_device")
public class DeviceEntity extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String deviceKey;

    private String deviceName;

    private Long pondId;

    private Long areaId;

    private String deviceType;

    private String functionCode;

    private String protocolType;

    private String onlineStatus;

    private String runningStatus;

    private LocalDateTime lastHeartbeatAt;

    private String remark;
}
