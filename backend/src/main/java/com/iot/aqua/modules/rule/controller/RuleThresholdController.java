package com.iot.aqua.modules.rule.controller;

import com.iot.aqua.common.api.ApiResponse;
import com.iot.aqua.modules.rule.service.RuleThresholdService;
import com.iot.aqua.modules.rule.web.command.CreateRuleThresholdCommand;
import com.iot.aqua.modules.rule.web.command.UpdateRuleStatusCommand;
import com.iot.aqua.modules.rule.web.view.RuleThresholdView;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rules/thresholds")
@RequiredArgsConstructor
public class RuleThresholdController {

    private final RuleThresholdService ruleThresholdService;

    @GetMapping
    public ApiResponse<List<RuleThresholdView>> list() {
        return ApiResponse.success(ruleThresholdService.listAll());
    }

    @PostMapping
    public ApiResponse<RuleThresholdView> create(@Valid @RequestBody CreateRuleThresholdCommand command) {
        return ApiResponse.success(ruleThresholdService.create(command));
    }

    @PutMapping("/{id}")
    public ApiResponse<RuleThresholdView> update(@PathVariable Long id, @Valid @RequestBody CreateRuleThresholdCommand command) {
        return ApiResponse.success(ruleThresholdService.update(id, command));
    }

    @PostMapping("/{id}/status")
    public ApiResponse<RuleThresholdView> updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateRuleStatusCommand command) {
        return ApiResponse.success(ruleThresholdService.updateStatus(id, command.status()));
    }
}