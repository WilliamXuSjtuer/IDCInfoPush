package com.idc.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.idc.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("idc_tag")
public class IdcTag extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String tagName;
    private String tagColor;
    private Integer sort;
    private String remark;
}
