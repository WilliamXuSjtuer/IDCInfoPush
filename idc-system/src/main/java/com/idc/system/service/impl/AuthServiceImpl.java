package com.idc.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.idc.common.core.exception.ServiceException;
import com.idc.common.security.domain.LoginUser;
import com.idc.common.utils.JwtUtils;
import com.idc.common.utils.RedisUtils;
import com.idc.common.utils.SecurityUtils;
import com.idc.system.domain.dto.LoginRequest;
import com.idc.system.domain.dto.LoginResponse;
import com.idc.system.domain.dto.RegisterRequest;
import com.idc.system.entity.SysUser;
import com.idc.system.mapper.SysUserMapper;
import com.idc.system.service.IAuthService;
import com.idc.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class AuthServiceImpl implements IAuthService {

    private static final String LOGIN_TOKEN_KEY = "login_tokens:";
    
    @Value("${jwt.expiration:86400000}")
    private Long expiration;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private RedisUtils redisUtils;

    @Override
    public LoginResponse login(LoginRequest request) {
        LoginUser loginUser = userService.getLoginUserByUsername(request.getUsername());
        if (loginUser == null) {
            throw new ServiceException("用户不存在");
        }
        if (loginUser.getStatus() != null && loginUser.getStatus() == 1) {
            throw new ServiceException("账号已被停用");
        }
        if (!SecurityUtils.matchesPassword(request.getPassword(), loginUser.getPassword())) {
            throw new ServiceException("密码错误");
        }
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", loginUser.getUserId());
        claims.put("username", loginUser.getUsername());
        String token = jwtUtils.generateToken(loginUser.getUsername(), claims);
        String tokenKey = LOGIN_TOKEN_KEY + token;
        redisUtils.set(tokenKey, loginUser, expiration, TimeUnit.MILLISECONDS);
        return buildLoginResponse(token, loginUser);
    }

    @Override
    public void logout(String token) {
        String tokenKey = LOGIN_TOKEN_KEY + token;
        redisUtils.delete(tokenKey);
    }

    @Override
    public LoginResponse register(RegisterRequest request) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, request.getUsername()));
        if (count > 0) {
            throw new ServiceException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(SecurityUtils.encryptPassword(request.getPassword()));
        user.setNickName(request.getNickName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setStatus(0);
        userMapper.insert(user);
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername(request.getUsername());
        loginRequest.setPassword(request.getPassword());
        return login(loginRequest);
    }

    @Override
    public LoginResponse.UserInfo getUserInfo(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        return new LoginResponse.UserInfo(
                user.getId(),
                user.getUsername(),
                user.getNickName(),
                user.getEmail(),
                user.getPhone(),
                user.getAvatar(),
                user.getDeptId()
        );
    }

    @Override
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        if (!SecurityUtils.matchesPassword(oldPassword, user.getPassword())) {
            throw new ServiceException("原密码错误");
        }
        SysUser updateUser = new SysUser();
        updateUser.setId(userId);
        updateUser.setPassword(SecurityUtils.encryptPassword(newPassword));
        userMapper.updateById(updateUser);
    }

    private LoginResponse buildLoginResponse(String token, LoginUser loginUser) {
        LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo(
                loginUser.getUserId(),
                loginUser.getUsername(),
                loginUser.getNickName(),
                loginUser.getEmail(),
                loginUser.getPhone(),
                null,
                loginUser.getDeptId()
        );
        return new LoginResponse(token, userInfo);
    }
}
