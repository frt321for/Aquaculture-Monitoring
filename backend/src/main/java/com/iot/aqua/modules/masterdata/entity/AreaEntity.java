package com.iot.aqua.modules.masterdata.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("md_area")
public class AreaEntity extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String areaCode;

    private String areaName;

    private String areaManager;

    private String contactPhone;

    private String status;

    private String remark;
}
