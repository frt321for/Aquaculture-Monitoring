package com.iot.aqua.modules.rule.service;

import com.iot.aqua.modules.rule.web.command.CreateRuleThresholdCommand;
import com.iot.aqua.modules.rule.web.view.RuleThresholdView;
import java.util.List;

public interface RuleThresholdService {

    List<RuleThresholdView> listAll();

    RuleThresholdView create(CreateRuleThresholdCommand command);

    RuleThresholdView update(Long id, CreateRuleThresholdCommand command);

    RuleThresholdView updateStatus(Long id, String status);
}
