package com.idc.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.idc.system.domain.dto.DeptQueryRequest;
import com.idc.system.domain.dto.DeptUpdateRequest;
import com.idc.system.entity.SysDept;

import java.util.List;

public interface ISysDeptService extends IService<SysDept> {
    List<SysDept> getDeptList(DeptQueryRequest request);
    List<SysDept> getDeptTree();
    SysDept getDeptById(Long id);
    Long createDept(DeptUpdateRequest request);
    void updateDept(DeptUpdateRequest request);
    void deleteDept(Long id);
    List<SysDept> getDeptsByParentId(Long parentId);
    boolean hasChildren(Long deptId);
    boolean hasUsers(Long deptId);
}
