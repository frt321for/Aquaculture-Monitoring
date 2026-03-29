package com.iot.aqua.modules.overview.controller;

import com.iot.aqua.common.api.ApiResponse;
import com.iot.aqua.modules.overview.service.OverviewService;
import com.iot.aqua.modules.overview.web.view.OverviewSummaryView;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/overview")
@RequiredArgsConstructor
public class OverviewController {

    private final OverviewService overviewService;

    @GetMapping("/summary")
    public ApiResponse<OverviewSummaryView> summary() {
        return ApiResponse.success(overviewService.getSummary());
    }
}
