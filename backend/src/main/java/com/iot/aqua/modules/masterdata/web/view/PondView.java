package com.iot.aqua.modules.masterdata.web.view;

public record PondView(
    Long id,
    String pondCode,
    String pondName,
    Long areaId,
    String areaName,
    Double waterDepth,
    Double areaSize,
    String status,
    String remark
) {
}
