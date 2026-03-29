package com.iot.aqua.modules.masterdata.web.query;

public record DeviceQuery(String keyword, Long areaId, Long pondId, String deviceType, String onlineStatus, long pageNo, long pageSize) {

    public DeviceQuery {
        pageNo = pageNo <= 0 ? 1 : pageNo;
        pageSize = pageSize <= 0 ? 10 : pageSize;
    }
}
