package com.idc.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.idc.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_menu")
public class SysMenu extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String menuName;
    private Long parentId;
    private Integer sort;
    private String path;
    private String component;
    private String menuType;
    private String visible;
    private String status;
    private String perms;
    private String icon;
    private String remark;

    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private List<SysMenu> children;
}
