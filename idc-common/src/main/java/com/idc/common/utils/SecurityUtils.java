package com.idc.common.utils;

import com.idc.common.security.domain.LoginUser;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class SecurityUtils {
    private static final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private static final String LOGIN_TOKEN_KEY = "login_tokens:";

    public static String encryptPassword(String password) {
        return passwordEncoder.encode(password);
    }

    public static boolean matchesPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    public static BCryptPasswordEncoder getPasswordEncoder() {
        return passwordEncoder;
    }

    public static LoginUser getLoginUser() {
        String token = ServletUtils.getToken();
        if (token == null) {
            return null;
        }
        RedisUtils redisUtils = SpringUtils.getBean(RedisUtils.class);
        String tokenKey = LOGIN_TOKEN_KEY + token;
        return redisUtils.get(tokenKey, LoginUser.class);
    }

    public static Long getUserId() {
        LoginUser loginUser = getLoginUser();
        return loginUser != null ? loginUser.getUserId() : null;
    }

    public static String getUsername() {
        LoginUser loginUser = getLoginUser();
        return loginUser != null ? loginUser.getUsername() : null;
    }
}
