package com.idc.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.idc.common.core.exception.ServiceException;
import com.idc.system.domain.dto.MenuQueryRequest;
import com.idc.system.domain.dto.MenuUpdateRequest;
import com.idc.system.entity.SysMenu;
import com.idc.system.entity.SysRoleMenu;
import com.idc.system.mapper.SysMenuMapper;
import com.idc.system.mapper.SysRoleMenuMapper;
import com.idc.system.mapper.SysUserRoleMapper;
import com.idc.system.service.ISysMenuService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements ISysMenuService {

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private SysRoleMenuMapper roleMenuMapper;

    @Override
    public List<SysMenu> getMenuList(MenuQueryRequest request) {
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(request.getMenuName()), SysMenu::getMenuName, request.getMenuName())
                .eq(StringUtils.hasText(request.getStatus()), SysMenu::getStatus, request.getStatus())
                .eq(SysMenu::getDeleted, 0)
                .orderByAsc(SysMenu::getSort);
        return list(wrapper);
    }

    @Override
    public List<SysMenu> getMenuTree() {
        List<SysMenu> allMenus = getMenuList(new MenuQueryRequest());
        return buildMenuTree(allMenus, 0L);
    }

    private List<SysMenu> buildMenuTree(List<SysMenu> menus, Long parentId) {
        return menus.stream()
                .filter(menu -> menu.getParentId().equals(parentId))
                .peek(menu -> menu.setChildren(buildMenuTree(menus, menu.getId())))
                .collect(Collectors.toList());
    }

    @Override
    public SysMenu getMenuById(Long id) {
        return getOne(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getId, id)
                .eq(SysMenu::getDeleted, 0));
    }

    @Override
    @Transactional
    public Long createMenu(MenuUpdateRequest request) {
        SysMenu menu = new SysMenu();
        BeanUtils.copyProperties(request, menu);
        menu.setDeleted(0);
        save(menu);
        return menu.getId();
    }

    @Override
    @Transactional
    public void updateMenu(MenuUpdateRequest request) {
        SysMenu existMenu = getMenuById(request.getId());
        if (existMenu == null) {
            throw new ServiceException("菜单不存在");
        }
        if (request.getId().equals(request.getParentId())) {
            throw new ServiceException("上级菜单不能选择自己");
        }
        SysMenu menu = new SysMenu();
        BeanUtils.copyProperties(request, menu);
        updateById(menu);
    }

    @Override
    @Transactional
    public void deleteMenu(Long id) {
        Long count = this.baseMapper.selectCount(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getParentId, id)
                .eq(SysMenu::getDeleted, 0));
        if (count > 0) {
            throw new ServiceException("存在子菜单，无法删除");
        }
        SysMenu menu = new SysMenu();
        menu.setId(id);
        menu.setDeleted(1);
        updateById(menu);
    }

    @Override
    public List<SysMenu> getMenusByParentId(Long parentId) {
        return this.baseMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getParentId, parentId)
                .eq(SysMenu::getDeleted, 0)
                .orderByAsc(SysMenu::getSort));
    }

    @Override
    public List<String> getPermissionsByUserId(Long userId) {
        List<Long> roleIds = userRoleMapper.selectRoleIdsByUserId(userId);
        if (roleIds == null || roleIds.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> permissions = new HashSet<>();
        for (Long roleId : roleIds) {
            List<Long> menuIds = roleMenuMapper.selectMenuIdsByRoleId(roleId);
            if (menuIds != null && !menuIds.isEmpty()) {
                List<SysMenu> menus = this.baseMapper.selectBatchIds(menuIds);
                for (SysMenu menu : menus) {
                    if (StringUtils.hasText(menu.getPerms())) {
                        permissions.add(menu.getPerms());
                    }
                }
            }
        }
        return new ArrayList<>(permissions);
    }

    @Override
    public List<SysMenu> getMenusByUserId(Long userId) {
        List<Long> roleIds = userRoleMapper.selectRoleIdsByUserId(userId);
        if (roleIds == null || roleIds.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> menuIds = new HashSet<>();
        for (Long roleId : roleIds) {
            List<Long> ids = roleMenuMapper.selectMenuIdsByRoleId(roleId);
            if (ids != null && !ids.isEmpty()) {
                menuIds.addAll(ids);
            }
        }
        if (menuIds.isEmpty()) {
            return new ArrayList<>();
        }
        return this.baseMapper.selectBatchIds(menuIds).stream()
                .filter(menu -> "0".equals(menu.getStatus()))
                .collect(Collectors.toList());
    }
}
