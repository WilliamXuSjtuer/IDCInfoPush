package com.idc.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.idc.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_document")
public class SysDocument extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String docTitle;
    private String docType;
    private String docContent;
    private String filePath;
    private Integer sort;
    private Integer status;
    private String remark;
}
