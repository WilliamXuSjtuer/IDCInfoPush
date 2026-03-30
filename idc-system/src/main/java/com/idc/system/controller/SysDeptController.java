package com.idc.system.controller;

import com.idc.common.core.domain.R;
import com.idc.system.domain.dto.DeptQueryRequest;
import com.idc.system.domain.dto.DeptUpdateRequest;
import com.idc.system.entity.SysDept;
import com.idc.system.service.ISysDeptService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/dept")
public class SysDeptController {

    @Autowired
    private ISysDeptService deptService;

    @GetMapping("/list")
    public R<List<SysDept>> list(DeptQueryRequest request) {
        List<SysDept> depts = deptService.getDeptList(request);
        return R.ok(depts);
    }

    @GetMapping("/tree")
    public R<List<SysDept>> tree() {
        List<SysDept> depts = deptService.getDeptTree();
        return R.ok(depts);
    }

    @GetMapping("/{id}")
    public R<SysDept> getInfo(@PathVariable Long id) {
        SysDept dept = deptService.getDeptById(id);
        return R.ok(dept);
    }

    @PostMapping
    public R<Long> add(@Valid @RequestBody DeptUpdateRequest request) {
        Long id = deptService.createDept(request);
        return R.ok(id, "新增成功");
    }

    @PutMapping
    public R<Void> edit(@Valid @RequestBody DeptUpdateRequest request) {
        deptService.updateDept(request);
        return R.ok(null, "修改成功");
    }

    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        deptService.deleteDept(id);
        return R.ok(null, "删除成功");
    }

    @GetMapping("/parent/{parentId}")
    public R<List<SysDept>> getByParent(@PathVariable Long parentId) {
        List<SysDept> depts = deptService.getDeptsByParentId(parentId);
        return R.ok(depts);
    }
}
