package com.iot.aqua.modules.masterdata.controller;

import com.iot.aqua.common.api.ApiResponse;
import com.iot.aqua.common.api.PageResponse;
import com.iot.aqua.modules.masterdata.service.AreaService;
import com.iot.aqua.modules.masterdata.web.command.CreateAreaCommand;
import com.iot.aqua.modules.masterdata.web.query.AreaQuery;
import com.iot.aqua.modules.masterdata.web.view.AreaView;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/areas")
@RequiredArgsConstructor
public class AreaController {

    private final AreaService areaService;

    @GetMapping
    public ApiResponse<PageResponse<AreaView>> page(
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String status,
        @RequestParam(defaultValue = "1") long pageNo,
        @RequestParam(defaultValue = "10") long pageSize
    ) {
        return ApiResponse.success(areaService.page(new AreaQuery(keyword, status, pageNo, pageSize)));
    }

    @GetMapping("/all")
    public ApiResponse<List<AreaView>> listAll() {
        return ApiResponse.success(areaService.listAll());
    }

    @PostMapping
    public ApiResponse<AreaView> create(@Valid @RequestBody CreateAreaCommand command) {
        return ApiResponse.success(areaService.create(command));
    }
}
