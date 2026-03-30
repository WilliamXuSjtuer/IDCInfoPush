package com.idc.system.controller;

import com.idc.common.core.domain.R;
import com.idc.system.domain.dto.MenuQueryRequest;
import com.idc.system.domain.dto.MenuUpdateRequest;
import com.idc.system.entity.SysMenu;
import com.idc.system.service.ISysMenuService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/menu")
public class SysMenuController {

    @Autowired
    private ISysMenuService menuService;

    @GetMapping("/list")
    public R<List<SysMenu>> list(MenuQueryRequest request) {
        List<SysMenu> menus = menuService.getMenuList(request);
        return R.ok(menus);
    }

    @GetMapping("/tree")
    public R<List<SysMenu>> tree() {
        List<SysMenu> menus = menuService.getMenuTree();
        return R.ok(menus);
    }

    @GetMapping("/{id}")
    public R<SysMenu> getInfo(@PathVariable Long id) {
        SysMenu menu = menuService.getMenuById(id);
        return R.ok(menu);
    }

    @PostMapping
    public R<Long> add(@Valid @RequestBody MenuUpdateRequest request) {
        Long id = menuService.createMenu(request);
        return R.ok(id, "新增成功");
    }

    @PutMapping
    public R<Void> edit(@Valid @RequestBody MenuUpdateRequest request) {
        menuService.updateMenu(request);
        return R.ok(null, "修改成功");
    }

    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        menuService.deleteMenu(id);
        return R.ok(null, "删除成功");
    }

    @GetMapping("/parent/{parentId}")
    public R<List<SysMenu>> getByParent(@PathVariable Long parentId) {
        List<SysMenu> menus = menuService.getMenusByParentId(parentId);
        return R.ok(menus);
    }
}
