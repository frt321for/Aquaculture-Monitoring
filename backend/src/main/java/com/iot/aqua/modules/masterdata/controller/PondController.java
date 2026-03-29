package com.iot.aqua.modules.masterdata.controller;

import com.iot.aqua.common.api.ApiResponse;
import com.iot.aqua.common.api.PageResponse;
import com.iot.aqua.modules.masterdata.service.PondService;
import com.iot.aqua.modules.masterdata.web.command.CreatePondCommand;
import com.iot.aqua.modules.masterdata.web.query.PondQuery;
import com.iot.aqua.modules.masterdata.web.view.PondView;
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
@RequestMapping("/ponds")
@RequiredArgsConstructor
public class PondController {

    private final PondService pondService;

    @GetMapping
    public ApiResponse<PageResponse<PondView>> page(
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) Long areaId,
        @RequestParam(required = false) String status,
        @RequestParam(defaultValue = "1") long pageNo,
        @RequestParam(defaultValue = "10") long pageSize
    ) {
        return ApiResponse.success(pondService.page(new PondQuery(keyword, areaId, status, pageNo, pageSize)));
    }

    @GetMapping("/all")
    public ApiResponse<List<PondView>> listAll() {
        return ApiResponse.success(pondService.listAll());
    }

    @PostMapping
    public ApiResponse<PondView> create(@Valid @RequestBody CreatePondCommand command) {
        return ApiResponse.success(pondService.create(command));
    }
}
