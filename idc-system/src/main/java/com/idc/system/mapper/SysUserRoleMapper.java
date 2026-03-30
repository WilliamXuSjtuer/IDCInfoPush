package com.idc.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.idc.system.entity.SysUserRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {
    void deleteByUserId(@Param("userId") Long userId);

    void deleteByRoleId(@Param("roleId") Long roleId);

    void batchInsert(@Param("list") List<SysUserRole> list);

    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);
}
