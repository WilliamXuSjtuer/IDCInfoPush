package com.idc.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.idc.common.core.domain.PageResult;
import com.idc.common.core.exception.ServiceException;
import com.idc.common.security.domain.LoginUser;
import com.idc.common.utils.SecurityUtils;
import com.idc.system.domain.dto.PasswordUpdateRequest;
import com.idc.system.domain.dto.ProfileUpdateRequest;
import com.idc.system.domain.dto.UserQueryRequest;
import com.idc.system.domain.dto.UserUpdateRequest;
import com.idc.system.entity.SysUser;
import com.idc.system.mapper.SysUserMapper;
import com.idc.system.service.ISysUserService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements ISysUserService {

    @Override
    public LoginUser getLoginUserByUsername(String username) {
        SysUser user = getOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));
        if (user == null) {
            return null;
        }
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getId());
        loginUser.setUsername(user.getUsername());
        loginUser.setPassword(user.getPassword());
        loginUser.setNickName(user.getNickName());
        loginUser.setEmail(user.getEmail());
        loginUser.setPhone(user.getPhone());
        loginUser.setStatus(user.getStatus());
        loginUser.setDeptId(user.getDeptId());
        return loginUser;
    }

    @Override
    public PageResult<SysUser> getUserList(UserQueryRequest request) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(request.getUsername()), SysUser::getUsername, request.getUsername())
                .like(StringUtils.hasText(request.getNickName()), SysUser::getNickName, request.getNickName())
                .like(StringUtils.hasText(request.getPhone()), SysUser::getPhone, request.getPhone())
                .eq(request.getStatus() != null, SysUser::getStatus, request.getStatus())
                .eq(request.getDeptId() != null, SysUser::getDeptId, request.getDeptId())
                .eq(SysUser::getDeleted, 0)
                .orderByDesc(SysUser::getCreateTime);
        Page<SysUser> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<SysUser> result = page(page, wrapper);
        result.getRecords().forEach(user -> user.setPassword(null));
        return new PageResult<>(result.getRecords(), result.getTotal(), (int) result.getCurrent(), (int) result.getSize());
    }

    @Override
    public SysUser getUserById(Long id) {
        SysUser user = getById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    @Override
    public Long createUser(UserUpdateRequest request) {
        Long count = this.baseMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, request.getUsername()));
        if (count > 0) {
            throw new ServiceException("用户名已存在");
        }
        SysUser user = new SysUser();
        BeanUtils.copyProperties(request, user);
        if (StringUtils.hasText(request.getPassword())) {
            user.setPassword(SecurityUtils.encryptPassword(request.getPassword()));
        } else {
            user.setPassword(SecurityUtils.encryptPassword("123456"));
        }
        user.setDeleted(0);
        save(user);
        return user.getId();
    }

    @Override
    public void updateUser(UserUpdateRequest request) {
        SysUser existUser = getById(request.getId());
        if (existUser == null) {
            throw new ServiceException("用户不存在");
        }
        if (!existUser.getUsername().equals(request.getUsername())) {
            Long count = this.baseMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getUsername, request.getUsername())
                    .ne(SysUser::getId, request.getId()));
            if (count > 0) {
                throw new ServiceException("用户名已存在");
            }
        }
        SysUser user = new SysUser();
        BeanUtils.copyProperties(request, user);
        if (StringUtils.hasText(request.getPassword())) {
            user.setPassword(SecurityUtils.encryptPassword(request.getPassword()));
        } else {
            user.setPassword(null);
        }
        updateById(user);
    }

    @Override
    public void deleteUser(Long id) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setDeleted(1);
        updateById(user);
    }

    @Override
    public void batchDeleteUsers(List<Long> ids) {
        ids.forEach(this::deleteUser);
    }

    @Override
    public void resetPassword(Long id, String newPassword) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setPassword(SecurityUtils.encryptPassword(newPassword));
        updateById(user);
    }

    @Override
    public void updateUserStatus(Long id, Integer status) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setStatus(status);
        updateById(user);
    }

    @Override
    public List<SysUser> getUsersByDeptId(Long deptId) {
        return this.baseMapper.selectList(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getDeptId, deptId)
                .eq(SysUser::getDeleted, 0));
    }

    @Override
    public void updateProfile(ProfileUpdateRequest request) {
        SysUser existUser = getById(request.getId());
        if (existUser == null) {
            throw new ServiceException("用户不存在");
        }
        SysUser user = new SysUser();
        user.setId(request.getId());
        user.setNickName(request.getNickName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        updateById(user);
    }

    @Override
    public void updatePassword(PasswordUpdateRequest request) {
        SysUser existUser = getById(request.getUserId());
        if (existUser == null) {
            throw new ServiceException("用户不存在");
        }
        if (!SecurityUtils.matchesPassword(request.getOldPassword(), existUser.getPassword())) {
            throw new ServiceException("当前密码错误");
        }
        SysUser user = new SysUser();
        user.setId(request.getUserId());
        user.setPassword(SecurityUtils.encryptPassword(request.getNewPassword()));
        updateById(user);
    }
}
