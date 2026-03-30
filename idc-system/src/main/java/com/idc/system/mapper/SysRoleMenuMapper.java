package com.idc.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.idc.system.entity.SysRoleMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysRoleMenuMapper extends BaseMapper<SysRoleMenu> {
    void deleteByRoleId(@Param("roleId") Long roleId);

    void batchInsert(@Param("list") List<SysRoleMenu> list);

    List<Long> selectMenuIdsByRoleId(@Param("roleId") Long roleId);
}
