package com.iot.aqua.modules.masterdata.web.view;

public record AreaView(
    Long id,
    String areaCode,
    String areaName,
    String areaManager,
    String contactPhone,
    String status,
    String remark
) {
}
