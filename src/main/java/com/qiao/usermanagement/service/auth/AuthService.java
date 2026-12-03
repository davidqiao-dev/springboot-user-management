package com.qiao.usermanagement.service.auth;

import com.qiao.usermanagement.dto.auth.LoginRequest;
import com.qiao.usermanagement.dto.auth.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest loginRequest);
}
