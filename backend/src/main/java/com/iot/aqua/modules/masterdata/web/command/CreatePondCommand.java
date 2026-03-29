package com.iot.aqua.modules.masterdata.web.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreatePondCommand(
    @NotBlank(message = "池塘编码不能为空") String pondCode,
    @NotBlank(message = "池塘名称不能为空") String pondName,
    @NotNull(message = "所属区域不能为空") Long areaId,
    Double waterDepth,
    Double areaSize,
    @NotBlank(message = "状态不能为空") String status,
    String remark
) {
}
