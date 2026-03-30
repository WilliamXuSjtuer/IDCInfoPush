package com.idc.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.idc.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("idc_comment")
public class IdcComment extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long idcId;
    private Long userId;
    private String content;
    private Integer likeCount;
    private Integer status;
}
