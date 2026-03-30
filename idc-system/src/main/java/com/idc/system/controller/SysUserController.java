package com.idc.system.controller;

import com.idc.common.core.domain.PageResult;
import com.idc.common.core.domain.R;
import com.idc.system.domain.dto.PasswordUpdateRequest;
import com.idc.system.domain.dto.ProfileUpdateRequest;
import com.idc.system.domain.dto.UserQueryRequest;
import com.idc.system.domain.dto.UserUpdateRequest;
import com.idc.system.entity.SysUser;
import com.idc.system.service.ISysUserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/user")
public class SysUserController {

    @Autowired
    private ISysUserService userService;

    @GetMapping("/list")
    public R<PageResult<SysUser>> list(UserQueryRequest request) {
        PageResult<SysUser> result = userService.getUserList(request);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    public R<SysUser> getInfo(@PathVariable Long id) {
        SysUser user = userService.getUserById(id);
        return R.ok(user);
    }

    @PostMapping
    public R<Long> add(@Valid @RequestBody UserUpdateRequest request) {
        Long id = userService.createUser(request);
        return R.ok(id, "新增成功");
    }

    @PutMapping
    public R<Void> edit(@Valid @RequestBody UserUpdateRequest request) {
        userService.updateUser(request);
        return R.ok(null, "修改成功");
    }

    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        userService.deleteUser(id);
        return R.ok(null, "删除成功");
    }

    @DeleteMapping("/batch")
    public R<Void> batchRemove(@RequestBody List<Long> ids) {
        userService.batchDeleteUsers(ids);
        return R.ok(null, "批量删除成功");
    }

    @PutMapping("/resetPassword/{id}")
    public R<Void> resetPassword(@PathVariable Long id, @RequestParam("newPassword") String newPassword) {
        userService.resetPassword(id, newPassword);
        return R.ok(null, "密码重置成功");
    }

    @PutMapping("/status/{id}")
    public R<Void> updateStatus(@PathVariable Long id, @RequestParam(value = "status") Integer status) {
        userService.updateUserStatus(id, status);
        return R.ok(null, "状态更新成功");
    }

    @GetMapping("/dept/{deptId}")
    public R<List<SysUser>> getByDept(@PathVariable Long deptId) {
        List<SysUser> users = userService.getUsersByDeptId(deptId);
        users.forEach(user -> user.setPassword(null));
        return R.ok(users);
    }

    @PutMapping("/profile")
    public R<Void> updateProfile(@Valid @RequestBody ProfileUpdateRequest request) {
        userService.updateProfile(request);
        return R.ok(null, "个人信息修改成功");
    }

    @PutMapping("/password")
    public R<Void> updatePassword(@Valid @RequestBody PasswordUpdateRequest request) {
        userService.updatePassword(request);
        return R.ok(null, "密码修改成功");
    }
}
