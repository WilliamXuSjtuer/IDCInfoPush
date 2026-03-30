package com.idc.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.idc.system.domain.dto.MenuQueryRequest;
import com.idc.system.domain.dto.MenuUpdateRequest;
import com.idc.system.entity.SysMenu;

import java.util.List;

public interface ISysMenuService extends IService<SysMenu> {
    List<SysMenu> getMenuList(MenuQueryRequest request);
    List<SysMenu> getMenuTree();
    SysMenu getMenuById(Long id);
    Long createMenu(MenuUpdateRequest request);
    void updateMenu(MenuUpdateRequest request);
    void deleteMenu(Long id);
    List<SysMenu> getMenusByParentId(Long parentId);
    List<String> getPermissionsByUserId(Long userId);
    List<SysMenu> getMenusByUserId(Long userId);
}
