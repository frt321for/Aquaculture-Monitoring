package com.iot.aqua.modules.masterdata.web.command;

import jakarta.validation.constraints.NotBlank;

public record CreateAreaCommand(
    @NotBlank(message = "区域编码不能为空") String areaCode,
    @NotBlank(message = "区域名称不能为空") String areaName,
    String areaManager,
    String contactPhone,
    @NotBlank(message = "状态不能为空") String status,
    String remark
) {
}
