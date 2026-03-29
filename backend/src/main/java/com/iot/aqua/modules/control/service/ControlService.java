package com.iot.aqua.modules.control.service;

import com.iot.aqua.common.api.PageResponse;
import com.iot.aqua.modules.control.web.command.SendCommandRequest;
import com.iot.aqua.modules.control.web.view.SendCommandResponse;
import com.iot.aqua.modules.runtime.web.view.ScreenControlView;

public interface ControlService {

    SendCommandResponse sendCommand(SendCommandRequest request);

    PageResponse<ScreenControlView> pageLogs(long pageNo, long pageSize);
}
