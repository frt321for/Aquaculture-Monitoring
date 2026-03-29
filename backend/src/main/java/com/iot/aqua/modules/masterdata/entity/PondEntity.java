package com.iot.aqua.modules.masterdata.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("md_pond")
public class PondEntity extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String pondCode;

    private String pondName;

    private Long areaId;

    private Double waterDepth;

    private Double areaSize;

    private String status;

    private String remark;
}
