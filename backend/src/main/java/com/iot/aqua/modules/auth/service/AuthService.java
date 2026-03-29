package com.iot.aqua.modules.auth.service;

import com.iot.aqua.modules.auth.web.command.LoginCommand;
import com.iot.aqua.modules.auth.web.view.AuthTokenView;

public interface AuthService {

    AuthTokenView login(LoginCommand command);

    AuthTokenView refresh(String refreshToken);
}
