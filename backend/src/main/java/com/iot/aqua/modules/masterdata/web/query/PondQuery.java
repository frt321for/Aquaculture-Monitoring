package com.iot.aqua.modules.masterdata.web.query;

public record PondQuery(String keyword, Long areaId, String status, long pageNo, long pageSize) {

    public PondQuery {
        pageNo = pageNo <= 0 ? 1 : pageNo;
        pageSize = pageSize <= 0 ? 10 : pageSize;
    }
}
