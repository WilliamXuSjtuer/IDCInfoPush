package com.idc.system.service;

import com.idc.common.security.domain.LoginUser;
import com.idc.system.domain.dto.LoginRequest;
import com.idc.system.domain.dto.LoginResponse;
import com.idc.system.domain.dto.RegisterRequest;

public interface IAuthService {
    LoginResponse login(LoginRequest request);
    void logout(String token);
    LoginResponse register(RegisterRequest request);
    LoginResponse.UserInfo getUserInfo(Long userId);
    void updatePassword(Long userId, String oldPassword, String newPassword);
}
