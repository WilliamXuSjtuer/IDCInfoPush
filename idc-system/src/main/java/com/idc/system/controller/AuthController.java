package com.idc.system.controller;

import com.idc.common.core.domain.R;
import com.idc.common.security.domain.LoginUser;
import com.idc.common.utils.SecurityUtils;
import com.idc.common.utils.ServletUtils;
import com.idc.system.domain.dto.LoginRequest;
import com.idc.system.domain.dto.LoginResponse;
import com.idc.system.domain.dto.RegisterRequest;
import com.idc.system.service.IAuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private IAuthService authService;

    @PostMapping("/login")
    public R<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return R.ok(response, "登录成功");
    }

    @PostMapping("/logout")
    public R<Void> logout() {
        String token = ServletUtils.getToken();
        if (token != null) {
            authService.logout(token);
        }
        return R.ok(null, "登出成功");
    }

    @PostMapping("/register")
    public R<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        LoginResponse response = authService.register(request);
        return R.ok(response, "注册成功");
    }

    @GetMapping("/info")
    public R<LoginResponse.UserInfo> getUserInfo() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            return R.fail("用户未登录");
        }
        LoginResponse.UserInfo userInfo = authService.getUserInfo(loginUser.getUserId());
        return R.ok(userInfo);
    }

    @PutMapping("/password")
    public R<Void> updatePassword(@RequestParam(value = "oldPassword") String oldPassword, @RequestParam(value = "newPassword") String newPassword) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            return R.fail("用户未登录");
        }
        authService.updatePassword(loginUser.getUserId(), oldPassword, newPassword);
        return R.ok(null, "密码修改成功");
    }
}
