package com.idc.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.idc.common.core.domain.PageResult;
import com.idc.common.core.exception.ServiceException;
import com.idc.system.domain.dto.RoleQueryRequest;
import com.idc.system.domain.dto.RoleUpdateRequest;
import com.idc.system.entity.SysRole;
import com.idc.system.entity.SysRoleMenu;
import com.idc.system.mapper.SysRoleMapper;
import com.idc.system.mapper.SysRoleMenuMapper;
import com.idc.system.mapper.SysUserRoleMapper;
import com.idc.system.service.ISysRoleService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements ISysRoleService {

    @Autowired
    private SysRoleMenuMapper roleMenuMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Override
    public PageResult<SysRole> getRoleList(RoleQueryRequest request) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(request.getRoleName()), SysRole::getRoleName, request.getRoleName())
                .like(StringUtils.hasText(request.getRoleKey()), SysRole::getRoleKey, request.getRoleKey())
                .eq(request.getStatus() != null, SysRole::getStatus, request.getStatus())
                .eq(SysRole::getDeleted, 0)
                .orderByAsc(SysRole::getSort);
        Page<SysRole> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<SysRole> result = page(page, wrapper);
        return new PageResult<>(result.getRecords(), result.getTotal(), (int) result.getCurrent(), (int) result.getSize());
    }

    @Override
    public SysRole getRoleById(Long id) {
        return getOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getId, id)
                .eq(SysRole::getDeleted, 0));
    }

    @Override
    @Transactional
    public Long createRole(RoleUpdateRequest request) {
        Long count = this.baseMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleKey, request.getRoleKey()));
        if (count > 0) {
            throw new ServiceException("角色权限字符已存在");
        }
        SysRole role = new SysRole();
        BeanUtils.copyProperties(request, role);
        role.setDeleted(0);
        save(role);
        if (request.getMenuIds() != null && !request.getMenuIds().isEmpty()) {
            assignMenus(role.getId(), request.getMenuIds());
        }
        return role.getId();
    }

    @Override
    @Transactional
    public void updateRole(RoleUpdateRequest request) {
        SysRole existRole = getRoleById(request.getId());
        if (existRole == null) {
            throw new ServiceException("角色不存在");
        }
        if (!existRole.getRoleKey().equals(request.getRoleKey())) {
            Long count = this.baseMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getRoleKey, request.getRoleKey())
                    .ne(SysRole::getId, request.getId()));
            if (count > 0) {
                throw new ServiceException("角色权限字符已存在");
            }
        }
        SysRole role = new SysRole();
        BeanUtils.copyProperties(request, role);
        updateById(role);
        if (request.getMenuIds() != null) {
            assignMenus(request.getId(), request.getMenuIds());
        }
    }

    @Override
    @Transactional
    public void deleteRole(Long id) {
        SysRole role = new SysRole();
        role.setId(id);
        role.setDeleted(1);
        updateById(role);
        roleMenuMapper.deleteByRoleId(id);
    }

    @Override
    @Transactional
    public void batchDeleteRoles(List<Long> ids) {
        ids.forEach(this::deleteRole);
    }

    @Override
    public List<SysRole> getAllRoles() {
        return this.baseMapper.selectList(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getStatus, 0)
                .eq(SysRole::getDeleted, 0)
                .orderByAsc(SysRole::getSort));
    }

    @Override
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        roleMenuMapper.deleteByRoleId(roleId);
        if (menuIds != null && !menuIds.isEmpty()) {
            List<SysRoleMenu> roleMenus = new ArrayList<>();
            for (Long menuId : menuIds) {
                SysRoleMenu roleMenu = new SysRoleMenu();
                roleMenu.setRoleId(roleId);
                roleMenu.setMenuId(menuId);
                roleMenus.add(roleMenu);
            }
            roleMenuMapper.batchInsert(roleMenus);
        }
    }

    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        return roleMenuMapper.selectMenuIdsByRoleId(roleId);
    }
}
