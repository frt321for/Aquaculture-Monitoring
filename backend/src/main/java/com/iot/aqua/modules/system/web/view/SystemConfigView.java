package com.iot.aqua.modules.system.web.view;

public record SystemConfigView(
    String configKey,
    String configName,
    String configValue,
    String configGroup,
    String remark
) {
}
