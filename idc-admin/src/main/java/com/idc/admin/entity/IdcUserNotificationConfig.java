package com.idc.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.idc.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("idc_user_notification_config")
public class IdcUserNotificationConfig extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private String notificationType;
    private String configValue;
    private Integer enabled;
}
