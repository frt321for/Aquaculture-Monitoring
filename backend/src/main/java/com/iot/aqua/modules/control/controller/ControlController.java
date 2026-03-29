package com.iot.aqua.modules.control.controller;

import com.iot.aqua.common.api.ApiResponse;
import com.iot.aqua.common.api.PageResponse;
import com.iot.aqua.modules.control.service.ControlService;
import com.iot.aqua.modules.control.web.command.SendCommandRequest;
import com.iot.aqua.modules.control.web.view.SendCommandResponse;
import com.iot.aqua.modules.runtime.web.view.ScreenControlView;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/control")
@RequiredArgsConstructor
public class ControlController {

    private final ControlService controlService;

    @PostMapping("/commands")
    public ApiResponse<SendCommandResponse> send(@Valid @RequestBody SendCommandRequest request) {
        return ApiResponse.success(controlService.sendCommand(request));
    }

    @GetMapping("/logs")
    public ApiResponse<PageResponse<ScreenControlView>> logs(
        @RequestParam(defaultValue = "1") long pageNo,
        @RequestParam(defaultValue = "10") long pageSize
    ) {
        return ApiResponse.success(controlService.pageLogs(pageNo, pageSize));
    }
}
