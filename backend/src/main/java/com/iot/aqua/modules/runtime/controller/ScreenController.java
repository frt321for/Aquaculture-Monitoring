package com.iot.aqua.modules.runtime.controller;

import com.iot.aqua.common.api.ApiResponse;
import com.iot.aqua.modules.runtime.service.ScreenQueryService;
import com.iot.aqua.modules.runtime.web.view.ScreenDashboardView;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/screen")
@RequiredArgsConstructor
public class ScreenController {

    private final ScreenQueryService screenQueryService;

    @GetMapping("/dashboard")
    public ApiResponse<ScreenDashboardView> dashboard() {
        return ApiResponse.success(screenQueryService.getDashboard());
    }
}
