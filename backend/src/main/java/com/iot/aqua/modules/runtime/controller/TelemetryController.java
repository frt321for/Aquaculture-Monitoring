package com.iot.aqua.modules.runtime.controller;

import com.iot.aqua.common.api.ApiResponse;
import com.iot.aqua.common.api.PageResponse;
import com.iot.aqua.modules.runtime.service.TelemetryQueryService;
import com.iot.aqua.modules.runtime.web.query.TelemetryQuery;
import com.iot.aqua.modules.runtime.web.view.TelemetryRecordView;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/telemetry")
@RequiredArgsConstructor
public class TelemetryController {

    private final TelemetryQueryService telemetryQueryService;

    @GetMapping("/records")
    public ApiResponse<PageResponse<TelemetryRecordView>> page(
        @RequestParam(required = false) String deviceKey,
        @RequestParam(required = false) String metricCode,
        @RequestParam(required = false) String areaCode,
        @RequestParam(required = false) String pondCode,
        @RequestParam(defaultValue = "1") long pageNo,
        @RequestParam(defaultValue = "20") long pageSize
    ) {
        return ApiResponse.success(telemetryQueryService.page(new TelemetryQuery(deviceKey, metricCode, areaCode, pondCode, pageNo, pageSize)));
    }
}
