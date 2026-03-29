package com.iot.aqua.modules.control.web.view;

public record SendCommandResponse(String commandId, String traceId, String status) {
}
