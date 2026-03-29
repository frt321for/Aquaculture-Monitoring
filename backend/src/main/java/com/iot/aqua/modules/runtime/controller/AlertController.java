package com.iot.aqua.modules.runtime.controller;

import com.iot.aqua.common.api.ApiResponse;
import com.iot.aqua.common.api.PageResponse;
import com.iot.aqua.modules.runtime.service.AlertLifecycleService;
import com.iot.aqua.modules.runtime.service.AlertQueryService;
import com.iot.aqua.modules.runtime.web.view.AlertEventView;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertQueryService alertQueryService;
    private final AlertLifecycleService alertLifecycleService;

    @GetMapping("/active")
    public ApiResponse<List<AlertEventView>> active() {
        return ApiResponse.success(alertQueryService.listActiveAlerts());
    }

    @GetMapping
    public ApiResponse<PageResponse<AlertEventView>> page(
        @RequestParam(required = false) String status,
        @RequestParam(defaultValue = "1") long pageNo,
        @RequestParam(defaultValue = "20") long pageSize
    ) {
        return ApiResponse.success(alertQueryService.pageAlerts(status, pageNo, pageSize));
    }

    @PostMapping("/{id}/acknowledge")
    public ApiResponse<Void> acknowledge(@PathVariable Long id) {
        alertLifecycleService.acknowledge(id);
        return ApiResponse.success(null);
    }

    @PostMapping("/{id}/close")
    public ApiResponse<Void> close(@PathVariable Long id) {
        alertLifecycleService.close(id);
        return ApiResponse.success(null);
    }
}