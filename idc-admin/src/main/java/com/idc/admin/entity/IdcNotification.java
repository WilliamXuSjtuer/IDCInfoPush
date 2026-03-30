package com.idc.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.idc.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("idc_notification")
public class IdcNotification extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private String title;
    private String content;
    private Integer type;
    private Integer isRead;
}
