package com.iot.aqua.modules.runtime.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("rt_command_log")
public class CommandLogEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String commandId;
    private String deviceKey;
    private Integer success;
    private String resultCode;
    private String resultMessage;
    private LocalDateTime reportedAt;
    private String traceId;
    private LocalDateTime createdAt;
}
