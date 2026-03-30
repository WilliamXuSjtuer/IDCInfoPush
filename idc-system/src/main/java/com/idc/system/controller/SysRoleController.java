package com.idc.system.controller;

import com.idc.common.core.domain.PageResult;
import com.idc.common.core.domain.R;
import com.idc.system.domain.dto.RoleQueryRequest;
import com.idc.system.domain.dto.RoleUpdateRequest;
import com.idc.system.entity.SysRole;
import com.idc.system.service.ISysRoleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/role")
public class SysRoleController {

    @Autowired
    private ISysRoleService roleService;

    @GetMapping("/list")
    public R<PageResult<SysRole>> list(RoleQueryRequest request) {
        PageResult<SysRole> result = roleService.getRoleList(request);
        return R.ok(result);
    }

    @GetMapping("/all")
    public R<List<SysRole>> all() {
        List<SysRole> roles = roleService.getAllRoles();
        return R.ok(roles);
    }

    @GetMapping("/{id}")
    public R<SysRole> getInfo(@PathVariable Long id) {
        SysRole role = roleService.getRoleById(id);
        return R.ok(role);
    }

    @PostMapping
    public R<Long> add(@Valid @RequestBody RoleUpdateRequest request) {
        Long id = roleService.createRole(request);
        return R.ok(id, "新增成功");
    }

    @PutMapping
    public R<Void> edit(@Valid @RequestBody RoleUpdateRequest request) {
        roleService.updateRole(request);
        return R.ok(null, "修改成功");
    }

    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        roleService.deleteRole(id);
        return R.ok(null, "删除成功");
    }

    @DeleteMapping("/batch")
    public R<Void> batchRemove(@RequestBody List<Long> ids) {
        roleService.batchDeleteRoles(ids);
        return R.ok(null, "批量删除成功");
    }

    @GetMapping("/menus/{roleId}")
    public R<List<Long>> getMenuIds(@PathVariable Long roleId) {
        List<Long> menuIds = roleService.getMenuIdsByRoleId(roleId);
        return R.ok(menuIds);
    }

    @PutMapping("/menus/{roleId}")
    public R<Void> assignMenus(@PathVariable Long roleId, @RequestBody List<Long> menuIds) {
        roleService.assignMenus(roleId, menuIds);
        return R.ok(null, "分配菜单成功");
    }
}
