package com.idc.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.idc.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("idc_attachment")
public class IdcAttachment extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long idcId;
    private String fileName;
    private String filePath;
    private String fileType;
    private Long fileSize;
    private String description;
    private Integer status;
}
