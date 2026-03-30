package com.idc.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.idc.common.core.exception.ServiceException;
import com.idc.system.domain.dto.DeptQueryRequest;
import com.idc.system.domain.dto.DeptUpdateRequest;
import com.idc.system.entity.SysDept;
import com.idc.system.entity.SysUser;
import com.idc.system.mapper.SysDeptMapper;
import com.idc.system.mapper.SysUserMapper;
import com.idc.system.service.ISysDeptService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements ISysDeptService {

    @Autowired
    private SysUserMapper userMapper;

    @Override
    public List<SysDept> getDeptList(DeptQueryRequest request) {
        LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(request.getDeptName()), SysDept::getDeptName, request.getDeptName())
                .eq(request.getStatus() != null, SysDept::getStatus, request.getStatus())
                .eq(SysDept::getDeleted, 0)
                .orderByAsc(SysDept::getSort);
        return list(wrapper);
    }

    @Override
    public List<SysDept> getDeptTree() {
        List<SysDept> allDepts = getDeptList(new DeptQueryRequest());
        return buildDeptTree(allDepts, 0L);
    }

    private List<SysDept> buildDeptTree(List<SysDept> depts, Long parentId) {
        return depts.stream()
                .filter(dept -> dept.getParentId().equals(parentId))
                .peek(dept -> dept.setChildren(buildDeptTree(depts, dept.getId())))
                .collect(Collectors.toList());
    }

    @Override
    public SysDept getDeptById(Long id) {
        return getOne(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getId, id)
                .eq(SysDept::getDeleted, 0));
    }

    @Override
    @Transactional
    public Long createDept(DeptUpdateRequest request) {
        SysDept dept = new SysDept();
        BeanUtils.copyProperties(request, dept);
        dept.setDeleted(0);
        save(dept);
        return dept.getId();
    }

    @Override
    @Transactional
    public void updateDept(DeptUpdateRequest request) {
        SysDept existDept = getDeptById(request.getId());
        if (existDept == null) {
            throw new ServiceException("部门不存在");
        }
        if (request.getId().equals(request.getParentId())) {
            throw new ServiceException("上级部门不能选择自己");
        }
        SysDept dept = new SysDept();
        BeanUtils.copyProperties(request, dept);
        updateById(dept);
    }

    @Override
    @Transactional
    public void deleteDept(Long id) {
        if (hasChildren(id)) {
            throw new ServiceException("存在子部门，无法删除");
        }
        if (hasUsers(id)) {
            throw new ServiceException("部门存在用户，无法删除");
        }
        SysDept dept = new SysDept();
        dept.setId(id);
        dept.setDeleted(1);
        updateById(dept);
    }

    @Override
    public List<SysDept> getDeptsByParentId(Long parentId) {
        return this.baseMapper.selectList(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getParentId, parentId)
                .eq(SysDept::getDeleted, 0)
                .orderByAsc(SysDept::getSort));
    }

    @Override
    public boolean hasChildren(Long deptId) {
        Long count = this.baseMapper.selectCount(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getParentId, deptId)
                .eq(SysDept::getDeleted, 0));
        return count > 0;
    }

    @Override
    public boolean hasUsers(Long deptId) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getDeptId, deptId)
                .eq(SysUser::getDeleted, 0));
        return count > 0;
    }
}
