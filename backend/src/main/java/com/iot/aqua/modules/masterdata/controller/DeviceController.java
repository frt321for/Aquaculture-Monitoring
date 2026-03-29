package com.iot.aqua.modules.masterdata.controller;

import com.iot.aqua.common.api.ApiResponse;
import com.iot.aqua.common.api.PageResponse;
import com.iot.aqua.modules.masterdata.service.DeviceService;
import com.iot.aqua.modules.masterdata.web.command.CreateDeviceCommand;
import com.iot.aqua.modules.masterdata.web.query.DeviceQuery;
import com.iot.aqua.modules.masterdata.web.view.DeviceView;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    @GetMapping
    public ApiResponse<PageResponse<DeviceView>> page(
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) Long areaId,
        @RequestParam(required = false) Long pondId,
        @RequestParam(required = false) String deviceType,
        @RequestParam(required = false) String onlineStatus,
        @RequestParam(defaultValue = "1") long pageNo,
        @RequestParam(defaultValue = "10") long pageSize
    ) {
        return ApiResponse.success(deviceService.page(new DeviceQuery(keyword, areaId, pondId, deviceType, onlineStatus, pageNo, pageSize)));
    }

    @GetMapping("/all")
    public ApiResponse<List<DeviceView>> listAll() {
        return ApiResponse.success(deviceService.listAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<DeviceView> detail(@PathVariable Long id) {
        return ApiResponse.success(deviceService.getById(id));
    }

    @PostMapping
    public ApiResponse<DeviceView> create(@Valid @RequestBody CreateDeviceCommand command) {
        return ApiResponse.success(deviceService.create(command));
    }
}
