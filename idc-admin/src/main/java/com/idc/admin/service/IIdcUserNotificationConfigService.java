package com.idc.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.idc.admin.entity.IdcUserNotificationConfig;

import java.util.List;

public interface IIdcUserNotificationConfigService extends IService<IdcUserNotificationConfig> {
    List<IdcUserNotificationConfig> getConfigsByUserId(Long userId);
    IdcUserNotificationConfig getConfigByType(Long userId, String notificationType);
    void saveOrUpdateConfig(Long userId, String notificationType, String configValue, Integer enabled);
    void deleteConfig(Long id);
}
