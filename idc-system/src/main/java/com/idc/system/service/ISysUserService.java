package com.idc.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.idc.common.core.domain.PageResult;
import com.idc.common.security.domain.LoginUser;
import com.idc.system.domain.dto.PasswordUpdateRequest;
import com.idc.system.domain.dto.ProfileUpdateRequest;
import com.idc.system.domain.dto.UserQueryRequest;
import com.idc.system.domain.dto.UserUpdateRequest;
import com.idc.system.entity.SysUser;

import java.util.List;

public interface ISysUserService extends IService<SysUser> {
    LoginUser getLoginUserByUsername(String username);
    PageResult<SysUser> getUserList(UserQueryRequest request);
    SysUser getUserById(Long id);
    Long createUser(UserUpdateRequest request);
    void updateUser(UserUpdateRequest request);
    void deleteUser(Long id);
    void batchDeleteUsers(List<Long> ids);
    void resetPassword(Long id, String newPassword);
    void updateUserStatus(Long id, Integer status);
    List<SysUser> getUsersByDeptId(Long deptId);
    void updateProfile(ProfileUpdateRequest request);
    void updatePassword(PasswordUpdateRequest request);
}
