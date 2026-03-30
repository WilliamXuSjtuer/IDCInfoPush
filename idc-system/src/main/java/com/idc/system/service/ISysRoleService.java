package com.idc.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.idc.common.core.domain.PageResult;
import com.idc.system.domain.dto.RoleQueryRequest;
import com.idc.system.domain.dto.RoleUpdateRequest;
import com.idc.system.entity.SysRole;

import java.util.List;

public interface ISysRoleService extends IService<SysRole> {
    PageResult<SysRole> getRoleList(RoleQueryRequest request);
    SysRole getRoleById(Long id);
    Long createRole(RoleUpdateRequest request);
    void updateRole(RoleUpdateRequest request);
    void deleteRole(Long id);
    void batchDeleteRoles(List<Long> ids);
    List<SysRole> getAllRoles();
    void assignMenus(Long roleId, List<Long> menuIds);
    List<Long> getMenuIdsByRoleId(Long roleId);
}
