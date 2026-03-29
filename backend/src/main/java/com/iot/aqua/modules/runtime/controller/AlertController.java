package com.iot.aqua.modules.runtime.controller;

import com.iot.aqua.common.api.ApiResponse;
import com.iot.aqua.modules.runtime.service.AlertQueryService;
import com.iot.aqua.modules.runtime.web.view.ActiveAlertView;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertQueryService alertQueryService;

    @GetMapping("/active")
    public ApiResponse<List<ActiveAlertView>> active() {
        return ApiResponse.success(alertQueryService.listActiveAlerts());
    }
}
