package com.iot.aqua.modules.runtime.web.query;

public record TelemetryQuery(String deviceKey, String metricCode, String areaCode, String pondCode, long pageNo, long pageSize) {

    public TelemetryQuery {
        pageNo = pageNo <= 0 ? 1 : pageNo;
        pageSize = pageSize <= 0 ? 20 : pageSize;
    }
}
