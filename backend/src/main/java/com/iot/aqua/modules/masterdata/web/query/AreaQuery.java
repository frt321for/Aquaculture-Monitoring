package com.iot.aqua.modules.masterdata.web.query;

public record AreaQuery(String keyword, String status, long pageNo, long pageSize) {

    public AreaQuery {
        pageNo = pageNo <= 0 ? 1 : pageNo;
        pageSize = pageSize <= 0 ? 10 : pageSize;
    }
}
