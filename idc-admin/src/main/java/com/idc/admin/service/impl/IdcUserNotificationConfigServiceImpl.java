package com.idc.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.idc.admin.entity.IdcUserNotificationConfig;
import com.idc.admin.mapper.IdcUserNotificationConfigMapper;
import com.idc.admin.service.IIdcUserNotificationConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IdcUserNotificationConfigServiceImpl extends ServiceImpl<IdcUserNotificationConfigMapper, IdcUserNotificationConfig> implements IIdcUserNotificationConfigService {

    @Autowired
    private IdcUserNotificationConfigMapper configMapper;

    @Override
    public List<IdcUserNotificationConfig> getConfigsByUserId(Long userId) {
        return configMapper.selectList(new LambdaQueryWrapper<IdcUserNotificationConfig>()
                .eq(IdcUserNotificationConfig::getUserId, userId)
                .eq(IdcUserNotificationConfig::getDeleted, 0));
    }

    @Override
    public IdcUserNotificationConfig getConfigByType(Long userId, String notificationType) {
        return configMapper.selectOne(new LambdaQueryWrapper<IdcUserNotificationConfig>()
                .eq(IdcUserNotificationConfig::getUserId, userId)
                .eq(IdcUserNotificationConfig::getNotificationType, notificationType)
                .eq(IdcUserNotificationConfig::getDeleted, 0));
    }

    @Override
    public void saveOrUpdateConfig(Long userId, String notificationType, String configValue, Integer enabled) {
        IdcUserNotificationConfig existing = getConfigByType(userId, notificationType);
        
        if (existing != null) {
            existing.setConfigValue(configValue);
            existing.setEnabled(enabled);
            configMapper.updateById(existing);
        } else {
            IdcUserNotificationConfig config = new IdcUserNotificationConfig();
            config.setUserId(userId);
            config.setNotificationType(notificationType);
            config.setConfigValue(configValue);
            config.setEnabled(enabled);
            config.setDeleted(0);
            configMapper.insert(config);
        }
    }

    @Override
    public void deleteConfig(Long id) {
        IdcUserNotificationConfig config = new IdcUserNotificationConfig();
        config.setId(id);
        config.setDeleted(1);
        configMapper.updateById(config);
    }
}
