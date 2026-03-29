package com.iot.aqua.modules.system.web.view;

import java.util.List;

public record RoleView(Long id, String roleCode, String roleName, List<String> permissionCodes) {
}
